// Data-viz tokens (validated: scripts/validate_palette.js, light surface #fcfcfb).
// Series: first three categorical slots (all-pairs safe). Aqua is < 3:1, so bars always carry value labels.
export const SERIES = { farmer: "#2a78d6", model: "#eb6834", register: "#1baf7a" } as const;

// Status palette is reserved for state; always paired with a text label in legends/chips.
export const STATUS = { good: "#0ca30c", warning: "#fab219", critical: "#d03b3b", neutral: "#b4b2a9" } as const;

export const INK = { primary: "#0b0b0b", secondary: "#52514e", muted: "#8a8984", grid: "#e6e5e0", surface: "#fcfcfb" } as const;

/** Map/workflow grouping of register_status into four readable states. */
export type StatusGroup = "verified" | "awaiting" | "disputed" | "nodata";
export const statusGroup = (s?: string | null): StatusGroup => {
    switch (s) {
        case "RESOLVED": case "OFFICER_VERIFIED": case "FARMER_CONFIRMED": return "verified";
        case "AWAITING_FARMER": return "awaiting";
        case "DISPUTED": return "disputed";
        default: return "nodata";
    }
};
export const GROUP_COLOR: Record<StatusGroup, string> = {
    verified: STATUS.good, awaiting: STATUS.warning, disputed: STATUS.critical, nodata: STATUS.neutral,
};
export const GROUP_LABEL: Record<StatusGroup, { en: string; te: string }> = {
    verified: { en: "Verified", te: "ధృవీకరించబడింది" },
    awaiting: { en: "Awaiting farmer", te: "రైతు స్పందన కోసం" },
    disputed: { en: "Disputed", te: "వివాదం" },
    nodata: { en: "No / partial data", te: "సమాచారం లేదు" },
};
