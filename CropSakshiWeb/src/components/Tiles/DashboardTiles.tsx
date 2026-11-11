import { Box, LinearProgress, Stack, Table, TableBody, TableCell, TableRow, Tooltip, Typography } from "@mui/material";
import { DashboardActions } from "../../api/actions/Actions";
import { DashboardSummary } from "../../api/Types";
import { useApp } from "../../context/AppContext";
import { DemoBanner } from "../Common/Chips";
import { useLoad } from "../Common/useLoad";
import { GROUP_COLOR, GROUP_LABEL, INK, SERIES, StatusGroup, statusGroup } from "../Common/viz";

export function useDashboard() {
    const { season, villageId, refreshKey } = useApp();
    return useLoad<DashboardSummary>(
        () => DashboardActions.summary(season!.id, { villageId: villageId ?? undefined }).then(r => r.payload),
        [season?.id, villageId, refreshKey], !!season,
    );
}

function Stat({ label, value, sub }: { label: string; value: string; sub?: string }) {
    return (
        <Box sx={{ flex: "1 1 140px", p: 1.5, minWidth: 130 }}>
            <Typography variant="body2" sx={{ color: INK.secondary }}>{label}</Typography>
            <Typography variant="h4" sx={{ color: INK.primary, fontWeight: 600, lineHeight: 1.2 }}>{value}</Typography>
            {sub && <Typography variant="caption" sx={{ color: INK.muted }}>{sub}</Typography>}
        </Box>
    );
}

export function KpiTile() {
    const { t, tx } = useApp();
    const { data, loading } = useDashboard();
    if (loading && !data) return <LinearProgress sx={{ width: "100%" }} />;
    if (!data) return null;
    const share = (n: number) => (data.totalParcels ? tx(`${Math.round((n / data.totalParcels) * 100)}% of parcels`, `భూములలో ${Math.round((n / data.totalParcels) * 100)}%`) : "");
    return (
        <Box sx={{ width: "100%", p: 1 }}>
            <DemoBanner show={data.demoParcels > 0 || data.illustrativePredictions > 0} />
            <Stack direction="row" flexWrap="wrap" divider={<Box sx={{ borderLeft: `1px solid ${INK.grid}` }} />}>
                <Stat label={t("totalParcels")} value={String(data.totalParcels)} sub={`${Number(data.totalAreaHa).toFixed(1)} ha`} />
                <Stat label={t("withBooking")} value={String(data.parcelsWithBooking)} sub={share(data.parcelsWithBooking)} />
                <Stat label={t("withPrediction")} value={String(data.parcelsWithPrediction)} sub={share(data.parcelsWithPrediction)} />
                <Stat label={t("openTasks")} value={String(data.openTasks)} />
                <Stat label={t("newAlerts")} value={String(data.newStressAlerts)} />
            </Stack>
        </Box>
    );
}

/** Horizontal grouped bars: one group per crop, one bar per evidence source. Legend + value labels (aqua < 3:1 contrast). */
export function CropAreaTile() {
    const { t, label } = useApp();
    const { data } = useDashboard();
    if (!data) return null;
    const rows = data.cropAreas;
    const max = Math.max(0.01, ...rows.flatMap(r => [r.farmerReportedHa, r.predictedHa, r.registerHa].map(Number)));
    const series = [
        { key: "farmerReportedHa" as const, name: t("farmerReported"), color: SERIES.farmer },
        { key: "predictedHa" as const, name: t("predicted"), color: SERIES.model },
        { key: "registerHa" as const, name: t("register"), color: SERIES.register },
    ];
    return (
        <Box sx={{ width: "100%", p: 2 }}>
            <Stack direction="row" spacing={2} sx={{ mb: 1.5 }} role="list" aria-label="legend">
                {series.map(s => (
                    <Stack key={s.key} direction="row" spacing={0.75} alignItems="center" role="listitem">
                        <Box sx={{ width: 12, height: 12, borderRadius: "3px", bgcolor: s.color }} />
                        <Typography variant="body2" sx={{ color: INK.secondary }}>{s.name}</Typography>
                    </Stack>
                ))}
            </Stack>
            {rows.length === 0 && <Typography sx={{ color: INK.muted }}>{t("noData")}</Typography>}
            {rows.map(r => (
                <Box key={r.cropCode} sx={{ display: "grid", gridTemplateColumns: "110px 1fr", alignItems: "center", mb: 1.25 }}>
                    <Typography variant="body2" sx={{ color: INK.primary, pr: 1 }} noWrap>{label("CS_CROP", r.cropCode)}</Typography>
                    <Box>
                        {series.map(s => {
                            const v = Number(r[s.key]);
                            return (
                                <Tooltip key={s.key} placement="right" title={`${label("CS_CROP", r.cropCode)} · ${s.name}: ${v.toFixed(2)} ha`}>
                                    <Box sx={{ display: "flex", alignItems: "center", height: 14, my: "2px", cursor: "default" }}>
                                        <Box sx={{ width: `${(v / max) * 85}%`, minWidth: v > 0 ? 3 : 0, height: 10, bgcolor: s.color, borderRadius: "0 4px 4px 0" }} />
                                        <Typography variant="caption" sx={{ ml: 0.75, color: INK.secondary }}>{v > 0 ? v.toFixed(2) : "0"}</Typography>
                                    </Box>
                                </Tooltip>
                            );
                        })}
                    </Box>
                </Box>
            ))}
        </Box>
    );
}

/** Register status as one segmented bar (4 workflow groups) + a labelled count table (identity never color-alone). */
export function RegisterStatusTile() {
    const { lang, t } = useApp();
    const { data } = useDashboard();
    if (!data) return null;
    const groups: Record<StatusGroup, number> = { verified: 0, awaiting: 0, disputed: 0, nodata: 0 };
    data.registerStatus.forEach(c => { groups[statusGroup(c.code)] += Number(c.count); });
    const total = Object.values(groups).reduce((a, b) => a + b, 0) || 1;
    const order: StatusGroup[] = ["verified", "awaiting", "disputed", "nodata"];
    return (
        <Box sx={{ width: "100%", p: 2 }}>
            <Box sx={{ display: "flex", height: 18, gap: "2px", mb: 2 }} aria-label={t("registerStatus")}>
                {order.filter(g => groups[g] > 0).map(g => (
                    <Tooltip key={g} title={`${GROUP_LABEL[g][lang]}: ${groups[g]}`}>
                        <Box sx={{ flex: groups[g] / total, bgcolor: GROUP_COLOR[g], borderRadius: "4px" }} />
                    </Tooltip>
                ))}
            </Box>
            <Table size="small">
                <TableBody>
                    {order.map(g => (
                        <TableRow key={g}>
                            <TableCell sx={{ borderColor: INK.grid }}>
                                <Stack direction="row" spacing={1} alignItems="center">
                                    <Box sx={{ width: 10, height: 10, borderRadius: "2px", bgcolor: GROUP_COLOR[g] }} />
                                    <span>{GROUP_LABEL[g][lang]}</span>
                                </Stack>
                            </TableCell>
                            <TableCell align="right" sx={{ borderColor: INK.grid }}>{groups[g]}</TableCell>
                            <TableCell align="right" sx={{ borderColor: INK.grid, color: INK.muted }}>{Math.round((groups[g] / total) * 100)}%</TableCell>
                        </TableRow>
                    ))}
                </TableBody>
            </Table>
        </Box>
    );
}
