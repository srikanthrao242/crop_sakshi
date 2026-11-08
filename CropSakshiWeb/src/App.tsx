import React from 'react';
import './App.scss';
import '@fontsource/roboto/300.css';
import '@fontsource/roboto/400.css';
import '@fontsource/roboto/500.css';
import '@fontsource/roboto/700.css';
import 'react-grid-layout/css/styles.css'
import 'react-resizable/css/styles.css'
import 'leaflet/dist/leaflet.css';
import './components/Utils/date-extensions';
import HomePage from "./pages/HomePage";
import { AuthProvider } from "./context/AuthContext";
import LoginPage from "./pages/LoginPage";
import { Route, Routes } from "react-router";
import { ProtectedRoute } from "./route/ProtectedRoute";
import { createTheme, ThemeOptions, ThemeProvider } from "@mui/material/styles";
import { ErrorProvider } from "./context/ErrorContext";
import Toast from "./alert/Toast";
import { ComponentTesterPage } from "./pages/ComponentTesterPage";
import ForgotPasswordPage from './pages/ForgotPasswordPage';
import ResetPasswordPage from './pages/ResetPasswordPage';
import CssBaseline from "@mui/material/CssBaseline";
import { UserProvider } from './context/UserContext';
import RegisterUserPage from './pages/RegisterUserPage';
import SessionManager from './components/Session/SessionManager';
import { SuccessProvider } from './context/SuccessContext';
import SuccessToast from './alert/SuccessToast';
import { GlobalStyles } from '@mui/material';


export const themeOptions: ThemeOptions = {
    palette: {
        primary: {
            main: '#87ceeb',
        },
        secondary: {
            main: '#F3F8EE',
        },
        error: {
            main: '#962718',
        },
        text: {
            primary: '#414042',
            secondary: '#808285',
            disabled: '#A2A2A3',
        },
        info: {
            main: '#5C6971',
        },
    },
};

function App() {

    const theme = createTheme(themeOptions);


    return (
        <div className="App">
            <ThemeProvider theme={theme}>
                <CssBaseline />
                <GlobalStyles
                    styles={{
                        '*::-webkit-scrollbar': {
                            width: '3px',            // Set scrollbar width
                            height: '3px',           // Set scrollbar height for horizontal scrollbars
                        },
                        '*::-webkit-scrollbar-thumb': {
                            borderRadius: '3px',    // Rounded corners for the scrollbar thumb
                        },
                        '*::-webkit-scrollbar-track': {
                            backgroundColor: '#87ceeb',     // Track color
                        },
                    }}
                />
                <AuthProvider>
                    <SuccessProvider>
                        <ErrorProvider>
                            <UserProvider>
                                <SessionManager />
                                <Toast />
                                <SuccessToast />
                                <Routes>
                                    <Route path="/login" element={<LoginPage />} />
                                    <Route path="/forgotPassword" element={<ForgotPasswordPage />} />
                                    <Route path="/passwordreset" element={<ResetPasswordPage />} />
                                    <Route path="/register" element={<RegisterUserPage />} />
                                    <Route path="/" element={<ProtectedRoute />}>
                                        <Route path="dashboard/*" element={<HomePage />} />
                                        <Route path={"component/test"} element={<ComponentTesterPage />} />
                                    </Route>
                                </Routes>
                            </UserProvider>
                        </ErrorProvider>
                    </SuccessProvider>
                </AuthProvider>
            </ThemeProvider>

        </div>
    );
}

export default App;
