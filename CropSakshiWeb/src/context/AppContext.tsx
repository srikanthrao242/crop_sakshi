import React, { PropsWithChildren, useCallback, useContext, useEffect, useMemo, useState } from "react";
import { DictionaryActions, GeographyActions } from "../api/actions/Actions";
import { DictionaryEntry, GeoUnit, Season } from "../api/Types";
import { Lang, StringKey, strings } from "../i18n/strings";
import { setTrLang } from "../i18n/tr";
import { useAuth } from "./AuthContext";
import { useNotify } from "./NotifyContext";

const DICTIONARY_TYPES = ["CS_CROP", "CS_PREDICTION_STATUS", "CS_TASK_REASON", "CS_TASK_STATUS", "CS_ALERT_STATUS",
    "CS_IRRIGATION", "CS_EVIDENCE_SOURCE", "CS_VERIFICATION_DECISION", "CS_PERMISSION_GROUP", "CS_GEO_LEVEL", "CS_PARCEL_SOURCE", "CS_GEOMETRY_STATUS", "CS_JOB_TYPE", "CS_JOB_STATUS", "CS_TENURE", "CS_GENDER", "CS_LINK_SOURCE", "CS_SEASON_TYPE"];

interface IAppContext {
    lang: Lang;
    toggleLang: () => void;
    t: (key: StringKey) => string;
    /** Inline pair for one-off sentences that do not deserve a key: tx("English", "తెలుగు"). */
    tx: (en: string, te: string) => string;
    seasons: Season[];
    season: Season | null;
    setSeasonId: (id: string) => void;
    villages: GeoUnit[];
    villageId: string | null;
    setVillageId: (id: string | null) => void;
    selectedParcelId: string | null;
    selectParcel: (id: string | null) => void;
    dict: Record<string, DictionaryEntry[]>;
    label: (typeCode: string, code?: string | null) => string;
    /** Village name in the UI language: the row's own Telugu name, else the village list's (LGD), else English. */
    place: (villageId?: string | null, name?: string | null, nameTe?: string | null) => string;
    refreshKey: number;
    refresh: () => void;
    /** Re-read the season list (after a season is created, changed or booking opened/closed). */
    reloadSeasons: () => void;
}

const AppContext = React.createContext<IAppContext>(null as unknown as IAppContext);
export const useApp = () => useContext(AppContext);

const LANG_KEY = "cropsakshi.lang";
const VILLAGE_KEY = "cropsakshi.village";
const SEASON_KEY = "cropsakshi.season";

export function AppProvider(props: PropsWithChildren) {
    const { user } = useAuth();
    const notify = useNotify();
    const [lang, setLang] = useState<Lang>(() => {
        try { return (localStorage.getItem(LANG_KEY) as Lang) || "en"; } catch { return "en"; }
    });
    setTrLang(lang);
    const [seasons, setSeasons] = useState<Season[]>([]);
    // Remember the chosen season across reloads (per browser only); the season list still decides if it is valid.
    const [seasonId, setSeasonIdRaw] = useState<string | null>(() => {
        try { return localStorage.getItem(SEASON_KEY); } catch { return null; }
    });
    const setSeasonId = useCallback((id: string | null | ((p: string | null) => string | null)) => setSeasonIdRaw(prev => {
        const next = typeof id === "function" ? id(prev) : id;
        try { next ? localStorage.setItem(SEASON_KEY, next) : localStorage.removeItem(SEASON_KEY); } catch { /* ignore */ }
        return next;
    }), []);
    const [villages, setVillages] = useState<GeoUnit[]>([]);
    const [villageId, setVillageIdRaw] = useState<string | null>(() => {
        try { return localStorage.getItem(VILLAGE_KEY); } catch { return null; }
    });
    // Remember the village across reloads and page links (per browser only).
    const setVillageId = useCallback((id: string | null | ((p: string | null) => string | null)) => setVillageIdRaw(prev => {
        const next = typeof id === "function" ? id(prev) : id;
        try { next ? localStorage.setItem(VILLAGE_KEY, next) : localStorage.removeItem(VILLAGE_KEY); } catch { /* ignore */ }
        return next;
    }), []);
    const [selectedParcelId, selectParcel] = useState<string | null>(null);
    const [dict, setDict] = useState<Record<string, DictionaryEntry[]>>({});
    const [refreshKey, setRefreshKey] = useState(0);
    const [seasonsVersion, setSeasonsVersion] = useState(0);

    useEffect(() => {
        if (!user) return;
        Promise.all([GeographyActions.seasons(), GeographyActions.villages(), DictionaryActions.byCodes(DICTIONARY_TYPES)])
            .then(([s, v, d]) => {
                setSeasons(s.payload);
                // Default to the season whose window contains today, else the latest.
                const today = new Date().toISOString().slice(0, 10);
                // Seasons overlap (Kharif runs to 30 Nov, Rabi starts 1 Oct): of those in progress, prefer the one whose
                // booking is open, as the mobile app does.
                const inProgress = s.payload.filter(x => x.startDate <= today && today <= x.endDate);
                const current = inProgress.find(x => x.bookingOpen) ?? inProgress[0] ?? s.payload[0];
                // Keep the previous choice only if it is still valid for this user (it survives sign-out / sign-in as someone else).
                setSeasonId(prev => (prev && s.payload.some(x => x.id === prev) ? prev : current?.id ?? null));
                setVillages(v.payload);
                // Open on a village that has survey numbers: alphabetical first is usually an empty one.
                const firstWithParcels = v.payload.find(x => (x.parcels ?? 0) > 0) ?? v.payload[0];
                setVillageId(prev => (prev && v.payload.some(x => x.id === prev) ? prev : firstWithParcels?.id ?? null));
                setDict(d.payload);
            })
            .catch(notify.error);
    }, [user, notify.error, setVillageId]);

    useEffect(() => {
        if (!user || seasonsVersion === 0) return;
        GeographyActions.seasons().then(s => {
            setSeasons(s.payload);
            setSeasonId(prev => (prev && s.payload.some(x => x.id === prev) ? prev : s.payload[0]?.id ?? null));
        }).catch(notify.error);
    }, [user, seasonsVersion, notify.error]);

    const toggleLang = useCallback(() => setLang(l => {
        const next: Lang = l === "en" ? "te" : "en";
        try { localStorage.setItem(LANG_KEY, next); } catch { /* ignore */ }
        return next;
    }), []);

    const value = useMemo<IAppContext>(() => ({
        lang,
        toggleLang,
        t: (key) => strings[lang][key],
        tx: (en, te) => (lang === "te" ? te : en),
        seasons,
        season: seasons.find(s => s.id === seasonId) ?? null,
        setSeasonId,
        villages,
        villageId,
        setVillageId,
        selectedParcelId,
        selectParcel,
        dict,
        label: (typeCode, code) => {
            if (!code) return "—";
            const e = dict[typeCode]?.find(x => x.code === code);
            if (!e) return code;
            return lang === "te" && e.displayNameTe ? e.displayNameTe : e.displayName;
        },
        place: (id, name, nameTe) => {
            if (lang !== "te") return name ?? "";
            return nameTe || (id ? villages.find(v => v.id === id)?.nameTe : undefined) || name || "";
        },
        refreshKey,
        refresh: () => setRefreshKey(k => k + 1),
        reloadSeasons: () => setSeasonsVersion(v => v + 1),
    }), [lang, toggleLang, seasons, seasonId, villages, villageId, selectedParcelId, dict, refreshKey]);

    return <AppContext.Provider value={value}>{props.children}</AppContext.Provider>;
}
