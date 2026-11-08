import { FormInputFieldProps } from '../Form/FormInputField';
import GridForm, { GridInnerItemProp, GridTitleProp } from '../Form/GridForm';
import { FormProvider, useForm } from 'react-hook-form';
import { Grid, Button } from '@mui/material';
import { useUser } from '../../context/UserContext';
import { IVSociety } from '../../api/Schema';
import { Codes } from '../Utils/DictionaryCodes';
import { SocietyActions } from '../../api/actions/SocietyActions';
import { DataDropdownProps } from '../DropDown/DataDropdown';
import { IUserLoginReq } from '../../api/Payload';
import { UserActions } from '../../api/actions/UserActions';
import { useAuth } from '../../context/AuthContext';

interface AddUserFormProps {
    setAddPopup: React.Dispatch<React.SetStateAction<boolean>>
}


const UserForm: React.FC<AddUserFormProps> = ({ setAddPopup }) => {

    const methods = useForm<IUserLoginReq>({
        defaultValues: {},
    });

    const userContext = useUser()

    const auth = useAuth()

    const handleFormChange = (name: keyof IUserLoginReq, value: any) => {
        methods.setValue(name, value);
    };

    const societyField: FormInputFieldProps<IUserLoginReq>[] = [{
        label: 'Society',
        name: 'societyId',
        registerName: `societyId` as const,
        onlyReadFC: () => !auth.authUser?.isAdmin,
        dataDropdownProps: {
            onChange: (v: IVSociety) => {
                if (v.id)
                    methods.setValue("societyId", v.id || auth?.society?.id || "");
            },
            getById: (valueId: string) => SocietyActions.GetSocietyListFilter({ id: valueId }, 1000, 0).then(res => res.payload),
            getByFilter: (obj: object, limit: number, offset: number) => SocietyActions.GetSocietyListFilter(obj, limit, offset).then(res => res.payload),
            label: 'Society',
            labelColumn: "title",
            uniqueId: "id",
            filterKey: "title",
        } as DataDropdownProps<IVSociety>,
        gridItem: { xs: 12, sm: 12 }
    }]

    const otherFields: FormInputFieldProps<IUserLoginReq>[] = [
        { label: 'Contact Email', name: 'contactEmail', type: 'text', isRequired: true, gridItem: { xs: 12, sm: 12 }, onValueChange: (value: any) => handleFormChange("contactEmail", value) },
        { label: 'Contact Phone', name: 'contactPhone', type: 'text', isRequired: true, gridItem: { xs: 12, sm: 12 }, onValueChange: (value: any) => handleFormChange("contactPhone", value) },
        {
            label: 'Permission Group',
            name: 'dictPermissionGroupId',
            registerName: `dictPermissionGroupId` as const,
            dictionaryDropdownProps: {
                onChange: (v) => { methods.setValue("dictPermissionGroupId", v.id); return null; },
                code: Codes.WM_PERMISSION_GROUP,
                label: 'Permission Group'
            },
            gridItem: { xs: 12, sm: 12 }
        }
        // Add other fields as needed
    ]

    const formFields: FormInputFieldProps<IUserLoginReq>[][] = auth.authUser?.isAdmin ? [[...societyField, ...otherFields]] : [otherFields]

    const gridInnerItem: GridInnerItemProp = {
        xs: 12,
        sm: 12,
        spacing: 2
    };

    const onSubmit = (data: IUserLoginReq) => {
        const societyId = data.societyId || (auth.society && auth.society?.id)
        if (societyId)
            UserActions.RegisterUser({ ...data, societyId: societyId }).then(() => {
                setAddPopup(false)
            })
    }

    const gridTitle: GridTitleProp = {
        title: 'Add New User',
        xs: 12,
        sm: 12,
        variant: 'h6',
    };

    return (
        <FormProvider {...methods}>
            <form onSubmit={methods.handleSubmit((data) => onSubmit(data))}>
                <GridForm
                    items={formFields}
                    xs={12}
                    title={gridTitle}
                    spacing={2}
                    innerItem={gridInnerItem}
                />
                <Grid container justifyContent="flex-end" spacing={2}>
                    <Grid item>
                        <Button
                            type="submit"
                            variant="contained"
                            sx={{ mt: 3, mb: 2 }}
                        >
                            {userContext.editUserContext?.userRoleId ? 'Update' : 'Create'}
                        </Button>
                    </Grid>
                    <Grid item>
                        <Button
                            onClick={(e) => {
                                userContext.setEditUserContext(undefined)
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
        </FormProvider >
    );
};

export default UserForm;
