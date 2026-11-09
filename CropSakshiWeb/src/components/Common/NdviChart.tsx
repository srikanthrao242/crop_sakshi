import { Box, Stack, Table, TableBody, TableCell, TableHead, TableRow, ToggleButton, ToggleButtonGroup, Typography } from "@mui/material";
import { useEffect, useMemo, useRef, useState } from "react";
import { FeaturePoint } from "../../api/Types";
import { INK, SERIES } from "./viz";

/** NDVI time series for one parcel: clear scenes as a line with markers, cloudy/excluded scenes as hollow grey markers.
 *  Single series, one y-axis, hover tooltip, table view for screen readers / exact values. */
export function NdviChart({ points, from, to, seasonStart, t }: {
    points: FeaturePoint[]; from: Date; to: Date; seasonStart: Date; t: (k: any) => string;
}) {
    const [view, setView] = useState<"chart" | "table">("chart");
    const wrap = useRef<HTMLDivElement>(null);
    const [width, setWidth] = useState(400);
    const [hover, setHover] = useState<FeaturePoint | null>(null);
    useEffect(() => {
        if (!wrap.current) return;
        const ro = new ResizeObserver(e => setWidth(Math.max(240, e[0].contentRect.width)));
        ro.observe(wrap.current);
        return () => ro.disconnect();
    }, [view]);

    const H = 170, M = { l: 34, r: 10, t: 10, b: 24 };
    const iw = width - M.l - M.r, ih = H - M.t - M.b;
    const x = (d: Date) => M.l + ((d.getTime() - from.getTime()) / (to.getTime() - from.getTime())) * iw;
    const y = (v: number) => M.t + (1 - Math.max(0, Math.min(1, v))) * ih;

    const sorted = useMemo(() => [...points].sort((a, b) => a.acquiredAt.localeCompare(b.acquiredAt)), [points]);
    const clear = sorted.filter(p => p.qualityOk && p.ndviMedian != null);
    const excluded = sorted.filter(p => !p.qualityOk || p.ndviMedian == null);
    const path = clear.map((p, i) => `${i ? "L" : "M"}${x(new Date(p.acquiredAt)).toFixed(1)},${y(p.ndviMedian!).toFixed(1)}`).join("");
    const months: Date[] = [];
    for (let d = new Date(from.getFullYear(), from.getMonth() + 1, 1); d <= to; d = new Date(d.getFullYear(), d.getMonth() + 1, 1)) months.push(d);

    const onMove = (e: React.MouseEvent<SVGSVGElement>) => {
        const px = e.clientX - e.currentTarget.getBoundingClientRect().left;
        let best: FeaturePoint | null = null, dist = 14;
        for (const p of sorted) {
            const dx = Math.abs(x(new Date(p.acquiredAt)) - px);
            if (dx < dist) { dist = dx; best = p; }
        }
        setHover(best);
    };
    const fmtDate = (s: string) => new Date(s).toLocaleDateString("en-IN", { day: "numeric", month: "short" });
    const cloudPct = (p: FeaturePoint) => (p.cloudFraction != null ? `${Math.round(p.cloudFraction * 100)}%` : "–");

    if (!points.length) return <Typography variant="body2" sx={{ color: INK.muted }}>{t("noImagery")}</Typography>;

    return (
        <Box>
            <Stack direction="row" alignItems="center" spacing={2} sx={{ mb: 0.5 }} flexWrap="wrap" useFlexGap>
                <Stack direction="row" alignItems="center" spacing={0.5}>
                    <svg width="22" height="10"><line x1="1" y1="5" x2="21" y2="5" stroke={SERIES.model} strokeWidth="2" /><circle cx="11" cy="5" r="4" fill={SERIES.model} stroke={INK.surface} strokeWidth="2" /></svg>
                    <Typography variant="caption" sx={{ color: INK.secondary }}>{t("clearScene")} ({clear.length})</Typography>
                </Stack>
                <Stack direction="row" alignItems="center" spacing={0.5}>
                    <svg width="10" height="10"><circle cx="5" cy="5" r="4" fill="none" stroke={INK.muted} strokeWidth="1.5" /></svg>
                    <Typography variant="caption" sx={{ color: INK.secondary }}>{t("cloudyScene")} ({excluded.length})</Typography>
                </Stack>
                <Box sx={{ flex: 1 }} />
                <ToggleButtonGroup size="small" exclusive value={view} onChange={(_, v) => v && setView(v)}>
                    <ToggleButton value="chart" sx={{ py: 0 }}>{t("chart")}</ToggleButton>
                    <ToggleButton value="table" sx={{ py: 0 }}>{t("table")}</ToggleButton>
                </ToggleButtonGroup>
            </Stack>

            {view === "chart" ? (
                <Box ref={wrap} sx={{ position: "relative", width: "100%" }}>
                    <svg width={width} height={H} role="img" aria-label={`NDVI over the season: ${clear.length} clear scenes`}
                        onMouseMove={onMove} onMouseLeave={() => setHover(null)} style={{ display: "block" }}>
                        {[0, 0.25, 0.5, 0.75, 1].map(v => (
                            <g key={v}>
                                <line x1={M.l} x2={width - M.r} y1={y(v)} y2={y(v)} stroke={INK.grid} strokeWidth={1} />
                                <text x={M.l - 6} y={y(v) + 4} textAnchor="end" fontSize={11} fill={INK.muted}>{v.toFixed(2).replace(/0$/, "")}</text>
                            </g>
                        ))}
                        {months.map(m => (
                            <text key={m.toISOString()} x={x(m)} y={H - 6} textAnchor="middle" fontSize={11} fill={INK.muted}>
                                {m.toLocaleDateString("en-IN", { month: "short" })}
                            </text>
                        ))}
                        <line x1={x(seasonStart)} x2={x(seasonStart)} y1={M.t} y2={M.t + ih} stroke={INK.muted} strokeDasharray="3 3" />
                        <path d={path} fill="none" stroke={SERIES.model} strokeWidth={2} strokeLinejoin="round" />
                        {excluded.map(p => (
                            <circle key={p.observationId} cx={x(new Date(p.acquiredAt))} cy={p.ndviMedian != null ? y(p.ndviMedian) : M.t + ih}
                                r={4} fill="none" stroke={INK.muted} strokeWidth={1.5} />
                        ))}
                        {clear.map(p => (
                            <circle key={p.observationId} cx={x(new Date(p.acquiredAt))} cy={y(p.ndviMedian!)} r={hover === p ? 5.5 : 4}
                                fill={SERIES.model} stroke={INK.surface} strokeWidth={2} />
                        ))}
                        {hover && <line x1={x(new Date(hover.acquiredAt))} x2={x(new Date(hover.acquiredAt))} y1={M.t} y2={M.t + ih} stroke={INK.secondary} strokeWidth={1} />}
                    </svg>
                    {hover && (
                        <Box sx={{
                            position: "absolute", top: 4, pointerEvents: "none", bgcolor: "#fff", border: `1px solid ${INK.grid}`, borderRadius: 1,
                            px: 1, py: 0.5, boxShadow: 1, fontSize: 12, color: INK.primary,
                            ...(x(new Date(hover.acquiredAt)) > width / 2 ? { right: width - x(new Date(hover.acquiredAt)) + 8 } : { left: x(new Date(hover.acquiredAt)) + 8 }),
                        }}>
                            <b>{fmtDate(hover.acquiredAt)}</b> · NDVI {hover.ndviMedian?.toFixed(2) ?? "–"}<br />
                            <span style={{ color: INK.secondary }}>{t("pixels")} {hover.validPixels} · {t("cloud")} {cloudPct(hover)}{hover.qualityOk ? "" : ` · ${t("cloudyScene")}`}</span>
                        </Box>
                    )}
                </Box>
            ) : (
                <Box sx={{ maxHeight: 220, overflow: "auto" }}>
                    <Table size="small" stickyHeader>
                        <TableHead><TableRow>
                            <TableCell>{t("date")}</TableCell><TableCell align="right">NDVI</TableCell>
                            <TableCell align="right">{t("pixels")}</TableCell><TableCell align="right">{t("cloud")}</TableCell><TableCell>{t("status")}</TableCell>
                        </TableRow></TableHead>
                        <TableBody>
                            {sorted.map(p => (
                                <TableRow key={p.observationId}>
                                    <TableCell>{fmtDate(p.acquiredAt)}</TableCell>
                                    <TableCell align="right">{p.ndviMedian?.toFixed(2) ?? "–"}</TableCell>
                                    <TableCell align="right">{p.validPixels}</TableCell>
                                    <TableCell align="right">{cloudPct(p)}</TableCell>
                                    <TableCell>{p.qualityOk ? t("clearScene") : t("cloudyScene")}</TableCell>
                                </TableRow>
                            ))}
                        </TableBody>
                    </Table>
                </Box>
            )}
        </Box>
    );
}
