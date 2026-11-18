import { Box, Button, Checkbox, Dialog, DialogActions, DialogContent, DialogTitle, FormControlLabel, List, ListItemButton, ListItemText, MenuItem, Stack, Switch, TextField, Typography } from "@mui/material";
import { DataGrid, GridColDef, GridPaginationModel } from "@mui/x-data-grid";
import { useCallback, useEffect, useState } from "react";
import { DictionaryActions, PermissionActions, PredictionActions, SatelliteActions } from "../../api/actions/Actions";
import { AuditEntry, DictionaryEntry, JobDto } from "../../api/Types";
import { Chip } from "@mui/material";
import { INK, STATUS } from "../Common/viz";
import { useApp } from "../../context/AppContext";
import { useAuth } from "../../context/AuthContext";
import { useNotify } from "../../context/NotifyContext";
import { useLoad } from "../Common/useLoad";
import { MlRunPanel } from "./MlRunPanel";
import { ModelPanel } from "./ModelPanel";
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
            <Box sx={{ width: { md: 400 }, flexShrink: 0, borderLeft: { md: `1px solid ${INK.grid}` }, p: 1.5, overflow: "auto", bgcolor: INK.surface }}>
                <ModelPanel r={readiness.data ?? null} models={models.data ?? []} />
            </Box>
        </Box>
    );
}
