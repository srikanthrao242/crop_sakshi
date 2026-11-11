import { createTheme } from "@mui/material/styles";
import "@mui/x-data-grid/themeAugmentation";
import { gridLocale } from "./i18n/gridLocale";
import { Lang } from "./i18n/strings";

// Telugu glyphs need more size and line height than Latin text at the same point size to stay legible.
const FONT = "Roboto, 'Noto Sans Telugu', system-ui, sans-serif";
export const theme = createTheme({
    palette: {
        primary: { main: "#2e6b3a", light: "#e3eee0", dark: "#1f4d29", contrastText: "#ffffff" },
        secondary: { main: "#8a6d3b" },
        background: { default: "#f3f4ef", paper: "#fcfcfb" },
        text: { primary: "#0b0b0b", secondary: "#52514e" },
        divider: "#e6e5e0",
    },
    typography: {
        fontFamily: FONT,
        h6: { fontWeight: 600, letterSpacing: 0 },
        subtitle1: { fontWeight: 600 },
        subtitle2: { fontWeight: 600 },
        button: { textTransform: "none", fontWeight: 600, letterSpacing: 0.1 },
    },
    shape: { borderRadius: 8 },
    components: {
        MuiCssBaseline: { styleOverrides: { body: { WebkitFontSmoothing: "antialiased" } } },
        MuiAppBar: { styleOverrides: { root: { backgroundColor: "#2e6b3a", color: "#fff", boxShadow: "0 1px 0 rgba(0,0,0,0.15)" } } },
        MuiButton: { defaultProps: { disableElevation: true }, styleOverrides: { root: { borderRadius: 8 } } },
        MuiChip: { styleOverrides: { root: { fontWeight: 500 } } },
        MuiPaper: { styleOverrides: { outlined: { borderColor: "#e6e5e0" } } },
        MuiTooltip: { styleOverrides: { tooltip: { fontSize: 12.5, lineHeight: 1.5 } } },
        MuiListItemButton: {
            styleOverrides: {
                root: {
                    borderRadius: 8, margin: "1px 8px",
                    "&.Mui-selected": { backgroundColor: "#e3eee0", color: "#1f4d29", "& .MuiListItemIcon-root": { color: "#2e6b3a" } },
                    "&.Mui-selected:hover": { backgroundColor: "#d6e7d2" },
                },
            },
        },
        MuiListItemIcon: { styleOverrides: { root: { minWidth: 36, color: "#52514e" } } },
        MuiDataGrid: {
            styleOverrides: {
                root: { border: 0, "--DataGrid-rowBorderColor": "#efeee9" },
                columnHeaders: { backgroundColor: "#f7f7f3", borderBottom: "1px solid #e6e5e0" },
                columnHeaderTitle: { fontWeight: 600, color: "#3b3a37" },
                row: { "&:hover": { backgroundColor: "#f3f6f0" } },
            },
        },
        MuiListSubheader: { styleOverrides: { root: { fontSize: 11.5, fontWeight: 700, letterSpacing: 0.6, textTransform: "uppercase", lineHeight: "36px", background: "transparent" } } },
    },
});

/** Same theme with the language applied: bigger base size for Telugu, and the data grid's own labels translated. */
export const themeFor = (lang: Lang) => createTheme(theme, {
    typography: lang === "te" ? { fontSize: 15, body1: { lineHeight: 1.7 }, body2: { lineHeight: 1.65 }, caption: { lineHeight: 1.6 } } : {},
    components: { MuiDataGrid: { defaultProps: { localeText: gridLocale(lang) } } },
});

