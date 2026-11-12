import AddIcon from "@mui/icons-material/Add";
import CloudUploadIcon from "@mui/icons-material/CloudUpload";
import DownloadIcon from "@mui/icons-material/Download";
import { Alert, Box, Button, Chip, Dialog, DialogActions, DialogContent, DialogTitle, Divider, LinearProgress, List, ListItem, ListItemText, MenuItem, Stack, Switch, Tab, Table, TableBody, TableCell, TableHead, TableRow, Tabs, TextField, Typography } from "@mui/material";
import { DataGrid, GridColDef, GridPaginationModel } from "@mui/x-data-grid";
import { ChangeEvent, useEffect, useMemo, useRef, useState } from "react";
import { FarmerActions, GeoImportActions } from "../../api/actions/Actions";
import { FarmerImportRow, FarmerLand, FarmerProblem, FarmerSummary, GeoFileImport } from "../../api/Types";
import { useApp } from "../../context/AppContext";
import { useAuth } from "../../context/AuthContext";
import { useNotify } from "../../context/NotifyContext";
import { INK, STATUS } from "../Common/viz";
import { useLoad } from "../Common/useLoad";
import { csvCell, download, fmtDate, parseCsv, Stat } from "./GeographyTiles";
import { bi, srv, tr } from "../../i18n/tr";

/* Farmer registry — walkthrough step 4.
 * Revenue supplies "who holds which survey number" (RoR-1B / pattadar passbook extract). One file row = one farmer holding
 * one survey number; a farmer with three survey numbers has three rows with the same phone. The phone is the farmer's
 * identity and their OTP login. */

const syNo = (sy: string, sub?: string | null) => `${sy}${sub ? `/${sub}` : ""}`;
const fmtHa = (x?: number | null) => (x == null ? "" : `${Number(x).toLocaleString("en-IN", { maximumFractionDigits: 3 })} ha`);
/** Area held per holding; when the record gives none, fall back to the mapped field area × share (marked as an estimate). */
const heldHa = (l: FarmerLand): { ha: number; est: boolean } =>
    l.areaHeldHa != null ? { ha: l.areaHeldHa, est: false } : { ha: (l.mapAreaHa ?? 0) * (l.shareFraction ?? 1), est: true };
const sumHa = (lands: FarmerLand[]) => {
    const parts = lands.map(heldHa);
    const total = parts.reduce((s, p) => s + p.ha, 0);
    return lands.length === 0 ? "0 ha" : `${parts.some(p => p.est) ? "≈ " : ""}${fmtHa(total)}`;
};

/** "98480 12345", "+91-98480-12345", "919848012345" -> "+919848012345", or null when it is not an Indian mobile number. */
export function normPhone(raw: string): string | null {
    const d = raw.replace(/\D/g, "");
    const p = d.length === 10 ? `+91${d}` : d.length === 12 && d.startsWith("91") ? `+${d}` : "";
    return /^\+91[6-9]\d{9}$/.test(p) ? p : null;
}

// ------------------------------------------------------------------ place picker (district -> mandal -> village)

interface Place { districtId?: string; mandalId?: string; villageId?: string }

/** Lists only places inside the signed-in user's area; when there is exactly one choice it is picked automatically. */
function PlacePicker({ value, onChange, size = "small", villageRequired = false }: {
    value: Place; onChange: (p: Place) => void; size?: "small" | "medium"; villageRequired?: boolean;
}) {
    const districts = useLoad(() => GeoImportActions.browse().then(r => r.payload.children.filter(c => (c.villages ?? 0) > 0)), []);
    const mandals = useLoad(() => GeoImportActions.browse(value.districtId).then(r => r.payload.children.filter(c => (c.villages ?? 0) > 0)),
        [value.districtId], !!value.districtId);
    const villages = useLoad(() => GeoImportActions.browse(value.districtId, value.mandalId).then(r => r.payload.children), [value.mandalId], !!value.mandalId);
    useEffect(() => {
        const d = districts.data;
        if (d?.length === 1 && !value.districtId) onChange({ districtId: d[0].id });
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [districts.data]);
    useEffect(() => {
        const m = mandals.data;
        if (m?.length === 1 && value.districtId && !value.mandalId) onChange({ districtId: value.districtId, mandalId: m[0].id });
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [mandals.data]);
    const any = villageRequired ? [] : [<MenuItem key="" value=""><em>{bi("All", "అన్నీ")}</em></MenuItem>];
    return (
        <Stack direction={{ xs: "column", sm: "row" }} spacing={1} sx={{ flex: 1 }}>
            <TextField select size={size} label={tr("District")} value={value.districtId ?? ""} sx={{ minWidth: 160, flex: 1 }}
                onChange={e => onChange({ districtId: e.target.value || undefined })}>
                {any}{(districts.data ?? []).map(d => <MenuItem key={d.id} value={d.id}>{d.name}</MenuItem>)}
            </TextField>
            <TextField select size={size} label={tr("Mandal")} value={value.mandalId ?? ""} disabled={!value.districtId} sx={{ minWidth: 160, flex: 1 }}
                onChange={e => onChange({ districtId: value.districtId, mandalId: e.target.value || undefined })}>
                {any}{(mandals.data ?? []).map(m => <MenuItem key={m.id} value={m.id}>{m.name}</MenuItem>)}
            </TextField>
            <TextField select size={size} label={tr("Village")} value={value.villageId ?? ""} disabled={!value.mandalId} sx={{ minWidth: 180, flex: 1 }}
                error={villageRequired && !value.villageId} onChange={e => onChange({ ...value, villageId: e.target.value || undefined })}>
                {any}{(villages.data ?? []).map(v => <MenuItem key={v.id} value={v.id}>{v.name}{v.parcels ? ` · ${v.parcels} parcels` : ""}</MenuItem>)}
            </TextField>
        </Stack>
    );
}

// ------------------------------------------------------------------ list

function FarmersPanel({ reload }: { reload: number }) {
    const { label, place: villageLabel } = useApp();
    const { has } = useAuth();
    const [place, setPlace] = useState<Place>({});
    const [search, setSearch] = useState("");
    const [query, setQuery] = useState("");
    const [page, setPage] = useState<GridPaginationModel>({ page: 0, pageSize: 25 });
    const [bump, setBump] = useState(0);
    const [open, setOpen] = useState<FarmerSummary | "new" | null>(null);
    const filter = { districtId: place.districtId ?? null, mandalId: place.mandalId ?? null, villageId: place.villageId ?? null, search: query || null };
    const data = useLoad(() => FarmerActions.list(filter, page.pageSize, page.page * page.pageSize),
        [place.districtId, place.mandalId, place.villageId, query, page, reload, bump]);
    useEffect(() => setPage(p => ({ ...p, page: 0 })), [place.districtId, place.mandalId, place.villageId, query]);

    const tenureShort = (c?: string | null) => (c === "TENANT" ? bi(" (tenant)", " (కౌలు)") : c === "JOINT_OWNER" ? bi(" (joint)", " (ఉమ్మడి)") : "");
    const cols: GridColDef<FarmerSummary>[] = [
        { field: "fullName", headerName: tr("Farmer"), flex: 1, minWidth: 160 },
        { field: "fullNameTe", headerName: "పేరు", width: 150 },
        { field: "phone", headerName: tr("Phone"), width: 140 },
        { field: "passbookNumber", headerName: tr("Passbook"), width: 140 },
        { field: "villageName", headerName: tr("Home village"), width: 160, valueGetter: p => villageLabel(p.row.villageId, p.row.villageName) },
        { field: "lands", headerName: tr("Survey numbers"), flex: 1, minWidth: 180, sortable: false,
          valueGetter: p => p.row.lands.map(l => syNo(l.surveyNumber, l.subdivision) + tenureShort(l.tenureCode)).join(", ") },
        { field: "area", headerName: tr("Area held"), width: 100, sortable: false, valueGetter: p => sumHa(p.row.lands) },
        { field: "lastLoginAt", headerName: tr("Signed in"), width: 150, valueGetter: p => (p.value ? fmtDate(p.value) : tr("Never")) },
    ];
    const total = data.data?.totalCount ?? 0;
    return (
        <Stack spacing={1.5} sx={{ p: 2 }}>
            <Stack direction={{ xs: "column", md: "row" }} spacing={1} sx={{ alignItems: { md: "center" } }}>
                <PlacePicker value={place} onChange={setPlace} />
                <TextField size="small" label={tr("Name, phone or passbook")} value={search} sx={{ minWidth: 220 }}
                    onChange={e => setSearch(e.target.value)} onKeyDown={e => e.key === "Enter" && setQuery(search.trim())}
                    onBlur={() => setQuery(search.trim())} />
                {has("CS_EDIT_FARMER") && <Button variant="contained" startIcon={<AddIcon />} onClick={() => setOpen("new")} sx={{ whiteSpace: "nowrap" }}>{tr("Add farmer")}</Button>}
            </Stack>
            <Typography variant="body2" sx={{ color: INK.secondary }}>
                {bi(`${total.toLocaleString("en-IN")} farmer${total === 1 ? "" : "s"} in ${place.villageId ? "this village" : place.mandalId ? "this mandal" : place.districtId ? "this district" : "your area"}.`,
                    `${place.villageId ? "ఈ గ్రామంలో" : place.mandalId ? "ఈ మండలంలో" : place.districtId ? "ఈ జిల్లాలో" : "మీ ప్రాంతంలో"} ${total.toLocaleString("en-IN")} రైతులు.`)}
                {" "}{bi("Only survey numbers inside your area are listed.", "మీ ప్రాంతంలోని సర్వే నంబర్లు మాత్రమే చూపబడతాయి.")}
                {!has("CS_EDIT_FARMER") && bi(" Phone numbers are partly hidden for your role.", " మీ పాత్రకు ఫోన్ నంబర్లు పాక్షికంగా దాచబడ్డాయి.")}
            </Typography>
            {total === 0 && !data.loading && (
                <Alert severity="info">{bi("No farmers here yet.", "ఇక్కడ ఇంకా రైతులు లేరు.")} {has("CS_EDIT_FARMER")
                    ? bi("Import the Revenue farmer file in the Import tab, or add one farmer by hand.", "దిగుమతి ట్యాబ్‌లో రెవెన్యూ రైతుల ఫైల్ దిగుమతి చేయండి, లేదా ఒక్కో రైతును చేతితో జోడించండి.")
                    : bi("They appear once Revenue loads the farmer registry.", "రెవెన్యూ రైతుల రిజిస్ట్రీ లోడ్ చేసిన తర్వాత వారు కనిపిస్తారు.")}</Alert>
            )}
            <DataGrid rows={data.data?.payload ?? []} columns={cols} loading={data.loading} density="compact" sx={{ height: 520 }}
                paginationMode="server" rowCount={total} paginationModel={page} onPaginationModelChange={setPage} pageSizeOptions={[25, 50, 100]}
                onRowClick={p => setOpen(p.row)} getRowHeight={() => "auto"} />
            {open && <FarmerDialog farmer={open === "new" ? null : open} defaultPlace={place} label={label}
                onClose={changed => { setOpen(null); if (changed) setBump(x => x + 1); }} />}
        </Stack>
    );
}

// ------------------------------------------------------------------ one farmer

function FarmerDialog({ farmer, defaultPlace, label, onClose }: {
    farmer: FarmerSummary | null; defaultPlace: Place; label: (t: string, c?: string | null) => string; onClose: (changed: boolean) => void;
}) {
    const { dict, place: villageLabel } = useApp();
    const { has } = useAuth();
    const notify = useNotify();
    const canEdit = has("CS_EDIT_FARMER");
    const canLink = has("CS_EDIT_FARMER_LINK");
    const [f, setF] = useState<FarmerSummary | null>(farmer);
    const [changed, setChanged] = useState(false);
    const [form, setForm] = useState(() => ({
        fullName: farmer?.fullName ?? "", fullNameTe: farmer?.fullNameTe ?? "", phone: farmer?.phone ?? "", passbookNumber: farmer?.passbookNumber ?? "",
        aadhaarLast4: farmer?.aadhaarLast4 ?? "", genderCode: farmer?.genderCode ?? "", language: farmer?.language ?? "te", active: farmer?.active ?? true,
    }));
    const [home, setHome] = useState<Place>(farmer
        ? { districtId: farmer.districtId ?? undefined, mandalId: farmer.mandalId ?? undefined, villageId: farmer.villageId ?? undefined }
        : defaultPlace);
    const phoneOk = !!normPhone(form.phone);
    const aadhaarOk = !form.aadhaarLast4 || /^\d{4}$/.test(form.aadhaarLast4);
    const valid = form.fullName.trim() && phoneOk && aadhaarOk && !!home.villageId;

    const save = () => FarmerActions.save({
        id: f?.id ?? null, fullName: form.fullName.trim(), fullNameTe: form.fullNameTe.trim() || null, phone: form.phone,
        passbookNumber: form.passbookNumber.trim() || null, aadhaarLast4: form.aadhaarLast4.trim() || null, genderCode: form.genderCode || null,
        language: form.language, villageId: home.villageId!, active: form.active,
    }).then(r => { notify.success(r.message || "Saved"); setF(r.payload); setChanged(true); }).catch(notify.error);

    return (
        <Dialog open onClose={() => onClose(changed)} fullWidth maxWidth="md">
            <DialogTitle>
                {f ? bi(f.fullName, f.fullNameTe || f.fullName) : tr("Add farmer")}
                {f && <Typography variant="body2" sx={{ color: INK.secondary }}>
                    {[f.villageName && villageLabel(f.villageId, f.villageName), f.mandalName, f.districtName].filter(Boolean).join(", ")} · {f.lastLoginAt ? bi(`last signed in ${fmtDate(f.lastLoginAt)}`, `చివరి లాగిన్ ${fmtDate(f.lastLoginAt)}`) : bi("has not signed in yet", "ఇంకా లాగిన్ కాలేదు")}
                    {f.sourceReference ? ` · source: ${f.sourceReference}` : ""}
                </Typography>}
            </DialogTitle>
            <DialogContent>
                <Stack spacing={2} sx={{ mt: 1 }}>
                    <Typography variant="subtitle2">{tr("Details")}</Typography>
                    <Box sx={{ display: "grid", gridTemplateColumns: { xs: "1fr", sm: "1fr 1fr" }, gap: 2 }}>
                        <TextField label={tr("Full name")} value={form.fullName} disabled={!canEdit} required onChange={e => setForm({ ...form, fullName: e.target.value })} />
                        <TextField label={bi("Full name in Telugu", "పూర్తి పేరు (తెలుగులో)")} value={form.fullNameTe} disabled={!canEdit} onChange={e => setForm({ ...form, fullNameTe: e.target.value })} />
                        <TextField label={tr("Mobile (OTP login)")} value={form.phone} disabled={!canEdit} required error={!!form.phone && !phoneOk}
                            helperText={form.phone && !phoneOk ? bi("10-digit Indian mobile number", "10 అంకెల భారతీయ మొబైల్ నంబర్") : bi("The farmer signs in with this number", "రైతు ఈ నంబర్‌తో లాగిన్ అవుతారు")} onChange={e => setForm({ ...form, phone: e.target.value })} />
                        <TextField label={tr("Pattadar passbook number")} value={form.passbookNumber} disabled={!canEdit} onChange={e => setForm({ ...form, passbookNumber: e.target.value })} />
                        <TextField label={tr("Aadhaar — last 4 digits only")} value={form.aadhaarLast4} disabled={!canEdit} error={!aadhaarOk}
                            inputProps={{ maxLength: 4, inputMode: "numeric" }} helperText={!aadhaarOk ? bi("Exactly 4 digits", "సరిగ్గా 4 అంకెలు") : bi("Never store the full number", "పూర్తి నంబర్ ఎప్పుడూ నిల్వ చేయవద్దు")}
                            onChange={e => setForm({ ...form, aadhaarLast4: e.target.value.replace(/\D/g, "") })} />
                        <Stack direction="row" spacing={2}>
                            <TextField select label={tr("Gender")} value={form.genderCode} disabled={!canEdit} sx={{ flex: 1 }} onChange={e => setForm({ ...form, genderCode: e.target.value })}>
                                <MenuItem value=""><em>{bi("Not given", "ఇవ్వలేదు")}</em></MenuItem>
                                {(dict.CS_GENDER ?? []).map(g => <MenuItem key={g.code} value={g.code}>{label("CS_GENDER", g.code)}</MenuItem>)}
                            </TextField>
                            <TextField select label={tr("App language")} value={form.language} disabled={!canEdit} sx={{ flex: 1 }} onChange={e => setForm({ ...form, language: e.target.value })}>
                                <MenuItem value="te">తెలుగు</MenuItem><MenuItem value="en">{tr("English")}</MenuItem>
                            </TextField>
                        </Stack>
                    </Box>
                    <Box>
                        <Typography variant="body2" sx={{ color: INK.secondary, mb: 1 }}>{tr("Home village")}</Typography>
                        {canEdit ? <PlacePicker value={home} onChange={setHome} villageRequired size="small" />
                            : <Typography variant="body2">{f?.villageName ? villageLabel(f.villageId, f.villageName) : "—"}</Typography>}
                    </Box>
                    {canEdit && (
                        <Stack direction="row" spacing={2} sx={{ alignItems: "center" }}>
                            {f && <><Typography variant="body2">{tr("Can sign in")}</Typography>
                                <Switch checked={form.active} onChange={e => setForm({ ...form, active: e.target.checked })} /></>}
                            <Box sx={{ flex: 1 }} />
                            <Button variant="contained" disabled={!valid} onClick={save}>{f ? tr("Save details") : bi("Create farmer", "రైతును సృష్టించు")}</Button>
                        </Stack>
                    )}

                    {f && <>
                        <Divider />
                        <Holdings farmer={f} canLink={canLink} onChange={x => { setF(x); setChanged(true); }} />
                    </>}
                    {!f && <Alert severity="info">{tr("After the farmer is created you can add the survey numbers they hold.")}</Alert>}
                </Stack>
            </DialogContent>
            <DialogActions><Button onClick={() => onClose(changed)}>{tr("Close")}</Button></DialogActions>
        </Dialog>
    );
}

function Holdings({ farmer, canLink, onChange }: { farmer: FarmerSummary; canLink: boolean; onChange: (f: FarmerSummary) => void }) {
    const { dict, label, place: villageLabel } = useApp();
    const notify = useNotify();
    const [place, setPlace] = useState<Place>({ districtId: farmer.districtId ?? undefined, mandalId: farmer.mandalId ?? undefined, villageId: farmer.villageId ?? undefined });
    const parcels = useLoad(() => GeoImportActions.browse(place.districtId, place.mandalId, place.villageId).then(r => r.payload.parcels),
        [place.villageId], !!place.villageId);
    const [add, setAdd] = useState({ parcelId: "", tenureCode: "OWNER", area: "", share: "" });
    const held = new Set(farmer.lands.map(l => l.parcelId));
    const areaOk = !add.area || Number(add.area) > 0;
    const shareOk = !add.share || (Number(add.share) > 0 && Number(add.share) <= 1);

    const saveLand = () => FarmerActions.saveLand({
        farmerId: farmer.id, parcelId: add.parcelId, tenureCode: add.tenureCode,
        areaHeldHa: add.area ? Number(add.area) : null, shareFraction: add.share ? Number(add.share) : null,
    }).then(r => { notify.success(r.message || "Saved"); onChange(r.payload); setAdd({ parcelId: "", tenureCode: "OWNER", area: "", share: "" }); }).catch(notify.error);
    const end = (l: FarmerLand) => FarmerActions.endLand(l.linkId)
        .then(r => { notify.success(r.message || "Ended"); onChange(r.payload); }).catch(notify.error);

    return (
        <Stack spacing={1.5}>
            <Typography variant="subtitle2">{bi(`Land held (${farmer.lands.length} survey number${farmer.lands.length === 1 ? "" : "s"}, ${sumHa(farmer.lands)})`, `కలిగిన భూమి (${farmer.lands.length} సర్వే నంబర్లు, ${sumHa(farmer.lands)})`)}</Typography>
            {farmer.lands.length === 0
                ? <Typography variant="body2" sx={{ color: INK.secondary }}>{tr("No survey numbers linked yet.")}</Typography>
                : (
                    <Table size="small">
                        <TableHead><TableRow>
                            <TableCell>{bi("Sy.No", "సర్వే నం.")}</TableCell><TableCell>{tr("Village")}</TableCell><TableCell>{tr("Tenure")}</TableCell><TableCell align="right">{tr("Area held")}</TableCell>
                            <TableCell align="right">{tr("Share")}</TableCell><TableCell align="right">{bi("Mapped field", "పటంలో పొలం")}</TableCell><TableCell>{tr("Source")}</TableCell><TableCell>{bi("Since", "నుండి")}</TableCell>
                            {canLink && <TableCell />}
                        </TableRow></TableHead>
                        <TableBody>
                            {farmer.lands.map(l => {
                                const over = l.tenureCode !== "TENANT" && l.areaHeldHa != null && l.mapAreaHa != null && l.areaHeldHa > l.mapAreaHa * 1.1;
                                return (
                                    <TableRow key={l.linkId}>
                                        <TableCell>{syNo(l.surveyNumber, l.subdivision)}</TableCell>
                                        <TableCell>{villageLabel(l.villageId, l.villageName)}</TableCell>
                                        <TableCell>{label("CS_TENURE", l.tenureCode)}</TableCell>
                                        <TableCell align="right" sx={{ color: over ? STATUS.critical : undefined }} title={over ? bi("More than the mapped field", "పటంలోని పొలం కంటే ఎక్కువ") : l.areaHeldHa == null ? bi("Not given; estimated from the mapped field", "ఇవ్వలేదు; పటంలోని పొలం నుండి అంచనా") : undefined}>
                                            {l.areaHeldHa != null ? fmtHa(l.areaHeldHa) : <Box component="span" sx={{ color: INK.secondary }}>≈ {fmtHa(heldHa(l).ha)}</Box>}</TableCell>
                                        <TableCell align="right">{l.shareFraction != null ? `${Math.round(l.shareFraction * 100)}%` : ""}</TableCell>
                                        <TableCell align="right">{fmtHa(l.mapAreaHa)}</TableCell>
                                        <TableCell>{label("CS_LINK_SOURCE", l.linkSourceCode)}</TableCell>
                                        <TableCell>{l.validFrom}</TableCell>
                                        {canLink && <TableCell><Button size="small" color="warning" onClick={() => end(l)}>{tr("End")}</Button></TableCell>}
                                    </TableRow>
                                );
                            })}
                        </TableBody>
                    </Table>
                )}
            {canLink && (
                <Box sx={{ p: 1.5, border: `1px solid ${INK.grid}`, borderRadius: 1 }}>
                    <Typography variant="body2" sx={{ fontWeight: 600, mb: 1 }}>{tr("Add or correct a holding")}</Typography>
                    <Stack spacing={1}>
                        <PlacePicker value={place} onChange={p => { setPlace(p); setAdd(a => ({ ...a, parcelId: "" })); }} villageRequired />
                        <Stack direction={{ xs: "column", sm: "row" }} spacing={1}>
                            <TextField select size="small" label={tr("Survey number")} value={add.parcelId} disabled={!place.villageId} sx={{ minWidth: 160 }}
                                helperText={place.villageId && parcels.data?.length === 0 ? bi("No parcels loaded in this village", "ఈ గ్రామంలో భూములు లోడ్ కాలేదు") : " "}
                                onChange={e => setAdd({ ...add, parcelId: e.target.value })}>
                                {(parcels.data ?? []).map(p => <MenuItem key={p.id} value={p.id}>{syNo(p.surveyNumber, p.subdivision)}{p.areaHa ? ` · ${fmtHa(p.areaHa)}` : ""}{held.has(p.id) ? bi(" · held", " · ఉంది") : ""}</MenuItem>)}
                            </TextField>
                            <TextField select size="small" label={tr("Tenure")} value={add.tenureCode} sx={{ minWidth: 170 }} helperText=" " onChange={e => setAdd({ ...add, tenureCode: e.target.value })}>
                                {(dict.CS_TENURE ?? []).map(t => <MenuItem key={t.code} value={t.code}>{label("CS_TENURE", t.code)}</MenuItem>)}
                            </TextField>
                            <TextField size="small" label={tr("Area held (ha)")} value={add.area} error={!areaOk} helperText={!areaOk ? bi("More than 0", "0 కంటే ఎక్కువ") : " "} sx={{ width: 140 }}
                                inputProps={{ inputMode: "decimal" }} onChange={e => setAdd({ ...add, area: e.target.value })} />
                            <TextField size="small" label={tr("Share (0–1)")} value={add.share} error={!shareOk} helperText={!shareOk ? bi("e.g. 0.5", "ఉదా. 0.5") : bi("Joint owners", "ఉమ్మడి యజమానులు")} sx={{ width: 120 }}
                                inputProps={{ inputMode: "decimal" }} onChange={e => setAdd({ ...add, share: e.target.value })} />
                            <Box><Button variant="outlined" disabled={!add.parcelId || !areaOk || !shareOk} onClick={saveLand}>{held.has(add.parcelId) ? bi("Update", "నవీకరించు") : tr("Add")}</Button></Box>
                        </Stack>
                        <Typography variant="caption" sx={{ color: INK.secondary }}>{tr("Saved by hand = \"Verified by officer\". End a holding when the land is sold or the tenancy stops; the history is kept.")}</Typography>
                    </Stack>
                </Box>
            )}
        </Stack>
    );
}

// ------------------------------------------------------------------ import

const REQUIRED = ["village_code", "survey_number", "full_name", "phone", "tenure"];
const OPTIONAL = ["subdivision", "full_name_te", "passbook_number", "aadhaar_last4", "gender", "area_held_ha", "share_fraction", "source_reference"];
const INFO = ["village_name", "mandal_name", "district_name"];
const TEMPLATE_ROWS = [
    ["577184", "R1", "", "Sample Farmer 01", "నమూనా రైతు 01", "+919000000101", "SAMPLE-PB-0101", "", "MALE", "OWNER", "0.07", "", "SAMPLE (synthetic)"],
    ["577184", "R5", "", "Sample Farmer 05", "నమూనా రైతు 05", "+919000000105", "", "", "MALE", "TENANT", "0.15", "", "SAMPLE (synthetic)"],
    ["577184", "R6", "", "Sample Farmer 06", "నమూనా రైతు 06", "+919000000106", "SAMPLE-PB-0106", "", "FEMALE", "JOINT_OWNER", "0.10", "0.5", "SAMPLE (synthetic)"],
];
const BATCH = 200;

interface Line { line: number; v: Record<string, string> }
interface Problem { line: number; message: string; kind: "skipped" | "warning" }

function ImportPanel({ onImported }: { onImported: () => void }) {
    const { dict } = useApp();
    const notify = useNotify();
    const input = useRef<HTMLInputElement>(null);
    const [file, setFile] = useState<{ name: string; lines: Line[]; header: string[]; error?: string } | null>(null);
    const [sourceRef, setSourceRef] = useState("");
    const [progress, setProgress] = useState<{ done: number; total: number } | null>(null);
    const [result, setResult] = useState<{ ok: boolean; text: string } | null>(null);
    const [server, setServer] = useState<Problem[]>([]);
    const tenures = (dict.CS_TENURE ?? []).map(d => d.code);
    const genders = (dict.CS_GENDER ?? []).map(d => d.code);

    const onFile = (e: ChangeEvent<HTMLInputElement>) => {
        const f = e.target.files?.[0];
        e.target.value = "";
        if (!f) return;
        setResult(null); setServer([]);
        f.text().then(text => {
            const table = parseCsv(text);
            if (!table.length) { setFile({ name: f.name, lines: [], header: [], error: "The file is empty" }); return; }
            const header = table[0].map(h => h.replace(/^﻿/, "").trim().toLowerCase());
            const missing = REQUIRED.filter(c => !header.includes(c));
            const cols = [...REQUIRED, ...OPTIONAL];
            const lines = table.slice(1).map((cells, i) => {
                const v: Record<string, string> = {};
                cols.forEach(c => { v[c] = header.includes(c) ? (cells[header.indexOf(c)] ?? "").trim() : ""; });
                return { line: i + 2, v };
            });
            setFile({ name: f.name, lines, header, error: missing.length ? `Missing column(s): ${missing.join(", ")}` : undefined });
            const refs = Array.from(new Set(lines.map(l => l.v.source_reference).filter(Boolean)));
            if (!sourceRef && refs.length === 1) setSourceRef(refs[0]);
        }).catch(notify.error);
    };

    // Checks the browser can do; the server re-checks everything and also checks villages, survey numbers and existing farmers.
    const checked = useMemo(() => {
        const ok: Line[] = [], problems: Problem[] = [];
        if (!file || file.error) return { ok, problems };
        const num = (x: string) => (x === "" ? null : Number(x));
        for (const l of file.lines) {
            const v = l.v;
            const msg =
                !v.village_code ? "village_code is empty"
                : !v.survey_number ? "survey_number is empty"
                : !v.full_name ? "full_name is empty"
                : !normPhone(v.phone) ? `Phone '${v.phone}' is not a 10-digit Indian mobile number`
                : !tenures.includes(v.tenure.toUpperCase()) ? `Tenure '${v.tenure}' must be one of ${tenures.join(", ")}`
                : v.gender && !genders.includes(v.gender.toUpperCase()) ? `Gender '${v.gender}' must be one of ${genders.join(", ")}`
                : v.aadhaar_last4 && !/^\d{4}$/.test(v.aadhaar_last4) ? "aadhaar_last4: give only the last 4 digits (never the full Aadhaar number)"
                : v.area_held_ha && !(Number(num(v.area_held_ha)) > 0) ? `area_held_ha '${v.area_held_ha}' must be a number above 0`
                : v.share_fraction && !(Number(num(v.share_fraction)) > 0 && Number(num(v.share_fraction)) <= 1) ? `share_fraction '${v.share_fraction}' must be above 0 and at most 1`
                : null;
            if (msg) problems.push({ line: l.line, message: msg, kind: "skipped" }); else ok.push(l);
        }
        return { ok, problems };
    }, [file, tenures, genders]);

    const stats = useMemo(() => {
        const ok = checked.ok;
        return {
            farmers: new Set(ok.map(l => normPhone(l.v.phone))).size,
            survey: new Set(ok.map(l => `${l.v.village_code}|${l.v.survey_number}|${l.v.subdivision}`)).size,
            villages: new Set(ok.map(l => l.v.village_code)).size,
            tenants: ok.filter(l => l.v.tenure.toUpperCase() === "TENANT").length,
        };
    }, [checked]);
    const problems = [...(file?.error ? [{ line: 1, message: file.error, kind: "skipped" as const }] : []), ...checked.problems, ...server].sort((a, b) => a.line - b.line);

    const runImport = async () => {
        if (!file) return;
        const toRow = (l: Line): FarmerImportRow => ({
            rowNo: l.line, villageCode: l.v.village_code, surveyNumber: l.v.survey_number, subdivision: l.v.subdivision || null,
            fullName: l.v.full_name, fullNameTe: l.v.full_name_te || null, phone: l.v.phone, passbookNumber: l.v.passbook_number || null,
            aadhaarLast4: l.v.aadhaar_last4 || null, genderCode: l.v.gender ? l.v.gender.toUpperCase() : null, tenureCode: l.v.tenure.toUpperCase(),
            areaHeldHa: l.v.area_held_ha ? Number(l.v.area_held_ha) : null, shareFraction: l.v.share_fraction ? Number(l.v.share_fraction) : null,
            sourceReference: l.v.source_reference || null,
        });
        // Keep all rows of one farmer (phone) in the same batch so the server can check them together.
        const byPhone = new Map<string, Line[]>();
        checked.ok.forEach(l => { const k = normPhone(l.v.phone)!; byPhone.set(k, [...(byPhone.get(k) ?? []), l]); });
        const batches: Line[][] = [];
        let cur: Line[] = [];
        byPhone.forEach(ls => { if (cur.length + ls.length > BATCH && cur.length) { batches.push(cur); cur = []; } cur.push(...ls); });
        if (cur.length) batches.push(cur);

        const sum = { farmersCreated: 0, farmersUpdated: 0, landsLinked: 0, landsUpdated: 0 };
        const fromServer: Problem[] = [];
        setProgress({ done: 0, total: batches.length });
        try {
            for (let i = 0; i < batches.length; i++) {
                const r = (await FarmerActions.importRows(batches[i].map(toRow), sourceRef.trim() || null)).payload;
                sum.farmersCreated += r.farmersCreated; sum.farmersUpdated += r.farmersUpdated; sum.landsLinked += r.landsLinked; sum.landsUpdated += r.landsUpdated;
                const add = (ps: FarmerProblem[], kind: Problem["kind"]) => ps.forEach(p => fromServer.push({ line: p.rowNo, message: p.message, kind }));
                add(r.skipped, "skipped"); add(r.warnings, "warning");
                setProgress({ done: i + 1, total: batches.length });
            }
            setServer(fromServer);
            const skippedN = checked.problems.length + fromServer.filter(p => p.kind === "skipped").length;
            const warnN = fromServer.filter(p => p.kind === "warning").length;
            const text = `${sum.farmersCreated} new farmer(s), ${sum.farmersUpdated} updated; ${sum.landsLinked} survey-number holding(s) linked, ${sum.landsUpdated} updated.`
                + (skippedN ? ` ${skippedN} row(s) skipped.` : "") + (warnN ? ` ${warnN} warning(s) to review.` : "");
            setResult({ ok: true, text: bi(text, `${sum.farmersCreated} కొత్త రైతులు, ${sum.farmersUpdated} నవీకరించబడ్డారు; ${sum.landsLinked} సర్వే నంబర్ భూములు అనుసంధానించబడ్డాయి, ${sum.landsUpdated} నవీకరించబడ్డాయి.`
                + (skippedN ? ` ${skippedN} వరుసలు వదిలివేయబడ్డాయి.` : "") + (warnN ? ` ${warnN} హెచ్చరికలు చూడాలి.` : "")) });
            notify.success(tr("Farmers imported"));
            await FarmerActions.logFile({
                level: "farmer", fileName: file.name, format: "CSV", rowsRead: file.lines.length, imported: sum.landsLinked + sum.landsUpdated,
                skipped: skippedN, withBoundary: 0, outcome: `OK: ${text}`,
                problems: [...checked.problems, ...fromServer].sort((a, b) => a.line - b.line).map(p => `Line ${p.line}${p.kind === "warning" ? " (warning)" : ""}: ${p.message}`),
            }).catch(() => undefined);
            onImported();
        } catch (e) {
            notify.error(e);
            const text = "Stopped part-way. Batches before it are saved; importing the same file again is safe (farmers are matched by phone, holdings by survey number).";
            setResult({ ok: false, text: bi(text, "మధ్యలో ఆగిపోయింది. అంతకు ముందు బ్యాచ్‌లు సేవ్ అయ్యాయి; అదే ఫైల్‌ను మళ్ళీ దిగుమతి చేయడం సురక్షితం (రైతులు ఫోన్‌తో, భూములు సర్వే నంబర్‌తో సరిపోల్చబడతారు).") });
            await FarmerActions.logFile({ level: "farmer", fileName: file.name, format: "CSV", rowsRead: file.lines.length, imported: 0, skipped: 0, withBoundary: 0,
                outcome: `FAILED: ${text} ${e instanceof Error ? e.message : ""}`, problems: [] }).catch(() => undefined);
        } finally {
            setProgress(null);
        }
    };

    const previewCols: GridColDef<Line & { id: number }>[] = [
        { field: "line", headerName: tr("Line"), width: 70 },
        { field: "village", headerName: tr("Village code"), width: 110, valueGetter: p => p.row.v.village_code },
        { field: "sy", headerName: tr("Sy.No"), width: 90, valueGetter: p => syNo(p.row.v.survey_number, p.row.v.subdivision) },
        { field: "name", headerName: tr("Farmer"), flex: 1, minWidth: 160, valueGetter: p => p.row.v.full_name },
        { field: "phone", headerName: tr("Phone"), width: 140, valueGetter: p => normPhone(p.row.v.phone) },
        { field: "pb", headerName: tr("Passbook"), width: 140, valueGetter: p => p.row.v.passbook_number },
        { field: "tenure", headerName: tr("Tenure"), width: 120, valueGetter: p => p.row.v.tenure.toUpperCase() },
        { field: "area", headerName: tr("Area (ha)"), width: 90, valueGetter: p => p.row.v.area_held_ha },
        { field: "share", headerName: tr("Share"), width: 70, valueGetter: p => p.row.v.share_fraction },
    ];
    const problemCols: GridColDef<Problem & { id: number }>[] = [
        { field: "line", headerName: tr("Line"), width: 70 },
        { field: "kind", headerName: "", width: 100, renderCell: p => (
            <Chip size="small" variant="outlined" label={p.value === "warning" ? bi("Warning", "హెచ్చరిక") : bi("Skipped", "వదిలివేయబడింది")}
                icon={<Box component="span" sx={{ width: 8, height: 8, borderRadius: "50%", bgcolor: p.value === "warning" ? STATUS.warning : STATUS.critical, ml: "8px !important" }} />} />) },
        { field: "message", headerName: tr("Problem"), flex: 1, valueGetter: p => srv(p.value) },
    ];

    return (
        <Stack spacing={2} sx={{ p: 2 }}>
            <Box>
                <Typography variant="subtitle1" sx={{ fontWeight: 600 }}>{tr("Farmer registry file (CSV): one row per farmer per survey number")}</Typography>
                <Typography variant="body2" sx={{ color: INK.secondary, mb: 1 }}>
                    {tr("From the Revenue land record (RoR-1B / pattadar passbook extract). A farmer holding three survey numbers has three rows with the same phone. Owners and tenants of the same survey number each get a row. Villages and survey numbers must already be loaded under Geography. The phone becomes the farmer's OTP login. Give only the last 4 digits of Aadhaar, never the full number.")}
                </Typography>
                <Stack direction="row" sx={{ flexWrap: "wrap", gap: 0.5, mb: 1 }}>
                    {REQUIRED.map(c => <Chip key={c} size="small" label={c} sx={{ fontFamily: "monospace" }} />)}
                    {OPTIONAL.map(c => <Chip key={c} size="small" variant="outlined" label={`${c} (optional)`} sx={{ fontFamily: "monospace" }} />)}
                </Stack>
                <Typography variant="caption" component="div" sx={{ color: INK.secondary, mb: 1 }}>
                    tenure: {tenures.map(c => `${c}`).join(" / ")} · gender: {genders.join(" / ")} · share_fraction: for joint owners, e.g. 0.5 · {INFO.join(", ")} may be included for reading; they are not imported.
                </Typography>
                <Button size="small" startIcon={<DownloadIcon />}
                    onClick={() => download("farmers_template.csv", [[...REQUIRED.slice(0, 2), "subdivision", "full_name", "full_name_te", "phone", "passbook_number", "aadhaar_last4", "gender", "tenure", "area_held_ha", "share_fraction", "source_reference"].join(","), ...TEMPLATE_ROWS.map(r => r.map(csvCell).join(","))].join("\n"), "text/csv")}>
                    CSV template
                </Button>
            </Box>

            <Stack direction={{ xs: "column", md: "row" }} spacing={2} sx={{ alignItems: { md: "center" } }}>
                <TextField size="small" label={tr("Where this file comes from")} value={sourceRef} onChange={e => setSourceRef(e.target.value)} sx={{ minWidth: 340 }}
                    placeholder={tr("e.g. Revenue RoR-1B extract, Chinthapally, Nov 2026")} error={!sourceRef.trim()} helperText={!sourceRef.trim() ? "Required: recorded on every farmer and holding" : " "} />
                <input ref={input} type="file" accept=".csv,text/csv" hidden onChange={onFile} />
                <Button variant="contained" startIcon={<CloudUploadIcon />} onClick={() => input.current?.click()} disabled={!!progress}>{tr("Choose farmer file")}</Button>
                {file && <Typography variant="body2">{file.name} · {bi(`${file.lines.length.toLocaleString("en-IN")} rows read`, `${file.lines.length.toLocaleString("en-IN")} వరుసలు చదవబడ్డాయి`)}</Typography>}
            </Stack>

            {file && (
                <>
                    <Stack direction="row" spacing={3} sx={{ flexWrap: "wrap", rowGap: 1 }}>
                        <Stat label={tr("Rows ready")} value={checked.ok.length} />
                        <Stat label={tr("Farmers (phones)")} value={stats.farmers} />
                        <Stat label={tr("Survey numbers")} value={stats.survey} />
                        <Stat label={tr("Villages")} value={stats.villages} />
                        <Stat label={tr("Tenant rows")} value={stats.tenants} />
                        <Stat label={tr("Rows with problems")} value={problems.filter(p => p.kind === "skipped").length} tone={problems.some(p => p.kind === "skipped") ? STATUS.critical : STATUS.good} />
                    </Stack>
                    {problems.length > 0 && (
                        <Box>
                            <Typography variant="body2" sx={{ fontWeight: 600, mb: 0.5 }}>{tr("Skipped rows are not imported; fix the file and import it again (safe to repeat). Warnings are imported but worth checking.")}</Typography>
                            <DataGrid rows={problems.map((p, i) => ({ ...p, id: i }))} columns={problemCols} density="compact" hideFooter sx={{ height: 200 }} />
                        </Box>
                    )}
                    <DataGrid rows={checked.ok.map((l, i) => ({ ...l, id: i }))} columns={previewCols} density="compact" sx={{ height: 360 }}
                        pageSizeOptions={[25, 50, 100]} initialState={{ pagination: { paginationModel: { pageSize: 25 } } }} />
                    {progress && <Box><Typography variant="body2">{bi("Batch", "బ్యాచ్")} {progress.done} / {progress.total}</Typography>
                        <LinearProgress variant="determinate" value={(100 * progress.done) / Math.max(progress.total, 1)} /></Box>}
                    {result && <Alert severity={result.ok ? "success" : "warning"}>{result.text}</Alert>}
                    <Box>
                        <Button variant="contained" color="success" disabled={!checked.ok.length || !sourceRef.trim() || !!progress || !!file.error} onClick={runImport}>
                            {bi(`Import ${checked.ok.length.toLocaleString("en-IN")} row${checked.ok.length === 1 ? "" : "s"} (${stats.farmers} farmer${stats.farmers === 1 ? "" : "s"})`,
                                `${checked.ok.length.toLocaleString("en-IN")} వరుసలు దిగుమతి (${stats.farmers} రైతులు)`)}
                        </Button>
                    </Box>
                </>
            )}
        </Stack>
    );
}

// ------------------------------------------------------------------ history

function HistoryPanel({ reload }: { reload: number }) {
    const history = useLoad(() => FarmerActions.history().then(r => r.payload), [reload]);
    const [open, setOpen] = useState<GeoFileImport | null>(null);
    const rows = (history.data ?? []).map((h, i) => ({ ...h, id: i }));
    const cols: GridColDef<GeoFileImport & { id: number }>[] = [
        { field: "occurredAt", headerName: tr("When"), width: 170, valueGetter: p => fmtDate(p.value) },
        { field: "fullName", headerName: tr("By"), width: 160, valueGetter: p => p.value ?? p.row.username ?? "" },
        { field: "fileName", headerName: tr("File"), flex: 1, minWidth: 200 },
        { field: "rowsRead", headerName: tr("Rows read"), width: 95, type: "number" },
        { field: "imported", headerName: tr("Holdings saved"), width: 120, type: "number" },
        { field: "skipped", headerName: tr("Skipped"), width: 85, type: "number" },
        { field: "outcome", headerName: tr("Result"), flex: 1, minWidth: 220, valueGetter: p => String(p.value).replace(/^(OK|FAILED): /, "") },
    ];
    return (
        <Stack spacing={1.5} sx={{ p: 2 }}>
            <Typography variant="body2" sx={{ color: INK.secondary }}>{tr("Every farmer file imported from this screen, newest first. Click a row for the skipped rows and warnings.")}</Typography>
            {rows.length === 0 && !history.loading
                ? <Alert severity="info">{tr("No farmer files imported yet.")}</Alert>
                : <DataGrid rows={rows} columns={cols} loading={history.loading} density="compact" sx={{ height: 480 }} onRowClick={p => setOpen(p.row)}
                    pageSizeOptions={[25, 50]} initialState={{ pagination: { paginationModel: { pageSize: 25 } } }} />}
            {open && (
                <Dialog open onClose={() => setOpen(null)} fullWidth maxWidth="md">
                    <DialogTitle>{open.fileName}</DialogTitle>
                    <DialogContent>
                        <Typography variant="body2" sx={{ color: INK.secondary, mb: 1 }}>{fmtDate(open.occurredAt)} · {open.fullName ?? open.username}</Typography>
                        <Alert severity={open.outcome.startsWith("OK") ? "success" : "error"} sx={{ mb: 2 }}>{open.outcome.replace(/^(OK|FAILED): /, "")}</Alert>
                        <Typography variant="subtitle2">{bi("Skipped rows and warnings", "వదిలివేసిన వరుసలు మరియు హెచ్చరికలు")} ({open.problems.length})</Typography>
                        {open.problems.length === 0
                            ? <Typography variant="body2" sx={{ color: INK.secondary }}>{tr("None.")}</Typography>
                            : <List dense>{open.problems.map((p, i) => <ListItem key={i} disableGutters><ListItemText primary={p} /></ListItem>)}</List>}
                    </DialogContent>
                    <DialogActions><Button onClick={() => setOpen(null)}>{tr("Close")}</Button></DialogActions>
                </Dialog>
            )}
        </Stack>
    );
}

export function FarmersTile() {
    const { has } = useAuth();
    const canImport = has("CS_EDIT_FARMER");
    const [tab, setTab] = useState(0);
    const [reload, setReload] = useState(0);
    return (
        <Box sx={{ width: "100%", overflow: "auto" }}>
            <Tabs value={tab} onChange={(_, v) => setTab(v)} sx={{ px: 2, borderBottom: `1px solid ${INK.grid}` }}>
                <Tab label={tr("Farmers")} />
                {canImport && <Tab label={tr("Import")} />}
                {canImport && <Tab label={tr("Import history")} />}
            </Tabs>
            {tab === 0 && <FarmersPanel reload={reload} />}
            {tab === 1 && canImport && <ImportPanel onImported={() => setReload(x => x + 1)} />}
            {tab === 2 && canImport && <HistoryPanel reload={reload} />}
        </Box>
    );
}
