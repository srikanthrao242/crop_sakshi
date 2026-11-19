import CheckCircleOutlineIcon from "@mui/icons-material/CheckCircleOutline";
import CloudUploadIcon from "@mui/icons-material/CloudUploadOutlined";
import ErrorOutlineIcon from "@mui/icons-material/ErrorOutline";
import HelpOutlineIcon from "@mui/icons-material/HelpOutline";
import WarningAmberIcon from "@mui/icons-material/WarningAmber";
import { Alert, Box, Button, Chip, LinearProgress, MenuItem, Stack, TextField, Tooltip, Typography } from "@mui/material";
import { DataGrid, GridColDef } from "@mui/x-data-grid";
import React, { useMemo, useState } from "react";
import { InsightActions, TaskActions } from "../../api/actions/Actions";
import { AreaComparison, InsuranceCheckRow, ProcurementRow } from "../../api/Types";
import { useApp } from "../../context/AppContext";
import { useAuth } from "../../context/AuthContext";
import { useNotify } from "../../context/NotifyContext";
import { useLoad } from "../Common/useLoad";
import { InsuranceUploadDialog } from "./InsuranceUpload";
import { AreaRunDialog, OfficialStatsUploadDialog } from "./OfficialStats";
import SatelliteAltIcon from "@mui/icons-material/SatelliteAlt";
import { bi } from "../../i18n/tr";
import { INK, SERIES, STATUS } from "../Common/viz";

// ================================================================ shared bits
function Legend({ items }: { items: { name: string; color: string }[] }) {
    return (
        <Stack direction="row" spacing={2} sx={{ mb: 1 }} role="list" aria-label="legend">
            {items.map(s => (
                <Stack key={s.name} direction="row" spacing={0.75} alignItems="center" role="listitem">
                    <Box sx={{ width: 12, height: 12, borderRadius: "3px", bgcolor: s.color }} />
                    <Typography variant="body2" sx={{ color: INK.secondary }}>{s.name}</Typography>
                </Stack>
            ))}
        </Stack>
    );
}

/** One horizontal bar with a value label (labels always visible: aqua/orange are under 3:1 on the surface). */
function HBar({ value, max, color, tip, text }: { value: number; max: number; color: string; tip: string; text: string }) {
    return (
        <Tooltip placement="right" title={tip}>
            <Box sx={{ display: "flex", alignItems: "center", height: 14, my: "2px", cursor: "default" }}>
                <Box sx={{ width: `${(value / max) * 80}%`, minWidth: value > 0 ? 3 : 0, height: 10, bgcolor: color, borderRadius: "0 4px 4px 0" }} />
                <Typography variant="caption" sx={{ ml: 0.75, color: INK.secondary, whiteSpace: "nowrap" }}>{text}</Typography>
            </Box>
        </Tooltip>
    );
}

const fmtHa = (v: number) => `${Math.round(v).toLocaleString("en-IN")} ha`;

// ================================================================ 1. satellite area vs official statistics
/** Per mandal: grouped bars per crop, satellite estimate (orange, "model") vs official DES figure (aqua, "register"). */
export function AreaComparisonTile() {
    const { t, label, seasons, refreshKey } = useApp();
    const { has } = useAuth();
    const [bump, setBump] = useState(0);
    const [dialog, setDialog] = useState<"upload" | "run" | null>(null);
    const { data, loading } = useLoad(() => InsightActions.areaComparison(undefined).then(r => r.payload), [refreshKey, bump]);
    const actions = (
        <>
            <Stack direction="row" spacing={1} sx={{ px: 2, pt: 2 }}>
                {has("CS_IMPORT_DATA") && <Button size="small" variant="outlined" startIcon={<CloudUploadIcon />} onClick={() => setDialog("upload")}>{bi("Upload official areas", "అధికారిక విస్తీర్ణాలు అప్‌లోడ్")}</Button>}
                {has("CS_RUN_SATELLITE") && <Button size="small" variant="outlined" startIcon={<SatelliteAltIcon />} onClick={() => setDialog("run")}>{bi("Estimate a mandal", "మండలాన్ని అంచనా వేయండి")}</Button>}
            </Stack>
            {dialog === "upload" && <OfficialStatsUploadDialog onClose={c => { setDialog(null); if (c) setBump(x => x + 1); }} />}
            {dialog === "run" && <AreaRunDialog onClose={() => setDialog(null)} />}
        </>
    );
    const groups = useMemo(() => {
        const m = new Map<string, AreaComparison[]>();
        (data ?? []).forEach(r => { const k = `${r.seasonId}|${r.mandalId}`; m.set(k, [...(m.get(k) ?? []), r]); });
        return Array.from(m.values());
    }, [data]);
    if (loading && !data) return <LinearProgress sx={{ width: "100%" }} />;
    if (!groups.length) return <Box sx={{ width: "100%" }}>{actions}<Typography sx={{ p: 2, color: INK.muted }}>{t("noEstimates")}</Typography></Box>;
    const seasonName = (id: string) => { const s = seasons.find(x => x.id === id); return s ? `${s.seasonName} ${s.agriYear}` : ""; };
    return (
        <Box sx={{ width: "100%", overflow: "auto" }}>
            {actions}
            <Box sx={{ p: 2 }}>
            <Legend items={[{ name: t("satelliteEstimate"), color: SERIES.model }, { name: t("official"), color: SERIES.register }]} />
            <Box sx={{ display: "grid", gridTemplateColumns: { xs: "1fr", md: "repeat(auto-fit, minmax(320px, 1fr))" }, gap: 3 }}>
                {groups.map(rows => {
                    const head = rows[0];
                    const shown = rows.filter(r => r.estimatedHa >= 1 || (r.officialHa ?? 0) >= 1)
                        .sort((a, b) => Math.max(b.estimatedHa, b.officialHa ?? 0) - Math.max(a.estimatedHa, a.officialHa ?? 0));
                    const max = Math.max(1, ...shown.flatMap(r => [r.estimatedHa, r.officialHa ?? 0]));
                    const est = rows.reduce((s, r) => s + r.estimatedHa, 0);
                    const off = rows.reduce((s, r) => s + (r.officialHa ?? 0), 0);
                    return (
                        <Box key={`${head.seasonId}${head.mandalId}`}>
                            <Typography variant="subtitle2" sx={{ color: INK.primary }}>{head.mandalName} · {head.districtName}</Typography>
                            <Typography variant="caption" component="div" sx={{ color: INK.secondary }}>
                                {seasonName(head.seasonId)} · {fmtHa(est)} vs {fmtHa(off)} · {head.cellsTotal?.toLocaleString("en-IN")} {t("cellsAnalysed")} ({head.cellSizeM} m)
                            </Typography>
                            <Typography variant="caption" component="div" sx={{ color: INK.muted, mb: 1 }}>
                                {head.method}{head.model ? ` · ${head.model}` : ""}
                            </Typography>
                            {head.modelIsExperimental && <Chip size="small" variant="outlined" sx={{ mb: 1 }} label={t("experimental")} />}
                            {shown.map(r => (
                                <Box key={r.cropCode} sx={{ display: "grid", gridTemplateColumns: "96px 1fr 56px", alignItems: "center", mb: 1 }}>
                                    <Typography variant="body2" noWrap sx={{ pr: 1 }}>{label("CS_CROP", r.cropCode)}</Typography>
                                    <Box>
                                        <HBar value={r.estimatedHa} max={max} color={SERIES.model} text={fmtHa(r.estimatedHa)}
                                            tip={`${label("CS_CROP", r.cropCode)} · ${t("satelliteEstimate")}: ${fmtHa(r.estimatedHa)}`} />
                                        <HBar value={r.officialHa ?? 0} max={max} color={SERIES.register} text={r.officialHa == null ? "—" : fmtHa(r.officialHa)}
                                            tip={`${label("CS_CROP", r.cropCode)} · ${t("official")}: ${r.officialHa == null ? "—" : fmtHa(r.officialHa)}${r.officialSource ? ` (${r.officialSource})` : ""}`} />
                                    </Box>
                                    <Typography variant="caption" sx={{ color: INK.secondary, textAlign: "right" }}>
                                        {r.diffPct == null ? "" : `${r.diffPct > 0 ? "+" : ""}${Math.round(Number(r.diffPct))}%`}
                                    </Typography>
                                </Box>
                            ))}
                        </Box>
                    );
                })}
            </Box>
            </Box>
        </Box>
    );
}

// ================================================================ 2. insurance integrity
type Tone = "critical" | "warning" | "good" | "neutral";
const TONE_COLOR: Record<Tone, string> = { critical: STATUS.critical, warning: STATUS.warning, good: STATUS.good, neutral: STATUS.neutral };
const TONE_ICON: Record<Tone, React.ReactElement> = {
    critical: <ErrorOutlineIcon fontSize="small" />, warning: <WarningAmberIcon fontSize="small" />,
    good: <CheckCircleOutlineIcon fontSize="small" />, neutral: <HelpOutlineIcon fontSize="small" />,
};
const CHECKS: Record<string, { tone: Tone; en: string; te: string; hint: string; hintTe?: string }> = {
    VERIFIED_MISMATCH: { tone: "critical", en: "Differs from verified register", te: "రిజిస్టర్‌తో తేడా", hint: "Declared crop differs from the officer/farmer-verified crop.", hintTe: "ప్రకటించిన పంట అధికారి/రైతు ధృవీకరించిన పంటకు భిన్నంగా ఉంది." },
    NO_CROP_SIGNAL: { tone: "critical", en: "No crop seen", te: "పంట కనిపించలేదు", hint: "Satellite shows fallow land but a crop was insured.", hintTe: "ఉపగ్రహం బీడు భూమి చూపుతోంది, కానీ పంటకు బీమా చేశారు." },
    SATELLITE_MISMATCH: { tone: "warning", en: "Differs from satellite", te: "ఉపగ్రహంతో తేడా", hint: "Declared crop differs from the model prediction (not yet verified).", hintTe: "ప్రకటించిన పంట మోడల్ అంచనాకు భిన్నంగా ఉంది (ఇంకా ధృవీకరించలేదు)." },
    EXCEEDS_PARCEL: { tone: "warning", en: "Area exceeds parcel", te: "విస్తీర్ణం ఎక్కువ", hint: "Insured area is larger than the parcel's mapped area.", hintTe: "బీమా విస్తీర్ణం భూమి కొలిచిన విస్తీర్ణం కంటే ఎక్కువ." },
    CONSISTENT: { tone: "good", en: "Matches register", te: "రిజిస్టర్‌తో సరిపోలింది", hint: "Matches the verified crop register.", hintTe: "ధృవీకరించిన పంట రిజిస్టర్‌తో సరిపోలింది." },
    SATELLITE_CONSISTENT: { tone: "good", en: "Matches satellite", te: "ఉపగ్రహంతో సరిపోలింది", hint: "Matches the model prediction (not yet verified).", hintTe: "మోడల్ అంచనాతో సరిపోలింది (ఇంకా ధృవీకరించలేదు)." },
    SATELLITE_UNSURE: { tone: "neutral", en: "Not checked: satellite unsure", te: "తనిఖీ కాలేదు: ఉపగ్రహం ఖచ్చితంగా లేదు", hint: "The model was below 60% confident on this field, or cannot name the declared crop (e.g. soybean), so the satellite is not used as evidence. Rely on the register or an inspection.", hintTe: "ఈ పొలంపై మోడల్ నమ్మకం 60% కంటే తక్కువ, లేదా ప్రకటించిన పంట (ఉదా. సోయాబీన్) మోడల్‌కు తెలియదు, కాబట్టి ఉపగ్రహాన్ని సాక్ష్యంగా వాడలేదు. రిజిస్టర్ లేదా తనిఖీపై ఆధారపడండి." },
    OK: { tone: "good", en: "Area OK", te: "విస్తీర్ణం సరి", hint: "Insured area within the parcel area.", hintTe: "బీమా విస్తీర్ణం భూమి విస్తీర్ణంలోపే ఉంది." },
    UNVERIFIED: { tone: "neutral", en: "No evidence yet", te: "సాక్ష్యం లేదు", hint: "No verified crop and no usable prediction.", hintTe: "ధృవీకరించిన పంట లేదా ఉపయోగపడే అంచనా లేదు." },
    NO_GEOMETRY: { tone: "neutral", en: "No parcel area", te: "విస్తీర్ణం లేదు", hint: "Parcel has no mapped area to compare.", hintTe: "పోల్చడానికి భూమి విస్తీర్ణం లేదు." },
};

function CheckChip({ code, onClick, selected }: { code: string; onClick?: () => void; selected?: boolean }) {
    const { lang } = useApp();
    const c = CHECKS[code] ?? { tone: "neutral" as Tone, en: code, te: code, hint: "", hintTe: "" };
    return (
        <Tooltip title={lang === "te" ? (c.hintTe ?? c.hint) : c.hint}>
            <Chip size="small" variant={selected ? "filled" : "outlined"} onClick={onClick} icon={TONE_ICON[c.tone]} label={lang === "te" ? c.te : c.en}
                sx={{ borderColor: TONE_COLOR[c.tone], color: INK.primary, "& .MuiChip-icon": { color: TONE_COLOR[c.tone] },
                    bgcolor: selected ? `${TONE_COLOR[c.tone]}22` : undefined }} />
        </Tooltip>
    );
}

export function InsuranceTile() {
    const { t, tx, lang, label, season, villageId, refreshKey, selectParcel, place } = useApp();
    const { has } = useAuth();
    const notify = useNotify();
    const [cropCheck, setCropCheck] = useState<string | undefined>();
    const [areaCheck, setAreaCheck] = useState<string | undefined>();
    const [requested, setRequested] = useState<Set<string>>(new Set());
    const [upload, setUpload] = useState(false);
    const [bump, setBump] = useState(0);
    const { data, loading } = useLoad(
        () => InsightActions.insurance(season!.id, { cropCheck, areaCheck, villageId: villageId ?? undefined }).then(r => r.payload),
        [season?.id, villageId, cropCheck, areaCheck, refreshKey, bump], !!season);
    const flagged = (k: Record<string, number> | undefined, codes: string[]) => codes.reduce((s, c) => s + (k?.[c] ?? 0), 0);
    const request = (r: InsuranceCheckRow) =>
        TaskActions.create({ parcelId: r.parcelId, seasonId: season!.id, reasonCode: "INSURANCE_CHECK", priority: 2 })
            .then(res => { notify.success(res.message); setRequested(s => new Set(s).add(r.id)); }).catch(notify.error);
    const cols: GridColDef<InsuranceCheckRow>[] = [
        { field: "externalRef", headerName: "Ref", width: 120 },
        { field: "villageName", headerName: t("village"), width: 120, valueGetter: p => place(p.row.villageId, p.row.villageName) },
        { field: "surveyNumber", headerName: t("survey"), width: 85 },
        { field: "declaredCropCode", headerName: t("declaredCrop"), width: 105, valueGetter: p => label("CS_CROP", p.value) },
        { field: "predictedCropCode", headerName: t("predicted"), width: 110, valueGetter: p => (p.value ? label("CS_CROP", p.value) : "—") },
        { field: "registerCropCode", headerName: t("register"), width: 95, valueGetter: p => (p.value ? label("CS_CROP", p.value) : "—") },
        { field: "insuredAreaHa", headerName: t("insuredArea"), width: 90, type: "number", valueFormatter: p => Number(p.value).toFixed(2) },
        { field: "parcelAreaHa", headerName: t("parcelArea"), width: 90, type: "number", valueFormatter: p => (p.value == null ? "—" : Number(p.value).toFixed(2)) },
        { field: "cropCheck", headerName: t("cropCheck"), width: 190, renderCell: p => <CheckChip code={p.value} /> },
        { field: "areaCheck", headerName: t("areaCheck"), width: 165, renderCell: p => <CheckChip code={p.value} /> },
        {
            field: "actions", headerName: t("actions"), width: 170, sortable: false, renderCell: p => {
                const r = p.row;
                const bad = ["VERIFIED_MISMATCH", "NO_CROP_SIGNAL", "SATELLITE_MISMATCH"].includes(r.cropCheck) || r.areaCheck === "EXCEEDS_PARCEL";
                if (!bad || !has("CS_ASSIGN_TASK")) return null;
                if (r.openTaskCount > 0 || requested.has(r.id)) return <Typography variant="caption" sx={{ color: INK.secondary }}>{t("inspectionRequested")}</Typography>;
                return <Button size="small" variant="outlined" onClick={e => { e.stopPropagation(); request(r); }}>{t("createTask")}</Button>;
            },
        },
    ];
    const bc = data?.byCropCheck, ba = data?.byAreaCheck;
    const stats = [
        { k: t("declarations"), v: data?.total ?? 0, tone: "neutral" as Tone },
        { k: CHECKS.VERIFIED_MISMATCH[lang], v: flagged(bc, ["VERIFIED_MISMATCH"]), tone: "critical" as Tone },
        { k: CHECKS.NO_CROP_SIGNAL[lang], v: flagged(bc, ["NO_CROP_SIGNAL"]), tone: "critical" as Tone },
        { k: CHECKS.SATELLITE_MISMATCH[lang], v: flagged(bc, ["SATELLITE_MISMATCH"]), tone: "warning" as Tone },
        { k: CHECKS.EXCEEDS_PARCEL[lang], v: flagged(ba, ["EXCEEDS_PARCEL"]), tone: "warning" as Tone },
        { k: t("consistent"), v: flagged(bc, ["CONSISTENT", "SATELLITE_CONSISTENT"]), tone: "good" as Tone },
        { k: lang === "te" ? "తనిఖీ కాలేదు" : "Not checked", v: flagged(bc, ["SATELLITE_UNSURE", "UNVERIFIED"]), tone: "neutral" as Tone },
    ];
    return (
        <Box sx={{ width: "100%", display: "flex", flexDirection: "column", p: 1 }}>
            <Stack direction={{ xs: "column-reverse", sm: "row" }} spacing={1} alignItems={{ xs: "stretch", sm: "center" }} sx={{ mb: 1 }}>
                {(data?.rows.some(r => r.isSimulated) ?? false) && <Alert severity="warning" variant="outlined" sx={{ py: 0, flex: 1 }}>{t("simulatedData")}</Alert>}
                <Box sx={{ flex: 1, display: { xs: "none", sm: "block" } }} />
                {has("CS_IMPORT_DATA") && <Button size="small" variant="outlined" startIcon={<CloudUploadIcon />} onClick={() => setUpload(true)}>{tx("Upload declarations", "ప్రకటనలు అప్‌లోడ్ చేయండి")}</Button>}
            </Stack>
            {!loading && data && data.total === 0 && !cropCheck && !areaCheck && (
                <Alert severity="info" sx={{ mb: 1 }}>
                    {tx(`No insurance declarations for this season${villageId ? " in this village" : ""} yet. They come from the insurer or scheme portal`,
                        `ఈ సీజన్‌కు${villageId ? " ఈ గ్రామంలో" : ""} ఇంకా బీమా ప్రకటనలు లేవు. ఇవి బీమా సంస్థ లేదా పథకం పోర్టల్ నుండి వస్తాయి`)}
                    {has("CS_IMPORT_DATA")
                        ? tx(": use Upload declarations (a SIMULATED sample file is offered there).", ": ప్రకటనలు అప్‌లోడ్ చేయండి (అక్కడ SIMULATED నమూనా ఫైల్ ఉంది).")
                        : tx("; the State Admin uploads them.", "; రాష్ట్ర అడ్మిన్ వాటిని అప్‌లోడ్ చేస్తారు.")}
                </Alert>
            )}
            {upload && <InsuranceUploadDialog onClose={c => { setUpload(false); if (c) setBump(x => x + 1); }} />}
            <Stack direction="row" flexWrap="wrap" divider={<Box sx={{ borderLeft: `1px solid ${INK.grid}` }} />} sx={{ mb: 1 }}>
                {stats.map(s => (
                    <Box key={s.k} sx={{ flex: "1 1 120px", px: 1.5, py: 0.5 }}>
                        <Stack direction="row" spacing={0.5} alignItems="center" sx={{ color: TONE_COLOR[s.tone] }}>
                            {s.tone !== "neutral" && TONE_ICON[s.tone]}
                            <Typography variant="body2" sx={{ color: INK.secondary }}>{s.k}</Typography>
                        </Stack>
                        <Typography variant="h5" sx={{ fontWeight: 600, color: INK.primary }}>{s.v}</Typography>
                    </Box>
                ))}
            </Stack>
            <Stack direction="row" spacing={1} flexWrap="wrap" useFlexGap sx={{ mb: 1, px: 1 }}>
                <Chip size="small" label={t("all")} variant={!cropCheck && !areaCheck ? "filled" : "outlined"} onClick={() => { setCropCheck(undefined); setAreaCheck(undefined); }} />
                {["VERIFIED_MISMATCH", "NO_CROP_SIGNAL", "SATELLITE_MISMATCH"].map(c =>
                    <CheckChip key={c} code={c} selected={cropCheck === c} onClick={() => { setCropCheck(cropCheck === c ? undefined : c); setAreaCheck(undefined); }} />)}
                <CheckChip code="EXCEEDS_PARCEL" selected={areaCheck === "EXCEEDS_PARCEL"}
                    onClick={() => { setAreaCheck(areaCheck === "EXCEEDS_PARCEL" ? undefined : "EXCEEDS_PARCEL"); setCropCheck(undefined); }} />
            </Stack>
            <Box sx={{ flex: 1, minHeight: 300 }}>
                <DataGrid sx={{ border: 0 }} rows={data?.rows ?? []} columns={cols} loading={loading} density="compact"
                    pageSizeOptions={[25, 50, 100]} initialState={{ pagination: { paginationModel: { pageSize: 25 } } }}
                    onRowClick={p => selectParcel(p.row.parcelId)} />
            </Box>
        </Box>
    );
}

// ================================================================ 3. procurement forecast
const BASIS: Record<ProcurementRow["basis"], { en: string; te: string; hint: string; hintTe: string }> = {
    AREA_ESTIMATE: { en: "Satellite area estimate", te: "ఉపగ్రహ విస్తీర్ణ అంచనా", hint: "Wall-to-wall mandal estimate from satellite cells.", hintTe: "ఉపగ్రహ కణాల నుండి మొత్తం మండల అంచనా." },
    REGISTER: { en: "Verified register", te: "ధృవీకరించిన రిజిస్టర్", hint: "Parcels with a farmer- or officer-verified crop.", hintTe: "రైతు లేదా అధికారి ధృవీకరించిన పంట ఉన్న భూములు." },
    MODEL: { en: "Model prediction", te: "మోడల్ అంచనా", hint: "Parcels with an unverified model prediction.", hintTe: "ధృవీకరించని మోడల్ అంచనా ఉన్న భూములు." },
    EARLY_MODEL: { en: "Early-season estimate", te: "ముందస్తు అంచనా", hint: "Parcels with an early-season satellite estimate (first weeks of the season; firms up later).", hintTe: "సీజన్ తొలి వారాల ఉపగ్రహ అంచనా ఉన్న భూములు (తర్వాత స్థిరపడుతుంది)." },
};
// Telugu name of the marketed produce (the yield table stores the English name).
const PRODUCE_TE: Record<string, string> = {
    PADDY: "వడ్లు (ధాన్యం)", MAIZE: "మొక్కజొన్న (గింజలు)", COTTON: "పత్తి (కపాస్)", SOYBEAN: "సోయాబీన్ (గింజలు)", REDGRAM: "కంది (గింజలు)", CHILLI: "మిరప (ఎండు)",
    GROUNDNUT: "వేరుశనగ (కాయలు)", BENGALGRAM: "శనగ (గింజలు)",
};
const fmtT = (v: number) => (v < 10 ? v.toFixed(1) : Math.round(v).toLocaleString("en-IN"));
const weekLabel = (d?: string | null) => (d ? new Date(d).toLocaleDateString("en-IN", { day: "2-digit", month: "short" }) : "—");

/** Two-part bar: verified tonnes (solid) then unverified (lighter), with a 2px surface gap between them. */
function SplitBar({ verified, unverified, max, tip, text }: { verified: number; unverified: number; max: number; tip: string; text: string }) {
    const w = (v: number) => `${(v / max) * 78}%`;
    return (
        <Tooltip placement="right" title={tip}>
            <Box sx={{ display: "flex", alignItems: "center", height: 16, my: "3px", cursor: "default" }}>
                {verified > 0 && <Box sx={{ width: w(verified), minWidth: 3, height: 10, bgcolor: SERIES.register, borderRadius: unverified > 0 ? 0 : "0 4px 4px 0" }} />}
                {verified > 0 && unverified > 0 && <Box sx={{ width: "2px", height: 10, bgcolor: "background.paper" }} />}
                {unverified > 0 && <Box sx={{ width: w(unverified), minWidth: 3, height: 10, bgcolor: `${SERIES.model}99`, borderRadius: "0 4px 4px 0" }} />}
                <Typography variant="caption" sx={{ ml: 0.75, color: INK.secondary, whiteSpace: "nowrap" }}>{text}</Typography>
            </Box>
        </Tooltip>
    );
}

/** One forecast per crop: every field counts once (verified register if confirmed, else the model / mandal estimate),
 *  so register + unverified is the whole expected harvest. Each weekly bar shows how much of it is verified. */
export function ProcurementTile() {
    const { t, tx, lang, label, season, refreshKey, dict } = useApp();
    const [crop, setCrop] = useState("");
    const { data, loading } = useLoad(() => InsightActions.procurement(season!.id, crop || undefined).then(r => r.payload),
        [season?.id, crop, refreshKey], !!season);
    const rows = data ?? [];
    const byCrop = useMemo(() => {
        const m = new Map<string, Map<string, { v: number; u: number }>>();
        rows.filter(r => r.harvestWeek).forEach(r => {
            const w = m.get(r.cropCode) ?? new Map<string, { v: number; u: number }>();
            const cur = w.get(r.harvestWeek!) ?? { v: 0, u: 0 };
            if (r.basis === "REGISTER") cur.v += Number(r.tonnes); else cur.u += Number(r.tonnes);
            w.set(r.harvestWeek!, cur);
            m.set(r.cropCode, w);
        });
        return Array.from(m.entries()).map(([c, w]) => ({ crop: c, weeks: Array.from(w.entries()).sort(([a], [b]) => a.localeCompare(b)) }));
    }, [rows]);
    const total = rows.reduce((s, r) => s + Number(r.tonnes), 0);
    const verified = rows.filter(r => r.basis === "REGISTER").reduce((s, r) => s + Number(r.tonnes), 0);
    const share = total > 0 ? Math.round((verified / total) * 100) : 0;
    const cols: GridColDef<ProcurementRow & { id: string }>[] = [
        { field: "mandalName", headerName: t("mandal"), width: 130 },
        { field: "cropCode", headerName: t("crop"), width: 100, valueGetter: p => label("CS_CROP", p.value) },
        { field: "basis", headerName: t("basis"), width: 170, renderCell: p => {
            const b = BASIS[p.value as ProcurementRow["basis"]];
            return (
                <Tooltip title={lang === "te" ? b.hintTe : b.hint}>
                    <Stack direction="row" spacing={0.75} alignItems="center">
                        <Box sx={{ width: 10, height: 10, borderRadius: "2px", bgcolor: p.value === "REGISTER" ? SERIES.register : `${SERIES.model}99` }} />
                        <span>{b[lang]}</span>
                    </Stack>
                </Tooltip>
            );
        } },
        { field: "produce", headerName: tx("Produce", "ఉత్పత్తి"), width: 150, valueGetter: p => (lang === "te" ? PRODUCE_TE[p.row.cropCode] ?? p.value : p.value) },
        { field: "harvestWeek", headerName: t("harvestWeek"), width: 150, valueFormatter: p => weekLabel(p.value as string) },
        { field: "calendarAreaHa", headerName: tx("Week from", "వారం ఆధారం"), width: 160, sortable: false,
            description: tx("Satellite: the field's own growth curve. Crop calendar: the satellite date was missing or impossible for this crop, so the crop's normal harvest week is used.",
                "ఉపగ్రహం: పొలం స్వంత పెరుగుదల వక్రరేఖ. పంట క్యాలెండర్: ఉపగ్రహ తేదీ లేదు లేదా ఈ పంటకు అసాధ్యం, కాబట్టి సాధారణ కోత వారం వాడబడింది."),
            valueGetter: p => { const c = Number(p.row.calendarAreaHa), a = Number(p.row.areaHa);
                return c <= 0 ? tx("Satellite", "ఉపగ్రహం") : c >= a ? tx("Crop calendar", "పంట క్యాలెండర్") : tx(`Mixed (${c.toFixed(2)} ha calendar)`, `మిశ్రమం (${c.toFixed(2)} హె క్యాలెండర్)`); } },
        { field: "areaHa", headerName: t("area"), width: 90, type: "number", valueFormatter: p => Number(p.value).toFixed(2) },
        { field: "yieldTPerHa", headerName: "t/ha*", width: 70, type: "number" },
        { field: "tonnes", headerName: t("tonnes"), width: 90, type: "number", valueFormatter: p => fmtT(Number(p.value)) },
    ];
    if (loading && !data) return <LinearProgress sx={{ width: "100%" }} />;
    return (
        <Box sx={{ width: "100%", p: 1.5, display: "flex", flexDirection: "column", overflow: "auto" }}>
            <Stack direction={{ xs: "column", sm: "row" }} spacing={1.5} sx={{ mb: 1.5 }} alignItems={{ sm: "center" }}>
                <TextField select size="small" label={t("crop")} value={crop} onChange={e => setCrop(e.target.value)} sx={{ minWidth: 150 }}>
                    <MenuItem value="">{t("allCrops")}</MenuItem>
                    {(dict.CS_CROP ?? []).map(c => <MenuItem key={c.code} value={c.code}>{label("CS_CROP", c.code)}</MenuItem>)}
                </TextField>
                {rows.length > 0 && (
                    <Box>
                        <Typography variant="h6" sx={{ lineHeight: 1.2, fontVariantNumeric: "tabular-nums" }}>{fmtT(total)} t</Typography>
                        <Typography variant="caption" sx={{ color: INK.secondary }}>
                            {tx(`expected this season · ${share}% verified`, `ఈ సీజన్ అంచనా · ${share}% ధృవీకరించినది`)}
                        </Typography>
                    </Box>
                )}
                <Box sx={{ flex: 1 }} />
                <Legend items={[{ name: BASIS.REGISTER[lang], color: SERIES.register }, { name: tx("Not yet verified", "ఇంకా ధృవీకరించలేదు"), color: `${SERIES.model}99` }]} />
            </Stack>
            {total > 0 && share < 50 && <Alert severity="warning" variant="outlined" sx={{ py: 0, mb: 1 }}>{t("unverifiedBasis")}</Alert>}
            <Typography variant="caption" sx={{ color: INK.muted, mb: 1 }}>* {t("yieldAssumption")} {tx("Harvest weeks come from each field's satellite curve; where that date is missing or impossible for the crop, the crop's normal harvest week is used (see \"Week from\").",
                "కోత వారాలు ప్రతి పొలం ఉపగ్రహ వక్రరేఖ నుండి వస్తాయి; ఆ తేదీ లేకపోతే లేదా పంటకు అసాధ్యమైతే, పంట సాధారణ కోత వారం వాడబడుతుంది (\"వారం ఆధారం\" చూడండి).")}</Typography>
            {!rows.length && <Typography sx={{ color: INK.muted }}>{t("noData")}</Typography>}
            <Box sx={{ display: "grid", gridTemplateColumns: { xs: "1fr", md: "repeat(auto-fit, minmax(280px, 1fr))" }, gap: 2.5, mb: 2 }}>
                {byCrop.map(({ crop: c, weeks }) => {
                    const max = Math.max(0.0001, ...weeks.map(([, x]) => x.v + x.u));
                    const tot = weeks.reduce((s, [, x]) => s + x.v + x.u, 0), ver = weeks.reduce((s, [, x]) => s + x.v, 0);
                    return (
                        <Box key={c}>
                            <Typography variant="subtitle2">{label("CS_CROP", c)} · {fmtT(tot)} t</Typography>
                            <Typography variant="caption" component="div" sx={{ color: INK.secondary, mb: 0.5 }}>
                                {tx(`${fmtT(ver)} t verified`, `${fmtT(ver)} టన్నులు ధృవీకరించినవి`)}
                            </Typography>
                            {weeks.map(([w, x]) => (
                                <Box key={w} sx={{ display: "grid", gridTemplateColumns: "64px 1fr", alignItems: "center" }}>
                                    <Typography variant="caption" sx={{ color: INK.secondary }}>{weekLabel(w)}</Typography>
                                    <SplitBar verified={x.v} unverified={x.u} max={max} text={`${fmtT(x.v + x.u)} t`}
                                        tip={`${label("CS_CROP", c)} · ${tx("week of", "వారం")} ${weekLabel(w)}: ${fmtT(x.v + x.u)} t (${tx("verified", "ధృవీకరించినవి")} ${fmtT(x.v)} t, ${tx("not yet verified", "ఇంకా ధృవీకరించనివి")} ${fmtT(x.u)} t)`} />
                                </Box>
                            ))}
                        </Box>
                    );
                })}
            </Box>
            <Box sx={{ minHeight: 260 }}>
                <DataGrid sx={{ border: 0 }} rows={rows.map((r, i) => ({ ...r, id: `${i}` }))} columns={cols} density="compact"
                    pageSizeOptions={[25, 50]} initialState={{ pagination: { paginationModel: { pageSize: 25 } } }} />
            </Box>
        </Box>
    );
}
