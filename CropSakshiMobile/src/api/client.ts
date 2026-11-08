import AsyncStorage from '@react-native-async-storage/async-storage';
import { DEFAULT_API_URL } from '../config';

const KEY_URL = '@cropsakshi/api-url';
const KEY_SESSION = '@cropsakshi/session-v1';

export type UserInfo = {
  userRoleId: string; username: string; fullName: string; fullNameTe?: string; groupCode: string; farmerId?: string;
  language: string; permissions: string[]; sessionToken: string; refreshToken: string;
};

export class ApiError extends Error {
  constructor(message: string, public status: number, public code?: string) { super(message); }
  get isNetwork() { return this.status === 0; }
}

let baseUrl = DEFAULT_API_URL;
let session: UserInfo | null = null;
let onLost: () => void = () => undefined;

export const api = {
  async restore(): Promise<UserInfo | null> {
    baseUrl = (await AsyncStorage.getItem(KEY_URL)) || DEFAULT_API_URL;
    const raw = await AsyncStorage.getItem(KEY_SESSION);
    session = raw ? (JSON.parse(raw) as UserInfo) : null;
    return session;
  },
  getBaseUrl: () => baseUrl,
  async setBaseUrl(url: string) {
    baseUrl = url.endsWith('/') ? url : `${url}/`;
    await AsyncStorage.setItem(KEY_URL, baseUrl);
  },
  async setSession(s: UserInfo | null) {
    session = s;
    if (s) await AsyncStorage.setItem(KEY_SESSION, JSON.stringify(s)); else await AsyncStorage.removeItem(KEY_SESSION);
  },
  onSessionLost(fn: () => void) { onLost = fn; },
  current: () => session,
};

async function raw<T>(path: string, body: unknown, token?: string): Promise<T> {
  let res: Response;
  try {
    const controller = new AbortController();
    const timer = setTimeout(() => controller.abort(), 15000);
    res = await fetch(baseUrl + path, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', ...(token ? { 'X-AUTH-TOKEN': token } : {}) },
      body: JSON.stringify(body),
      signal: controller.signal,
    });
    clearTimeout(timer);
  } catch {
    throw new ApiError('No connection', 0);
  }
  const text = await res.text();
  const data = text ? (() => { try { return JSON.parse(text); } catch { return text; } })() : null;
  if (!res.ok) {
    const msg = data && typeof data === 'object' && 'message' in data ? (data as { message: string }).message : String(data || res.status);
    throw new ApiError(msg, res.status, data && typeof data === 'object' ? (data as { code?: string }).code : undefined);
  }
  return data as T;
}

/** Authenticated POST of a full request body, with one transparent session refresh on 401. */
export async function postBody<T>(path: string, body: unknown): Promise<T> {
  try {
    return await raw<T>(path, body, session?.sessionToken);
  } catch (e) {
    if (e instanceof ApiError && e.status === 401 && session?.refreshToken) {
      let fresh: UserInfo;
      try {
        fresh = (await raw<{ payload: UserInfo }>('session/refresh', { payload: { refreshToken: session.refreshToken } })).payload;
      } catch {
        await api.setSession(null);
        onLost();
        throw e;
      }
      await api.setSession(fresh);
      return raw<T>(path, body, fresh.sessionToken);
    }
    throw e;
  }
}

/** SimpleRequest envelope: {payload}. */
export const post = <T>(path: string, payload: unknown) => postBody<T>(path, { payload });

export const publicPost = <T>(path: string, payload: unknown) => raw<T>(path, { payload });
