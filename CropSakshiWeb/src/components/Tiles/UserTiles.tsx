import { Alert, Autocomplete, Box, Button, Chip, Dialog, DialogActions, DialogContent, DialogTitle, Divider, MenuItem, Stack, Switch, TextField, Typography } from "@mui/material";
import { DataGrid, GridColDef, GridPaginationModel } from "@mui/x-data-grid";
import { useEffect, useMemo, useState } from "react";
import { GeoImportActions, UserActions } from "../../api/actions/Actions";
import { CreateUserReq, GeoNode, UserSummary } from "../../api/Types";
import { useApp } from "../../context/AppContext";
import { useAuth } from "../../context/AuthContext";
import { useNotify } from "../../context/NotifyContext";
import { useLoad } from "../Common/useLoad";
import { INK } from "../Common/viz";
import { bi, tr } from "../../i18n/tr";

/*
 * Step 3 of a deployment: the State Admin creates the officers and gives each an area.
 *   DAO (district officer)  -> one district
 *   MAO (mandal officer)    -> one mandal
 *   AEO (field officer)     -> a cluster of villages (usually in one mandal)
 *   Revenue officer         -> a mandal or villages
 * The backend enforces the same role -> level rule (UserRepository.RoleLevels) and that the area lies inside the creator's own.
 */

export type Level = "STATE" | "DISTRICT" | "MANDAL" | "VILLAGE";
const ROLE_LEVELS: Record<string, Level[]> = {
    CS_DISTRICT_OFFICER: ["DISTRICT"],
    CS_MANDAL_OFFICER: ["MANDAL"],
    CS_FIELD_OFFICER: ["VILLAGE"],
    CS_REVENUE_OFFICER: ["MANDAL", "VILLAGE"],
    CS_FARMER: ["VILLAGE"],
};
const ALL_LEVELS: Level[] = ["STATE", "DISTRICT", "MANDAL", "VILLAGE"];
const PRIVILEGED = ["CS_SYS_ADMIN", "CS_STATE_ADMIN", "CS_SYS_OPERATOR"];

export interface Area { level: Level; districtId?: string; mandalId?: string; villageIds: string[] }

const withCount = (n: GeoNode) => `${n.name}${n.code ? ` (${n.code})` : ""} · ${(n.parcels ?? 0).toLocaleString("en-IN")} ${bi("parcels", "భూములు")}`;

/** District -> mandal -> village pickers. Lists come from the geography browser, so each option shows its parcel count
 *  and only places inside the signed-in user's own area are offered. */
export function AreaPicker({ groupCode, value, onChange }: { groupCode: string; value: Area; onChange: (a: Area) => void }) {
    const { user } = useAuth();
    const { label } = useApp();
    const levels = (ROLE_LEVELS[groupCode] ?? ALL_LEVELS).filter(l => l !== "STATE" || user?.groupCode === "CS_SYS_ADMIN");
    // Each list remembers which parent it was loaded for and is shown only while that parent is still selected: a list
    // left over from the previously chosen district/mandal must never be offered (it showed other mandals' villages).
    // Places with land parcels come first (then by name), so the villages an officer would work in are at the top.
    const parcelsFirst = (xs: GeoNode[]) => [...xs].sort((a, b) => Number((b.parcels ?? 0) > 0) - Number((a.parcels ?? 0) > 0) || a.name.localeCompare(b.name));
    const districts = useLoad(() => GeoImportActions.browse().then(r => parcelsFirst(r.payload.children.filter(c => (c.villages ?? 0) > 0))), [], value.level !== "STATE");
    const mandals = useLoad(() => GeoImportActions.browse(value.districtId)
            .then(r => ({ parent: value.districtId, list: parcelsFirst(r.payload.children.filter(c => (c.villages ?? 0) > 0)) })),
        [value.districtId], !!value.districtId && (value.level === "MANDAL" || value.level === "VILLAGE"));
    const villages = useLoad(() => GeoImportActions.browse(value.districtId, value.mandalId)
            .then(r => ({ parent: value.mandalId, list: parcelsFirst(r.payload.children) })),
        [value.districtId, value.mandalId], !!value.mandalId && value.level === "VILLAGE");
    const mOpts = mandals.data && mandals.data.parent === value.districtId ? mandals.data.list : [];

    useEffect(() => {
        if (!levels.includes(value.level) && levels.length) onChange({ level: levels[0], villageIds: [] });
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [groupCode]);

    const vOpts = villages.data && villages.data.parent === value.mandalId ? villages.data.list : [];
    const chosen = vOpts.filter(v => value.villageIds.includes(v.id));
    const chosenParcels = chosen.reduce((s, v) => s + (v.parcels ?? 0), 0);

    return (
        <Stack spacing={2}>
            <TextField select label={tr("Works at")} value={levels.includes(value.level) ? value.level : ""} disabled={levels.length < 2}
                helperText={levels.length < 2 ? bi("Set by the role", "పాత్ర ద్వారా నిర్ణయించబడింది") : undefined}
                onChange={e => onChange({ level: e.target.value as Level, villageIds: [] })}>
                {levels.map(l => <MenuItem key={l} value={l}>{label("CS_GEO_LEVEL", l)}</MenuItem>)}
            </TextField>
            {value.level !== "STATE" && (
                <TextField select label={tr("District")} value={value.districtId ?? ""} onChange={e => onChange({ ...value, districtId: e.target.value, mandalId: undefined, villageIds: [] })}>
                    {(districts.data ?? []).map(d => <MenuItem key={d.id} value={d.id}>{withCount(d)}</MenuItem>)}
                </TextField>
            )}
            {(value.level === "MANDAL" || value.level === "VILLAGE") && (
                <TextField select label={tr("Mandal")} value={value.mandalId ?? ""} disabled={!value.districtId}
                    onChange={e => onChange({ ...value, mandalId: e.target.value, villageIds: [] })}>
                    {mOpts.map(m => <MenuItem key={m.id} value={m.id}>{withCount(m)}</MenuItem>)}
                </TextField>
            )}
            {value.level === "VILLAGE" && (
                <Autocomplete multiple disableCloseOnSelect options={vOpts} value={chosen} disabled={!value.mandalId} loading={villages.loading}
                    getOptionLabel={withCount} isOptionEqualToValue={(a, b) => a.id === b.id}
                    onChange={(_, vs) => onChange({ ...value, villageIds: vs.map(v => v.id) })}
                    renderTags={(vs, getTagProps) => vs.map((v, i) => <Chip size="small" label={v.name} {...getTagProps({ index: i })} key={v.id} />)}
                    renderInput={p => <TextField {...p} label={groupCode === "CS_FARMER" ? tr("Village") : bi("Villages (cluster)", "గ్రామాలు (సమూహం)")}
                        helperText={chosen.length ? bi(`${chosen.length} village${chosen.length === 1 ? "" : "s"}, ${chosenParcels.toLocaleString("en-IN")} land parcels`, `${chosen.length} గ్రామాలు, ${chosenParcels.toLocaleString("en-IN")} భూములు`)
                            : bi("Pick one or more villages", "ఒకటి లేదా ఎక్కువ గ్రామాలు ఎంచుకోండి")} />} />
            )}
        </Stack>
    );
}

const areaOf = (u: UserSummary): Area => {
    const lv = (u.scopes[0]?.level ?? "VILLAGE") as Level;
    return {
        level: lv, districtId: u.scopes[0]?.districtId ?? undefined, mandalId: u.scopes[0]?.mandalId ?? undefined,
        villageIds: u.scopes.filter(s => s.villageId).map(s => s.villageId!),
    };
};
const areaText = (u: UserSummary) => {
    if (!u.scopes.length) return bi("No area", "ప్రాంతం లేదు");
    const lv = u.scopes[0].level;
    const lvName = (l: string) => bi(`${l[0]}${l.slice(1).toLowerCase()}`, ({ STATE: "రాష్ట్రం", DISTRICT: "జిల్లా", MANDAL: "మండలం", VILLAGE: "గ్రామం" } as Record<string, string>)[l] ?? l);
    if (lv === "VILLAGE" && u.scopes.length > 1) return bi(`${u.scopes.length} villages`, `${u.scopes.length} గ్రామాలు`) + `: ${u.scopes.slice(0, 3).map(s => s.name).join(", ")}${u.scopes.length > 3 ? "…" : ""}`;
    return u.scopes.map(s => `${lvName(s.level)}: ${s.name ?? ""}`).join(", ");
};

export function UsersTile() {
    const { t, label, refreshKey, refresh } = useApp();
    const { has } = useAuth();
    const [page, setPage] = useState<GridPaginationModel>({ page: 0, pageSize: 25 });
    const [search, setSearch] = useState("");
    const [creating, setCreating] = useState(false);
    const [editing, setEditing] = useState<UserSummary | null>(null);
    const { data, loading } = useLoad(() => UserActions.list({ search: search || undefined }, page.pageSize, page.page * page.pageSize), [search, page, refreshKey]);
    const cols: GridColDef<UserSummary>[] = [
        { field: "fullName", headerName: t("fullName"), flex: 1, minWidth: 160 },
        { field: "username", headerName: t("username"), width: 160 },
        { field: "groupCode", headerName: t("role"), width: 190, valueGetter: p => label("CS_PERMISSION_GROUP", p.value) },
        { field: "scopes", headerName: t("scope"), flex: 1.4, minWidth: 220, valueGetter: p => areaText(p.row) },
        { field: "phone", headerName: t("phone"), width: 140 },
        { field: "lastLoginAt", headerName: tr("Last sign-in"), width: 150, valueGetter: p => (p.value ? new Date(p.value).toLocaleString("en-IN", { dateStyle: "medium", timeStyle: "short" }) : tr("Never")) },
        { field: "active", headerName: t("active"), width: 80, type: "boolean" },
    ];
    return (
        <Box sx={{ width: "100%", display: "flex", flexDirection: "column" }}>
            <Stack direction="row" spacing={1} sx={{ p: 1, alignItems: "center" }}>
                <TextField size="small" label={t("search")} value={search} onChange={e => setSearch(e.target.value)} />
                {has("CS_EDIT_USER") && <Button variant="contained" onClick={() => setCreating(true)}>{t("newUser")}</Button>}
                <Typography variant="caption" sx={{ color: INK.secondary }}>{has("CS_EDIT_USER") ? bi("Click a user to change details, area or password.", "వివరాలు, ప్రాంతం లేదా పాస్‌వర్డ్ మార్చడానికి వినియోగదారుపై క్లిక్ చేయండి.") : ""}</Typography>
            </Stack>
            <DataGrid sx={{ border: 0 }} rows={data?.payload ?? []} columns={cols} loading={loading} density="compact"
                paginationMode="server" rowCount={data?.totalCount ?? 0} paginationModel={page} onPaginationModelChange={setPage} pageSizeOptions={[25, 50]}
                onRowClick={p => has("CS_EDIT_USER") && setEditing(p.row)} />
            {creating && <CreateUserDialog onClose={c => { setCreating(false); if (c) refresh(); }} />}
            {editing && <EditUserDialog user={editing} onClose={c => { setEditing(null); if (c) refresh(); }} />}
        </Box>
    );
}

function CreateUserDialog({ onClose }: { onClose: (changed: boolean) => void }) {
    const { t, dict, label } = useApp();
    const { user } = useAuth();
    const notify = useNotify();
    const [form, setForm] = useState<Omit<CreateUserReq, "scopeLevel">>({ fullName: "", groupCode: "CS_FIELD_OFFICER", language: "te" });
    const [area, setArea] = useState<Area>({ level: "VILLAGE", villageIds: [] });
    const isFarmer = form.groupCode === "CS_FARMER";
    const roles = (dict.CS_PERMISSION_GROUP ?? []).filter(g => user?.groupCode === "CS_SYS_ADMIN" || !PRIVILEGED.includes(g.code));
    const set = (k: keyof CreateUserReq) => (e: React.ChangeEvent<HTMLInputElement>) => setForm(f => ({ ...f, [k]: e.target.value || undefined }));
    const submit = () => UserActions.create({
        ...form, scopeLevel: area.level, districtId: area.districtId, mandalId: area.mandalId,
        villageId: area.villageIds[0], villageIds: area.level === "VILLAGE" ? area.villageIds : undefined,
    }).then(r => { notify.success(r.message || "User created"); onClose(true); }).catch(notify.error);
    return (
        <Dialog open onClose={() => onClose(false)} fullWidth maxWidth="sm">
            <DialogTitle>{t("newUser")}</DialogTitle>
            <DialogContent>
                <Stack spacing={2} sx={{ mt: 1 }}>
                    <TextField select label={t("role")} value={form.groupCode} onChange={set("groupCode")}>
                        {roles.map(g => <MenuItem key={g.code} value={g.code}>{label("CS_PERMISSION_GROUP", g.code)}</MenuItem>)}
                    </TextField>
                    <TextField label={t("fullName")} value={form.fullName} onChange={set("fullName")} required />
                    <TextField label={`${t("fullName")} (తెలుగు)`} value={form.fullNameTe ?? ""} onChange={set("fullNameTe")} />
                    <TextField label={t("phone")} value={form.phone ?? ""} onChange={set("phone")} required={isFarmer} placeholder="+919876543210" />
                    {!isFarmer && <>
                        <TextField label={t("username")} value={form.username ?? ""} onChange={set("username")} required helperText={tr("For example aeo.kokkirala (letters, digits, . _ -)")} />
                        <TextField label={t("password")} type="password" value={form.password ?? ""} onChange={set("password")} required helperText={tr("10+ characters with a letter and a digit")} />
                    </>}
                    <Divider textAlign="left"><Typography variant="caption" sx={{ color: INK.secondary }}>{tr("Area")}</Typography></Divider>
                    <AreaPicker groupCode={form.groupCode} value={area} onChange={setArea} />
                </Stack>
            </DialogContent>
            <DialogActions><Button onClick={() => onClose(false)}>{t("cancel")}</Button><Button variant="contained" onClick={submit}>{t("save")}</Button></DialogActions>
        </Dialog>
    );
}

function EditUserDialog({ user: u, onClose }: { user: UserSummary; onClose: (changed: boolean) => void }) {
    const { t, label } = useApp();
    const { user: me } = useAuth();
    const notify = useNotify();
    const locked = PRIVILEGED.includes(u.groupCode) && me?.groupCode !== "CS_SYS_ADMIN";
    const isFarmer = u.groupCode === "CS_FARMER";
    const [details, setDetails] = useState({ fullName: u.fullName, fullNameTe: u.fullNameTe ?? "", phone: u.phone ?? "", email: u.email ?? "", language: u.language, active: u.active });
    const initial = useMemo(() => areaOf(u), [u]);
    const [area, setArea] = useState<Area>(initial);
    const [password, setPassword] = useState("");
    const [changed, setChanged] = useState(false);
    const areaChanged = JSON.stringify(area) !== JSON.stringify(initial);

    const saveDetails = () => UserActions.update({ id: u.id, ...details, fullNameTe: details.fullNameTe || undefined, phone: details.phone || undefined, email: details.email || undefined })
        .then(r => { notify.success(r.message || "Saved"); setChanged(true); }).catch(notify.error);
    const saveArea = () => UserActions.setScope({ userId: u.id, scopeLevel: area.level, districtId: area.districtId, mandalId: area.mandalId, villageIds: area.villageIds })
        .then(r => { notify.success(r.message || "Area updated"); setChanged(true); }).catch(notify.error);
    const reset = () => UserActions.resetPassword(u.id, password)
        .then(r => { notify.success(r.message || "Password reset"); setPassword(""); setChanged(true); }).catch(notify.error);

    return (
        <Dialog open onClose={() => onClose(changed)} fullWidth maxWidth="sm">
            <DialogTitle>
                {u.fullName}
                <Typography variant="body2" sx={{ color: INK.secondary }}>{u.username} · {label("CS_PERMISSION_GROUP", u.groupCode)}</Typography>
            </DialogTitle>
            <DialogContent>
                {locked && <Alert severity="info" sx={{ mb: 2 }}>{tr("Only a system administrator can change this account.")}</Alert>}
                <Stack spacing={2} sx={{ mt: 1 }}>
                    <Typography variant="subtitle2">{tr("Details")}</Typography>
                    <TextField label={t("fullName")} value={details.fullName} disabled={locked} onChange={e => setDetails({ ...details, fullName: e.target.value })} />
                    <TextField label={`${t("fullName")} (తెలుగు)`} value={details.fullNameTe} disabled={locked} onChange={e => setDetails({ ...details, fullNameTe: e.target.value })} />
                    <TextField label={t("phone")} value={details.phone} disabled={locked} onChange={e => setDetails({ ...details, phone: e.target.value })} />
                    <Stack direction="row" spacing={2} sx={{ alignItems: "center" }}>
                        <Typography variant="body2">{t("active")}</Typography>
                        <Switch checked={details.active} disabled={locked} onChange={e => setDetails({ ...details, active: e.target.checked })} />
                        <Box sx={{ flex: 1 }} />
                        <Button variant="outlined" disabled={locked} onClick={saveDetails}>{tr("Save details")}</Button>
                    </Stack>

                    <Divider />
                    <Typography variant="subtitle2">{tr("Area")}</Typography>
                    <Typography variant="body2" sx={{ color: INK.secondary, mt: "4px !important" }}>{bi("Now", "ఇప్పుడు")}: {areaText(u)}</Typography>
                    {isFarmer
                        ? <Typography variant="body2" sx={{ color: INK.secondary }}>{tr("A farmer's village comes from the farmer record.")}</Typography>
                        : <>
                            <AreaPicker groupCode={u.groupCode} value={area} onChange={setArea} />
                            <Box sx={{ textAlign: "right" }}>
                                <Button variant="outlined" disabled={locked || !areaChanged} onClick={saveArea}>{tr("Save area (transfer)")}</Button>
                            </Box>
                        </>}

                    {!isFarmer && <>
                        <Divider />
                        <Typography variant="subtitle2">{tr("Reset password")}</Typography>
                        <Stack direction="row" spacing={2} sx={{ alignItems: "flex-start" }}>
                            <TextField sx={{ flex: 1 }} type="password" label={tr("New password")} value={password} disabled={locked}
                                onChange={e => setPassword(e.target.value)} helperText={tr("10+ characters with a letter and a digit. Signs the user out everywhere.")} />
                            <Button variant="outlined" color="warning" disabled={locked || password.length < 10} onClick={reset} sx={{ mt: 1 }}>{tr("Reset")}</Button>
                        </Stack>
                    </>}
                </Stack>
            </DialogContent>
            <DialogActions><Button onClick={() => onClose(changed)}>{tr("Close")}</Button></DialogActions>
        </Dialog>
    );
}
