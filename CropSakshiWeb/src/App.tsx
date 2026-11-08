import "@fontsource/noto-sans-telugu/400.css";
import "@fontsource/noto-sans-telugu/600.css";
import "@fontsource/roboto/400.css";
import "@fontsource/roboto/500.css";
import "@fontsource/roboto/700.css";
import { CssBaseline } from "@mui/material";
import { createTheme, ThemeProvider } from "@mui/material/styles";
import { Navigate, Outlet, Route, Routes } from "react-router-dom";
import "react-grid-layout/css/styles.css";
import "react-resizable/css/styles.css";
import { AuthProvider, useAuth } from "./context/AuthContext";
import { NotifyProvider } from "./context/NotifyContext";
import HomePage from "./pages/HomePage";
import LoginPage from "./pages/LoginPage";

const theme = createTheme({
    palette: {
        primary: { main: "#2e6b3a", light: "#e3eee0", dark: "#1f4d29", contrastText: "#13301a" },
        secondary: { main: "#8a6d3b" },
        background: { default: "#f3f4ef", paper: "#fcfcfb" },
        text: { primary: "#0b0b0b", secondary: "#52514e" },
    },
    typography: { fontFamily: "Roboto, 'Noto Sans Telugu', sans-serif" },
    shape: { borderRadius: 8 },
    components: {
        MuiAppBar: { styleOverrides: { root: { backgroundColor: "#2e6b3a", color: "#fff" } } },
    },
});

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
