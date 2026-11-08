import * as React from 'react';
import { Button, Grid, Paper, IconButton, InputBase, MenuItem, Select, FormControl, InputLabel, Typography } from '@mui/material';
import AddIcon from '@mui/icons-material/Add';
import ShowForPermissionComponent from '../Utils/ShowForPermissionComponent';
import { Codes } from '../Utils/DictionaryCodes';
import WindowPopup from '../Window/WindowPopup';
import SearchIcon from '@mui/icons-material/Search';
import { IUserFilter } from '../../api/actions/UserActions';
import { useHouse } from '../../context/HouseContext';
import { HouseActions } from '../../api/actions/HouseActions';
import UpdateHouseTenants from './UpdateHouseTenants';
import { IHouseTenants } from '../../api/Payload';
import { Gantt, Task, ViewMode } from 'gantt-task-react';

// Function to generate a random color
const getRandomColor = () => {
    const letters = '0123456789ABCDEF';
    let color = '#';
    for (let i = 0; i < 6; i++) {
        color += letters[Math.floor(Math.random() * 16)];
    }
    return color;
};

export default function HouseTenantsList() {
    const [filter, setFilter] = React.useState<Partial<IUserFilter>>({});
    const [addPopup, setAddPopup] = React.useState(false);
    const [limit, setLimit] = React.useState(10); // Default limit
    const [offset, setOffset] = React.useState(0);
    const houseContext = useHouse();
    const [viewMode, setViewMode] = React.useState(ViewMode.Month);
    const [tasks, setTasks] = React.useState<Task[]>([]);

    const fetchData = async () => {
        const results = await HouseActions.GetHousesTenantsList(filter, limit, offset, { houseId: houseContext.editHouseContext?.id });
        if (results?.payload) {
            transformToGanttChartData(results.payload);
            houseContext.setHouseTenants(results.payload);
        }
    };

    const transformToGanttChartData = (sales: IHouseTenants[]) => {
        setTasks(
            sales.map(tenant => ({
                start: new Date(tenant.leaseEndDate && tenant.leaseStartDate ? tenant.leaseStartDate : tenant.availableFrom || new Date()),
                end: tenant.leaseEndDate ? new Date(tenant.leaseEndDate) : new Date(), // Replace with appropriate date if available
                name: tenant.tenantUsername || "Available",
                id: tenant.id.toString(),
                type: 'task',
                progress: 100,
                styles: {
                    progressColor: getRandomColor(),
                    progressSelectedColor: '#ff9e0d',
                },
            }))
        );
    };

    const handleCellClick = (task: Task) => {
        houseContext.setEditHouseTenantContext(houseContext.houseTenants.find(v => (v as IHouseTenants).id === task.id));
        setAddPopup(true);
    };

    const submitFilter = (v: string) => {
        setFilter({ userName: v } as IUserFilter);
        setOffset(0); // Reset offset on new filter
    };

    React.useEffect(() => {
        fetchData();
    }, [houseContext.editHouseContext?.id, filter, limit, offset]);

    const handleKeyDown = (event: React.KeyboardEvent<HTMLInputElement>) => {
        if (event.key === 'Enter') {
            const target = event.target as HTMLInputElement;
            submitFilter(target.value);
        }
    };

    return (
        <>
            <Grid container spacing={2} padding={1}>
                <Grid item xs={12}>
                    <Paper
                        elevation={3}
                        sx={{
                            display: 'flex',
                            alignItems: 'center',
                            padding: 1,
                            flexWrap: 'wrap',
                        }}
                    >
                        <FormControl size="small" sx={{ marginRight: 2, minWidth: 120 }}>
                            <InputLabel>Limit</InputLabel>
                            <Select
                                value={limit}
                                onChange={e => {
                                    setLimit(e.target.value as number);
                                    setOffset(0);
                                }}
                                label="Limit"
                            >
                                {[5, 10, 20, 50].map(num => (
                                    <MenuItem key={num} value={num}>
                                        {num}
                                    </MenuItem>
                                ))}
                            </Select>
                        </FormControl>
                        <InputBase
                            placeholder="Search by Username"
                            onKeyDown={handleKeyDown}
                            sx={{
                                flexGrow: 1,
                                border: '1px solid #ccc',
                                padding: '0 8px',
                                borderRadius: 1,
                                marginRight: 1,
                            }}
                        />
                        <IconButton onClick={() => submitFilter('')}>
                            <SearchIcon />
                        </IconButton>
                        <Button
                            variant="contained"
                            color="primary"
                            startIcon={<AddIcon />}
                            onClick={() => setAddPopup(true)}
                        >
                            Add
                        </Button>
                    </Paper>
                </Grid>

                <Grid item xs={12}>
                    <Paper
                        elevation={3}
                        sx={{
                            padding: 2,
                            borderRadius: 2,
                            overflowX: 'auto',
                            minHeight: 250,
                        }}
                    >
                        {tasks.length > 0 ? (
                            <>
                                <Grid container justifyContent="space-between" alignItems="center" mb={2}>
                                    <Typography variant="h6">Gantt Chart</Typography>
                                    <FormControl size="small" sx={{ minWidth: 120 }}>
                                        <InputLabel>View Mode</InputLabel>
                                        <Select
                                            value={viewMode}
                                            onChange={e => setViewMode(e.target.value as ViewMode)}
                                            label="View Mode"
                                        >
                                            {Object.values(ViewMode).map(mode => (
                                                <MenuItem key={mode} value={mode}>
                                                    {mode}
                                                </MenuItem>
                                            ))}
                                        </Select>
                                    </FormControl>
                                </Grid>
                                <Gantt
                                    tasks={tasks}
                                    viewMode={viewMode}
                                    onClick={handleCellClick}
                                />
                            </>
                        ) : (
                            <Typography variant="body1" align="center">
                                No data available
                            </Typography>
                        )}
                    </Paper>
                </Grid>
                <Grid item xs={12}>
                    <Button onClick={() => setOffset(prev => Math.max(prev - limit, 0))} disabled={offset === 0}>Previous</Button>
                    <Button onClick={() => setOffset(prev => prev + limit)}>Next</Button>
                </Grid>
            </Grid>

            {addPopup && (<ShowForPermissionComponent component={true} permissions={[Codes.WM_EDIT_OWN_HOUSE]}>
                <WindowPopup width="70%" open={addPopup} setOpen={setAddPopup}>
                    <UpdateHouseTenants
                        initialData={houseContext.editHouseTenantContext}
                        setAddPopup={setAddPopup}
                    />
                </WindowPopup>
            </ShowForPermissionComponent>)}

        </>
    );
}
