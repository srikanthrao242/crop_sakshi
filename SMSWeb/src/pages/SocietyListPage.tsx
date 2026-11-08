import * as React from 'react';
import Paper from '@mui/material/Paper';
import { GridColDef, GridValueGetterParams } from '@mui/x-data-grid';
import { useSociety } from '../context/SocietyContext';
import { ISocietiesFilter, SocietyActions } from '../api/actions/SocietyActions';
import { Button, Grid, IconButton, InputBase, debounce } from '@mui/material';
import GridDataComponent from '../components/DataGrid/GridDataComponent';
import SearchIcon from '@mui/icons-material/Search';
import AddIcon from '@mui/icons-material/Add';
import ShowForPermissionComponent from '../components/Utils/ShowForPermissionComponent';
import SocietyComponent from '../components/Society/SocietyComponent';
import WindowPopup from '../components/Window/WindowPopup';
import { ISocietyData } from '../api/Payload';

const columns: GridColDef[] = [
    {
        field: 'id',
        headerName: 'Token',
        width: 400,
        editable: false,
        valueGetter: (params: GridValueGetterParams) =>
            `${params.row.id}`,
    },
    {
        field: 'title',
        headerName: 'Name',
        width: 400,
        editable: true,
        type: 'string'
    },
    { field: 'active', width: 200, headerName: 'Active', type: 'boolean', },
];

interface IEditorTool {
    submitFilter: (v: string) => void,
    handleAdd: () => void
}

function EditToolbar(props: IEditorTool) {
    const textRef = React.useRef();

    return () =>
        <Grid container>
            <Grid item xs={4}>
                <Paper
                    sx={{ display: 'flex', alignItems: 'center' }}
                >
                    <InputBase
                        sx={{ ml: 1, flex: 1 }}
                        inputRef={textRef}
                        placeholder="Search"
                        inputProps={{ 'aria-label': 'search' }}
                    />
                    <IconButton onClick={() => textRef.current ? props.submitFilter((textRef.current as HTMLInputElement).value) : ""} type="button" aria-label="search">
                        <SearchIcon />
                    </IconButton>
                </Paper>
            </Grid>
            <Grid item xs={5.2}></Grid>
            <Grid item xs={2.8}>
                <Button color="primary" onClick={props.handleAdd} startIcon={<AddIcon />} >
                    Add
                </Button>
            </Grid>
        </Grid>;
}

export default function SocietyListPage() {

    const [filter, setFilter] = React.useState({} as ISocietiesFilter)
    const [addPopup, setAddPopup] = React.useState(false)
    const [limit, setLimit] = React.useState(100)
    const [offset, setOffset] = React.useState(0)
    const societyContext = useSociety()

    const getData = debounce(() =>
        SocietyActions.GetSocietyListFilter(filter, limit, offset).then(results => {
            if (results !== null && !("error" in results))
                if (results?.payload)
                    societyContext.setSocieties(results.payload)
        }), 100)

    React.useEffect(() => {
        getData()
    }, [filter])

    React.useEffect(() => {
        getData()
    }, [limit, offset])

    const submitFilter = (v: string) => {
        setFilter({ token: v } as ISocietiesFilter)
    };

    const handleAdd = () => {
        societyContext.setEditSocietyContext(undefined)
        setAddPopup(!addPopup)
    };


    return (<>
        <GridDataComponent data={societyContext.societies}
            actionButtons={true}
            columnDefinitions={columns}
            setLimit={setLimit}
            limit={limit}
            handleEdit={(v) => {
                setAddPopup(!addPopup)
                societyContext.setEditSocietyContext(v)
            }}
            ToolBar={EditToolbar({ "submitFilter": submitFilter, "handleAdd": handleAdd })}
            setOffset={setOffset}
        />
        <ShowForPermissionComponent permissions={["WM_SOCIETY_EDIT"]}>
            {
                addPopup && <WindowPopup width="70%" open={addPopup} setOpen={setAddPopup}>
                    <SocietyComponent></SocietyComponent>
                </WindowPopup>
            }
        </ShowForPermissionComponent>
    </>);
}