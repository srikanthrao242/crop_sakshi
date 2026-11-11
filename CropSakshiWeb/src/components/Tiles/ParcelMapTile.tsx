import { Box, Chip, LinearProgress, Paper, Stack, Typography } from "@mui/material";
import maplibregl, { GeoJSONSource, LngLatBoundsLike, Map as MLMap } from "maplibre-gl";
import "maplibre-gl/dist/maplibre-gl.css";
import { useEffect, useRef, useState } from "react";
import { FeatureCollection, ParcelActions } from "../../api/actions/Actions";
import { BASEMAP_ATTRIBUTION, BASEMAP_URL } from "../../config/Global";
import { useApp } from "../../context/AppContext";
import { useNotify } from "../../context/NotifyContext";
import { GROUP_COLOR, GROUP_LABEL, INK, StatusGroup, statusGroup } from "../Common/viz";

const SRC = "parcels";

function bounds(fc: FeatureCollection): LngLatBoundsLike | null {
    let minX = 180, minY = 90, maxX = -180, maxY = -90;
    const walk = (c: unknown): void => {
        if (Array.isArray(c) && typeof c[0] === "number") {
            const [x, y] = c as number[];
            minX = Math.min(minX, x); maxX = Math.max(maxX, x); minY = Math.min(minY, y); maxY = Math.max(maxY, y);
        } else if (Array.isArray(c)) c.forEach(walk);
    };
    fc.features.forEach(f => walk((f.geometry as GeoJSON.Polygon | GeoJSON.MultiPolygon).coordinates));
    return minX <= maxX ? [[minX, minY], [maxX, maxY]] : null;
}

export default function ParcelMapTile() {
    const { season, villageId, selectedParcelId, selectParcel, refreshKey, lang, label } = useApp();
    const notify = useNotify();
    const container = useRef<HTMLDivElement>(null);
    const map = useRef<MLMap | null>(null);
    const [ready, setReady] = useState(false);
    const [loading, setLoading] = useState(false);
    const [hover, setHover] = useState<{ x: number; y: number; p: Record<string, unknown> } | null>(null);
    const [isDemo, setIsDemo] = useState(false);
    const labelRef = useRef(label);
    labelRef.current = label;

    useEffect(() => {
        if (!container.current || map.current) return;
        const m = new maplibregl.Map({
            container: container.current,
            style: {
                version: 8,
                sources: { base: { type: "raster", tiles: [BASEMAP_URL], tileSize: 256, attribution: BASEMAP_ATTRIBUTION, maxzoom: 19 } },
                layers: [{ id: "base", type: "raster", source: "base", paint: { "raster-saturation": -0.4, "raster-opacity": 0.85 } }],
            },
            center: [79.3, 17.95],
            zoom: 14,
        });
        m.addControl(new maplibregl.NavigationControl({ showCompass: false }), "top-right");
        m.addControl(new maplibregl.ScaleControl({ unit: "metric" }), "bottom-right");
        m.on("load", () => {
            m.addSource(SRC, { type: "geojson", data: { type: "FeatureCollection", features: [] }, promoteId: "id" });
            m.addLayer({
                id: "parcel-fill", type: "fill", source: SRC,
                paint: {
                    "fill-color": ["match", ["get", "group"],
                        "verified", GROUP_COLOR.verified, "awaiting", GROUP_COLOR.awaiting,
                        "disputed", GROUP_COLOR.disputed, GROUP_COLOR.nodata],
                    "fill-opacity": ["case", ["boolean", ["feature-state", "hover"], false], 0.8, 0.55],
                },
            });
            // 2px surface ring between adjacent parcels.
            m.addLayer({ id: "parcel-line", type: "line", source: SRC, paint: { "line-color": INK.surface, "line-width": 2 } });
            m.addLayer({
                id: "parcel-selected", type: "line", source: SRC, filter: ["==", ["get", "id"], ""],
                paint: { "line-color": INK.primary, "line-width": 3 },
            });
            // Survey-number labels need self-hosted glyphs (style "glyphs"); hover tooltip shows them meanwhile.
            let hovered: string | number | undefined;
            m.on("mousemove", "parcel-fill", e => {
                const f = e.features?.[0];
                if (!f) return;
                if (hovered !== undefined) m.setFeatureState({ source: SRC, id: hovered }, { hover: false });
                hovered = f.id;
                m.setFeatureState({ source: SRC, id: hovered! }, { hover: true });
                m.getCanvas().style.cursor = "pointer";
                setHover({ x: e.point.x, y: e.point.y, p: f.properties as Record<string, unknown> });
            });
            m.on("mouseleave", "parcel-fill", () => {
                if (hovered !== undefined) m.setFeatureState({ source: SRC, id: hovered }, { hover: false });
                hovered = undefined;
                m.getCanvas().style.cursor = "";
                setHover(null);
            });
            m.on("click", "parcel-fill", e => {
                const id = e.features?.[0]?.id;
                if (id != null) selectParcel(String(id));
            });
            setReady(true);
        });
        map.current = m;
        const ro = new ResizeObserver(() => m.resize());
        ro.observe(container.current);
        return () => { ro.disconnect(); m.remove(); map.current = null; };
    }, [selectParcel]);

    useEffect(() => {
        if (!ready || !season || !villageId) return;
        setLoading(true);
        ParcelActions.map(season.id, villageId)
            .then(r => {
                const fc = r.payload;
                fc.features.forEach(f => {
                    const p = f.properties as unknown as Record<string, unknown>;
                    p.group = statusGroup(f.properties.registerStatus);
                    p.label = f.properties.subdivision ? `${f.properties.surveyNumber}/${f.properties.subdivision}` : f.properties.surveyNumber;
                });
                setIsDemo(fc.features.some(f => f.properties.isDemo));
                (map.current!.getSource(SRC) as GeoJSONSource).setData(fc);
                const b = bounds(fc);
                if (b) map.current!.fitBounds(b, { padding: 30, duration: 0 });
            })
            .catch(notify.error)
            .finally(() => setLoading(false));
    }, [ready, season, villageId, refreshKey, notify.error]);

    useEffect(() => {
        if (ready) map.current!.setFilter("parcel-selected", ["==", ["get", "id"], selectedParcelId ?? ""]);
    }, [ready, selectedParcelId]);

    const groups: StatusGroup[] = ["verified", "awaiting", "disputed", "nodata"];
    return (
        <Box sx={{ position: "relative", width: "100%", height: "100%", minHeight: 300 }}>
            {loading && <LinearProgress sx={{ position: "absolute", top: 0, left: 0, right: 0, zIndex: 2 }} />}
            <Box ref={container} sx={{ position: "absolute", inset: 0 }} />
            <Paper elevation={2} sx={{ position: "absolute", left: 8, bottom: 8, p: 1, zIndex: 2 }} role="list" aria-label="legend">
                {groups.map(g => (
                    <Stack key={g} direction="row" spacing={1} alignItems="center" role="listitem">
                        <Box sx={{ width: 12, height: 12, borderRadius: "2px", bgcolor: GROUP_COLOR[g], opacity: 0.8 }} />
                        <Typography variant="caption" sx={{ color: INK.secondary }}>{GROUP_LABEL[g][lang]}</Typography>
                    </Stack>
                ))}
            </Paper>
            {isDemo && <Chip size="small" color="warning" label={lang === "te" ? "డెమో సరిహద్దులు — అధికారిక భూ రికార్డు కాదు" : "DEMO geometry — not official cadastral"} sx={{ position: "absolute", top: 8, left: 8, zIndex: 2 }} />}
            {hover && (
                <Paper elevation={3} sx={{ position: "absolute", left: hover.x + 12, top: hover.y + 12, p: 1, zIndex: 3, pointerEvents: "none", maxWidth: 240 }}>
                    <Typography variant="subtitle2">{lang === "te" ? "సర్వే" : "Sy."} {String(hover.p.label)} · {Number(hover.p.areaHa ?? 0).toFixed(2)} ha</Typography>
                    <Typography variant="caption" component="div" sx={{ color: INK.secondary }}>
                        {lang === "te" ? "రైతు" : "Farmer"}: {labelRef.current("CS_CROP", hover.p.farmerCropCode as string)} · {lang === "te" ? "మోడల్" : "Model"}: {labelRef.current("CS_CROP", hover.p.predictedCropCode as string)}
                        {hover.p.predictedConfidence != null && ` (${Math.round(Number(hover.p.predictedConfidence) * 100)}%)`}
                    </Typography>
                    <Typography variant="caption" component="div" sx={{ color: INK.secondary }}>
                        {GROUP_LABEL[hover.p.group as StatusGroup][lang]}
                    </Typography>
                </Paper>
            )}
        </Box>
    );
}
