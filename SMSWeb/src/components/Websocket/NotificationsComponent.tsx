import React, { useEffect, useState } from "react";
import {
    Badge,
    IconButton,
    Popover,
    List,
    ListItem,
    ListItemAvatar,
    ListItemText,
    Typography,
    Avatar,
    Divider,
    Box,
    Tooltip,
    useMediaQuery,
    useTheme,
} from "@mui/material";
import NotificationsIcon from "@mui/icons-material/Notifications";
import NotificationsActiveIcon from "@mui/icons-material/NotificationsActive";
import { getTenantId, url } from "../../config/Global";
import { INotifications, NotificationsActions } from "../../api/actions/NotificationsActions";

const NotificationsComponent: React.FC = () => {
    const [notifications, setNotifications] = useState<Array<INotifications>>([]);
    const [unreadCount, setUnreadCount] = useState<number>(0);
    const [error, setError] = useState<string | null>(null);
    const [anchorEl, setAnchorEl] = useState<HTMLElement | null>(null);

    const theme = useTheme();
    const isMobile = useMediaQuery(theme.breakpoints.down("sm"));

    useEffect(() => {
        const eventSource = new EventSource(
            `${url("")}notifications?X-AUTH-TOKEN=${localStorage.getItem("session")}&TENANT-ID=${getTenantId()}`
        );

        eventSource.onmessage = (event: MessageEvent) => {
            let newNotification = event.data;

            try {
                newNotification = JSON.parse(newNotification) as INotifications;
                setNotifications((prev) => [
                    ...prev,
                    newNotification,
                ]);
            } catch (error) {

            }

            setUnreadCount((prev) => prev + 1);
        };

        eventSource.onerror = (err) => {
            console.error("EventSource failed:", err);
            setError("Failed to connect to notifications.");
            eventSource.close();
        };

        return () => {
            eventSource.close();
        };
    }, []);

    const handleNotificationClick = (event: React.MouseEvent<HTMLElement>) => {
        setAnchorEl(anchorEl ? null : event.currentTarget);
        NotificationsActions.MarkReadNotifications({ id: notifications.map(v => v.id) }).then(res => {
            if (res.payload && unreadCount > 0) {
                setUnreadCount(0)
            }
        });
    };

    const handleClose = () => setAnchorEl(null);

    const open = Boolean(anchorEl);
    const id = open ? "notifications-popover" : undefined;

    return (
        <div>
            {/* Notification Icon with Badge */}
            <Tooltip title="Notifications">
                <><IconButton color="inherit" onClick={handleNotificationClick} size={!isMobile ? "medium" : "small"}>
                    <Badge badgeContent={unreadCount} color="error">
                        {unreadCount > 0 ? <NotificationsActiveIcon fontSize={!isMobile ? "medium" : "small"} /> : <NotificationsIcon fontSize={!isMobile ? "medium" : "small"} />}
                    </Badge>
                </IconButton>
                    {isMobile && <span style={{ textAlign: 'left' }}>
                        Notifications
                    </span>}
                </>
            </Tooltip>

            {/* Popover for displaying notifications */}
            <Popover
                id={id}
                open={open}
                anchorEl={anchorEl}
                onClose={handleClose}
                anchorOrigin={{
                    vertical: "bottom",
                    horizontal: "right",
                }}
                sx={{
                    "& .MuiPopover-paper": {
                        width: isMobile ? "90vw" : "300px", // Responsive width
                        padding: "8px",
                        boxShadow: "0px 0px 10px rgba(0, 0, 0, 0.2)",
                        borderRadius: "8px",
                        backgroundColor: "#f9f9f9",
                        maxHeight: "70vh", // Limit the height to fit on mobile screens
                        overflowY: "auto",
                    },
                }}
            >
                <Typography
                    variant={isMobile ? "h6" : "h5"}
                    sx={{ padding: "8px 16px", fontSize: isMobile ? "1rem" : "1.25rem" }}
                >
                    Notifications
                </Typography>
                <Divider />
                <List sx={{ padding: 0 }}>
                    {notifications.length === 0 ? (
                        <ListItem>
                            <ListItemText primary="No new notifications" />
                        </ListItem>
                    ) : (
                        notifications.map((notification, index) => (
                            <Box key={index} sx={{ padding: "8px 0" }}>
                                <ListItem alignItems="flex-start" sx={{ padding: "8px" }}>
                                    <ListItemAvatar>
                                        <Avatar sx={{ backgroundColor: "#3f51b5" }}>
                                            <NotificationsActiveIcon />
                                        </Avatar>
                                    </ListItemAvatar>
                                    <ListItemText
                                        primary={notification.message}
                                        secondary={notification.createdAt && new Date(notification.createdAt).toLocaleString()}
                                        sx={{ color: "#333", fontSize: isMobile ? "0.875rem" : "1rem" }}
                                    />
                                </ListItem>
                                {index < notifications.length - 1 && <Divider />}
                            </Box>
                        ))
                    )}
                </List>
            </Popover>
        </div>
    );
};

export default NotificationsComponent;
