import * as React from 'react';
import { GridActionsCellItem, GridColDef } from '@mui/x-data-grid';
import { Button, FormControl, Grid, IconButton, InputBase, InputLabel, MenuItem, Paper, Select, TextField, Tooltip, debounce } from '@mui/material';
import RefreshIcon from '@mui/icons-material/Refresh';
import GridDataComponent from '../DataGrid/GridDataComponent';
import SearchIcon from '@mui/icons-material/Search';
import { ITransactionFilter, TransactionActions } from '../../api/actions/TransactionActions';
import { useTransaction } from '../../context/TransactionContext';
import { ITransaction } from '../../api/Payload';
import { useErrorContext } from '../../context/ErrorContext';
import { useSuccessContext } from '../../context/SuccessContext';

const columns: GridColDef[] = [
    {
        field: 'description',
        headerName: 'Description',
        width: 250,
        editable: false,
    },
    {
        field: 'received',
        headerName: 'Received',
        editable: false,
        width: 100,
        type: 'number'
    },
    {
        field: 'paymentId',
        width: 200,
        headerName: 'Payment Id',
        editable: false,
    },
    {
        field: 'orderId',
        width: 200,
        headerName: 'Order Id',
        editable: false,
        type: 'text'
    },
    {
        field: 'status',
        width: 150,
        headerName: 'Status',
        editable: false,
        type: 'text'
    },
    {
        field: 'dateTime',
        width: 250,
        headerName: 'Date',
        editable: false,
        type: 'string'
    }
];

const filterColumns = ['houseNumber', 'id', 'status', 'description', 'paymentId', 'orderId']

interface IEditorTool {
    submitFilter: (column: string, v?: string, start?: Date, end?: Date) => void,
}

function EditToolbar(props: IEditorTool) {
    const textRef = React.useRef();
    const [startDate, setStartDate] = React.useState<Date>();
    const [endDate, setEndDate] = React.useState<Date>();
    const [searchText, setSearchText] = React.useState<string>();
    const [selectedColumn, setSelectedColumn] = React.useState<string>('description'); // Default column to search

    const handleStartDateChange = (event: React.ChangeEvent<HTMLInputElement>) => {
        setStartDate(new Date(event.target.value));
    };

    const handleEndDateChange = (event: React.ChangeEvent<HTMLInputElement>) => {
        setEndDate(new Date(event.target.value));
    };

    return (<div>
        <Grid container spacing={2} padding={2} alignItems="center">
            <Grid item xs={12} sm={2}>
                <FormControl fullWidth>
                    <InputLabel id="column-select-label">Search Column</InputLabel>
                    <Select
                        labelId="column-select-label"
                        id="column-select"
                        value={selectedColumn}
                        label="Search Column"
                        sx={{ height: '40px', '& .MuiSelect-select': { height: '40px', display: 'flex', alignItems: 'center' } }}
                        onChange={e => setSelectedColumn(e.target.value)}
                    >
                        {filterColumns.map((col) => (
                            <MenuItem key={col} value={col}>
                                {col}
                            </MenuItem>
                        ))}
                    </Select>
                </FormControl>
            </Grid>
            <Grid item xs={12} sm={3}>
                <Paper
                    sx={{ display: 'flex', alignItems: 'center', padding: '2px 4px', width: '100%' }}
                >
                    <InputBase
                        sx={{ ml: 1, flex: 1 }}
                        inputRef={textRef}
                        placeholder="Search"
                        inputProps={{ 'aria-label': 'search' }}
                        onChange={e => setSearchText(e.target.value)}
                    />
                    <IconButton type="button" aria-label="search">
                        <SearchIcon />
                    </IconButton>
                </Paper>
            </Grid>
            <Grid item xs={12} sm={3}>
                <TextField
                    fullWidth
                    label="Start Date"
                    type="datetime-local"
                    value={startDate}
                    onChange={handleStartDateChange}
                    InputLabelProps={{
                        shrink: true,
                    }}
                    sx={{
                        '& .MuiInputBase-root': {
                            height: '40px', // Ensures the input itself fills the container height
                        },
                    }}
                />
            </Grid>
            <Grid item xs={12} sm={3}>
                <TextField
                    fullWidth
                    label="End Date"
                    type="datetime-local"
                    value={endDate}
                    onChange={handleEndDateChange}
                    InputLabelProps={{
                        shrink: true,
                    }}
                    sx={{
                        '& .MuiInputBase-root': {
                            height: '40px', // Ensures the input itself fills the container height
                        },
                    }}
                />
            </Grid>
            <Grid item xs={12} sm={1}>
                <Button fullWidth color="primary" variant="contained" onClick={() => props.submitFilter(selectedColumn, searchText, startDate, endDate)} startIcon={<RefreshIcon />} >
                    Refresh
                </Button>
            </Grid>
        </Grid>
    </div>);
}

export default function TransactionsComponent() {

    const [filter, setFilter] = React.useState({} as ITransactionFilter)
    const [limit, setLimit] = React.useState(100)
    const [offset, setOffset] = React.useState(0)
    const transactionContext = useTransaction()
    const error = useErrorContext()
    const success = useSuccessContext()

    const getData = debounce(() =>
        TransactionActions.GetTransactionListFilter(filter, limit, offset).then(results => {
            if (results !== null && !("error" in results))
                if (results?.payload)
                    transactionContext.setTransactions(results.payload)
        }), 100)

    React.useEffect(() => {
        getData()
    }, [])

    React.useEffect(() => {
        getData()
    }, [filter])

    React.useEffect(() => {
        getData()
    }, [limit, offset])

    const submitFilter = (column: string, v?: string, start?: Date, end?: Date) => {
        var filter = {} as any
        if (v)
            try {
                const pi = parseInt(v)
                if (pi)
                    filter['houseNumber'] = parseInt(v)
            } catch (e) {

            }
        if (start && end) {
            filter['range'] = { start, end }
        }
        if (v) {
            filter[column] = v

        }
        setFilter(filter as ITransactionFilter)
    };

    const handleRefresh = (v: ITransaction) => {
        if (v.paymentId)
            TransactionActions.RefreshTransactions({ payment_id: v.paymentId }).then(res => {
                if (res.payload) {
                    success.handleSuccess("refreshed successfully")
                    getData()
                } else {
                    error.handleError({ code: res.errorCode || "", message: res.errorMessage || res.message || "", error: true })
                }
            })
    }

    const otherActions = (v: ITransaction) => [
        <Tooltip title="Refresh Status" arrow>
            <GridActionsCellItem
                icon={<RefreshIcon />}
                label="Refresh Status"
                onClick={(e) => handleRefresh(v)}
                color="inherit"
            />
        </Tooltip>
    ]

    return (
        <>
            <GridDataComponent
                data={transactionContext.transactions}
                actionButtons={true}
                columnDefinitions={columns}
                setLimit={setLimit}
                limit={limit}
                rowIdCol={"id"}
                ToolBar={() => <EditToolbar submitFilter={submitFilter} />}
                setOffset={setOffset}
                otherActions={(v) => otherActions(v)}
            />
        </>
    );
}
