import React, { useEffect, useState } from 'react';
import { Button, Grid, IconButton, Typography, useMediaQuery, useTheme } from '@mui/material';
import { ResponsiveBar } from '@nivo/bar'; // Import the Bar chart
import WindowPopup from '../Window/WindowPopup';
import DateRangeForm from '../Form/DateRangeForm';
import { IVHouse } from '../../api/Schema';
import { useAuth } from '../../context/AuthContext';
import { HouseActions } from '../../api/actions/HouseActions';
import { WaterReadingsActions } from '../../api/actions/WaterReadingsActions';
import { IWaterReadings } from '../../api/Payload';
import ArrowBackIosIcon from '@mui/icons-material/ArrowBackIos';
import ArrowForwardIosIcon from '@mui/icons-material/ArrowForwardIos';
import { formatDateToLocalDate } from '../Utils/Misc';

const WaterUsageGraph: React.FC = () => {
    const [from, setFrom] = useState<Date>(new Date(new Date().setMonth(new Date().getMonth() - 12)));
    const [to, setTo] = useState<Date>(new Date());
    const [getDates, setGetDates] = useState<boolean>(false);

    const [totalCards, setTotalCards] = useState(0);
    const [currentCardIndex, setCurrentCardIndex] = useState(0);
    const [houses, setHouses] = useState<IVHouse[]>([]);
    const [waterReadings, setWaterReadings] = useState<IWaterReadings[]>([]);
    const auth = useAuth();
    const theme = useTheme();
    const isMobile = useMediaQuery(theme.breakpoints.down('sm'));

    const updateData = () => {
        if (houses.length > 0 && houses[currentCardIndex] && houses[currentCardIndex].id) {
            WaterReadingsActions.GetWaterReadingsList({
                dateRange: { from: formatDateToLocalDate(new Date(from)), to: formatDateToLocalDate(new Date(to)) },
                houseId: houses[currentCardIndex].id || "",
            }).then((res) => {
                if (res.payload) {
                    setWaterReadings(res.payload);
                }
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
                if (res.payload) setHouses(res.payload);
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
    const formattedData = waterReadings.map((reading) => ({
        monthYear: `${reading.month}/${reading.year}`,
        consumption: reading.consumption,
        waterBill: reading.waterBill,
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
            {waterReadings.length > 0 && (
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
                                keys={['consumption', 'waterBill']} // These are the values we want to show side by side
                                indexBy="monthYear" // Group by month/year
                                margin={{ top: 40, right: 100, bottom: 50, left: 100 }}
                                padding={0.3}
                                colors={{ scheme: 'nivo' }}
                                axisTop={null}
                                axisBottom={{
                                    tickSize: 5,
                                    tickPadding: 5,
                                    tickRotation: 0,
                                    legend: 'Month/Year',
                                    legendOffset: 36,
                                    legendPosition: 'middle',
                                }}
                                axisLeft={{
                                    tickSize: 5,
                                    tickPadding: 5,
                                    tickRotation: 0,
                                    legend: 'Consumption / Water Bill',
                                    legendOffset: -50,
                                    legendPosition: 'middle',
                                }}
                                groupMode="grouped" // Use side-by-side bars instead of stacked
                                maxValue="auto" // Automatically adjust the max Y-axis value
                                tooltip={({ id, value, data }) => (
                                    <div>
                                        <strong>{id}</strong>: {value}
                                        <br />
                                        <em>{data.monthYear}</em>
                                    </div>
                                )}
                                legends={[
                                    {
                                        dataFrom: 'keys',
                                        anchor: 'top-right',
                                        direction: 'column',
                                        justify: false,
                                        translateX: 100,
                                        itemsSpacing: 0,
                                        itemDirection: 'left-to-right',
                                        itemWidth: 80,
                                        itemHeight: 20,
                                        symbolSize: 20,
                                        effects: [
                                            {
                                                on: 'hover',
                                                style: {
                                                    itemOpacity: 1
                                                }
                                            }
                                        ]
                                    }
                                ]}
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

export default WaterUsageGraph;
