import * as React from 'react';
import { Button, Chip, Divider, Grid, Typography, useTheme } from '@mui/material';
import { AiOutlineDollarCircle } from 'react-icons/ai';
import { useExpense } from '../../context/ExpensesContext';
import { ExpensesActions, IGetExpensesFilter } from '../../api/actions/ExpensesActions';
import ShowForPermissionComponent from '../Utils/ShowForPermissionComponent';
import WindowPopup from '../Window/WindowPopup';
import AddExpensesForm from './AddExpensesForm';
import { FormProvider, useForm } from 'react-hook-form';
import TileGrid from '../DataGrid/TileGrdComponent';
import GridForm, { GridInnerItemProp, GridTitleProp } from '../Form/GridForm';
import { IVExpenses } from '../../api/Schema';
import { Codes } from '../Utils/DictionaryCodes';
import MonthPager, { normalizeMonthYear } from '../Utils/MonthPager';

interface IEditorTool {
    filter: IGetExpensesFilter;
    setFilter: (filter: IGetExpensesFilter) => void;
}

function EditToolbar(props: IEditorTool) {
    const methods = useForm<any>({
        defaultValues: {
            description: props.filter.description || '',
            year: props.filter.year || new Date().getFullYear(),
            month: props.filter.month || new Date().getMonth() + 1,
        },
    });

    const expensesContext = useExpense();
    const [addPopup, setAddPopup] = React.useState(false);

    React.useEffect(() => {
        methods.reset({
            description: props.filter.description || '',
            year: props.filter.year || new Date().getFullYear(),
            month: props.filter.month || new Date().getMonth() + 1,
        });
    }, [methods, props.filter]);

    const currentMonthYear = normalizeMonthYear(methods.watch('month'), methods.watch('year'));

    const formDataProp: any = [
        [
            {
                label: 'Description',
                name: 'description',
                type: 'text',
                registerName: `description`,
                gridItem: { xs: 12, sm: 3 },
            },
            {
                label: 'Year',
                name: 'year',
                type: 'year',
                value: methods.getValues()?.year || new Date().getFullYear(),
                registerName: `year`,
                gridItem: { xs: 12, sm: 3 },
            },
            {
                label: 'Month',
                name: 'month',
                type: 'month',
                inputData: methods.getValues()?.year && {'year': methods.getValues()?.year},
                value: methods.getValues()?.month || new Date().getMonth() + 1,
                registerName: `month`,
                gridItem: { xs: 12, sm: 3 },
            },
        ],
    ];

    const gridTitle: GridTitleProp = {
        title: '',
        xs: 12,
        sm: 12,
        variant: 'h6',
        sx: { color: 'primary.main', fontWeight: 'bold', textAlign: 'center', my: 2 },
    };

    const onSubmit = (data: any) => {
        const payload: any = {
            month: Number(data.month),
            year: Number(data.year),
            description: data.description || undefined,
        };
        props.setFilter(payload)
    };

    const onAddNew = () => {
        expensesContext.setEditExpenseContext(undefined);
        setAddPopup(!addPopup);
    };

    const gridInnerItem: GridInnerItemProp = {
        xs: 12,
        spacing: 1,
        otherItems: [
            <Grid item sx={{ marginTop: 1 }} xs={12} sm={3} key="monthPager">
                <MonthPager
                    value={currentMonthYear}
                    onChange={(next) => {
                        methods.setValue('month', next.month);
                        methods.setValue('year', next.year);
                        onSubmit({ ...methods.getValues(), ...next });
                    }}
                />
            </Grid>,
            <Grid item sx={{ marginTop: 1 }} xs={12} sm={1.5} key="filterButton">
                <Button
                    variant="contained"
                    color="primary"
                    startIcon={<AiOutlineDollarCircle />}
                    onClick={methods.handleSubmit(onSubmit)}
                >
                    Filter
                </Button>
            </Grid>,
            <Grid item sx={{ marginTop: 1 }} xs={12} sm={1.5} key="addButton">
                <Button
                    variant="contained"
                    color="secondary"
                    startIcon={<AiOutlineDollarCircle />}
                    onClick={onAddNew}
                >
                    Add New
                </Button>
            </Grid>
        ],
    };

    return (
        <>
            <FormProvider {...methods}>
                <form style={{ padding: '10px 20px' }}>
                    <GridForm items={formDataProp} xs={12} spacing={2} title={gridTitle} innerItem={gridInnerItem} />
                </form>
            </FormProvider>

            {addPopup && (<ShowForPermissionComponent component={true} permissions={[Codes.WM_EDIT_EXPENSES]}>
                <WindowPopup width="70%" open={addPopup} setOpen={setAddPopup}>
                    <AddExpensesForm
                        initialData={expensesContext.editExpenseContext}
                        setAddPopup={setAddPopup}
                    ></AddExpensesForm>
                </WindowPopup>
            </ShowForPermissionComponent>)}

        </>
    );
}

export default function ExpensesListPage() {
    const [addPopup, setAddPopup] = React.useState(false);
    const limit = 100;
    const [offset, setOffset] = React.useState(0);
    const [filter, setFilter] = React.useState<IGetExpensesFilter>({ month: new Date().getMonth() + 1, year: new Date().getFullYear() });
    const expensesContext = useExpense();
    const theme = useTheme();
    const setExpenses = expensesContext.setExpenses;
    const applyFilter = React.useCallback((nextFilter: IGetExpensesFilter) => {
        setOffset(0);
        setFilter(nextFilter);
    }, []);

    const getData = React.useCallback(() => {
        ExpensesActions.GetExpensesFilterList(limit, offset, filter, {}).then((results) => {
            if (results !== null && !('error' in results) && results.payload) {
                setExpenses(results.payload);
            }
        });
    }, [filter, limit, offset, setExpenses]);

    React.useEffect(() => {
        getData();
    }, [getData]);

    const tileBody = (item: IVExpenses) => {
        return (
            <>
                <Typography variant="body2" sx={{ textAlign: 'center', marginY: 1 }}>
                    <strong>Amount:</strong> {item.amount}
                </Typography>
                <Typography variant="body2" sx={{ textAlign: 'center', marginY: 1 }}>
                    <strong>Spend Date:</strong> {new Date(item.spendDate || Date.now()).toLocaleDateString()}
                </Typography>
            </>
        );
    };

    const handlePagination = (direction: 'next' | 'prev') => {
        if (direction === 'next') {
            setOffset(prevOffset => prevOffset + limit);
        } else if (direction === 'prev') {
            setOffset(prevOffset => Math.max(prevOffset - limit, 0));
        }
    }

    return (
        <>
            <Grid container alignContent={'top'}>
                {/* Edit Toolbar with Search and Add Button */}
                <Grid item xs={12}>
                    <EditToolbar filter={filter} setFilter={applyFilter} />
                </Grid>
                <Grid item xs={12} sm={12}>
                    <Divider>
                        <Chip label="Expenses List" size="medium" color="primary" />
                    </Divider>
                </Grid>
                {/* TileGrid Component */}
                <Grid item xs={12}>
                    <TileGrid
                        getIcon={(item) => (
                            <AiOutlineDollarCircle
                                style={{
                                    fontSize: 40,
                                    color: item.active ? theme.palette.primary.main : theme.palette.error.light,
                                }}
                            />
                        )}
                        height={700}
                        tileData={expensesContext.expenses.map((v) => ({ ...v, id: v.id || '' }))}
                        getTitle={(item) => `#${item.description || ''}`}
                        getBody={tileBody}
                        handleEdit={(v) => {
                            setAddPopup(!addPopup);
                            expensesContext.setEditExpenseContext(v);
                        }}
                    />
                </Grid>
                <Grid container columnSpacing={1} justifyContent="center" sx={{ marginTop: 0 }}>
                    <Grid item sx={{ margin: 0 }}>
                        <Button
                            variant="outlined"
                            onClick={() => handlePagination('prev')}
                            disabled={offset === 0}
                        >
                            Previous Page
                        </Button>
                    </Grid>
                    <Grid item sx={{ margin: 0 }}>
                        <Button
                            variant="outlined"
                            onClick={() => handlePagination('next')}
                        >
                            Next Page
                        </Button>
                    </Grid>
                </Grid>
            </Grid>


            {addPopup && (<ShowForPermissionComponent component={true} permissions={[Codes.WM_EDIT_EXPENSES]}>
                <WindowPopup width="70%" open={addPopup} setOpen={setAddPopup}>
                    <AddExpensesForm
                        initialData={expensesContext.editExpenseContext}
                        setAddPopup={setAddPopup}
                    ></AddExpensesForm>
                </WindowPopup>
            </ShowForPermissionComponent>)}

        </>
    );
}
