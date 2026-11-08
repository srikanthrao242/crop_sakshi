import React, { useEffect, useState } from 'react';
import { Button, Grid } from '@mui/material';
import WindowPopup from '../Window/WindowPopup';

interface SessionExpiryModalProps {
    isOpen: boolean;
    onContinueSession: () => void;
    onLogout: () => void;
    countdown: number;
}

const SessionExpiryModal: React.FC<SessionExpiryModalProps> = ({ isOpen, onContinueSession, onLogout, countdown }) => {
    const [timer, setTimer] = useState(countdown);

    useEffect(() => {
        if (isOpen) {
            setTimer(countdown);
            const interval = setInterval(() => {
                setTimer(prev => prev - 1);
            }, 1000);

            return () => clearInterval(interval);
        }
    }, [isOpen, countdown]);

    useEffect(() => {
        if (timer <= 0) {
            onLogout();
        }
    }, [timer, onLogout]);

    return (
        <WindowPopup title='Session Expiring Soon' open={isOpen} setOpen={(v) => onContinueSession()}>
            <Grid container>
                <Grid item xs={12} sm={12}>
                    <p>Your session will expire in {timer} seconds.</p>
                </Grid>
                <Grid item xs={12} sm={7}>
                </Grid>
                <Grid item xs={12} sm={5}>
                    <Button onClick={onContinueSession} color="primary" variant="contained">
                        Continue Session
                    </Button>
                </Grid>

            </Grid>
        </WindowPopup>
    );
};

export default SessionExpiryModal;
