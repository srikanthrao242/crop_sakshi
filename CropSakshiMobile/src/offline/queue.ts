import AsyncStorage from '@react-native-async-storage/async-storage';
import { ApiError, post } from '../api/client';

/**
 * Offline-first submissions. Every item carries the idempotencyKey the server de-duplicates on,
 * so retrying after a dropped connection can never create a second booking or inspection.
 * Network failures stay queued; validation/permission failures (4xx) are kept with the error so the user can see them.
 */
export type QueueKind = 'booking' | 'farmerVerify' | 'inspect';
export type QueueItem = {
  key: string;
  kind: QueueKind;
  path: string;
  payload: Record<string, unknown>;
  label: string;
  createdAt: string;
  attempts: number;
  error?: string;
};

const KEY = '@cropsakshi/queue-v1';
const PATHS: Record<QueueKind, string> = { booking: 'booking/create', farmerVerify: 'verification/farmer', inspect: 'verification/inspect' };
let listeners: Array<(items: QueueItem[]) => void> = [];

export function newKey(prefix: string): string {
  const rnd = 'xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(/[xy]/g, c => {
    const r = (Math.random() * 16) | 0;
    return (c === 'x' ? r : (r & 0x3) | 0x8).toString(16);
  });
  return `${prefix}-${rnd}`;
}

async function load(): Promise<QueueItem[]> {
  try { return JSON.parse((await AsyncStorage.getItem(KEY)) || '[]') as QueueItem[]; } catch { return []; }
}
async function save(items: QueueItem[]) {
  await AsyncStorage.setItem(KEY, JSON.stringify(items));
  listeners.forEach(l => l(items));
}

export const queue = {
  list: load,
  subscribe(fn: (items: QueueItem[]) => void) {
    listeners.push(fn);
    void load().then(fn);
    return () => { listeners = listeners.filter(l => l !== fn); };
  },
  /** Try to send now; queue on network failure. Returns 'sent' | 'queued', throws on a server rejection. */
  async submit(kind: QueueKind, payload: Record<string, unknown>, label: string): Promise<'sent' | 'queued'> {
    const key = String(payload.idempotencyKey);
    const item: QueueItem = { key, kind, path: PATHS[kind], payload, label, createdAt: new Date().toISOString(), attempts: 0 };
    try {
      await post(item.path, payload);
      return 'sent';
    } catch (e) {
      if (e instanceof ApiError && e.isNetwork) {
        await save([...(await load()), item]);
        return 'queued';
      }
      throw e;
    }
  },
  async flush(): Promise<{ sent: number; failed: number; remaining: number }> {
    const items = await load();
    const keep: QueueItem[] = [];
    let sent = 0, failed = 0;
    for (const item of items) {
      if (item.error) { keep.push(item); continue; }
      try {
        await post(item.path, item.payload);
        sent++;
      } catch (e) {
        const network = e instanceof ApiError && e.isNetwork;
        if (!network) failed++;
        keep.push({ ...item, attempts: item.attempts + 1, error: network ? undefined : (e as Error).message });
      }
    }
    await save(keep);
    return { sent, failed, remaining: keep.length };
  },
  async discard(key: string) { await save((await load()).filter(i => i.key !== key)); },
};

/** Small read-through cache so lists still open with no signal in the field. */
export const cache = {
  async get<T>(name: string): Promise<T | null> {
    try { const raw = await AsyncStorage.getItem(`@cropsakshi/cache/${name}`); return raw ? (JSON.parse(raw) as T) : null; } catch { return null; }
  },
  async set(name: string, value: unknown) { await AsyncStorage.setItem(`@cropsakshi/cache/${name}`, JSON.stringify(value)); },
  async clear() {
    const keys = (await AsyncStorage.getAllKeys()).filter(k => k.startsWith('@cropsakshi/cache/') || k === KEY);
    await AsyncStorage.multiRemove(keys);
  },
};

/** Fetch with fallback to the cached copy when offline. */
export async function cached<T>(name: string, fetcher: () => Promise<T>): Promise<{ data: T | null; offline: boolean }> {
  try {
    const data = await fetcher();
    await cache.set(name, data);
    return { data, offline: false };
  } catch (e) {
    if (e instanceof ApiError && e.isNetwork) return { data: await cache.get<T>(name), offline: true };
    throw e;
  }
}
