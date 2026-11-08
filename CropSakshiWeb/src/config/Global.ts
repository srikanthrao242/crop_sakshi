declare global {
    interface Window { API_URL?: string; BASEMAP_URL?: string }
}

/** API base: runtime window.API_URL (nginx) > build-time env > dev proxy. */
export const API_BASE: string = window.API_URL || process.env.REACT_APP_API_URL || "/api/";

/** Raster basemap. OSM tiles are for development only; confirm tile terms/attribution before a pilot. */
export const BASEMAP_URL: string = window.BASEMAP_URL || process.env.REACT_APP_BASEMAP_URL || "https://tile.openstreetmap.org/{z}/{x}/{y}.png";
export const BASEMAP_ATTRIBUTION = "© OpenStreetMap contributors";

export const BreakPoints = { lg: 1200, md: 996, sm: 768, xs: 480, xxs: 0 };
