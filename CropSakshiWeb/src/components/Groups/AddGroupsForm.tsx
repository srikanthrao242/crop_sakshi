import { FormProvider, useForm } from "react-hook-form";
import { IDictionary, IDictionaryType } from "../../api/Schema";
import { FormInputFieldProps } from "../Form/FormInputField";
import GridForm, { GridInnerItemProp, GridTitleProp } from "../Form/GridForm";
import { Grid, Button } from "@mui/material";
import { useGroup } from "../../context/GroupsContext";
import { DictionaryActions } from "../../api/actions/DictionaryActions";
import uuid from "react-uuid";

interface AddGroupFormProps {
    dictionaryType: IDictionaryType;
    initialData?: IDictionary;
    setAddPopup: React.Dispatch<React.SetStateAction<boolean>>
}

export interface IGroupForm {
    id?: string,
    code?: string,
    description: string,
    displayName: string,
    dictionaryTypeId: string,
    active: boolean
}

const AddGroupForm: React.FC<AddGroupFormProps> = ({ dictionaryType, initialData, setAddPopup }) => {
    const methods = useForm<IGroupForm>({
        defaultValues: initialData,
    });

    const groupContext = useGroup();

    const getGroupListAndClose = () => {
        DictionaryActions.GetDictionaryListFilter({ dictionaryTypeCode: groupContext.editGroupContext?.code }, 100, 0).then(results => {
            if (results !== null && !("error" in results))
                if (results?.payload)
                    groupContext.setDictionaries(results.payload)
            setAddPopup(false)
        })
    }

    const onSubmit = (formData: IGroupForm) => {
        if (initialData?.id) {
            DictionaryActions.UpdateDictionryToType({ ...formData, dictionaryTypeId: dictionaryType.id, code: `WM_${formData.displayName.toUpperCase()}`, id: initialData.id } as IDictionary).then(() => {
                getGroupListAndClose()
            })
        } else {
            DictionaryActions.AddDictionryToType({ ...formData, id: uuid(), dictionaryTypeId: dictionaryType.id, code: `WM_${formData.displayName.toUpperCase()}` } as IDictionary).then(() => {
                getGroupListAndClose()
            })
        }
    }

    const formDataProp: FormInputFieldProps<IGroupForm>[][] = [[
        {
            label: 'Display Name',
            name: 'displayName',
            value: initialData?.displayName,
            registerName: `displayName` as const,
            gridItem: { xs: 12, sm: 10 }
        },
        { label: 'Active', name: 'active', registerName: `active` as const, type: 'checkbox', value: initialData?.active, gridItem: { xs: 12, sm: 2 } },
        { label: 'Description', name: 'description', registerName: `description` as const, type: 'text', value: initialData?.description, gridItem: { xs: 12, sm: 12 } }
    ]]

    const gridTitle: GridTitleProp = {
        title: 'Group Information',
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
                        {initialData?.id ? 'Update' : 'Create'}
                    </Button>
                </Grid>
                <Grid item>
                    <Button
                        type="submit"
                        onClick={(e) => {
                            groupContext.setEditDictionaryContext(undefined)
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

export default AddGroupForm