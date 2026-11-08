import React, { useState } from 'react';
import { Grid, Typography, Table, TableBody, TableCell, TableHead, TableRow, Box, useTheme, Button } from '@mui/material';
import { BalanceActions } from '../../api/actions/BalanceActions';
import { IBalanceResponse } from '../../api/Payload';
import { FaBalanceScale } from "react-icons/fa";
import { IBlocks } from '../../api/Payload';
import { BlockActions } from '../../api/actions/BlockActions';
import { FormProvider, useForm } from 'react-hook-form';
import GridForm, { GridInnerItemProp, GridTitleProp } from '../Form/GridForm';
import { FormInputFieldProps } from '../Form/FormInputField';
import { DataDropdownProps } from '../DropDown/DataDropdown';
import PdfExporter from '../Utils/PdfExporter';
import MonthPager, { normalizeMonthYear } from '../Utils/MonthPager';

const BlockBalanceSheet: React.FC = () => {
    const [balances, setBalances] = useState<IBalanceResponse>();
    const [block, setBlock] = useState<IBlocks>()
    const theme = useTheme()

    const methods = useForm<any>({
        defaultValues: {
            year: new Date().getFullYear(),
            month: new Date().getMonth() + 1,
        },
    });

    const currentMonthYear = normalizeMonthYear(methods.watch('month'), methods.watch('year'));

    const formDataProp: FormInputFieldProps<any>[][] = [
        [
            {
                label: 'Block',
                name: 'blockId',
                registerName: `blockId` as const,
                dataDropdownProps: {
                    onChange: (v: IBlocks) => {
                        setBlock(v)
                        methods.setValue("blockId", v.id)
                    },
                    getById: (valueId: string) => BlockActions.GetBlocksListFilter({ id: valueId }, 1000, 0).then(res => res.payload),
                    getByFilter: (obj: object, limit: number, offset: number) => BlockActions.GetBlocksListFilter(obj, limit, offset).then(res => res.payload),
                    label: 'Block',
                    valueId: block?.id,
                    labelColumn: "name",
                    uniqueId: "id",
                    filterKey: "name",
                } as DataDropdownProps<IBlocks>,
                gridItem: { xs: 12, sm: 4 },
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
                value: methods.getValues()?.month || new Date().getMonth() + 1,
                registerName: `month`,
                gridItem: { xs: 12, sm: 3 },
            },
        ]
    ];

    const gridTitle: GridTitleProp = {
        title: '',
        xs: 12,
        sm: 12,
        variant: 'h6',
    };

    const onSubmit = (data: any) => {
        if (block && block.id) {
            BalanceActions.GetBlockBalance({ blockId: block.id, month: Number(data.month), year: Number(data.year) }).then(res => {
                if (res && res.payload) {
                    setBalances(res.payload)
                }
            })
        }
    };

    const gridInnerItem: GridInnerItemProp = {
        xs: 12,
        spacing: 2,
        otherItems: [
            <Grid item sx={{ marginTop: 1 }} xs={12} sm={3} key="monthPager">
                <MonthPager
                    value={currentMonthYear}
                    onChange={(next) => {
                        methods.setValue('month', next.month);
                        methods.setValue('year', next.year);
                    }}
                />
            </Grid>,
            <Grid item sx={{ marginTop: 1 }} xs={12} sm={2} key="filterButton">
                <Button variant="contained" color="primary" onClick={methods.handleSubmit(onSubmit)}>
                    Filter
                </Button>
            </Grid>,
        ]
    };

    React.useEffect(() => {
        if (block && block.id)
            BalanceActions.GetBlockBalance({
                blockId: block.id,
                month: currentMonthYear.month,
                year: currentMonthYear.year,
            }).then(res => {
                if (res && res.payload) setBalances(res.payload)
            })
    }, [block, currentMonthYear.month, currentMonthYear.year]);

    return (
        <div style={{ width: "100%", backgroundColor: '#e0f7fa' }}>
            <Box
                sx={{
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                    padding: '16px 0',
                    backgroundColor: theme.palette.primary.main,
                    borderRadius: '4px 4px 0 0',
                    boxShadow: '0 4px 6px rgba(0, 0, 0, 0.1)',
                    fontSize: '1.2rem',
                }}
            >
                <FaBalanceScale style={{ marginRight: '8px', fontSize: '1.5rem' }} />
                <Typography variant="h6" sx={{ fontWeight: 'bold', letterSpacing: '0.5px' }}>
                    Block {block?.name} Balance Sheet
                </Typography>
            </Box>
            <FormProvider {...methods}>
                <form style={{ padding: 10 }}>
                    <GridForm
                        items={formDataProp}
                        xs={12}
                        spacing={2}
                        title={gridTitle}
                        innerItem={gridInnerItem}
                    />
                </form>
            </FormProvider>
            <PdfExporter fileName="block_balance.pdf" buttonLabel="Save to PDF">
                <Grid container spacing={0.5} padding={0.5} alignItems="center" justifyContent="center">

                    <Grid item xs={12} sm={12}>
                        <Box
                            sx={{
                                overflowX: 'auto',
                                overflowY: 'auto',
                                maxHeight: '500px', // Adjust maxHeight for vertical scrolling
                            }}
                        >
                            <Table stickyHeader>
                                <TableHead>
                                    <TableRow>
                                        <TableCell>Category</TableCell>
                                        <TableCell>Description</TableCell>
                                        <TableCell align="right">Amount</TableCell>
                                    </TableRow>
                                </TableHead>
                                <TableBody>
                                    {/* Expenses */}
                                    {balances?.expenses && balances?.expenses?.length > 0 && (
                                        <>
                                            <TableRow>
                                                <TableCell rowSpan={balances.expenses.length}>Expenses</TableCell>
                                                <TableCell>{balances.expenses[0].description}</TableCell>
                                                <TableCell align="right">{balances.expenses[0].amount}</TableCell>
                                            </TableRow>
                                            {balances.expenses.slice(1).map((expense) => (
                                                <TableRow key={expense.id}>
                                                    <TableCell>{expense.description}</TableCell>
                                                    <TableCell align="right">{expense.amount}</TableCell>
                                                </TableRow>
                                            ))}
                                        </>
                                    )}

                                    {/* Subscriptions */}
                                    {balances?.subscriptions && balances.subscriptions.length > 0 && (
                                        <>
                                            <TableRow>
                                                <TableCell rowSpan={balances.subscriptions.length}>Subscriptions</TableCell>
                                                <TableCell>{balances.subscriptions[0].description}</TableCell>
                                                <TableCell align="right">{balances.subscriptions[0].amount}</TableCell>
                                            </TableRow>
                                            {balances.subscriptions.slice(1).map((subscription) => (
                                                <TableRow key={subscription.id}>
                                                    <TableCell>{subscription.description}</TableCell>
                                                    <TableCell align="right">{subscription.amount}</TableCell>
                                                </TableRow>
                                            ))}
                                        </>
                                    )}

                                    {/* Maintenance */}
                                    <TableRow>
                                        <TableCell>-</TableCell>
                                        <TableCell>Maintenance</TableCell>
                                        <TableCell align="right">{balances?.maintenance}</TableCell>
                                    </TableRow>

                                    {/* Total Bills Received */}
                                    <TableRow>
                                        <TableCell>Total Bills Received</TableCell>
                                        <TableCell>-</TableCell>
                                        <TableCell align="right">{balances?.totalBillsReceived}</TableCell>
                                    </TableRow>

                                    {/* Total Bills Need To Pay */}
                                    <TableRow>
                                        <TableCell>Total Bill</TableCell>
                                        <TableCell>-</TableCell>
                                        <TableCell align="right">{balances?.total}</TableCell>
                                    </TableRow>

                                    {/* Pending Bills */}
                                    <TableRow>
                                        <TableCell>Pending Bills</TableCell>
                                        <TableCell>-</TableCell>
                                        <TableCell align="right">{balances?.pendingBills}</TableCell>
                                    </TableRow>

                                    {/* Savings */}
                                    <TableRow>
                                        <TableCell>Savings</TableCell>
                                        <TableCell>-</TableCell>
                                        <TableCell align="right">{balances?.savings}</TableCell>
                                    </TableRow>
                                </TableBody>
                            </Table>
                        </Box>
                    </Grid>
                </Grid>
            </PdfExporter>
        </div>
    );
};

export default BlockBalanceSheet;
