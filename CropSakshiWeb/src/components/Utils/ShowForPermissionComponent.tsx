import { PropsWithChildren, useEffect, useMemo, useState } from "react";
import { useAuth } from "../../context/AuthContext";
import { Stack, Snackbar, Alert } from "@mui/material";

let checker = (arr: string[], target: string[]) => target.every(v => arr.includes(v));

export function usePermission(p: Array<string>) {
    const auth = useAuth();
    const permissions = auth.authUser?.permissions?.map(v => v.permissionCode) || [];
    const hasPermission = useMemo(() => checker(permissions, p), [permissions, p]);
    return p.length === 0 || hasPermission;
}

export interface ShowComponentProperties {
    permissions: Array<string>,
    component?: boolean
}

export default function ShowForPermissionComponent(props: PropsWithChildren<ShowComponentProperties>) {
    const { permissions, component = false } = props;
    const show = usePermission(permissions);
    const [errorOpen, setErrorOpen] = useState<boolean>(false);

    // Effect to handle permission changes and show Snackbar accordingly
    useEffect(() => {
        if (!show && component) {
            setErrorOpen(true);
        }
    }, [show, component, permissions]);  // Include permissions dependency to track permission changes

    const handleErrorClose = (event?: React.SyntheticEvent | Event, reason?: string) => {
        if (reason === 'clickaway') {
            return;
        }
        setErrorOpen(false);
    };

    return (
        <>
            {show ? (
                props.children
            ) : (
                component && (
                    <Stack spacing={2} sx={{ width: '100%' }}>
                        <Snackbar
                            anchorOrigin={{ vertical: "top", horizontal: "right" }}
                            open={errorOpen}
                            autoHideDuration={3000}
                            onClose={handleErrorClose}
                        >
                            <Alert onClose={handleErrorClose} severity="error" sx={{ width: '100%' }}>
                                {"You do not have the required permissions to access this content."}
                            </Alert>
                        </Snackbar>
                    </Stack>
                )
            )}
        </>
    );
}
