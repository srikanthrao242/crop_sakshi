import { Box, Button, Checkbox, Divider, LinearProgress, Dialog, DialogActions, DialogContent, DialogTitle, FormControlLabel, List, ListItemButton, ListItemText, MenuItem, Stack, Switch, TextField, Typography } from "@mui/material";
import { DataGrid, GridColDef, GridPaginationModel } from "@mui/x-data-grid";
import { useCallback, useEffect, useState } from "react";
import { DictionaryActions, PermissionActions, PredictionActions, SatelliteActions } from "../../api/actions/Actions";
import { AuditEntry, DictionaryEntry, JobDto, ModelVersion, TrainingReadiness } from "../../api/Types";
import { Chip } from "@mui/material";
import { INK, STATUS } from "../Common/viz";
import { useApp } from "../../context/AppContext";
import { useAuth } from "../../context/AuthContext";
import { useNotify } from "../../context/NotifyContext";
import { useLoad } from "../Common/useLoad";
import { MlRunPanel } from "./MlRunPanel";
import { bi, srv, tr } from "../../i18n/tr";

export function RolesTile() {
    const { lang } = useApp();
    const { has } = useAuth();
    const notify = useNotify();
    const groups = useLoad(() => PermissionActions.groups().then(r => r.payload), []);
    const all = useLoad(() => PermissionActions.all().then(r => r.payload), []);
    const [groupId, setGroupId] = useState<string | null>(null);
    const [granted, setGranted] = useState<Set<string>>(new Set());
    useEffect(() => {
        if (groupId) PermissionActions.ofGroup(groupId).then(r => setGranted(new Set(r.payload.map(p => p.id)))).catch(notify.error);
    }, [groupId, notify.error]);
    const toggle = (pid: string) => {
        const on = granted.has(pid);
        (on ? PermissionActions.remove(groupId!, pid) : PermissionActions.assign(groupId!, pid))
            .then(() => setGranted(g => { const n = new Set(g); if (on) n.delete(pid); else n.add(pid); return n; }))
            .catch(notify.error);
    };
    return (
        <Box sx={{ display: "flex", width: "100%" }}>
            <List dense sx={{ width: 240, borderRight: "1px solid #e6e5e0", overflow: "auto" }}>
                {(groups.data ?? []).map(g => (
                    <ListItemButton key={g.id} selected={g.id === groupId} onClick={() => setGroupId(g.id)}>
                        <ListItemText primary={lang === "te" && g.displayNameTe ? g.displayNameTe : g.displayName} secondary={g.code} />
                    </ListItemButton>
                ))}
            </List>
            <Box sx={{ flex: 1, p: 1, overflow: "auto", columns: "260px" }}>
                {!groupId && <Typography sx={{ color: "text.secondary" }}>{tr("Select a role")}</Typography>}
                {groupId && (all.data ?? []).map(p => (
                    <FormControlLabel key={p.id} sx={{ display: "flex", breakInside: "avoid" }} label={<span title={p.code}>{p.displayName}</span>}
                        control={<Checkbox size="small" checked={granted.has(p.id)} disabled={!has("CS_EDIT_PERMISSIONS")} onChange={() => toggle(p.id)} />} />
                ))}
            </Box>
        </Box>
    );
}

export function DictionaryTile() {
    const { has } = useAuth();
    const notify = useNotify();
    const types = useLoad(() => DictionaryActions.types().then(r => r.payload), []);
    const [typeCode, setTypeCode] = useState("CS_CROP");
    const [reload, setReload] = useState(0);
    const entries = useLoad(() => DictionaryActions.byCodes([typeCode], true).then(r => r.payload[typeCode] ?? []), [typeCode, reload]);
    const [edit, setEdit] = useState<Partial<DictionaryEntry> | null>(null);
    const save = () => {
        const e = edit!;
        const op = e.id
            ? DictionaryActions.update({ id: e.id, displayName: e.displayName!, displayNameTe: e.displayNameTe, description: e.description ?? e.displayName!, sortOrder: e.sortOrder ?? 0, active: e.active ?? true })
            : DictionaryActions.create({ typeCode, code: e.code!, displayName: e.displayName!, displayNameTe: e.displayNameTe, description: e.description, sortOrder: e.sortOrder });
        op.then(r => { notify.success(r.message); setEdit(null); setReload(x => x + 1); }).catch(notify.error);
    };
    const cols: GridColDef<DictionaryEntry>[] = [
        { field: "code", headerName: tr("Code"), width: 170 },
        { field: "displayName", headerName: tr("English"), flex: 1 },
        { field: "displayNameTe", headerName: "తెలుగు", flex: 1 },
        { field: "sortOrder", headerName: tr("Order"), width: 80 },
        { field: "active", headerName: tr("Active"), width: 80, type: "boolean" },
    ];
    return (
        <Box sx={{ width: "100%", display: "flex", flexDirection: "column" }}>
            <Stack direction="row" spacing={1} sx={{ p: 1 }}>
                <TextField size="small" select label={tr("Dictionary")} value={typeCode} onChange={e => setTypeCode(e.target.value)} sx={{ minWidth: 260 }}>
                    {(types.data ?? []).map(d => <MenuItem key={d.code} value={d.code}>{d.displayName ?? d.code}</MenuItem>)}
                </TextField>
                {has("CS_EDIT_DICTIONARY") && <Button variant="contained" onClick={() => setEdit({ active: true, sortOrder: 100 })}>{tr("Add")}</Button>}
            </Stack>
            <DataGrid sx={{ border: 0 }} rows={entries.data ?? []} columns={cols} loading={entries.loading} density="compact" hideFooter
                onRowClick={p => has("CS_EDIT_DICTIONARY") && setEdit(p.row)} />
            {edit && (
                <Dialog open onClose={() => setEdit(null)} fullWidth maxWidth="xs">
                    <DialogTitle>{edit.id ? bi("Edit entry", "అంశం మార్చు") : bi("New entry", "కొత్త అంశం")}</DialogTitle>
                    <DialogContent>
                        <Stack spacing={2} sx={{ mt: 1 }}>
                            <TextField label={tr("Code")} value={edit.code ?? ""} disabled={!!edit.id} onChange={e => setEdit({ ...edit, code: e.target.value })} />
                            <TextField label={tr("English")} value={edit.displayName ?? ""} onChange={e => setEdit({ ...edit, displayName: e.target.value })} />
                            <TextField label="తెలుగు" value={edit.displayNameTe ?? ""} onChange={e => setEdit({ ...edit, displayNameTe: e.target.value })} />
                            <TextField label={tr("Order")} type="number" value={edit.sortOrder ?? 0} onChange={e => setEdit({ ...edit, sortOrder: Number(e.target.value) })} />
                            {edit.id && <FormControlLabel control={<Switch checked={edit.active ?? true} onChange={e => setEdit({ ...edit, active: e.target.checked })} />} label={tr("Active")} />}
                        </Stack>
                    </DialogContent>
                    <DialogActions><Button onClick={() => setEdit(null)}>{tr("Cancel")}</Button><Button variant="contained" onClick={save}>{tr("Save")}</Button></DialogActions>
                </Dialog>
            )}
        </Box>
    );
}

export function AuditTile() {
    const [page, setPage] = useState<GridPaginationModel>({ page: 0, pageSize: 50 });
    const { data, loading } = useLoad(() => PermissionActions.audit(undefined, page.pageSize, page.page * page.pageSize), [page]);
    const cols: GridColDef<AuditEntry>[] = [
        { field: "occurredAt", headerName: tr("When"), width: 180, valueFormatter: p => new Date(p.value as string).toLocaleString("en-IN") },
        { field: "actorName", headerName: tr("Who"), width: 180 },
        { field: "action", headerName: tr("Action"), width: 180 },
        { field: "entity", headerName: tr("Entity"), width: 150 },
        { field: "detail", headerName: tr("Detail"), flex: 1, valueGetter: p => JSON.stringify(p.value) },
    ];
    return <DataGrid sx={{ border: 0, width: "100%" }} rows={data?.payload ?? []} columns={cols} loading={loading} density="compact"
        paginationMode="server" rowCount={data?.totalCount ?? 0} paginationModel={page} onPaginationModelChange={setPage} pageSizeOptions={[50, 100]} />;
}

const JOB_COLOR: Record<string, string> = { SUCCEEDED: STATUS.good, RUNNING: STATUS.warning, QUEUED: STATUS.neutral, FAILED: STATUS.critical };
const fmt = (v?: string) => (v ? new Date(v).toLocaleString("en-IN") : "");
/** Readable names for the counters a satellite/ML run stores in processing_job.result (unknown keys show as-is). */
const RESULT_KEY: Record<string, [string, string]> = {
    sites: ["sites", "ప్రాంతాలు"], sitesFailed: ["sites failed", "విఫలమైన ప్రాంతాలు"], parcels: ["fields", "పొలాలు"],
    features: ["field readings", "పొలం రీడింగ్‌లు"], written: ["predictions written", "నమోదైన అంచనాలు"],
    scenes: ["scenes", "చిత్రాలు"], scenesFound: ["scenes found", "దొరికిన చిత్రాలు"], scenesProcessed: ["scenes read", "చదివిన చిత్రాలు"],
    scenesFailed: ["scenes failed", "విఫలమైన చిత్రాలు"], radarScenes: ["radar scenes", "రాడార్ చిత్రాలు"],
    radarScenesFound: ["radar scenes found", "దొరికిన రాడార్ చిత్రాలు"], radarScenesProcessed: ["radar scenes read", "చదివిన రాడార్ చిత్రాలు"],
    radarScenesFailed: ["radar scenes failed", "విఫలమైన రాడార్ చిత్రాలు"], radarSitesFailed: ["radar sites failed", "విఫలమైన రాడార్ ప్రాంతాలు"],
    radarFeatures: ["radar readings", "రాడార్ రీడింగ్‌లు"], reviewTasksCreated: ["review tasks", "సమీక్ష పనులు"],
    stressAlerts: ["stress alerts", "ఒత్తిడి సంకేతాలు"], stressAlertsNew: ["new stress alerts", "కొత్త ఒత్తిడి సంకేతాలు"],
    areaAlerts: ["area alerts", "ప్రాంత సంకేతాలు"], areaAlertsNew: ["new area alerts", "కొత్త ప్రాంత సంకేతాలు"],
    mandal: ["mandal", "మండలం"], cellsCropland: ["cropland cells", "సాగు భూమి గళ్ళు"], cellsNotCropland: ["non-cropland cells", "సాగు కాని గళ్ళు"],
    cellsInsufficient: ["cells without enough images", "తగిన చిత్రాలు లేని గళ్ళు"], cropHa: ["crop area (ha)", "పంట విస్తీర్ణం (హె.)"],
    tile: ["tile", "టైల్"], runId: ["run", "రన్"], byStatus: ["by status", "స్థితి వారీగా"], byCrop: ["by crop", "పంట వారీగా"],
};
const resultKey = (k: string) => (RESULT_KEY[k] ? bi(RESULT_KEY[k][0], RESULT_KEY[k][1]) : k);
const summarise = (j: JobDto) => {
    if (j.error) return srv(j.error.split("\n")[0]);
    const r = j.result ?? {};
    const parts = Object.entries(r).filter(([k, v]) => k !== "runId" && (typeof v !== "object" || v === null)).map(([k, v]) => `${resultKey(k)}: ${v}`);
    for (const k of ["byStatus", "byCrop"]) if (r[k]) parts.push(`${resultKey(k)}: ${Object.entries(r[k] as Record<string, number>).map(([a, b]) => `${a} ${b}`).join(", ")}`);
    return parts.join(" · ");
};

/** Geo/ML processing runs recorded by CropSakshiML (processing_job) and the registered model versions. */
/** Training readiness: are there enough labelled crops to train a model? Labels grow through fieldwork (AEO inspections,
 *  MAO resolutions), imported past-season records and farmer confirmations - satellite runs never add any.
 *  Three tiers, each including the one before; release is always graded on the officer-verified fields only. */
function TrainingReadinessCard({ r }: { r: TrainingReadiness }) {
    const { label } = useApp();
    const line = (text: string, ok: boolean) => (
        <Stack direction="row" spacing={0.75} alignItems="center">
            <Box component="span" sx={{ width: 8, height: 8, borderRadius: "50%", bgcolor: ok ? STATUS.good : STATUS.neutral, flexShrink: 0 }} />
            <Typography variant="caption">{text}</Typography>
        </Stack>
    );
    const headline = r.ready ? bi("Ready to train on verified fields", "ధృవీకరించిన పొలాలపై శిక్షణకు సిద్ధం")
        : r.readyWithRecords ? bi("Ready if past crop records are included (tick “Past crop records”)", "పాత పంట రికార్డులు కలిపితే సిద్ధం (“గత పంట రికార్డులు” ఎంచుకోండి)")
        : r.readyWithFarmer ? bi("Ready only if records and farmer confirmations are included", "రికార్డులు మరియు రైతు నిర్ధారణలు కలిపితేనే సిద్ధం")
        : bi("Not enough labelled fields yet", "ఇంకా సరిపడా ధృవీకరించిన పొలాలు లేవు");
    return (
        <Box sx={{ pb: 1.5 }}>
            <Typography variant="overline" sx={{ color: INK.secondary }}>{tr("Training readiness")}</Typography>
            <Typography variant="body2" sx={{ fontWeight: 600 }}>{headline}</Typography>
            <Typography variant="caption" component="div" sx={{ color: INK.secondary, mb: 1 }}>
                {bi(`${r.officerVerified} field(s) verified by AEO/MAO in ${r.villages} village(s) · ${r.fromRecords} more from past records · ${r.farmerConfirmed} confirmed only by the farmer`,
                    `${r.villages} గ్రామాల్లో AEO/MAO ధృవీకరించిన ${r.officerVerified} పొలాలు · పాత రికార్డుల నుండి మరో ${r.fromRecords} · రైతు మాత్రమే నిర్ధారించినవి ${r.farmerConfirmed}`)}
            </Typography>
            <Stack spacing={0.25} sx={{ mb: 1 }}>
                {line(bi(`${r.cropsReady} of 2 crops with ≥ ${r.minPerCrop} verified fields (${r.cropsReadyWithRecords} with records)`, `≥ ${r.minPerCrop} ధృవీకరించిన పొలాలున్న పంటలు: 2 లో ${r.cropsReady} (రికార్డులతో ${r.cropsReadyWithRecords})`), r.cropsReady >= 2)}
                {line(bi(`${r.villages} of ${r.minVillages} villages verified (${r.villagesWithRecords} with records); the model is tested on villages it hasn't seen`, `ధృవీకరించిన గ్రామాలు: ${r.minVillages} లో ${r.villages} (రికార్డులతో ${r.villagesWithRecords}); నమూనా చూడని గ్రామాలపై పరీక్షించబడుతుంది`), r.villages >= r.minVillages)}
            </Stack>
            {(r.bySeasonType ?? []).length > 0 && (
                <Box sx={{ mb: 1 }}>
                    <Typography variant="caption" component="div" sx={{ fontWeight: 600 }}>{bi("Per season type (each gets its own models)", "సీజన్ రకం వారీగా (ప్రతిదానికి వేరే మోడళ్లు)")}</Typography>
                    <Stack spacing={0.25}>
                        {r.bySeasonType!.map(st => line(
                            bi(`${label("CS_SEASON_TYPE", st.seasonType)}: ${st.officerVerified} verified + ${st.fromRecords} records · ${st.cropsReadyWithRecords} crop(s) ready · ${st.villagesWithRecords} villages`,
                               `${label("CS_SEASON_TYPE", st.seasonType)}: ${st.officerVerified} ధృవీకరించినవి + ${st.fromRecords} రికార్డులు · సిద్ధమైన పంటలు ${st.cropsReadyWithRecords} · ${st.villagesWithRecords} గ్రామాలు`),
                            st.readyWithRecords))}
                    </Stack>
                    <Typography variant="caption" component="div" sx={{ color: INK.muted }}>
                        {bi("A season type without enough labels gets no model: its fields go to officers, and their verifications train the first one.",
                            "సరిపడా లేబుళ్లు లేని సీజన్ రకానికి మోడల్ ఉండదు: దాని పొలాలు అధికారులకు వెళ్తాయి, వారి ధృవీకరణలతో మొదటి మోడల్ తయారవుతుంది.")}
                    </Typography>
                </Box>
            )}
            {r.crops.length === 0
                ? <Typography variant="caption" component="div" sx={{ color: INK.muted }}>{tr("No labelled crops yet. Labels come from AEO inspections, MAO resolutions, past crop records and farmer confirmations, never from satellite runs.")}</Typography>
                : r.crops.map(c => (
                    <Box key={c.cropCode} sx={{ mb: 0.75 }}>
                        <Stack direction="row" justifyContent="space-between">
                            <Typography variant="caption" sx={{ fontWeight: 600 }}>{label("CS_CROP", c.cropCode)}</Typography>
                            <Typography variant="caption" sx={{ fontVariantNumeric: "tabular-nums" }}>
                                {c.officerVerified}/{r.minPerCrop}{c.fromRecords ? bi(` (+${c.fromRecords} records)`, ` (+${c.fromRecords} రికార్డులు)`) : ""}{c.farmerConfirmed ? bi(` (+${c.farmerConfirmed} farmer)`, ` (+${c.farmerConfirmed} రైతు)`) : ""} · {c.villagesWithFarmer} {bi("vill.", "గ్రా.")}
                            </Typography>
                        </Stack>
                        <LinearProgress variant="determinate" value={Math.min(100, (100 * c.officerVerified) / r.minPerCrop)} sx={{ height: 5, borderRadius: 3 }} />
                    </Box>
                ))}
            <Typography variant="caption" component="div" sx={{ color: INK.muted, mt: 1 }}>
                {tr("Minimum to run training. Records and farmer reports help the model learn, but it is released only if, on officer-verified fields in villages it hasn't seen,")}
                {" "}macro-F1 ≥ {r.releaseMacroF1} · recall ≥ {r.releaseMinRecall} ({tr("every crop, with ≥ 5 verified fields per crop")}).
            </Typography>
            <Divider sx={{ mt: 1.5 }} />
        </Box>
    );
}

/** Which crops each season type's model knows, and which it can learn next: a crop joins the model at the next
 *  training once it has minPerCrop labelled fields from minVillages villages (train.py). Nothing here is a setting;
 *  it makes the existing rule visible, so a crop the model has never seen (e.g. soybean) reads as "not yet", not "wrong". */
function CropListCard({ r, models }: { r: TrainingReadiness; models: ModelVersion[] }) {
    const { label, dict } = useApp();
    // Every season type, including one with no labels yet (Summer): it shows "no model yet" rather than disappearing.
    const labelled = r.bySeasonType ?? [];
    const types = [...labelled, ...(dict["CS_SEASON_TYPE"] ?? []).map(e => e.code).filter(code => !labelled.some(s => s.seasonType === code))
        .map(code => ({ seasonType: code, crops: [] as TrainingReadiness["crops"] }))];
    if (types.length === 0) return null;
    const modelFor = (st: string) => {
        const newest = (name: string) => models.filter(m => m.name === name).sort((a, b) => b.createdAt.localeCompare(a.createdAt))[0];
        return newest(`cropsakshi-rf-${st.toLowerCase()}`) ?? (st === "KHARIF" ? newest("cropsakshi-phenology-rules") : undefined);
    };
    const notCrops = new Set(["FALLOW", "OTHER"]);
    const allCrops = (dict["CS_CROP"] ?? []).map(e => e.code).filter(c => !notCrops.has(c));
    const chip = (code: string, known: boolean) => (
        <Chip key={code} size="small" variant={known ? "filled" : "outlined"} label={label("CS_CROP", code)}
            sx={{ mr: 0.5, mb: 0.5, ...(known ? { bgcolor: "#E3F1E5", color: "#1F5F2E" } : {}) }} />
    );
    return (
        <Box sx={{ pb: 1.5 }}>
            <Typography variant="overline" sx={{ color: INK.secondary }}>{bi("Crops the model knows", "మోడల్‌కు తెలిసిన పంటలు")}</Typography>
            {types.map(st => {
                const m = modelFor(st.seasonType);
                const known = (m?.cropClasses ?? []).filter(c => !notCrops.has(c));
                const waiting = (st.crops ?? []).filter(c => !known.includes(c.cropCode) && !notCrops.has(c.cropCode));
                const labelled = new Set((st.crops ?? []).map(c => c.cropCode));
                const none = allCrops.filter(c => !known.includes(c) && !labelled.has(c));
                return (
                    <Box key={st.seasonType} sx={{ mb: 1.25 }}>
                        <Typography variant="caption" component="div" sx={{ fontWeight: 600 }}>
                            {label("CS_SEASON_TYPE", st.seasonType)}{m ? ` · ${m.name} ${m.version}` : bi(" · no model yet", " · ఇంకా మోడల్ లేదు")}
                        </Typography>
                        <Box sx={{ mt: 0.5 }}>{known.length ? known.map(c => chip(c, true))
                            : <Typography variant="caption" sx={{ color: INK.muted }}>{bi("none yet: fields go to officers", "ఇంకా లేవు: పొలాలు అధికారులకు వెళ్తాయి")}</Typography>}</Box>
                        {waiting.length > 0 && <>
                            <Typography variant="caption" component="div" sx={{ color: INK.secondary, mt: 0.25 }}>{bi("Learns next, once verified:", "ధృవీకరించిన తర్వాత నేర్చుకునేవి:")}</Typography>
                            {waiting.map(c => {
                                const n = c.officerVerified + c.fromRecords;
                                return (
                                    <Box key={c.cropCode} sx={{ mb: 0.5 }}>
                                        <Stack direction="row" justifyContent="space-between">
                                            <Typography variant="caption">{label("CS_CROP", c.cropCode)}</Typography>
                                            <Typography variant="caption" sx={{ fontVariantNumeric: "tabular-nums" }}>
                                                {bi(`${n}/${r.minPerCrop} fields · ${c.villagesWithRecords}/${r.minVillages} villages`, `${n}/${r.minPerCrop} పొలాలు · ${c.villagesWithRecords}/${r.minVillages} గ్రామాలు`)}
                                            </Typography>
                                        </Stack>
                                        <LinearProgress variant="determinate" value={Math.min(100, (100 * n) / r.minPerCrop)} sx={{ height: 5, borderRadius: 3 }} />
                                    </Box>
                                );
                            })}
                        </>}
                        {none.length > 0 && <Typography variant="caption" component="div" sx={{ color: INK.muted, mt: 0.25 }}>
                            {bi("No labelled fields yet: ", "ఇంకా ధృవీకరించిన పొలాలు లేవు: ")}{none.map(c => label("CS_CROP", c)).join(", ")}
                        </Typography>}
                    </Box>
                );
            })}
            <Typography variant="caption" component="div" sx={{ color: INK.muted }}>
                {bi(`A crop joins the model at the next training once ${r.minPerCrop} fields of it are verified (or recorded) in ${r.minVillages} villages. Until then the model cannot name it, so such fields go to officers.`,
                    `ఒక పంటకు ${r.minVillages} గ్రామాల్లో ${r.minPerCrop} పొలాలు ధృవీకరించబడితే (లేదా రికార్డులో ఉంటే) తదుపరి శిక్షణలో మోడల్ దానిని నేర్చుకుంటుంది. అప్పటివరకు మోడల్ దానిని చెప్పలేదు, కాబట్టి అలాంటి పొలాలు అధికారులకు వెళ్తాయి.`)}
            </Typography>
            <Divider sx={{ mt: 1.5 }} />
        </Box>
    );
}

export function JobsTile() {
    const { t, label, refreshKey } = useApp();
    const { has } = useAuth();
    const [ran, setRan] = useState(0);
    const reload = useCallback(() => setRan(x => x + 1), []);
    const jobs = useLoad(() => SatelliteActions.jobs(undefined, 100).then(r => r.payload), [refreshKey, ran]);
    const models = useLoad(() => (has("CS_VIEW_PREDICTION") ? PredictionActions.models().then(r => r.payload) : Promise.resolve([])), [refreshKey, ran]);
    const readiness = useLoad(() => (has("CS_MANAGE_JOBS", "CS_TRAIN_MODEL") ? SatelliteActions.readiness().then(r => r.payload) : Promise.resolve(null)), [refreshKey, ran]);
    const cols: GridColDef<JobDto>[] = [
        { field: "createdAt", headerName: t("started"), width: 170, valueFormatter: p => fmt(p.value as string) },
        { field: "typeCode", headerName: t("type"), width: 190, valueGetter: p => label("CS_JOB_TYPE", p.value) },
        { field: "statusCode", headerName: t("status"), width: 130, renderCell: p => (
            <Chip size="small" variant="outlined" label={label("CS_JOB_STATUS", p.value)} sx={{ borderColor: JOB_COLOR[p.value] ?? INK.muted, color: INK.primary }}
                icon={<span style={{ width: 8, height: 8, borderRadius: 4, marginLeft: 8, background: JOB_COLOR[p.value] ?? INK.muted }} />} />) },
        { field: "finishedAt", headerName: t("finished"), width: 170, valueFormatter: p => fmt(p.value as string) },
        { field: "createdBy", headerName: t("by"), width: 120 },
        { field: "result", headerName: t("result"), flex: 1, minWidth: 260, valueGetter: p => summarise(p.row) },
    ];
    return (
        <Box sx={{ width: "100%", display: "flex", flexDirection: { xs: "column", md: "row" } }}>
            <Box sx={{ flex: 1, minWidth: 0, minHeight: 300, display: "flex", flexDirection: "column" }}>
                {has("CS_RUN_SATELLITE", "CS_TRAIN_MODEL") && <MlRunPanel onFinished={reload} />}
                <DataGrid sx={{ border: 0, flex: 1, minHeight: 300 }} rows={jobs.data ?? []} columns={cols} loading={jobs.loading} density="compact" pageSizeOptions={[25, 50, 100]}
                    initialState={{ pagination: { paginationModel: { pageSize: 25 } } }} />
            </Box>
            <Box sx={{ width: { md: 320 }, borderLeft: { md: `1px solid ${INK.grid}` }, p: 1.5, overflow: "auto" }}>
                {readiness.data && <CropListCard r={readiness.data} models={models.data ?? []} />}
                {readiness.data && <TrainingReadinessCard r={readiness.data} />}
                <Typography variant="overline" sx={{ color: INK.secondary }}>{t("models")}</Typography>
                {(models.data ?? [])
                    // "No model yet for <type>" is a placeholder; hide it once a trained model of that season type exists.
                    .filter(m => !(m.name === "cropsakshi-no-model" && (models.data ?? []).some(x => x.name === `cropsakshi-rf-${m.version}`)))
                    .map(m => (
                    <Box key={m.id} sx={{ py: 1, borderBottom: `1px solid ${INK.grid}` }}>
                        <Typography variant="body2" sx={{ fontWeight: 600 }}>{m.name} {m.version}</Typography>
                        <Typography variant="caption" component="div" sx={{ color: INK.secondary }}>{m.algorithm}</Typography>
                        <Typography variant="caption" component="div" sx={{ color: INK.muted }}>{m.cropClasses.map(c => label("CS_CROP", c)).join(", ")}</Typography>
                        {m.trainingData && <Typography variant="caption" component="div" sx={{ color: INK.muted }}>{m.trainingData}</Typography>}
                        {m.isExperimental && <Chip size="small" variant="outlined" sx={{ mt: 0.5 }} label={t("experimental")} />}
                        {m.metrics?.byDay && <EarlyAccuracyTable m={m} />}
                    </Box>
                ))}
            </Box>
        </Box>
    );
}

/** Week-by-week validation of an early-season model set: how often it is right on fields in villages it never saw,
 *  and how often it is sure (and right when sure). Satellite only, measured, not tuned (CropSakshiML early.py). */
function EarlyAccuracyTable({ m }: { m: ModelVersion }) {
    const mm = m.metrics!;
    const nm = mm.byDayNewMandal ?? {};
    const hasM = Object.keys(nm).length > 0;
    const hasOdd = Object.values(mm.byDay!).some(v => v.oddOneOut);
    const rows = Object.entries(mm.byDay!).map(([d, v]) => ({ day: Number(d), v, n: nm[d] })).sort((a, b) => a.day - b.day);
    const pct = (x: number | null | undefined) => (x == null ? "–" : `${Math.round(100 * x)}`);
    const pair = (a: number | null | undefined, b: number | null | undefined) => (hasM ? `${pct(a)} / ${pct(b)}%` : `${pct(a)}%`);
    const cell = { px: 0.5, py: 0.25, textAlign: "right" as const, fontVariantNumeric: "tabular-nums", whiteSpace: "nowrap" as const };
    // Headers wrap (Telugu headers are long); numbers never do.
    const th = { ...cell, whiteSpace: "normal" as const, verticalAlign: "bottom" as const, lineHeight: 1.2 };
    return (
        <Box sx={{ mt: 1 }}>
            <Typography variant="caption" component="div" sx={{ fontWeight: 600 }}>
                {bi("Early-season accuracy, measured on fields the model never saw", "తొలి సీజన్ ఖచ్చితత్వం, మోడల్ చూడని పొలాలపై కొలిచినది")}
            </Typography>
            {hasM && <Typography variant="caption" component="div" sx={{ color: INK.secondary }}>
                {bi("new village / new mandal", "కొత్త గ్రామం / కొత్త మండలం")}
            </Typography>}
            <Box component="table" sx={{ width: "100%", borderCollapse: "collapse", fontSize: 12, color: INK.primary }}>
                <thead>
                    <tr style={{ color: INK.secondary }}>
                        <Box component="th" sx={{ ...th, textAlign: "left" }}>{bi("Day", "రోజు")}</Box>
                        <Box component="th" sx={th}>{bi("Right", "సరైనవి")}</Box>
                        <Box component="th" sx={th}>{bi("Sure", "నిశ్చితం")}</Box>
                        <Box component="th" sx={th}>{bi("Right when sure", "నిశ్చితమైనప్పుడు సరైనవి")}</Box>
                        {hasOdd && <Box component="th" sx={th}>{bi("Odd one out", "భిన్నమైన పొలాలు")}</Box>}
                    </tr>
                </thead>
                <tbody>
                    {rows.map(r => (
                        <tr key={r.day} style={{ borderTop: `1px solid ${INK.grid}` }}>
                            <Box component="td" sx={{ ...cell, textAlign: "left" }}>{r.day}</Box>
                            <Box component="td" sx={cell}>{pair(r.v.accuracy, r.n?.accuracy)}</Box>
                            <Box component="td" sx={cell}>{pair(r.v.sureShare, r.n?.sureShare)}</Box>
                            <Box component="td" sx={cell}>{pair(r.v.sureAccuracy, r.n?.sureAccuracy)}</Box>
                            {hasOdd && <Box component="td" sx={cell}>{pair(r.v.oddOneOut?.accuracy, r.n?.oddOneOut?.accuracy)}</Box>}
                        </tr>
                    ))}
                </tbody>
            </Box>
            <Typography variant="caption" component="div" sx={{ color: INK.muted, mt: 0.5 }}>
                {bi(`Day = days after the season start. Sure = top crop probability ≥ ${mm.sureThreshold ?? 0.6}: shown as an early estimate; the rest show "too early to tell". Satellite only (incl. the field's previous season), no sowing date or booking. "New mandal" is the stricter test: whole mandals held out. Odd one out = fields growing a different crop from the rest of their village; labelled fields cluster by place, so this shows whether the model sees the crop rather than the place.`,
                    `రోజు = సీజన్ ప్రారంభం నుండి రోజులు. నిశ్చితం = ఉత్తమ పంట సంభావ్యత ≥ ${mm.sureThreshold ?? 0.6}: ముందస్తు అంచనాగా చూపబడుతుంది; మిగిలినవి "ఇంకా చెప్పలేం". ఉపగ్రహం మాత్రమే (పొలం గత సీజన్‌తో సహా), విత్తన తేదీ లేదా బుకింగ్ లేదు. "కొత్త మండలం" కఠినమైన పరీక్ష: మొత్తం మండలాలను పక్కన పెట్టి కొలిచినది. భిన్నమైన పొలాలు = గ్రామంలోని మిగతా పొలాల కంటే వేరే పంట వేసిన పొలాలు; ఇది మోడల్ ప్రదేశాన్ని కాకుండా పంటను గుర్తిస్తుందో లేదో చూపిస్తుంది.`)}
            </Typography>
        </Box>
    );
}
