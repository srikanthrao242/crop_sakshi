import React, { useEffect, useState } from 'react';
import { Button, Grid, IconButton, Typography, useMediaQuery, useTheme } from '@mui/material';
import { ResponsiveBar } from '@nivo/bar'; // Import the Bar chart
import WindowPopup from '../Window/WindowPopup';
import DateRangeForm from '../Form/DateRangeForm';
import { IVHouse } from '../../api/Schema';
import { useAuth } from '../../context/AuthContext';
import { HouseActions } from '../../api/actions/HouseActions';
import ArrowBackIosIcon from '@mui/icons-material/ArrowBackIos';
import ArrowForwardIosIcon from '@mui/icons-material/ArrowForwardIos';
import { BalanceActions } from '../../api/actions/BalanceActions';

interface HouseBalanceResponse {
    houseId: string;
    monthYear: { month: number, year: number };
    pendingBills: number;
    totalBill: number;
    totalBillsReceived: number;
    savings: number;
}

const MaintenanceBillGraph: React.FC = () => {
    const [from, setFrom] = useState<Date>(new Date(new Date().setMonth(new Date().getMonth() - 12)));
    const [to, setTo] = useState<Date>(new Date());
    const [getDates, setGetDates] = useState<boolean>(false);

    const [totalCards, setTotalCards] = useState(0);
    const [currentCardIndex, setCurrentCardIndex] = useState(0);
    const [houses, setHouses] = useState<IVHouse[]>([]);
    const [balances, setBalances] = useState<HouseBalanceResponse[]>([]);
    const auth = useAuth();
    const theme = useTheme();
    const isMobile = useMediaQuery(theme.breakpoints.down('sm'));

    const updateData = () => {
        if (auth.authUser?.userRole && houses[currentCardIndex] && houses[currentCardIndex].id) {
            const payload = {
                houseId: houses[currentCardIndex].id as string,
                from: { month: from.getMonth() + 1, year: from.getFullYear() },
                to: { month: to.getMonth() + 1, year: to.getFullYear() },
            };
            BalanceActions.GetHouseBalance(payload).then((res) => {
                if (res && res.payload) setBalances(res.payload);
            });
        }
    };

    useEffect(() => {
        updateData();
    }, [currentCardIndex, from, to]);

    useEffect(() => {
        setTotalCards(houses.length);
        updateData();
    }, [houses]);

    useEffect(() => {
        if (auth.authUser?.userRole) {
            const payload = {
                occupiedByUser: auth.authUser.username as string,
                ownerUser: auth.authUser.username as string,
            };
            HouseActions.GetHousesList(payload, 100, 0, {}).then((res) => {
                if (res && res.payload) setHouses(res.payload);
            });
        }
    }, [auth.authUser?.userRole]);

    const scroll = (direction: 'left' | 'right') => {
        if (direction === 'left' && currentCardIndex > 0) {
            setCurrentCardIndex(currentCardIndex - 1);
        } else if (direction === 'right' && currentCardIndex < totalCards - 1) {
            setCurrentCardIndex(currentCardIndex + 1);
        }
    };

    const onSubmit = (from: Date, to: Date) => {
        setFrom(new Date(from));
        setTo(new Date(to));
    };

    // Format data for Bar chart
    const formattedData = balances.map((reading) => ({
        monthYear: `${reading.monthYear.month}/${reading.monthYear.year}`,
        pendingBills: reading.pendingBills,
        totalBill: reading.totalBill,
        receivedBill: reading.totalBillsReceived,
    }));

    return (
        <Grid container spacing={2} padding={2} alignItems="center" justifyContent="center">
            {/* Left Arrow */}
            <Grid item xs={1} sm={0.5} container alignItems="center" justifyContent="center">
                <IconButton
                    onClick={() => scroll('left')}
                    sx={{
                        backgroundColor: theme.palette.background.paper,
                        '&:disabled': { backgroundColor: theme.palette.action.disabledBackground },
                    }}
                    disabled={currentCardIndex === 0}
                >
                    <ArrowBackIosIcon />
                </IconButton>
            </Grid>

            {/* Main Content Container */}
            {balances.length > 0 && (
                <Grid item xs={10} sm={11} container alignItems="center" justifyContent="center">
                    <Grid container spacing={2}>
                        <Grid item xs={12}>
                            <Typography variant="h6" sx={{ textAlign: 'center', marginBottom: 1 }}>
                                House No: {houses[currentCardIndex].number}
                                <br />
                                From: {new Date(from).toLocaleDateString()} To: {new Date(to).toLocaleDateString()}
                                <Button variant="outlined" onClick={() => setGetDates(true)} sx={{ marginLeft: 2 }}>
                                    Choose Date Range
                                </Button>
                            </Typography>
                        </Grid>
                        <Grid item xs={12} style={{ width: '100%', height: isMobile ? 200 : 300 }}>
                            <ResponsiveBar
                                data={formattedData}
                                keys={['pendingBills', 'totalBill', 'receivedBill']}
                                indexBy="monthYear"
                                margin={{ top: 40, right: 100, bottom: 40, left: 100 }}
                                padding={0.3}
                                colors={{ scheme: 'nivo' }}
                                axisTop={null}
                                axisBottom={{
                                    tickSize: 5,
                                    tickPadding: 5,
                                    tickRotation: 0,
                                    legend: 'Time',
                                    legendPosition: 'middle',
                                    legendOffset: 32,
                                }}
                                axisLeft={{
                                    tickSize: 5,
                                    tickPadding: 5,
                                    tickRotation: 0,
                                    legend: 'Amount',
                                    legendPosition: 'middle',
                                    legendOffset: -40,
                                }}
                            />
                        </Grid>
                        {getDates && (
                            <WindowPopup open={getDates} setOpen={setGetDates}>
                                <DateRangeForm setAddPopup={setGetDates} onSubmit={onSubmit} />
                            </WindowPopup>
                        )}
                    </Grid>
                </Grid>
            )}

            {/* Right Arrow */}
            <Grid item xs={1} sm={0.5} container alignItems="center" justifyContent="center">
                <IconButton
                    onClick={() => scroll('right')}
                    sx={{
                        backgroundColor: theme.palette.background.paper,
                        '&:disabled': { backgroundColor: theme.palette.action.disabledBackground },
                    }}
                    disabled={currentCardIndex === totalCards - 1}
                >
                    <ArrowForwardIosIcon />
                </IconButton>
            </Grid>
        </Grid>
    );
};

export default MaintenanceBillGraph;
