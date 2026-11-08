declare global {
    interface Window {
        API_URL?: string;
        TENANT_ID?: string;
        RAZOR_PAY_API_KEY?: string;
    }
}

const { REACT_APP_LOCAL_URL, REACT_APP_TENANT_ID, REACT_APP_RAZOR_PAY_API_KEY } = process.env as {
    REACT_APP_LOCAL_URL?: string;
    REACT_APP_TENANT_ID?: string;
    REACT_APP_RAZOR_PAY_API_KEY?: string;
}

const LOCALHOST_FALLBACK_API_URL = "http://localhost:9000/";
const DEFAULT_TENANT_ID = "52bbd98e-e03b-40a6-ba1a-0d44ca0f0597";
const DEFAULT_WEB_API_PATH = "/api/";

const getWindowTenantId = () => {
    if (typeof window !== "undefined" && window.TENANT_ID) {
        return window.TENANT_ID;
    }

    return null;
};

const getWindowApiUrl = () => {
    if (typeof window !== "undefined" && window.API_URL) {
        return window.API_URL;
    }

    return null;
};

const getWindowRazorpayKey = () => {
    if (typeof window !== "undefined" && window.RAZOR_PAY_API_KEY) {
        return window.RAZOR_PAY_API_KEY;
    }

    return null;
};

export const getTenantId = () => {
    if (localStorage.getItem("tenantId")) {
        return localStorage.getItem("tenantId");
    } else if (getWindowTenantId()) {
        return getWindowTenantId();
    } else {
        return REACT_APP_TENANT_ID || DEFAULT_TENANT_ID;
    }
};

export const updateTenantId = (tenantId: string | null) => {
    if (tenantId) {
        localStorage.setItem("tenantId", tenantId);
        window.TENANT_ID = tenantId;
    }
};

const isPlaceholderValue = (value: string | null | undefined, placeholder: string) => value === placeholder;
const isPlaceholderApiUrl = (value: string | null | undefined) => isPlaceholderValue(value, "REACT_APP_LOCAL_URL");
const normalizeBaseUrl = (value: string): string => value.endsWith("/") ? value : `${value}/`;
const joinUrl = (base: string, partial: String): string => {
    const partialNormalized = String(partial).replace(/^\/+/, "");
    return `${normalizeBaseUrl(base)}${partialNormalized}`;
};
const getBrowserDefaultApiUrl = (): string | null => {
    if (typeof window === "undefined" || !window.location?.origin) {
        return null;
    }

    return normalizeBaseUrl(`${window.location.origin}${DEFAULT_WEB_API_PATH}`);
};

export const getApiBaseUrl = (): string => {
    const windowApiUrl = getWindowApiUrl();
    if (windowApiUrl && !isPlaceholderApiUrl(windowApiUrl)) {
        return normalizeBaseUrl(windowApiUrl);
    }

    if (REACT_APP_LOCAL_URL && !isPlaceholderApiUrl(REACT_APP_LOCAL_URL)) {
        return normalizeBaseUrl(REACT_APP_LOCAL_URL);
    }

    const browserDefaultApiUrl = getBrowserDefaultApiUrl();
    if (browserDefaultApiUrl) {
        return browserDefaultApiUrl;
    }

    return LOCALHOST_FALLBACK_API_URL;
};

export const getRazorpayKey = (): string => {
    const windowRazorpayKey = getWindowRazorpayKey();
    if (windowRazorpayKey && !isPlaceholderValue(windowRazorpayKey, "REACT_APP_RAZOR_PAY_API_KEY")) {
        return windowRazorpayKey;
    }

    if (REACT_APP_RAZOR_PAY_API_KEY && !isPlaceholderValue(REACT_APP_RAZOR_PAY_API_KEY, "REACT_APP_RAZOR_PAY_API_KEY")) {
        return REACT_APP_RAZOR_PAY_API_KEY;
    }

    return "";
};

export function url(partial: String) {
    return joinUrl(getApiBaseUrl(), partial);
}

export const Colors = {
    primaryColor: "rgba(109,140,164,0.64)",
    secondaryColor: "#578163",
    success: "#73b944",
    primaryText: "#445767",
    secondaryText: "#99b0b8",
    lightGray: "#eff2f3"

}

export const BreakPoints = { lg: 1200, md: 996, sm: 768, xs: 480, xxs: 0 };
