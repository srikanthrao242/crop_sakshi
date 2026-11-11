import { Box, Button, MenuItem, Stack, TextField, ToggleButton, ToggleButtonGroup } from "@mui/material";
import { DataGrid, GridColDef, GridPaginationModel } from "@mui/x-data-grid";
import { useState } from "react";
import { ParcelActions, TaskActions } from "../../api/actions/Actions";
import { ParcelSummary, StressAlert, TaskDto } from "../../api/Types";
import { useApp } from "../../context/AppContext";
import { useAuth } from "../../context/AuthContext";
import { useNotify } from "../../context/NotifyContext";
import { CropChip, dt, IllustrativeChip, pct, RegisterStatusChip } from "../Common/Chips";
import { useLoad } from "../Common/useLoad";
import { AssignDialog, ResolveDialog } from "./TaskDialogs";

const gridSx = { border: 0, width: "100%", "& .MuiDataGrid-row": { cursor: "pointer" } };

export function ParcelListTile() {
    const { t, season, villageId, selectParcel, refreshKey, dict, label } = useApp();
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
        { field: "villageName", headerName: t("village"), flex: 1, minWidth: 120 },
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
    const { t, season, villageId, selectParcel, refreshKey, refresh, label, dict } = useApp();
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
        { field: "assignedToName", headerName: t("assignee"), width: 160 },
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
    const { t, season, selectParcel, refreshKey, refresh, label } = useApp();
    const { has } = useAuth();
    const notify = useNotify();
    const [assignFor, setAssignFor] = useState<StressAlert | null>(null);
    const [assignee, setAssignee] = useState<string>("");
    const { data, loading } = useLoad(() => TaskActions.stress(season!.id).then(r => r.payload), [season?.id, refreshKey], !!season);
    const dismiss = (a: StressAlert) => {
        const note = window.prompt("Reason for dismissing this alert");
        if (note) TaskActions.stressDismiss(a.id, note).then(r => { notify.success(r.message); refresh(); }).catch(notify.error);
    };
    const cols: GridColDef<StressAlert>[] = [
        { field: "surveyNumber", headerName: t("survey"), width: 90 },
        { field: "metric", headerName: "Metric", width: 80 },
        { field: "observedValue", headerName: "Observed", width: 90 },
        { field: "expectedValue", headerName: "Expected", width: 90 },
        { field: "zScore", headerName: "z", width: 70 },
        { field: "statusCode", headerName: t("status"), width: 170, valueGetter: p => label("CS_ALERT_STATUS", p.value) },
        { field: "isIllustrative", headerName: "", width: 130, renderCell: p => <IllustrativeChip show={p.value} /> },
        {
            field: "actions", headerName: t("actions"), width: 200, sortable: false, renderCell: p => p.row.statusCode !== "NEW" || !has("CS_EDIT_STRESS") ? null : (
                <Stack direction="row" spacing={0.5} onClick={e => e.stopPropagation()}>
                    <Button size="small" onClick={() => setAssignFor(p.row)}>{t("assign")}</Button>
                    <Button size="small" color="inherit" onClick={() => dismiss(p.row)}>{t("dismiss")}</Button>
                </Stack>
            ),
        },
    ];
    return (
        <Box sx={{ width: "100%", display: "flex", flexDirection: "column" }}>
            <Box sx={{ px: 1.5, pt: 1, fontSize: 13, color: "text.secondary" }}>
                Vegetation anomaly flags for field inspection — not a disease diagnosis.
            </Box>
            <DataGrid sx={gridSx} rows={data ?? []} columns={cols} loading={loading} density="compact" hideFooter
                onRowClick={p => selectParcel(p.row.parcelId)} disableRowSelectionOnClick />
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
                onClick={() => TaskActions.stressAssign(alert.id, assignee).then(r => { notify.success(r.message); onClose(true); }).catch(notify.error)}>OK</Button>
            <Button size="small" onClick={() => onClose(false)}>Cancel</Button>
        </Stack>
    );
}
