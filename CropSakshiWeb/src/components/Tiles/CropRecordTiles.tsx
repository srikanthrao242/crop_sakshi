import CloudUploadIcon from "@mui/icons-material/CloudUpload";
import DownloadIcon from "@mui/icons-material/Download";
import { Alert, Box, Button, Chip, Dialog, DialogActions, DialogContent, DialogTitle, LinearProgress, Stack, TextField, Typography } from "@mui/material";
import { DataGrid, GridColDef } from "@mui/x-data-grid";
import { ChangeEvent, useMemo, useRef, useState } from "react";
import { CropRecordActions } from "../../api/actions/Actions";
import { CropRecordBatch, CropRecordImportResult, CropRecordRow, FarmerProblem } from "../../api/Types";
import { useApp } from "../../context/AppContext";
import { useNotify } from "../../context/NotifyContext";
import { INK, STATUS } from "../Common/viz";
import { useLoad } from "../Common/useLoad";
import { csvCell, download, fmtDate, parseCsv, Stat } from "./GeographyTiles";
import { bi, srv, tr } from "../../i18n/tr";

/* Past crop records — extra training labels for the crop classifier.
 * The department already knows what grew on many survey numbers in earlier seasons (its crop booking / pahani crop
 * entries). Imported here, each record says "season S, survey number N grew crop C". The ML service can then learn from
 * the satellite curves of those past seasons (`train --include-records`) — but a model is RELEASED only on the strength
 * of officer-verified fields, never records alone. Nothing here creates bookings, verifications or predictions. */

const REQUIRED = ["season", "agri_year", "village_code", "survey_number", "crop"];
const OPTIONAL = ["subdivision", "area_ha", "sowing_date", "recorded_by"];
const TEMPLATE = [
    ["KHARIF", "2025-26", "577184", "R1", "", "COTTON", "0.40", "2025-06-18", "AEO"],
    ["KHARIF", "2025-26", "577184", "R2", "", "PADDY", "0.25", "2025-07-05", "AEO"],
    ["KHARIF", "2025-26", "577184", "R3", "", "COTTON", "0.30", "", "AEO"],
    ["KHARIF", "2025-26", "577184", "R3", "", "RED_GRAM", "0.05", "", "AEO"],
];
const BATCH = 1000;

interface Line { line: number; v: Record<string, string> }
interface Problem { line: number; message: string; kind: "skipped" | "warning" }

export function CropRecordsTile() {
    const { label, dict } = useApp();
    const notify = useNotify();
    const input = useRef<HTMLInputElement>(null);
    const [file, setFile] = useState<{ name: string; lines: Line[]; error?: string } | null>(null);
    const [sourceRef, setSourceRef] = useState("");
    const [progress, setProgress] = useState<{ done: number; total: number } | null>(null);
    const [result, setResult] = useState<{ ok: boolean; text: string } | null>(null);
    const [server, setServer] = useState<Problem[]>([]);
    const [bump, setBump] = useState(0);
    const [withdraw, setWithdraw] = useState<CropRecordBatch | null>(null);
    const batches = useLoad(() => CropRecordActions.batches().then(r => r.payload), [bump]);
    const seasonTypes = (dict.CS_SEASON_TYPE ?? []).map(d => d.code);

    const onFile = (e: ChangeEvent<HTMLInputElement>) => {
        const f = e.target.files?.[0];
        e.target.value = "";
        if (!f) return;
        setResult(null); setServer([]);
        f.text().then(text => {
            const table = parseCsv(text);
            if (!table.length) { setFile({ name: f.name, lines: [], error: "The file is empty" }); return; }
            const header = table[0].map(h => h.replace(/^﻿/, "").trim().toLowerCase());
            const missing = REQUIRED.filter(c => !header.includes(c));
            const lines = table.slice(1).filter(cells => cells.some(c => c.trim())).map((cells, i) => {
                const v: Record<string, string> = {};
                [...REQUIRED, ...OPTIONAL].forEach(c => { v[c] = header.includes(c) ? (cells[header.indexOf(c)] ?? "").trim() : ""; });
                return { line: i + 2, v };
            });
            setFile({ name: f.name, lines, error: missing.length ? `Missing column(s): ${missing.join(", ")}` : undefined });
        }).catch(notify.error);
    };

    // Browser-side checks; the server re-checks everything plus seasons, villages, survey numbers and crop names.
    const checked = useMemo(() => {
        const ok: Line[] = [], problems: Problem[] = [];
        if (!file || file.error) return { ok, problems };
        for (const l of file.lines) {
            const v = l.v;
            const msg =
                !seasonTypes.includes(v.season.toUpperCase()) ? `season '${v.season}' must be one of ${seasonTypes.join(", ")}`
                : !/^\d{4}-\d{2}$/.test(v.agri_year) ? `agri_year '${v.agri_year}' must look like 2025-26`
                : !v.village_code ? "village_code is empty"
                : !v.survey_number ? "survey_number is empty"
                : !v.crop ? "crop is empty"
                : v.area_ha && !(Number(v.area_ha) > 0) ? `area_ha '${v.area_ha}' must be a number above 0`
                : v.sowing_date && !/^\d{4}-\d{2}-\d{2}$/.test(v.sowing_date) ? `sowing_date '${v.sowing_date}' must be yyyy-mm-dd`
                : null;
            if (msg) problems.push({ line: l.line, message: msg, kind: "skipped" }); else ok.push(l);
        }
        return { ok, problems };
    }, [file, seasonTypes]);

    const stats = useMemo(() => {
        const ok = checked.ok;
        const crops = new Map<string, number>();
        ok.forEach(l => crops.set(l.v.crop.toUpperCase(), (crops.get(l.v.crop.toUpperCase()) ?? 0) + 1));
        return {
            seasons: Array.from(new Set(ok.map(l => `${l.v.season.toUpperCase()} ${l.v.agri_year}`))).sort(),
            survey: new Set(ok.map(l => `${l.v.agri_year}|${l.v.season}|${l.v.village_code}|${l.v.survey_number}|${l.v.subdivision}`)).size,
            villages: new Set(ok.map(l => l.v.village_code)).size,
            crops: Array.from(crops.entries()).sort((a, b) => b[1] - a[1]),
        };
    }, [checked]);
    const problems = [...(file?.error ? [{ line: 1, message: file.error, kind: "skipped" as const }] : []), ...checked.problems, ...server]
        .sort((a, b) => a.line - b.line);

    const runImport = async () => {
        if (!file) return;
        const toRow = (l: Line): CropRecordRow => ({
            rowNo: l.line, seasonCode: l.v.season.toUpperCase(), agriYear: l.v.agri_year, villageCode: l.v.village_code,
            surveyNumber: l.v.survey_number, subdivision: l.v.subdivision || null, crop: l.v.crop,
            areaHa: l.v.area_ha ? Number(l.v.area_ha) : null, sowingDate: l.v.sowing_date || null, recordedByRole: l.v.recorded_by || null,
        });
        // Keep all crops of one survey number in the same call so the "mixed field" warning sees them together.
        const groups = new Map<string, Line[]>();
        checked.ok.forEach(l => {
            const k = `${l.v.agri_year}|${l.v.season}|${l.v.village_code}|${l.v.survey_number}|${l.v.subdivision}`.toUpperCase();
            groups.set(k, [...(groups.get(k) ?? []), l]);
        });
        const calls: Line[][] = [];
        let cur: Line[] = [];
        groups.forEach(ls => { if (cur.length + ls.length > BATCH && cur.length) { calls.push(cur); cur = []; } cur.push(...ls); });
        if (cur.length) calls.push(cur);

        let batchId: string | null = null, added = 0, updated = 0;
        const fromServer: Problem[] = [];
        setProgress({ done: 0, total: calls.length });
        try {
            for (let i = 0; i < calls.length; i++) {
                const r: CropRecordImportResult = (await CropRecordActions.importRows(calls[i].map(toRow), sourceRef.trim(), batchId)).payload;
                batchId = r.batchId; // every call of one file shares a batch, so the upload can be withdrawn as a whole
                added += r.recordsAdded; updated += r.recordsUpdated;
                const add = (ps: FarmerProblem[], kind: Problem["kind"]) => ps.forEach(p => fromServer.push({ line: p.rowNo, message: p.message, kind }));
                add(r.skipped, "skipped"); add(r.warnings, "warning");
                setProgress({ done: i + 1, total: calls.length });
            }
            setServer(fromServer);
            const skippedN = checked.problems.length + fromServer.filter(p => p.kind === "skipped").length;
            const warnN = fromServer.filter(p => p.kind === "warning").length;
            setResult({ ok: true, text: bi(`${added} record(s) added, ${updated} updated.` + (skippedN ? ` ${skippedN} row(s) skipped.` : "") + (warnN ? ` ${warnN} warning(s) to review.` : ""),
                `${added} రికార్డులు జోడించబడ్డాయి, ${updated} నవీకరించబడ్డాయి.` + (skippedN ? ` ${skippedN} వరుసలు వదిలివేయబడ్డాయి.` : "") + (warnN ? ` ${warnN} హెచ్చరికలు చూడాలి.` : "")) });
            notify.success(tr("Crop records imported"));
        } catch (e) {
            notify.error(e);
            setResult({ ok: false, text: bi("Stopped part-way. Calls before it are saved; importing the same file again is safe (records are matched by season, survey number and crop).",
                "మధ్యలో ఆగిపోయింది. అంతకు ముందువి సేవ్ అయ్యాయి; అదే ఫైల్‌ను మళ్ళీ దిగుమతి చేయడం సురక్షితం (రికార్డులు సీజన్, సర్వే నంబర్, పంటతో సరిపోల్చబడతాయి).") });
        } finally {
            setProgress(null);
            setBump(x => x + 1);
        }
    };

    const doWithdraw = () => {
        if (!withdraw) return;
        CropRecordActions.withdraw(withdraw.batchId).then(r => { notify.success(r.message); setBump(x => x + 1); })
            .catch(notify.error).finally(() => setWithdraw(null));
    };

    const previewCols: GridColDef<Line & { id: number }>[] = [
        { field: "line", headerName: tr("Line"), width: 70 },
        { field: "season", headerName: tr("Season"), width: 150, valueGetter: p => `${p.row.v.season.toUpperCase()} ${p.row.v.agri_year}` },
        { field: "village", headerName: tr("Village code"), width: 110, valueGetter: p => p.row.v.village_code },
        { field: "sy", headerName: tr("Sy.No"), width: 90, valueGetter: p => p.row.v.subdivision ? `${p.row.v.survey_number}/${p.row.v.subdivision}` : p.row.v.survey_number },
        { field: "crop", headerName: tr("Crop"), flex: 1, minWidth: 130, valueGetter: p => label("CS_CROP", p.row.v.crop.toUpperCase()) || p.row.v.crop },
        { field: "area", headerName: tr("Area (ha)"), width: 90, valueGetter: p => p.row.v.area_ha },
        { field: "sow", headerName: tr("Sown"), width: 110, valueGetter: p => p.row.v.sowing_date },
        { field: "by", headerName: tr("Recorded by"), width: 110, valueGetter: p => p.row.v.recorded_by },
    ];
    const problemCols: GridColDef<Problem & { id: number }>[] = [
        { field: "line", headerName: tr("Line"), width: 70 },
        { field: "kind", headerName: "", width: 100, renderCell: p => (
            <Chip size="small" variant="outlined" label={p.value === "warning" ? bi("Warning", "హెచ్చరిక") : bi("Skipped", "వదిలివేయబడింది")}
                icon={<Box component="span" sx={{ width: 8, height: 8, borderRadius: "50%", bgcolor: p.value === "warning" ? STATUS.warning : STATUS.critical, ml: "8px !important" }} />} />) },
        { field: "message", headerName: tr("Problem"), flex: 1, valueGetter: p => srv(p.value) },
    ];

    return (
        <Box sx={{ width: "100%", overflow: "auto" }}>
            <Stack spacing={2} sx={{ p: 2 }}>
                <Box>
                    <Typography variant="subtitle1" sx={{ fontWeight: 600 }}>{tr("Past-season crop records (CSV): one row per survey number, season and crop")}</Typography>
                    <Typography variant="body2" sx={{ color: INK.secondary, mb: 1 }}>
                        What the department recorded as grown in an <b>earlier, finished season</b> (e.g. crop booking for Kharif 2025-26). These become extra
                        examples for training the crop model; they are <b>not</b> verifications and do not change any booking or prediction.
                        The season must exist under Seasons and have ended; villages and survey numbers must be mapped under Geography.
                        A survey number with two crops gets two rows; it is used for training only if one crop covers at least 75% of the area.
                    </Typography>
                    <Stack direction="row" sx={{ flexWrap: "wrap", gap: 0.5, mb: 1 }}>
                        {REQUIRED.map(c => <Chip key={c} size="small" label={c} sx={{ fontFamily: "monospace" }} />)}
                        {OPTIONAL.map(c => <Chip key={c} size="small" variant="outlined" label={`${c} (optional)`} sx={{ fontFamily: "monospace" }} />)}
                    </Stack>
                    <Typography variant="caption" component="div" sx={{ color: INK.secondary, mb: 1 }}>
                        season: {seasonTypes.join(" / ")} · crop: a crop code or its English / Telugu name from the crop dictionary · area_ha: hectares ·
                        sowing_date: yyyy-mm-dd · recorded_by: who made the original entry, e.g. AEO
                    </Typography>
                    <Button size="small" startIcon={<DownloadIcon />}
                        onClick={() => download("crop_records_template.csv", [["season", "agri_year", "village_code", "survey_number", "subdivision", "crop", "area_ha", "sowing_date", "recorded_by"].join(","),
                            ...TEMPLATE.map(r => r.map(csvCell).join(","))].join("\n"), "text/csv")}>
                        CSV template
                    </Button>
                </Box>

                <Stack direction={{ xs: "column", md: "row" }} spacing={2} sx={{ alignItems: { md: "center" } }}>
                    <TextField size="small" label={tr("Where these records come from")} value={sourceRef} onChange={e => setSourceRef(e.target.value)} sx={{ minWidth: 380 }}
                        placeholder={tr("e.g. DAO Nalgonda crop booking, Kharif 2025-26, letter no. …")} error={sourceRef.trim().length < 3}
                        helperText={sourceRef.trim().length < 3 ? bi("Required: kept on every record", "తప్పనిసరి: ప్రతి రికార్డులో ఉంచబడుతుంది") : " "} />
                    <input ref={input} type="file" accept=".csv,text/csv" hidden onChange={onFile} />
                    <Button variant="outlined" startIcon={<CloudUploadIcon />} onClick={() => input.current?.click()} disabled={!!progress}>{tr("Choose records file")}</Button>
                    {file && <Typography variant="body2">{file.name} · {file.lines.length.toLocaleString("en-IN")} rows read</Typography>}
                </Stack>

                {file && (
                    <>
                        <Stack direction="row" spacing={3} sx={{ flexWrap: "wrap", rowGap: 1 }}>
                            <Stat label={tr("Rows ready")} value={checked.ok.length} />
                            <Stat label={tr("Survey numbers × seasons")} value={stats.survey} />
                            <Stat label={tr("Villages")} value={stats.villages} />
                            <Stat label={tr("Rows with problems")} value={problems.filter(p => p.kind === "skipped").length}
                                tone={problems.some(p => p.kind === "skipped") ? STATUS.critical : STATUS.good} />
                        </Stack>
                        {stats.seasons.length > 0 && (
                            <Typography variant="body2" sx={{ color: INK.secondary }}>
                                {stats.seasons.join(", ")} · {stats.crops.slice(0, 8).map(([c, n]) => `${label("CS_CROP", c) || c} ${n}`).join(" · ")}
                                {stats.crops.length > 8 ? ` · +${stats.crops.length - 8} more` : ""}
                            </Typography>
                        )}
                        {problems.length > 0 && (
                            <Box>
                                <Typography variant="body2" sx={{ fontWeight: 600, mb: 0.5 }}>{tr("Skipped rows are not imported; fix the file and import it again (safe to repeat). Warnings are imported but worth checking.")}</Typography>
                                <DataGrid rows={problems.map((p, i) => ({ ...p, id: i }))} columns={problemCols} density="compact" hideFooter sx={{ height: 200 }} />
                            </Box>
                        )}
                        <DataGrid rows={checked.ok.map((l, i) => ({ ...l, id: i }))} columns={previewCols} density="compact" sx={{ height: 320 }}
                            pageSizeOptions={[25, 50, 100]} initialState={{ pagination: { paginationModel: { pageSize: 25 } } }} />
                        <Stack direction="row" spacing={2} alignItems="center">
                            <Button variant="contained" disabled={!checked.ok.length || sourceRef.trim().length < 3 || !!progress} onClick={runImport}>
                                Import {checked.ok.length.toLocaleString("en-IN")} record(s)
                            </Button>
                            {progress && <Box sx={{ flex: 1, maxWidth: 300 }}><LinearProgress variant="determinate" value={(100 * progress.done) / progress.total} /></Box>}
                        </Stack>
                        {result && <Alert severity={result.ok ? "success" : "error"}>{result.text}</Alert>}
                    </>
                )}

                <Box>
                    <Typography variant="subtitle1" sx={{ fontWeight: 600 }}>{tr("Uploads")}</Typography>
                    <Typography variant="body2" sx={{ color: INK.secondary, mb: 1 }}>
                        {bi("Next: on Processing jobs, run the satellite update for each past season so the model has imagery for these fields, then train the model with “Past crop records” ticked. Withdraw an upload if the file turns out to be wrong; the records are removed and the next training won't use them.",
                            "తర్వాత: ప్రాసెసింగ్ పనులు పేజీలో ప్రతి గత సీజన్‌కు ఉపగ్రహ నవీకరణ నడపండి (ఈ పొలాలకు చిత్రాలు వస్తాయి), ఆపై “గత పంట రికార్డులు” ఎంచుకుని మోడల్‌కు శిక్షణ ఇవ్వండి. ఫైల్ తప్పని తేలితే అప్‌లోడ్‌ను ఉపసంహరించండి; ఆ రికార్డులు తొలగించబడతాయి, తదుపరి శిక్షణలో వాడబడవు.")}
                    </Typography>
                    {batches.loading && <LinearProgress />}
                    {!batches.loading && !(batches.data ?? []).length && <Typography variant="body2" sx={{ color: INK.muted }}>{tr("No records imported yet.")}</Typography>}
                    <Stack spacing={1}>
                        {(batches.data ?? []).map(b => (
                            <Stack key={b.batchId} direction={{ xs: "column", sm: "row" }} spacing={1} sx={{ border: `1px solid ${INK.grid}`, borderRadius: 1, p: 1.5, alignItems: { sm: "center" } }}>
                                <Box sx={{ flex: 1 }}>
                                    <Typography variant="body2" sx={{ fontWeight: 600 }}>{b.sourceReference}</Typography>
                                    <Typography variant="caption" sx={{ color: INK.secondary }}>
                                        {b.seasons.join(", ")} · {bi(`${b.records.toLocaleString("en-IN")} record(s) on ${b.surveyNumbers.toLocaleString("en-IN")} survey number(s) in ${b.villages} village(s)`,
                                            `${b.villages} గ్రామాల్లో ${b.surveyNumbers.toLocaleString("en-IN")} సర్వే నంబర్లపై ${b.records.toLocaleString("en-IN")} రికార్డులు`)}
                                        · {b.importedBy ?? "?"} · {fmtDate(b.importedAt)}
                                    </Typography>
                                </Box>
                                <Button size="small" color="warning" onClick={() => setWithdraw(b)}>{tr("Withdraw")}</Button>
                            </Stack>
                        ))}
                    </Stack>
                </Box>
            </Stack>
            {withdraw && (
                <Dialog open onClose={() => setWithdraw(null)}>
                    <DialogTitle>{tr("Withdraw this upload?")}</DialogTitle>
                    <DialogContent>
                        <Typography variant="body2">
                            {withdraw.records} record(s) from “{withdraw.sourceReference}” will be deleted. Models already trained on them are not changed;
                            the next training won't use them. You can import the file again later.
                        </Typography>
                    </DialogContent>
                    <DialogActions>
                        <Button onClick={() => setWithdraw(null)}>{tr("Cancel")}</Button>
                        <Button color="warning" variant="contained" onClick={doWithdraw}>{tr("Withdraw")}</Button>
                    </DialogActions>
                </Dialog>
            )}
        </Box>
    );
}
