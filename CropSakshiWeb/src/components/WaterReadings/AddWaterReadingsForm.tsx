import { FormProvider, useForm } from "react-hook-form";
import { IBlocks, IWaterReadings, IUpdateWaterReadingsReq, IHouse, IAddWaterReadingsReq } from "../../api/Payload";
import { useWaterReadings } from "../../context/WaterReadingsContext";
import { WaterReadingsActions } from "../../api/actions/WaterReadingsActions";
import { FormInputFieldProps } from "../Form/FormInputField";
import GridForm, { GridInnerItemProp, GridTitleProp } from "../Form/GridForm";
import { Grid, Button } from "@mui/material";
import { BlockActions } from "../../api/actions/BlockActions";
import { DataDropdownProps } from "../DropDown/DataDropdown";
import { useEffect, useState } from "react";
import { HouseActions } from "../../api/actions/HouseActions";

interface AddBlockFormProps {
    initialData?: IWaterReadings;
    setAddPopup: React.Dispatch<React.SetStateAction<boolean>>
}

const AddWaterReadingsForm: React.FC<AddBlockFormProps> = ({ initialData, setAddPopup }) => {
    const methods = useForm<IWaterReadings>({
        defaultValues: initialData,
    });

    const [intermediateBlockData, setIntermediateBlockData] = useState<string | undefined>()
    const [intermediateData, setIntermediateData] = useState<IWaterReadings | undefined>(initialData)

    useEffect(() => {
        if (initialData) {
            setIntermediateData(initialData)
        }
    }, [initialData])

    const waterReadingsContext = useWaterReadings();

    const getWaterReadingsListAndClose = () => {
        WaterReadingsActions.GetWaterReadingsListFilter({}, 100, 0).then(results => {
            if (results !== null && !("error" in results))
                if (results?.payload)
                    waterReadingsContext.setWaterReadings(results.payload)
            waterReadingsContext.setEditWaterReadingsContext(undefined)
            setAddPopup(false)
        })
    }

    const onSubmit = (formData: IWaterReadings) => {
        if (waterReadingsContext.editWaterReadingsContext?.id) {
            WaterReadingsActions.UpdateWaterReadingsData({ ...formData, id: waterReadingsContext.editWaterReadingsContext.id } as IUpdateWaterReadingsReq).then(() => {
                getWaterReadingsListAndClose()
            })
        } else {
            WaterReadingsActions.AddWaterReadingsData(formData as IAddWaterReadingsReq).then(() => {
                getWaterReadingsListAndClose()
            })
        }
    }

    const formDataProp: FormInputFieldProps<IWaterReadings>[][] = [[
        {
            label: 'Block',
            name: 'blockId',
            isRequired: true,
            registerName: `blockId` as const,
            dataDropdownProps: {
                onChange: (v: IBlocks) => {
                    setIntermediateBlockData(v.id)
                    setIntermediateData(methods.getValues())
                    methods.setValue("blockId", v.id)
                },
                getById: (valueId: string) => BlockActions.GetBlocksListFilter({ id: valueId }, 1000, 0).then(res => res.payload),
                getByFilter: (obj: object, limit: number, offset: number) => BlockActions.GetBlocksListFilter(obj, limit, offset).then(res => res.payload),
                label: 'Block',
                labelColumn: "name",
                valueId: intermediateData?.blockId,
                uniqueId: "id",
                filterKey: "name",
            } as DataDropdownProps<IBlocks>,
            gridItem: { xs: 12, sm: 6 },
        },
        {
            label: 'House',
            name: 'houseId',
            isRequired: true,
            registerName: `houseId` as const,
            dataDropdownProps: {
                onChange: (v: IHouse) => v.id && methods.setValue("houseId", v.id),
                getById: (valueId: string) => HouseActions.GetHousesList({ id: valueId }, 100, 0).then(res => res.payload),
                getByFilter: (obj: object, limit: number, offset: number) => intermediateBlockData ? HouseActions.GetHousesList({ ...obj, blockId: intermediateBlockData }, limit, offset).then(res => res.payload) : Promise.all([]),
                label: 'House',
                labelColumn: "number",
                valueId: intermediateData?.houseId,
                uniqueId: "id",
                filterKey: "number",
            } as DataDropdownProps<IHouse>,
            gridItem: { xs: 12, sm: 6 },
        },
        {
            label: 'Reading',
            name: 'reading',
            isRequired: true,
            value: intermediateData?.reading,
            type: 'number',
            registerName: `reading` as const,
            gridItem: { xs: 12, sm: 5 },
        },
        {
            label: 'Year',
            name: 'year',
            isRequired: true,
            value: intermediateData?.year,
            type: 'year',
            registerName: `year` as const,
            gridItem: { xs: 12, sm: 3 },
        },
        {
            label: 'Month',
            name: 'month',
            isRequired: true,
            value: intermediateData?.month,
            type: 'month',
            registerName: `month` as const,
            gridItem: { xs: 12, sm: 2 },
        },
        {
            label: 'Override',
            name: 'isOverride',
            isRequired: true,
            value: intermediateData?.isOverride,
            type: 'checkbox',
            registerName: `isOverride` as const,
            gridItem: { xs: 12, sm: 2 },
        },
    ]]

    const gridTitle: GridTitleProp = {
        title: 'Water Readings Information',
        xs: 12,
        sm: 12,
        variant: 'h6',
    };

    const gridInnerItem: GridInnerItemProp = {
        xs: 12,
        spacing: 2,
    };

    return <FormProvider {...methods}>
        <form>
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
                        onClick={(e) => {
                            e.preventDefault()
                            onSubmit(methods.getValues())
                        }
                        }>
                        {waterReadingsContext.editWaterReadingsContext?.id ? 'Update' : 'Create'}
                    </Button>
                </Grid>
                <Grid item>
                    <Button
                        type="submit"
                        onClick={(e) => {
                            waterReadingsContext.setEditWaterReadingsContext(undefined)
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

export default AddWaterReadingsForm