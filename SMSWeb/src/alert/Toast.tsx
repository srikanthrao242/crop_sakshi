import * as React from 'react';
import Stack from '@mui/material/Stack';
import Snackbar from '@mui/material/Snackbar';
import MuiAlert, { AlertProps } from '@mui/material/Alert';
import { useErrorContext } from "../context/ErrorContext";
import { IResponseError } from "../error/ResponseError";

const Alert = React.forwardRef<HTMLDivElement, AlertProps>(function Alert(props, ref,) {
    return <MuiAlert elevation={6} ref={ref} variant="filled" {...props} />;
});

export default function Toast() {
    const [open, setOpen] = React.useState(false);
    const [errorOpen, setErrorOpen] = React.useState<IResponseError | undefined>()
    const handleClick = () => {
        setOpen(true);
        // setErrorOpen();
    };
    const { errors } = useErrorContext()
    React.useEffect(() => {
        setErrorOpen(errors[errors.length - 1])
    }, [errors])

    const handleClose = (event?: React.SyntheticEvent | Event, reason?: string) => {
        if (reason === 'clickaway') {
            return;
        }
        setOpen(false);
    };

    const handleErrorClose = (event?: React.SyntheticEvent | Event, reason?: string) => {
        if (reason === 'clickaway') {
            return;
        }
        setErrorOpen(undefined);
    };

    function errorMessage() {
        if (errorOpen?.message) {
            return errorOpen?.message + " - " + errorOpen?.code
        }
    }

    return (
        <Stack spacing={2} sx={{ width: '100%' }}>
            <Snackbar anchorOrigin={{ vertical: "top", horizontal: "right" }} open={errorOpen !== undefined}
                autoHideDuration={2000}
                onClose={handleErrorClose}>
                <Alert onClose={handleErrorClose} severity="error" sx={{ width: '100%' }}>
                    {errorMessage()}
                </Alert>
            </Snackbar>
            <Snackbar anchorOrigin={{ vertical: "bottom", horizontal: "right" }}
                open={open} autoHideDuration={2000} onClose={handleClose}>
                <Alert onClose={handleClose} severity="success" sx={{ width: '100%' }}>
                    This is a success message!
                </Alert>
            </Snackbar>
        </Stack>
    );
}