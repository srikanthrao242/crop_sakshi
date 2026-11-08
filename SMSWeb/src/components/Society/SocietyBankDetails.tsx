import { FormProvider, useForm } from "react-hook-form";
import { IAddSocietyBankDetailsReq } from "../../api/Payload";
import { FormInputFieldProps } from "../Form/FormInputField";
import GridForm, { GridInnerItemProp, GridTitleProp } from "../Form/GridForm";
import { Grid, Button } from "@mui/material";
import { useSociety } from "../../context/SocietyContext";
import { SocietyActions } from "../../api/actions/SocietyActions";
import { useEffect } from "react";
import { useAuth } from "../../context/AuthContext";


interface ISocietyBankForm extends IAddSocietyBankDetailsReq {
}


const SocietyBankDetails: React.FC = () => {
    const methods = useForm<ISocietyBankForm>({
        defaultValues: {},
    });

    const societyContext = useSociety();

    const auth = useAuth()

    useEffect(() => {
        getSocietyBankDetailsAndClose()
    }, [auth.society?.id])

    const getSocietyBankDetailsAndClose = () => {
        SocietyActions.GetSocietyBankListFilter({}).then(results => {
            if (results !== null && !("error" in results))
                if (results?.payload && results.payload.length > 0) {
                    societyContext.setBankDetails(results.payload[0])
                    methods.reset(results.payload[0])
                }
        })
    }

    const onSubmit = (formData: ISocietyBankForm) => {
        var payload = {
            ...formData
        } as any
        if (societyContext.bankDetails?.id) {
            payload['id'] = societyContext.bankDetails?.id;
            SocietyActions.UpdateSocietyBankData(payload).then(() => {
                getSocietyBankDetailsAndClose()
            })
        } else {
            SocietyActions.AddSocietyBankData(payload as IAddSocietyBankDetailsReq).then(() => {
                getSocietyBankDetailsAndClose()
            })
        }
    }

    const formDataProp: FormInputFieldProps<ISocietyBankForm>[][] = [[
        {
            label: 'Bank Name',
            name: 'bankName',
            isRequired: true,
            value: societyContext.bankDetails?.bankName,
            registerName: `bankName` as const,
            gridItem: { xs: 12, sm: 12 }
        },
        {
            label: 'Account Number',
            name: 'accountNumber',
            isRequired: true,
            value: societyContext.bankDetails?.accountNumberEncrypted,
            registerName: `accountNumber` as const,
            gridItem: { xs: 12, sm: 12 }
        },
        {
            label: 'IFSC',
            name: 'ifsc',
            isRequired: true,
            value: societyContext.bankDetails?.ifscEncrypted,
            registerName: `ifsc` as const,
            gridItem: { xs: 12, sm: 12 }
        }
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

    return <div style={{ padding: 15 }}><FormProvider {...methods}>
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
                        {societyContext.bankDetails?.id ? 'Update' : 'Create'}
                    </Button>
                </Grid>
            </Grid>
        </form>
    </FormProvider ></div>;
}

export default SocietyBankDetails