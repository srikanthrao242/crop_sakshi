import { FormProvider, useForm } from "react-hook-form";
import { IHouseSales, IUserRole } from "../../api/Payload";
import { useHouse } from "../../context/HouseContext";
import { HouseActions } from "../../api/actions/HouseActions";
import { IVUser } from "../../api/Schema";
import { FormInputFieldProps } from "../Form/FormInputField";
import GridForm, { GridInnerItemProp, GridTitleProp } from "../Form/GridForm";
import { Grid, Button } from "@mui/material";
import { DataDropdownProps } from "../DropDown/DataDropdown";
import { UserActions } from "../../api/actions/UserActions";
import { useEffect } from "react";

interface AddHouseSalesProps {
    initialData?: IHouseSales;
    setAddPopup: React.Dispatch<React.SetStateAction<boolean>>
}

const UpdateHouseSales: React.FC<AddHouseSalesProps> = ({ initialData, setAddPopup }) => {
    const methods = useForm<IHouseSales>({
        defaultValues: initialData,
    });

    const houseContext = useHouse();

    const getHouseListAndClose = () => {
        HouseActions.GetHousesTenantsList({}, 100, 0, { houseId: houseContext.editHouseContext?.id }).then(results => {
            if (results?.payload)
                houseContext.setHouseTenants(results.payload)
            houseContext.setEditHouseTenantContext(undefined)
            setAddPopup(false)
        })
    }

    const onSubmit = (formData: IHouseSales) => {
        if (houseContext.editHouseSaleContext?.id) {
            HouseActions.UpdateHouseSalesData({ ...formData, id: houseContext.editHouseSaleContext.id }).then(() => {
                getHouseListAndClose()
            })
        } else {
            HouseActions.CreateHouseSalesData(formData).then(() => {
                getHouseListAndClose()
            })
        }
    }

    const formDataProp: FormInputFieldProps<IHouseSales>[][] = [[
        { label: 'Available From', name: 'availableFrom', registerName: `availableFrom` as const, type: 'date', value: initialData?.availableFrom, gridItem: { xs: 12, sm: 6 }, onValueChange: (value: any) => methods.setValue("availableFrom", value) },
        { label: 'Sale Date', name: 'saleDate', registerName: `saleDate` as const, type: 'date', value: initialData?.saleDate, gridItem: { xs: 12, sm: 6 }, onValueChange: (value: any) => methods.setValue("saleDate", value) },
        {
            label: 'Buyer Id',
            name: 'buyerId',
            registerName: `buyerId` as const,
            dataDropdownProps: {
                onChange: (v: IVUser) => {
                    methods.setValue("buyerId", v.userRoleId);
                },
                valueId: initialData?.buyerId,
                getById: (valueId: string) => UserActions.GetUserListFilter({}, 1000, 0, { id: valueId }).then(res => res.payload),
                getByFilter: (obj, limit, offset) => UserActions.GetUserListFilter(obj, 1000, 0, {}).then(res => res.payload),
                label: 'Tenant',
                labelColumn: "username",
                uniqueId: "userRoleId",
                filterKey: "username",
            } as DataDropdownProps<IUserRole>,
            gridItem: { xs: 12, sm: 12 }
        },
    ]]

    const gridTitle: GridTitleProp = {
        title: 'House Sales Information',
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
                        {houseContext.editHouseSaleContext?.id ? 'Update' : 'Create'}
                    </Button>
                </Grid>
                <Grid item>
                    <Button
                        type="submit"
                        onClick={(e) => {
                            houseContext.setEditHouseSaleContext(undefined)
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

export default UpdateHouseSales