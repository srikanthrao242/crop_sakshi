import * as React from 'react';
import Avatar from '@mui/material/Avatar';
import Button from '@mui/material/Button';
import CssBaseline from '@mui/material/CssBaseline';
import Paper from '@mui/material/Paper';
import Box from '@mui/material/Box';
import Grid from '@mui/material/Grid';
import LockOutlinedIcon from '@mui/icons-material/LockOutlined';
import Typography from '@mui/material/Typography';
import { createTheme, ThemeProvider } from '@mui/material/styles';
import { useForm } from 'react-hook-form';
import TextFieldElement from '../components/Form/TextFieldElement';
import { useNavigate, useParams } from 'react-router';
import { IResetPassword, IResetPasswordPayload, LoginActions } from '../api/actions/LoginActions';
import { useErrorContext } from '../context/ErrorContext';
import { AxiosError } from 'axios';
import { IResponseError, UnhandledAPIError } from '../error/ResponseError';
import { Alert } from '@mui/material';

const defaultTheme = createTheme();

export default function ResetPasswordPage() {
    const navigate = useNavigate()
    const { token } = useParams();
    const { handleError } = useErrorContext()
    const [successMsg, setSuccessMsg] = React.useState(false)
    const { handleSubmit, reset, control, setValue } = useForm<IResetPassword>({
        defaultValues: {} as IResetPassword,
    });

    const onSubmit = async (data: IResetPassword) => {
        if (data.password === data.renterPassword && data.token) {
            let response = await LoginActions.ResetPassword({ payload: data } as IResetPasswordPayload)
                .catch((error: AxiosError) => {
                    let e = error?.response?.data as IResponseError
                    //handleError(e)
                    reset()
                    return e
                })
                .catch((e: Error) => {
                    reset()
                    handleError(UnhandledAPIError(e.message))
                })
            if (response !== undefined) {
                setSuccessMsg(true)
                reset()
                navigate("/")
            } else {
                reset()
                handleError(UnhandledAPIError("Server did not respond."))
            }
        } else {
            handleError(UnhandledAPIError("Password should match"))
        }
    }


    return (
        <ThemeProvider theme={defaultTheme}>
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
                <Grid item xs={12} sm={8} md={5} component={Paper} elevation={6} square>
                    {successMsg && <Alert severity="success">User Registered Successfully</Alert>}
                    <Box
                        sx={{
                            my: 8,
                            mx: 4,
                            display: 'flex',
                            flexDirection: 'column',
                            alignItems: 'center',
                        }}
                    >
                        <Avatar sx={{ m: 1, bgcolor: 'secondary.main' }}>
                            <LockOutlinedIcon />
                        </Avatar>
                        <br></br>
                        <Typography component="h1" variant="h5">
                            Reset Password
                        </Typography>
                        <br></br>
                        <TextFieldElement
                            validation={{ "required": "token is mandatory for reset password" }}
                            name="token"
                            type="token"
                            fullWidth={true}
                            control={control}
                            label="Token" />
                        <br></br>
                        <TextFieldElement
                            validation={{ "required": "password is mandatory for reset password" }}
                            name="password"
                            type="password"
                            fullWidth={true}
                            control={control}
                            label="Password" />
                        <br></br>
                        <TextFieldElement
                            validation={{ "required": "password is mandatory for reset password" }}
                            name="renterPassword"
                            fullWidth={true}
                            type="password"
                            control={control}
                            label="Reenter Password" />
                        <Grid container>
                            <Grid item xs>
                                <Button
                                    type="submit"
                                    onClick={handleSubmit(onSubmit)}
                                    variant="contained"
                                    sx={{ mt: 3, mb: 2 }}
                                >
                                    Reset
                                </Button>
                            </Grid>
                            <Grid item xs>
                                <Button
                                    type="submit"
                                    onClick={(e) => {
                                        e.preventDefault()
                                        navigate("/")
                                    }}
                                    style={{ backgroundColor: "red" }}
                                    variant="contained"
                                    sx={{ mt: 3, mb: 2 }}
                                >
                                    Cancel
                                </Button>
                            </Grid>
                        </Grid>
                    </Box>
                </Grid>
            </Grid>
        </ThemeProvider>
    );
}