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
    const { season, dict, label, tx } = useApp();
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
        }).then(r => { notify.success(r.message || tx("Crop booking saved", "పంట నమోదు సేవ్ అయింది")); onClose(true); }).catch(notify.error).finally(() => setBusy(false));
    };
    const crops = dict.CS_CROP ?? [];

    return (
        <Dialog open onClose={() => onClose(false)} fullWidth maxWidth="sm">
            <DialogTitle>
                {tx("Book crop", "పంట నమోదు")} · {tx("Sy.", "సర్వే")} {surveyLabel}
                <Typography variant="body2" sx={{ color: INK.secondary }}>{season.seasonName} {season.agriYear} · on the farmer's behalf</Typography>
            </DialogTitle>
            <DialogContent>
                <Stack spacing={2} sx={{ mt: 1 }}>
                    {farmers.length === 0
                        ? <Alert severity="warning">{tx("No farmer holds this survey number, so the booking will not be credited to anyone. Link the holder under Farmers first if you know them.", "ఈ సర్వే నంబర్‌కు రైతు అనుసంధానం లేదు, కాబట్టి ఈ నమోదు ఎవరికీ జమ కాదు. తెలిస్తే ముందుగా రైతులు పేజీలో అనుసంధానించండి.")}</Alert>
                        : (
                            <TextField select label={tx("Who is reporting", "ఎవరు నమోదు చేస్తున్నారు")} value={farmerId} onChange={e => setFarmerId(e.target.value)} required={farmers.length > 1}
                                error={needFarmer} helperText={needFarmer ? tx("Several people hold this survey number: choose the one reporting", "ఈ సర్వే నంబర్‌కు పలువురు ఉన్నారు: నమోదు చేస్తున్నవారిని ఎంచుకోండి") : tx("Defaults to the tenant (the cultivator) when there is one", "కౌలుదారు (సాగు చేసేవారు) ఉంటే వారే డిఫాల్ట్")}>
                                {farmers.map(f => (
                                    <MenuItem key={f.farmerId} value={f.farmerId}>
                                        {f.name} · {label("CS_TENURE", f.tenureCode ?? "")}{f.shareFraction != null && f.shareFraction < 1 ? ` (${Math.round(f.shareFraction * 100)}%)` : ""}{f.phoneMasked ? ` · ${f.phoneMasked}` : ""}
                                    </MenuItem>
                                ))}
                            </TextField>
                        )}
                    <Stack direction="row" spacing={2}>
                        <TextField select label={tx("Main crop", "ప్రధాన పంట")} value={crop} onChange={e => setCrop(e.target.value)} sx={{ flex: 2 }} required>
                            {crops.map(c => <MenuItem key={c.code} value={c.code}>{label("CS_CROP", c.code)}</MenuItem>)}
                        </TextField>
                        <TextField label={tx("Area (ha)", "విస్తీర్ణం (హె)")} value={area} onChange={e => setArea(e.target.value)} sx={{ flex: 1 }} inputProps={{ inputMode: "decimal" }}
                            error={!!area && !(Number(area) > 0)} />
                    </Stack>
                    <FormControlLabel control={<Switch checked={inter} onChange={e => setInter(e.target.checked)} />} label={tx("Intercrop", "అంతర పంట")} />
                    {inter && (
                        <Stack direction="row" spacing={2}>
                            <TextField select label={tx("Intercrop", "అంతర పంట")} value={interCrop} onChange={e => setInterCrop(e.target.value)} sx={{ flex: 2 }}>
                                {crops.filter(c => c.code !== crop).map(c => <MenuItem key={c.code} value={c.code}>{label("CS_CROP", c.code)}</MenuItem>)}
                            </TextField>
                            <TextField label={tx("Area (ha)", "విస్తీర్ణం (హె)")} value={interArea} onChange={e => setInterArea(e.target.value)} sx={{ flex: 1 }} inputProps={{ inputMode: "decimal" }} />
                        </Stack>
                    )}
                    {overArea && <Alert severity="error">{tx(`Crops total ${total.toFixed(3)} ha, more than the mapped ${Number(areaHa).toFixed(3)} ha (+10% allowed).`, `పంటల మొత్తం ${total.toFixed(3)} హె, కొలిచిన ${Number(areaHa).toFixed(3)} హె కంటే ఎక్కువ (+10% అనుమతి).`)}</Alert>}
                    <Stack direction="row" spacing={2}>
                        <TextField type="date" label={tx("Sowing date", "విత్తిన తేదీ")} value={sowing} onChange={e => setSowing(e.target.value)} sx={{ flex: 1 }}
                            InputLabelProps={{ shrink: true }} inputProps={{ min: minSow, max: maxSow }} error={!sowOk}
                            helperText={!sowOk ? tx(`Between ${minSow} and today`, `${minSow} నుండి ఈరోజు మధ్య`) : tx("Optional", "ఐచ్ఛికం")} />
                        <TextField select label={tx("Water source", "నీటి వనరు")} value={irrigation} onChange={e => setIrrigation(e.target.value)} sx={{ flex: 1 }} helperText={tx("Optional", "ఐచ్ఛికం")}>
                            <MenuItem value="">{tx("Not given", "ఇవ్వలేదు")}</MenuItem>
                            {(dict.CS_IRRIGATION ?? []).map(d => <MenuItem key={d.code} value={d.code}>{label("CS_IRRIGATION", d.code)}</MenuItem>)}
                        </TextField>
                    </Stack>
                    <TextField label={tx("Notes", "గమనికలు")} value={notes} onChange={e => setNotes(e.target.value)} multiline minRows={2} placeholder={tx("e.g. reported at the Rythu Vedika", "ఉదా. రైతు వేదికలో నమోదు")} />
                    <Typography variant="caption" sx={{ color: INK.secondary }}>
                        {tx("Recorded as reported by you for the farmer. A new booking replaces the earlier one for this survey number and season; the history keeps both.", "రైతు తరఫున మీరు నమోదు చేసినట్లు రికార్డు అవుతుంది. కొత్త నమోదు ఈ సర్వే నంబర్ మరియు సీజన్‌కు పాతదాన్ని భర్తీ చేస్తుంది; చరిత్రలో రెండూ ఉంటాయి.")}
                    </Typography>
                </Stack>
            </DialogContent>
            <DialogActions>
                <Button onClick={() => onClose(false)}>{tx("Cancel", "రద్దు")}</Button>
                <Button variant="contained" disabled={!valid || busy} onClick={save}>{tx("Save booking", "నమోదు సేవ్ చేయండి")}</Button>
            </DialogActions>
        </Dialog>
    );
}
