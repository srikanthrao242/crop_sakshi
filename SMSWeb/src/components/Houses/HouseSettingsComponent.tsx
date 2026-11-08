import { FormProvider, useForm } from "react-hook-form";
import { IBlocks, IHouseMaintenanceSettings } from "../../api/Payload";
import { FormInputFieldProps } from "../Form/FormInputField";
import GridForm, { GridInnerItemProp, GridTitleProp } from "../Form/GridForm";
import { Grid, Button } from "@mui/material";
import { BlockActions } from "../../api/actions/BlockActions";
import { DataDropdownProps } from "../DropDown/DataDropdown";
import { useEffect, useState } from "react";
import { Codes } from "../Utils/DictionaryCodes";
import { HouseMaintenanceSettingsActions } from "../../api/actions/HouseSettingsActions";

const HouseSettingsComponent: React.FC = ({ }) => {
    const methods = useForm<IHouseMaintenanceSettings>({
        defaultValues: {},
    });

    const [intermediateBlockData, setIntermediateBlockData] = useState<string | undefined>()
    const [intermediateData, setIntermediateData] = useState<IHouseMaintenanceSettings | undefined>()

    const getHouseMaintenanceSettingsListAndClose = () => {
        HouseMaintenanceSettingsActions.GetHouseMaintenanceSettings({ blockId: intermediateBlockData, monthYear: { month: new Date().getMonth() + 1, year: new Date().getFullYear() } }).then(results => {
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
            getHouseMaintenanceSettingsListAndClose()
        }
    }, [intermediateBlockData])


    const onSubmit = (formData: IHouseMaintenanceSettings) => {
        var payload = {
            blockId: formData.blockId || intermediateBlockData,
            monthYear: {
                month: formData.month,
                year: formData.year
            },
            dictAreaUnitId: formData.dictAreaUnitId,
            cost: formData.cost
        } as any
        if (intermediateData?.id) {
            payload["id"] = formData.id;
            HouseMaintenanceSettingsActions.UpdateHouseMaintenanceSettings(payload).then(() => {
                getHouseMaintenanceSettingsListAndClose()
            })
        } else {
            HouseMaintenanceSettingsActions.AddHouseMaintenanceSettings(payload).then(() => {
                getHouseMaintenanceSettingsListAndClose()
            })
        }
    }

    const [formData, setFormData] = useState<FormInputFieldProps<IHouseMaintenanceSettings>[][]>([])

    useEffect(() => {
        setFormData(formDataProp())
    }, [])

    const formDataProp = (): FormInputFieldProps<IHouseMaintenanceSettings>[][] => [[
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
            label: 'Cost',
            name: 'cost',
            isRequired: true,
            value: intermediateData?.cost,
            type: 'double',
            registerName: `cost` as const,
            gridItem: { xs: 12, sm: 6 },
        },
        {
            label: 'Area Units',
            name: 'dictAreaUnitId',
            registerName: `dictAreaUnitId` as const,
            dictionaryDropdownProps: {
                onChange: (v) => { methods.setValue('dictAreaUnitId', v.id); return null },
                valueId: intermediateData?.dictAreaUnitId,
                code: Codes.WM_AREA_UNITS,
                label: 'Area Units'
            },
            gridItem: { xs: 12, sm: 6 }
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

export default HouseSettingsComponent