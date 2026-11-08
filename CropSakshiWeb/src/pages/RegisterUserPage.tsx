import Avatar from '@mui/material/Avatar';
import Button from '@mui/material/Button';
import Paper from '@mui/material/Paper';
import Box from '@mui/material/Box';
import Grid from '@mui/material/Grid';
import AppRegistrationIcon from '@mui/icons-material/AppRegistration';
import Typography from '@mui/material/Typography';
import { AxiosError } from 'axios';
import { IResponseError, UnhandledAPIError } from "../error/ResponseError";
import { useErrorContext } from "../context/ErrorContext";
import TextScroller from '../components/Utils/TextScroller';
import TextFieldElement from '../components/Form/TextFieldElement';
import { useForm } from 'react-hook-form';
import { ICreateUserRequestByAdmin } from '../api/Payload';
import { useNavigate } from 'react-router';
import { UserActions } from '../api/actions/UserActions';

interface ICreateUserByAdminForm extends ICreateUserRequestByAdmin {
    renterPassword: string;
}

export default function RegisterUserPage() {
    const { handleError } = useErrorContext();
    const navigate = useNavigate();
    const { handleSubmit, control } = useForm<ICreateUserByAdminForm>({
        defaultValues: {} as ICreateUserByAdminForm,
    });

    const onSubmit = async (data: ICreateUserByAdminForm) => {
        if (data.password === data.renterPassword) {
            let response = await UserActions.RegisterAdminUser(data)
                .catch((error: AxiosError) => {
                    let e = error?.response?.data as IResponseError;
                    handleError(e);
                    return e;
                })
                .catch((e: Error) => {
                    handleError(UnhandledAPIError(e.message));
                });
            if (response !== undefined) {
                if ("error" in (response as any)) {
                    handleError(response as IResponseError);
                }
                navigate("/");
            } else {
                handleError(UnhandledAPIError("Server did not respond."));
            }
        } else {
            handleError(UnhandledAPIError("Password should match"));
        }
    };

    return (
        <Grid container component="main" >
            {/*<Grid 
                item 
                xs={12} 
                sx={{ backgroundColor: "#a2c2e1", display: 'flex', alignItems: 'center', justifyContent: 'center' }} 
                component={Paper} 
                elevation={6} 
                square
            >
                <TextScroller text='Society Management System' scrollSpeed={7} style={{ color: '#003f5c', fontWeight: 'bold', fontSize: '1.5rem' }} />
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
                elevation={6}
                square
                sx={{
                    display: 'flex',
                    flexDirection: 'column',
                    justifyContent: 'center',  // Ensures vertical centering
                    alignItems: 'center',
                    backdropFilter: 'blur(10px)',
                    backgroundColor: 'rgba(255, 255, 255, 0.9)',
                    borderRadius: '16px',
                    boxShadow: '0 8px 20px rgba(0, 0, 0, 0.1)',
                }}
            >
                <Box
                    component="form"
                    sx={{
                        display: 'flex',
                        flexDirection: 'column',
                        alignItems: 'center',
                        width: '90%',
                    }}
                    onSubmit={handleSubmit(onSubmit)}
                >
                    <Avatar sx={{ m: 1, bgcolor: '#0056b3', color: '#fff' }}>
                        <AppRegistrationIcon />
                    </Avatar>
                    <Typography component="h1" variant="h5" sx={{ fontWeight: 'bold', color: '#003f5c' }}>
                        Register
                    </Typography>
                    <Box sx={{ mt: 2, width: '100%' }}>
                        <TextFieldElement
                            validation={{ required: "Token is mandatory for register" }}
                            name="token"
                            fullWidth
                            control={control}
                            label="Token Id"
                            sx={{
                                '& .MuiInputLabel-root': { color: '#003f5c' },
                                '& .MuiInputBase-input': { color: '#003f5c', backgroundColor: '#f0f4f7', borderRadius: '5px' },
                            }}
                        />
                    </Box>
                    <Box sx={{ mt: 2, width: '100%' }}>
                        <TextFieldElement
                            validation={{ required: "Username is mandatory for register" }}
                            name="username"
                            fullWidth
                            control={control}
                            label="Username"
                            sx={{
                                '& .MuiInputLabel-root': { color: '#003f5c' },
                                '& .MuiInputBase-input': { color: '#003f5c', backgroundColor: '#f0f4f7', borderRadius: '5px' },
                            }}
                        />
                    </Box>
                    <Box sx={{ mt: 2, width: '100%' }}>
                        <TextFieldElement
                            name="firstName"
                            fullWidth
                            control={control}
                            label="First Name"
                            sx={{
                                '& .MuiInputLabel-root': { color: '#003f5c' },
                                '& .MuiInputBase-input': { color: '#003f5c', backgroundColor: '#f0f4f7', borderRadius: '5px' },
                            }}
                        />
                    </Box>
                    <Box sx={{ mt: 2, width: '100%' }}>
                        <TextFieldElement
                            name="lastName"
                            fullWidth
                            control={control}
                            label="Last Name"
                            sx={{
                                '& .MuiInputLabel-root': { color: '#003f5c' },
                                '& .MuiInputBase-input': { color: '#003f5c', backgroundColor: '#f0f4f7', borderRadius: '5px' },
                            }}
                        />
                    </Box>
                    <Box sx={{ mt: 2, width: '100%' }}>
                        <TextFieldElement
                            name="middleName"
                            fullWidth
                            control={control}
                            label="Middle Name"
                            sx={{
                                '& .MuiInputLabel-root': { color: '#003f5c' },
                                '& .MuiInputBase-input': { color: '#003f5c', backgroundColor: '#f0f4f7', borderRadius: '5px' },
                            }}
                        />
                    </Box>
                    <Box sx={{ mt: 2, width: '100%' }}>
                        <TextFieldElement
                            validation={{ required: "Password is mandatory for reset password" }}
                            name="password"
                            type="password"
                            fullWidth
                            control={control}
                            label="Password"
                            sx={{
                                '& .MuiInputLabel-root': { color: '#003f5c' },
                                '& .MuiInputBase-input': { color: '#003f5c', backgroundColor: '#f0f4f7', borderRadius: '5px' },
                            }}
                        />
                    </Box>
                    <Box sx={{ mt: 2, width: '100%' }}>
                        <TextFieldElement
                            validation={{ required: "Password is mandatory for reset password" }}
                            name="renterPassword"
                            type="password"
                            fullWidth
                            control={control}
                            label="Reenter Password"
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
                                Register
                            </Button>
                        </Grid>
                        <Grid item xs={6}>
                            <Button
                                onClick={(e) => {
                                    e.preventDefault();
                                    navigate("/");
                                }}
                                variant="contained"
                                color="error"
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
