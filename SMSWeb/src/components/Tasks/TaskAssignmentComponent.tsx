import React from "react";
import { Button, Grid } from "@mui/material";
import { ITaskAssignment, IVUser } from "../../api/Schema";
import { FormInputFieldProps } from "../Form/FormInputField";
import { FormProvider, useForm } from "react-hook-form";
import { UserActions } from "../../api/actions/UserActions";
import { DataDropdownProps } from "../DropDown/DataDropdown";
import { IAssignUserTaskReq, IBlocks, IUpdateUserTaskAssignmentReq, IVUserTask } from "../../api/Payload";
import { BlockActions } from "../../api/actions/BlockActions";
import GridForm, { GridTitleProp, GridInnerItemProp } from "../Form/GridForm";
import AddIcon from '@mui/icons-material/Add';
import { UserTaskActions } from "../../api/actions/UserTaskActions";
import ShowForPermissionComponent from "../Utils/ShowForPermissionComponent";
import WindowPopup from "../Window/WindowPopup";
import AddOtherNewUsersForm from "../Users/AddOtherNewUsersForm";
import { Codes } from "../Utils/DictionaryCodes";
import { useErrorContext } from "../../context/ErrorContext";
import { useSuccessContext } from "../../context/SuccessContext";

interface TaskAssignmentComponentProps {
  task: IVUserTask;
  assignedTask?: ITaskAssignment;
  setAddPopup: React.Dispatch<React.SetStateAction<boolean>>;
  addUserPopup: boolean;
  setAddUserPopup: React.Dispatch<React.SetStateAction<boolean>>
}

interface ITaskAssignmentForm {
  id?: string,
  userId: string,
  startDate: Date,
  endDate?: Date,
  newUser?: string,
  dictWorkStatusId: string,
  approvedBy: string,
  blockId: string,
  active?: boolean,
}

const TaskAssignmentComponent: React.FC<TaskAssignmentComponentProps> = ({ task, assignedTask, setAddPopup, addUserPopup, setAddUserPopup }) => {

  const methods = useForm<ITaskAssignmentForm>({
    defaultValues: { ...assignedTask, },
  });

  const handleError = useErrorContext()

  const successMessage = useSuccessContext()

  const onSubmit = async (data: ITaskAssignmentForm) => {
    if (assignedTask && assignedTask?.id) {
      UserTaskActions.UpdateAssignTask({ ...data, id: assignedTask.id, taskId: task.taskId } as IUpdateUserTaskAssignmentReq).then(res => {
        if (res.payload) {
          successMessage.handleSuccess("Task updataed Successfully")
        } else {
          handleError.handleError({ message: "Error in Updating Task", code: "", error: true })
        }
      });
    } else {
      UserTaskActions.AssignTask({ ...data, taskId: task.taskId } as IAssignUserTaskReq).then(res => {
        if (res.payload) {
          successMessage.handleSuccess("Task assigned Successfully")
        } else {
          handleError.handleError({ message: "Error in Assigning Task", code: "", error: true })
        }
      })
    }
  };

  const formFieldsData: FormInputFieldProps<ITaskAssignmentForm>[] = [
    {
      label: 'Assign it to',
      name: 'userId',
      registerName: `userId` as const,
      isRequired: true,
      dataDropdownProps: {
        onChange: (v: IVUser) => v.userRoleId && methods.setValue("userId", v.userRoleId),
        getById: (valueId: string) => UserActions.GetUserListFilter({ id: valueId }, 100, 0).then(res => res.payload),
        getByFilter: (obj: object, limit: number, offset: number) => UserActions.GetUserListFilter({ ...obj }, limit, offset).then(res => res.payload),
        label: 'Assign it to',
        labelColumn: "username",
        valueId: assignedTask?.userId,
        uniqueId: "userRoleId",
        filterKey: "firstName",
      } as DataDropdownProps<IVUser>,
      gridItem: { xs: 12, sm: 10 },
    },
    {
      label: 'Add',
      isRequired: true,
      name: 'newUser',
      registerName: `newUser` as const,
      type: 'react-node',
      reactNode: <Button color="primary" onClick={() => { setAddUserPopup(true); }} startIcon={<AddIcon />} >
        Add
      </Button>,
      gridItem: { xs: 12, sm: 2 },
    },
    {
      label: 'Start Date',
      name: 'startDate',
      isRequired: true,
      value: assignedTask?.startDate,
      type: 'datetime-local',
      registerName: `startDate` as const,
      gridItem: { xs: 12, sm: 6 },
    },
    {
      label: 'End Date',
      name: 'endDate',
      isRequired: false,
      value: assignedTask?.endDate,
      type: 'datetime-local',
      registerName: `endDate` as const,
      gridItem: { xs: 12, sm: 6 },
    },
    {
      label: 'Approved By',
      name: 'approvedBy',
      registerName: `approvedBy` as const,
      isRequired: true,
      dataDropdownProps: {
        onChange: (v: IVUser) => v.userRoleId && methods.setValue("approvedBy", v.userRoleId),
        getById: (valueId: string) => UserActions.GetUserListFilter({ id: valueId }, 100, 0).then(res => res.payload),
        getByFilter: (obj: object, limit: number, offset: number) => UserActions.GetUserListFilter({ ...obj, }, limit, offset).then(res => res.payload),
        label: 'Approved By',
        labelColumn: "username",
        valueId: assignedTask?.approvedBy,
        uniqueId: "userRoleId",
        filterKey: "firstname",
      } as DataDropdownProps<IVUser>,
      gridItem: { xs: 12, sm: 6 },
    },
    {
      label: 'Block',
      name: 'blockId',
      registerName: `blockId` as const,
      isRequired: true,
      dataDropdownProps: {
        onChange: (v: IBlocks) => {
          methods.setValue("blockId", v.id)
        },
        getById: (valueId: string) => BlockActions.GetBlocksListFilter({ id: valueId }, 1000, 0).then(res => res.payload),
        getByFilter: (obj: object, limit: number, offset: number) => BlockActions.GetBlocksListFilter(obj, limit, offset).then(res => res.payload),
        label: 'Block',
        labelColumn: "name",
        uniqueId: "id",
        valueId: assignedTask?.blockId,
        filterKey: "name",
      } as DataDropdownProps<IBlocks>,
      gridItem: { xs: 12, sm: 6 },
    },
    {
      label: 'Work status',
      name: 'dictWorkStatusId',
      registerName: `dictWorkStatusId` as const,
      isRequired: true,
      dictionaryDropdownProps: {
        onChange: (v) => { methods.setValue("dictWorkStatusId", v.id); return null },
        valueId: assignedTask?.dictWorkStatusId,
        code: Codes.WM_WORK_STATUS,
        label: 'Work Status'
      },
      gridItem: { xs: 12, sm: 6 }
    },
    {
      label: 'Active',
      isRequired: true,
      name: 'active',
      registerName: `active` as const,
      type: 'checkbox',
      value: assignedTask?.active,
      gridItem: { xs: 12, sm: 2 },
    },
  ];

  const gridTitle: GridTitleProp = {
    title: `Assign ${task.displayName} Task `,
    xs: 12,
    sm: 12,
    variant: 'h6',
  };

  const gridInnerItem: GridInnerItemProp = {
    xs: 12,
    spacing: 2,
  };

  return <><FormProvider {...methods}>
    <form onSubmit={methods.handleSubmit((data) => onSubmit(data))}>
      <GridForm
        items={[formFieldsData]}
        xs={12}
        spacing={2}
        title={gridTitle}
        innerItem={gridInnerItem}
      />
      <Grid container justifyContent="flex-end" spacing={2}>
        <Grid item>
          <Button
            type="submit"
            variant="contained"
            sx={{ mt: 3, mb: 2 }}
          >
            {assignedTask && assignedTask.id ? 'Update' : 'Create'}
          </Button>
        </Grid>
        <Grid item>
          <Button
            type="submit"
            onClick={(e) => {
              setAddPopup(false)
            }}
            style={{ backgroundColor: "red" }}
            variant="contained"
            sx={{ mt: 3, mb: 2 }}
          >
            Cancel
          </Button>
        </Grid>
      </Grid>
    </form>
  </FormProvider>
    {addUserPopup && <ShowForPermissionComponent component={true} permissions={[Codes.WM_EDIT_WORK_TASKS]}>
      <WindowPopup
        width="70%"
        open={addUserPopup}
        setOpen={setAddUserPopup}
      >
        <AddOtherNewUsersForm
          setAddPopup={setAddUserPopup}
        />
      </WindowPopup>
    </ShowForPermissionComponent>}
  </>;
};

export default TaskAssignmentComponent;

