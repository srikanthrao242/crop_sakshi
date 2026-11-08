import GrassIcon from "@mui/icons-material/Grass";
import { Alert, Box, Button, Paper, Stack, TextField, Typography } from "@mui/material";
import { FormEvent, useState } from "react";
import { Navigate } from "react-router-dom";
import { errorMessage } from "../api/AuthWrapper";
import { useAuth } from "../context/AuthContext";

export default function LoginPage() {
    const { login, isLoggedIn } = useAuth();
    const [username, setUsername] = useState("");
    const [password, setPassword] = useState("");
    const [error, setError] = useState<string | null>(null);
    const [busy, setBusy] = useState(false);
    if (isLoggedIn) return <Navigate to="/dashboard" replace />;
    const submit = (e: FormEvent) => {
        e.preventDefault();
        setBusy(true); setError(null);
        login(username, password).catch(err => setError(err instanceof Error && !("response" in err) ? err.message : errorMessage(err))).finally(() => setBusy(false));
    };
    return (
        <Box sx={{ minHeight: "100vh", display: "grid", placeItems: "center", bgcolor: "#eef1e8", p: 2 }}>
            <Paper component="form" onSubmit={submit} sx={{ p: 4, width: "100%", maxWidth: 380 }} elevation={3}>
                <Stack spacing={2}>
                    <Stack direction="row" spacing={1} alignItems="center"><GrassIcon color="primary" fontSize="large" />
                        <Box><Typography variant="h5" fontWeight={700}>CropSakshi · పంటసాక్షి</Typography>
                            <Typography variant="body2" color="text.secondary">Crop intelligence & verification — Telangana</Typography></Box>
                    </Stack>
                    {error && <Alert severity="error">{error}</Alert>}
                    <TextField label="Username" value={username} onChange={e => setUsername(e.target.value)} autoComplete="username" autoFocus required />
                    <TextField label="Password" type="password" value={password} onChange={e => setPassword(e.target.value)} autoComplete="current-password" required />
                    <Button type="submit" variant="contained" size="large" disabled={busy}>Sign in</Button>
                    <Typography variant="caption" color="text.secondary">Officers and administrators. Farmers use the mobile app with OTP.</Typography>
                </Stack>
            </Paper>
        </Box>
    );
}
