import { Box, Button, Checkbox, Dialog, DialogActions, DialogContent, DialogTitle, FormControlLabel, List, ListItemButton, ListItemText, MenuItem, Stack, Switch, TextField, Typography } from "@mui/material";
import { DataGrid, GridColDef, GridPaginationModel } from "@mui/x-data-grid";
import { useEffect, useState } from "react";
import { DictionaryActions, GeographyActions, PermissionActions, PredictionActions, SatelliteActions, UserActions } from "../../api/actions/Actions";
import { AuditEntry, CreateUserReq, DictionaryEntry, GeoUnit, JobDto, UserSummary } from "../../api/Types";
import { Chip } from "@mui/material";
import { INK, STATUS } from "../Common/viz";
import { useApp } from "../../context/AppContext";
import { useAuth } from "../../context/AuthContext";
import { useNotify } from "../../context/NotifyContext";
import { useLoad } from "../Common/useLoad";

export function UsersTile() {
    const { t, label, refreshKey, refresh } = useApp();
    const { has } = useAuth();
    const notify = useNotify();
    const [page, setPage] = useState<GridPaginationModel>({ page: 0, pageSize: 25 });
    const [search, setSearch] = useState("");
    const [creating, setCreating] = useState(false);
    const { data, loading } = useLoad(() => UserActions.list({ search: search || undefined }, page.pageSize, page.page * page.pageSize), [search, page, refreshKey]);
    const toggleActive = (u: UserSummary) =>
        UserActions.update({ id: u.id, fullName: u.fullName, fullNameTe: u.fullNameTe, phone: u.phone, email: u.email, language: u.language, active: !u.active })
            .then(r => { notify.success(r.message); refresh(); }).catch(notify.error);
    const cols: GridColDef<UserSummary>[] = [
        { field: "fullName", headerName: t("fullName"), flex: 1, minWidth: 160 },
        { field: "username", headerName: t("username"), width: 170 },
        { field: "groupCode", headerName: t("role"), width: 200, valueGetter: p => label("CS_PERMISSION_GROUP", p.value) },
        { field: "scopes", headerName: t("scope"), width: 200, valueGetter: p => p.row.scopes.map(s => `${s.level}: ${s.name ?? ""}`).join(", ") },
        { field: "phone", headerName: t("phone"), width: 140 },
        { field: "active", headerName: t("active"), width: 90, renderCell: p => <Switch size="small" checked={p.value} disabled={!has("CS_EDIT_USER")} onChange={() => toggleActive(p.row)} /> },
    ];
    return (
        <Box sx={{ width: "100%", display: "flex", flexDirection: "column" }}>
            <Stack direction="row" spacing={1} sx={{ p: 1 }}>
                <TextField size="small" label={t("search")} value={search} onChange={e => setSearch(e.target.value)} />
                {has("CS_EDIT_USER") && <Button variant="contained" onClick={() => setCreating(true)}>{t("newUser")}</Button>}
            </Stack>
            <DataGrid sx={{ border: 0 }} rows={data?.payload ?? []} columns={cols} loading={loading} density="compact"
                paginationMode="server" rowCount={data?.totalCount ?? 0} paginationModel={page} onPaginationModelChange={setPage} pageSizeOptions={[25, 50]} />
            {creating && <CreateUserDialog onClose={c => { setCreating(false); if (c) refresh(); }} />}
        </Box>
    );
}

function CreateUserDialog({ onClose }: { onClose: (changed: boolean) => void }) {
    const { t, dict, label } = useApp();
    const notify = useNotify();
    const [form, setForm] = useState<CreateUserReq>({ fullName: "", groupCode: "CS_FIELD_OFFICER", scopeLevel: "VILLAGE", language: "te" });
    const [districts, setDistricts] = useState<GeoUnit[]>([]);
    const [mandals, setMandals] = useState<GeoUnit[]>([]);
    const [villages, setVillages] = useState<GeoUnit[]>([]);
    useEffect(() => { GeographyActions.districts().then(r => setDistricts(r.payload)).catch(notify.error); }, [notify.error]);
    useEffect(() => { if (form.districtId) GeographyActions.mandals(form.districtId).then(r => setMandals(r.payload)).catch(notify.error); }, [form.districtId, notify.error]);
    useEffect(() => { if (form.mandalId) GeographyActions.villages(form.mandalId).then(r => setVillages(r.payload)).catch(notify.error); }, [form.mandalId, notify.error]);
    const isFarmer = form.groupCode === "CS_FARMER";
    const set = (k: keyof CreateUserReq) => (e: React.ChangeEvent<HTMLInputElement>) => setForm(f => ({ ...f, [k]: e.target.value || undefined }));
    const submit = () => UserActions.create({ ...form, scopeLevel: isFarmer ? "VILLAGE" : form.scopeLevel })
        .then(r => { notify.success(r.message); onClose(true); }).catch(notify.error);
    return (
        <Dialog open onClose={() => onClose(false)} fullWidth maxWidth="sm">
            <DialogTitle>{t("newUser")}</DialogTitle>
            <DialogContent>
                <Stack spacing={2} sx={{ mt: 1 }}>
                    <TextField select label={t("role")} value={form.groupCode} onChange={set("groupCode")}>
                        {(dict.CS_PERMISSION_GROUP ?? []).map(g => <MenuItem key={g.code} value={g.code}>{label("CS_PERMISSION_GROUP", g.code)}</MenuItem>)}
                    </TextField>
                    <TextField label={t("fullName")} value={form.fullName} onChange={set("fullName")} required />
                    <TextField label={`${t("fullName")} (తెలుగు)`} value={form.fullNameTe ?? ""} onChange={set("fullNameTe")} />
                    <TextField label={t("phone")} value={form.phone ?? ""} onChange={set("phone")} required={isFarmer} placeholder="+919876543210" />
                    {!isFarmer && <>
                        <TextField label={t("username")} value={form.username ?? ""} onChange={set("username")} required />
                        <TextField label={t("password")} type="password" value={form.password ?? ""} onChange={set("password")} required helperText="10+ characters with a letter and a digit" />
                        <TextField select label={t("scope")} value={form.scopeLevel} onChange={set("scopeLevel")}>
                            {["STATE", "DISTRICT", "MANDAL", "VILLAGE"].map(l => <MenuItem key={l} value={l}>{label("CS_GEO_LEVEL", l)}</MenuItem>)}
                        </TextField>
                    </>}
                    {(isFarmer || form.scopeLevel !== "STATE") && (
                        <TextField select label="District" value={form.districtId ?? ""} onChange={set("districtId")}>
                            {districts.map(d => <MenuItem key={d.id} value={d.id}>{d.name}</MenuItem>)}
                        </TextField>)}
                    {(isFarmer || ["MANDAL", "VILLAGE"].includes(form.scopeLevel)) && (
                        <TextField select label="Mandal" value={form.mandalId ?? ""} onChange={set("mandalId")} disabled={!form.districtId}>
                            {mandals.map(d => <MenuItem key={d.id} value={d.id}>{d.name}</MenuItem>)}
                        </TextField>)}
                    {(isFarmer || form.scopeLevel === "VILLAGE") && (
                        <TextField select label={t("village")} value={form.villageId ?? ""} onChange={set("villageId")} disabled={!form.mandalId}>
                            {villages.map(d => <MenuItem key={d.id} value={d.id}>{d.name}</MenuItem>)}
                        </TextField>)}
                </Stack>
            </DialogContent>
            <DialogActions><Button onClick={() => onClose(false)}>{t("cancel")}</Button><Button variant="contained" onClick={submit}>{t("save")}</Button></DialogActions>
        </Dialog>
    );
}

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
                {!groupId && <Typography sx={{ color: "text.secondary" }}>Select a role</Typography>}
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
        { field: "code", headerName: "Code", width: 170 },
        { field: "displayName", headerName: "English", flex: 1 },
        { field: "displayNameTe", headerName: "తెలుగు", flex: 1 },
        { field: "sortOrder", headerName: "Order", width: 80 },
        { field: "active", headerName: "Active", width: 80, type: "boolean" },
    ];
    return (
        <Box sx={{ width: "100%", display: "flex", flexDirection: "column" }}>
            <Stack direction="row" spacing={1} sx={{ p: 1 }}>
                <TextField size="small" select label="Dictionary" value={typeCode} onChange={e => setTypeCode(e.target.value)} sx={{ minWidth: 260 }}>
                    {(types.data ?? []).map(d => <MenuItem key={d.code} value={d.code}>{d.displayName ?? d.code}</MenuItem>)}
                </TextField>
                {has("CS_EDIT_DICTIONARY") && <Button variant="contained" onClick={() => setEdit({ active: true, sortOrder: 100 })}>Add</Button>}
            </Stack>
            <DataGrid sx={{ border: 0 }} rows={entries.data ?? []} columns={cols} loading={entries.loading} density="compact" hideFooter
                onRowClick={p => has("CS_EDIT_DICTIONARY") && setEdit(p.row)} />
            {edit && (
                <Dialog open onClose={() => setEdit(null)} fullWidth maxWidth="xs">
                    <DialogTitle>{edit.id ? "Edit entry" : "New entry"}</DialogTitle>
                    <DialogContent>
                        <Stack spacing={2} sx={{ mt: 1 }}>
                            <TextField label="Code" value={edit.code ?? ""} disabled={!!edit.id} onChange={e => setEdit({ ...edit, code: e.target.value })} />
                            <TextField label="English" value={edit.displayName ?? ""} onChange={e => setEdit({ ...edit, displayName: e.target.value })} />
                            <TextField label="తెలుగు" value={edit.displayNameTe ?? ""} onChange={e => setEdit({ ...edit, displayNameTe: e.target.value })} />
                            <TextField label="Order" type="number" value={edit.sortOrder ?? 0} onChange={e => setEdit({ ...edit, sortOrder: Number(e.target.value) })} />
                            {edit.id && <FormControlLabel control={<Switch checked={edit.active ?? true} onChange={e => setEdit({ ...edit, active: e.target.checked })} />} label="Active" />}
                        </Stack>
                    </DialogContent>
                    <DialogActions><Button onClick={() => setEdit(null)}>Cancel</Button><Button variant="contained" onClick={save}>Save</Button></DialogActions>
                </Dialog>
            )}
        </Box>
    );
}

export function AuditTile() {
    const [page, setPage] = useState<GridPaginationModel>({ page: 0, pageSize: 50 });
    const { data, loading } = useLoad(() => PermissionActions.audit(undefined, page.pageSize, page.page * page.pageSize), [page]);
    const cols: GridColDef<AuditEntry>[] = [
        { field: "occurredAt", headerName: "When", width: 180, valueFormatter: p => new Date(p.value as string).toLocaleString("en-IN") },
        { field: "actorName", headerName: "Who", width: 180 },
        { field: "action", headerName: "Action", width: 180 },
        { field: "entity", headerName: "Entity", width: 150 },
        { field: "detail", headerName: "Detail", flex: 1, valueGetter: p => JSON.stringify(p.value) },
    ];
    return <DataGrid sx={{ border: 0, width: "100%" }} rows={data?.payload ?? []} columns={cols} loading={loading} density="compact"
        paginationMode="server" rowCount={data?.totalCount ?? 0} paginationModel={page} onPaginationModelChange={setPage} pageSizeOptions={[50, 100]} />;
}

const JOB_COLOR: Record<string, string> = { SUCCEEDED: STATUS.good, RUNNING: STATUS.warning, QUEUED: STATUS.neutral, FAILED: STATUS.critical };
const fmt = (v?: string) => (v ? new Date(v).toLocaleString("en-IN") : "");
const summarise = (j: JobDto) => {
    if (j.error) return j.error.split("\n")[0];
    const r = j.result ?? {};
    const parts = Object.entries(r).filter(([, v]) => typeof v !== "object" || v === null).map(([k, v]) => `${k}: ${v}`);
    for (const k of ["byStatus", "byCrop"]) if (r[k]) parts.push(`${k}: ${Object.entries(r[k] as Record<string, number>).map(([a, b]) => `${a} ${b}`).join(", ")}`);
    return parts.join(" · ");
};

/** Geo/ML processing runs recorded by CropSakshiML (processing_job) and the registered model versions. */
export function JobsTile() {
    const { t, label, refreshKey } = useApp();
    const jobs = useLoad(() => SatelliteActions.jobs(undefined, 100).then(r => r.payload), [refreshKey]);
    const models = useLoad(() => PredictionActions.models().then(r => r.payload), [refreshKey]);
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
            <Box sx={{ flex: 1, minWidth: 0, minHeight: 300 }}>
                <DataGrid sx={{ border: 0 }} rows={jobs.data ?? []} columns={cols} loading={jobs.loading} density="compact" pageSizeOptions={[25, 50, 100]}
                    initialState={{ pagination: { paginationModel: { pageSize: 25 } } }} />
            </Box>
            <Box sx={{ width: { md: 300 }, borderLeft: { md: `1px solid ${INK.grid}` }, p: 1.5, overflow: "auto" }}>
                <Typography variant="overline" sx={{ color: INK.secondary }}>{t("models")}</Typography>
                {(models.data ?? []).map(m => (
                    <Box key={m.id} sx={{ py: 1, borderBottom: `1px solid ${INK.grid}` }}>
                        <Typography variant="body2" sx={{ fontWeight: 600 }}>{m.name} {m.version}</Typography>
                        <Typography variant="caption" component="div" sx={{ color: INK.secondary }}>{m.algorithm}</Typography>
                        <Typography variant="caption" component="div" sx={{ color: INK.muted }}>{m.cropClasses.map(c => label("CS_CROP", c)).join(", ")}</Typography>
                        {m.trainingData && <Typography variant="caption" component="div" sx={{ color: INK.muted }}>{m.trainingData}</Typography>}
                        {m.isExperimental && <Chip size="small" variant="outlined" sx={{ mt: 0.5 }} label={t("experimental")} />}
                    </Box>
                ))}
            </Box>
        </Box>
    );
}
