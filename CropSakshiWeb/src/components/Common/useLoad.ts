import { DependencyList, useEffect, useState } from "react";
import { useNotify } from "../../context/NotifyContext";

/** Fetch helper: re-runs when deps change; skips while `enabled` is false. */
export function useLoad<T>(fn: () => Promise<T>, deps: DependencyList, enabled = true) {
    const notify = useNotify();
    const [data, setData] = useState<T | null>(null);
    const [loading, setLoading] = useState(false);
    useEffect(() => {
        if (!enabled) return;
        let alive = true;
        setLoading(true);
        fn().then(d => { if (alive) setData(d); }).catch(e => { if (alive) notify.error(e); }).finally(() => alive && setLoading(false));
        return () => { alive = false; };
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [...deps, enabled]);
    return { data, loading, setData };
}
