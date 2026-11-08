import { FormProvider, useForm } from "react-hook-form";
import { IBlocks, IWaterReadingSettings } from "../../api/Payload";
import { WaterReadingsActions } from "../../api/actions/WaterReadingsActions";
import { FormInputFieldProps } from "../Form/FormInputField";
import GridForm, { GridInnerItemProp, GridTitleProp } from "../Form/GridForm";
import { Grid, Button } from "@mui/material";
import { BlockActions } from "../../api/actions/BlockActions";
import { DataDropdownProps } from "../DropDown/DataDropdown";
import { useEffect, useState } from "react";

const WaterSettingsForm: React.FC = ({ }) => {
    const methods = useForm<IWaterReadingSettings>({
        defaultValues: {},
    });

    const [intermediateBlockData, setIntermediateBlockData] = useState<string | undefined>()
    const [intermediateData, setIntermediateData] = useState<IWaterReadingSettings | undefined>()

    const getWaterReadingsListAndClose = () => {
        WaterReadingsActions.GetWaterReadingSettings({ blockId: intermediateBlockData, monthYear: { month: new Date().getMonth() + 1, year: new Date().getFullYear() } }).then(results => {
            if (results !== null && !("error" in results))
                if (results?.payload) {
                    setIntermediateData(results.payload)
                }
        })
    }

    useEffect(() => {
        if (intermediateData) {
            methods.reset(intermediateData)
            setFormData(formDataProp())

        }
    }, [intermediateData])

    useEffect(() => {
        if (intermediateBlockData) {
            getWaterReadingsListAndClose()
        }
    }, [intermediateBlockData])


    const onSubmit = (formData: IWaterReadingSettings) => {
        var payload = {
            blockId: formData.blockId || intermediateBlockData,
            monthYear: {
                month: formData.month,
                year: formData.year
            },
            costPerMl: formData.costPerMl
        } as any
        if (intermediateData?.id) {
            payload["id"] = formData.id;
            WaterReadingsActions.UpdateWaterReadingSettings(payload).then(() => {
                getWaterReadingsListAndClose()
            })
        } else {
            WaterReadingsActions.AddWaterReadingSettings(payload).then(() => {
                getWaterReadingsListAndClose()
            })
        }
    }

    const [formData, setFormData] = useState<FormInputFieldProps<IWaterReadingSettings>[][]>([])

    useEffect(() => {
        setFormData(formDataProp())
    }, [])

    const formDataProp = (): FormInputFieldProps<IWaterReadingSettings>[][] => [[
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
                valueId: intermediateBlockData || intermediateData?.blockId,
                uniqueId: "id",
                filterKey: "name",
            } as DataDropdownProps<IBlocks>,
            gridItem: { xs: 12, sm: 12 },
        },
        /* {
             label: 'House',
             name: 'houseId',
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
             gridItem: { xs: 12, sm: 12 },
         },*/
        {
            label: 'Pervious Month Cost',
            name: 'previousCostPerMl',
            value: intermediateData?.previousCostPerMl,
            type: 'number',
            registerName: `previousCostPerMl` as const,
            gridItem: { xs: 12, sm: 12 },
        },
        {
            label: 'Cost Per Ml',
            name: 'costPerMl',
            isRequired: true,
            value: intermediateData?.costPerMl,
            type: 'double',
            registerName: `costPerMl` as const,
            gridItem: { xs: 12, sm: 12 },
        },
        {
            label: 'Year',
            name: 'year',
            isRequired: true,
            value: intermediateData?.year,
            type: 'year',
            registerName: `year` as const,
            gridItem: { xs: 12, sm: 6 },
        },
        {
            label: 'Month',
            name: 'month',
            isRequired: true,
            value: intermediateData?.month,
            type: 'month',
            registerName: `month` as const,
            gridItem: { xs: 12, sm: 6 },
        },
    ]]

    const gridTitle: GridTitleProp = {
        title: '',
        xs: 12,
        sm: 12,
        variant: 'h6',
    };

    const gridInnerItem: GridInnerItemProp = {
        xs: 12,
        spacing: 2,
    };

    return <div style={{ padding: 20 }}><FormProvider {...methods}>
        <form onSubmit={methods.handleSubmit((data) => onSubmit(data))}>
            <GridForm
                items={formData}
                xs={12}
                spacing={2}
                title={gridTitle}
                innerItem={gridInnerItem}
            />
            <Grid container>
                <Grid item xs={12} sm={6}>
                    <Button
                        type="submit"
                        variant="contained"
                        sx={{ mt: 3, mb: 2 }}
                    >
                        Add
                    </Button>
                </Grid>
                <Grid item xs={12} sm={6}>
                    <Button
                        type="submit"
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
    </div>;
}

export default WaterSettingsForm