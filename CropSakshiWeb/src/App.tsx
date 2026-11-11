import "@fontsource/noto-sans-telugu/400.css";
import "@fontsource/noto-sans-telugu/600.css";
import "@fontsource/roboto/400.css";
import "@fontsource/roboto/500.css";
import "@fontsource/roboto/700.css";
import { CssBaseline } from "@mui/material";
import { ThemeProvider } from "@mui/material/styles";
import { theme } from "./theme";
import { Navigate, Outlet, Route, Routes } from "react-router-dom";
import "react-grid-layout/css/styles.css";
import "react-resizable/css/styles.css";
import { AuthProvider, useAuth } from "./context/AuthContext";
import { NotifyProvider } from "./context/NotifyContext";
import HomePage from "./pages/HomePage";
import LoginPage from "./pages/LoginPage";

function Protected() {
    const { isLoggedIn } = useAuth();
    return isLoggedIn ? <Outlet /> : <Navigate to="/login" replace />;
}

export default function App() {
    return (
        <ThemeProvider theme={theme}>
            <CssBaseline />
            <NotifyProvider>
                <AuthProvider>
                    <Routes>
                        <Route path="/login" element={<LoginPage />} />
                        <Route element={<Protected />}>
                            <Route path="/*" element={<HomePage />} />
                        </Route>
                    </Routes>
                </AuthProvider>
            </NotifyProvider>
        </ThemeProvider>
    );
}
