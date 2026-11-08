import { Navigate, Outlet } from "react-router-dom";
import React, { PropsWithChildren } from "react";
import { useAuth } from "../context/AuthContext";

export const ProtectedRoute = ({ children }: PropsWithChildren) => {
    const auth = useAuth();
    if (!auth?.isLoggedIn) {
        return (
            <Navigate to="/login" replace />
        )
    }
    return <Outlet />;
};
