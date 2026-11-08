import { FormProvider, useForm } from "react-hook-form";
import { IHouseTenants, IUserRole } from "../../api/Payload";
import { useHouse } from "../../context/HouseContext";
import { HouseActions } from "../../api/actions/HouseActions";
import { IVUser } from "../../api/Schema";
import { FormInputFieldProps } from "../Form/FormInputField";
import GridForm, { GridInnerItemProp, GridTitleProp } from "../Form/GridForm";
import { Grid, Button } from "@mui/material";
import { DataDropdownProps } from "../DropDown/DataDropdown";
import { UserActions } from "../../api/actions/UserActions";
import { useEffect } from "react";

interface AddHouseTenantsProps {
    initialData?: IHouseTenants;
    setAddPopup: React.Dispatch<React.SetStateAction<boolean>>
}

const UpdateHouseTenants: React.FC<AddHouseTenantsProps> = ({ initialData, setAddPopup }) => {
    const methods = useForm<IHouseTenants>({
        defaultValues: initialData,
    });

    const houseContext = useHouse();

    const dateFormat = (value: any) => {
        const assignedValue = value && (value as string)
        if (assignedValue) {
            const dt = (new Date(assignedValue).toISOString().split('.')[0]).split(":");
            return dt[0] + ":" + dt[1]
        }
    }

    const getHouseListAndClose = () => {
        HouseActions.GetHousesTenantsList({}, 100, 0, { houseId: houseContext.editHouseContext?.id }).then(results => {
            if (results?.payload)
                houseContext.setHouseTenants(results.payload)
            houseContext.setEditHouseTenantContext(undefined)
            setAddPopup(false)
        })
    }

    const onSubmit = (formData: IHouseTenants) => {
        if (houseContext.editHouseTenantContext?.id) {
            HouseActions.UpdateHouseTenantsData({ ...formData, id: houseContext.editHouseTenantContext.id }).then(() => {
                getHouseListAndClose()
            })
        }
    }

    const formDataProp: FormInputFieldProps<IHouseTenants>[][] = [[
        {
            label: 'Rental Price',
            name: 'rentalPrice',
            type: 'double',
            value: initialData?.rentalPrice,
            registerName: `rentalPrice` as const,
            gridItem: { xs: 12, sm: 6 }
        },
        { label: 'Security Deposit', name: 'securityDeposit', registerName: `securityDeposit` as const, type: 'double', value: initialData?.securityDeposit, gridItem: { xs: 12, sm: 6 } },
        { label: 'Available From', name: 'availableFrom', registerName: `availableFrom` as const, type: 'date', value: initialData?.availableFrom, gridItem: { xs: 12, sm: 4 }, onValueChange: (value: any) => methods.setValue("availableFrom", value) },
        { label: 'Lease Start Date', name: 'leaseStartDate', registerName: `leaseStartDate` as const, type: 'date', value: initialData?.leaseStartDate, gridItem: { xs: 12, sm: 4 }, onValueChange: (value: any) => methods.setValue("leaseStartDate", value) },
        { label: 'Lease End Date', name: 'leaseEndDate', registerName: `leaseEndDate` as const, type: 'date', value: initialData?.leaseEndDate, gridItem: { xs: 12, sm: 4 }, onValueChange: (value: any) => methods.setValue("leaseEndDate", value) },
        {
            label: 'Tenant',
            name: 'tenantId',
            registerName: `tenantId` as const,
            dataDropdownProps: {
                onChange: (v: IVUser) => {
                    methods.setValue("tenantId", v.userRoleId);
                },
                valueId: initialData?.tenantId,
                getById: (valueId: string) => UserActions.GetUserListFilter({}, 1000, 0, { id: valueId }).then(res => res.payload),
                getByFilter: (obj, limit, offset) => UserActions.GetUserListFilter(obj, 1000, 0, {}).then(res => res.payload),
                label: 'Tenant',
                labelColumn: "username",
                uniqueId: "userRoleId",
                filterKey: "username",
            } as DataDropdownProps<IUserRole>,
            gridItem: { xs: 12, sm: 6 }
        },
    ]]

    const gridTitle: GridTitleProp = {
        title: 'House Tenants Information',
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
                        {houseContext.editHouseTenantContext?.id ? 'Update' : 'Create'}
                    </Button>
                </Grid>
                <Grid item>
                    <Button
                        type="submit"
                        onClick={(e) => {
                            houseContext.setEditHouseTenantContext(undefined)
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

export default UpdateHouseTenants