import { FormProvider, useForm } from "react-hook-form";
import { IBlocks, IHouse } from "../../api/Payload";
import { FormInputFieldProps } from "../Form/FormInputField";
import GridForm, { GridInnerItemProp, GridTitleProp } from "../Form/GridForm";
import { Grid, Button } from "@mui/material";
import { useState } from "react";
import { BlockActions } from "../../api/actions/BlockActions";
import { DataDropdownProps } from "../DropDown/DataDropdown";
import { HouseActions } from "../../api/actions/HouseActions";
import { BillingActions } from "../../api/actions/BillingActions";

interface GenerateBillingFormProps {
    setAssignPopup: React.Dispatch<React.SetStateAction<boolean>>
}

const GenerateBillingForm: React.FC<GenerateBillingFormProps> = ({ setAssignPopup }) => {
    const methods = useForm<any>({
        defaultValues: {},
    });
    const [intermediateBlockData, setIntermediateBlockData] = useState<string>()



    const onSubmit = (formData: any) => {
        var payload = { description: formData.description, month: formData.month, year: formData.year } as any
        if (formData['allBlocks'] && formData['allHouses']) {
            BillingActions.GenerateToAllHousesInSociety(payload).then(() => setAssignPopup(false))
        } else if (formData['allBlocks']) {
            BillingActions.GenerateToAllHousesInSociety(payload).then(() => setAssignPopup(false))
        } else {
            payload['blockId'] = formData['blockId'];
            if (formData['allHouses']) {
                BillingActions.GenerateToAllHousesInBlock(payload).then(() => setAssignPopup(false))
            } else {
                payload['houseId'] = formData['houseId']
                //BillingActions.GenerateToHouse(payload).then(()=> setAssignPopup(false))
            }
        }
    }

    const formDataProp: FormInputFieldProps<any>[][] = [[
        {
            label: 'Description',
            name: 'description',
            registerName: `description` as const,
            gridItem: { xs: 12, sm: 12 },
        },
        {
            label: 'Block',
            name: 'blockId',
            registerName: `blockId` as const,
            dataDropdownProps: {
                onChange: (v: IBlocks) => {
                    setIntermediateBlockData(v.id)
                    methods.setValue("blockId", v.id)
                },
                getById: (valueId: string) => BlockActions.GetBlocksListFilter({ id: valueId }, 1000, 0).then(res => res.payload),
                getByFilter: (obj: object, limit: number, offset: number) => BlockActions.GetBlocksListFilter(obj, limit, offset).then(res => res.payload),
                label: 'Block',
                labelColumn: "name",
                uniqueId: "id",
                filterKey: "name",
            } as DataDropdownProps<IBlocks>,
            gridItem: { xs: 12, sm: 8 },
        },
        { label: 'All Blocks', name: 'allBlocks', registerName: `allBlocks` as const, type: 'checkbox', gridItem: { xs: 12, sm: 4 } },
        {
            label: 'House',
            name: 'houseId',
            registerName: `houseId` as const,
            dataDropdownProps: {
                onChange: (v: IHouse) => methods.setValue("houseId", v.id),
                getById: (valueId: string) => HouseActions.GetHousesList({ id: valueId }, 100, 0).then(res => res.payload),
                getByFilter: (obj: object, limit: number, offset: number) => HouseActions.GetHousesList({ ...obj, blockId: intermediateBlockData }, limit, offset).then(res => res.payload),
                label: 'House',
                labelColumn: "number",
                uniqueId: "id",
                filterKey: "number",
            } as DataDropdownProps<IHouse>,
            gridItem: { xs: 12, sm: 8 },
        },
        { label: 'All Houses', name: 'allHouses', registerName: `allHouses` as const, type: 'checkbox', gridItem: { xs: 12, sm: 4 } },
        {
            label: 'Year',
            name: 'year',
            type: 'year',
            value: new Date().getFullYear(),
            registerName: `year` as const,
            gridItem: { xs: 12, sm: 6 },
        },
        {
            label: 'Month',
            name: 'month',
            type: 'month',
            value: new Date().getMonth() + 1,
            registerName: `month` as const,
            gridItem: { xs: 12, sm: 6 },
        },
    ]]

    const gridTitle: GridTitleProp = {
        title: 'Generate Bill',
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
            <Grid container>
                <Grid item xs={6} />
                <Grid item xs={3}>
                    <Button
                        type="submit"
                        variant="contained"
                        sx={{ mt: 3, mb: 2 }}
                    >
                        {'Generate'}
                    </Button>
                </Grid>
                <Grid item xs={3}>
                    <Button
                        type="submit"
                        onClick={(e) => {
                            setAssignPopup(false)
                        }}
                        style={{ backgroundColor: "red" }}
                        variant="contained"
                        sx={{ mt: 3, mb: 0 }}
                    >
                        Cancel
                    </Button>
                </Grid>
            </Grid>
        </form>
    </FormProvider >;
}

export default GenerateBillingForm