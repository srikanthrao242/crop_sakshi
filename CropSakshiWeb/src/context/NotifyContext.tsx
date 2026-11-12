import { Alert, Snackbar } from "@mui/material";
import React, { PropsWithChildren, useCallback, useContext, useState } from "react";
import { errorMessage } from "../api/AuthWrapper";
import { srv } from "../i18n/tr";

interface INotify { success: (msg: string) => void; error: (e: unknown) => void }
const NotifyContext = React.createContext<INotify>({ success: () => undefined, error: () => undefined });
export const useNotify = () => useContext(NotifyContext);

export function NotifyProvider(props: PropsWithChildren) {
    const [state, setState] = useState<{ msg: string; severity: "success" | "error" } | null>(null);
    const success = useCallback((msg: string) => setState({ msg: srv(msg), severity: "success" }), []);
    const error = useCallback((e: unknown) => setState({ msg: srv(errorMessage(e)), severity: "error" }), []);
    return (
        <NotifyContext.Provider value={{ success, error }}>
            {props.children}
            <Snackbar open={!!state} autoHideDuration={5000} onClose={() => setState(null)} anchorOrigin={{ vertical: "bottom", horizontal: "center" }}>
                {state ? <Alert severity={state.severity} variant="filled" onClose={() => setState(null)}>{state.msg}</Alert> : undefined}
            </Snackbar>
        </NotifyContext.Provider>
    );
}
