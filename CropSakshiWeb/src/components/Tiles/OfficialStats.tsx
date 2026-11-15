import CloudUploadIcon from "@mui/icons-material/CloudUpload";
import { Alert, Box, Button, Dialog, DialogActions, DialogContent, DialogTitle, MenuItem, Stack, TextField, Typography } from "@mui/material";
import { ChangeEvent, useEffect, useMemo, useRef, useState } from "react";
import { GeographyActions, InsightActions, MlServiceActions } from "../../api/actions/Actions";
import { GeoUnit, OfficialAreaRow } from "../../api/Types";
import { useApp } from "../../context/AppContext";
import { useNotify } from "../../context/NotifyContext";
import { INK } from "../Common/viz";
import { parseCsv } from "./GeographyTiles";
import { bi } from "../../i18n/tr";

/* Area vs official, from the web:
 *  1. Official mandal crop areas (Telangana Open Data "mandal-wise crop area" files, the Agriculture Department's
 *     figures) are uploaded here. District / mandal names in those files are spelled differently from the LGD names
 *     (Sulthanabad / Sultanabad, Peddapally / Peddapalli), so names are matched spelling-tolerantly, as the command
 *     line import does (CropSakshiML realdata/sources.py): exact on a normalised key, else a close match >= 0.82.
 *  2. A satellite area estimate for one mandal is started on the geo/ML service (Processing jobs shows its progress). */

const REQUIRED = ["year", "season", "districtname", "mandalname", "crop", "actualareasown"];
const CROPS: Record<string, string> = {
    paddy: "PADDY", cotton: "COTTON", maize: "MAIZE", redgram: "REDGRAM", "red gram": "REDGRAM", groundnut: "GROUNDNUT",
    soyabean: "SOYBEAN", soybean: "SOYBEAN", chillies: "CHILLI", chilli: "CHILLI",
};
const SEASONS: Record<string, string> = { kharif: "KHARIF", rabi: "RABI" };

/** Spelling-tolerant key: transliterations of the same Telugu name vary. Same rules as sources._norm. */
export function normName(name: string): string {
    let n = name.toLowerCase().replace(/[^a-z]/g, "");
    for (const [a, b] of [["th", "t"], ["dh", "d"], ["ee", "i"], ["oo", "u"], ["w", "v"], ["aa", "a"], ["pally", "palli"], ["pet", "peta"]])
        n = n.split(a).join(b);
    return n;
}

/** Similarity 0..1 from the edit distance (close to difflib's ratio for short names). */
function similarity(a: string, b: string): number {
    const d: number[] = Array.from({ length: b.length + 1 }, (_, j) => j);
    for (let i = 1; i <= a.length; i++) {
        let prev = d[0];
        d[0] = i;
        for (let j = 1; j <= b.length; j++) {
            const tmp = d[j];
            d[j] = Math.min(d[j] + 1, d[j - 1] + 1, prev + (a[i - 1] === b[j - 1] ? 0 : 1));
            prev = tmp;
        }
    }
    return a.length + b.length === 0 ? 1 : 1 - d[b.length] / Math.max(a.length, b.length);
}

export function matchName(name: string, units: GeoUnit[]): GeoUnit | undefined {
    const k = normName(name);
    const exact = units.find(u => normName(u.name) === k);
    if (exact) return exact;
    let best: GeoUnit | undefined, score = 0;
    units.forEach(u => { const s = similarity(k, normName(u.name)); if (s > score) { score = s; best = u; } });
    return score >= 0.82 ? best : undefined;
}

const agriYear = (y: string) => { const [a, b] = y.trim().split("-"); return b ? `${a}-${b.slice(-2)}` : y.trim(); };
const num = (x?: string) => { const v = (x ?? "").trim(); if (!v || v === "-" || v === "NA") return null; const n = Number(v); return Number.isFinite(n) && n >= 0 ? Math.round(n * 100) / 100 : null; };

export function OfficialStatsUploadDialog({ onClose }: { onClose: (changed: boolean) => void }) {
    const notify = useNotify();
    const input = useRef<HTMLInputElement>(null);
    const [file, setFile] = useState<{ name: string; table: Record<string, string>[]; error?: string } | null>(null);
    const [rows, setRows] = useState<OfficialAreaRow[] | null>(null);
    const [unmatched, setUnmatched] = useState<string[]>([]);
    const [source, setSource] = useState("Telangana Open Data - mandal-wise crop areas (Department of Agriculture)");
    const [url, setUrl] = useState("");
    const [busy, setBusy] = useState(false);

    const onFile = (e: ChangeEvent<HTMLInputElement>) => {
        const f = e.target.files?.[0];
        e.target.value = "";
        if (!f) return;
        setRows(null);
        f.text().then(text => {
            const t = parseCsv(text);
            const header = (t[0] ?? []).map(h => h.replace(/^﻿/, "").trim().toLowerCase());
            const missing = REQUIRED.filter(c => !header.includes(c));
            const table = t.slice(1).filter(c => c.some(x => x.trim())).map(c => Object.fromEntries(header.map((h, i) => [h, (c[i] ?? "").trim()])));
            setFile({ name: f.name, table, error: missing.length ? `Missing column(s): ${missing.join(", ")}` : undefined });
        }).catch(notify.error);
    };

    // Match the file's district and mandal names to the loaded geography (LGD codes).
    useEffect(() => {
        if (!file || file.error) return;
        let cancelled = false;
        (async () => {
            const districts = (await GeographyActions.districts()).payload;
            const mandalsOf = new Map<string, GeoUnit[]>();
            const out: OfficialAreaRow[] = [];
            const missing = new Set<string>();
            for (const r of file.table) {
                const season = SEASONS[(r.season ?? "").toLowerCase()];
                if (!season) continue;
                const d = matchName(r.districtname, districts);
                if (d && !mandalsOf.has(d.id)) mandalsOf.set(d.id, (await GeographyActions.mandals(d.id)).payload);
                const m = d ? matchName(r.mandalname, mandalsOf.get(d.id) ?? []) : undefined;
                if (!m) missing.add(`${r.districtname} / ${r.mandalname}`);
                out.push({
                    seasonTypeCode: season, agriYear: agriYear(r.year), districtName: r.districtname, mandalName: r.mandalname, cropName: r.crop,
                    cropCode: CROPS[r.crop.toLowerCase()] ?? null, districtCode: d?.lgdCode ?? null, mandalCode: m?.lgdCode ?? null,
                    normalAreaHa: num(r.normalareasown), actualAreaHa: num(r.actualareasown), source: `${source.trim()} (${file.name})`,
                    sourceUrl: url.trim() || null,
                });
            }
            if (!cancelled) { setRows(out); setUnmatched(Array.from(missing).sort()); }
        })().catch(notify.error);
        return () => { cancelled = true; };
    }, [file, notify, source, url]);

    const summary = useMemo(() => {
        if (!rows) return null;
        const years = Array.from(new Set(rows.map(r => `${r.seasonTypeCode} ${r.agriYear}`))).sort();
        const mandals = new Set(rows.filter(r => r.mandalCode).map(r => r.mandalCode)).size;
        const crops = rows.filter(r => r.cropCode).length;
        return { years, mandals, crops };
    }, [rows]);

    const upload = async () => {
        if (!rows?.length) return;
        setBusy(true);
        try {
            let written = 0;
            for (let i = 0; i < rows.length; i += 2000) written += (await InsightActions.importOfficial(rows.slice(i, i + 2000))).payload.written;
            notify.success(bi(`${written} official row(s) saved`, `${written} అధికారిక వరుసలు సేవ్ అయ్యాయి`));
            onClose(true);
        } catch (e) {
            notify.error(e);
        } finally {
            setBusy(false);
        }
    };

    return (
        <Dialog open fullWidth maxWidth="sm" onClose={() => onClose(false)}>
            <DialogTitle>{bi("Upload official crop areas", "అధికారిక పంట విస్తీర్ణాలు అప్‌లోడ్")}</DialogTitle>
            <DialogContent>
                <Typography variant="body2" sx={{ color: INK.secondary, mb: 1.5 }}>
                    {bi("Mandal-wise crop areas as published by the Department of Agriculture (Telangana Open Data). Columns: year, season, districtName, mandalName, crop, normalAreaSown, actualAreaSown (hectares). A re-upload replaces the same season, mandal and crop.",
                        "వ్యవసాయ శాఖ ప్రచురించిన మండలాల వారీ పంట విస్తీర్ణాలు (తెలంగాణ ఓపెన్ డేటా). నిలువు వరుసలు: year, season, districtName, mandalName, crop, normalAreaSown, actualAreaSown (హెక్టార్లు).")}
                </Typography>
                <Stack spacing={1.5}>
                    <Box>
                        <input ref={input} type="file" accept=".csv,text/csv" hidden onChange={onFile} />
                        <Button variant="outlined" startIcon={<CloudUploadIcon />} onClick={() => input.current?.click()}>{bi("Choose CSV file", "CSV ఫైల్ ఎంచుకోండి")}</Button>
                        {file && <Typography variant="body2" component="span" sx={{ ml: 1 }}>{file.name} · {file.table.length} {bi("rows", "వరుసలు")}</Typography>}
                    </Box>
                    {file?.error && <Alert severity="error">{file.error}</Alert>}
                    <TextField size="small" label={bi("Source", "మూలం")} value={source} onChange={e => setSource(e.target.value)} />
                    <TextField size="small" label={bi("Source link (optional)", "మూలం లింక్ (ఐచ్ఛికం)")} value={url} onChange={e => setUrl(e.target.value)} />
                    {summary && (
                        <Alert severity={unmatched.length ? "warning" : "success"} variant="outlined">
                            {bi(`${rows!.length} rows · ${summary.years.join(", ")} · ${summary.mandals} mandal(s) matched · ${summary.crops} rows with a crop CropSakshi maps`,
                                `${rows!.length} వరుసలు · ${summary.years.join(", ")} · ${summary.mandals} మండలాలు సరిపోలాయి`)}
                            {unmatched.length > 0 && <Box sx={{ mt: 0.5 }}>{bi(`Not matched (kept, but not compared): ${unmatched.slice(0, 8).join("; ")}${unmatched.length > 8 ? ` and ${unmatched.length - 8} more` : ""}`,
                                `సరిపోలనివి: ${unmatched.slice(0, 8).join("; ")}`)}</Box>}
                        </Alert>
                    )}
                </Stack>
            </DialogContent>
            <DialogActions>
                <Button onClick={() => onClose(false)}>{bi("Cancel", "రద్దు")}</Button>
                <Button variant="contained" disabled={busy || !rows?.length || !!file?.error} onClick={upload}>{bi("Upload", "అప్‌లోడ్")}</Button>
            </DialogActions>
        </Dialog>
    );
}

/** Start a wall-to-wall satellite crop area estimate for one mandal. */
export function AreaRunDialog({ onClose }: { onClose: (started: boolean) => void }) {
    const { seasons, season } = useApp();
    const notify = useNotify();
    const [seasonId, setSeasonId] = useState(season?.id ?? "");
    const [districts, setDistricts] = useState<GeoUnit[]>([]);
    const [districtId, setDistrictId] = useState("");
    const [mandals, setMandals] = useState<GeoUnit[]>([]);
    const [mandalId, setMandalId] = useState("");
    const [busy, setBusy] = useState(false);

    useEffect(() => { GeographyActions.districts().then(r => setDistricts(r.payload)).catch(notify.error); }, [notify]);
    useEffect(() => {
        setMandalId("");
        if (districtId) GeographyActions.mandals(districtId).then(r => setMandals(r.payload)).catch(notify.error); else setMandals([]);
    }, [districtId, notify]);

    const start = () => {
        setBusy(true);
        MlServiceActions.runArea(seasonId, mandalId)
            .then(r => { notify.success(r.message); onClose(true); })
            .catch(notify.error)
            .finally(() => setBusy(false));
    };

    return (
        <Dialog open fullWidth maxWidth="sm" onClose={() => onClose(false)}>
            <DialogTitle>{bi("Satellite area estimate for a mandal", "మండలానికి ఉపగ్రహ విస్తీర్ణ అంచనా")}</DialogTitle>
            <DialogContent>
                <Typography variant="body2" sx={{ color: INK.secondary, mb: 1.5 }}>
                    {bi("Covers the whole mandal, not only mapped survey numbers: it is cut into 1 ha cells on the Sentinel-2 grid, cells that are not cropland (ESA WorldCover) are left out, and each cell's season curve goes through the same crop model as the fields. Takes 20 to 60 minutes; follow it on Processing jobs.",
                        "మ్యాప్ చేసిన సర్వే నంబర్లే కాకుండా మొత్తం మండలం: 1 హెక్టారు కణాలుగా విభజించి, సాగు భూమి కాని కణాలను వదిలి, ప్రతి కణాన్ని పొలాలకు వాడే అదే పంట నమూనాతో అంచనా వేస్తుంది. 20 నుండి 60 నిమిషాలు; ప్రాసెసింగ్ జాబ్స్‌లో చూడండి.")}
                </Typography>
                <Stack spacing={1.5}>
                    <TextField select size="small" label={bi("Season", "సీజన్")} value={seasonId} onChange={e => setSeasonId(e.target.value)}>
                        {seasons.map(s => <MenuItem key={s.id} value={s.id}>{s.seasonName} {s.agriYear}</MenuItem>)}
                    </TextField>
                    <TextField select size="small" label={bi("District", "జిల్లా")} value={districtId} onChange={e => setDistrictId(e.target.value)}>
                        {districts.map(d => <MenuItem key={d.id} value={d.id}>{d.name}</MenuItem>)}
                    </TextField>
                    <TextField select size="small" label={bi("Mandal", "మండలం")} value={mandalId} disabled={!mandals.length} onChange={e => setMandalId(e.target.value)}>
                        {mandals.map(m => <MenuItem key={m.id} value={m.id}>{m.name}</MenuItem>)}
                    </TextField>
                </Stack>
            </DialogContent>
            <DialogActions>
                <Button onClick={() => onClose(false)}>{bi("Cancel", "రద్దు")}</Button>
                <Button variant="contained" disabled={busy || !seasonId || !mandalId} onClick={start}>{bi("Start", "ప్రారంభించు")}</Button>
            </DialogActions>
        </Dialog>
    );
}
