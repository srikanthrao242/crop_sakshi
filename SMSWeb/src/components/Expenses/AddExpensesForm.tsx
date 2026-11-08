import React, { useEffect, useState } from "react";
import { FormProvider, useForm } from "react-hook-form";
import { Grid, Button } from "@mui/material";
import { useExpense } from "../../context/ExpensesContext";
import { IBlocks, IDictionary, IVExpenses } from "../../api/Schema";
import { Codes } from "../Utils/DictionaryCodes";
import { BlockActions } from "../../api/actions/BlockActions";
import { HouseActions } from "../../api/actions/HouseActions";
import { DataDropdownProps } from "../DropDown/DataDropdown";
import GridForm, { GridInnerItemProp, GridTitleProp } from "../Form/GridForm";
import { FormInputFieldProps } from "../Form/FormInputField";
import { IAddExpensesReq, IHouse, IUpdateExpensesReq } from "../../api/Payload";
import { ExpensesActions } from "../../api/actions/ExpensesActions";

interface ExpensesForm extends IVExpenses {
    houseId?: string;
    blockId?: string;
}

interface AddExpenseFormProps {
    initialData?: ExpensesForm;
    setAddPopup: React.Dispatch<React.SetStateAction<boolean>>;
}

const AddExpensesForm: React.FC<AddExpenseFormProps> = ({ initialData, setAddPopup }) => {
    const methods = useForm<ExpensesForm>({
        defaultValues: initialData,
    });

    const [appliesToCode, setAppliesToCode] = useState<IDictionary>()
    const [intermediateData, setIntermediateData] = useState<ExpensesForm | undefined>(initialData)
    const [intermediateBlockData, setIntermediateBlockData] = useState<string | undefined>(initialData?.blockId)

    const formFieldsData: FormInputFieldProps<ExpensesForm>[] = [
        {
            label: 'Description',
            name: 'description',
            isRequired: true,
            value: intermediateData?.description,
            registerName: `description` as const,
            gridItem: { xs: 12, sm: 12 },
        },
        {
            label: 'Category',
            name: 'expensesCategory',
            isRequired: true,
            registerName: `expensesCategory` as const,
            dictionaryDropdownProps: {
                onChange: (v) => handleDictionaryExpensesCategoryChange(v),
                valueId: intermediateData?.expensesCategory,
                code: Codes.WM_EXPENSES_CATEGORY_TYPES,
                label: 'Category',
            },
            gridItem: { xs: 12, sm: 6 },
        },
        {
            label: 'Type',
            name: 'expensesType',
            isRequired: true,
            registerName: `expensesType` as const,
            dictionaryDropdownProps: {
                onChange: (v) => handleDictionaryExpensesTypeChange(v),
                valueId: intermediateData?.expensesType,
                code: Codes.WM_EXPENSES_TYPES,
                label: 'Type',
            },
            gridItem: { xs: 12, sm: 6 },
        },
        {
            label: 'Applies To',
            name: 'appliesTo',
            isRequired: true,
            registerName: `appliesTo` as const,
            dictionaryDropdownProps: {
                onChange: (v) => onChangeAppliesTo(v),
                valueId: appliesToCode?.id || intermediateData?.appliesTo,
                code: Codes.WM_APPLIES_TO_TYPES,
                label: 'Applies To',
            },
            gridItem: { xs: 12, sm: 6 },
        },
        {
            label: 'Block',
            name: 'blockId',
            isRequiredFC: () => appliesToCode?.code !== 'SOCIETY',
            onlyReadFC: () => {
                return appliesToCode?.code === 'SOCIETY'
            },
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
                valueId: intermediateData?.blockId,
                uniqueId: "id",
                filterKey: "name",
            } as DataDropdownProps<IBlocks>,
            gridItem: { xs: 12, sm: 6 },
        },
        {
            label: 'House',
            name: 'houseId',
            isRequiredFC: () => appliesToCode?.code !== 'SOCIETY' && appliesToCode?.code !== 'BLOCK',
            onlyReadFC: () => {
                return appliesToCode?.code === 'SOCIETY' || appliesToCode?.code === 'BLOCK'
            },
            registerName: `houseId` as const,
            dataDropdownProps: {
                onChange: (v: IHouse) => methods.setValue("houseId", v.id),
                getById: (valueId: string) => HouseActions.GetHousesList({ id: valueId }, 100, 0).then(res => res.payload),
                getByFilter: (obj: object, limit: number, offset: number) => HouseActions.GetHousesList({ ...obj, blockId: intermediateBlockData }, limit, offset).then(res => res.payload),
                label: 'House',
                labelColumn: "number",
                valueId: intermediateData?.houseId,
                uniqueId: "id",
                filterKey: "number",
            } as DataDropdownProps<IHouse>,
            gridItem: { xs: 12, sm: 6 },
        },
        {
            label: 'Amount',
            name: 'amount',
            isRequired: true,
            value: intermediateData?.amount,
            type: 'number',
            registerName: `amount` as const,
            gridItem: { xs: 12, sm: 6 },
        },
        {
            label: 'Date of spend',
            name: 'spendDate',
            isRequired: true,
            value: intermediateData?.spendDate,
            type: 'date',
            registerName: `spendDate` as const,
            gridItem: { xs: 12, sm: 6 },
        },
        {
            label: 'Active',
            isRequired: true,
            name: 'active',
            registerName: `active` as const,
            type: 'checkbox',
            value: intermediateData?.active,
            gridItem: { xs: 12, sm: 2 },
        },
    ];

    const expenseContext = useExpense();

    useEffect(() => {
        if (initialData) {
            methods.reset(initialData); // Ensures the form is initialized correctly
        }
    }, [initialData]);

    const onSubmit = (formData: ExpensesForm) => {
        if (expenseContext.editExpenseContext?.id) {
            if (formData.description
                && formData.expensesCategory
                && formData.expensesType
                && formData.appliesTo
                && formData.amount
                && formData.spendDate
                && formData.active !== undefined) {
                const payload = {
                    id: formData.id,
                    description: formData.description,
                    expensesCategory: formData.expensesCategory,
                    expensesType: formData.expensesType,
                    appliesTo: formData.appliesTo,
                    houseId: formData.houseId,
                    blockId: formData.blockId,
                    amount: parseInt(formData.amount),
                    active: formData.active,
                    spendDate: formData.spendDate
                } as IUpdateExpensesReq

                ExpensesActions.UpdateExpenses(payload).then(() => {
                    ExpensesActions.GetExpensesFilterList(100, 0, {}, {}).then(results => {
                        if (results !== null && !("error" in results))
                            if (results?.payload)
                                expenseContext.setExpenses(results.payload)
                        setAddPopup(false)
                    })
                })
            }
        } else {
            if (formData.description
                && formData.expensesCategory
                && formData.expensesType
                && formData.appliesTo
                && formData.amount
                && formData.spendDate
                && formData.active !== undefined) {
                const payload = {
                    description: formData.description,
                    expensesCategory: formData.expensesCategory,
                    expensesType: formData.expensesType,
                    appliesTo: formData.appliesTo,
                    houseId: formData.houseId,
                    blockId: formData.blockId,
                    amount: parseInt(formData.amount),
                    active: formData.active,
                    spendDate: formData.spendDate
                } as IAddExpensesReq

                ExpensesActions.AddExpenses(payload).then(() => {
                    ExpensesActions.GetExpensesFilterList(100, 0, {}, {}).then(results => {
                        if (results !== null && !("error" in results))
                            if (results?.payload)
                                expenseContext.setExpenses(results.payload)
                        setAddPopup(false)
                    })
                })
            }
        }
    };

    const handleDictionaryExpensesCategoryChange = (value: IDictionary | null) => {
        methods.setValue('expensesCategory', value?.id);
        return null;
    };

    const handleDictionaryExpensesTypeChange = (value: IDictionary | null) => {
        methods.setValue('expensesType', value?.id);
        return null;
    };

    const onChangeAppliesTo = (v: IDictionary) => {
        methods.setValue('appliesTo', v?.id);
        methods.setValue('appliesToCode', v?.code)
        methods.setValue('appliesToDisplayName', v?.displayName)
        if (v.code === 'SOCIETY') {
            methods.setValue("blockId", undefined)
            methods.setValue("houseId", undefined)
            setIntermediateBlockData(undefined)
        } else if (v.code === 'BLOCK') {
            methods.setValue("houseId", undefined)
        }
        setIntermediateData(methods.getValues())
        setAppliesToCode(v)
        return null;
    };

    const gridTitle: GridTitleProp = {
        title: 'Expenses Information',
        xs: 12,
        sm: 12,
        variant: 'h6',
    };

    const gridInnerItem: GridInnerItemProp = {
        xs: 12,
        spacing: 2,
    };

    return (
        <FormProvider {...methods}>
            <form onSubmit={methods.handleSubmit(onSubmit)}>
                <GridForm
                    items={[formFieldsData]}
                    xs={12}
                    spacing={2}
                    title={gridTitle}
                    innerItem={gridInnerItem}
                />
                <Grid container justifyContent="flex-end" spacing={2}>
                    <Grid item>
                        <Button type="submit" variant="contained" sx={{ mt: 3, mb: 2 }}>
                            {expenseContext.editExpenseContext?.id ? 'Update' : 'Create'}
                        </Button>
                    </Grid>
                    <Grid item>
                        <Button
                            onClick={() => {
                                expenseContext.setEditExpenseContext(undefined);
                                setAddPopup(false);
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
        </FormProvider>
    );
};

export default AddExpensesForm;
