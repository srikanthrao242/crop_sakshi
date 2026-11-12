import CloudUploadIcon from "@mui/icons-material/CloudUpload";
import DownloadIcon from "@mui/icons-material/Download";
import { Alert, Autocomplete, Box, Breadcrumbs, Button, Chip, Dialog, DialogActions, DialogContent, DialogTitle, LinearProgress, Link, List, ListItem, ListItemText, Paper, Stack, Tab, Tabs, TextField, ToggleButton, ToggleButtonGroup, Typography } from "@mui/material";
import { DataGrid, GridColDef } from "@mui/x-data-grid";
import maplibregl, { GeoJSONSource, Map as MLMap } from "maplibre-gl";
import "maplibre-gl/dist/maplibre-gl.css";
import { ChangeEvent, useEffect, useMemo, useRef, useState } from "react";
import { GeoImportActions, ParcelImportActions } from "../../api/actions/Actions";
import { GeoFileImport, GeoLevel, GeoNode, GeoSearchHit, ParcelNode } from "../../api/Types";
import { BASEMAP_ATTRIBUTION, BASEMAP_URL } from "../../config/Global";
import { useApp } from "../../context/AppContext";
import { useAuth } from "../../context/AuthContext";
import { useNotify } from "../../context/NotifyContext";
import { useLoad } from "../Common/useLoad";
import { INK, SERIES, STATUS } from "../Common/viz";
import { bi, srv, tr } from "../../i18n/tr";

/*
 * Step 1 of a real deployment: the State Admin loads districts, mandals and villages.
 *
 * One file per level, each either
 *   CSV      : codes and names only (the place is listed but cannot be drawn on the map)
 *   GeoJSON  : the same columns as feature properties + geometry = boundary (Polygon/MultiPolygon, WGS84 / EPSG:4326)
 * Order: districts -> mandals -> villages (a child row names its parent's code).
 * Only the village file is required: its rows also carry mandal and district code + name, so missing parents are created
 * from it, and mandal / district outlines that were not uploaded are built as the union of their villages.
 */

type Level = "district" | "mandal" | "village" | "parcel";
const LEVELS: Record<Level, { label: string; required: string[]; optional: string[]; parent?: string; note: string }> = {
    district: {
        label: "Districts", required: ["district_code", "district_name"], optional: ["district_name_te"],
        note: "Optional. Use it for official district boundaries or Telugu names; otherwise districts come from the village file.",
    },
    mandal: {
        label: "Mandals", required: ["district_code", "mandal_code", "mandal_name"], optional: ["mandal_name_te"], parent: "district",
        note: "Optional. Each mandal names its district by district_code, so import districts first (or import only the village file).",
    },
    village: {
        label: "Villages", required: ["district_code", "district_name", "mandal_code", "mandal_name", "village_code", "village_name"],
        optional: ["district_name_te", "mandal_name_te", "village_name_te"], parent: "mandal",
        note: "Required. Districts and mandals named in the rows are created if missing; outlines not uploaded are built from the villages.",
    },
    parcel: {
        label: "Land parcels", required: ["village_code", "survey_number"], optional: ["subdivision", "recorded_area_ha", "source_reference"], parent: "village",
        note: "One row per survey number (and sub-division) from the Revenue / SS&LR land records. The village must already be loaded. Rows without a boundary are stored with geometry status MISSING.",
    },
};
/** Parcel sources an import may use (codes of the CS_PARCEL_SOURCE dictionary; names come from the dictionary).
 *  DEMO_SYNTHETIC is only ever written by the demo seed. */
const IMPORTABLE_SOURCES = ["OFFICIAL", "FIELD_SURVEY", "RESEARCH_FIELD"];
const parcelKey = (v: Record<string, string>) => `${v.village_code} / ${v.survey_number}${v.subdivision ? `/${v.subdivision}` : ""}`;
const BATCH = 300;

type Geom = GeoJSON.Polygon | GeoJSON.MultiPolygon;
interface Row { line: number; v: Record<string, string>; geometry: Geom | null }
interface Problem { line: number; message: string }
interface Parsed { fileName: string; format: "CSV" | "GeoJSON"; rows: Row[]; problems: Problem[]; ignoredColumns: string[] }

// ------------------------------------------------------------------ parsing

/** RFC-4180 CSV: quoted fields, doubled quotes, commas/newlines inside quotes. */
export function parseCsv(text: string): string[][] {
    const out: string[][] = [];
    let row: string[] = [], field = "", quoted = false;
    for (let i = 0; i < text.length; i++) {
        const c = text[i];
        if (quoted) {
            if (c === '"' && text[i + 1] === '"') { field += '"'; i++; }
            else if (c === '"') quoted = false;
            else field += c;
        } else if (c === '"') quoted = true;
        else if (c === ",") { row.push(field); field = ""; }
        else if (c === "\n" || c === "\r") {
            if (c === "\r" && text[i + 1] === "\n") i++;
            row.push(field); field = "";
            if (row.some(x => x.trim() !== "")) out.push(row);
            row = [];
        } else field += c;
    }
    row.push(field);
    if (row.some(x => x.trim() !== "")) out.push(row);
    return out;
}

const norm = (h: string) => h.replace(/^\uFEFF/, "").trim().toLowerCase();
const clean = (v: unknown) => (v === null || v === undefined ? "" : String(v).trim());

type Read = { rows: Row[]; problems: Problem[]; ignored: string[] };
/** Read when present (shown in the preview only, never imported for parcels: the village is identified by village_code). */
const INFO_COLUMNS = ["district_code", "district_name", "mandal_code", "mandal_name", "village_name"];

function readCsv(level: Level, text: string): Read {
    const { required, optional } = LEVELS[level];
    const table = parseCsv(text);
    if (table.length === 0) return { rows: [], problems: [{ line: 0, message: "The file is empty" }], ignored: [] };
    const header = table[0].map(norm);
    const missing = required.filter(c => !header.includes(c));
    if (missing.length) return { rows: [], problems: [{ line: 1, message: `Missing column(s): ${missing.join(", ")}` }], ignored: [] };
    const cols = [...required, ...optional, ...INFO_COLUMNS];
    const rows = table.slice(1).map((cells, i) => {
        const v: Record<string, string> = {};
        cols.forEach(c => { v[c] = header.includes(c) ? clean(cells[header.indexOf(c)]) : ""; });
        return { line: i + 2, v, geometry: null };
    });
    return { rows, problems: [], ignored: header.filter(h => !cols.includes(h) || (INFO_COLUMNS.includes(h) && !required.includes(h) && !optional.includes(h) && level !== "parcel")) };
}

function readGeoJson(level: Level, text: string): Read {
    const { required, optional } = LEVELS[level];
    let fc: GeoJSON.FeatureCollection;
    try { fc = JSON.parse(text); } catch { return { rows: [], problems: [{ line: 0, message: "Not valid JSON" }], ignored: [] }; }
    if (fc?.type !== "FeatureCollection" || !Array.isArray(fc.features))
        return { rows: [], problems: [{ line: 0, message: "Expected a GeoJSON FeatureCollection" }], ignored: [] };
    const problems: Problem[] = [];
    const seen = new Set<string>();
    const cols = [...required, ...optional, ...INFO_COLUMNS];
    const rows = fc.features.map((f, i) => {
        const props: Record<string, unknown> = {};
        Object.entries(f.properties ?? {}).forEach(([k, val]) => { props[norm(k)] = val; seen.add(norm(k)); });
        const g = f.geometry;
        let geometry: Geom | null = null;
        if (g && (g.type === "Polygon" || g.type === "MultiPolygon")) geometry = g;
        else if (g) problems.push({ line: i + 1, message: `Geometry is ${g.type}, expected Polygon or MultiPolygon: imported without boundary` });
        else if (level !== "parcel") problems.push({ line: i + 1, message: "No geometry: imported without boundary" });
        const v: Record<string, string> = {};
        cols.forEach(c => { v[c] = clean(props[c]); });
        return { line: i + 1, v, geometry };
    });
    const missing = required.filter(c => !seen.has(c));
    if (missing.length) return { rows: [], problems: [{ line: 0, message: `Missing propert(ies): ${missing.join(", ")}` }], ignored: [] };
    return { rows, problems, ignored: Array.from(seen).filter(h => !cols.includes(h) || (INFO_COLUMNS.includes(h) && !required.includes(h) && !optional.includes(h) && level !== "parcel")) };
}

/** Row checks + consistency across rows: a code must always mean the same place. */
function validate(level: Level, rows: Row[]): { valid: Row[]; problems: Problem[] } {
    const { required } = LEVELS[level];
    const problems: Problem[] = [];
    const district = new Map<string, { name: string; line: number }>();
    const mandal = new Map<string, { name: string; district: string; line: number }>();
    const own = new Map<string, number>();
    const ownKey = `${level}_code`;
    const keyOf = (v: Record<string, string>) => (level === "parcel" ? parcelKey(v) : v[ownKey]);
    const valid: Row[] = [];
    for (const r of rows) {
        const v = r.v;
        const empty = required.filter(c => !v[c]);
        if (empty.length) { problems.push({ line: r.line, message: `Empty: ${empty.join(", ")}` }); continue; }
        if (["district_code", "mandal_code", "village_code"].some(c => (v[c] ?? "").length > 60)) { problems.push({ line: r.line, message: "A code is longer than 60 characters" }); continue; }
        if (level !== "parcel" && v.district_code && v.district_name) {
            const d = district.get(v.district_code);
            if (d && d.name.toLowerCase() !== v.district_name.toLowerCase()) {
                problems.push({ line: r.line, message: `District code ${v.district_code} is "${d.name}" on line ${d.line} but "${v.district_name}" here` }); continue;
            }
        }
        if (level !== "parcel" && v.mandal_code && v.mandal_name) {
            const m = mandal.get(v.mandal_code);
            if (m && (m.name.toLowerCase() !== v.mandal_name.toLowerCase() || m.district !== v.district_code)) {
                problems.push({ line: r.line, message: `Mandal code ${v.mandal_code} is "${m.name}" (district ${m.district}) on line ${m.line} but "${v.mandal_name}" (district ${v.district_code}) here` }); continue;
            }
        }
        if (v.recorded_area_ha && !(Number(v.recorded_area_ha) > 0)) { problems.push({ line: r.line, message: `recorded_area_ha "${v.recorded_area_ha}" is not a positive number` }); continue; }
        if ((v.survey_number ?? "").length > 60) { problems.push({ line: r.line, message: "survey_number is longer than 60 characters" }); continue; }
        const prev = own.get(keyOf(v));
        if (prev !== undefined) { problems.push({ line: r.line, message: `${level === "parcel" ? "Parcel" : ownKey} ${keyOf(v)} is already used on line ${prev}` }); continue; }
        if (level !== "parcel" && v.district_code && v.district_name && !district.has(v.district_code)) district.set(v.district_code, { name: v.district_name, line: r.line });
        if (level !== "parcel" && v.mandal_code && v.mandal_name && !mandal.has(v.mandal_code)) mandal.set(v.mandal_code, { name: v.mandal_name, district: v.district_code, line: r.line });
        own.set(keyOf(v), r.line);
        valid.push(r);
    }
    return { valid, problems };
}

// ------------------------------------------------------------------ templates

const SAMPLE: Partial<Record<Level, { props: Record<string, string>[]; ring: number[][] }>> & Record<"district" | "mandal" | "village", { props: Record<string, string>[]; ring: number[][] }> = {
    district: { props: [{ district_code: "682", district_name: "Peddapalli", district_name_te: "పెద్దపల్లి" }], ring: [[79.2, 18.4], [79.9, 18.4], [79.9, 18.9], [79.2, 18.9], [79.2, 18.4]] },
    mandal: {
        props: [{ district_code: "682", mandal_code: "4425", mandal_name: "Sulthanabad", mandal_name_te: "సుల్తానాబాద్" },
                { district_code: "682", mandal_code: "4401", mandal_name: "Manthani", mandal_name_te: "మంథని" }],
        ring: [[79.3, 18.45], [79.45, 18.45], [79.45, 18.6], [79.3, 18.6], [79.3, 18.45]],
    },
    village: {
        props: [{ district_code: "682", district_name: "Peddapalli", mandal_code: "4411", mandal_name: "Dharmaram", village_code: "572031", village_name: "Abbapuram", district_name_te: "", mandal_name_te: "", village_name_te: "" },
                { district_code: "682", district_name: "Peddapalli", mandal_code: "4411", mandal_name: "Dharmaram", village_code: "572017", village_name: "Bommareddipalli", district_name_te: "", mandal_name_te: "", village_name_te: "" }],
        ring: [[79.3, 18.6], [79.33, 18.6], [79.33, 18.62], [79.3, 18.62], [79.3, 18.6]],
    },
};
SAMPLE.parcel = {
    props: [{ village_code: "572031", survey_number: "12", subdivision: "", recorded_area_ha: "1.42", source_reference: "" },
            { village_code: "572031", survey_number: "13", subdivision: "A", recorded_area_ha: "0.81", source_reference: "" }],
    ring: [[79.3101, 18.6101], [79.3112, 18.6101], [79.3112, 18.6112], [79.3101, 18.6112], [79.3101, 18.6101]],
};
export const csvCell = (x: string) => (/[",\n]/.test(x) ? `"${x.replace(/"/g, '""')}"` : x);
const csvTemplate = (l: Level) => {
    const cols = [...LEVELS[l].required, ...LEVELS[l].optional];
    return [cols.join(","), ...SAMPLE[l]!.props.map(p => cols.map(c => csvCell(p[c] ?? "")).join(","))].join("\n");
};
const geoTemplate = (l: Level) => JSON.stringify({
    type: "FeatureCollection",
    features: SAMPLE[l]!.props.map(p => ({ type: "Feature", properties: p, geometry: { type: "Polygon", coordinates: [SAMPLE[l]!.ring] } })),
}, null, 2);

export function download(name: string, text: string, type: string) {
    const url = URL.createObjectURL(new Blob([text], { type }));
    const a = document.createElement("a");
    a.href = url; a.download = name; a.click();
    URL.revokeObjectURL(url);
}

// ------------------------------------------------------------------ map

function fitBounds(m: MLMap, fc: GeoJSON.FeatureCollection) {
    let minX = 180, minY = 90, maxX = -180, maxY = -90;
    const walk = (c: unknown): void => {
        if (Array.isArray(c) && typeof c[0] === "number") {
            const [x, y] = c as number[];
            minX = Math.min(minX, x); maxX = Math.max(maxX, x); minY = Math.min(minY, y); maxY = Math.max(maxY, y);
        } else if (Array.isArray(c)) c.forEach(walk);
    };
    fc.features.forEach(f => f.geometry && walk((f.geometry as Geom).coordinates));
    if (minX <= maxX) m.fitBounds([[minX, minY], [maxX, maxY]], { padding: 24, duration: 0, maxZoom: 17 });
}

const KIND_LABEL: Record<string, string> = { district: "District", mandal: "Mandal", village: "Village", parcel: "Parcel" };
const KIND_ORDER = ["parcel", "village", "mandal", "district"];

/** Boundaries of any level, styled by feature property `kind`: district = thick dark outline, mandal = medium outline,
 *  village = light fill. Hover shows the name. Used by the import preview and by "What is loaded". */
function GeoMap({ fc, height = 360, selectedId, onPick }: {
    fc: GeoJSON.FeatureCollection | null; height?: number; selectedId?: string | null; onPick?: (kind: string, id: string) => void;
}) {
    const pickRef = useRef(onPick);
    pickRef.current = onPick;
    const container = useRef<HTMLDivElement>(null);
    const map = useRef<MLMap | null>(null);
    const [ready, setReady] = useState(false);
    const [hover, setHover] = useState<{ x: number; y: number; name: string; sub: string } | null>(null);

    useEffect(() => {
        if (!container.current || map.current) return;
        const m = new maplibregl.Map({
            container: container.current,
            style: {
                version: 8,
                sources: { base: { type: "raster", tiles: [BASEMAP_URL], tileSize: 256, attribution: BASEMAP_ATTRIBUTION, maxzoom: 19 } },
                layers: [{ id: "base", type: "raster", source: "base", paint: { "raster-saturation": -0.6, "raster-opacity": 0.8 } }],
            },
            center: [79.0, 18.0], zoom: 6.5,
        });
        m.addControl(new maplibregl.NavigationControl({ showCompass: false }), "top-right");
        m.addControl(new maplibregl.ScaleControl({ unit: "metric" }), "bottom-right");
        m.on("load", () => {
            m.addSource("g", { type: "geojson", data: { type: "FeatureCollection", features: [] }, generateId: true });
            m.addLayer({
                id: "g-fill", type: "fill", source: "g",
                paint: {
                    "fill-color": ["match", ["get", "kind"], "parcel", SERIES.register, SERIES.farmer],
                    "fill-opacity": ["case", ["boolean", ["feature-state", "hover"], false],
                        ["match", ["get", "kind"], "parcel", 0.75, "village", 0.5, 0.18],
                        ["match", ["get", "kind"], "parcel", 0.45, "village", 0.2, 0.04]],
                },
            });
            m.addLayer({ id: "g-village", type: "line", source: "g", filter: ["==", ["get", "kind"], "village"], paint: { "line-color": SERIES.farmer, "line-width": 1 } });
            m.addLayer({ id: "g-parcel", type: "line", source: "g", filter: ["==", ["get", "kind"], "parcel"], paint: { "line-color": INK.surface, "line-width": 1.5 } });
            m.addLayer({ id: "g-mandal", type: "line", source: "g", filter: ["==", ["get", "kind"], "mandal"], paint: { "line-color": INK.secondary, "line-width": 2 } });
            m.addLayer({ id: "g-district", type: "line", source: "g", filter: ["==", ["get", "kind"], "district"], paint: { "line-color": INK.primary, "line-width": 3 } });
            m.addLayer({ id: "g-selected", type: "line", source: "g", filter: ["==", ["get", "id"], ""], paint: { "line-color": SERIES.model, "line-width": 3 } });
            let hovered: number | string | undefined;
            const clear = () => { if (hovered !== undefined) m.setFeatureState({ source: "g", id: hovered }, { hover: false }); hovered = undefined; };
            m.on("mousemove", "g-fill", e => {
                // smallest unit under the cursor wins: village > mandal > district
                const order = KIND_ORDER;
                const f = [...(e.features ?? [])].sort((a, b) => order.indexOf(a.properties?.kind) - order.indexOf(b.properties?.kind))[0];
                if (!f) return;
                clear(); hovered = f.id; m.setFeatureState({ source: "g", id: hovered! }, { hover: true });
                const p = f.properties as Record<string, string>;
                setHover({ x: e.point.x, y: e.point.y, name: p.name, sub: `${tr(KIND_LABEL[p.kind] ?? "")} · ${bi("code", "కోడ్")} ${p.code ?? "-"}${p.sub ? ` · ${p.sub}` : ""}` });
            });
            m.on("mouseleave", "g-fill", () => { clear(); setHover(null); m.getCanvas().style.cursor = ""; });
            m.on("mouseenter", "g-fill", () => { if (pickRef.current) m.getCanvas().style.cursor = "pointer"; });
            m.on("click", "g-fill", e => {
                const order = KIND_ORDER;
                const f = [...(e.features ?? [])].sort((a, b) => order.indexOf(a.properties?.kind) - order.indexOf(b.properties?.kind))[0];
                if (f && pickRef.current) pickRef.current(f.properties?.kind, f.properties?.id);
            });
            setReady(true);
        });
        map.current = m;
        return () => { m.remove(); map.current = null; };
    }, []);

    useEffect(() => {
        const m = map.current;
        if (!ready || !m) return;
        const data = fc ?? { type: "FeatureCollection", features: [] };
        (m.getSource("g") as GeoJSONSource).setData(data);
        if (data.features.length) fitBounds(m, data);
    }, [fc, ready]);

    useEffect(() => {
        const m = map.current;
        if (!ready || !m) return;
        m.setFilter("g-selected", ["==", ["get", "id"], selectedId ?? ""]);
    }, [selectedId, ready]);

    return (
        <Box sx={{ position: "relative", height, borderRadius: 1, overflow: "hidden", border: `1px solid ${INK.grid}` }}>
            <Box ref={container} sx={{ position: "absolute", inset: 0 }} />
            <Stack direction="row" spacing={1.5} sx={{ position: "absolute", left: 8, bottom: 8, bgcolor: "rgba(252,252,251,0.9)", px: 1, py: 0.5, borderRadius: 1 }}>
                {[["District", INK.primary, 3], ["Mandal", INK.secondary, 2], ["Village", SERIES.farmer, 1], ["Parcel", SERIES.register, 4]].map(([l, c, w]) => (
                    <Stack key={l as string} direction="row" spacing={0.5} sx={{ alignItems: "center" }}>
                        <Box sx={{ width: 16, height: 0, borderTop: `${w}px solid ${c}` }} />
                        <Typography variant="caption" sx={{ color: INK.secondary }}>{tr(l as string)}</Typography>
                    </Stack>
                ))}
            </Stack>
            {hover && (
                <Paper elevation={3} sx={{ position: "absolute", left: hover.x + 12, top: hover.y + 12, px: 1, py: 0.5, pointerEvents: "none" }}>
                    <Typography variant="body2" sx={{ fontWeight: 600 }}>{hover.name}</Typography>
                    <Typography variant="caption" sx={{ color: INK.secondary }}>{hover.sub}</Typography>
                </Paper>
            )}
        </Box>
    );
}

// ------------------------------------------------------------------ tile

export function Stat({ label, value, tone }: { label: string; value: number | string; tone?: string }) {
    return (
        <Box sx={{ minWidth: 110 }}>
            <Typography variant="h5" sx={{ fontWeight: 600, color: INK.primary, lineHeight: 1.1 }}>
                {tone && <Box component="span" sx={{ display: "inline-block", width: 8, height: 8, borderRadius: "50%", bgcolor: tone, mr: 1, verticalAlign: "middle" }} />}
                {typeof value === "number" ? value.toLocaleString("en-IN") : value}
            </Typography>
            <Typography variant="caption" sx={{ color: INK.secondary }}>{label}</Typography>
        </Box>
    );
}

const nul = (x: string | undefined) => (x ? x : null);

/** Build missing mandal/district outlines one district per request (each takes well under a second). */
async function rebuildOutlines(codes: string[], onStep?: (done: number, total: number) => void) {
    let mandals = 0, districts = 0;
    for (let i = 0; i < codes.length; i++) {
        const r = await GeoImportActions.rebuildBoundaries([codes[i]]);
        mandals += r.payload.mandals; districts += r.payload.districts;
        onStep?.(i + 1, codes.length);
    }
    return { mandals, districts };
}

function ImportPanel({ onImported }: { onImported: () => void }) {
    const { has } = useAuth();
    const { label } = useApp();
    const sourceName = (c: string) => label("CS_PARCEL_SOURCE", c);
    const notify = useNotify();
    const input = useRef<HTMLInputElement>(null);
    const [level, setLevel] = useState<Level>("district");
    const [parsed, setParsed] = useState<Parsed | null>(null);
    const [progress, setProgress] = useState<{ done: number; total: number; step: string } | null>(null);
    const [result, setResult] = useState<{ ok: boolean; text: string } | null>(null);
    const [source, setSource] = useState("");
    const [serverSkips, setServerSkips] = useState<Problem[]>([]);
    const def = LEVELS[level];

    const checked = useMemo(() => (parsed ? validate(level, parsed.rows) : { valid: [], problems: [] }), [parsed, level]);
    const problems = useMemo(() => [...(parsed?.problems ?? []), ...checked.problems, ...serverSkips], [parsed, checked, serverSkips]);
    const rows = checked.valid;
    const counts = useMemo(() => ({
        parcelVillages: level === "parcel" ? new Set(rows.map(r => r.v.village_code)).size : 0,
        districts: new Set(rows.map(r => r.v.district_code)).size,
        mandals: level === "district" ? 0 : new Set(rows.map(r => r.v.mandal_code)).size,
        villages: level === "village" ? rows.length : 0,
        withBoundary: rows.filter(r => r.geometry).length,
    }), [rows, level]);
    const preview = useMemo<GeoJSON.FeatureCollection>(() => ({
        type: "FeatureCollection",
        features: rows.filter(r => r.geometry).map(r => ({
            type: "Feature", geometry: r.geometry!,
            properties: {
                kind: level, name: level === "parcel" ? `Sy.No ${r.v.survey_number}${r.v.subdivision ? `/${r.v.subdivision}` : ""}` : r.v[`${level}_name`],
                code: level === "parcel" ? r.v.village_code : r.v[`${level}_code`],
                sub: level === "village" ? `${r.v.mandal_name}, ${r.v.district_name}` : level === "mandal" ? `district ${r.v.district_code}` : "",
            },
        })),
    }), [rows, level]);
    const table = useMemo(() => {
        const key = level === "district" ? "district_code" : level === "parcel" ? "village_code" : "mandal_code";
        const m = new Map<string, { id: string; parent: string; name: string; code: string; villages: number; withBoundary: number }>();
        rows.forEach(r => {
            const code = r.v[key];
            const x = m.get(code) ?? {
                id: code, code, villages: 0, withBoundary: 0,
                parent: level === "district" ? "" : level === "parcel" ? (r.v.mandal_name ?? "") : (r.v.district_name || r.v.district_code),
                name: level === "district" ? r.v.district_name : level === "parcel" ? (r.v.village_name || r.v.village_code) : r.v.mandal_name,
            };
            x.villages++; if (r.geometry) x.withBoundary++;
            m.set(code, x);
        });
        return Array.from(m.values()).sort((a, b) => a.parent.localeCompare(b.parent) || a.name.localeCompare(b.name));
    }, [rows, level]);

    const chooseLevel = (l: Level) => { setLevel(l); setParsed(null); setResult(null); setServerSkips([]); };

    const onFile = (e: ChangeEvent<HTMLInputElement>) => {
        const f = e.target.files?.[0];
        e.target.value = "";
        if (!f) return;
        setResult(null); setServerSkips([]);
        f.text().then(text => {
            const isJson = /\.(geo)?json$/i.test(f.name) || text.trimStart().startsWith("{");
            const r = isJson ? readGeoJson(level, text) : readCsv(level, text);
            setParsed({ fileName: f.name, format: isJson ? "GeoJSON" : "CSV", rows: r.rows, problems: r.problems, ignoredColumns: r.ignored });
        }).catch(notify.error);
    };

    const logFile = (ok: boolean, imported: number, outcome: string) =>
        GeoImportActions.logFile({
            level, fileName: parsed?.fileName ?? "", format: parsed?.format ?? "", rowsRead: parsed?.rows.length ?? 0, imported,
            skipped: checked.problems.length, withBoundary: counts.withBoundary, outcome: `${ok ? "OK" : "FAILED"}: ${outcome}`,
            problems: problems.map(p => `${parsed?.format === "CSV" ? "Line" : "Feature"} ${p.line}: ${p.message}`),
        }).catch(() => undefined);

    const runImport = async () => {
        const uniq = <T,>(xs: [string, T][]) => Array.from(new Map(xs).values());
        let total = 0, done = 0, step = "start";
        const tick = (next: string) => { step = next; setProgress({ done: ++done, total, step }); };
        try {
            if (level === "parcel") {
                const file = parsed?.fileName ?? "file";
                const payload = rows.map(r => ({
                    villageCode: r.v.village_code, surveyNumber: r.v.survey_number, subdivision: r.v.subdivision || null,
                    geojson: r.geometry, sourceCode: source, sourceReference: r.v.source_reference || `${file}#${r.line}`,
                    sourceVersion: null, recordedAreaHa: r.v.recorded_area_ha ? Number(r.v.recorded_area_ha) : null,
                }));
                const PB = 200;
                total = Math.ceil(payload.length / PB);
                setProgress({ done: 0, total, step: "Parcels" });
                const sum = { inserted: 0, updated: 0, outsideVillage: 0, withoutBoundary: 0 };
                const skips: { sourceReference: string; reason: string }[] = [];
                for (let i = 0; i < payload.length; i += PB) {
                    const res = (await ParcelImportActions.importParcels(payload.slice(i, i + PB))).payload;
                    sum.inserted += res.inserted; sum.updated += res.updated; sum.outsideVillage += res.outsideVillage; sum.withoutBoundary += res.withoutBoundary;
                    skips.push(...res.skipped);
                    tick(`Parcels ${Math.min(i + PB, payload.length).toLocaleString("en-IN")} / ${payload.length.toLocaleString("en-IN")}`);
                }
                const lineOf = new Map(payload.map((p, i) => [p.sourceReference, rows[i].line]));
                const sk = skips.map(x => ({ line: lineOf.get(x.sourceReference) ?? 0, message: x.reason }));
                setServerSkips(sk);
                const stored = sum.inserted + sum.updated;
                const text = `Stored ${stored.toLocaleString("en-IN")} parcels (${sum.inserted} new, ${sum.updated} updated) as ${sourceName(source)}.`
                    + (sum.withoutBoundary ? ` ${sum.withoutBoundary} without boundary (status MISSING).` : "")
                    + (sum.outsideVillage ? ` ${sum.outsideVillage} lie mostly outside the village they are filed under: check them in Browse.` : "")
                    + (sk.length ? ` ${sk.length} rows skipped by the server (listed above).` : "");
                setResult({ ok: true, text: bi(text, `${stored.toLocaleString("en-IN")} భూములు (${sum.inserted} కొత్తవి, ${sum.updated} నవీకరించినవి) ${sourceName(source)} గా సేవ్ అయ్యాయి.`
                    + (sum.withoutBoundary ? ` ${sum.withoutBoundary} సరిహద్దు లేకుండా (స్థితి MISSING).` : "")
                    + (sum.outsideVillage ? ` ${sum.outsideVillage} తాము నమోదైన గ్రామానికి ఎక్కువగా బయట ఉన్నాయి: చూడండి ట్యాబ్‌లో పరిశీలించండి.` : "")
                    + (sk.length ? ` ${sk.length} వరుసలను సర్వర్ వదిలివేసింది (పైన జాబితా).` : "")) });
                await GeoImportActions.logFile({
                    level, fileName: file, format: parsed?.format ?? "", rowsRead: parsed?.rows.length ?? 0, imported: stored,
                    skipped: checked.problems.length + sk.length, withBoundary: counts.withBoundary, outcome: `OK: ${text}`,
                    problems: [...problems, ...sk].map(p => `${parsed?.format === "CSV" ? "Line" : "Feature"} ${p.line}: ${p.message}`),
                }).catch(() => undefined);
            } else if (level === "district") {
                const districts = rows.map(r => ({ code: r.v.district_code, name: r.v.district_name, nameTe: nul(r.v.district_name_te), geojson: r.geometry }));
                total = Math.ceil(districts.length / BATCH);
                setProgress({ done: 0, total, step: "Districts" });
                for (let i = 0; i < districts.length; i += BATCH) {
                    await GeoImportActions.importGeo({ districts: districts.slice(i, i + BATCH), mandals: [], villages: [] }); tick("Districts");
                }
                const text = `Imported ${districts.length} districts (${counts.withBoundary} with boundary).`;
                setResult({ ok: true, text: bi(text, `${districts.length} జిల్లాలు దిగుమతి అయ్యాయి (${counts.withBoundary} సరిహద్దుతో).`) }); await logFile(true, districts.length, text);
            } else if (level === "mandal") {
                const mandals = rows.map(r => ({ code: r.v.mandal_code, districtCode: r.v.district_code, name: r.v.mandal_name, nameTe: nul(r.v.mandal_name_te), geojson: r.geometry }));
                total = Math.ceil(mandals.length / BATCH);
                setProgress({ done: 0, total, step: "Mandals" });
                for (let i = 0; i < mandals.length; i += BATCH) {
                    await GeoImportActions.importGeo({ districts: [], mandals: mandals.slice(i, i + BATCH), villages: [] }); tick("Mandals");
                }
                let outlines = "", outlinesTe = "";
                if (counts.withBoundary) {
                    const b = await rebuildOutlines(uniq(rows.map(r => [r.v.district_code, r.v.district_code])));
                    if (b.districts) outlines = ` District outlines built from mandals for ${b.districts} district(s) that had none.`;
                    if (b.districts) outlinesTe = ` సరిహద్దు లేని ${b.districts} జిల్లాలకు మండలాల నుండి సరిహద్దులు నిర్మించబడ్డాయి.`;
                }
                const text = `Imported ${mandals.length} mandals (${counts.withBoundary} with boundary).${outlines}`;
                setResult({ ok: true, text: bi(text, `${mandals.length} మండలాలు దిగుమతి అయ్యాయి (${counts.withBoundary} సరిహద్దుతో).${outlinesTe}`) }); await logFile(true, mandals.length, text);
            } else {
                // Parents first, without geometry (an existing boundary is kept), then villages in batches, then missing outlines.
                const districts = uniq(rows.map(r => [r.v.district_code, { code: r.v.district_code, name: r.v.district_name, nameTe: nul(r.v.district_name_te), geojson: null }]));
                const mandals = uniq(rows.map(r => [r.v.mandal_code, { code: r.v.mandal_code, districtCode: r.v.district_code, name: r.v.mandal_name, nameTe: nul(r.v.mandal_name_te), geojson: null }]));
                const villages = rows.map(r => ({ code: r.v.village_code, mandalCode: r.v.mandal_code, name: r.v.village_name, nameTe: nul(r.v.village_name_te), geojson: r.geometry }));
                total = 2 + Math.ceil(villages.length / BATCH) + (counts.withBoundary ? districts.length : 0);
                setProgress({ done: 0, total, step: "Districts named in the file" });
                await GeoImportActions.importGeo({ districts, mandals: [], villages: [] }); tick("Mandals named in the file");
                await GeoImportActions.importGeo({ districts: [], mandals, villages: [] }); tick("Villages");
                for (let i = 0; i < villages.length; i += BATCH) {
                    await GeoImportActions.importGeo({ districts: [], mandals: [], villages: villages.slice(i, i + BATCH) });
                    tick(`Villages ${Math.min(i + BATCH, villages.length).toLocaleString("en-IN")} / ${villages.length.toLocaleString("en-IN")}`);
                }
                let outlines = "", outlinesTe = "";
                if (counts.withBoundary) {
                    step = "Outlines";
                    const b = await rebuildOutlines(districts.map(d => d.code), (i, n) => tick(`Outlines: district ${i} / ${n}`));
                    outlines = ` Outlines built from villages where none was uploaded: ${b.mandals} mandal(s), ${b.districts} district(s).`;
                    outlinesTe = ` అప్‌లోడ్ చేయని చోట గ్రామాల నుండి సరిహద్దులు నిర్మించబడ్డాయి: ${b.mandals} మండలాలు, ${b.districts} జిల్లాలు.`;
                }
                const text = `Imported ${villages.length.toLocaleString("en-IN")} villages in ${mandals.length} mandals and ${districts.length} district(s).${outlines}`;
                setResult({ ok: true, text: bi(text, `${mandals.length} మండలాలు, ${districts.length} జిల్లాలలో ${villages.length.toLocaleString("en-IN")} గ్రామాలు దిగుమతి అయ్యాయి.${outlinesTe}`) }); await logFile(true, villages.length, text);
            }
            notify.success(tr("Geography imported"));
            onImported();
        } catch (e) {
            notify.error(e);
            const text = `Stopped at "${step}". Batches before it are saved. Importing the same file again is safe: existing codes are updated, not duplicated.`;
            setResult({ ok: false, text: bi(text, `"${stepLabel(step)}" వద్ద ఆగిపోయింది. అంతకు ముందు బ్యాచ్‌లు సేవ్ అయ్యాయి. అదే ఫైల్‌ను మళ్ళీ దిగుమతి చేయడం సురక్షితం: ఉన్న కోడ్‌లు నవీకరించబడతాయి, నకిలీ కావు.`) }); await logFile(false, 0, `${text} ${e instanceof Error ? e.message : ""}`);
        } finally {
            setProgress(null);
        }
    };

    const problemCols: GridColDef<Problem & { id: number }>[] = [
        { field: "line", headerName: parsed?.format === "CSV" ? "Line" : "Feature", width: 90 },
        { field: "message", headerName: tr("Problem"), flex: 1, valueGetter: p => srv(p.value) },
    ];
    const tableCols: GridColDef[] = level === "parcel"
        ? [
            { field: "parent", headerName: tr("Mandal"), width: 150 },
            { field: "name", headerName: tr("Village"), flex: 1, minWidth: 140 },
            { field: "code", headerName: tr("Village code"), width: 110 },
            { field: "villages", headerName: tr("Parcels"), width: 90, type: "number" },
            { field: "withBoundary", headerName: tr("With boundary"), width: 120, type: "number" },
        ]
        : level === "district"
        ? [
            { field: "name", headerName: tr("District"), flex: 1 },
            { field: "code", headerName: tr("Code"), width: 110 },
            { field: "withBoundary", headerName: tr("Boundary"), width: 100, valueGetter: p => (p.value ? "Yes" : "No") },
        ]
        : [
            { field: "parent", headerName: tr("District"), width: 140 },
            { field: "name", headerName: tr("Mandal"), flex: 1, minWidth: 140 },
            { field: "code", headerName: tr("Code"), width: 90 },
            ...(level === "village"
                ? [{ field: "villages", headerName: tr("Villages"), width: 90, type: "number" } as GridColDef,
                   { field: "withBoundary", headerName: tr("With boundary"), width: 120, type: "number" } as GridColDef]
                : [{ field: "withBoundary", headerName: tr("Boundary"), width: 100, valueGetter: p => (p.value ? bi("Yes", "ఉంది") : bi("No", "లేదు")) } as GridColDef]),
        ];

    return (
        <Stack spacing={2} sx={{ p: 2 }}>
            <ToggleButtonGroup exclusive size="small" value={level} onChange={(_, v) => v && chooseLevel(v)} disabled={!!progress}>
                {(Object.keys(LEVELS) as Level[]).map((l, i) => <ToggleButton key={l} value={l}>{i + 1}. {tr(LEVELS[l].label)}</ToggleButton>)}
            </ToggleButtonGroup>

            <Box>
                <Typography variant="subtitle1" sx={{ fontWeight: 600 }}>{bi(`${def.label} file: one row per ${level}`, `${tr(def.label)} ఫైల్: ప్రతి ${LEVEL_TE[level]}కి ఒక వరుస`)}</Typography>
                <Typography variant="body2" sx={{ color: INK.secondary, mb: 1 }}>
                    {tr(def.note)}{" "}
                    {bi("Upload a CSV for names and codes only, or a GeoJSON with the same columns as properties and the boundary as geometry (WGS84). A shapefile can be saved as GeoJSON in QGIS: Export → Save Features As → GeoJSON, CRS EPSG:4326.",
                        "పేర్లు, కోడ్‌లు మాత్రమే అయితే CSV, సరిహద్దులతో అయితే అవే కాలమ్‌లు లక్షణాలుగా, సరిహద్దు జ్యామితిగా (WGS84) ఉన్న GeoJSON అప్‌లోడ్ చేయండి. QGIS లో shapefile ను GeoJSON గా సేవ్ చేయవచ్చు: Export → Save Features As → GeoJSON, CRS EPSG:4326.")}
                </Typography>
                <Stack direction="row" sx={{ flexWrap: "wrap", gap: 0.5, mb: 1 }}>
                    {def.required.map(c => <Chip key={c} size="small" label={c} sx={{ fontFamily: "monospace" }} />)}
                    {def.optional.map(c => <Chip key={c} size="small" variant="outlined" label={bi(`${c} (optional)`, `${c} (ఐచ్ఛికం)`)} sx={{ fontFamily: "monospace" }} />)}
                </Stack>
                <Stack direction="row" spacing={1}>
                    <Button size="small" startIcon={<DownloadIcon />} onClick={() => download(`${level}s_template.csv`, csvTemplate(level), "text/csv")}>{tr("CSV template")}</Button>
                    <Button size="small" startIcon={<DownloadIcon />} onClick={() => download(`${level}s_template.geojson`, geoTemplate(level), "application/geo+json")}>{tr("GeoJSON template")}</Button>
                </Stack>
            </Box>

            <Stack direction="row" spacing={2} sx={{ alignItems: "center" }}>
                <input ref={input} type="file" accept=".csv,.geojson,.json" hidden onChange={onFile} />
                {level === "parcel" && (
                    <TextField select size="small" label={tr("Where these boundaries come from")} value={source} onChange={e => setSource(e.target.value)} sx={{ minWidth: 300 }}
                        SelectProps={{ native: true }} InputLabelProps={{ shrink: true }} error={!source} helperText={!source ? bi("Choose before importing", "దిగుమతికి ముందు ఎంచుకోండి") : " "}>
                        <option value="" disabled>{bi("Choose…", "ఎంచుకోండి…")}</option>
                        {IMPORTABLE_SOURCES.map(c => <option key={c} value={c}>{sourceName(c)}</option>)}
                    </TextField>
                )}
                <Button variant="contained" startIcon={<CloudUploadIcon />} onClick={() => input.current?.click()} disabled={!!progress}>{bi(`Choose ${level} file`, `${LEVEL_TE[level]} ఫైల్ ఎంచుకోండి`)}</Button>
                {parsed && <Typography variant="body2">{parsed.fileName} · {parsed.format} · {bi(`${parsed.rows.length.toLocaleString("en-IN")} rows read`, `${parsed.rows.length.toLocaleString("en-IN")} వరుసలు చదవబడ్డాయి`)}</Typography>}
            </Stack>

            {parsed && (
                <>
                    <Stack direction="row" spacing={3} sx={{ flexWrap: "wrap", rowGap: 1 }}>
                        {level === "parcel"
                            ? <><Stat label={tr("Parcels")} value={rows.length} /><Stat label={tr("Villages")} value={counts.parcelVillages} /></>
                            : <><Stat label={tr("Districts")} value={counts.districts} />
                                {level !== "district" && <Stat label={tr("Mandals")} value={counts.mandals} />}
                                {level === "village" && <Stat label={tr("Villages")} value={counts.villages} />}</>}
                        <Stat label={tr("With boundary")} value={counts.withBoundary} />
                        <Stat label={tr("Rows with problems")} value={problems.length} tone={problems.length ? STATUS.critical : STATUS.good} />
                    </Stack>
                    {parsed.ignoredColumns.length > 0 && (
                        <Typography variant="caption" sx={{ color: INK.secondary }}>
                            {bi("Columns not used: ", "వాడని కాలమ్‌లు: ")}{parsed.ignoredColumns.slice(0, 12).join(", ")}{parsed.ignoredColumns.length > 12 ? bi(` and ${parsed.ignoredColumns.length - 12} more`, ` మరియు మరో ${parsed.ignoredColumns.length - 12}`) : ""}
                        </Typography>
                    )}
                    {problems.length > 0 && (
                        <Box>
                            <Typography variant="body2" sx={{ fontWeight: 600, mb: 0.5 }}>{tr("Rows with problems are skipped (rows without a boundary are still imported). Fix the file and import again.")}</Typography>
                            <DataGrid rows={problems.map((p, i) => ({ ...p, id: i }))} columns={problemCols} density="compact" hideFooter sx={{ height: 170 }} />
                        </Box>
                    )}
                    <Box sx={{ display: "grid", gridTemplateColumns: { xs: "1fr", md: "1fr 1fr" }, gap: 2 }}>
                        <DataGrid rows={table} columns={tableCols} density="compact" pageSizeOptions={[25, 50, 100]}
                            initialState={{ pagination: { paginationModel: { pageSize: 25 } } }} sx={{ height: 360 }} />
                        {counts.withBoundary > 0
                            ? <GeoMap fc={preview} />
                            : <Alert severity="info" sx={{ alignSelf: "start" }}>{bi(`This file has no boundaries: the ${level}s will be listed but not drawn on the map.`, "ఈ ఫైల్‌లో సరిహద్దులు లేవు: జాబితాలో కనిపిస్తాయి కానీ పటంలో గీయబడవు.")}</Alert>}
                    </Box>
                    {progress && (
                        <Box>
                            <Typography variant="body2">{stepLabel(progress.step)}</Typography>
                            <LinearProgress variant="determinate" value={(100 * progress.done) / Math.max(progress.total, 1)} />
                        </Box>
                    )}
                    {result && <Alert severity={result.ok ? "success" : "warning"}>{result.text}</Alert>}
                    <Box>
                        <Button variant="contained" color="success" disabled={!has(level === "parcel" ? "CS_IMPORT_PARCEL" : "CS_EDIT_GEOGRAPHY") || (level === "parcel" && (!source || (source === "OFFICIAL" && !has("CS_EDIT_PARCEL")))) || rows.length === 0 || !!progress} onClick={runImport}>
                            {bi(`Import ${rows.length.toLocaleString("en-IN")} ${rows.length === 1 ? level : `${level}s`}${level === "parcel" && source ? ` as ${sourceName(source)}` : ""}`,
                                `${rows.length.toLocaleString("en-IN")} ${LEVEL_TE[level]} వరుసలు దిగుమతి${level === "parcel" && source ? ` (${sourceName(source)})` : ""}`)}
                        </Button>
                        {!has("CS_EDIT_GEOGRAPHY") && <Typography variant="caption" sx={{ ml: 1, color: INK.secondary }}>{tr("Your role cannot edit geography (CS_EDIT_GEOGRAPHY). Sign out and in again after a permission change.")}</Typography>}
                    </Box>
                </>
            )}
        </Stack>
    );
}

const SOURCE_LABEL: Record<string, string> = { UPLOADED: "Uploaded", DERIVED: "Built from villages" };
const LEVEL_TE: Record<string, string> = { district: "జిల్లా", mandal: "మండలం", village: "గ్రామం", parcel: "భూమి" };
/** Progress step names are kept in English (they also go into the import log); shown in the UI language. */
const stepLabel = (step: string) => bi(step, step
    .replace(/^Districts named in the file$/, "ఫైల్‌లోని జిల్లాలు").replace(/^Mandals named in the file$/, "ఫైల్‌లోని మండలాలు")
    .replace(/^Outlines: district (\d+) \/ (\d+)$/, "సరిహద్దులు: జిల్లా $1 / $2").replace(/^Outlines$/, "సరిహద్దులు")
    .replace(/^Parcels/, "భూములు").replace(/^Villages/, "గ్రామాలు").replace(/^Mandals/, "మండలాలు").replace(/^Districts/, "జిల్లాలు"));
export const fmtDate = (iso?: string | null) => (iso ? new Date(iso).toLocaleString("en-IN", { dateStyle: "medium", timeStyle: "short" }) : "");
const fmtArea = (ha?: number | null, level?: GeoLevel) =>
    ha == null ? "" : level === "village" ? `${ha.toLocaleString("en-IN")} ha` : `${(ha / 100).toLocaleString("en-IN", { maximumFractionDigits: 1 })} km²`;

function BoundaryChip({ node }: { node: Pick<GeoNode, "hasBoundary" | "boundarySource"> }) {
    if (!node.hasBoundary) return <Chip size="small" variant="outlined" label={tr("No boundary")} sx={{ color: INK.secondary }} />;
    const derived = node.boundarySource === "DERIVED";
    return <Chip size="small" variant="outlined" label={tr(SOURCE_LABEL[node.boundarySource ?? "UPLOADED"])}
        icon={<Box component="span" sx={{ width: 8, height: 8, borderRadius: "50%", bgcolor: derived ? STATUS.warning : STATUS.good, ml: "8px !important" }} />} />;
}

interface Path { district?: { id: string; name: string }; mandal?: { id: string; name: string }; village?: { id: string; name: string } }

/** Only the colour lives here; the name comes from the CS_GEOMETRY_STATUS dictionary. */
const GEOM_STATUS_COLOR: Record<string, string> = { VALID: STATUS.good, UNVERIFIED: STATUS.warning, INVALID: STATUS.critical, MISSING: STATUS.neutral };
const syNo = (p: ParcelNode) => `${p.surveyNumber}${p.subdivision ? `/${p.subdivision}` : ""}`;

function BrowsePanel({ reload }: { reload: number }) {
    const { label } = useApp();
    const { has } = useAuth();
    const [path, setPath] = useState<Path>({});
    const [selected, setSelected] = useState<string | null>(null);
    const [query, setQuery] = useState("");
    const [hits, setHits] = useState<GeoSearchHit[]>([]);
    const notify = useNotify();
    const ids = [path.district?.id, path.mandal?.id, path.village?.id] as const;
    const [bump, setBump] = useState(0);
    const browse = useLoad(() => GeoImportActions.browse(...ids).then(r => r.payload), [...ids, reload, bump]);
    const shapes = useLoad(() => GeoImportActions.map(...ids).then(r => r.payload), [...ids, reload, bump]);

    useEffect(() => {
        if (query.trim().length < 2) { setHits([]); return; }
        const t = setTimeout(() => GeoImportActions.search(query).then(r => setHits(r.payload)).catch(notify.error), 250);
        return () => clearTimeout(t);
    }, [query, notify.error]);

    // Open the officer's own area: with a single district (and then a single mandal) in scope, go straight into it.
    const autoOpened = useRef(false);
    useEffect(() => {
        const d = browse.data;
        if (!d || autoOpened.current || has("CS_EDIT_GEOGRAPHY")) return;
        if (!path.district && !d.parent && d.children.length === 1) setPath({ district: { id: d.children[0].id, name: d.children[0].name } });
        else if (path.district && !path.mandal && d.parent?.level === "district" && d.children.length === 1) {
            setPath({ ...path, mandal: { id: d.children[0].id, name: d.children[0].name } });
            autoOpened.current = true;
        } else if (path.district) autoOpened.current = true;
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [browse.data]);
    const parent = browse.data?.parent ?? null;
    const children = browse.data?.children ?? [];
    const parcels = browse.data?.parcels ?? [];
    const level: GeoLevel = path.mandal ? "village" : path.district ? "mandal" : "district";
    const atVillage = !!path.village;
    const childLabel = { district: "Districts", mandal: "Mandals", village: "Villages" }[level];

    const open = (n: { level: GeoLevel; id: string; name: string }) => {
        if (n.level === "district") { setPath({ district: { id: n.id, name: n.name } }); setSelected(null); }
        else if (n.level === "mandal") { setPath({ ...path, mandal: { id: n.id, name: n.name } }); setSelected(null); }
        else { setPath({ ...path, village: { id: n.id, name: n.name } }); setSelected(null); }
    };
    const goHit = (h: GeoSearchHit | null) => {
        if (!h) return;
        const dName = h.level === "district" ? h.name : h.path.split(" › ")[0];
        if (h.level === "district") { setPath({ district: { id: h.id, name: h.name } }); setSelected(null); }
        else if (h.level === "mandal") { setPath({ district: { id: h.districtId!, name: dName }, mandal: { id: h.id, name: h.name } }); setSelected(null); }
        else { setPath({ district: { id: h.districtId!, name: dName }, mandal: { id: h.mandalId!, name: h.path.split(" › ")[1] }, village: { id: h.id, name: h.name } }); setSelected(null); }
        setQuery("");
    };
    const onPick = (kind: string, id: string) => {
        if (atVillage) { if (kind === "parcel") setSelected(id); return; }
        const n = children.find(c => c.id === id);
        if (n && kind === level) open(n);
    };
    const selectedParcel = parcels.find(c => c.id === selected) ?? null;
    const [building, setBuilding] = useState<{ done: number; total: number } | null>(null);
    const missingOutlines = level === "district" && !path.district ? children.filter(c => !c.hasBoundary && (c.villagesWithBoundary ?? 0) > 0).length : 0;
    const buildMissing = async () => {
        const codes = children.filter(c => !c.hasBoundary && (c.villagesWithBoundary ?? 0) > 0 && c.code).map(c => c.code!);
        setBuilding({ done: 0, total: codes.length });
        try {
            const r = await rebuildOutlines(codes, (done, total) => setBuilding({ done, total }));
            notify.success(bi(`Built ${r.mandals} mandal and ${r.districts} district outlines`, `${r.mandals} మండల, ${r.districts} జిల్లా సరిహద్దులు నిర్మించబడ్డాయి`));
        } catch (e) { notify.error(e); } finally { setBuilding(null); setBump(x => x + 1); }
    };

    const totals = {
        mandals: level === "district" ? children.reduce((s, c) => s + (c.mandals ?? 0), 0) : children.length,
        villages: level === "village" ? children.length : children.reduce((s, c) => s + (c.villages ?? 0), 0),
        withBoundary: level === "village" ? children.filter(c => c.hasBoundary).length : children.reduce((s, c) => s + (c.villagesWithBoundary ?? 0), 0),
    };

    const cols: GridColDef<GeoNode>[] = [
        { field: "name", headerName: tr(childLabel.slice(0, -1)), flex: 1, minWidth: 140 },
        { field: "nameTe", headerName: "తెలుగు", width: 130 },
        { field: "code", headerName: tr("Code"), width: 90 },
        ...(level === "district" ? [{ field: "mandals", headerName: tr("Mandals"), width: 85, type: "number" } as GridColDef<GeoNode>] : []),
        ...(level !== "village" ? [
            { field: "villages", headerName: tr("Villages"), width: 85, type: "number" } as GridColDef<GeoNode>,
            { field: "villagesWithBoundary", headerName: tr("Villages drawn"), width: 115, type: "number" } as GridColDef<GeoNode>,
        ] : []),
        { field: "parcels", headerName: tr("Parcels"), width: 80, type: "number" },
        { field: "areaHa", headerName: tr("Area"), width: 105, type: "number", valueFormatter: p => fmtArea(p.value as number | null, level) },
        { field: "boundarySource", headerName: tr("Boundary"), width: 175, sortable: false, renderCell: p => <BoundaryChip node={p.row} /> },
        { field: "updatedAt", headerName: tr("Last updated"), width: 165, valueGetter: p => fmtDate(p.row.updatedAt ?? p.row.createdAt) },
    ];

    const parcelCols: GridColDef<ParcelNode>[] = [
        { field: "surveyNumber", headerName: tr("Sy.No"), width: 100, valueGetter: p => syNo(p.row) },
        { field: "areaHa", headerName: tr("Area on map (ha)"), width: 135, type: "number" },
        { field: "recordedAreaHa", headerName: tr("Record area (ha)"), width: 135, type: "number" },
        {
            field: "diff", headerName: tr("Difference"), width: 100, type: "number", sortable: true,
            valueGetter: p => (p.row.areaHa && p.row.recordedAreaHa ? Math.round((100 * (p.row.areaHa - p.row.recordedAreaHa)) / p.row.recordedAreaHa) : null),
            valueFormatter: p => (p.value == null ? "" : `${p.value > 0 ? "+" : ""}${p.value}%`),
        },
        { field: "sourceCode", headerName: tr("Source"), width: 170, valueGetter: p => label("CS_PARCEL_SOURCE", p.value) },
        {
            field: "geometryStatus", headerName: tr("Boundary"), width: 150, renderCell: p => {
                const color = GEOM_STATUS_COLOR[p.value] ?? STATUS.neutral;
                return <Chip size="small" variant="outlined" label={label("CS_GEOMETRY_STATUS", p.value)} icon={<Box component="span" sx={{ width: 8, height: 8, borderRadius: "50%", bgcolor: color, ml: "8px !important" }} />} />;
            },
        },
        { field: "insideVillage", headerName: tr("In village?"), width: 100, valueGetter: p => (p.value == null ? "" : p.value ? "Yes" : "No: check") },
        { field: "sourceReference", headerName: tr("Source reference"), flex: 1, minWidth: 160 },
    ];

    return (
        <Stack spacing={1.5} sx={{ p: 2 }}>
            <Stack direction={{ xs: "column", md: "row" }} spacing={2} sx={{ alignItems: { md: "center" } }}>
                <Breadcrumbs sx={{ flex: 1 }}>
                    <Link component="button" underline="hover" onClick={() => { setPath({}); setSelected(null); }}
                        sx={{ fontWeight: path.district ? 400 : 600, color: path.district ? undefined : INK.primary }}>{bi("Telangana", "తెలంగాణ")}</Link>
                    {path.district && (
                        <Link component="button" underline="hover" onClick={() => { setPath({ district: path.district }); setSelected(null); }}
                            sx={{ fontWeight: path.mandal ? 400 : 600, color: path.mandal ? undefined : INK.primary }}>{path.district.name}</Link>
                    )}
                    {path.mandal && (atVillage
                        ? <Link component="button" underline="hover" onClick={() => { setPath({ district: path.district, mandal: path.mandal }); setSelected(null); }}>{path.mandal.name}</Link>
                        : <Typography sx={{ fontWeight: 600, color: INK.primary }}>{path.mandal.name}</Typography>)}
                    {path.village && <Typography sx={{ fontWeight: 600, color: INK.primary }}>{path.village.name}</Typography>}
                </Breadcrumbs>
                <Autocomplete
                    size="small" sx={{ width: { xs: "100%", md: 360 } }} options={hits} filterOptions={x => x}
                    inputValue={query} onInputChange={(_, v, reason) => reason !== "reset" && setQuery(v)} value={null} onChange={(_, h) => goHit(h)}
                    getOptionLabel={h => h.name} isOptionEqualToValue={(a, b) => a.id === b.id} noOptionsText={query.length < 2 ? bi("Type 2 or more letters", "2 లేదా ఎక్కువ అక్షరాలు టైప్ చేయండి") : bi("No match", "ఏదీ సరిపోలలేదు")}
                    renderOption={(props, h) => (
                        <li {...props} key={h.id}>
                            <Box>
                                <Typography variant="body2">{h.name}{h.nameTe ? ` · ${h.nameTe}` : ""} <Typography component="span" variant="caption" sx={{ color: INK.secondary }}>({h.code})</Typography></Typography>
                                <Typography variant="caption" sx={{ color: INK.secondary }}>{tr(KIND_LABEL[h.level] ?? h.level)} · {h.path}</Typography>
                            </Box>
                        </li>
                    )}
                    renderInput={params => <TextField {...params} label={tr("Find a district, mandal or village (name or code)")} />}
                />
            </Stack>

            {parent ? (
                <Paper variant="outlined" sx={{ p: 1.5 }}>
                    <Stack direction="row" spacing={3} sx={{ flexWrap: "wrap", rowGap: 1, alignItems: "center" }}>
                        <Box sx={{ minWidth: 200 }}>
                            <Typography variant="caption" sx={{ color: INK.secondary }}>{tr(KIND_LABEL[parent.level])} · {bi("code", "కోడ్")} {parent.code ?? "-"}</Typography>
                            <Typography variant="h6" sx={{ lineHeight: 1.2 }}>{parent.name}{parent.nameTe ? <Typography component="span" sx={{ ml: 1, color: INK.secondary }}>{parent.nameTe}</Typography> : null}</Typography>
                        </Box>
                        {parent.level === "district" && <Stat label={tr("Mandals")} value={parent.mandals ?? 0} />}
                        {parent.level !== "village" && <Stat label={tr("Villages")} value={parent.villages ?? 0} />}
                        {parent.level !== "village" && <Stat label={tr("Villages drawn")} value={parent.villagesWithBoundary ?? 0} />}
                        <Stat label={tr("Land parcels")} value={parent.parcels ?? 0} />
                        {parent.level === "village" && <Stat label={tr("Parcel area")} value={`${parcels.reduce((a, p) => a + (p.areaHa ?? 0), 0).toLocaleString("en-IN", { maximumFractionDigits: 1 })} ha`} />}
                        <Stat label={tr("Area")} value={fmtArea(parent.areaHa, parent.level) || "-"} />
                        <Box><BoundaryChip node={parent} /><Typography variant="caption" sx={{ display: "block", color: INK.secondary, mt: 0.5 }}>{bi("Updated", "నవీకరణ")} {fmtDate(parent.updatedAt ?? parent.createdAt)}</Typography></Box>
                    </Stack>
                </Paper>
            ) : (
                <Stack direction="row" spacing={3} sx={{ flexWrap: "wrap", rowGap: 1, alignItems: "center" }}>
                    <Stat label={tr("Districts")} value={children.length} />
                    <Stat label={tr("Mandals")} value={totals.mandals} />
                    <Stat label={tr("Villages")} value={totals.villages} />
                    <Stat label={tr("Villages drawn")} value={totals.withBoundary} />
                    {has("CS_EDIT_GEOGRAPHY") && missingOutlines > 0 && (
                        <Box>
                            <Button variant="outlined" size="small" disabled={!!building} onClick={buildMissing}>
                                {building ? bi(`Building outlines: district ${building.done} / ${building.total}`, `సరిహద్దులు నిర్మిస్తోంది: జిల్లా ${building.done} / ${building.total}`)
                                    : bi(`Build ${missingOutlines} missing outline${missingOutlines === 1 ? "" : "s"} from villages`, `లేని ${missingOutlines} సరిహద్దులను గ్రామాల నుండి నిర్మించు`)}
                            </Button>
                            <Typography variant="caption" sx={{ display: "block", color: INK.secondary }}>{tr("Districts without an outline, built from their villages. Uploaded outlines are not touched.")}</Typography>
                        </Box>
                    )}
                </Stack>
            )}

            {atVillage ? (
                parcels.length === 0 && !browse.loading
                    ? <Alert severity="info">{tr("No land parcels in this village yet. Import them under Import → 4. Land parcels.")}</Alert>
                    : (
                        <Box sx={{ display: "grid", gridTemplateColumns: { xs: "1fr", lg: "3fr 2fr" }, gap: 2 }}>
                            <Box>
                                <Typography variant="body2" sx={{ color: INK.secondary, mb: 0.5 }}>{bi(`Land parcels (${parcels.length}): click a row or a parcel on the map`, `భూములు (${parcels.length}): వరుసపై లేదా పటంలోని భూమిపై క్లిక్ చేయండి`)}</Typography>
                                <DataGrid rows={parcels} columns={parcelCols} loading={browse.loading} density="compact" sx={{ height: 460 }}
                                    pageSizeOptions={[25, 50, 100]} initialState={{ pagination: { paginationModel: { pageSize: 50 } } }}
                                    onRowClick={p => setSelected(p.row.id)} rowSelectionModel={selected ? [selected] : []} />
                            </Box>
                            <Box>
                                <Typography variant="body2" sx={{ color: INK.secondary, mb: 0.5 }}>
                                    {selectedParcel
                                        ? bi(`Sy.No ${syNo(selectedParcel)}: ${selectedParcel.areaHa ?? "-"} ha on the map${selectedParcel.recordedAreaHa ? `, ${selectedParcel.recordedAreaHa} ha in the land record` : ""}`,
                                            `సర్వే నం. ${syNo(selectedParcel)}: పటంలో ${selectedParcel.areaHa ?? "-"} హె.${selectedParcel.recordedAreaHa ? `, భూ రికార్డులో ${selectedParcel.recordedAreaHa} హె.` : ""}`) + ` · ${label("CS_PARCEL_SOURCE", selectedParcel.sourceCode)}`
                                        : bi("Village outline and its parcels. Hover for the survey number.", "గ్రామ సరిహద్దు మరియు దాని భూములు. సర్వే నంబర్ కోసం మౌస్ ఉంచండి.")}
                                </Typography>
                                <GeoMap fc={shapes.data} height={460} selectedId={selected} onPick={onPick} />
                            </Box>
                        </Box>
                    )
            ) : children.length === 0 && !browse.loading
                ? <Alert severity="info">{level === "district" ? bi("Nothing loaded yet. Use the Import tab.", "ఇంకా ఏమీ లోడ్ కాలేదు. దిగుమతి ట్యాబ్ వాడండి.") : bi(`No ${childLabel.toLowerCase()} loaded here yet.`, `ఇక్కడ ఇంకా ${tr(childLabel)} లోడ్ కాలేదు.`)}</Alert>
                : (
                    <Box sx={{ display: "grid", gridTemplateColumns: { xs: "1fr", lg: "3fr 2fr" }, gap: 2 }}>
                        <Box>
                            <Typography variant="body2" sx={{ color: INK.secondary, mb: 0.5 }}>
                                {tr(childLabel)} ({children.length}): {bi(`click a row or a shape on the map to open it${level === "village" ? " and see its land parcels" : ""}`, `తెరవడానికి వరుసపై లేదా పటంలోని ఆకారంపై క్లిక్ చేయండి${level === "village" ? " (దాని భూములు కనిపిస్తాయి)" : ""}`)}
                            </Typography>
                            <DataGrid rows={children} columns={cols} loading={browse.loading} density="compact" sx={{ height: 460 }}
                                pageSizeOptions={[25, 50, 100]} initialState={{ pagination: { paginationModel: { pageSize: 50 } } }}
                                onRowClick={p => open(p.row)} />
                        </Box>
                        <Box>
                            <Typography variant="body2" sx={{ color: INK.secondary, mb: 0.5 }}>{tr("Hover for names, click to open")}</Typography>
                            <GeoMap fc={shapes.data} height={460} onPick={onPick} />
                        </Box>
                    </Box>
                )}
        </Stack>
    );
}

function HistoryPanel({ reload }: { reload: number }) {
    const history = useLoad(() => GeoImportActions.history().then(r => r.payload), [reload]);
    const [open, setOpen] = useState<GeoFileImport | null>(null);
    const rows = (history.data ?? []).map((h, i) => ({ ...h, id: i }));
    const cols: GridColDef<GeoFileImport & { id: number }>[] = [
        { field: "occurredAt", headerName: tr("When"), width: 170, valueGetter: p => fmtDate(p.value) },
        { field: "fullName", headerName: tr("By"), width: 160, valueGetter: p => p.value ?? p.row.username ?? "" },
        { field: "level", headerName: tr("Level"), width: 90, valueGetter: p => (p.value ? p.value[0].toUpperCase() + p.value.slice(1) : "") },
        { field: "fileName", headerName: tr("File"), flex: 1, minWidth: 200 },
        { field: "format", headerName: tr("Format"), width: 85 },
        { field: "rowsRead", headerName: tr("Rows read"), width: 95, type: "number" },
        { field: "imported", headerName: tr("Imported"), width: 90, type: "number" },
        { field: "skipped", headerName: tr("Skipped"), width: 85, type: "number" },
        { field: "withBoundary", headerName: tr("With boundary"), width: 115, type: "number" },
        {
            field: "outcome", headerName: tr("Result"), width: 110, renderCell: p => {
                const ok = p.value.startsWith("OK");
                return <Chip size="small" variant="outlined" label={ok ? (p.row.skipped ? bi("Partial", "పాక్షికం") : tr("Done")) : bi("Failed", "విఫలం")}
                    icon={<Box component="span" sx={{ width: 8, height: 8, borderRadius: "50%", bgcolor: !ok ? STATUS.critical : p.row.skipped ? STATUS.warning : STATUS.good, ml: "8px !important" }} />} />;
            },
        },
    ];
    return (
        <Stack spacing={1.5} sx={{ p: 2 }}>
            <Typography variant="body2" sx={{ color: INK.secondary }}>{tr("Every file imported from this screen, newest first. Click a row for the full result and the rows that were skipped.")}</Typography>
            {rows.length === 0 && !history.loading
                ? <Alert severity="info">{tr("No files imported from this screen yet.")}</Alert>
                : <DataGrid rows={rows} columns={cols} loading={history.loading} density="compact" sx={{ height: 480 }}
                    pageSizeOptions={[25, 50]} initialState={{ pagination: { paginationModel: { pageSize: 25 } } }} onRowClick={p => setOpen(p.row)} />}
            {open && (
                <Dialog open onClose={() => setOpen(null)} fullWidth maxWidth="md">
                    <DialogTitle>{open.fileName}</DialogTitle>
                    <DialogContent>
                        <Typography variant="body2" sx={{ color: INK.secondary, mb: 1 }}>
                            {fmtDate(open.occurredAt)} · {open.fullName ?? open.username} · {bi(`${open.level} file`, `${LEVEL_TE[open.level as Level] ?? open.level} ఫైల్`)} · {open.format}
                        </Typography>
                        <Stack direction="row" spacing={3} sx={{ mb: 2 }}>
                            <Stat label={tr("Rows read")} value={open.rowsRead} />
                            <Stat label={tr("Imported")} value={open.imported} tone={STATUS.good} />
                            <Stat label={tr("Skipped")} value={open.skipped} tone={open.skipped ? STATUS.warning : undefined} />
                            <Stat label={tr("With boundary")} value={open.withBoundary} />
                        </Stack>
                        <Alert severity={open.outcome.startsWith("OK") ? "success" : "error"} sx={{ mb: 2 }}>{open.outcome.replace(/^(OK|FAILED): /, "")}</Alert>
                        <Typography variant="subtitle2">{bi("Problems found in the file", "ఫైల్‌లో కనిపించిన సమస్యలు")} ({open.problems.length})</Typography>
                        {open.problems.length === 0
                            ? <Typography variant="body2" sx={{ color: INK.secondary }}>{tr("None.")}</Typography>
                            : <List dense>{open.problems.map((p, i) => <ListItem key={i} disableGutters><ListItemText primary={p} /></ListItem>)}</List>}
                    </DialogContent>
                    <DialogActions><Button onClick={() => setOpen(null)}>{tr("Close")}</Button></DialogActions>
                </Dialog>
            )}
        </Stack>
    );
}

export function GeographyTile() {
    const { has } = useAuth();
    const canImport = has("CS_EDIT_GEOGRAPHY");
    const [tab, setTab] = useState(0);
    const [reload, setReload] = useState(0);
    return (
        <Box sx={{ width: "100%", overflow: "auto" }}>
            <Tabs value={tab} onChange={(_, v) => setTab(v)} sx={{ px: 2, borderBottom: `1px solid ${INK.grid}` }}>
                <Tab label={tr("Browse")} />
                {canImport && <Tab label={tr("Import")} />}
                {canImport && <Tab label={tr("Import history")} />}
            </Tabs>
            {tab === 0 && <BrowsePanel reload={reload} />}
            {tab === 1 && canImport && <ImportPanel onImported={() => setReload(x => x + 1)} />}
            {tab === 2 && canImport && <HistoryPanel reload={reload} />}
        </Box>
    );
}
