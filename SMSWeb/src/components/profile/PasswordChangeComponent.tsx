import * as React from 'react';
import Button from '@mui/material/Button';
import { createTheme, ThemeProvider } from '@mui/material/styles';
import { FormProvider, useForm } from 'react-hook-form';
import { useNavigate, useParams } from 'react-router';
import { AxiosError } from 'axios';
import { Alert, Grid, useMediaQuery, useTheme } from '@mui/material';
import { IResetPassword, LoginActions, IResetPasswordPayload } from '../../api/actions/LoginActions';
import { useErrorContext } from '../../context/ErrorContext';
import { IResponseError, UnhandledAPIError } from '../../error/ResponseError';
import { FormInputFieldProps } from '../Form/FormInputField';
import GridForm, { GridInnerItemProp, GridTitleProp } from '../Form/GridForm';
import { useAuth } from '../../context/AuthContext';


export default function PasswordChangeComponent() {
    const navigate = useNavigate()
    const { handleError } = useErrorContext()
    const [successMsg, setSuccessMsg] = React.useState(false)
    const methods = useForm<IResetPassword>({
        defaultValues: {} as IResetPassword,
    });

    const authContext = useAuth()

    const theme = useTheme();

    const isMobile = useMediaQuery(theme.breakpoints.down('sm'));

    const generateToken = () => {
        if (authContext.loggedInUser?.username) {
            LoginActions.GeneratePasswordToken({ payload: { username: authContext.loggedInUser?.username }, active: true }).then(res => {
                setSuccessMsg(true)
            })

        }
    }

    const onSubmit = async (data: IResetPassword) => {
        if (data.password === data.renterPassword && data.token) {
            let response = await LoginActions.ResetPassword({ payload: data } as IResetPasswordPayload)
                .catch((error: AxiosError) => {
                    let e = error?.response?.data as IResponseError
                    //handleError(e)
                    methods.reset()
                    return e
                })
                .catch((e: Error) => {
                    methods.reset()
                    handleError(UnhandledAPIError(e.message))
                })
            if (response !== undefined) {
                setSuccessMsg(true)
                methods.reset()
                authContext.logout()
                navigate("/")
            } else {
                methods.reset()
                handleError(UnhandledAPIError("Server did not respond."))
            }
        } else {
            handleError(UnhandledAPIError("Password should match"))
        }
    }

    const formFields: FormInputFieldProps<IResetPassword>[] = [
        { label: 'Reset Token', name: 'token', registerName: `token` as const, type: 'text', gridItem: { xs: 12 } },
        { label: 'Password', name: 'password', registerName: `password` as const, type: 'password', gridItem: { xs: 12, sm: 6 } },
        { label: 'Reenter Password', name: 'renterPassword', registerName: `renterPassword` as const, type: 'password', gridItem: { xs: 12, sm: 6 } },
    ]

    const gridTitle: GridTitleProp = {
        title: 'Reset your password',
        xs: 12,
        sm: 12,
        variant: 'h6',
    };

    const gridInnerItem: GridInnerItemProp = {
        xs: 12,
        spacing: 2,
    };

    return (<div style={{
        position: 'relative',
        maxHeight: isMobile ? '300px' : '500px', // Adjust max height based on screen size
        overflowY: 'auto',
        padding: '5px',
        width: '100%',
        boxSizing: 'border-box' // Ensure padding and border are included in the element's total width and height
    }}>
        <FormProvider {...methods}>
            <form style={{ padding: "5%" }}>
                {successMsg && <Alert severity="success">Token Sent Successfully</Alert>}
                <GridForm
                    items={[formFields]}
                    xs={12}
                    spacing={2}
                    title={gridTitle}
                    innerItem={gridInnerItem}
                />
                <Grid container>
                    <Grid item xs>
                        <Button
                            type="submit"
                            variant="contained"
                            sx={{ mt: 3, mb: 2 }}
                            onClick={(e) => {
                                e.preventDefault()
                                generateToken()
                            }}
                        >
                            Send Reset Token
                        </Button>
                    </Grid>
                    <Grid item xs>
                        <Button
                            type="submit"
                            onClick={methods.handleSubmit(onSubmit)}
                            variant="contained"
                            sx={{ mt: 3, mb: 2 }}
                        >
                            Reset
                        </Button>
                    </Grid>
                </Grid>
            </form>
        </FormProvider>
    </div>);
}