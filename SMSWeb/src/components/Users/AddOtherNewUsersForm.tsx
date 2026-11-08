import { FormProvider, useForm } from "react-hook-form";
import { IVUser } from "../../api/Schema";
import { FormInputFieldProps } from "../Form/FormInputField";
import GridForm, { GridInnerItemProp, GridTitleProp } from "../Form/GridForm";
import { Grid, Button } from "@mui/material";
import { UserActions } from "../../api/actions/UserActions";
import { useAuth } from "../../context/AuthContext";
import { useErrorContext } from "../../context/ErrorContext";
import { UnhandledAPIError } from "../../error/ResponseError";

interface ICreateUserRequest {
    firstName: string;
    lastName: string;
    middleName?: string;
    dateOfBirth?: Date;
    email: string;
    phone: string;
    active: boolean;
}

interface AddOtherNewUsersFormProps {
    initialData?: IVUser,
    setAddPopup: React.Dispatch<React.SetStateAction<boolean>>
}

const AddOtherNewUsersForm: React.FC<AddOtherNewUsersFormProps> = ({ initialData, setAddPopup }) => {
    const methods = useForm<ICreateUserRequest>({
        defaultValues: initialData,
    });

    const auth = useAuth()
    const { handleError } = useErrorContext();

    const onSubmit = (formData: ICreateUserRequest) => {
        if (auth.society?.id)
            UserActions.AddPerson({ ...formData, secure: "Nothing", token: auth.society.id, username: formData.phone }).then((res) => {
                if (res.payload && res.payload === true) {
                    setAddPopup(false)
                } else {
                    handleError(UnhandledAPIError("Not able add person"))
                }
            })
    }

    const formDataProp: FormInputFieldProps<ICreateUserRequest>[][] = [[
        {
            label: 'First Name',
            isRequired: true,
            name: 'firstName',
            value: initialData?.firstName,
            registerName: `firstName` as const,
            gridItem: { xs: 12, sm: 6 }
        },
        {
            label: 'Last Name',
            isRequired: true,
            name: 'lastName',
            value: initialData?.lastName,
            registerName: `lastName` as const,
            gridItem: { xs: 12, sm: 3 }
        },
        {
            label: 'Middle Name',
            isRequired: false,
            name: 'middleName',
            value: initialData?.middleName,
            registerName: `middleName` as const,
            gridItem: { xs: 12, sm: 3 }
        },
        {
            label: 'Email',
            isRequired: true,
            name: 'email',
            value: initialData?.email,
            registerName: `email` as const,
            gridItem: { xs: 12, sm: 12 }
        },
        {
            label: 'Phone Number',
            isRequired: true,
            name: 'phone',
            value: initialData?.phone,
            registerName: `phone` as const,
            gridItem: { xs: 12, sm: 6 }
        },
        {
            label: 'Date of birth',
            name: 'dateOfBirth',
            isRequired: false,
            value: initialData?.dateOfBirth,
            type: 'date',
            registerName: `dateOfBirth` as const,
            gridItem: { xs: 12, sm: 6 },
        },
        { label: 'Active', name: 'active', isRequired: true, registerName: `active` as const, type: 'checkbox', value: initialData?.active, gridItem: { xs: 12, sm: 2 } },
    ]]

    const gridTitle: GridTitleProp = {
        title: 'Add New User',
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
                        {initialData?.userRoleId ? 'Update' : 'Create'}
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
    </FormProvider >;
}

export default AddOtherNewUsersForm