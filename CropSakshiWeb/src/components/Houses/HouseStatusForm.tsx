import { useForm, FormProvider } from "react-hook-form";
import { useEffect, useState } from "react";
import { useHouse } from "../../context/HouseContext";
import { HouseActions } from "../../api/actions/HouseActions";
import { IVHouse, IDictionary } from "../../api/Schema";
import { FormInputFieldProps } from "../Form/FormInputField";
import { Codes } from "../Utils/DictionaryCodes";
import GridForm, { GridTitleProp, GridInnerItemProp } from "../Form/GridForm";
import { Grid, Button, Paper, Typography } from "@mui/material";

export const HouseStatusForm: React.FC = () => {
    const methods = useForm<IVHouse>({ defaultValues: {} });
    const houseContext = useHouse();
    const [initialData, setInitialData] = useState<IVHouse>();

    useEffect(() => {
        setInitialData(houseContext.editHouseContext);
    }, [houseContext.editHouseContext]);

    const handleSubmit = (formData: IVHouse) => {
        if (houseContext.editHouseContext?.id && formData.dictHouseStatusId) {
            HouseActions.UpdateHousesStatus({
                dictHouseStatusId: formData.dictHouseStatusId,
                houseId: houseContext.editHouseContext.id,
            }).then(() => {
                HouseActions.GetHousesList(
                    { id: houseContext.editHouseContext?.id },
                    100,
                    0
                ).then((res) => {
                    if (res.payload && res.payload?.length > 0) {
                        houseContext.setEditHouseContext(res.payload[0]);
                    }
                });
            });
        }
    };

    const handleDictionaryHouseStatusChange = (value: IDictionary | null) => {
        methods.setValue("dictHouseStatusId", value?.id);
        return null;
    };

    const formDataProp: FormInputFieldProps<IVHouse>[][] = [
        [
            {
                label: "Status",
                name: "dictHouseStatusId",
                registerName: `dictHouseStatusId` as const,
                dictionaryDropdownProps: {
                    onChange: (v) => handleDictionaryHouseStatusChange(v),
                    valueId: initialData?.dictHouseStatusId,
                    code: Codes.WM_HOUSE_STATUS,
                    label: "Status",
                },
                gridItem: { xs: 12, sm: 6 },
            },
        ],
    ];

    const gridTitle: GridTitleProp = {
        title: "",
        xs: 12,
        sm: 12,
        variant: "h6",
    };

    const gridInnerItem: GridInnerItemProp = {
        xs: 12,
        spacing: 2,
        otherItems: [
            <Grid item xs={12} sm={6} marginTop={-2} key="submit-button">
                <Button
                    type="submit"
                    variant="contained"
                    color="primary"
                    sx={{ mt: 3, mb: 2 }}
                >
                    {houseContext.editHouseContext?.id ? "Update" : "Create"}
                </Button>
            </Grid>,
        ],
    };

    return (<Grid container>
        <Grid item xs={12}><FormProvider {...methods}>
            <form onSubmit={methods.handleSubmit((data) => handleSubmit(data))}>
                <GridForm
                    items={formDataProp}
                    xs={12}
                    spacing={2}
                    title={gridTitle}
                    innerItem={gridInnerItem}
                />
            </form>
        </FormProvider>
        </Grid></Grid>);
};
