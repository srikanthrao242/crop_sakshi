import CheckCircleIcon from "@mui/icons-material/CheckCircle";
import ErrorIcon from "@mui/icons-material/Error";
import HelpIcon from "@mui/icons-material/Help";
import HourglassTopIcon from "@mui/icons-material/HourglassTop";
import ScienceIcon from "@mui/icons-material/Science";
import { Alert, Chip, Tooltip } from "@mui/material";
import { useApp } from "../../context/AppContext";
import { GROUP_COLOR, GROUP_LABEL, statusGroup } from "./viz";

const ICONS = { verified: <CheckCircleIcon />, awaiting: <HourglassTopIcon />, disputed: <ErrorIcon />, nodata: <HelpIcon /> };

/** Register status: icon + label + color (never color alone). */
export function RegisterStatusChip({ status }: { status?: string | null }) {
    const { lang } = useApp();
    const g = statusGroup(status);
    return (
        <Tooltip title={status ?? ""}>
            <Chip size="small" icon={ICONS[g]} label={GROUP_LABEL[g][lang]} variant="outlined"
                sx={{ borderColor: GROUP_COLOR[g], "& .MuiChip-icon": { color: GROUP_COLOR[g] } }} />
        </Tooltip>
    );
}

export function CropChip({ code }: { code?: string | null }) {
    const { label } = useApp();
    if (!code) return <span>—</span>;
    return <Chip size="small" label={label("CS_CROP", code)} />;
}

export function IllustrativeChip({ show }: { show?: boolean }) {
    const { t } = useApp();
    return show ? <Chip size="small" icon={<ScienceIcon />} label={t("illustrative")} color="warning" variant="outlined" /> : null;
}

export function DemoBanner({ show }: { show: boolean }) {
    const { t } = useApp();
    return show ? <Alert severity="warning" variant="outlined" sx={{ py: 0, mb: 1 }}>{t("demoData")}</Alert> : null;
}

export const pct = (v?: number | null) => (v == null ? "—" : `${Math.round(v * 100)}%`);
export const ha = (v?: number | null) => (v == null ? "—" : `${Number(v).toFixed(2)} ha`);
export const dt = (v?: string | null) => (v ? new Date(v).toLocaleDateString("en-IN", { day: "2-digit", month: "short", year: "numeric" }) : "—");
