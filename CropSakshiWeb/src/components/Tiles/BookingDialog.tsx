import { Alert, Button, Dialog, DialogActions, DialogContent, DialogTitle, FormControlLabel, MenuItem, Stack, Switch, TextField, Typography } from "@mui/material";
import { useState } from "react";
import { BookingActions } from "../../api/actions/Actions";
import { BookingItem, ParcelFarmer } from "../../api/Types";
import { useApp } from "../../context/AppContext";
import { useNotify } from "../../context/NotifyContext";
import { INK } from "../Common/viz";

/* Officer-assisted crop booking (walkthrough step 6) — for farmers who can't use the mobile app.
 * Same endpoint and rules as the farmer's own booking (booking/create): booking must be open, sowing date inside the
 * season window, crops ≤ 110% of the mapped area. The officer must say WHICH holder is reporting when a survey number
 * has several (tenant + owner, joint owners); the server checks that person currently holds it. */

const newKey = () => (crypto.randomUUID ? crypto.randomUUID() : `bk-${Date.now()}-${Math.random().toString(36).slice(2)}`);
const isoDay = (d: Date) => d.toISOString().slice(0, 10);

/** Default reporter: the tenant (the person actually cultivating), else the only holder. */
function defaultFarmer(farmers: ParcelFarmer[]): string {
    const tenant = farmers.find(f => f.tenureCode === "TENANT");
    if (tenant) return tenant.farmerId;
    return farmers.length === 1 ? farmers[0].farmerId : "";
}

export function BookCropDialog({ parcelId, surveyLabel, areaHa, farmers, onClose }: {
    parcelId: string; surveyLabel: string; areaHa?: number | null; farmers: ParcelFarmer[]; onClose: (changed: boolean) => void;
}) {
    const { season, dict, label } = useApp();
    const notify = useNotify();
    const [key] = useState(newKey); // one key per opened form: a double click or retry can't create two bookings
    const [farmerId, setFarmerId] = useState(() => defaultFarmer(farmers));
    const [crop, setCrop] = useState("");
    const [area, setArea] = useState(areaHa != null ? Number(areaHa).toFixed(3) : "");
    const [inter, setInter] = useState(false);
    const [interCrop, setInterCrop] = useState("");
    const [interArea, setInterArea] = useState("");
    const [sowing, setSowing] = useState("");
    const [irrigation, setIrrigation] = useState("");
    const [notes, setNotes] = useState("");
    const [busy, setBusy] = useState(false);
    if (!season) return null;

    const minSow = isoDay(new Date(new Date(`${season.startDate}T00:00:00Z`).getTime() - 30 * 86400000));
    const maxSow = isoDay(new Date());
    const sowOk = !sowing || (sowing >= minSow && sowing <= maxSow);
    const items: BookingItem[] = [{ cropCode: crop, areaHa: Number(area), isIntercrop: false }];
    if (inter && interCrop && Number(interArea) > 0) items.push({ cropCode: interCrop, areaHa: Number(interArea), isIntercrop: true });
    const total = items.reduce((s, i) => s + (i.areaHa || 0), 0);
    const overArea = areaHa != null && total > Number(areaHa) * 1.1;
    const needFarmer = farmers.length > 1 && !farmerId;
    const valid = crop && Number(area) > 0 && sowOk && !overArea && !needFarmer && (!inter || (interCrop && Number(interArea) > 0));

    const save = () => {
        setBusy(true);
        BookingActions.create({
            parcelId, seasonId: season.id, sowingDate: sowing || null, irrigationCode: irrigation || null, items,
            notes: notes.trim() || null, idempotencyKey: key, capturedAt: new Date().toISOString(), farmerId: farmerId || null,
        }).then(r => { notify.success(r.message || "Crop booking saved"); onClose(true); }).catch(notify.error).finally(() => setBusy(false));
    };
    const crops = dict.CS_CROP ?? [];

    return (
        <Dialog open onClose={() => onClose(false)} fullWidth maxWidth="sm">
            <DialogTitle>
                Book crop · Sy. {surveyLabel}
                <Typography variant="body2" sx={{ color: INK.secondary }}>{season.seasonName} {season.agriYear} · on the farmer's behalf</Typography>
            </DialogTitle>
            <DialogContent>
                <Stack spacing={2} sx={{ mt: 1 }}>
                    {farmers.length === 0
                        ? <Alert severity="warning">No farmer holds this survey number, so the booking will not be credited to anyone. Link the holder under Farmers first if you know them.</Alert>
                        : (
                            <TextField select label="Who is reporting" value={farmerId} onChange={e => setFarmerId(e.target.value)} required={farmers.length > 1}
                                error={needFarmer} helperText={needFarmer ? "Several people hold this survey number: choose the one reporting" : "Defaults to the tenant (the cultivator) when there is one"}>
                                {farmers.map(f => (
                                    <MenuItem key={f.farmerId} value={f.farmerId}>
                                        {f.name} · {label("CS_TENURE", f.tenureCode ?? "")}{f.shareFraction != null && f.shareFraction < 1 ? ` (${Math.round(f.shareFraction * 100)}%)` : ""}{f.phoneMasked ? ` · ${f.phoneMasked}` : ""}
                                    </MenuItem>
                                ))}
                            </TextField>
                        )}
                    <Stack direction="row" spacing={2}>
                        <TextField select label="Main crop" value={crop} onChange={e => setCrop(e.target.value)} sx={{ flex: 2 }} required>
                            {crops.map(c => <MenuItem key={c.code} value={c.code}>{label("CS_CROP", c.code)}</MenuItem>)}
                        </TextField>
                        <TextField label="Area (ha)" value={area} onChange={e => setArea(e.target.value)} sx={{ flex: 1 }} inputProps={{ inputMode: "decimal" }}
                            error={!!area && !(Number(area) > 0)} />
                    </Stack>
                    <FormControlLabel control={<Switch checked={inter} onChange={e => setInter(e.target.checked)} />} label="Intercrop" />
                    {inter && (
                        <Stack direction="row" spacing={2}>
                            <TextField select label="Intercrop" value={interCrop} onChange={e => setInterCrop(e.target.value)} sx={{ flex: 2 }}>
                                {crops.filter(c => c.code !== crop).map(c => <MenuItem key={c.code} value={c.code}>{label("CS_CROP", c.code)}</MenuItem>)}
                            </TextField>
                            <TextField label="Area (ha)" value={interArea} onChange={e => setInterArea(e.target.value)} sx={{ flex: 1 }} inputProps={{ inputMode: "decimal" }} />
                        </Stack>
                    )}
                    {overArea && <Alert severity="error">Crops total {total.toFixed(3)} ha, more than the mapped {Number(areaHa).toFixed(3)} ha (+10% allowed).</Alert>}
                    <Stack direction="row" spacing={2}>
                        <TextField type="date" label="Sowing date" value={sowing} onChange={e => setSowing(e.target.value)} sx={{ flex: 1 }}
                            InputLabelProps={{ shrink: true }} inputProps={{ min: minSow, max: maxSow }} error={!sowOk}
                            helperText={!sowOk ? `Between ${minSow} and today` : "Optional"} />
                        <TextField select label="Water source" value={irrigation} onChange={e => setIrrigation(e.target.value)} sx={{ flex: 1 }} helperText="Optional">
                            <MenuItem value="">Not given</MenuItem>
                            {(dict.CS_IRRIGATION ?? []).map(d => <MenuItem key={d.code} value={d.code}>{label("CS_IRRIGATION", d.code)}</MenuItem>)}
                        </TextField>
                    </Stack>
                    <TextField label="Notes" value={notes} onChange={e => setNotes(e.target.value)} multiline minRows={2} placeholder="e.g. reported at the Rythu Vedika" />
                    <Typography variant="caption" sx={{ color: INK.secondary }}>
                        Recorded as reported by you for the farmer. A new booking replaces the earlier one for this survey number and season; the history keeps both.
                    </Typography>
                </Stack>
            </DialogContent>
            <DialogActions>
                <Button onClick={() => onClose(false)}>Cancel</Button>
                <Button variant="contained" disabled={!valid || busy} onClick={save}>Save booking</Button>
            </DialogActions>
        </Dialog>
    );
}
