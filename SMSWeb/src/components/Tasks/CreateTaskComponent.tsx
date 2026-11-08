import { FormProvider, useForm } from "react-hook-form";
import { IDictionary } from "../../api/Schema";
import { FormInputFieldProps } from "../Form/FormInputField";
import { Codes } from "../Utils/DictionaryCodes";
import GridForm, { GridInnerItemProp, GridTitleProp } from "../Form/GridForm";
import { Grid, Button } from "@mui/material";
import { useUserTask } from "../../context/UserTaskContext";
import { IAddUserTask, IUpdateUserTask, UserTaskActions } from "../../api/actions/UserTaskActions";
import { IVUserTask } from "../../api/Payload";

interface AddTaskFormProps {
    initialData?: IVUserTask;
    blockId: string;
    setAddPopup: React.Dispatch<React.SetStateAction<boolean>>
}

const CreateTaskComponent: React.FC<AddTaskFormProps> = ({ initialData, blockId, setAddPopup }) => {
    const methods = useForm<IAddUserTask>({
        defaultValues: { ...initialData, },
    });

    const taskContext = useUserTask();

    const getTaskListAndClose = () => {
        UserTaskActions.GetAllTasks({}, { blockId: blockId }, 1000, 0).then(res => {
            taskContext.setUserTasks(res.payload || [])
            taskContext.setEditUserTaskContext(undefined)
            setAddPopup(false)
        })
    }

    const onSubmit = (formData: IAddUserTask) => {
        if (taskContext.editUserTaskContext?.id) {
            UserTaskActions.UpdateTask({ ...formData, blockId: blockId, id: taskContext.editUserTaskContext.id } as IUpdateUserTask).then(() => {
                getTaskListAndClose()
            })
        } else {
            UserTaskActions.AddTask({ ...formData, blockId: blockId } as IAddUserTask).then(() => {
                getTaskListAndClose()
            })
        }
    }

    const handleDictionaryWorkDurationChange = (value: IDictionary | null) => {
        if (value?.id)
            methods.setValue('dictWorkDuration', value?.id);
        return null
    };

    const handleDictionaryTypeWorkChange = (value: IDictionary | null) => {
        if (value?.id)
            methods.setValue('typeOfWork', value?.id);
        return null
    };

    const formDataProp: FormInputFieldProps<IAddUserTask>[][] = [[
        {
            label: 'Name',
            name: 'displayName',
            value: initialData?.displayName,
            registerName: `displayName` as const,
            gridItem: { xs: 12, sm: 10 }
        },
        { label: 'Active', name: 'active', registerName: `active` as const, type: 'checkbox', value: initialData?.active, gridItem: { xs: 12, sm: 2 } },
        { label: 'Description', name: 'description', registerName: `description` as const, type: 'text', value: initialData?.description, gridItem: { xs: 12, sm: 12 } },
        {
            label: 'Type of Work',
            name: 'typeOfWork',
            registerName: `houseGroup` as const,
            dictionaryDropdownProps: {
                onChange: (v) => handleDictionaryTypeWorkChange(v),
                valueId: initialData?.workTypeId,
                code: Codes.WM_WORK_TYPES,
                label: 'Work type'
            },
            gridItem: { xs: 12, sm: 6 }
        },
        {
            label: 'Work Duration',
            name: 'dictWorkDuration',
            registerName: `dictWorkDuration` as const,
            dictionaryDropdownProps: {
                onChange: (v) => handleDictionaryWorkDurationChange(v),
                valueId: initialData?.workDurationId,
                code: Codes.WM_WORK_DURATION,
                label: 'Work Duration'
            },
            gridItem: { xs: 12, sm: 6 }
        },
    ]]

    const gridTitle: GridTitleProp = {
        title: 'House Information',
        xs: 12,
        sm: 12,
        variant: 'h6',
    };

    const gridInnerItem: GridInnerItemProp = {
        xs: 12,
        spacing: 2,
    };

    return <FormProvider {...methods}>
        <form onSubmit={methods.handleSubmit((data) => onSubmit(data))}>
            <GridForm
                items={formDataProp}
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
                        {taskContext.editUserTaskContext?.id ? 'Update' : 'Create'}
                    </Button>
                </Grid>
                <Grid item>
                    <Button
                        type="submit"
                        onClick={(e) => {
                            taskContext.setEditUserTaskContext(undefined)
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
    </FormProvider >;
}

export default CreateTaskComponent