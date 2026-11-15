import { Box, Stack, Table, TableBody, TableCell, TableHead, TableRow, ToggleButton, ToggleButtonGroup, Typography } from "@mui/material";
import { useEffect, useMemo, useRef, useState } from "react";
import { FeaturePoint } from "../../api/Types";
import { INK, SERIES } from "./viz";
import { bi } from "../../i18n/tr";

/** Sentinel-1 VV backscatter (dB) for one parcel over the season. Same date axis as the NDVI chart above it, so a
 *  flooding dip can be read against the greenness curve. One series, one y-axis; the "standing water" zone below
 *  -18 dB is a neutral band, not a colour. Hover tooltip shows VV and VH; table view for exact values. */
const FLOOD_DB = -18;
const Y_MIN = -26, Y_MAX = -4;

export function RadarChart({ points, from, to, seasonStart, t }: {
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

    const H = 150, M = { l: 34, r: 10, t: 10, b: 24 };
    const iw = width - M.l - M.r, ih = H - M.t - M.b;
    const x = (d: Date) => M.l + ((d.getTime() - from.getTime()) / (to.getTime() - from.getTime())) * iw;
    const y = (v: number) => M.t + (1 - (Math.max(Y_MIN, Math.min(Y_MAX, v)) - Y_MIN) / (Y_MAX - Y_MIN)) * ih;

    const pts = useMemo(() => [...points].filter(p => p.vvMeanDb != null && p.qualityOk)
        .sort((a, b) => a.acquiredAt.localeCompare(b.acquiredAt)), [points]);
    const path = pts.map((p, i) => `${i ? "L" : "M"}${x(new Date(p.acquiredAt)).toFixed(1)},${y(p.vvMeanDb!).toFixed(1)}`).join("");
    const darkest = pts.reduce<FeaturePoint | null>((m, p) => (!m || p.vvMeanDb! < m.vvMeanDb! ? p : m), null);
    const months: Date[] = [];
    for (let d = new Date(from.getFullYear(), from.getMonth() + 1, 1); d <= to; d = new Date(d.getFullYear(), d.getMonth() + 1, 1)) months.push(d);

    const onMove = (e: React.MouseEvent<SVGSVGElement>) => {
        const px = e.clientX - e.currentTarget.getBoundingClientRect().left;
        let best: FeaturePoint | null = null, dist = 14;
        for (const p of pts) {
            const dx = Math.abs(x(new Date(p.acquiredAt)) - px);
            if (dx < dist) { dist = dx; best = p; }
        }
        setHover(best);
    };
    const fmtDate = (s: string) => new Date(s).toLocaleDateString("en-IN", { day: "numeric", month: "short" });
    const db = (v?: number | null) => (v == null ? "–" : `${v.toFixed(1)} dB`);

    if (!pts.length) return <Typography variant="body2" sx={{ color: INK.muted }}>{t("noRadar")}</Typography>;

    return (
        <Box>
            <Stack direction="row" alignItems="center" spacing={2} sx={{ mb: 0.5 }} flexWrap="wrap" useFlexGap>
                <Stack direction="row" alignItems="center" spacing={0.5}>
                    <svg width="14" height="10"><rect x="0" y="1" width="14" height="8" fill={INK.grid} /></svg>
                    <Typography variant="caption" sx={{ color: INK.secondary }}>{t("floodedBand")}</Typography>
                </Stack>
                <Typography variant="caption" sx={{ color: INK.secondary }}>
                    {bi(`${pts.length} radar dates`, `${pts.length} రాడార్ తేదీలు`)}{darkest && ` · ${bi(`darkest ${db(darkest.vvMeanDb)} on ${fmtDate(darkest.acquiredAt)}`, `అత్యంత చీకటి ${db(darkest.vvMeanDb)} (${fmtDate(darkest.acquiredAt)})`)}`}
                </Typography>
                <Box sx={{ flex: 1 }} />
                <ToggleButtonGroup size="small" exclusive value={view} onChange={(_, v) => v && setView(v)}>
                    <ToggleButton value="chart" sx={{ py: 0 }}>{t("chart")}</ToggleButton>
                    <ToggleButton value="table" sx={{ py: 0 }}>{t("table")}</ToggleButton>
                </ToggleButtonGroup>
            </Stack>

            {view === "chart" ? (
                <Box ref={wrap} sx={{ position: "relative", width: "100%" }}>
                    <svg width={width} height={H} role="img" aria-label={`Radar VV backscatter over the season: ${pts.length} dates`}
                        onMouseMove={onMove} onMouseLeave={() => setHover(null)} style={{ display: "block" }}>
                        <rect x={M.l} y={y(FLOOD_DB)} width={iw} height={M.t + ih - y(FLOOD_DB)} fill={INK.grid} opacity={0.7} />
                        {[-25, -20, -15, -10, -5].map(v => (
                            <g key={v}>
                                <line x1={M.l} x2={width - M.r} y1={y(v)} y2={y(v)} stroke={INK.grid} strokeWidth={1} />
                                <text x={M.l - 6} y={y(v) + 4} textAnchor="end" fontSize={11} fill={INK.muted}>{v}</text>
                            </g>
                        ))}
                        {months.map(m => (
                            <text key={m.toISOString()} x={x(m)} y={H - 6} textAnchor="middle" fontSize={11} fill={INK.muted}>
                                {m.toLocaleDateString("en-IN", { month: "short" })}
                            </text>
                        ))}
                        <line x1={x(seasonStart)} x2={x(seasonStart)} y1={M.t} y2={M.t + ih} stroke={INK.muted} strokeDasharray="3 3" />
                        <path d={path} fill="none" stroke={SERIES.model} strokeWidth={2} strokeLinejoin="round" />
                        {pts.map(p => (
                            <circle key={p.observationId} cx={x(new Date(p.acquiredAt))} cy={y(p.vvMeanDb!)} r={hover === p ? 5.5 : 4}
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
                            <b>{fmtDate(hover.acquiredAt)}</b> · VV {db(hover.vvMeanDb)}<br />
                            <span style={{ color: INK.secondary }}>VH {db(hover.vhMeanDb)} · {t("pixels")} {hover.validPixels}{hover.vvMeanDb! < FLOOD_DB ? " · standing water" : ""}</span>
                        </Box>
                    )}
                </Box>
            ) : (
                <Box sx={{ maxHeight: 220, overflow: "auto" }}>
                    <Table size="small" stickyHeader>
                        <TableHead><TableRow>
                            <TableCell>{t("date")}</TableCell><TableCell align="right">VV</TableCell><TableCell align="right">VH</TableCell>
                            <TableCell align="right">{t("pixels")}</TableCell>
                        </TableRow></TableHead>
                        <TableBody>
                            {pts.map(p => (
                                <TableRow key={p.observationId}>
                                    <TableCell>{fmtDate(p.acquiredAt)}</TableCell>
                                    <TableCell align="right">{db(p.vvMeanDb)}</TableCell>
                                    <TableCell align="right">{db(p.vhMeanDb)}</TableCell>
                                    <TableCell align="right">{p.validPixels}</TableCell>
                                </TableRow>
                            ))}
                        </TableBody>
                    </Table>
                </Box>
            )}
        </Box>
    );
}

/** The model's class probabilities as labelled horizontal bars (value always printed — never colour alone). */
export function CropProbabilities({ probabilities, chosen, label }: {
    probabilities: Record<string, number>; chosen?: string; label: (c: string) => string;
}) {
    const rows = Object.entries(probabilities).sort((a, b) => b[1] - a[1]);
    return (
        <Stack spacing={0.5}>
            {rows.map(([code, p]) => (
                <Stack key={code} direction="row" alignItems="center" spacing={1}>
                    <Typography variant="body2" sx={{ width: 90, fontWeight: code === chosen ? 600 : 400 }}>{label(code)}</Typography>
                    <Box sx={{ flex: 1, height: 10, bgcolor: INK.grid, borderRadius: "0 4px 4px 0" }}>
                        <Box sx={{ width: `${Math.max(1, p * 100)}%`, height: "100%", borderRadius: "0 4px 4px 0",
                            bgcolor: code === chosen ? SERIES.model : INK.muted }} />
                    </Box>
                    <Typography variant="body2" sx={{ width: 44, textAlign: "right", fontVariantNumeric: "tabular-nums" }}>{Math.round(p * 100)}%</Typography>
                </Stack>
            ))}
        </Stack>
    );
}
