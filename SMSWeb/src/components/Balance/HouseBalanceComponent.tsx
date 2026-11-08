import React, { useState, useEffect } from 'react';
import { Grid, Typography, IconButton, Button, Box, useTheme } from '@mui/material';
import ArrowBackIosIcon from '@mui/icons-material/ArrowBackIos';
import ArrowForwardIosIcon from '@mui/icons-material/ArrowForwardIos';
import HomeIcon from '@mui/icons-material/Home';
import { useAuth } from '../../context/AuthContext';
import { BalanceActions, IHouseBalanceResponse } from '../../api/actions/BalanceActions';
import { IUserBalanceReq } from '../../api/Payload';
import { Codes } from '../Utils/DictionaryCodes';
import ShowForPermissionComponent from '../Utils/ShowForPermissionComponent';
import WindowPopup from '../Window/WindowPopup';
import PaymentsComponent from '../Payments/PaymentsComponent';

const HouseBalanceSheetComponent: React.FC = () => {
    const [totalCards, setTotalCards] = useState(0);
    const [currentCardIndex, setCurrentCardIndex] = useState(0);
    const [balances, setBalances] = useState<IHouseBalanceResponse[]>([]);
    const [addPopup, setAddPopup] = useState<boolean>(false);
    const auth = useAuth();
    const theme = useTheme();

    useEffect(() => {
        setTotalCards(balances.length);
    }, [balances]);

    useEffect(() => {
        if (auth.authUser?.userRole?.id) {
            const payload = {
                userRoleId: auth.authUser.userRole.id,
                monthYear: { month: 0, year: 0 },
            } as IUserBalanceReq;
            BalanceActions.GetUserBalance(payload).then((res) => {
                setBalances(res?.payload || []);
            });
        }
    }, [auth.authUser?.userRole?.id]);

    const scroll = (direction: 'left' | 'right') => {
        if (direction === 'left' && currentCardIndex > 0) {
            setCurrentCardIndex(currentCardIndex - 1);
        } else if (direction === 'right' && currentCardIndex < totalCards - 1) {
            setCurrentCardIndex(currentCardIndex + 1);
        }
    };

    return (
        <div style={{ width: '100%' }}>
            <Grid container spacing={2} padding={2} alignItems="center" justifyContent="center">
                {/* Left Arrow */}
                <Grid item xs={1} container alignItems="center" justifyContent="center">
                    <IconButton
                        onClick={() => scroll('left')}
                        sx={{
                            backgroundColor: theme.palette.background.paper,
                            '&:hover': {
                                backgroundColor: theme.palette.grey[300],
                            },
                            borderRadius: '50%',
                            boxShadow: theme.shadows[2],
                            '&:disabled': {
                                backgroundColor: theme.palette.grey[200],
                            },
                        }}
                        disabled={currentCardIndex === 0}
                    >
                        <ArrowBackIosIcon />
                    </IconButton>
                </Grid>

                {/* Main Content Container */}
                <Grid item xs={10} sm={8} container alignItems="center" justifyContent="center">
                    <Box
                        sx={{
                            width: '100%',
                            padding: 2,
                            display: 'flex',
                            flexDirection: 'column',
                            alignItems: 'center',
                            borderRadius: 2,
                            overflowY: 'auto',
                        }}
                    >
                        <HomeIcon sx={{ fontSize: 40, color: theme.palette.primary.main }} />
                        <Typography variant="h6" sx={{ textAlign: 'center', marginY: 1 }}>
                            House #{balances[currentCardIndex]?.house.number}
                        </Typography>
                        <Typography variant="body1" sx={{ color: theme.palette.error.main, textAlign: 'center' }}>
                            Pending Bills: ₹{balances[currentCardIndex]?.balance.pendingBills}
                        </Typography>
                        <Typography variant="body2" sx={{ textAlign: 'center', marginY: 0.5 }}>
                            Water Consumption: {balances[currentCardIndex]?.balance?.consumption} ml
                        </Typography>
                        <Typography variant="body2" sx={{ textAlign: 'center', marginY: 0.5 }}>
                            Water Bill: ₹{balances[currentCardIndex]?.balance.waterBill}
                        </Typography>
                        <ShowForPermissionComponent permissions={[Codes.WM_ADD_TRANSACTION]}>
                            <Button
                                variant="contained"
                                color="primary"
                                sx={{ marginTop: 2, borderRadius: 1, paddingX: 3 }}
                                //onClick={() => balances.length > 0 && setAddPopup(!addPopup)}
                                onClick={() => balances.length > 0 && setAddPopup(!addPopup)}
                            >
                                Pay Now
                            </Button>
                        </ShowForPermissionComponent>
                    </Box>
                </Grid>

                {/* Right Arrow */}
                <Grid item xs={1} container alignItems="center" justifyContent="center">
                    <IconButton
                        onClick={() => scroll('right')}
                        sx={{
                            backgroundColor: theme.palette.background.paper,
                            '&:hover': {
                                backgroundColor: theme.palette.grey[300],
                            },
                            borderRadius: '50%',
                            boxShadow: theme.shadows[2],
                            '&:disabled': {
                                backgroundColor: theme.palette.grey[200],
                            },
                        }}
                        disabled={currentCardIndex === totalCards - 1}
                    >
                        <ArrowForwardIosIcon />
                    </IconButton>
                </Grid>
            </Grid>
            <ShowForPermissionComponent permissions={[Codes.WM_EDIT_TRANSACTION]}>
                {
                    addPopup && balances.length > 0 && (
                        <WindowPopup width="70%" open={addPopup} setOpen={setAddPopup}>
                            <PaymentsComponent setAddPopup={setAddPopup} pendingBill={balances[currentCardIndex].balance.pendingBills} billId={balances[currentCardIndex].balance.id} houseId={balances[currentCardIndex]?.house?.id} totalBill={balances[currentCardIndex].balance.total} />
                        </WindowPopup>
                    )
                }
            </ShowForPermissionComponent>
        </div>
    );
};

export default HouseBalanceSheetComponent;
