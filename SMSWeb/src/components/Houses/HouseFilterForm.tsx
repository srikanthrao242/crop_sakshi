import { FormProvider, useForm } from "react-hook-form";
import { IBlocks, IHouse } from "../../api/Payload";
import { useHouse } from "../../context/HouseContext";
import { HouseActions } from "../../api/actions/HouseActions";
import { IVHouse } from "../../api/Schema";
import { FormInputFieldProps } from "../Form/FormInputField";
import GridForm, { GridInnerItemProp, GridTitleProp } from "../Form/GridForm";
import { Grid } from "@mui/material";
import { BlockActions } from "../../api/actions/BlockActions";
import { DataDropdownProps } from "../DropDown/DataDropdown";
import { useEffect, useState } from "react";


const HouseFilterForm: React.FC = ({ }) => {
    const methods = useForm<IVHouse>({
        defaultValues: {},
    });

    const houseContext = useHouse();

    const [initialData, setInitialData] = useState<IVHouse>()

    const [intermediateBlockData, setIntermediateBlockData] = useState<IBlocks>()

    useEffect(() => {
        setInitialData(houseContext.editHouseContext)
    }, [houseContext.editHouseContext])

    const formDataProp: FormInputFieldProps<IVHouse>[][] = [[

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
            gridItem: { xs: 12, sm: 6 }
        },
        {
            label: 'House',
            name: 'id',
            registerName: `id` as const,
            dataDropdownProps: {
                onChange: (v: IHouse) => {
                    houseContext.setEditHouseContext(v)
                    methods.setValue("id", v.id)
                },
                valueId: houseContext.editHouseContext?.id || initialData?.id,
                getById: (valueId: string) => HouseActions.GetHousesList({ id: valueId }, 100, 0).then(res => res.payload),
                getByFilter: (obj: object, limit: number, offset: number) => HouseActions.GetHousesList({ ...obj, blockId: intermediateBlockData?.id }, limit, offset).then(res => {
                    if (res.payload) {
                        return res.payload;
                        //return res.payload.filter(v => v.ownerUser === authUser.loggedInUser?.username)
                    } else {
                        return []
                    }
                }),
                label: 'House',
                labelColumn: "number",
                uniqueId: "id",
                filterKey: "number",
            } as DataDropdownProps<IHouse>,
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
        otherItems: [
        ]

    };

    return <Grid container>
        <Grid item xs={12}>
            <FormProvider {...methods}>
                <form>
                    <GridForm
                        items={formDataProp}
                        xs={12}
                        spacing={2}
                        title={gridTitle}
                        innerItem={gridInnerItem}
                    />
                </form>
            </FormProvider ></Grid></Grid>;
}

export default HouseFilterForm