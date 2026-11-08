import React, { PropsWithChildren, useCallback, useContext, useEffect, useMemo, useState } from "react";
import { loadSession, setSessionLostHandler, storeSession } from "../api/AuthWrapper";
import { SessionActions } from "../api/actions/Actions";
import { UserPermissionInfo } from "../api/Types";

interface IAuthContext {
    user: UserPermissionInfo | null;
    isLoggedIn: boolean;
    login: (username: string, password: string) => Promise<void>;
    logout: () => void;
    has: (...permissions: string[]) => boolean;
}

const AuthContext = React.createContext<IAuthContext>({
    user: null, isLoggedIn: false, login: async () => undefined, logout: () => undefined, has: () => false,
});

export const useAuth = () => useContext(AuthContext);

export function AuthProvider(props: PropsWithChildren) {
    const [user, setUser] = useState<UserPermissionInfo | null>(() => loadSession());

    const logout = useCallback(() => {
        SessionActions.logout().catch(() => undefined);
        storeSession(null);
        setUser(null);
    }, []);

    useEffect(() => setSessionLostHandler(() => setUser(null)), []);

    const login = useCallback(async (username: string, password: string) => {
        const res = await SessionActions.login(username, password);
        if (res.payload.groupCode === "CS_FARMER") throw new Error("Farmers use the CropSakshi mobile app");
        storeSession(res.payload);
        setUser(res.payload);
    }, []);

    const value = useMemo<IAuthContext>(() => ({
        user,
        isLoggedIn: !!user,
        login,
        logout,
        has: (...permissions: string[]) => !!user && permissions.some(p => user.permissions.includes(p)),
    }), [user, login, logout]);

    return <AuthContext.Provider value={value}>{props.children}</AuthContext.Provider>;
}
