import React, { useState, useEffect } from "react";
import { Grid, Box, Chip, Divider, Button } from "@mui/material";
import { UserTaskActions } from "../../api/actions/UserTaskActions";
import TaskItem from "./TaskItem";
import { useUserTask } from "../../context/UserTaskContext";
import { DictionaryActions } from "../../api/actions/DictionaryActions";
import { Codes } from "../Utils/DictionaryCodes";
import { IDictionary, IUserTask } from "../../api/Schema";
import { IVUserTask } from "../../api/Payload";
import { useAuth } from "../../context/AuthContext";
import { useNavigate } from "react-router";

const TaskListComponent: React.FC = () => {
    const [selectedBlockId, setSelectedBlockId] = useState<string>("");
    const [approvalStatus, setApprovalStatus] = useState<IDictionary[]>([]);
    const taskContext = useUserTask();
    const auth = useAuth()
    const navigate = useNavigate()

    const [approvedByTasks, setApprovedByTasks] = useState<IVUserTask[]>([])
    const [assignedByTasks, setAssignedByTasks] = useState<IVUserTask[]>([])

    useEffect(() => {
        DictionaryActions.GetDictionaryListFilter(
            { dictionaryTypeCode: Codes.WM_WORK_APPROVAL_STATUS },
            100, 0
        ).then(res => {
            if (res.payload) {
                setApprovalStatus(res.payload);
            }
        });
    }, []);

    useEffect(() => {
        if (taskContext.blockId) setSelectedBlockId(taskContext.blockId);
    }, [taskContext.blockId]);

    useEffect(() => {
        if (taskContext.filter) handleFilter();
    }, [taskContext.filter]);

    const handleFilter = () => {
        if (selectedBlockId) {
            UserTaskActions.GetAllTasks(taskContext.filter, { blockId: selectedBlockId }, 100, 0).then(
                (res) => taskContext.setUserTasks(res.payload || [])
            );
        }
    };

    useEffect(() => {
        if (taskContext.userTasks.length > 0) {
            setApprovedByTasks(taskContext.userTasks.filter(v => v.approverUser === auth.loggedInUser?.username));
            setAssignedByTasks(taskContext.userTasks.filter(v => v.assignedUser === auth.loggedInUser?.username))
        }
    }, [taskContext.userTasks])

    const Task = (task: IVUserTask) => {
        return (
            <Grid
                item
                xs={12}  // Full width on extra-small screens (mobile)
                sm={6}   // Half width on small screens
                md={3}   // 1/3rd width on medium screens
                lg={4}   // 1/4th width on large screens
                key={task.id}
                sx={{
                    display: 'flex',
                    justifyContent: 'center',
                    alignItems: 'flex-start',
                }}
            >
                <TaskItem
                    key={task.id}
                    task={task}
                    onEdit={() => taskContext.setEditUserTaskContext(task)}
                    onDelete={() => {
                        if (task.id) {
                            taskContext.setEditUserTaskContext(undefined);
                            UserTaskActions.DeleteTask({ id: task.id }).then(() => handleFilter());
                        }
                    }}
                    onApprove={(taskR, displayName) => {
                        taskContext.setEditUserTaskContext(undefined);
                        const dictId = approvalStatus.find(v => v.displayName === displayName);
                        if (taskR.taskId && dictId) {
                            UserTaskActions.UpdateUserTaskStatus({ taskId: taskR.taskId, dictWorkApprovalStatus: dictId.id })
                                .then(() => handleFilter());
                        }
                    }}
                    onDecline={(taskR, displayName) => {
                        taskContext.setEditUserTaskContext(undefined);
                        const dictId = approvalStatus.find(v => v.displayName === displayName);
                        if (taskR.taskId && dictId) {
                            UserTaskActions.UpdateUserTaskStatus({ taskId: taskR.taskId, dictWorkApprovalStatus: dictId.id })
                                .then((res) => {
                                    if (res.payload) {
                                        handleFilter();
                                    }
                                });
                        }
                    }}
                />
            </Grid>
        );
    };

    return (
        <Box sx={{ maxHeight: 500, overflowY: "auto", padding: 2 }}>
            <Grid container spacing={2}>
                <Grid item xs={12} sm={12} alignItems="center">
                    <Button onClick={() => navigate("/dashboard/all-tasks")}>All Task list</Button>
                </Grid>
                <Grid item xs={12} sm={12} alignItems="center">
                    <Divider>
                        <Chip label="Assigned Tasks" size="small" />
                    </Divider>
                </Grid>
                <Grid item xs={12}>
                    <Grid container spacing={2}>
                        {assignedByTasks && assignedByTasks.length > 0 ? (
                            assignedByTasks.map((task) => Task(task))
                        ) : (
                            <Grid item xs={12}>
                                <p>No tasks assigned you.</p>
                            </Grid>
                        )}
                    </Grid>
                </Grid>

                <Grid item xs={12} sm={12} alignItems="center">
                    <Divider>
                        <Chip label="Approver Tasks" size="small" />
                    </Divider>
                </Grid>
                <Grid item xs={12}>
                    <Grid container spacing={2}>
                        {approvedByTasks && approvedByTasks.length > 0 ? (
                            approvedByTasks.map((task) => Task(task))
                        ) : (
                            <Grid item xs={12}>
                                <p>No one assigned you as approvar.</p>
                            </Grid>
                        )}
                    </Grid>
                </Grid>
            </Grid>
        </Box>
    );
};

export default TaskListComponent;
