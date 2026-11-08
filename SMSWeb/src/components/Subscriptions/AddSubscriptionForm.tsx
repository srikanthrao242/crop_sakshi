import { FormProvider, useForm } from "react-hook-form";
import { IAddSubscriptionReq } from "../../api/Payload";
import { useSubscription } from "../../context/SubscriptionContext";
import { ISubscriptions } from "../../api/Payload";
import { FormInputFieldProps } from "../Form/FormInputField";
import { Codes } from "../Utils/DictionaryCodes";
import GridForm, { GridInnerItemProp, GridTitleProp } from "../Form/GridForm";
import { Grid, Button } from "@mui/material";
import { SubscriptionsActions } from "../../api/actions/SubscriptonsActions";

interface AddSubscriptionFormProps {
    initialData?: ISubscriptions;
    setAddPopup: React.Dispatch<React.SetStateAction<boolean>>
}

const AddSubscriptionForm: React.FC<AddSubscriptionFormProps> = ({ initialData, setAddPopup }) => {
    const methods = useForm<ISubscriptions>({
        defaultValues: initialData,
    });

    const subscriptionContext = useSubscription();

    const getSubscriptionListAndClose = () => {
        SubscriptionsActions.GetSubscriptoinListFilter({}, 100, 0).then(results => {
            if (results !== null && !("error" in results))
                if (results?.payload)
                    subscriptionContext.setSubscriptions(results.payload)
            subscriptionContext.setEditSubscriptionContext(undefined)
            setAddPopup(false)
        })
    }

    const onSubmit = (formData: ISubscriptions) => {
        var payload = {
            displayName: formData.displayName,
            description: formData.description,
            subscriptionsCategory: formData.subscriptionCategory,
            subscriptionsType: formData.subscriptionType,
            amount: formData.amount,
            active: formData.active,
            validStart: formData.validStart,
            validEnd: formData.validEnd
        } as any
        if (subscriptionContext.editSubscriptionContext?.id) {
            payload['id'] = formData.id;
            SubscriptionsActions.UpdateSubscriptionData(payload).then(() => {
                getSubscriptionListAndClose()
            })
        } else {
            SubscriptionsActions.AddSubscriptionData(payload as IAddSubscriptionReq).then(() => {
                getSubscriptionListAndClose()
            })
        }
    }

    const formDataProp: FormInputFieldProps<ISubscriptions>[][] = [[
        {
            label: 'Display Name',
            name: 'displayName',
            isRequired: true,
            value: initialData?.displayName,
            registerName: `displayName` as const,
            gridItem: { xs: 12, sm: 10 }
        },
        { label: 'Active', name: 'active', registerName: `active` as const, type: 'checkbox', value: initialData?.active, gridItem: { xs: 12, sm: 2 } },
        {
            label: 'Description',
            name: 'description',
            isRequired: true,
            value: initialData?.description,
            registerName: `description` as const,
            gridItem: { xs: 12, sm: 12 }
        },
        {
            label: 'Subscription Category',
            name: 'subscriptionCategory',
            isRequired: true,
            registerName: `subscriptionCategory` as const,
            dictionaryDropdownProps: {
                onChange: (v) => { methods.setValue("subscriptionCategory", v.id); return null; },
                valueId: initialData?.subscriptionCategory,
                code: Codes.WM_EXPENSES_CATEGORY_TYPES,
                label: 'Subscription Category'
            },
            gridItem: { xs: 12, sm: 6 }
        },
        {
            label: 'Subscription Type',
            name: 'subscriptionType',
            isRequired: true,
            registerName: `subscriptionType` as const,
            dictionaryDropdownProps: {
                onChange: (v) => { methods.setValue("subscriptionType", v.id); return null; },
                valueId: initialData?.subscriptionType,
                code: Codes.WM_EXPENSES_TYPES,
                label: 'Subscription Type'
            },
            gridItem: { xs: 12, sm: 6 }
        },
        {
            label: 'Amount',
            name: 'amount',
            isRequired: true,
            value: initialData?.amount,
            type: 'number',
            registerName: `amount` as const,
            gridItem: { xs: 12, sm: 6 }
        },
        {
            label: 'From',
            name: 'validStart',
            isRequired: true,
            value: initialData?.validStart,
            type: 'date',
            registerName: `validStart` as const,
            gridItem: { xs: 12, sm: 6 }
        },
        {
            label: 'To',
            name: 'validEnd',
            value: initialData?.validEnd,
            type: 'date',
            registerName: `validEnd` as const,
            gridItem: { xs: 12, sm: 6 }
        }
    ]]

    const gridTitle: GridTitleProp = {
        title: 'Subscription Information',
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
                        {subscriptionContext.editSubscriptionContext?.id ? 'Update' : 'Create'}
                    </Button>
                </Grid>
                <Grid item>
                    <Button
                        type="submit"
                        onClick={(e) => {
                            subscriptionContext.setEditSubscriptionContext(undefined)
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

export default AddSubscriptionForm