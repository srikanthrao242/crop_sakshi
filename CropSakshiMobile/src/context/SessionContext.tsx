import { serverText } from '../serverText';
import AsyncStorage from '@react-native-async-storage/async-storage';
import React, { createContext, PropsWithChildren, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import { api, UserInfo } from '../api/client';
import { Data, DictEntry, Season, Session } from '../api/endpoints';
import { Lang, StringKey, strings } from '../i18n';
import { cache, cached } from '../offline/queue';

/** Lightweight stack navigation (no navigation library, like water_measure mobile). */
export type Route =
  | { name: 'home' } | { name: 'sync' } | { name: 'profile' }
  | { name: 'parcel'; parcelId: string }
  | { name: 'booking'; parcelId: string; areaHa?: number }
  | { name: 'inspect'; taskId?: string; parcelId: string; predicted?: string; farmer?: string };

type Ctx = {
  isRestoring: boolean;
  user: UserInfo | null;
  isFarmer: boolean;
  lang: Lang;
  t: (k: StringKey) => string;
  toggleLang: () => void;
  season: Season | null;
  dict: Record<string, DictEntry[]>;
  label: (type: string, code?: string | null) => string;
  /** Village name in the UI language (Telugu from LGD when the server sent one). */
  vname: (r: { villageName: string; villageNameTe?: string | null }) => string;
  /** Server messages (errors, OTP notice) in the UI language; see serverText.ts. */
  srv: (msg?: string | null) => string;
  route: Route;
  navigate: (r: Route) => void;
  back: () => void;
  startSession: (u: UserInfo) => Promise<void>;
  endSession: () => Promise<void>;
};

const SessionContext = createContext<Ctx | undefined>(undefined);
const LANG_KEY = '@cropsakshi/lang';

export function SessionProvider({ children }: PropsWithChildren) {
  const [isRestoring, setRestoring] = useState(true);
  const [user, setUser] = useState<UserInfo | null>(null);
  const [lang, setLang] = useState<Lang>('te');
  const [season, setSeason] = useState<Season | null>(null);
  const [dict, setDict] = useState<Record<string, DictEntry[]>>({});
  const [stack, setStack] = useState<Route[]>([{ name: 'home' }]);

  useEffect(() => {
    api.onSessionLost(() => setUser(null));
    Promise.all([api.restore(), AsyncStorage.getItem(LANG_KEY)])
      .then(([u, l]) => { setUser(u); if (l === 'en' || l === 'te') setLang(l); else if (u?.language === 'en') setLang('en'); })
      .finally(() => setRestoring(false));
  }, []);

  useEffect(() => {
    if (!user) return;
    cached('seasons', () => Data.seasons().then(r => r.payload)).then(({ data }) => {
      const today = new Date().toISOString().slice(0, 10);
      const list = data ?? [];
      setSeason(list.find(s => s.startDate <= today && today <= s.endDate) ?? list[0] ?? null);
    }).catch(() => undefined);
    cached('dict', () => Data.dictionaries().then(r => r.payload)).then(({ data }) => setDict(data ?? {})).catch(() => undefined);
  }, [user]);

  const startSession = useCallback(async (u: UserInfo) => {
    await api.setSession(u);
    setStack([{ name: 'home' }]);
    setUser(u);
  }, []);

  const endSession = useCallback(async () => {
    Session.logout().catch(() => undefined);
    await api.setSession(null);
    await cache.clear();
    setUser(null);
    setStack([{ name: 'home' }]);
  }, []);

  const value = useMemo<Ctx>(() => ({
    isRestoring, user, lang,
    isFarmer: user?.groupCode === 'CS_FARMER',
    t: k => strings[lang][k],
    toggleLang: () => setLang(l => { const n: Lang = l === 'te' ? 'en' : 'te'; void AsyncStorage.setItem(LANG_KEY, n); return n; }),
    season, dict,
    label: (type, code) => {
      if (!code) return '—';
      const e = dict[type]?.find(x => x.code === code);
      return e ? (lang === 'te' && e.displayNameTe ? e.displayNameTe : e.displayName) : code;
    },
    vname: r => (lang === 'te' && r.villageNameTe ? r.villageNameTe : r.villageName),
    srv: msg => serverText(msg, lang),
    route: stack[stack.length - 1],
    navigate: r => setStack(s => (['home', 'sync', 'profile'].includes(r.name) ? [r] : [...s, r])),
    back: () => setStack(s => (s.length > 1 ? s.slice(0, -1) : s)),
    startSession, endSession,
  }), [isRestoring, user, lang, season, dict, stack, startSession, endSession]);

  return <SessionContext.Provider value={value}>{children}</SessionContext.Provider>;
}

export function useSession() {
  const c = useContext(SessionContext);
  if (!c) throw new Error('useSession must be used inside SessionProvider');
  return c;
}
