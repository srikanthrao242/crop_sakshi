// EmailForm.tsx

import React, { useState } from 'react';
import { Grid, Button, Box } from '@mui/material';
import { Codes } from '../Utils/DictionaryCodes';
import { FormProvider, useForm } from 'react-hook-form';
import { FormInputFieldProps } from '../Form/FormInputField';
import GridForm, { GridInnerItemProp } from '../Form/GridForm';
import { useUser } from '../../context/UserContext';
import { UserActions } from '../../api/actions/UserActions';
import { IPermissionGroup } from '../../api/Payload';
import { PermissionsActions } from '../../api/actions/PermissionsActions';
import { IDictionary } from '../../api/Schema';

interface PermissionUpdateFormProps {

}

interface IPermissionUpdateFormData {
    dictPermissionGroupId: string,
    update: any
}

const PermissionUpdateForm: React.FC<PermissionUpdateFormProps> = ({ }) => {
    const userContext = useUser()

    const methods = useForm<IPermissionUpdateFormData>({
        defaultValues: {},
    });

    const [permissionGroups, setPermissionGroups] = useState<IPermissionGroup>();

    const [selectedGroup, setSelectedGroup] = useState<IDictionary>()


    React.useEffect(() => {
        PermissionsActions.GetPermissions({ code: selectedGroup?.code }).then((res) => {
            if (res.payload && res.payload.length > 0)
                setPermissionGroups(res.payload[0]);
        });
    }, [selectedGroup]);

    React.useEffect(() => {
        if (userContext.editUserContext?.userRoleId && userContext.editUserContext?.personId) {
            UserActions.GetUserPermission({ userRoleId: userContext.editUserContext.userRoleId }).then(res => {
                if (res.payload) {
                    userContext.setPermission(res.payload)
                    setPermissionGroups(res.payload)
                }
            })
        }
    }, [])

    const onSubmit = () => {
        if (userContext.editUserContext?.userRoleId && userContext.editUserContext?.personId && selectedGroup?.id) {
            const payload = {
                userRoleId: userContext.editUserContext?.userRoleId,
                personId: userContext.editUserContext?.personId,
                dictPermissionGroupId: selectedGroup?.id,
                active: true
            }

            UserActions.UpdateUserPermission(payload).then(res => {
                if (userContext.editUserContext?.userRoleId && userContext.editUserContext?.personId) {
                    UserActions.GetUserPermission({ userRoleId: userContext.editUserContext.userRoleId }).then(res => {
                        if (res.payload) {
                            userContext.setPermission(res.payload)
                        }
                    })
                }
            })
        }
    }

    const formDataProp = (): FormInputFieldProps<IPermissionUpdateFormData>[] => [
        {
            label: 'Permission Group',
            name: 'dictPermissionGroupId',
            registerName: `dictPermissionGroupId` as const,
            isRequired: true,
            dictionaryDropdownProps: {
                onChange: (v) => { v.id && setSelectedGroup(v); return null },
                valueId: selectedGroup?.id || userContext.permission?.id,
                code: Codes.WM_PERMISSION_GROUP,
                label: 'Permission Group'
            },
            gridItem: { xs: 12, sm: 8 }
        },
        {
            label: 'Update Permission Group',
            name: 'update',
            registerName: `update` as const,
            isRequired: true,
            type: 'react-node',
            reactNode:
                <Button
                    type="submit"
                    variant="contained"
                    sx={{ mt: 2, mb: 2 }}
                >
                    {'Update'}
                </Button>,
            gridItem: { xs: 12, sm: 2 }
        }
    ]

    const gridInnerItem: GridInnerItemProp = {
        xs: 12,
        spacing: 2,
    };

    return <><FormProvider {...methods}>
        <form onSubmit={methods.handleSubmit((data) => onSubmit())}>
            <GridForm
                items={[formDataProp()]}
                xs={12}
                spacing={2}
                innerItem={gridInnerItem}
            />
        </form>
    </FormProvider >
        {permissionGroups?.permissions && (
            <Grid item xs={12} sm={12}>
                <Box
                    sx={{
                        display: 'flex',
                        flexWrap: 'wrap',
                        gap: 1,
                        overflowX: 'auto',
                        maxHeight: '200px'
                    }}
                >
                    {permissionGroups?.permissions.map((permission) => (
                        <Button
                            key={permission.id}
                            variant="outlined"
                            title={permission.description}
                            sx={{
                                whiteSpace: 'nowrap',
                            }}
                        >
                            {permission.displayName}
                        </Button>
                    ))}
                </Box>
            </Grid>
        )}
    </>;
};

export default PermissionUpdateForm;
