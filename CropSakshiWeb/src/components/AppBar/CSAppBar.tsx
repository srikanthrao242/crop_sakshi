import SatelliteAltIcon from "@mui/icons-material/SatelliteAlt";
import AssignmentIcon from "@mui/icons-material/Assignment";
import DashboardIcon from "@mui/icons-material/Dashboard";
import EditIcon from "@mui/icons-material/Edit";
import EditOffIcon from "@mui/icons-material/EditOff";
import GrassIcon from "@mui/icons-material/Grass";
import ListAltIcon from "@mui/icons-material/ListAlt";
import LogoutIcon from "@mui/icons-material/Logout";
import MapIcon from "@mui/icons-material/Map";
import PublicIcon from "@mui/icons-material/Public";
import GroupsIcon from "@mui/icons-material/Groups";
import EventIcon from "@mui/icons-material/Event";
import MenuIcon from "@mui/icons-material/Menu";
import WarningAmberIcon from "@mui/icons-material/WarningAmber";
import TranslateIcon from "@mui/icons-material/Translate";
import ManageAccountsIcon from "@mui/icons-material/ManageAccounts";
import SecurityIcon from "@mui/icons-material/Security";
import MenuBookIcon from "@mui/icons-material/MenuBook";
import HistoryIcon from "@mui/icons-material/History";
import MemoryIcon from "@mui/icons-material/Memory";
import InventoryIcon from "@mui/icons-material/Inventory2Outlined";
import QueryStatsIcon from "@mui/icons-material/QueryStats";
import LocalShippingIcon from "@mui/icons-material/LocalShippingOutlined";
import HealthAndSafetyIcon from "@mui/icons-material/HealthAndSafetyOutlined";
import { AppBar, Autocomplete, Box, createFilterOptions, Button, Divider, Drawer, IconButton, List, ListItemButton, ListItemIcon, ListItemText, ListSubheader, MenuItem, TextField, Toolbar, Tooltip, Typography, useMediaQuery, useTheme } from "@mui/material";
import React, { useState } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import { useApp } from "../../context/AppContext";
import { useAuth } from "../../context/AuthContext";
import { useLayout } from "../../context/LayoutContext";
import { StringKey } from "../../i18n/strings";
import { PAGES } from "../../pages/Layouts";
import { GeoUnit } from "../../api/Types";

/* Village picker: searchable, because an admin's scope is all 10,650 villages and a DAO's is hundreds — a plain select
 * renders every row and can't be typed into. Villages with survey numbers come first; at most 100 matches are shown. */
const ALL: GeoUnit = { id: "", name: "", isDemo: false };
const filterVillages = createFilterOptions<GeoUnit>({ limit: 100, stringify: v => `${v.name} ${v.nameTe ?? ""} ${v.lgdCode ?? ""}` });
function VillagePicker({ fullWidth, onPicked }: { fullWidth?: boolean; onPicked?: () => void }) {
    const app = useApp();
    const options = React.useMemo(() => [ALL, ...[...app.villages].sort((a, b) => Number((b.parcels ?? 0) > 0) - Number((a.parcels ?? 0) > 0))], [app.villages]);
    const value = options.find(v => v.id === (app.villageId ?? "")) ?? ALL;
    const name = (v: GeoUnit) => (v.id === "" ? app.t("allVillages") : `${app.lang === "te" && v.nameTe ? v.nameTe : v.name}${v.parcels ? ` · ${v.parcels}` : ""}`);
    return (
        <Autocomplete size="small" disableClearable options={options} value={value} fullWidth={fullWidth}
            filterOptions={(opts, st) => (st.inputValue && st.inputValue !== name(value) ? filterVillages(opts.filter(o => o.id), st) : opts.slice(0, 101))}
            getOptionLabel={name} isOptionEqualToValue={(a, b) => a.id === b.id}
            renderOption={(props, v) => <li {...props} key={v.id || "all"}>{v.id === "" ? <em>{name(v)}</em> : name(v)}</li>}
            onChange={(_, v) => { app.setVillageId(v.id || null); app.selectParcel(null); onPicked?.(); }}
            sx={fullWidth ? undefined : { minWidth: 240, bgcolor: "rgba(255,255,255,0.9)", borderRadius: 1 }}
            renderInput={params => <TextField {...params} variant={fullWidth ? "outlined" : "filled"} label={app.t("village")} placeholder={app.t("typeVillage")} />} />
    );
}

const ICON: Record<string, React.JSX.Element> = {
    dashboard: <DashboardIcon />, gisMap: <MapIcon />, parcels: <ListAltIcon />, verification: <AssignmentIcon />,
    stress: <WarningAmberIcon />, areaVsOfficial: <QueryStatsIcon />, insurance: <HealthAndSafetyIcon />, procurement: <LocalShippingIcon />,
    geography: <PublicIcon />, seasons: <EventIcon />, farmers: <GroupsIcon />, users: <ManageAccountsIcon />, roles: <SecurityIcon />,
    dictionaries: <MenuBookIcon />, audit: <HistoryIcon />, jobs: <SatelliteAltIcon />, cropRecords: <InventoryIcon />, models: <MemoryIcon />,
};
const DRAWER = 248;

export default function CSAppBar(props: React.PropsWithChildren) {
    const { user, logout, has } = useAuth();
    const app = useApp();
    const layout = useLayout();
    const nav = useNavigate();
    const loc = useLocation();
    const theme = useTheme();
    const mobile = useMediaQuery(theme.breakpoints.down("md"));
    const [open, setOpen] = useState(false);
    const visible = PAGES.filter(p => has(...p.permissions));
    const main = visible.filter(p => !p.path.startsWith("admin"));
    const admin = visible.filter(p => p.path.startsWith("admin"));

    const drawer = (
        <Box sx={{ width: DRAWER }}>
            <Toolbar />
            {mobile && (
                <Box sx={{ p: 1.5 }}>
                    <Typography variant="body2" sx={{ fontWeight: 600, mb: 1 }}>{user?.fullName}</Typography>
                    <VillagePicker fullWidth onPicked={() => setOpen(false)} />
                </Box>
            )}
            <List dense>
                {main.map(p => (
                    <ListItemButton key={p.path} selected={loc.pathname.endsWith(p.path)} onClick={() => { nav(`/${p.path}`); setOpen(false); }}>
                        <ListItemIcon>{ICON[p.nav]}</ListItemIcon><ListItemText primary={app.t(p.nav as StringKey)} />
                    </ListItemButton>
                ))}
            </List>
            {admin.length > 0 && <>
                <Divider />
                <List dense subheader={<ListSubheader>{app.t("administration")}</ListSubheader>}>
                    {admin.map(p => (
                        <ListItemButton key={p.path} selected={loc.pathname.endsWith(p.path)} onClick={() => { nav(`/${p.path}`); setOpen(false); }}>
                            <ListItemIcon>{ICON[p.nav]}</ListItemIcon><ListItemText primary={app.t(p.nav as StringKey)} />
                        </ListItemButton>
                    ))}
                </List>
            </>}
        </Box>
    );

    return (
        <Box sx={{ display: "flex", height: "100vh" }}>
            <AppBar position="fixed" sx={{ zIndex: t => t.zIndex.drawer + 1 }}>
                <Toolbar sx={{ gap: { xs: 1, sm: 1.5 }, px: { xs: 1, sm: 2 } }}>
                    {mobile && <IconButton color="inherit" edge="start" onClick={() => setOpen(true)} aria-label="menu"><MenuIcon /></IconButton>}
                    <GrassIcon sx={{ display: { xs: "none", sm: "block" } }} />
                    <Typography variant="h6" noWrap sx={{ mr: { xs: 0.5, sm: 2 }, display: { xs: "none", sm: "block" } }}>{app.t("appName")}</Typography>
                    <TextField select size="small" variant="filled" label={app.t("season")} value={app.season?.id ?? ""}
                        onChange={e => app.setSeasonId(e.target.value)} sx={{ minWidth: { xs: 0, sm: 170 }, flex: { xs: 1, sm: "none" }, bgcolor: "rgba(255,255,255,0.92)", borderRadius: 1 }}>
                        {app.seasons.map(s => <MenuItem key={s.id} value={s.id}>{app.lang === "te" && s.seasonNameTe ? s.seasonNameTe : s.seasonName} {s.agriYear}</MenuItem>)}
                    </TextField>
                    {!mobile && (
                        <VillagePicker />
                    )}
                    <Box sx={{ flex: { xs: 0, sm: 1 } }} />
                    <Tooltip title={app.lang === "en" ? "తెలుగులో చూడండి" : "View in English"}>
                        {mobile
                            ? <IconButton color="inherit" onClick={app.toggleLang} aria-label="language"><TranslateIcon /></IconButton>
                            : <Button color="inherit" startIcon={<TranslateIcon />} onClick={app.toggleLang}>{app.t("language")}</Button>}
                    </Tooltip>
                    {!mobile && (
                        <Tooltip title={layout.inEdit ? app.t("lockLayout") : app.t("editLayout")}>
                            <IconButton color="inherit" onClick={layout.toggleEdit}>{layout.inEdit ? <EditOffIcon /> : <EditIcon />}</IconButton>
                        </Tooltip>
                    )}
                    {!mobile && <Typography variant="body2" noWrap sx={{ maxWidth: 180 }}>{user?.fullName}</Typography>}
                    <Tooltip title={app.t("signOut")}><IconButton color="inherit" onClick={logout} aria-label="sign out"><LogoutIcon /></IconButton></Tooltip>
                </Toolbar>
            </AppBar>
            <Drawer variant={mobile ? "temporary" : "permanent"} open={mobile ? open : true} onClose={() => setOpen(false)}
                sx={{ width: mobile ? 0 : DRAWER, flexShrink: 0, "& .MuiDrawer-paper": { width: DRAWER, boxSizing: "border-box" } }}>
                {drawer}
            </Drawer>
            <Box component="main" sx={{ flexGrow: 1, minWidth: 0, display: "flex", flexDirection: "column", bgcolor: "#f3f4ef" }}>
                <Toolbar />
                {props.children}
            </Box>
        </Box>
    );
}
