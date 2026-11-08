import React, { useState, useEffect } from 'react';
import { Grid, Typography, Box, useTheme } from '@mui/material';
import { BalanceActions } from '../../api/actions/BalanceActions';
import { IBalanceResponse } from '../../api/Payload';
import Groups3Icon from '@mui/icons-material/Groups3';

const SocietyBalanceSheetComponent: React.FC = () => {
    const [balances, setBalances] = useState<IBalanceResponse>();
    const theme = useTheme();

    useEffect(() => {
        BalanceActions.GetSocietyBalance({
            month: 0,
            year: 0,
        }).then(res => {
            if (res?.payload) setBalances(res.payload);
        });
    }, []);

    return (
        <div style={{ width: '100%' }}>
            <Grid container spacing={2} padding={2} alignItems="center" justifyContent="center">
                {/* Main Content Container */}
                <Grid item xs={12} container alignItems="center" justifyContent="center">
                    <Box
                        sx={{
                            width: '100%',
                            display: 'flex',
                            flexDirection: 'column',
                            alignItems: 'center',
                            borderRadius: 2,
                        }}
                    >
                        <Groups3Icon sx={{ fontSize: 40, color: theme.palette.primary.main }} />
                        <Typography variant="h6" sx={{ textAlign: 'center', marginY: 1 }}>
                            Society Balance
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
            </Grid>
        </div>
    );
};

export default SocietyBalanceSheetComponent;
