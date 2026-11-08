import { useState, useEffect } from 'react';
import { useIdleTimer } from 'react-idle-timer';
import SessionExpiryModal from './SessionExpiryModal';
import { useNavigate } from 'react-router';
import { useAuth } from '../../context/AuthContext';

const SessionManager = () => {
    const navigate = useNavigate();
    const auth = useAuth()
    const [isModalOpen, setIsModalOpen] = useState(false);
    const [isAuthenticated, setIsAuthenticated] = useState<boolean>(false);

    useEffect(() => {
        setIsAuthenticated(auth.isLoggedIn);
    }, [auth.isLoggedIn]);

    const handleOnIdle = () => {
        if (isAuthenticated) {
            setIsModalOpen(true);
        }
    };

    const handleOnActive = () => {
        setIsModalOpen(false);
    };

    const handleOnAction = () => {
    };

    const handleLogout = () => {
        setIsModalOpen(false)
        auth.logout()
        localStorage.clear();
        navigate('/login');
    };

    const handleContinueSession = () => {
        setIsModalOpen(false);
        reset();
    };

    const { reset, pause } = useIdleTimer({
        timeout: 1000 * 60 * 10, // 2 minutes
        promptBeforeIdle: 1000 * 60 * 1, // 1 minute
        onIdle: handleOnIdle,
        onActive: handleOnActive,
        onAction: handleOnAction,
        debounce: 500,
        startOnMount: isAuthenticated, // Start only if logged in
    });

    useEffect(() => {
        if (isModalOpen) {
            pause(); // stop idle timer when modal is open
        } else {
            reset(); // reset idle timer when modal is closed
        }
    }, [isModalOpen, pause, reset]);

    return (
        <>
            {isAuthenticated && (
                <SessionExpiryModal
                    isOpen={isModalOpen}
                    onContinueSession={handleContinueSession}
                    onLogout={handleLogout}
                    countdown={60} // 1-minute countdown
                />
            )}
        </>
    );
};

export default SessionManager;
