import axios, { AxiosError, AxiosInstance, InternalAxiosRequestConfig } from "axios";
import { API_BASE } from "../config/Global";
import { ApiError, UserPermissionInfo } from "./Types";

// Envelope helpers (same shapes as water_measure / the Scala SimpleRequest & PaginatedRequest).
export const Payload = <A,>(payload: A) => ({ payload });
export const Paginated = <A,>(payload: A, limit: number, offset: number, sort?: { field: string; direction: "asc" | "desc" }[]) =>
    ({ payload, limit, offset, sort: sort ? { sorts: sort } : null });
export const PaginatedFiltered = <A, B>(payload: A, filter: B, limit: number, offset: number) =>
    ({ payload, filter, limit, offset, sort: null });

const STORAGE_KEY = "cropsakshi.session";

export function storeSession(info: UserPermissionInfo | null) {
    try {
        if (info) localStorage.setItem(STORAGE_KEY, JSON.stringify(info)); else localStorage.removeItem(STORAGE_KEY);
    } catch { /* storage unavailable: session stays in memory only */ }
    memorySession = info;
}

let memorySession: UserPermissionInfo | null = null;
export function loadSession(): UserPermissionInfo | null {
    if (memorySession) return memorySession;
    try {
        const raw = localStorage.getItem(STORAGE_KEY);
        memorySession = raw ? JSON.parse(raw) : null;
    } catch { memorySession = null; }
    return memorySession;
}

export const axiosPublic: AxiosInstance = axios.create({ baseURL: API_BASE, headers: { "Content-Type": "application/json" } });
export const api: AxiosInstance = axios.create({ baseURL: API_BASE, headers: { "Content-Type": "application/json" } });

let onSessionLost: () => void = () => undefined;
export const setSessionLostHandler = (fn: () => void) => { onSessionLost = fn; };

api.interceptors.request.use((req: InternalAxiosRequestConfig) => {
    const s = loadSession();
    if (s) req.headers.set("X-AUTH-TOKEN", s.sessionToken);
    return req;
});

// Single-flight refresh on 401, then retry once.
let refreshing: Promise<UserPermissionInfo> | null = null;
api.interceptors.response.use(undefined, async (error: AxiosError) => {
    const original = error.config as (InternalAxiosRequestConfig & { _retried?: boolean }) | undefined;
    const session = loadSession();
    if (error.response?.status === 401 && original && !original._retried && session?.refreshToken) {
        original._retried = true;
        try {
            refreshing = refreshing ?? axiosPublic.post("session/refresh", Payload({ refreshToken: session.refreshToken }))
                .then(r => r.data.payload as UserPermissionInfo);
            const fresh = await refreshing;
            storeSession(fresh);
            original.headers.set("X-AUTH-TOKEN", fresh.sessionToken);
            return api(original);
        } catch {
            storeSession(null);
            onSessionLost();
        } finally {
            refreshing = null;
        }
    }
    return Promise.reject(error);
});

export function errorMessage(e: unknown): string {
    const ax = e as AxiosError<ApiError | string>;
    const data = ax?.response?.data;
    if (data && typeof data === "object" && "message" in data) return data.message;
    if (typeof data === "string" && data.length < 300) return data;
    return ax?.message || "Something went wrong";
}

export const post = async <T,>(path: string, body: unknown): Promise<T> => (await api.post(path, body)).data as T;
