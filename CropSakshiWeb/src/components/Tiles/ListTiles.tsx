import { Alert, Box, Button, Chip, Dialog, DialogActions, DialogContent, DialogTitle, MenuItem, Paper, Stack, TextField, ToggleButton, ToggleButtonGroup, Tooltip, Typography } from "@mui/material";
import { DataGrid, GridColDef, GridPaginationModel } from "@mui/x-data-grid";
import { useState } from "react";
import { ParcelActions, TaskActions } from "../../api/actions/Actions";
import { AreaStressAlert, ParcelSummary, StressAlert, TaskDto } from "../../api/Types";
import { INK, STATUS } from "../Common/viz";
import { useApp } from "../../context/AppContext";
import { useAuth } from "../../context/AuthContext";
import { useNotify } from "../../context/NotifyContext";
import { CropChip, dt, IllustrativeChip, pct, RegisterStatusChip } from "../Common/Chips";
import { useLoad } from "../Common/useLoad";
import { AssignDialog, ResolveDialog } from "./TaskDialogs";
import { srv, tr } from "../../i18n/tr";

const gridSx = { border: 0, width: "100%", "& .MuiDataGrid-row": { cursor: "pointer" } };

export function ParcelListTile() {
    const { t, season, villageId, selectParcel, refreshKey, dict, label, place } = useApp();
    const [page, setPage] = useState<GridPaginationModel>({ page: 0, pageSize: 25 });
    const [survey, setSurvey] = useState("");
    const [status, setStatus] = useState("");
    const [crop, setCrop] = useState("");
    const { data, loading } = useLoad(
        () => ParcelActions.search({ seasonId: season!.id, villageId: villageId ?? undefined, surveyNumber: survey || undefined },
            { registerStatus: status || undefined, cropCode: crop || undefined }, page.pageSize, page.page * page.pageSize),
        [season?.id, villageId, survey, status, crop, page, refreshKey], !!season,
    );
    const cols: GridColDef<ParcelSummary>[] = [
        { field: "surveyNumber", headerName: t("survey"), width: 100, valueGetter: p => p.row.subdivision ? `${p.row.surveyNumber}/${p.row.subdivision}` : p.row.surveyNumber },
        { field: "villageName", headerName: t("village"), flex: 1, minWidth: 120, valueGetter: p => place((p.row as any).villageId, p.row.villageName, (p.row as any).villageNameTe) },
        { field: "areaHa", headerName: t("area"), width: 80, valueFormatter: p => (p.value == null ? "—" : Number(p.value).toFixed(2)) },
        { field: "farmerCropCode", headerName: t("farmer"), width: 120, renderCell: p => <CropChip code={p.value} /> },
        { field: "predictedCropCode", headerName: t("model"), width: 170, renderCell: p => <Stack direction="row" spacing={0.5} alignItems="center"><CropChip code={p.value} /><span>{pct(p.row.predictedConfidence)}</span></Stack> },
        { field: "registerCropCode", headerName: t("register"), width: 120, renderCell: p => <CropChip code={p.value} /> },
        { field: "registerStatus", headerName: t("status"), width: 190, renderCell: p => <RegisterStatusChip status={p.value} /> },
        { field: "openTaskCount", headerName: t("openTasks"), width: 90 },
    ];
    return (
        <Box sx={{ width: "100%", display: "flex", flexDirection: "column" }}>
            <Stack direction="row" spacing={1} sx={{ p: 1 }} flexWrap="wrap" useFlexGap>
                <TextField size="small" label={t("survey")} value={survey} onChange={e => { setSurvey(e.target.value); setPage(p => ({ ...p, page: 0 })); }} sx={{ width: 120 }} />
                <TextField size="small" select label={t("status")} value={status} onChange={e => setStatus(e.target.value)} sx={{ width: 190 }}>
                    <MenuItem value="">{t("all")}</MenuItem>
                    {["DISPUTED", "AWAITING_FARMER", "FARMER_CONFIRMED", "OFFICER_VERIFIED", "RESOLVED", "REPORTED_ONLY", "NO_DATA"].map(s => <MenuItem key={s} value={s}>{s.replace(/_/g, " ").toLowerCase()}</MenuItem>)}
                </TextField>
                <TextField size="small" select label={t("crop")} value={crop} onChange={e => setCrop(e.target.value)} sx={{ width: 150 }}>
                    <MenuItem value="">{t("all")}</MenuItem>
                    {(dict.CS_CROP ?? []).map(c => <MenuItem key={c.code} value={c.code}>{label("CS_CROP", c.code)}</MenuItem>)}
                </TextField>
            </Stack>
            <DataGrid sx={gridSx} rows={data?.payload ?? []} columns={cols} loading={loading} density="compact"
                paginationMode="server" rowCount={data?.totalCount ?? 0} paginationModel={page} onPaginationModelChange={setPage}
                pageSizeOptions={[25, 50, 100]} onRowClick={p => selectParcel(String(p.id))} disableRowSelectionOnClick />
        </Box>
    );
}

export function TaskQueueTile() {
    const { t, tx, season, villageId, selectParcel, refreshKey, refresh, label, dict } = useApp();
    const { has } = useAuth();
    const [page, setPage] = useState<GridPaginationModel>({ page: 0, pageSize: 25 });
    const [mine, setMine] = useState(!has("CS_ASSIGN_TASK"));
    const [status, setStatus] = useState("");
    const [dialog, setDialog] = useState<{ kind: "assign" | "resolve"; task: TaskDto } | null>(null);
    const { data, loading } = useLoad(
        () => TaskActions.list(season!.id, mine, { statusCode: status || undefined, villageId: villageId ?? undefined }, page.pageSize, page.page * page.pageSize),
        [season?.id, villageId, mine, status, page, refreshKey], !!season,
    );
    const cols: GridColDef<TaskDto>[] = [
        { field: "priority", headerName: "P", width: 50 },
        { field: "surveyNumber", headerName: t("survey"), width: 100, valueGetter: p => p.row.subdivision ? `${p.row.surveyNumber}/${p.row.subdivision}` : p.row.surveyNumber },
        { field: "reasonCode", headerName: t("reason"), flex: 1, minWidth: 160, valueGetter: p => label("CS_TASK_REASON", p.value) },
        { field: "farmerCropCode", headerName: t("farmer"), width: 110, renderCell: p => <CropChip code={p.value} /> },
        { field: "predictedCropCode", headerName: t("model"), width: 110, renderCell: p => <CropChip code={p.value} /> },
        { field: "statusCode", headerName: t("status"), width: 110, valueGetter: p => label("CS_TASK_STATUS", p.value) },
        { field: "assignedToName", headerName: t("assignee"), width: 160, valueGetter: p => p.row.assignedToName ? tx(p.row.assignedToName, p.row.assignedToNameTe || p.row.assignedToName) : "" },
        { field: "dueDate", headerName: t("due"), width: 110, valueFormatter: p => dt(p.value as string) },
        {
            field: "actions", headerName: t("actions"), width: 190, sortable: false, renderCell: p => p.row.statusCode === "RESOLVED" || p.row.statusCode === "CANCELLED" ? null : (
                <Stack direction="row" spacing={0.5} onClick={e => e.stopPropagation()}>
                    {has("CS_ASSIGN_TASK") && <Button size="small" onClick={() => setDialog({ kind: "assign", task: p.row })}>{t("assign")}</Button>}
                    {has("CS_RESOLVE_DISPUTE") && <Button size="small" variant="contained" onClick={() => setDialog({ kind: "resolve", task: p.row })}>{t("resolve")}</Button>}
                </Stack>
            ),
        },
    ];
    const close = (changed: boolean) => { setDialog(null); if (changed) refresh(); };
    return (
        <Box sx={{ width: "100%", display: "flex", flexDirection: "column" }}>
            <Stack direction="row" spacing={1} sx={{ p: 1 }} alignItems="center">
                {has("CS_ASSIGN_TASK") && (
                    <ToggleButtonGroup size="small" exclusive value={mine ? "mine" : "all"} onChange={(_, v) => v && setMine(v === "mine")}>
                        <ToggleButton value="all">{t("all")}</ToggleButton><ToggleButton value="mine">{t("mine")}</ToggleButton>
                    </ToggleButtonGroup>
                )}
                <TextField size="small" select label={t("status")} value={status} onChange={e => setStatus(e.target.value)} sx={{ width: 160 }}>
                    <MenuItem value="">{t("all")}</MenuItem>
                    {(dict.CS_TASK_STATUS ?? []).map(s => <MenuItem key={s.code} value={s.code}>{label("CS_TASK_STATUS", s.code)}</MenuItem>)}
                </TextField>
            </Stack>
            <DataGrid sx={gridSx} rows={data?.payload ?? []} columns={cols} loading={loading} density="compact"
                paginationMode="server" rowCount={data?.totalCount ?? 0} paginationModel={page} onPaginationModelChange={setPage}
                pageSizeOptions={[25, 50]} onRowClick={p => selectParcel(p.row.parcelId)} disableRowSelectionOnClick />
            {dialog?.kind === "assign" && <AssignDialog open taskId={dialog.task.id} onClose={close} />}
            {dialog?.kind === "resolve" && <ResolveDialog open taskId={dialog.task.id} suggestedCrop={dialog.task.farmerCropCode} onClose={close} />}
        </Box>
    );
}

export function StressTile() {
    const { t, tx, season, selectParcel, refreshKey, refresh, label } = useApp();
    const { has } = useAuth();
    const notify = useNotify();
    const [assignFor, setAssignFor] = useState<StressAlert | null>(null);
    const [assignee, setAssignee] = useState<string>("");
    const { data, loading } = useLoad(() => TaskActions.stress(season!.id).then(r => r.payload), [season?.id, refreshKey], !!season);
    const [dismissFor, setDismissFor] = useState<StressAlert | null>(null);
    const cols: GridColDef<StressAlert>[] = [
        { field: "surveyNumber", headerName: t("survey"), width: 80 },
        { field: "metric", headerName: tx("Signal", "సూచన"), width: 150,
            valueGetter: p => (p.value === "NDVI_DROP" ? tx("Greenness drop", "పచ్చదనం తగ్గుదల") : p.value) },
        { field: "observedValue", headerName: t("greenness"), width: 130, sortable: false,
            valueGetter: p => (p.row.observedValue != null ? `${Number(p.row.observedValue).toFixed(2)}${p.row.expectedValue != null ? ` (${tx("expected", "అంచనా")} ${Number(p.row.expectedValue).toFixed(2)})` : ""}` : "—") },
        { field: "comparisonBasis", headerName: tx("Why flagged", "ఎందుకు సూచించబడింది"), flex: 1, minWidth: 240,
            valueGetter: p => srv(p.value), renderCell: p => <Tooltip title={p.value ?? ""}><span style={{ overflow: "hidden", textOverflow: "ellipsis" }}>{p.value}</span></Tooltip> },
        { field: "statusCode", headerName: t("status"), width: 150, valueGetter: p => label("CS_ALERT_STATUS", p.value) },
        { field: "isIllustrative", headerName: "", width: 110, renderCell: p => <IllustrativeChip show={p.value} /> },
        {
            field: "actions", headerName: t("actions"), width: 200, sortable: false, renderCell: p => p.row.statusCode !== "NEW" || !has("CS_EDIT_STRESS") ? null : (
                <Stack direction="row" spacing={0.5} onClick={e => e.stopPropagation()}>
                    <Button size="small" onClick={() => setAssignFor(p.row)}>{t("assign")}</Button>
                    <Button size="small" color="inherit" onClick={() => setDismissFor(p.row)}>{t("dismiss")}</Button>
                </Stack>
            ),
        },
    ];
    return (
        <Box sx={{ width: "100%", display: "flex", flexDirection: "column", overflow: "auto" }}>
            <AreaDrops />
            <Box sx={{ px: 1.5, pt: 1.5 }}>
                <Typography variant="subtitle2">{t("fieldAlerts")}</Typography>
                <Typography variant="caption" sx={{ color: INK.secondary }}>{t("fieldAlertsHint")}</Typography>
            </Box>
            {!loading && !(data ?? []).length && <Typography variant="body2" sx={{ px: 1.5, py: 1, color: INK.muted }}>{t("noFieldAlerts")}</Typography>}
            {(loading || (data ?? []).length > 0) && (
                <DataGrid sx={{ ...gridSx, minHeight: 180 }} rows={data ?? []} columns={cols} loading={loading} density="compact" hideFooter
                    onRowClick={p => selectParcel(p.row.parcelId)} disableRowSelectionOnClick />
            )}
            {dismissFor && (
                <NoteDialog title={`${t("dismiss")} · ${t("survey")} ${dismissFor.surveyNumber}`} onClose={() => setDismissFor(null)}
                    actions={[{ label: t("dismiss"), run: note => TaskActions.stressDismiss(dismissFor.id, note) }]}
                    onDone={() => { setDismissFor(null); refresh(); }} />
            )}
            {assignFor && (
                <StressAssign alert={assignFor} assignee={assignee} setAssignee={setAssignee}
                    onClose={changed => { setAssignFor(null); if (changed) refresh(); }} />
            )}
        </Box>
    );
}

function StressAssign({ alert, assignee, setAssignee, onClose }: { alert: StressAlert; assignee: string; setAssignee: (v: string) => void; onClose: (c: boolean) => void }) {
    const notify = useNotify();
    const { data } = useLoad(() => TaskActions.assignees().then(r => r.payload), []);
    return (
        <Stack direction="row" spacing={1} sx={{ p: 1 }} alignItems="center">
            <TextField size="small" select label={`Assign Sy. ${alert.surveyNumber}`} value={assignee} onChange={e => setAssignee(e.target.value)} sx={{ minWidth: 220 }}>
                {(data ?? []).map(a => <MenuItem key={a.id} value={a.id}>{a.name}</MenuItem>)}
            </TextField>
            <Button variant="contained" size="small" disabled={!assignee}
                onClick={() => TaskActions.stressAssign(alert.id, assignee).then(r => { notify.success(r.message); onClose(true); }).catch(notify.error)}>{tr("OK")}</Button>
            <Button size="small" onClick={() => onClose(false)}>{tr("Cancel")}</Button>
        </Stack>
    );
}

/** A note is required for every decision on an alert (it is audited); replaces the browser prompt. */
function NoteDialog({ title, actions, onClose, onDone }: {
    title: string; actions: { label: string; color?: "primary" | "inherit"; run: (note: string) => Promise<{ message: string }> }[];
    onClose: () => void; onDone: () => void;
}) {
    const { t } = useApp();
    const notify = useNotify();
    const [note, setNote] = useState("");
    const [busy, setBusy] = useState(false);
    const go = (run: (n: string) => Promise<{ message: string }>) => {
        setBusy(true);
        run(note.trim()).then(r => { notify.success(r.message); onDone(); }).catch(notify.error).finally(() => setBusy(false));
    };
    return (
        <Dialog open onClose={onClose} fullWidth maxWidth="sm">
            <DialogTitle>{title}</DialogTitle>
            <DialogContent>
                <TextField autoFocus fullWidth multiline minRows={3} sx={{ mt: 1 }} label={t("whatFound")} value={note} onChange={e => setNote(e.target.value)} />
            </DialogContent>
            <DialogActions>
                <Button onClick={onClose}>{t("cancel")}</Button>
                {actions.map(a => (
                    <Button key={a.label} variant={a.color === "inherit" ? "text" : "contained"} color={a.color ?? "primary"}
                        disabled={busy || note.trim().length < 3} onClick={() => go(a.run)}>{a.label}</Button>
                ))}
            </DialogActions>
        </Dialog>
    );
}

/** Area-wide drops: most same-crop fields of a village losing greenness on one image (crop_area_alert). */
function AreaDrops() {
    const { t, season, refreshKey, label, villageId, place } = useApp();
    const { has } = useAuth();
    const [bump, setBump] = useState(0);
    const [actFor, setActFor] = useState<AreaStressAlert | null>(null);
    const { data, loading } = useLoad(() => TaskActions.areaStress(season!.id).then(r => r.payload), [season?.id, refreshKey, bump], !!season);
    const rows = (data ?? []).filter(a => !villageId || a.villageId === villageId);
    const tone = (s: string) => (s === "NEW" ? STATUS.warning : s === "CONFIRMED_ISSUE" ? STATUS.critical : STATUS.neutral);
    const date = (d: string) => new Date(d).toLocaleDateString("en-IN", { day: "2-digit", month: "short", year: "numeric" });
    return (
        <Box sx={{ px: 1.5, pt: 1.5 }}>
            <Typography variant="subtitle2">{t("areaDrops")}</Typography>
            <Typography variant="caption" component="div" sx={{ color: INK.secondary, mb: 1 }}>{t("areaDropsHint")}</Typography>
            {!loading && !rows.length && <Typography variant="body2" sx={{ color: INK.muted }}>{t("noAreaDrops")}</Typography>}
            <Box sx={{ display: "grid", gridTemplateColumns: { xs: "1fr", sm: "repeat(auto-fill, minmax(300px, 1fr))" }, gap: 1.5 }}>
                {rows.map(a => {
                    const before = a.medianBefore != null ? Number(a.medianBefore) : null, now = a.medianNow != null ? Number(a.medianNow) : null;
                    return (
                        <Paper key={a.id} variant="outlined" sx={{ p: 1.5, borderLeft: `4px solid ${tone(a.statusCode)}` }}>
                            <Stack direction="row" justifyContent="space-between" alignItems="flex-start" spacing={1}>
                                <Box>
                                    <Typography variant="body2" sx={{ fontWeight: 600 }}>{label("CS_CROP", a.cropCode)} · {place(a.villageId, a.villageName)}</Typography>
                                    <Typography variant="caption" sx={{ color: INK.secondary }}>{a.mandalName} · {date(a.observedOn)}</Typography>
                                </Box>
                                <Chip size="small" variant="outlined" label={label("CS_ALERT_STATUS", a.statusCode)} />
                            </Stack>
                            <Typography variant="h6" sx={{ mt: 1, fontVariantNumeric: "tabular-nums" }}>
                                {a.fieldsDropped} / {a.fieldsSeen} <Typography component="span" variant="body2" sx={{ color: INK.secondary }}>{t("fieldsDropped")}</Typography>
                            </Typography>
                            {before != null && now != null && (
                                <Typography variant="body2" sx={{ color: INK.secondary }}>
                                    {t("greenness")}: {before.toFixed(2)} → <b style={{ color: INK.primary }}>{now.toFixed(2)}</b> ({Math.round((now / before - 1) * 100)}%)
                                </Typography>
                            )}
                            {a.note && <Alert severity="info" icon={false} sx={{ mt: 1, py: 0 }}>{a.note}{a.actionedBy ? ` — ${a.actionedBy}` : ""}</Alert>}
                            {a.statusCode === "NEW" && has("CS_EDIT_STRESS") && (
                                <Stack direction="row" spacing={1} sx={{ mt: 1 }}>
                                    <Button size="small" variant="outlined" onClick={() => setActFor(a)}>{t("markNoted")}</Button>
                                </Stack>
                            )}
                        </Paper>
                    );
                })}
            </Box>
            {actFor && (
                <NoteDialog title={`${label("CS_CROP", actFor.cropCode)} · ${place(actFor.villageId, actFor.villageName)} · ${date(actFor.observedOn)}`}
                    onClose={() => setActFor(null)} onDone={() => { setActFor(null); setBump(x => x + 1); }}
                    actions={[
                        { label: t("dismiss"), color: "inherit", run: n => TaskActions.areaStressAction(actFor.id, "DISMISSED", n) },
                        { label: t("markNoted"), run: n => TaskActions.areaStressAction(actFor.id, "NOTED", n) },
                    ]} />
            )}
        </Box>
    );
}
