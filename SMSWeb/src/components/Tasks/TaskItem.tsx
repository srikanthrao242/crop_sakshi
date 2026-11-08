import React, { useEffect, useState } from "react";
import {
    Box,
    Typography,
    IconButton,
    Tooltip,
    Paper,
    Divider,
    Menu,
    MenuItem,
} from "@mui/material";
import EditIcon from '@mui/icons-material/Edit';
import DeleteIcon from '@mui/icons-material/Delete';
import AssignmentIcon from '@mui/icons-material/Assignment'; // Task Assignment Icon
import MoreVertIcon from '@mui/icons-material/MoreVert'; // Icon for options (tooltip trigger)
import CheckIcon from '@mui/icons-material/Check'; // Approve Icon
import CloseIcon from '@mui/icons-material/Close'; // Decline Icon
import { IVUserTask } from "../../api/Payload";
import { Codes } from "../Utils/DictionaryCodes";
import ShowForPermissionComponent from "../Utils/ShowForPermissionComponent";
import WindowPopup from "../Window/WindowPopup";
import TaskAssignmentComponent from "./TaskAssignmentComponent";
import CreateTaskComponent from "./CreateTaskComponent";

interface TaskItemProps {
    task: IVUserTask;
    onEdit?: (task: IVUserTask) => void;
    onDelete?: (task: IVUserTask) => void;
    onApprove?: (task: IVUserTask, displayName: string) => void;  // Approve prop
    onDecline?: (task: IVUserTask, displayName: string) => void;  // Decline prop
}

const TaskItem: React.FC<TaskItemProps> = ({ task, onEdit, onDelete, onApprove, onDecline }) => {
    const [isAssignTaskOpen, setIsAssignTaskOpen] = useState(false);
    const [isEditTaskOpen, setIsEditTaskOpen] = useState(false);
    const [addUserPopup, setAddUserPopup] = useState(false);
    const [menuAnchorEl, setMenuAnchorEl] = useState<null | HTMLElement>(null); // Menu state for tooltip

    useEffect(() => {
        if (addUserPopup) {
            setIsEditTaskOpen(false);
        }
    }, [addUserPopup]);

    const handleOpenMenu = (event: React.MouseEvent<HTMLElement>) => {
        setMenuAnchorEl(event.currentTarget);
    };

    const handleCloseMenu = () => {
        setMenuAnchorEl(null);
    };

    return (
        <Paper
            elevation={2}
            sx={{
                padding: 2,
                marginBottom: 1.5,
                borderRadius: 1,
                border: '1px solid #e0e0e0',
                backgroundColor: task.workApprovalStatusDisplayName === 'Approved' ? '#d0f0c0' : task.workApprovalStatusDisplayName === 'Declined' ? '#ffe6e6' : '#fafafa',
                position: 'relative',
                display: 'flex',
                flexDirection: 'column',
                maxWidth: 250,
                overflow: 'hidden',
            }}
        >
            {/* Approve/Decline Options in Tooltip */}
            <ShowForPermissionComponent component={false} permissions={[Codes.WM_EDIT_WORK_TASKS_STATUS]}>
                <Box sx={{
                    position: 'absolute',
                    top: 8,
                    right: 8,
                }}>
                    <Tooltip title="Options">
                        <IconButton
                            onClick={handleOpenMenu}
                            size="small"
                            sx={{ '&:hover': { backgroundColor: '#e3f2fd' } }}
                        >
                            <MoreVertIcon />
                        </IconButton>
                    </Tooltip>
                    <Menu
                        anchorEl={menuAnchorEl}
                        open={Boolean(menuAnchorEl)}
                        onClose={handleCloseMenu}
                    >

                        <MenuItem onClick={() => {
                            onApprove && onApprove(task, 'Approved');
                            handleCloseMenu();
                        }}>
                            <CheckIcon sx={{ marginRight: 1 }} /> Approve
                        </MenuItem>
                        <MenuItem onClick={() => {
                            onDecline && onDecline(task, 'Declined');
                            handleCloseMenu();
                        }}>
                            <CloseIcon sx={{ marginRight: 1 }} /> Decline
                        </MenuItem>
                    </Menu>
                </Box>
            </ShowForPermissionComponent>
            <Box>
                <Typography variant="h6" gutterBottom sx={{ fontWeight: 'bold' }}>
                    {task.displayName}
                </Typography>
                <Typography variant="body2" gutterBottom sx={{ color: 'text.secondary' }}>
                    {task.description}
                </Typography>
                <Typography variant="caption" color="textSecondary">
                    Created at: {task.createdAt && new Date(task.createdAt).toLocaleDateString()}
                </Typography>
            </Box>

            <Divider sx={{ marginY: 1 }} />

            <Box display="flex" justifyContent="flex-end" alignItems="center" gap={1}>
                {isAssignTaskOpen && <ShowForPermissionComponent component={true} permissions={[Codes.WM_EDIT_WORK_TASKS]}>
                    <Tooltip title="Assign Task">
                        <IconButton
                            onClick={() => setIsAssignTaskOpen(!isAssignTaskOpen)}
                            color="primary"
                            sx={{ '&:hover': { backgroundColor: '#e3f2fd' } }}
                        >
                            <AssignmentIcon />
                        </IconButton>
                    </Tooltip>
                </ShowForPermissionComponent>}

                {isEditTaskOpen && <ShowForPermissionComponent component={true} permissions={[Codes.WM_EDIT_WORK_TASKS]}>
                    <Tooltip title="Edit Task">
                        <IconButton
                            onClick={() => {
                                onEdit && onEdit(task);
                                setIsEditTaskOpen(!isEditTaskOpen);
                            }}
                            color="primary"
                            sx={{ '&:hover': { backgroundColor: '#e3f2fd' } }}
                        >
                            <EditIcon />
                        </IconButton>
                    </Tooltip>
                </ShowForPermissionComponent>}

                <ShowForPermissionComponent permissions={[Codes.WM_EDIT_WORK_TASKS]}>
                    <Tooltip title="Delete Task">
                        <IconButton
                            onClick={() => onDelete && onDelete(task)}
                            color="error"
                            sx={{ '&:hover': { backgroundColor: '#ffebee' } }}
                        >
                            <DeleteIcon />
                        </IconButton>
                    </Tooltip>
                </ShowForPermissionComponent>
            </Box>

            {/* Create Task Popup */}

            {isEditTaskOpen && task.blockId && (<ShowForPermissionComponent component={true} permissions={[Codes.WM_EDIT_WORK_TASKS]}>
                <WindowPopup
                    width="70%"
                    open={isEditTaskOpen}
                    setOpen={setIsEditTaskOpen}
                >
                    <CreateTaskComponent
                        blockId={task.blockId}
                        setAddPopup={setIsEditTaskOpen}
                        initialData={task}
                    />
                </WindowPopup>
            </ShowForPermissionComponent>)}


            {/* Task Assignment Popup */}

            {isAssignTaskOpen && (<ShowForPermissionComponent component={true} permissions={[Codes.WM_EDIT_WORK_TASKS]}>
                <WindowPopup
                    width="60%"
                    height="60%"
                    open={isAssignTaskOpen}
                    setOpen={setIsAssignTaskOpen}
                >
                    <TaskAssignmentComponent
                        task={task}
                        setAddPopup={() => setIsAssignTaskOpen(false)}
                        addUserPopup={addUserPopup}
                        setAddUserPopup={setAddUserPopup}
                    />
                </WindowPopup>
            </ShowForPermissionComponent>)}

        </Paper>
    );
};

export default TaskItem;
