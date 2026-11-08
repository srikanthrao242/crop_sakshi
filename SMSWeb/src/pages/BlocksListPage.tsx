import * as React from 'react';
import Paper from '@mui/material/Paper';
import { Button, Chip, Divider, Grid, IconButton, InputBase, Link, Typography, debounce, useTheme } from '@mui/material';
import SearchIcon from '@mui/icons-material/Search';
import AddIcon from '@mui/icons-material/Add';
import GridViewIcon from '@mui/icons-material/GridView';
import ShowForPermissionComponent from '../components/Utils/ShowForPermissionComponent';
import { useBlock } from '../context/BlockContext';
import { BlockActions, IBlocksFilter } from '../api/actions/BlockActions';
import { Codes } from '../components/Utils/DictionaryCodes';
import AddBlockForm from '../components/Blocks/AddBlockForm';
import WindowPopup from '../components/Window/WindowPopup';
import { IBlocks } from '../api/Payload';
import TileGrid from '../components/DataGrid/TileGrdComponent';
import HomeIcon from '@mui/icons-material/Home';
import { useNavigate } from 'react-router-dom';
import { useHouse } from '../context/HouseContext';


interface IEditorTool {
    submitFilter: (v: string) => void;
    handleAdd: () => void;
}

const EditToolbar: React.FC<IEditorTool> = ({ submitFilter, handleAdd }) => {
    const textRef = React.useRef<HTMLInputElement>(null);

    return (
        <Grid container spacing={0} alignItems="center">
            <Grid item xs={6} sx={{ paddingBottom: 0 }}>
                <Paper
                    sx={{ display: 'flex', alignItems: 'center' }}
                >
                    <InputBase
                        sx={{ ml: 1, flex: 1 }}
                        inputRef={textRef}
                        placeholder="Search"
                        inputProps={{ 'aria-label': 'search' }}
                    />
                    <IconButton onClick={() => textRef.current ? submitFilter(textRef.current.value) : ""} aria-label="search">
                        <SearchIcon />
                    </IconButton>
                </Paper>
            </Grid>
            <Grid item xs={6} display="flex" justifyContent="flex-end" sx={{ paddingBottom: 0 }}>
                <Button
                    color="primary"
                    onClick={handleAdd}
                    startIcon={<AddIcon />}
                >
                    Add New Block
                </Button>
            </Grid>
        </Grid>
    );
}


export default function BlocksListPage() {

    const [filter, setFilter] = React.useState({} as IBlocksFilter)
    const [addPopup, setAddPopup] = React.useState(false)
    const [limit, setLimit] = React.useState(100)
    const [offset, setOffset] = React.useState(0)
    const blockContext = useBlock()
    const houseContext = useHouse()

    const theme = useTheme()

    const getData = debounce(() =>
        BlockActions.GetBlocksListFilter(filter, limit, offset).then(results => {
            if (results !== null && !("error" in results))
                if (results?.payload)
                    blockContext.setBlocks(results.payload)
        }), 100)

    React.useEffect(() => {
        getData()
    }, [filter])

    React.useEffect(() => {
        getData()
    }, [limit, offset])

    const submitFilter = (v: string) => {
        setFilter({ token: v } as IBlocksFilter)
    };

    const handleAdd = () => {
        blockContext.setEditBlockContext(undefined)
        setAddPopup(!addPopup)
    };

    const handleEdit = (item: IBlocks) => {
        blockContext.setEditBlockContext(item)
        setAddPopup(!addPopup)
    };

    const handlePagination = (direction: 'next' | 'prev') => {
        if (direction === 'next') {
            setOffset(prevOffset => prevOffset + limit);
        } else if (direction === 'prev') {
            setOffset(prevOffset => Math.max(prevOffset - limit, 0));
        }
    };

    const navigate = useNavigate();

    const handleNavigation = (item: IBlocks) => {
        houseContext.setHouseFilter({ blockId: item.id })
        navigate('/dashboard/houses'); // Or any dynamic route like `/houses/${item.id}`
    };

    const tileBody = (item: IBlocks) => {
        return <>
            <Typography variant="body2" sx={{ textAlign: 'center', marginY: 0.5 }}>
                Floors: {item.numberOfFloors}
            </Typography>
            <Typography variant="body2" sx={{ margin: 0, padding: 0 }}>
                <Link underline="hover" onClick={() => handleNavigation(item)} sx={{ cursor: 'pointer' }}>
                    Houses: {item.numberOfHouses}
                </Link>
            </Typography>
        </>
    }

    return (
        <Grid container rowGap={0} rowSpacing={0} sx={{ padding: 1 }}>
            {/* Edit Toolbar with Search and Add Button */}
            <Grid item xs={12}>
                <EditToolbar submitFilter={submitFilter} handleAdd={handleAdd} />
            </Grid>
            <Grid item xs={12} sm={12} sx={{ marginTop: 0 }} alignItems="center">
                <Divider>
                    <Chip label="Block list" size="small" />
                </Divider>
            </Grid>
            {/* TileGrid Component */}
            <Grid item xs={12} sx={{ paddingTop: 0, paddingBottom: 0 }}>
                <TileGrid
                    getIcon={(item) => <GridViewIcon sx={{ fontSize: 40, color: item?.active ? theme.palette.primary.main : theme.palette.error.light }} />}
                    height={400}
                    tileData={blockContext.blocks}
                    getTitle={(item) => `#${item.name as unknown as string || ""}`}
                    getBody={tileBody}
                    handleEdit={handleEdit}
                />
            </Grid>
            {/* Pagination Controls */}
            <Grid container columnSpacing={1} justifyContent="center" sx={{ marginTop: 0 }}>
                <Grid item sx={{ margin: 0 }}>
                    <Button
                        variant="outlined"
                        onClick={() => handlePagination('prev')}
                        disabled={offset === 0}
                    >
                        Previous
                    </Button>
                </Grid>
                <Grid item sx={{ margin: 0 }}>
                    <Button
                        variant="outlined"
                        onClick={() => handlePagination('next')}
                    >
                        Next
                    </Button>
                </Grid>
            </Grid>

            {/* Add House Popup */}
            <ShowForPermissionComponent permissions={[Codes.WM_EDIT_BLOCK]}>
                {
                    addPopup && <WindowPopup width="70%" open={addPopup} setOpen={setAddPopup}>
                        <AddBlockForm initialData={blockContext.editBlockContext} setAddPopup={setAddPopup}></AddBlockForm>
                    </WindowPopup>
                }
            </ShowForPermissionComponent>
        </Grid>
    );
}