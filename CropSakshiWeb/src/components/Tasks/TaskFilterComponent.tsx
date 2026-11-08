import React, { useState, useEffect } from "react";
import {
    Box,
    TextField,
    Select,
    MenuItem,
    InputLabel,
    FormControl,
    Button,
    Grid,
} from "@mui/material";
import { IBlocks } from "../../api/Payload";
import { BlockActions } from "../../api/actions/BlockActions";
import { UserTaskActions } from "../../api/actions/UserTaskActions";
import ShowForPermissionComponent from "../Utils/ShowForPermissionComponent";
import WindowPopup from "../Window/WindowPopup";
import CreateTaskComponent from "./CreateTaskComponent";
import { useUserTask } from "../../context/UserTaskContext";
import { Codes } from "../Utils/DictionaryCodes";

const TaskFilterComponent: React.FC = () => {
    const [blocks, setBlocks] = useState<IBlocks[]>([]);
    const [isCreateTaskOpen, setIsCreateTaskOpen] = useState(false);

    const taskContext = useUserTask();

    useEffect(() => {
        BlockActions.GetBlocksListFilter({}, 1000, 0, {}).then((res) => setBlocks(res.payload || []));
    }, []);

    const handleFilter = () => {
        if (taskContext.blockId) {
            UserTaskActions.GetAllTasks(taskContext.filter, { blockId: taskContext.blockId }, 100, 0).then(res =>
                taskContext.setUserTasks(res.payload || [])
            );
        }
    };

    return (
        <Box sx={{ padding: 2 }}>
            {/* Search and Filter Options */}
            <Grid container spacing={2} padding={2}>
                <Grid item xs={12}>
                    <FormControl fullWidth>
                        <InputLabel>Block</InputLabel>
                        <Select
                            value={taskContext.blockId}
                            onChange={(e) => taskContext.setBlockId(e.target.value)}
                        >
                            {blocks.map((block) => (
                                <MenuItem key={block.id} value={block.id}>
                                    {block.name}
                                </MenuItem>
                            ))}
                        </Select>
                    </FormControl>
                </Grid>

                {/* Task Name */}
                <Grid item xs={12}>
                    <TextField
                        label="Task Name"
                        fullWidth
                        value={taskContext.filter?.displayName || ''}
                        onChange={(e) =>
                            taskContext.setFilter({ ...taskContext.filter, displayName: e.target.value })
                        }
                    />
                </Grid>

                {/* Description */}
                <Grid item xs={12}>
                    <TextField
                        label="Description"
                        fullWidth
                        value={taskContext.filter?.description || ''}
                        onChange={(e) =>
                            taskContext.setFilter({ ...taskContext.filter, description: e.target.value })
                        }
                    />
                </Grid>

                {/* Start Date */}
                <Grid item xs={12}>
                    <TextField
                        label="Start Date"
                        type="datetime-local"
                        fullWidth
                        value={taskContext.filter?.dateRange?.from?.toISOString().slice(0, 16) || ''}
                        onChange={(e) =>
                            taskContext.setFilter({
                                ...taskContext.filter,
                                dateRange: { ...taskContext.filter.dateRange, from: new Date(e.target.value) },
                            })
                        }
                        InputLabelProps={{ shrink: true }}
                    />
                </Grid>

                {/* End Date */}
                <Grid item xs={12}>
                    <TextField
                        label="End Date"
                        type="datetime-local"
                        fullWidth
                        value={taskContext.filter?.dateRange?.to?.toISOString().slice(0, 16) || ''}
                        onChange={(e) =>
                            taskContext.setFilter({
                                ...taskContext.filter,
                                dateRange: { ...taskContext.filter?.dateRange, to: new Date(e.target.value) },
                            })
                        }
                        InputLabelProps={{ shrink: true }}
                    />
                </Grid>

                {/* Filter Button */}
                <Grid item xs={12}>
                    <Button variant="contained" color="primary" fullWidth onClick={handleFilter}>
                        Filter Tasks
                    </Button>
                </Grid>

                {/* Add New Task Button */}
                <Grid item xs={12}>
                    <Button variant="contained" color="primary" fullWidth onClick={() => {
                        taskContext.setEditUserTaskContext(undefined);
                        setIsCreateTaskOpen(true);
                    }}>
                        Add New Task
                    </Button>
                </Grid>
            </Grid>

            {/* Create Task Popup */}

            {isCreateTaskOpen && taskContext.blockId && (<ShowForPermissionComponent permissions={[Codes.WM_EDIT_WORK_TASKS]}>
                <WindowPopup
                    width="70%"
                    open={isCreateTaskOpen}
                    setOpen={setIsCreateTaskOpen}
                >
                    <CreateTaskComponent
                        blockId={taskContext.blockId}
                        setAddPopup={setIsCreateTaskOpen}
                        initialData={taskContext.editUserTaskContext}
                    />
                </WindowPopup>
            </ShowForPermissionComponent>)}

        </Box>
    );
};

export default TaskFilterComponent;
