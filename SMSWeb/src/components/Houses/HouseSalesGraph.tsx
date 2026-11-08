import * as React from 'react';
import {
    Button,
    Grid,
    Paper,
    IconButton,
    InputBase,
    MenuItem,
    Select,
    FormControl,
    InputLabel,
    Typography,
} from '@mui/material';
import AddIcon from '@mui/icons-material/Add';
import SearchIcon from '@mui/icons-material/Search';
import ShowForPermissionComponent from '../Utils/ShowForPermissionComponent';
import WindowPopup from '../Window/WindowPopup';
import { Gantt, Task, ViewMode } from 'gantt-task-react';
import "gantt-task-react/dist/index.css";
import UpdateHouseSales from './UpdateHouseSales';
import { useHouse } from '../../context/HouseContext';
import { HouseActions } from '../../api/actions/HouseActions';
import { IUserFilter } from '../../api/actions/UserActions';
import { IHouseSales } from '../../api/Payload';
import { Codes } from '../Utils/DictionaryCodes';

// Function to generate a random color
const getRandomColor = () => {
    const letters = '0123456789ABCDEF';
    let color = '#';
    for (let i = 0; i < 6; i++) {
        color += letters[Math.floor(Math.random() * 16)];
    }
    return color;
};

export default function HouseSalesGraph() {
    const [filter, setFilter] = React.useState<Partial<IUserFilter>>({});
    const [addPopup, setAddPopup] = React.useState(false);
    const [limit, setLimit] = React.useState(10);
    const [offset, setOffset] = React.useState(0);
    const [viewMode, setViewMode] = React.useState(ViewMode.Month);
    const houseContext = useHouse();
    const [tasks, setTasks] = React.useState<Task[]>([]);

    const fetchData = async () => {
        const results = await HouseActions.GetHousesSalesList(filter, limit, offset, {
            houseId: houseContext.editHouseContext?.id,
        });
        if (results?.payload) {
            transformToGanttChartData(results.payload);
            houseContext.setHouseSales(results.payload);
        }
    };

    const transformToGanttChartData = (sales: IHouseSales[]) => {
        setTasks(
            sales.map(sale => ({
                start: new Date(sale.availableFrom || sale.saleDate || new Date()),
                end: new Date(), // Replace with appropriate date if available
                name: sale.buyerUsername || "Available",
                id: sale.id.toString(),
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
        const selectedSale = houseContext.houseSales.find(sale => (sale as IHouseSales).id === task.id);
        houseContext.setEditHouseSaleContext(selectedSale);
        setAddPopup(true);
    };

    const submitFilter = (searchValue: string) => {
        setFilter({ userName: searchValue } as IUserFilter);
        setOffset(0); // Reset offset on new filter
    };

    const handleKeyDown = (event: React.KeyboardEvent<HTMLInputElement>) => {
        if (event.key === 'Enter') {
            const target = event.target as HTMLInputElement;
            submitFilter(target.value);
        }
    };

    React.useEffect(() => {
        fetchData();
    }, [houseContext.editHouseContext?.id, filter, limit, offset]);

    return (
        <Grid container spacing={2} padding={2}>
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

            <Grid item xs={12} sx={{ textAlign: 'center' }}>
                <Button
                    variant="outlined"
                    onClick={() => setOffset(prev => Math.max(prev - limit, 0))}
                    disabled={offset === 0}
                    sx={{ marginRight: 2 }}
                >
                    Previous
                </Button>
                <Button
                    variant="outlined"
                    onClick={() => setOffset(prev => prev + limit)}
                >
                    Next
                </Button>
            </Grid>

            {addPopup && (
                <ShowForPermissionComponent component={true} permissions={[Codes.WM_EDIT_OWN_HOUSE]}>
                    <WindowPopup width="70%" open={addPopup} setOpen={setAddPopup}>
                        <UpdateHouseSales
                            initialData={houseContext.editHouseSaleContext}
                            setAddPopup={setAddPopup}
                        />
                    </WindowPopup>
                </ShowForPermissionComponent>
            )}
        </Grid>
    );
}
