import { FormProvider, useForm } from "react-hook-form";
import { IVUser } from "../../api/Schema";
import { useUser } from "../../context/UserContext";
import GridForm, { GridInnerItemProp } from "../Form/GridForm";
import { FormInputFieldProps } from "../Form/FormInputField";
import { Codes } from "../Utils/DictionaryCodes";
import { Button, Grid, useMediaQuery, useTheme } from "@mui/material";
import { UserActions } from "../../api/actions/UserActions";
import { useEffect, useState } from "react";

interface EditUserFormProps {
    setEditPopup?: React.Dispatch<React.SetStateAction<boolean>>
}


const UpdateUserForm: React.FC<EditUserFormProps> = ({ setEditPopup }) => {

    const methods = useForm<IVUser>({
        defaultValues: {},
    });

    const theme = useTheme();

    const isMobile = useMediaQuery(theme.breakpoints.down('sm'));

    const userContext = useUser()

    const [user, setUser] = useState<IVUser | null>(null)

    useEffect(() => {
        if (userContext.editUserContext?.userRoleId) {
            setUser(userContext.editUserContext)
        }
    }, [userContext.editUserContext])


    const formFields = (userLocal: IVUser): FormInputFieldProps<IVUser>[][] => [[
        { label: 'Username', name: 'username', value: userLocal?.username, type: 'text', onlyRead: true, isRequired: true, gridItem: { xs: 12, sm: 8 } },
        { label: 'Title', name: 'title', value: userLocal?.title, type: 'text', onlyRead: false, isRequired: true, gridItem: { xs: 12, sm: 4 } },
        { label: 'First Name', name: 'firstName', value: userLocal?.firstName, type: 'text', onlyRead: false, isRequired: true, gridItem: { xs: 12, sm: 4 } },
        { label: 'Middle Name', name: 'middleName', value: userLocal?.middleName, type: 'text', onlyRead: false, isRequired: true, gridItem: { xs: 12, sm: 4 } },
        { label: 'Last Name', name: 'lastName', value: userLocal?.lastName, type: 'text', onlyRead: false, isRequired: true, gridItem: { xs: 12, sm: 4 } },
        { label: 'Date of birth', name: 'dateOfBirth', value: userLocal?.dateOfBirth, type: 'date', onlyRead: false, isRequired: true, gridItem: { xs: 12, sm: 6 } },
        {
            label: 'Gender',
            name: 'dictGenderId',
            registerName: `dictGenderId` as const,
            dictionaryDropdownProps: {
                onChange: (v) => { methods.setValue("dictGenderId", v.id); return null; },
                code: Codes.WM_GENDER,
                valueId: userLocal?.dictGenderId,
                label: 'Gender'
            },
            gridItem: { xs: 12, sm: 6 }
        },
        {
            label: 'Education Level',
            name: 'dictEducationLevelId',
            registerName: `dictEducationLevelId` as const,
            dictionaryDropdownProps: {
                onChange: (v) => { methods.setValue("dictEducationLevelId", v.id); return null; },
                code: Codes.WM_EDUCATION_LEVEL,
                valueId: userLocal?.dictEducationLevelId,
                label: 'Education Level'
            },
            gridItem: { xs: 12, sm: 6 }
        },
        {
            label: 'Ethnicity',
            name: 'dictEthnicityId',
            registerName: `dictEthnicityId` as const,
            dictionaryDropdownProps: {
                onChange: (v) => { methods.setValue("dictEthnicityId", v.id); return null; },
                code: Codes.WM_ETHNICITY,
                valueId: userLocal?.dictEthnicityId,
                label: 'Ethnicity'
            },
            gridItem: { xs: 12, sm: 6 }
        },
        {
            label: 'Race',
            name: 'dictRaceId',
            registerName: `dictRaceId` as const,
            dictionaryDropdownProps: {
                onChange: (v) => { methods.setValue("dictRaceId", v.id); return null; },
                code: Codes.WM_RACE,
                valueId: userLocal?.dictRaceId,
                label: 'Race'
            },
            gridItem: { xs: 12, sm: 6 }
        },
        {
            label: 'Marital Status',
            name: 'dictMaritalStatusId',
            registerName: `dictMaritalStatusId` as const,
            dictionaryDropdownProps: {
                onChange: (v) => { methods.setValue("dictMaritalStatusId", v.id); return null; },
                code: Codes.WM_MARITAL_STATUS,
                valueId: userLocal?.dictMaritalStatusId,
                label: 'Marital Status'
            },
            gridItem: { xs: 12, sm: 6 }
        }
        // Add other fields as needed
    ]];

    const gridInnerItem: GridInnerItemProp = {
        xs: 12,
        sm: 12,
        spacing: 2
    };

    const onSubmit = (data: any) => {
        const payload = { ...data, userRoleId: user?.userRoleId, personId: user?.personId }
        UserActions.UpdateUserProfile(payload).then(() => {
            UserActions.GetUserListFilter({}, 1000, 0).then(results => {
                if (results !== null && !("error" in results))
                    if (results?.payload)
                        userContext.setUsers(results.payload)
                userContext.setEditUserContext(undefined)
                setEditPopup && setEditPopup(false);
            })
        });
    }



    return <div style={{
        position: 'relative',
        maxHeight: isMobile ? '500px' : '500px', // Adjust max height based on screen size
        overflowY: 'auto',
        padding: '5px',
        width: '100%',
        boxSizing: 'border-box' // Ensure padding and border are included in the element's total width and height
    }}>  <FormProvider {...methods}>
            <form onSubmit={methods.handleSubmit((data) => onSubmit(data))}>
                <GridForm
                    items={(user && formFields(user)) || []}
                    xs={12}
                    spacing={2}
                    innerItem={gridInnerItem}
                />
                <Grid container>
                    <Grid item xs={6}></Grid>
                    <Grid item xs={3}>
                        <Button
                            type="submit"
                            variant="contained"
                            sx={{ mt: 3, mb: 2 }}
                        >
                            {'Update'}
                        </Button>
                    </Grid>
                    <Grid item xs={3}>
                        <Button
                            onClick={(e) => {
                                userContext.setEditUserContext(undefined)
                                setEditPopup && setEditPopup(false);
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
    </div>
}

export default UpdateUserForm