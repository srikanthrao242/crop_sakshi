import AgricultureIcon from "@mui/icons-material/Agriculture";
import BadgeIcon from "@mui/icons-material/Badge";
import GavelIcon from "@mui/icons-material/Gavel";
import SatelliteAltIcon from "@mui/icons-material/SatelliteAlt";
import { Box, Button, Chip, Divider, LinearProgress, List, ListItem, ListItemIcon, ListItemText, Stack, Typography } from "@mui/material";
import { useState } from "react";
import { ParcelActions, SatelliteActions } from "../../api/actions/Actions";
import { ParcelDetail, Prediction } from "../../api/Types";
import { useApp } from "../../context/AppContext";
import { StringKey } from "../../i18n/strings";
import { useAuth } from "../../context/AuthContext";
import { CropChip, dt, ha, IllustrativeChip, pct, RegisterStatusChip } from "../Common/Chips";
import { useLoad } from "../Common/useLoad";
import { NdviChart } from "../Common/NdviChart";
import { CropProbabilities, RadarChart } from "../Common/RadarChart";
import { INK, SERIES } from "../Common/viz";
import { BookCropDialog } from "./BookingDialog";
import { AssignDialog, RequestInspectionDialog, ResolveDialog } from "./TaskDialogs";
import { srv } from "../../i18n/tr";

function EvidenceColumn({ title, color, icon, children }: { title: string; color: string; icon: JSX.Element; children: React.ReactNode }) {
    return (
        <Box sx={{ flex: "1 1 150px", borderTop: `3px solid ${color}`, pt: 1, px: 1 }}>
            <Stack direction="row" spacing={0.5} alignItems="center" sx={{ color: INK.secondary, mb: 0.5 }}>
                {icon}<Typography variant="overline">{title}</Typography>
            </Stack>
            {children}
        </Box>
    );
}

/** A crop the model has never learned cannot be predicted: say so, and say how it gets learned, so the field reads as
 *  "not yet" rather than "the model is wrong" (FLOWS 12.5). The model's crops are the keys of its probabilities. */
function UnknownCropNote({ prediction, actual }: { prediction?: Prediction; actual?: { code: string; byOfficer: boolean } }) {
    const { tx, label } = useApp();
    const known = Object.keys(prediction?.probabilities ?? {});
    if (!actual || known.length === 0 || known.includes(actual.code) || ["FALLOW", "OTHER"].includes(actual.code)) return null;
    const crop = label("CS_CROP", actual.code);
    const list = known.filter(c => !["FALLOW", "OTHER"].includes(c)).map(c => label("CS_CROP", c)).join(", ");
    return (
        <Box sx={{ mt: 1, p: 1, borderRadius: 1, bgcolor: "#E8F0F8" }}>
            <Typography variant="body2" sx={{ fontWeight: 600, color: "#2F6FB0" }}>
                {tx(`${crop} is not in this model yet`, `${crop} ఇంకా ఈ మోడల్‌లో లేదు`)}
            </Typography>
            <Typography variant="caption" component="div">
                {tx(`The model knows ${known.length} crops (${list}), so it cannot name ${crop}. A crop is added at the next training once 15 fields of it are verified in 3 villages. `,
                    `మోడల్‌కు ${known.length} పంటలు తెలుసు (${list}), కాబట్టి ${crop} ను చెప్పలేదు. ఒక పంటకు 3 గ్రామాల్లో 15 పొలాలు ధృవీకరించబడితే తదుపరి శిక్షణలో అది చేరుతుంది. `)}
                {actual.byOfficer
                    ? tx("This field's verification counts towards that.", "ఈ పొలం ధృవీకరణ దానికి లెక్కలోకి వస్తుంది.")
                    : tx("An officer's verification of this field would count towards that.", "ఈ పొలాన్ని అధికారి ధృవీకరిస్తే అది లెక్కలోకి వస్తుంది.")}
            </Typography>
        </Box>
    );
}

function SatelliteEvidence({ parcelId, prediction, actual }: { parcelId: string; prediction?: Prediction; actual?: { code: string; byOfficer: boolean } }) {
    const { t, season, refreshKey, label } = useApp();
    const { data, loading } = useLoad(() => SatelliteActions.series(season!.id, [parcelId]).then(r => r.payload), [parcelId, season?.id, refreshKey], !!season);
    if (!season) return null;
    const start = new Date(season.startDate);
    const from = new Date(start.getTime() - 30 * 86400000);
    const to = new Date(Math.min(new Date(season.endDate).getTime(), Date.now()));
    const optical = (data ?? []).filter(p => p.sourceCode !== "S1_RTC"); // radar has no NDVI
    const radar = (data ?? []).filter(p => p.sourceCode === "S1_RTC");
    const hint = (k: StringKey) => <Typography variant="caption" component="div" sx={{ color: INK.secondary, mb: 0.5 }}>{t(k)}</Typography>;
    return (
        <>
            <Divider sx={{ my: 1.5 }} />
            <Typography variant="overline" sx={{ color: INK.secondary }}>{t("satellite")}</Typography>
            {hint("ndviHint")}
            {loading && !data ? <LinearProgress /> : <NdviChart points={optical} from={from} to={to} seasonStart={start} t={t} />}
            <Divider sx={{ my: 1.5 }} />
            <Typography variant="overline" sx={{ color: INK.secondary }}>{t("radarTitle")}</Typography>
            {hint("radarHint")}
            {loading && !data ? <LinearProgress /> : <RadarChart points={radar} from={from} to={to} seasonStart={start} t={t} />}
            {prediction?.probabilities && (
                <>
                    <Divider sx={{ my: 1.5 }} />
                    <Typography variant="overline" sx={{ color: INK.secondary }}>{t("whyCrop")}</Typography>
                    <CropProbabilities probabilities={prediction.probabilities} chosen={prediction.cropCode} label={c => label("CS_CROP", c)} />
                    {prediction.statusReason && <Typography variant="body2" sx={{ mt: 1 }}>{srv(prediction.statusReason)}</Typography>}
                    {prediction.modelIsExperimental && <Typography variant="caption" component="div" sx={{ color: INK.secondary, mt: 0.5 }}>{t("provisionalNote")}</Typography>}
                    <UnknownCropNote prediction={prediction} actual={actual} />
                </>
            )}
        </>
    );
}

export default function ParcelDetailTile() {
    const { t, tx, season, selectedParcelId, refreshKey, refresh, label, place } = useApp();
    const { has } = useAuth();
    const { data, loading } = useLoad<ParcelDetail>(
        () => ParcelActions.detail(selectedParcelId!, season!.id).then(r => r.payload),
        [selectedParcelId, season?.id, refreshKey], !!selectedParcelId && !!season,
    );
    const [dialog, setDialog] = useState<null | { kind: "request" | "book" } | { kind: "assign" | "resolve"; taskId: string; crop?: string }>(null);
    const close = (changed: boolean) => { setDialog(null); if (changed) refresh(); };

    if (!selectedParcelId) return <Typography sx={{ p: 2, color: INK.muted }}>{t("selectParcel")}</Typography>;
    if (loading && !data) return <LinearProgress sx={{ width: "100%" }} />;
    if (!data) return null;

    const s = data.summary;
    const latest = data.predictions[0];
    const farmerV = data.verifications.find(v => v.sourceCode === "FARMER");
    const officerV = data.verifications.find(v => v.sourceCode === "FIELD_OFFICER");
    const supervisorV = data.verifications.find(v => v.sourceCode === "SUPERVISOR");
    const booking = data.bookings.find(b => !b.superseded);
    // What the field really grows, best evidence first: an officer's or supervisor's verification, else the farmer's word.
    const officerCrop = supervisorV?.cropCode ?? officerV?.cropCode;
    const farmerCrop = farmerV?.cropCode ?? booking?.items[0]?.cropCode;
    const actual = officerCrop ? { code: officerCrop, byOfficer: true } : farmerCrop ? { code: farmerCrop, byOfficer: false } : undefined;

    const history = [
        ...data.bookings.map(b => ({ at: b.createdAt, icon: <AgricultureIcon />, text: `${tx("Crop reported by", "పంట నమోదు చేసినవారు")} ${b.reportedByName ?? tx("farmer", "రైతు")}${b.farmerName && b.farmerName !== b.reportedByName ? ` ${tx("for", "తరఫున")} ${b.farmerName}` : ""}: ${b.items.map(i => `${label("CS_CROP", i.cropCode)} ${i.areaHa} ha`).join(", ")}${b.superseded ? tx(" (superseded)", " (మార్చబడింది)") : ""}` })),
        ...data.predictions.map(p => ({ at: p.createdAt, icon: <SatelliteAltIcon />, text: `${p.modelName} ${p.modelVersion}: ${p.cropCode ? label("CS_CROP", p.cropCode) : tx("no crop", "పంట లేదు")} · ${label("CS_PREDICTION_STATUS", p.statusCode)}${p.confidence != null ? ` · ${pct(p.confidence)}` : ""}${p.isIllustrative ? ` · ${t("illustrative")}` : ""} · ${tx("images to", "చిత్రాలు")} ${dt(p.evidenceCutoff)}` })),
        ...data.verifications.map(v => ({ at: v.uploadedAt, icon: v.sourceCode === "SUPERVISOR" ? <GavelIcon /> : <BadgeIcon />, text: `${label("CS_EVIDENCE_SOURCE", v.sourceCode)} (${v.verifiedByName ?? ""}): ${label("CS_VERIFICATION_DECISION", v.decisionCode)} ${label("CS_CROP", v.cropCode)}${v.notes ? ` — “${v.notes}”` : ""}${v.gpsAccuracyM != null ? ` · GPS ±${v.gpsAccuracyM} m` : ""}` })),
    ].sort((a, b) => b.at.localeCompare(a.at));

    return (
        <Box sx={{ width: "100%", p: 1.5 }}>
            <Stack direction="row" spacing={1} alignItems="center" flexWrap="wrap" useFlexGap>
                <Typography variant="h6">{tx("Sy.", "సర్వే")} {s.surveyNumber}{s.subdivision && `/${s.subdivision}`}</Typography>
                <Typography variant="body2" sx={{ color: INK.secondary }}>{place(s.villageId, s.villageName, s.villageNameTe)} · {ha(s.areaHa)}</Typography>
                <RegisterStatusChip status={s.registerStatus} />
                {s.isDemo && <Chip size="small" color="warning" variant="outlined" label={label("CS_PARCEL_SOURCE", data.sourceCode)} />}
                <Box sx={{ flex: 1 }} />
                {has("CS_CREATE_BOOKING") && season?.bookingOpen && <Button size="small" variant="contained" startIcon={<AgricultureIcon />} onClick={() => setDialog({ kind: "book" })}>{tx("Book crop", "పంట నమోదు")}</Button>}
                {has("CS_ASSIGN_TASK") && <Button size="small" variant="outlined" onClick={() => setDialog({ kind: "request" })}>{t("createTask")}</Button>}
            </Stack>

            {/* Who holds this survey number (Revenue record / officer link). Not the same as who reported the crop. */}
            <Stack direction="row" spacing={0.75} sx={{ mt: 0.75 }} flexWrap="wrap" useFlexGap alignItems="center">
                <Typography variant="body2" sx={{ color: INK.secondary }}>{tx("Held by:", "భూమి కలిగినవారు:")}</Typography>
                {data.farmers.length === 0
                    ? <Typography variant="body2" sx={{ color: INK.muted }}>{tx("no farmer linked", "రైతు అనుసంధానం లేదు")}{has("CS_EDIT_FARMER_LINK", "CS_EDIT_FARMER") ? tx(" (link the holder under Administration → Farmers)", " (నిర్వహణ → రైతులు లో అనుసంధానించండి)") : ""}</Typography>
                    : data.farmers.map(f => (
                        <Chip key={f.farmerId} size="small" variant="outlined"
                            label={`${f.name} · ${label("CS_TENURE", f.tenureCode ?? "") || tx("holder", "కలిగినవారు")}${f.shareFraction != null && f.shareFraction < 1 ? ` ${Math.round(f.shareFraction * 100)}%` : ""}${f.phoneMasked ? ` · ${f.phoneMasked}` : ""}`} />
                    ))}
            </Stack>

            <Stack direction="row" spacing={1} sx={{ mt: 1.5 }} flexWrap="wrap" useFlexGap>
                <EvidenceColumn title={t("farmer")} color={SERIES.farmer} icon={<AgricultureIcon fontSize="small" />}>
                    {booking ? booking.items.map(i => <div key={i.cropCode}><CropChip code={i.cropCode} /> <Typography variant="caption">{i.areaHa} ha{i.isIntercrop && tx(" (intercrop)", " (అంతర పంట)")}</Typography></div>)
                        : <Typography variant="body2" sx={{ color: INK.muted }}>{t("noData")}</Typography>}
                    {booking?.farmerName && <Typography variant="caption" component="div" sx={{ color: INK.secondary }}>{tx("For", "తరఫున")} {booking.farmerName}</Typography>}
                    {booking?.sowingDate && <Typography variant="caption" component="div" sx={{ color: INK.secondary }}>{tx("Sown", "విత్తిన తేదీ")} {dt(booking.sowingDate)}</Typography>}
                    {farmerV && <Typography variant="caption" component="div" sx={{ color: INK.secondary }}>{label("CS_VERIFICATION_DECISION", farmerV.decisionCode)}: {label("CS_CROP", farmerV.cropCode)}</Typography>}
                </EvidenceColumn>
                <EvidenceColumn title={t("model")} color={SERIES.model} icon={<SatelliteAltIcon fontSize="small" />}>
                    {latest ? (<>
                        <Stack direction="row" spacing={0.5} alignItems="center"><CropChip code={latest.cropCode} />
                            <Typography variant="body2">{pct(latest.confidence)}</Typography></Stack>
                        <Typography variant="caption" component="div" sx={{ color: INK.secondary }}>{label("CS_PREDICTION_STATUS", latest.statusCode)}{latest.statusReason && ` — ${srv(latest.statusReason)}`}</Typography>
                        <Typography variant="caption" component="div" sx={{ color: INK.secondary }}>{t("observations")}: {latest.observationCount} · {t("evidenceCutoff")} {dt(latest.evidenceCutoff)}</Typography>
                        <Stack direction="row" spacing={0.5} sx={{ mt: 0.5 }}>
                            <IllustrativeChip show={latest.isIllustrative} />
                            {latest.modelIsExperimental && <Chip size="small" variant="outlined" label={t("experimental")} />}
                        </Stack>
                    </>) : <Typography variant="body2" sx={{ color: INK.muted }}>{t("noData")}</Typography>}
                </EvidenceColumn>
                <EvidenceColumn title={`${t("officer")} / ${t("register")}`} color={SERIES.register} icon={<BadgeIcon fontSize="small" />}>
                    {officerV ? <div><CropChip code={officerV.cropCode} /> <Typography variant="caption">{officerV.verifiedByName}</Typography></div>
                        : <Typography variant="body2" sx={{ color: INK.muted }}>{t("noData")}</Typography>}
                    {supervisorV && <Typography variant="caption" component="div">{t("supervisor")}: {label("CS_CROP", supervisorV.cropCode)}</Typography>}
                    <Typography variant="caption" component="div" sx={{ mt: 0.5, color: INK.secondary }}>{t("register")}: <b>{label("CS_CROP", s.registerCropCode)}</b></Typography>
                </EvidenceColumn>
            </Stack>

            {data.tasks.filter(x => x.statusCode !== "RESOLVED" && x.statusCode !== "CANCELLED").map(task => (
                <Stack key={task.id} direction="row" spacing={1} alignItems="center" sx={{ mt: 1.5, p: 1, bgcolor: "#f6f5f0", borderRadius: 1 }} flexWrap="wrap" useFlexGap>
                    <Chip size="small" label={label("CS_TASK_REASON", task.reasonCode)} />
                    <Typography variant="body2">{label("CS_TASK_STATUS", task.statusCode)}{task.assignedToName && ` · ${tx(task.assignedToName, task.assignedToNameTe || task.assignedToName)}`}{task.dueDate && ` · ${t("due")} ${dt(task.dueDate)}`}</Typography>
                    <Box sx={{ flex: 1 }} />
                    {has("CS_ASSIGN_TASK") && <Button size="small" onClick={() => setDialog({ kind: "assign", taskId: task.id })}>{t("assign")}</Button>}
                    {has("CS_RESOLVE_DISPUTE") && <Button size="small" variant="contained" onClick={() => setDialog({ kind: "resolve", taskId: task.id, crop: officerV?.cropCode ?? farmerV?.cropCode })}>{t("resolve")}</Button>}
                </Stack>
            ))}

            {has("CS_VIEW_SATELLITE", "CS_MANAGE_JOBS") && <SatelliteEvidence parcelId={s.id} prediction={latest} actual={actual} />}

            <Divider sx={{ my: 1.5 }} />
            <Typography variant="overline" sx={{ color: INK.secondary }}>{t("history")}</Typography>
            <List dense disablePadding>
                {history.map((h, i) => (
                    <ListItem key={i} disableGutters>
                        <ListItemIcon sx={{ minWidth: 32, color: INK.muted }}>{h.icon}</ListItemIcon>
                        <ListItemText primary={h.text} secondary={new Date(h.at).toLocaleString("en-IN")} />
                    </ListItem>
                ))}
            </List>

            {dialog?.kind === "book" && <BookCropDialog parcelId={s.id} surveyLabel={`${s.surveyNumber}${s.subdivision ? `/${s.subdivision}` : ""}`}
                areaHa={s.areaHa} farmers={data.farmers} onClose={close} />}
            {dialog?.kind === "request" && <RequestInspectionDialog open parcelId={s.id} villageId={s.villageId} onClose={close} />}
            {dialog?.kind === "assign" && <AssignDialog open taskId={dialog.taskId} villageId={s.villageId} onClose={close} />}
            {dialog?.kind === "resolve" && <ResolveDialog open taskId={dialog.taskId} suggestedCrop={dialog.crop} onClose={close} />}
        </Box>
    );
}
