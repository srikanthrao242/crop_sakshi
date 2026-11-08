import AsyncStorage from '@react-native-async-storage/async-storage';
import React, { createContext, PropsWithChildren, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import type { ScreenKey } from '../screens/ScreenContent';

const SESSION_KEY = '@water-measure/session-v1';

export type StoredSession = {
  accessToken: string;
  refreshToken?: string;
  expiresAt?: string;
  user: { id: string; name: string; role: string };
  society?: { id: string; name: string };
};

type SessionState = {
  isRestoring: boolean;
  session: StoredSession | null;
  activeScreen: ScreenKey;
  startSession: (session: StoredSession) => Promise<void>;
  endSession: () => Promise<void>;
  setActiveScreen: (screen: ScreenKey) => void;
};

type PersistedState = { session: StoredSession; activeScreen?: ScreenKey };

const SessionContext = createContext<SessionState | undefined>(undefined);

/**
 * Central session contract for the future authentication flow. The current UI
 * can restore its last workspace immediately; a login response can call
 * startSession() with its server-issued session without changing app screens.
 */
export function SessionProvider({ children }: PropsWithChildren) {
  const [isRestoring, setIsRestoring] = useState(true);
  const [session, setSession] = useState<StoredSession | null>(null);
  const [activeScreen, setActiveScreenState] = useState<ScreenKey>('home');

  useEffect(() => {
    AsyncStorage.getItem(SESSION_KEY)
      .then((raw) => {
        if (!raw) return;
        const saved = JSON.parse(raw) as PersistedState;
        setSession(saved.session);
        if (saved.activeScreen) setActiveScreenState(saved.activeScreen);
      })
      .catch(() => AsyncStorage.removeItem(SESSION_KEY))
      .finally(() => setIsRestoring(false));
  }, []);

  const persist = useCallback(async (nextSession: StoredSession | null, nextScreen: ScreenKey) => {
    if (!nextSession) {
      await AsyncStorage.removeItem(SESSION_KEY);
      return;
    }
    await AsyncStorage.setItem(SESSION_KEY, JSON.stringify({ session: nextSession, activeScreen: nextScreen }));
  }, []);

  const startSession = useCallback(async (nextSession: StoredSession) => {
    setSession(nextSession);
    setActiveScreenState('home');
    await persist(nextSession, 'home');
  }, [persist]);

  const endSession = useCallback(async () => {
    setSession(null);
    setActiveScreenState('home');
    await persist(null, 'home');
  }, [persist]);

  const setActiveScreen = useCallback((screen: ScreenKey) => {
    setActiveScreenState(screen);
    void persist(session, screen);
  }, [persist, session]);

  const value = useMemo(() => ({ isRestoring, session, activeScreen, startSession, endSession, setActiveScreen }), [activeScreen, endSession, isRestoring, session, setActiveScreen, startSession]);
  return <SessionContext.Provider value={value}>{children}</SessionContext.Provider>;
}

export function useSession() {
  const context = useContext(SessionContext);
  if (!context) throw new Error('useSession must be used inside SessionProvider.');
  return context;
}
