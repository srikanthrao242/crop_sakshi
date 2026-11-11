import AddIcon from "@mui/icons-material/Add";
import { Alert, Box, Button, Chip, Dialog, DialogActions, DialogContent, DialogTitle, FormControlLabel, LinearProgress, MenuItem, Paper, Stack, Switch, TextField, Typography } from "@mui/material";
import { useState } from "react";
import { SeasonActions } from "../../api/actions/Actions";
import { SeasonDetail } from "../../api/Types";
import { useApp } from "../../context/AppContext";
import { useAuth } from "../../context/AuthContext";
import { useNotify } from "../../context/NotifyContext";
import { INK, STATUS } from "../Common/viz";
import { useLoad } from "../Common/useLoad";
import { fmtDate } from "./GeographyTiles";
import { tr } from "../../i18n/tr";

/* Seasons — walkthrough step 5.
 * A season (e.g. Kharif 2026-27) is what farmers book crops against and what satellite runs, verification and reports are
 * grouped by. A new season starts with booking CLOSED; the State Admin opens it when farmers should start reporting
 * and closes it when the reporting window ends. */

const today = () => new Date().toISOString().slice(0, 10);
const iso = (y: number, m: number, d: number) => `${y}-${String(m).padStart(2, "0")}-${String(d).padStart(2, "0")}`;
/** Usual Telangana windows; the admin can change them. */
const DEFAULT_DATES: Record<string, (y: number) => [string, string]> = {
    KHARIF: y => [iso(y, 6, 1), iso(y, 11, 30)],
    RABI: y => [iso(y, 11, 15), iso(y + 1, 3, 31)],
    SUMMER: y => [iso(y + 1, 2, 1), iso(y + 1, 5, 31)],
};
const agriYear = (y: number) => `${y}-${String((y + 1) % 100).padStart(2, "0")}`;
const fmtDay = (d: string) => new Date(`${d}T00:00:00`).toLocaleDateString("en-IN", { day: "numeric", month: "short", year: "numeric" });

function state(s: SeasonDetail): { text: string; color: string } {
    if (!s.active) return { text: "Retired", color: STATUS.neutral };
    if (s.bookingOpen) return { text: "Booking open", color: STATUS.good };
    if (s.endDate < today()) return { text: "Ended", color: STATUS.neutral };
    return { text: "Booking closed", color: STATUS.warning };
}

function SeasonCard({ s, canEdit, onChanged, onEdit }: { s: SeasonDetail; canEdit: boolean; onChanged: () => void; onEdit: () => void }) {
    const { lang } = useApp();
    const notify = useNotify();
    const st = state(s);
    const pct = s.parcelsInArea ? Math.round((100 * s.parcelsBooked) / s.parcelsInArea) : 0;
    const toggle = () => SeasonActions.setBooking(s.id, !s.bookingOpen)
        .then(r => { notify.success(r.message); onChanged(); }).catch(notify.error);
    return (
        <Paper variant="outlined" sx={{ p: 2 }}>
            <Stack direction={{ xs: "column", sm: "row" }} spacing={2} sx={{ alignItems: { sm: "flex-start" } }}>
                <Box sx={{ flex: 1 }}>
                    <Stack direction="row" spacing={1} sx={{ alignItems: "center" }}>
                        <Typography variant="h6" sx={{ fontWeight: 600 }}>{lang === "te" && s.seasonNameTe ? s.seasonNameTe : s.seasonName} {s.agriYear}</Typography>
                        <Chip size="small" variant="outlined" label={st.text}
                            icon={<Box component="span" sx={{ width: 8, height: 8, borderRadius: "50%", bgcolor: st.color, ml: "8px !important" }} />} />
                    </Stack>
                    <Typography variant="body2" sx={{ color: INK.secondary }}>
                        {fmtDay(s.startDate)} – {fmtDay(s.endDate)}
                        {s.bookingOpenedAt && ` · booking opened ${fmtDate(s.bookingOpenedAt)}`}
                        {s.bookingClosedAt && !s.bookingOpen && ` · closed ${fmtDate(s.bookingClosedAt)}`}
                    </Typography>
                    <Box sx={{ mt: 1.5, maxWidth: 520 }}>
                        <Stack direction="row" sx={{ justifyContent: "space-between" }}>
                            <Typography variant="body2">{tr("Survey numbers with a crop booked (your area)")}</Typography>
                            <Typography variant="body2" sx={{ fontWeight: 600 }}>{s.parcelsBooked.toLocaleString("en-IN")} / {s.parcelsInArea.toLocaleString("en-IN")} · {pct}%</Typography>
                        </Stack>
                        <LinearProgress variant="determinate" value={pct} sx={{ height: 6, borderRadius: 3, my: 0.5 }} />
                        <Typography variant="caption" sx={{ color: INK.secondary }}>
                            {s.farmersBooked.toLocaleString("en-IN")} farmer(s) have reported · {s.parcelsPredicted.toLocaleString("en-IN")} survey number(s) have a satellite prediction
                        </Typography>
                    </Box>
                </Box>
                {canEdit && (
                    <Stack direction={{ xs: "row", sm: "column" }} spacing={1} sx={{ minWidth: 160 }}>
                        {s.active && (s.bookingOpen || s.endDate >= today()) && (
                            <Button variant={s.bookingOpen ? "outlined" : "contained"} color={s.bookingOpen ? "warning" : "success"} onClick={toggle}>
                                {s.bookingOpen ? "Close booking" : "Open booking"}
                            </Button>
                        )}
                        <Button variant="text" onClick={onEdit}>{tr("Change dates")}</Button>
                    </Stack>
                )}
            </Stack>
        </Paper>
    );
}

function SeasonDialog({ season, existing, onClose }: { season: SeasonDetail | null; existing: SeasonDetail[]; onClose: (changed: boolean) => void }) {
    const { dict, label } = useApp();
    const notify = useNotify();
    const thisYear = new Date().getFullYear();
    const years = [thisYear - 1, thisYear, thisYear + 1];
    const [code, setCode] = useState(season?.seasonCode ?? "KHARIF");
    const [year, setYear] = useState(season ? Number(season.agriYear.slice(0, 4)) : thisYear);
    const [dates, setDates] = useState<[string, string]>(season ? [season.startDate, season.endDate] : DEFAULT_DATES.KHARIF(thisYear));
    const [active, setActive] = useState(season?.active ?? true);
    const pick = (c: string, y: number) => { setCode(c); setYear(y); setDates((DEFAULT_DATES[c] ?? DEFAULT_DATES.KHARIF)(y)); };
    const duplicate = !season && existing.some(s => s.seasonCode === code && s.agriYear === agriYear(year));
    const datesOk = dates[0] && dates[1] && dates[1] > dates[0];

    const save = () => (season
        ? SeasonActions.update({ id: season.id, startDate: dates[0], endDate: dates[1], active })
        : SeasonActions.create({ seasonCode: code, agriYear: agriYear(year), startDate: dates[0], endDate: dates[1] }))
        .then(r => { notify.success(r.message); onClose(true); }).catch(notify.error);

    return (
        <Dialog open onClose={() => onClose(false)} fullWidth maxWidth="sm">
            <DialogTitle>{season ? `${season.seasonName} ${season.agriYear}` : "New season"}</DialogTitle>
            <DialogContent>
                <Stack spacing={2} sx={{ mt: 1 }}>
                    {!season && (
                        <Stack direction="row" spacing={2}>
                            <TextField select label={tr("Season")} value={code} sx={{ flex: 1 }} onChange={e => pick(e.target.value, year)}>
                                {(dict.CS_SEASON_TYPE ?? []).map(t => <MenuItem key={t.code} value={t.code}>{label("CS_SEASON_TYPE", t.code)}</MenuItem>)}
                            </TextField>
                            <TextField select label={tr("Agricultural year")} value={year} sx={{ flex: 1 }} onChange={e => pick(code, Number(e.target.value))}>
                                {years.map(y => <MenuItem key={y} value={y}>{agriYear(y)}</MenuItem>)}
                            </TextField>
                        </Stack>
                    )}
                    <Stack direction="row" spacing={2}>
                        <TextField type="date" label={tr("Starts")} value={dates[0]} sx={{ flex: 1 }} InputLabelProps={{ shrink: true }}
                            onChange={e => setDates([e.target.value, dates[1]])} />
                        <TextField type="date" label={tr("Ends")} value={dates[1]} sx={{ flex: 1 }} InputLabelProps={{ shrink: true }} error={!datesOk}
                            helperText={!datesOk ? "Must be after the start" : " "} onChange={e => setDates([dates[0], e.target.value])} />
                    </Stack>
                    <Typography variant="body2" sx={{ color: INK.secondary }}>
                        A farmer's sowing date must fall between these dates. {season ? "Dates can't be moved away from sowing dates already booked." : "The usual window for this season is filled in; adjust if this year differs."}
                    </Typography>
                    {season && (
                        <FormControlLabel control={<Switch checked={active} disabled={season.bookingOpen} onChange={e => setActive(e.target.checked)} />}
                            label={season.bookingOpen ? "Active (close booking before retiring)" : active ? "Active" : "Retired: hidden from season pickers"} />
                    )}
                    {duplicate && <Alert severity="warning">{label("CS_SEASON_TYPE", code)} {agriYear(year)} already exists.</Alert>}
                    {!season && <Alert severity="info">The season is created with booking <b>closed</b>. Open booking when farmers should start reporting crops.</Alert>}
                </Stack>
            </DialogContent>
            <DialogActions>
                <Button onClick={() => onClose(false)}>{tr("Cancel")}</Button>
                <Button variant="contained" disabled={!datesOk || duplicate} onClick={save}>{season ? "Save" : "Create season"}</Button>
            </DialogActions>
        </Dialog>
    );
}

export function SeasonsTile() {
    const { has } = useAuth();
    const { reloadSeasons } = useApp();
    const canEdit = has("CS_EDIT_SEASON");
    const [retired, setRetired] = useState(false);
    const [bump, setBump] = useState(0);
    const [editing, setEditing] = useState<SeasonDetail | "new" | null>(null);
    const list = useLoad(() => SeasonActions.list(retired).then(r => r.payload), [retired, bump]);
    const changed = () => { setBump(x => x + 1); reloadSeasons(); };
    const seasons = list.data ?? [];
    return (
        <Box sx={{ width: "100%", overflow: "auto" }}>
            <Stack spacing={2} sx={{ p: 2 }}>
                <Stack direction={{ xs: "column", sm: "row" }} spacing={2} sx={{ alignItems: { sm: "center" } }}>
                    <Typography variant="body2" sx={{ color: INK.secondary, flex: 1 }}>
                        A season is what farmers book crops against and what satellite runs and reports are grouped by.
                        Farmers can report a crop only while its booking is open.
                    </Typography>
                    <FormControlLabel control={<Switch size="small" checked={retired} onChange={e => setRetired(e.target.checked)} />} label={tr("Show retired")} />
                    {canEdit && <Button variant="contained" startIcon={<AddIcon />} onClick={() => setEditing("new")}>{tr("New season")}</Button>}
                </Stack>
                {list.loading && <LinearProgress />}
                {!list.loading && seasons.length === 0 && (
                    <Alert severity="info">No seasons yet. {canEdit ? "Create the current season (e.g. Kharif) and open booking when farmers should start reporting." : "The State Admin creates them."}</Alert>
                )}
                {seasons.map(s => <SeasonCard key={s.id} s={s} canEdit={canEdit} onChanged={changed} onEdit={() => setEditing(s)} />)}
            </Stack>
            {editing && <SeasonDialog season={editing === "new" ? null : editing} existing={seasons}
                onClose={c => { setEditing(null); if (c) changed(); }} />}
        </Box>
    );
}
