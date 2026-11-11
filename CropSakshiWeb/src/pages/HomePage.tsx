import { Navigate, Route, Routes } from "react-router-dom";
import CSAppBar from "../components/AppBar/CSAppBar";
import TileLayoutComponent from "../components/Window/TileLayoutComponent";
import { ThemeProvider } from "@mui/material/styles";
import { useMemo } from "react";
import { themeFor } from "../theme";
import { AppProvider, useApp } from "../context/AppContext";
import { useAuth } from "../context/AuthContext";
import { LayoutProvider } from "../context/LayoutContext";
import { PAGES } from "./Layouts";

export default function HomePage() {
    const { has } = useAuth();
    const pages = PAGES.filter(p => has(...p.permissions));
    return (
        <AppProvider>
            <LangTheme>
            <LayoutProvider>
                <CSAppBar>
                    <Routes>
                        {pages.map(p => (
                            <Route key={p.path} path={p.path} element={<TileLayoutComponent preferenceKey={p.path} defaultLayout={p.layout} />} />
                        ))}
                        <Route path="*" element={<Navigate to={`/${pages[0]?.path ?? "dashboard"}`} replace />} />
                    </Routes>
                </CSAppBar>
            </LayoutProvider>
            </LangTheme>
        </AppProvider>
    );
}

function LangTheme({ children }: { children: React.ReactNode }) {
    const { lang } = useApp();
    const t = useMemo(() => themeFor(lang), [lang]);
    // html lang lets the browser pick Telugu shaping/hyphenation and screen readers the right voice.
    if (typeof document !== "undefined") document.documentElement.lang = lang;
    return <ThemeProvider theme={t}>{children}</ThemeProvider>;
}
