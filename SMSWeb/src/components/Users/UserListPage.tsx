import * as React from 'react';
import { GridColDef, GridValueGetterParams } from '@mui/x-data-grid';
import { Button, Grid, IconButton, InputBase, Paper, debounce } from '@mui/material';
import AddIcon from '@mui/icons-material/Add';
import ShowForPermissionComponent from '../Utils/ShowForPermissionComponent';
import { Codes } from '../Utils/DictionaryCodes';
import GridDataComponent from '../DataGrid/GridDataComponent';
import WindowPopup from '../Window/WindowPopup';
import { useUser } from '../../context/UserContext';
import SearchIcon from '@mui/icons-material/Search';
import { IUserFilter, UserActions } from '../../api/actions/UserActions';
import UserComponent from './UserComponent';
import UserForm from './UserForm';

const columns: GridColDef[] = [
    {
        field: 'username',
        headerName: 'Username',
        width: 150,
        editable: false,
        valueGetter: (params: GridValueGetterParams) =>
            `${params.row.username}`,
    },
    {
        field: 'title',
        headerName: 'Title',
        editable: false,
        type: 'text'
    },
    {
        field: 'firstName',
        width: 200,
        headerName: 'Name',
        editable: false,
        valueGetter: (params: GridValueGetterParams) =>
            `${params.row.firstName || ""} ${params.row.middleName || ""} ${params.row.lastName || ""}`,
    },
    {
        field: 'genderDisplayName',
        headerName: 'Gender',
        editable: false,
        type: 'text'
    },
    {
        field: 'email',
        headerName: 'Email',
        width: 250,
        editable: false,
        type: 'text'
    },
    {
        field: 'phone',
        headerName: 'phone',
        width: 150,
        editable: false,
        type: 'text'
    },
    { field: 'active', headerName: 'Active', type: 'boolean' },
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

export default function UsersListPage() {

    const [filter, setFilter] = React.useState({} as IUserFilter)
    const [addPopup, setAddPopup] = React.useState(false)
    const [editPopup, setEditPopup] = React.useState(false)
    const [limit, setLimit] = React.useState(100)
    const [offset, setOffset] = React.useState(0)
    const userContext = useUser()

    const getData = debounce(() =>
        UserActions.GetUserListFilter(filter, limit, offset).then(results => {
            if (results !== null && !("error" in results))
                if (results?.payload)
                    userContext.setUsers(results.payload)
        }), 100)

    const handleAdd = () => {
        userContext.setEditUserContext(undefined)
        setAddPopup(!addPopup)
    };

    React.useEffect(() => {
        getData()
    }, [])

    React.useEffect(() => {
        getData()
    }, [filter])

    React.useEffect(() => {
        getData()
    }, [limit, offset])

    const submitFilter = (v: string) => {
        setFilter({ userName: v } as IUserFilter)
    };

    return (<>
        <GridDataComponent data={userContext.users}
            actionButtons={true}
            columnDefinitions={columns}
            setLimit={setLimit}
            limit={limit}
            rowIdCol={"userRoleId"}
            handleEdit={(v) => {
                setEditPopup(!editPopup)
                userContext.setEditUserContext(v)
            }}
            ToolBar={EditToolbar({ "submitFilter": submitFilter, "handleAdd": handleAdd })}
            setOffset={setOffset}
        />

        {
            editPopup && <ShowForPermissionComponent component={true} permissions={[Codes.WM_EDIT_USER]}><WindowPopup width="70%" open={editPopup} setOpen={setEditPopup}>
                <UserComponent setEditPopup={setEditPopup} />
            </WindowPopup></ShowForPermissionComponent>
        }
        {
            addPopup && <ShowForPermissionComponent component={true} permissions={[Codes.WM_EDIT_USER]}><WindowPopup width="70%" open={addPopup} setOpen={setAddPopup}>
                <UserForm setAddPopup={setAddPopup} />
            </WindowPopup></ShowForPermissionComponent>
        }

    </>);
}