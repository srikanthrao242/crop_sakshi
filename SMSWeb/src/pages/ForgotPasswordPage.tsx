import * as React from 'react';
import Avatar from '@mui/material/Avatar';
import Button from '@mui/material/Button';
import CssBaseline from '@mui/material/CssBaseline';
import Paper from '@mui/material/Paper';
import Box from '@mui/material/Box';
import Grid from '@mui/material/Grid';
import LockOutlinedIcon from '@mui/icons-material/LockOutlined';
import Typography from '@mui/material/Typography';
import { createTheme } from '@mui/material/styles';
import { useForm } from 'react-hook-form';
import TextFieldElement from '../components/Form/TextFieldElement';
import { useNavigate } from 'react-router';
import { IGeneratePasswordToken, IGeneratePasswordTokenPayload, LoginActions } from '../api/actions/LoginActions';
import { useErrorContext } from '../context/ErrorContext';
import { AxiosError } from 'axios';
import { IResponseError, UnhandledAPIError } from '../error/ResponseError';
import { Alert } from '@mui/material';

const defaultTheme = createTheme();

export default function ForgotPasswordPage() {
    const navigate = useNavigate();
    const { handleError } = useErrorContext();
    const [successMsg, setSuccessMsg] = React.useState(false);
    const { handleSubmit, reset, control } = useForm<IGeneratePasswordToken>({
        defaultValues: {} as IGeneratePasswordToken,
    });

    const onSubmit = async (data: IGeneratePasswordToken) => {
        let response = await LoginActions.GeneratePasswordToken({ payload: data } as IGeneratePasswordTokenPayload)
            .catch((error: AxiosError) => {
                let e = error?.response?.data as IResponseError;
                reset();
                return e;
            })
            .catch((e: Error) => {
                reset();
                handleError(UnhandledAPIError(e.message));
            });
        if (response !== undefined) {
            setSuccessMsg(true);
            reset();
            navigate("/passwordreset");
        } else {
            reset();
            handleError(UnhandledAPIError("Server did not respond."));
        }
    };

    return (
        <Grid container component="main" sx={{ height: '100vh' }}>
            <CssBaseline />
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
                elevation={6}
                square
                sx={{
                    display: 'flex',
                    flexDirection: 'column',
                    justifyContent: 'center',
                    alignItems: 'center',
                    padding: { xs: 2, sm: 4 },
                    backdropFilter: 'blur(10px)',
                    backgroundColor: 'rgba(255, 255, 255, 0.9)',
                    borderRadius: '16px',
                    boxShadow: '0 8px 20px rgba(0, 0, 0, 0.1)',
                }}
            >
                {successMsg && (
                    <Alert severity="success" sx={{ mb: 2 }}>
                        Email sent to reset password
                    </Alert>
                )}
                <Box
                    sx={{
                        display: 'flex',
                        flexDirection: 'column',
                        alignItems: 'center',
                        width: { xs: '100%', sm: '75%', md: '75%' },
                    }}
                >
                    <Avatar sx={{ m: 1, bgcolor: '#ff6f6f' }}>
                        <LockOutlinedIcon />
                    </Avatar>
                    <Typography component="h1" variant="h5" sx={{ fontWeight: 'bold', color: '#003f5c' }}>
                        Forgot Password?
                    </Typography>
                    <Box sx={{ mt: 2, width: '100%' }}>
                        <TextFieldElement
                            validation={{ required: "Username is mandatory for reset password" }}
                            name="username"
                            fullWidth
                            control={control}
                            label="User Name"
                            sx={{
                                '& .MuiInputLabel-root': { color: '#003f5c' },
                                '& .MuiInputBase-input': { color: '#003f5c', backgroundColor: '#f0f4f7', borderRadius: '5px' },
                            }}
                        />
                    </Box>
                    <Grid container spacing={2} sx={{ mt: 2 }}>
                        <Grid item xs={6}>
                            <Button
                                type="submit"
                                onClick={handleSubmit(onSubmit)}
                                variant="contained"
                                fullWidth
                                sx={{
                                    mt: 3,
                                    mb: 2,
                                    backgroundColor: '#0056b3',
                                    '&:hover': { backgroundColor: '#003d7a' },
                                    boxShadow: '0px 4px 15px rgba(0, 0, 0, 0.2)',
                                }}
                            >
                                Reset
                            </Button>
                        </Grid>
                        <Grid item xs={6}>
                            <Button
                                onClick={(e) => {
                                    e.preventDefault();
                                    navigate("/");
                                }}
                                variant="contained"
                                fullWidth
                                sx={{
                                    mt: 3,
                                    mb: 2,
                                    backgroundColor: '#ff6f6f',
                                    '&:hover': { backgroundColor: '#e04e4e' },
                                    boxShadow: '0px 4px 15px rgba(0, 0, 0, 0.2)',
                                }}
                            >
                                Cancel
                            </Button>
                        </Grid>
                    </Grid>
                </Box>
            </Grid>
        </Grid>
    );
}
