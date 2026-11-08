import * as React from 'react';
import Avatar from '@mui/material/Avatar';
import Button from '@mui/material/Button';
import TextField from '@mui/material/TextField';
import FormControlLabel from '@mui/material/FormControlLabel';
import Checkbox from '@mui/material/Checkbox';
import Link from '@mui/material/Link';
import Paper from '@mui/material/Paper';
import Box from '@mui/material/Box';
import Grid from '@mui/material/Grid';
import LockOutlinedIcon from '@mui/icons-material/LockOutlined';
import Typography from '@mui/material/Typography';
import { AxiosError } from 'axios';
import { useAuth } from "../context/AuthContext";
import { Payload } from '../api/AuthWrapper';
import { ILoginPayload, ILoginResponse, LoginActions } from '../api/actions/LoginActions';
import { IResponseError, UnhandledAPIError } from "../error/ResponseError";
import { useErrorContext } from "../context/ErrorContext";
import TextScroller from '../components/Utils/TextScroller';

function Copyright(props: any) {
    return (
        <Typography variant="body2" color="text.secondary" align="center" {...props}>
            {'Copyright © '}
            <Link color="inherit" href="https://mui.com/">
                Your Website
            </Link>{' '}
            {new Date().getFullYear()}
            {'.'}
        </Typography>
    );
}

export default function LoginPage() {
    const { handleError } = useErrorContext();
    const { login } = useAuth();

    const handleSubmit = async (event: React.FormEvent<HTMLFormElement>) => {
        event.preventDefault();
        const data = new FormData(event.currentTarget);
        const payload: ILoginPayload = Payload({
            username: data.get('username')?.toString() || "",
            password: data.get('password')?.toString() || ""
        });
        let response = await LoginActions.Login(payload)
            .catch((error: AxiosError) => {
                let e = error?.response?.data as IResponseError;
                handleError(e);
                return e;
            })
            .catch((e: Error) => {
                handleError(UnhandledAPIError(e.message));
            });
        if (response !== undefined) {
            const res = response as any;
            if ((res && res['code']) === 'E-103') {
                handleError(response as IResponseError);
            } else {
                login(response as ILoginResponse);
            }
        } else {
            handleError(UnhandledAPIError("Server did not respond."));
        }
    };

    return (
        <Grid container component="main" sx={{ height: '100vh' }}>
            {/*<Grid 
                item 
                xs={12} 
                component={Paper} 
                sx={{ 
                    backgroundColor: "transparent", 
                    display: 'flex', 
                    alignItems: 'center', 
                    justifyContent: 'center', 
                    padding: 2, 
                    boxShadow: 'none' 
                }} 
                elevation={6} 
                square
            >
                <TextScroller text='Society Management System' scrollSpeed={7} style={{ color: '#003f5c', fontWeight: 'bold', fontSize: '1.5rem', textShadow: '0px 0px 4px #fff' }} />
            </Grid>*/}
            <Grid
                item
                xs={false}
                sm={4}
                md={7}
                sx={{
                    backgroundImage: 'url(logo/smsLabLogo-bg.png)',
                    backgroundRepeat: 'no-repeat',
                    backgroundColor: (t) =>
                        t.palette.mode === 'light' ? t.palette.grey[50] : t.palette.grey[900],
                    backgroundSize: 'cover',
                    backgroundPosition: 'center',
                }}
            />
            <Grid
                item
                xs={12}
                sm={8}
                md={5}
                component={Paper}
                square
                sx={{
                    display: 'flex',
                    flexDirection: 'column',
                    justifyContent: 'center',
                    alignItems: 'center',
                    padding: { xs: 2, sm: 4 },
                    backdropFilter: 'blur(12px)',
                    backgroundColor: 'rgba(255, 255, 255, 0.8)',
                }}
            >
                <Box
                    sx={{
                        my: { xs: 4, md: 8 },
                        mx: { xs: 2, sm: 4 },
                        display: 'flex',
                        flexDirection: 'column',
                        alignItems: 'center',
                        width: '100%',
                        maxWidth: 400,
                        color: '#003f5c',
                    }}
                >
                    <Avatar sx={{ m: 1, bgcolor: 'primary.main', width: 56, height: 56 }}>
                        <LockOutlinedIcon fontSize="large" />
                    </Avatar>
                    <Typography component="h1" variant="h5" sx={{ fontWeight: 'bold', color: '#003f5c' }}>
                        Sign In
                    </Typography>
                    <Box component="form" onSubmit={handleSubmit} sx={{ mt: 1 }}>
                        <TextField
                            margin="normal"
                            required
                            fullWidth
                            id="username"
                            label="Username"
                            name="username"
                            autoComplete="username"
                            autoFocus
                            InputLabelProps={{ style: { color: '#003f5c' } }}
                            InputProps={{
                                style: {
                                    color: '#003f5c',
                                    backgroundColor: '#f0f4f7',
                                    borderRadius: '5px',
                                }
                            }}
                        />
                        <TextField
                            margin="normal"
                            required
                            fullWidth
                            name="password"
                            label="Password"
                            type="password"
                            id="password"
                            autoComplete="current-password"
                            InputLabelProps={{ style: { color: '#003f5c' } }}
                            InputProps={{
                                style: {
                                    color: '#003f5c',
                                    backgroundColor: '#f0f4f7',
                                    borderRadius: '5px',
                                }
                            }}
                        />
                        <FormControlLabel
                            control={<Checkbox value="remember" color="primary" />}
                            label="Remember me"
                            sx={{ color: '#003f5c' }}
                        />
                        <Button
                            type="submit"
                            fullWidth
                            variant="contained"
                            sx={{
                                mt: 3,
                                mb: 2,
                                backgroundColor: '#0056b3',
                                '&:hover': { backgroundColor: '#003d7a' },
                                boxShadow: '0px 4px 15px rgba(0, 0, 0, 0.2)',
                            }}
                        >
                            Sign In
                        </Button>
                        <Grid container>
                            <Grid item xs>
                                <Link href="/forgotPassword" variant="body2" sx={{ color: '#0056b3' }}>
                                    Forgot password?
                                </Link>
                            </Grid>
                            <Grid item>
                                <Link href="/register" variant="body2" sx={{ color: '#0056b3' }}>
                                    {"Don't have an account? Sign Up"}
                                </Link>
                            </Grid>
                        </Grid>
                        <Copyright sx={{ mt: 5, color: '#003f5c' }} />
                    </Box>
                </Box>
            </Grid>
        </Grid>
    );
}
