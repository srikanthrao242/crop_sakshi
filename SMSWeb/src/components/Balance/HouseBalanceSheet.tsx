import React, { useState, useEffect } from 'react';
import { Grid, Typography, Table, TableBody, TableCell, TableHead, TableRow, Box, Button, useTheme } from '@mui/material';
import { useAuth } from '../../context/AuthContext';
import { BalanceActions, IHouseBalanceResponse } from '../../api/actions/BalanceActions';
import { IHouse, IUserBalanceReq } from '../../api/Payload';
import { FaBalanceScale } from "react-icons/fa";
import { FormProvider, useForm } from 'react-hook-form';
import GridForm, { GridTitleProp, GridInnerItemProp } from '../Form/GridForm';
import { FormInputFieldProps } from '../Form/FormInputField';
import { HouseActions } from '../../api/actions/HouseActions';
import { DataDropdownProps } from '../DropDown/DataDropdown';
import PdfExporter from '../Utils/PdfExporter';
import MonthPager, { normalizeMonthYear } from '../Utils/MonthPager';

const HouseBalanceSheet: React.FC = () => {
    const [balances, setBalances] = useState<IHouseBalanceResponse[]>([]);
    const [currenctBalance, setCurrentBalance] = useState<IHouseBalanceResponse>();
    const [house, setHouse] = useState<IHouse>();
    const auth = useAuth();
    const theme = useTheme();

    const methods = useForm<any>({
        defaultValues: {
            year: new Date().getFullYear(),
            month: new Date().getMonth() + 1,
        },
    });

    const month = methods.watch('month');
    const year = methods.watch('year');
    const currentMonthYear = normalizeMonthYear(month, year);

    useEffect(() => {
        if (auth.authUser?.userRole?.id) {
            const payload = {
                userRoleId: auth.authUser.userRole.id,
                monthYear: currentMonthYear,
            } as IUserBalanceReq;
            BalanceActions.GetUserBalance(payload).then((res) => {
                const nextBalances = res?.payload || [];
                setBalances(nextBalances);
                setCurrentBalance(nextBalances[0]);
            });
        }
    }, [auth.authUser?.userRole?.id, currentMonthYear.month, currentMonthYear.year]);

    useEffect(() => {
        if (house) {
            setCurrentBalance(
                balances.find(v => v?.house?.id === house?.id)
            )
        } else {
            setCurrentBalance(balances[0]);
        }

    }, [balances, house])

    const formDataProp: FormInputFieldProps<any>[][] = [
        [
            {
                label: 'House',
                name: 'houseId',
                registerName: `houseId` as const,
                dataDropdownProps: {
                    onChange: (v: IHouse) => setHouse(v),
                    getById: (valueId: string) => HouseActions.GetHousesList({ id: valueId, ownerUser: auth.authUser?.username as string, occupiedByUser: auth.authUser?.username as string }, 100, 0).then(res => res.payload),
                    getByFilter: (obj: object, limit: number, offset: number) => HouseActions.GetHousesList({ ...obj, ownerUser: auth.authUser?.username as string, occupiedByUser: auth.authUser?.username as string }, limit, offset).then(res => res.payload),
                    label: 'House',
                    valueId: house?.id,
                    labelColumn: "number",
                    uniqueId: "id",
                    filterKey: "number",
                } as DataDropdownProps<IHouse>,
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
        if (auth?.authUser) {
            const payload = {
                userRoleId: auth.authUser.userRole.id,
                monthYear: { month: Number(data.month), year: Number(data.year) },
            } as IUserBalanceReq;
            BalanceActions.GetUserBalance(payload).then((res) => {
                const nextBalances = res?.payload || [];
                setBalances(nextBalances);
                setCurrentBalance(nextBalances[0]);
            });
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

    const BalanceRow = ({ label, description, amount }: { label: string, description?: string, amount?: number }) => (
        <TableRow>
            <TableCell>{label}</TableCell>
            <TableCell>{description}</TableCell>
            <TableCell align="right">{amount}</TableCell>
        </TableRow>
    );

    return (
        <Box width="100%" bgcolor="#e0f7fa">
            <Box
                display="flex"
                alignItems="center"
                justifyContent="center"
                py={2}
                bgcolor={theme.palette.primary.main}
                borderRadius="4px 4px 0 0"
                boxShadow="0 4px 6px rgba(0, 0, 0, 0.1)"
            >
                <FaBalanceScale style={{ marginRight: '8px', fontSize: '1.5rem' }} />
                <Typography variant="h6" fontWeight="bold" letterSpacing="0.5px">
                    House {house?.number} Balance Sheet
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

            <PdfExporter fileName="house_balance.pdf" buttonLabel="Save to PDF">
                <Grid container spacing={0.5} padding={0.5} alignItems="center" justifyContent="center">

                    <Grid item xs={12}>
                        <Box sx={{ overflowX: 'auto', maxHeight: '500px' }}>
                            <Table stickyHeader>
                                <TableHead>
                                    <TableRow>
                                        <TableCell>Category</TableCell>
                                        <TableCell>Description</TableCell>
                                        <TableCell align="right">Amount</TableCell>
                                    </TableRow>
                                </TableHead>
                                <TableBody>
                                    {currenctBalance?.balance.expenses.map((expense) => (
                                        <BalanceRow key={expense.id} label="Expenses" description={expense.description} amount={expense.amount} />
                                    ))}
                                    {currenctBalance?.balance.subscriptions.map((subscription) => (
                                        <BalanceRow key={subscription.id} label="Subscriptions" description={subscription.description} amount={subscription.amount} />
                                    ))}
                                    <BalanceRow label="-" description="Water Bill" amount={currenctBalance?.balance.waterBill} />
                                    <BalanceRow label="Total Bills Received" description="-" amount={currenctBalance?.balance.totalBillsReceived} />
                                    <BalanceRow label="Total Bills" description="-" amount={currenctBalance?.balance.total} />
                                    <BalanceRow label="Pending Bills" description="-" amount={currenctBalance?.balance.pendingBills} />
                                    <BalanceRow label="Savings" description="-" amount={currenctBalance?.balance.savings} />
                                </TableBody>
                            </Table>
                        </Box>
                    </Grid>
                </Grid>
            </PdfExporter>
        </Box>
    );
};

export default HouseBalanceSheet;
