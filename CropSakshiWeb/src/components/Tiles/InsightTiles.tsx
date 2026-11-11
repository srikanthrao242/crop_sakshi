import CheckCircleOutlineIcon from "@mui/icons-material/CheckCircleOutline";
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
    const { data, loading } = useLoad(() => InsightActions.areaComparison(undefined).then(r => r.payload), [refreshKey]);
    const groups = useMemo(() => {
        const m = new Map<string, AreaComparison[]>();
        (data ?? []).forEach(r => { const k = `${r.seasonId}|${r.mandalId}`; m.set(k, [...(m.get(k) ?? []), r]); });
        return Array.from(m.values());
    }, [data]);
    if (loading && !data) return <LinearProgress sx={{ width: "100%" }} />;
    if (!groups.length) return <Typography sx={{ p: 2, color: INK.muted }}>{t("noEstimates")}</Typography>;
    const seasonName = (id: string) => { const s = seasons.find(x => x.id === id); return s ? `${s.seasonName} ${s.agriYear}` : ""; };
    return (
        <Box sx={{ width: "100%", p: 2, overflow: "auto" }}>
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
    );
}

// ================================================================ 2. insurance integrity
type Tone = "critical" | "warning" | "good" | "neutral";
const TONE_COLOR: Record<Tone, string> = { critical: STATUS.critical, warning: STATUS.warning, good: STATUS.good, neutral: STATUS.neutral };
const TONE_ICON: Record<Tone, React.ReactElement> = {
    critical: <ErrorOutlineIcon fontSize="small" />, warning: <WarningAmberIcon fontSize="small" />,
    good: <CheckCircleOutlineIcon fontSize="small" />, neutral: <HelpOutlineIcon fontSize="small" />,
};
const CHECKS: Record<string, { tone: Tone; en: string; te: string; hint: string }> = {
    VERIFIED_MISMATCH: { tone: "critical", en: "Differs from verified register", te: "రిజిస్టర్‌తో తేడా", hint: "Declared crop differs from the officer/farmer-verified crop." },
    NO_CROP_SIGNAL: { tone: "critical", en: "No crop seen", te: "పంట కనిపించలేదు", hint: "Satellite shows fallow land but a crop was insured." },
    SATELLITE_MISMATCH: { tone: "warning", en: "Differs from satellite", te: "ఉపగ్రహంతో తేడా", hint: "Declared crop differs from the model prediction (not yet verified)." },
    EXCEEDS_PARCEL: { tone: "warning", en: "Area exceeds parcel", te: "విస్తీర్ణం ఎక్కువ", hint: "Insured area is larger than the parcel's mapped area." },
    CONSISTENT: { tone: "good", en: "Matches register", te: "రిజిస్టర్‌తో సరిపోలింది", hint: "Matches the verified crop register." },
    SATELLITE_CONSISTENT: { tone: "good", en: "Matches satellite", te: "ఉపగ్రహంతో సరిపోలింది", hint: "Matches the model prediction (not yet verified)." },
    OK: { tone: "good", en: "Area OK", te: "విస్తీర్ణం సరి", hint: "Insured area within the parcel area." },
    UNVERIFIED: { tone: "neutral", en: "No evidence yet", te: "సాక్ష్యం లేదు", hint: "No verified crop and no usable prediction." },
    NO_GEOMETRY: { tone: "neutral", en: "No parcel area", te: "విస్తీర్ణం లేదు", hint: "Parcel has no mapped area to compare." },
};

function CheckChip({ code, onClick, selected }: { code: string; onClick?: () => void; selected?: boolean }) {
    const { lang } = useApp();
    const c = CHECKS[code] ?? { tone: "neutral" as Tone, en: code, te: code, hint: "" };
    return (
        <Tooltip title={c.hint}>
            <Chip size="small" variant={selected ? "filled" : "outlined"} onClick={onClick} icon={TONE_ICON[c.tone]} label={lang === "te" ? c.te : c.en}
                sx={{ borderColor: TONE_COLOR[c.tone], color: INK.primary, "& .MuiChip-icon": { color: TONE_COLOR[c.tone] },
                    bgcolor: selected ? `${TONE_COLOR[c.tone]}22` : undefined }} />
        </Tooltip>
    );
}

export function InsuranceTile() {
    const { t, label, season, villageId, refreshKey, selectParcel } = useApp();
    const { has } = useAuth();
    const notify = useNotify();
    const [cropCheck, setCropCheck] = useState<string | undefined>();
    const [areaCheck, setAreaCheck] = useState<string | undefined>();
    const [requested, setRequested] = useState<Set<string>>(new Set());
    const { data, loading } = useLoad(
        () => InsightActions.insurance(season!.id, { cropCheck, areaCheck, villageId: villageId ?? undefined }).then(r => r.payload),
        [season?.id, villageId, cropCheck, areaCheck, refreshKey], !!season);
    const flagged = (k: Record<string, number> | undefined, codes: string[]) => codes.reduce((s, c) => s + (k?.[c] ?? 0), 0);
    const request = (r: InsuranceCheckRow) =>
        TaskActions.create({ parcelId: r.parcelId, seasonId: season!.id, reasonCode: "INSURANCE_CHECK", priority: 2 })
            .then(res => { notify.success(res.message); setRequested(s => new Set(s).add(r.id)); }).catch(notify.error);
    const cols: GridColDef<InsuranceCheckRow>[] = [
        { field: "externalRef", headerName: "Ref", width: 120 },
        { field: "villageName", headerName: t("village"), width: 120 },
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
        { k: CHECKS.VERIFIED_MISMATCH.en, v: flagged(bc, ["VERIFIED_MISMATCH"]), tone: "critical" as Tone },
        { k: CHECKS.NO_CROP_SIGNAL.en, v: flagged(bc, ["NO_CROP_SIGNAL"]), tone: "critical" as Tone },
        { k: CHECKS.SATELLITE_MISMATCH.en, v: flagged(bc, ["SATELLITE_MISMATCH"]), tone: "warning" as Tone },
        { k: CHECKS.EXCEEDS_PARCEL.en, v: flagged(ba, ["EXCEEDS_PARCEL"]), tone: "warning" as Tone },
        { k: t("consistent"), v: flagged(bc, ["CONSISTENT", "SATELLITE_CONSISTENT"]), tone: "good" as Tone },
    ];
    return (
        <Box sx={{ width: "100%", display: "flex", flexDirection: "column", p: 1 }}>
            {(data?.rows.some(r => r.isSimulated) ?? false) && <Alert severity="warning" variant="outlined" sx={{ py: 0, mb: 1 }}>{t("simulatedData")}</Alert>}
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
const BASIS: Record<ProcurementRow["basis"], { en: string; hint: string }> = {
    AREA_ESTIMATE: { en: "Satellite area estimate", hint: "Wall-to-wall mandal estimate from satellite cells." },
    REGISTER: { en: "Verified register", hint: "Parcels with a farmer- or officer-verified crop." },
    MODEL: { en: "Model prediction", hint: "Parcels with an unverified model prediction." },
};
const weekLabel = (d?: string | null) => (d ? new Date(d).toLocaleDateString("en-IN", { day: "2-digit", month: "short" }) : "—");

/** Small multiples: one panel per crop, weekly expected arrivals (tonnes) in a single hue; table view below. */
export function ProcurementTile() {
    const { t, label, season, refreshKey, dict } = useApp();
    const [crop, setCrop] = useState("");
    const [basis, setBasis] = useState<string>("");
    const { data, loading } = useLoad(() => InsightActions.procurement(season!.id, crop || undefined).then(r => r.payload),
        [season?.id, crop, refreshKey], !!season);
    const bases = useMemo(() => Array.from(new Set((data ?? []).map(r => r.basis))), [data]);
    const activeBasis = basis && bases.includes(basis as ProcurementRow["basis"]) ? basis : bases[0] ?? "";
    const rows = (data ?? []).filter(r => r.basis === activeBasis);
    const byCrop = useMemo(() => {
        const m = new Map<string, Map<string, number>>();
        rows.filter(r => r.harvestWeek).forEach(r => {
            const w = m.get(r.cropCode) ?? new Map<string, number>();
            w.set(r.harvestWeek!, (w.get(r.harvestWeek!) ?? 0) + Number(r.tonnes));
            m.set(r.cropCode, w);
        });
        return Array.from(m.entries()).map(([c, w]) => ({ crop: c, weeks: Array.from(w.entries()).sort(([a], [b]) => a.localeCompare(b)) }));
    }, [rows]);
    const cols: GridColDef<ProcurementRow & { id: string }>[] = [
        { field: "mandalName", headerName: t("mandal"), width: 140 },
        { field: "cropCode", headerName: t("crop"), width: 110, valueGetter: p => label("CS_CROP", p.value) },
        { field: "produce", headerName: "Produce", width: 140 },
        { field: "harvestWeek", headerName: t("harvestWeek"), width: 170, valueFormatter: p => weekLabel(p.value as string) },
        { field: "areaHa", headerName: t("area"), width: 110, type: "number", valueFormatter: p => Number(p.value).toFixed(1) },
        { field: "yieldTPerHa", headerName: "t/ha*", width: 80, type: "number" },
        { field: "tonnes", headerName: t("tonnes"), width: 110, type: "number", valueFormatter: p => Math.round(Number(p.value)).toLocaleString("en-IN") },
    ];
    if (loading && !data) return <LinearProgress sx={{ width: "100%" }} />;
    return (
        <Box sx={{ width: "100%", p: 1.5, display: "flex", flexDirection: "column", overflow: "auto" }}>
            <Stack direction="row" spacing={1.5} sx={{ mb: 1 }} flexWrap="wrap" useFlexGap alignItems="center">
                <TextField select size="small" label={t("crop")} value={crop} onChange={e => setCrop(e.target.value)} sx={{ minWidth: 150 }}>
                    <MenuItem value="">{t("allCrops")}</MenuItem>
                    {(dict.CS_CROP ?? []).map(c => <MenuItem key={c.code} value={c.code}>{label("CS_CROP", c.code)}</MenuItem>)}
                </TextField>
                {bases.map(b => (
                    <Tooltip key={b} title={BASIS[b].hint}>
                        <Chip size="small" label={BASIS[b].en} variant={activeBasis === b ? "filled" : "outlined"} onClick={() => setBasis(b)} />
                    </Tooltip>
                ))}
            </Stack>
            {activeBasis && activeBasis !== "REGISTER" && <Alert severity="warning" variant="outlined" sx={{ py: 0, mb: 1 }}>{t("unverifiedBasis")}</Alert>}
            <Typography variant="caption" sx={{ color: INK.muted, mb: 1 }}>* {t("yieldAssumption")}</Typography>
            {!rows.length && <Typography sx={{ color: INK.muted }}>{t("noData")}</Typography>}
            <Box sx={{ display: "grid", gridTemplateColumns: { xs: "1fr", md: "repeat(auto-fit, minmax(260px, 1fr))" }, gap: 2, mb: 2 }}>
                {byCrop.map(({ crop: c, weeks }) => {
                    const max = Math.max(1, ...weeks.map(([, v]) => v));
                    const total = weeks.reduce((s, [, v]) => s + v, 0);
                    return (
                        <Box key={c}>
                            <Typography variant="subtitle2">{label("CS_CROP", c)} · {Math.round(total).toLocaleString("en-IN")} t</Typography>
                            {weeks.map(([w, v]) => (
                                <Box key={w} sx={{ display: "grid", gridTemplateColumns: "64px 1fr", alignItems: "center" }}>
                                    <Typography variant="caption" sx={{ color: INK.secondary }}>{weekLabel(w)}</Typography>
                                    <HBar value={v} max={max} color={SERIES.farmer} text={`${Math.round(v).toLocaleString("en-IN")} t`}
                                        tip={`${label("CS_CROP", c)} · week of ${weekLabel(w)}: ${Math.round(v).toLocaleString("en-IN")} t`} />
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
