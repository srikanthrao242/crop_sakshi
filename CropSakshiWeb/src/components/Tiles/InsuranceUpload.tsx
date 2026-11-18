import CloudUploadIcon from "@mui/icons-material/CloudUpload";
import DownloadIcon from "@mui/icons-material/Download";
import { Alert, Box, Button, Checkbox, Chip, Dialog, DialogActions, DialogContent, DialogTitle, FormControlLabel, Stack, TextField, Typography } from "@mui/material";
import { DataGrid, GridColDef } from "@mui/x-data-grid";
import { ChangeEvent, useMemo, useRef, useState } from "react";
import { InsightActions } from "../../api/actions/Actions";
import { FarmerProblem, InsuranceFileRow } from "../../api/Types";
import { useApp } from "../../context/AppContext";
import { useNotify } from "../../context/NotifyContext";
import { INK, STATUS } from "../Common/viz";
import { csvCell, download, parseCsv } from "./GeographyTiles";
import { bi, srv, tr } from "../../i18n/tr";

/* Insurance declarations from the insurer / scheme portal: one row per policy (survey number, crop insured, area).
 * The Insurance integrity report then compares each declaration with the register and the mapped field. */

const REQUIRED = ["village_code", "survey_number", "scheme", "policy_ref", "crop", "insured_area_ha", "declared_on"];
const OPTIONAL = ["subdivision", "insured_name", "sum_insured"];
// SIMULATED example for Kokkirala Gouraram: two honest policies and three that the check should flag.
const SAMPLE = [
    ["577184", "R1", "", "PMFBY", "SIM-KHF26-0001", "Sample Farmer 01", "COTTON", "0.07", "45000", "2026-07-15"],
    ["577184", "R2", "", "PMFBY", "SIM-KHF26-0002", "Sample Farmer 01", "PADDY", "0.07", "40000", "2026-07-15"],
    ["577184", "R5", "", "PMFBY", "SIM-KHF26-0003", "Sample Farmer 05", "COTTON", "0.15", "45000", "2026-07-20"],
    ["577184", "R6", "", "PMFBY", "SIM-KHF26-0004", "Sample Farmer 06", "MAIZE", "0.45", "60000", "2026-07-22"],
    ["577184", "R4", "", "PMFBY", "SIM-KHF26-0005", "", "PADDY", "0.10", "40000", "2026-07-25"],
];

interface Line { line: number; v: Record<string, string> }

export function InsuranceUploadDialog({ onClose }: { onClose: (changed: boolean) => void }) {
    const { season } = useApp();
    const notify = useNotify();
    const input = useRef<HTMLInputElement>(null);
    const [file, setFile] = useState<{ name: string; lines: Line[]; error?: string } | null>(null);
    const [source, setSource] = useState("");
    const [simulated, setSimulated] = useState(true);
    const [busy, setBusy] = useState(false);
    const [result, setResult] = useState<{ text: string; problems: (FarmerProblem & { kind: string })[] } | null>(null);

    const onFile = (e: ChangeEvent<HTMLInputElement>) => {
        const f = e.target.files?.[0];
        e.target.value = "";
        if (!f) return;
        setResult(null);
        f.text().then(text => {
            const table = parseCsv(text);
            const header = (table[0] ?? []).map(h => h.replace(/^﻿/, "").trim().toLowerCase());
            const missing = REQUIRED.filter(c => !header.includes(c));
            const lines = table.slice(1).filter(c => c.some(x => x.trim())).map((cells, i) => {
                const v: Record<string, string> = {};
                [...REQUIRED, ...OPTIONAL].forEach(c => { v[c] = header.includes(c) ? (cells[header.indexOf(c)] ?? "").trim() : ""; });
                return { line: i + 2, v };
            });
            setFile({ name: f.name, lines, error: missing.length ? `Missing column(s): ${missing.join(", ")}` : undefined });
            if (/sim/i.test(f.name)) setSimulated(true);
        }).catch(notify.error);
    };

    const local = useMemo(() => (file?.lines ?? []).map(l => {
        const v = l.v;
        const msg = !v.village_code || !v.survey_number ? "village_code and survey_number are required"
            : !v.policy_ref ? "policy_ref is empty" : !v.crop ? "crop is empty"
            : !(Number(v.insured_area_ha) > 0) ? `insured_area_ha '${v.insured_area_ha}' must be above 0`
            : !/^\d{4}-\d{2}-\d{2}$/.test(v.declared_on) ? `declared_on '${v.declared_on}' must be yyyy-mm-dd` : null;
        return { l, msg };
    }), [file]);
    const ok = local.filter(x => !x.msg).map(x => x.l);

    const upload = () => {
        if (!season) return;
        const rows: InsuranceFileRow[] = ok.map(l => ({
            rowNo: l.line, villageCode: l.v.village_code, surveyNumber: l.v.survey_number, subdivision: l.v.subdivision || null,
            scheme: l.v.scheme || "PMFBY", policyRef: l.v.policy_ref, insuredName: l.v.insured_name || null, crop: l.v.crop,
            insuredAreaHa: Number(l.v.insured_area_ha), sumInsured: l.v.sum_insured ? Number(l.v.sum_insured) : null, declaredOn: l.v.declared_on,
        }));
        setBusy(true);
        InsightActions.insuranceUpload({ seasonId: season.id, rows, source: source.trim(), isSimulated: simulated })
            .then(r => {
                const p = r.payload;
                const problems = [
                    ...local.filter(x => x.msg).map(x => ({ rowNo: x.l.line, message: x.msg!, kind: "Skipped" })),
                    ...p.skipped.map(x => ({ ...x, kind: "Skipped" })), ...p.warnings.map(x => ({ ...x, kind: "Warning" })),
                ].sort((a, b) => a.rowNo - b.rowNo);
                const nSkip = problems.filter(x => x.kind === "Skipped").length, nWarn = problems.filter(x => x.kind === "Warning").length;
                setResult({ text: bi(`${p.added} declaration(s) added, ${p.updated} updated`, `${p.added} ప్రకటనలు జోడించబడ్డాయి, ${p.updated} నవీకరించబడ్డాయి`)
                    + (problems.length ? bi(`; ${nSkip} skipped, ${nWarn} warning(s)`, `; ${nSkip} వదిలివేయబడ్డాయి, ${nWarn} హెచ్చరికలు`) : ""), problems });
                notify.success(r.message);
            }).catch(notify.error).finally(() => setBusy(false));
    };

    const cols: GridColDef<{ id: number; rowNo: number; message: string; kind: string }>[] = [
        { field: "rowNo", headerName: tr("Line"), width: 70 },
        { field: "kind", headerName: "", width: 100, renderCell: p => (
            <Chip size="small" variant="outlined" label={p.value === "Warning" ? bi("Warning", "హెచ్చరిక") : bi("Skipped", "వదిలివేయబడింది")}
                icon={<Box component="span" sx={{ width: 8, height: 8, borderRadius: "50%", bgcolor: p.value === "Warning" ? STATUS.warning : STATUS.critical, ml: "8px !important" }} />} />) },
        { field: "message", headerName: tr("Problem"), flex: 1, valueGetter: p => srv(p.value) },
    ];

    return (
        <Dialog open onClose={() => onClose(!!result)} fullWidth maxWidth="md">
            <DialogTitle>{bi("Upload insurance declarations", "బీమా ప్రకటనలు అప్‌లోడ్")} · {bi(season?.seasonName ?? "", season?.seasonNameTe || season?.seasonName || "")} {season?.agriYear}</DialogTitle>
            <DialogContent>
                <Stack spacing={2} sx={{ mt: 1 }}>
                    <Typography variant="body2" sx={{ color: INK.secondary }}>
                        {tr("The insurer's or scheme portal's list of policies: which crop and how much area each farmer insured on which survey number. Each declaration is then compared with the crop register and the mapped field. A mismatch is a reason to check, not proof of fraud.")}
                    </Typography>
                    <Stack direction="row" sx={{ flexWrap: "wrap", gap: 0.5 }}>
                        {REQUIRED.map(c => <Chip key={c} size="small" label={c} sx={{ fontFamily: "monospace" }} />)}
                        {OPTIONAL.map(c => <Chip key={c} size="small" variant="outlined" label={bi(`${c} (optional)`, `${c} (ఐచ్ఛికం)`)} sx={{ fontFamily: "monospace" }} />)}
                    </Stack>
                    <Box>
                        <Button size="small" startIcon={<DownloadIcon />} onClick={() => download("insurance_SIMULATED_kokkirala.csv",
                            [["village_code", "survey_number", "subdivision", "scheme", "policy_ref", "insured_name", "crop", "insured_area_ha", "sum_insured", "declared_on"].join(","),
                                ...SAMPLE.map(r => r.map(csvCell).join(","))].join("\n"), "text/csv")}>
                            {tr("SIMULATED sample (Kokkirala Gouraram)")}
                        </Button>
                        <Typography variant="caption" sx={{ color: INK.muted, ml: 1 }}>
                            {tr("R2 insured as paddy (verified cotton), R6 at 0.45 ha (field 0.20 ha), R4 as paddy (satellite: cotton)")}
                        </Typography>
                    </Box>
                    <Stack direction={{ xs: "column", sm: "row" }} spacing={2} alignItems={{ sm: "center" }}>
                        <TextField size="small" label={tr("Where this file comes from")} value={source} onChange={e => setSource(e.target.value)} sx={{ minWidth: 320 }}
                            placeholder={tr("e.g. PMFBY portal export, Nalgonda, 1 Aug 2026")} error={source.trim().length < 3} />
                        <FormControlLabel control={<Checkbox checked={simulated} onChange={e => setSimulated(e.target.checked)} />} label={tr("Simulated / test data")} />
                        <input ref={input} type="file" accept=".csv,text/csv" hidden onChange={onFile} />
                        <Button variant="outlined" startIcon={<CloudUploadIcon />} onClick={() => input.current?.click()}>{tr("Choose file")}</Button>
                    </Stack>
                    {file && <Typography variant="body2">{file.name} · {bi(`${file.lines.length} row(s) · ${ok.length} ready`, `${file.lines.length} వరుసలు · ${ok.length} సిద్ధం`)}</Typography>}
                    {file?.error && <Alert severity="error">{srv(file.error)}</Alert>}
                    {!simulated && <Alert severity="info">{tr("Real declarations: make sure the data agreement allows this use. Names are shown only to officers in the area.")}</Alert>}
                    {result && <Alert severity="success">{result.text}</Alert>}
                    {result && result.problems.length > 0 && (
                        <DataGrid rows={result.problems.map((p, i) => ({ ...p, id: i }))} columns={cols} density="compact" hideFooter sx={{ height: 200 }} />
                    )}
                </Stack>
            </DialogContent>
            <DialogActions>
                <Button onClick={() => onClose(!!result)}>{result ? tr("Close") : tr("Cancel")}</Button>
                <Button variant="contained" disabled={busy || !!result || !file || !!file.error || !ok.length || source.trim().length < 3} onClick={upload}>
                    {bi(`Upload ${ok.length || ""} declaration(s)`, `${ok.length || ""} ప్రకటనలు అప్‌లోడ్`)}
                </Button>
            </DialogActions>
        </Dialog>
    );
}
