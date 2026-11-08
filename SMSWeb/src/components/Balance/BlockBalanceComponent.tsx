import React, { useState, useEffect } from 'react';
import { Grid, Typography, IconButton, Box, useTheme } from '@mui/material';
import ArrowBackIosIcon from '@mui/icons-material/ArrowBackIos';
import ArrowForwardIosIcon from '@mui/icons-material/ArrowForwardIos';
import GridViewIcon from '@mui/icons-material/GridView';
import { useAuth } from '../../context/AuthContext';
import { BalanceActions } from '../../api/actions/BalanceActions';
import { IBalanceResponse, IBlocks } from '../../api/Payload';
import { BlockActions } from '../../api/actions/BlockActions';

const BlockBalanceSheetComponent: React.FC = () => {
    const [totalCards, setTotalCards] = useState(0);
    const [currentCardIndex, setCurrentCardIndex] = useState(0);
    const [balances, setBalances] = useState<IBalanceResponse>();
    const [blocks, setBlocks] = useState<IBlocks[]>([]);
    const auth = useAuth();
    const theme = useTheme();

    useEffect(() => {
        setTotalCards(blocks.length);
        setCurrentCardIndex(currentCardIndex);
    }, [blocks]);

    useEffect(() => {
        if (blocks[currentCardIndex]?.id) {
            BalanceActions.GetBlockBalance({
                blockId: blocks[currentCardIndex].id,
                month: 0,
                year: 0,
            }).then(res => {
                if (res && res.payload) setBalances(res.payload);
            });
        }
    }, [currentCardIndex, totalCards, blocks]);

    useEffect(() => {
        if (auth.authUser?.userRole) {
            BlockActions.GetBlocksListFilter({}, 100, 0).then(res => {
                if (res.payload) {
                    setBlocks(res.payload);
                    setCurrentCardIndex(0);
                }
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
                        <GridViewIcon sx={{ fontSize: 40, color: theme.palette.primary.main }} />
                        <Typography variant="h6" sx={{ textAlign: 'center', marginY: 1 }}>
                            Block #{blocks[currentCardIndex]?.name}
                        </Typography>
                        <Typography variant="body1" sx={{ textAlign: 'center', marginY: 0.5 }}>
                            Savings: ₹{balances?.savings}
                        </Typography>
                        <Typography variant="body1" sx={{ color: theme.palette.error.main, textAlign: 'center', marginY: 0.5 }}>
                            Pending Bills: ₹{balances?.pendingBills}
                        </Typography>
                        <Typography variant="body2" sx={{ textAlign: 'center', marginY: 0.5 }}>
                            Water Consumption: {balances?.consumption} ml
                        </Typography>
                        <Typography variant="body2" sx={{ textAlign: 'center', marginY: 0.5 }}>
                            Water Bill: ₹{balances?.waterBill}
                        </Typography>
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
        </div>
    );
};

export default BlockBalanceSheetComponent;
