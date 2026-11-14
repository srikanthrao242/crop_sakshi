import GrassIcon from "@mui/icons-material/Grass";
import TranslateIcon from "@mui/icons-material/Translate";
import { Alert, Box, Button, Paper, Stack, TextField, Typography } from "@mui/material";
import { ThemeProvider } from "@mui/material/styles";
import { FormEvent, useMemo, useState } from "react";
import { Navigate } from "react-router-dom";
import { errorMessage } from "../api/AuthWrapper";
import { useAuth } from "../context/AuthContext";
import { Lang } from "../i18n/strings";
import { themeFor } from "../theme";
import { serverText } from "../i18n/serverText";

// Same storage key as AppContext, so the choice made here carries into the app after sign-in.
const LANG_KEY = "cropsakshi.lang";
const TEXT = {
    en: { tagline: "Crop intelligence & verification — Telangana", username: "Username", password: "Password", signIn: "Sign in",
        who: "Officers and administrators. Farmers use the mobile app with OTP.", other: "తెలుగు" },
    te: { tagline: "పంట సమాచారం & ధృవీకరణ — తెలంగాణ", username: "యూజర్ పేరు", password: "పాస్‌వర్డ్", signIn: "లాగిన్",
        who: "అధికారులు మరియు నిర్వాహకులు. రైతులు OTP తో మొబైల్ యాప్ వాడతారు.", other: "English" },
};

export default function LoginPage() {
    const { login, isLoggedIn } = useAuth();
    const [username, setUsername] = useState("");
    const [password, setPassword] = useState("");
    const [error, setError] = useState<string | null>(null);
    const [busy, setBusy] = useState(false);
    const [lang, setLang] = useState<Lang>(() => {
        try { return (localStorage.getItem(LANG_KEY) as Lang) || "en"; } catch { return "en"; }
    });
    const theme = useMemo(() => themeFor(lang), [lang]);
    if (isLoggedIn) return <Navigate to="/dashboard" replace />;
    const t = TEXT[lang];
    const toggle = () => {
        const next: Lang = lang === "en" ? "te" : "en";
        try { localStorage.setItem(LANG_KEY, next); } catch { /* ignore */ }
        setLang(next);
    };
    const submit = (e: FormEvent) => {
        e.preventDefault();
        setBusy(true); setError(null);
        login(username, password).catch(err => setError(serverText(err instanceof Error && !("response" in err) ? err.message : errorMessage(err), lang))).finally(() => setBusy(false));
    };
    return (
        <ThemeProvider theme={theme}>
            <Box sx={{ minHeight: "100vh", display: "grid", placeItems: "center", p: 2,
                background: "radial-gradient(1200px 600px at 20% 0%, #e3eee0 0%, #f3f4ef 55%, #eef1e8 100%)" }}>
                <Paper component="form" onSubmit={submit} variant="outlined" sx={{ p: { xs: 3, sm: 4 }, width: "100%", maxWidth: 400, borderRadius: 3, borderTop: "4px solid #2e6b3a" }}>
                    <Stack spacing={2.25}>
                        <Stack direction="row" spacing={1.25} alignItems="center">
                            <Box sx={{ width: 44, height: 44, borderRadius: 2, bgcolor: "#e3eee0", display: "grid", placeItems: "center" }}>
                                <GrassIcon color="primary" />
                            </Box>
                            <Box sx={{ flex: 1 }}>
                                <Typography variant="h6" sx={{ lineHeight: 1.2 }}>CropSakshi · పంటసాక్షి</Typography>
                                <Typography variant="body2" color="text.secondary">{t.tagline}</Typography>
                            </Box>
                        </Stack>
                        {error && <Alert severity="error">{error}</Alert>}
                        <TextField label={t.username} value={username} onChange={e => setUsername(e.target.value)} autoComplete="username" autoFocus required />
                        <TextField label={t.password} type="password" value={password} onChange={e => setPassword(e.target.value)} autoComplete="current-password" required />
                        <Button type="submit" variant="contained" size="large" disabled={busy}>{t.signIn}</Button>
                        <Stack direction="row" alignItems="center" spacing={1}>
                            <Typography variant="caption" color="text.secondary" sx={{ flex: 1 }}>{t.who}</Typography>
                            <Button size="small" startIcon={<TranslateIcon />} onClick={toggle}>{t.other}</Button>
                        </Stack>
                    </Stack>
                </Paper>
            </Box>
        </ThemeProvider>
    );
}
