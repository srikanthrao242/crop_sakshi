import React, { useState, useEffect } from "react";
import { Grid, FormControl, InputLabel, MenuItem, Select } from "@mui/material";
import { UserTaskActions } from "../../api/actions/UserTaskActions";
import { useUserTask } from "../../context/UserTaskContext";
import GridDataComponent from "../DataGrid/GridDataComponent";
import { GridColDef, GridValueGetterParams } from "@mui/x-data-grid";
import { BlockActions } from "../../api/actions/BlockActions";
import { IBlocks, IVUserTask } from "../../api/Payload";
import ShowForPermissionComponent from "../Utils/ShowForPermissionComponent";
import WindowPopup from "../Window/WindowPopup";
import { Codes } from "../Utils/DictionaryCodes";
import TaskAssignmentComponent from "./TaskAssignmentComponent";
import { ITaskAssignment } from "../../api/Schema";

const columns: GridColDef[] = [
    {
        field: 'displayName',
        headerName: 'Name',
        width: 200,
        editable: false,
        valueGetter: (params: GridValueGetterParams) =>
            `${params.row.displayName}`,
    },
    {
        field: 'startDate',
        headerName: 'Start Date',
        width: 200,
        editable: false,
        type: 'Date'
    },
    {
        field: 'endDate',
        headerName: 'End Date',
        width: 200,
        editable: false,
        type: 'Date'
    },
    {
        field: 'assignedUser',
        headerName: 'Assigned to',
        width: 200,
        editable: false,
        type: 'text'
    },
    {
        field: 'approverUser',
        headerName: 'Approved By',
        width: 200,
        editable: false,
        type: 'text'
    },
    { field: 'workApprovalStatusDisplayName', width: 200, headerName: 'Status', type: 'text' },
];

interface IEditorTool {
    selectedBlockId?: string,
    setSelectedBlockId: React.Dispatch<React.SetStateAction<string>>
}

function EditToolbar(props: IEditorTool) {

    const [blocks, setBlocks] = useState<IBlocks[]>([]);

    useEffect(() => {
        BlockActions.GetBlocksListFilter({}, 1000, 0, {}).then((res) => setBlocks(res.payload || []));
    }, []);

    return () =>
        <Grid container padding={2}>
            <Grid item xs={4}>
                <FormControl fullWidth>
                    <InputLabel>Block</InputLabel>
                    <Select
                        value={props.selectedBlockId}
                        onChange={(e) => props.setSelectedBlockId(e.target.value)}
                    >
                        {blocks.map((block) => (
                            <MenuItem key={block.id} value={block.id}>
                                {block.name}
                            </MenuItem>
                        ))}
                    </Select>
                </FormControl>
            </Grid>
        </Grid>;
}


const AllTasksListForm: React.FC = () => {
    const [selectedBlockId, setSelectedBlockId] = useState<string>("");
    const [limit, setLimit] = React.useState(100)
    const [offset, setOffset] = React.useState(0)
    const [isAssignTaskOpen, setIsAssignTaskOpen] = useState(false);
    const [addUserPopup, setAddUserPopup] = useState(false);
    const [assignedTask, setAssignedTask] = useState<ITaskAssignment>()

    const taskContext = useUserTask();

    useEffect(() => {
        if (selectedBlockId) handleFilter();
    }, [selectedBlockId]);

    const handleFilter = () => {
        if (selectedBlockId) {
            UserTaskActions.GetAllTasks(taskContext.filter, { blockId: selectedBlockId }, 100, 0).then(
                (res) => taskContext.setUserTasks(res.payload || [])
            );
        }
    };

    const toTaskAssignment = (task: IVUserTask) => {
        var payload = {
            id: task.id,
            userId: task.userId,
            startDate: task.startDate,
            endDate: task.endDate,
            dictWorkStatusId: task.dictWorkStatusId,
            approvedBy: task.approvedBy,
            blockId: task.blockId,
            active: task.active,
        } as ITaskAssignment
        return payload;
    }

    return (<>
        <GridDataComponent data={taskContext.userTasks}
            actionButtons={true}
            columnDefinitions={columns}
            setLimit={setLimit}
            limit={limit}
            rowIdCol={"taskId"}
            handleEdit={(v) => {
                setIsAssignTaskOpen(!isAssignTaskOpen)
                taskContext.setEditUserTaskContext(v)
                setAssignedTask(toTaskAssignment(v))
            }}
            ToolBar={EditToolbar({ setSelectedBlockId: setSelectedBlockId, selectedBlockId: selectedBlockId })}
            setOffset={setOffset}
        />

        {isAssignTaskOpen && taskContext.editUserTaskContext && (<ShowForPermissionComponent component={true} permissions={[Codes.WM_EDIT_WORK_TASKS]}>
            <WindowPopup
                width="60%"
                height="60%"
                open={isAssignTaskOpen}
                setOpen={setIsAssignTaskOpen}
            >
                <TaskAssignmentComponent
                    task={taskContext.editUserTaskContext}
                    setAddPopup={() => setIsAssignTaskOpen(false)}
                    addUserPopup={addUserPopup}
                    assignedTask={assignedTask && toTaskAssignment(assignedTask)}
                    setAddUserPopup={setAddUserPopup}
                />
            </WindowPopup>
        </ShowForPermissionComponent>)}

    </>
    );
};

export default AllTasksListForm;
