import { FormProvider, useForm } from "react-hook-form";
import { IAddHouseReq, IBlocks, IHouse, IUpdateHouseReq } from "../../api/Payload";
import { useHouse } from "../../context/HouseContext";
import { HouseActions } from "../../api/actions/HouseActions";
import { IDictionary } from "../../api/Schema";
import { FormInputFieldProps } from "../Form/FormInputField";
import { Codes } from "../Utils/DictionaryCodes";
import GridForm, { GridInnerItemProp, GridTitleProp } from "../Form/GridForm";
import { Grid, Button } from "@mui/material";
import { BlockActions } from "../../api/actions/BlockActions";
import { DataDropdownProps } from "../DropDown/DataDropdown";
import { useEffect, useState } from "react";


const HouseRentalForm: React.FC = ({ }) => {
    const methods = useForm<IHouse>({
        defaultValues: {},
    });

    const houseContext = useHouse();

    const [initialData, setInitialData] = useState<IHouse>()

    const [intermediateBlockData, setIntermediateBlockData] = useState<IBlocks>()

    useEffect(() => {

        setInitialData(houseContext.editHouseContext)

    }, [houseContext.editHouseContext])



    const onSubmit = (formData: IHouse) => {
        if (houseContext.editHouseContext?.id) {
            HouseActions.UpdateHousesData({ ...formData, id: houseContext.editHouseContext.id } as IUpdateHouseReq).then(() => {
            })
        } else {
            HouseActions.AddHousesData(formData as IAddHouseReq).then(() => {
            })
        }
    }

    const handleDictionaryHouseStatusChange = (value: IDictionary | null) => {
        methods.setValue('dictHouseStatusId', value?.id);
        return null
    };

    const formDataProp: FormInputFieldProps<IHouse>[][] = [[

        {
            label: 'Block',
            name: 'blockId',
            registerName: `blockId` as const,
            dataDropdownProps: {
                onChange: (v: IBlocks) => {
                    setIntermediateBlockData(v)
                    methods.setValue("blockId", v.id);
                },
                valueId: intermediateBlockData?.id || initialData?.blockId,
                getById: (valueId: string) => BlockActions.GetBlocksListFilter({}, 1000, 0, { id: valueId }).then(res => res.payload),
                getByFilter: (obj, limit, offset) => BlockActions.GetBlocksListFilter(obj, 1000, 0, {}).then(res => res.payload),
                label: 'Block',
                labelColumn: "name",
                uniqueId: "id",
                filterKey: "name",
            } as DataDropdownProps<IBlocks>,
            gridItem: { xs: 12, sm: 4 }
        },
        {
            label: 'House',
            name: 'id',
            registerName: `id` as const,
            dataDropdownProps: {
                onChange: (v: IHouse) => methods.setValue("id", v.id),
                getById: (valueId: string) => HouseActions.GetHousesList({ id: valueId }, 100, 0).then(res => res.payload),
                getByFilter: (obj: object, limit: number, offset: number) => HouseActions.GetHousesList({ ...obj, blockId: intermediateBlockData?.id }, limit, offset).then(res => res.payload),
                label: 'House',
                labelColumn: "number",
                uniqueId: "id",
                filterKey: "number",
            } as DataDropdownProps<IHouse>,
            gridItem: { xs: 12, sm: 4 },
        },
        {
            label: 'Status',
            name: 'dictHouseStatusId',
            registerName: `dictHouseStatusId` as const,
            dictionaryDropdownProps: {
                onChange: (v) => handleDictionaryHouseStatusChange(v),
                valueId: initialData?.areaUnits,
                code: Codes.WM_HOUSE_STATUS,
                label: 'Status'
            },
            gridItem: { xs: 12, sm: 4 }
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
        otherItems: [
            <Grid item xs={12} sm={2}>
                <Button
                    type="submit"
                    variant="contained"
                    sx={{ mt: 3, mb: 2 }}
                >
                    {houseContext.editHouseContext?.id ? 'Update' : 'Create'}
                </Button>
            </Grid>,
            <Grid item xs={12} sm={2}>
                <Button
                    type="submit"
                    onClick={(e) => {
                        houseContext.setEditHouseContext(undefined)
                    }}
                    style={{ backgroundColor: "red" }}
                    variant="contained"
                    sx={{ mt: 3, mb: 2 }}
                >
                    Cancel
                </Button>
            </Grid>
        ]

    };

    return <FormProvider {...methods}>
        <form onSubmit={methods.handleSubmit((data) => onSubmit(data))}>
            <div style={{ padding: 15 }}>
                <GridForm
                    items={formDataProp}
                    xs={12}
                    spacing={2}
                    title={gridTitle}
                    innerItem={gridInnerItem}
                />
            </div>
        </form>
    </FormProvider >;
}

export default HouseRentalForm