import * as React from 'react';
import Stack from '@mui/material/Stack';
import Snackbar from '@mui/material/Snackbar';
import MuiAlert, { AlertProps } from '@mui/material/Alert';
import { useSuccessContext } from '../context/SuccessContext';

const Alert = React.forwardRef<HTMLDivElement, AlertProps>(function Alert(props, ref,) {
    return <MuiAlert elevation={6} ref={ref} variant="filled" {...props} />;
});

export default function SuccessToast() {
    const [open, setOpen] = React.useState(false);
    const [successOpen, setSuccessOpen] = React.useState<string | undefined>()
    const handleClick = () => {
        setOpen(true);
        // setsuccessOpen();
    };
    const { success } = useSuccessContext()
    React.useEffect(() => {
        setSuccessOpen(success[success.length - 1])
    }, [success])

    const handleClose = (event?: React.SyntheticEvent | Event, reason?: string) => {
        if (reason === 'clickaway') {
            return;
        }
        setOpen(false);
    };

    const handleSuccessClose = (event?: React.SyntheticEvent | Event, reason?: string) => {
        if (reason === 'clickaway') {
            return;
        }
        setSuccessOpen(undefined);
    };

    function successMessage() {
        if (successOpen) {
            return successOpen
        }
    }

    return (
        <Stack spacing={2} sx={{ width: '100%' }}>
            <Snackbar anchorOrigin={{ vertical: "top", horizontal: "right" }} open={successOpen !== undefined}
                autoHideDuration={2000}
                onClose={handleSuccessClose}>
                <Alert onClose={handleSuccessClose} severity="success" sx={{ width: '100%' }}>
                    {successMessage()}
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