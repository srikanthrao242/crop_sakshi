import * as React from 'react';
import { Button, Chip, Divider, Grid, Typography, useTheme } from '@mui/material';
import ShowForPermissionComponent from '../Utils/ShowForPermissionComponent';
import WindowPopup from '../Window/WindowPopup';
import TileGrid from '../DataGrid/TileGrdComponent';
import { debounce } from 'lodash';
import { Codes } from '../Utils/DictionaryCodes';
import { HiOutlineUsers } from 'react-icons/hi';
import { IDictionaryFilter, DictionaryActions } from '../../api/actions/DictionaryActions';
import { IDictionary } from '../../api/Schema';
import { useGroup } from '../../context/GroupsContext';
import DictionaryTypeDropdown from '../DropDown';
import AddGroupForm from './AddGroupsForm';
import AddIcon from '@mui/icons-material/Add';


export default function GroupsTypeListPage() {
    const [addPopup, setAddPopup] = React.useState(false);
    const [limit, setLimit] = React.useState(100);
    const [offset, setOffset] = React.useState(0);
    const [filter, setFilter] = React.useState<IDictionaryFilter>({});
    const dictioaryContext = useGroup()
    const theme = useTheme();

    const getData = debounce(() => {
        if (dictioaryContext.editGroupContext?.code) {
            DictionaryActions.GetDictionaryListFilter({ dictionaryTypeCode: dictioaryContext.editGroupContext?.code }, limit, offset).then(results => {
                if (results !== null && !("error" in results))
                    if (results?.payload)
                        dictioaryContext.setDictionaries(results.payload)
            })
        }
    }, 100);

    React.useEffect(() => {
        if (dictioaryContext.editGroupContext?.code)
            getData()
    }, [dictioaryContext.editGroupContext])

    React.useEffect(() => {
        getData();
    }, []);

    React.useEffect(() => {
        getData();
    }, [filter]);

    React.useEffect(() => {
        getData();
    }, [offset]);

    const tileBody = (item: IDictionary) => {
        return (
            <>
                <Typography variant="body2" sx={{ textAlign: 'center', marginY: 1 }}>
                    <strong>Description:</strong> {item.description}
                </Typography>
            </>
        );
    };

    const handleAdd = () => {
        dictioaryContext.setEditDictionaryContext(undefined)
        setAddPopup(!addPopup)
    };

    const handlePagination = (direction: 'next' | 'prev') => {
        if (direction === 'next') {
            setOffset(prevOffset => prevOffset + limit);
        } else if (direction === 'prev') {
            setOffset(prevOffset => Math.max(prevOffset - limit, 0));
        }
    }

    return (
        <>
            <Grid container alignContent={'top'}>
                {/* Edit Toolbar with Search and Add Button */}
                <Grid item xs={9} padding={2}>
                    <DictionaryTypeDropdown
                        label='Select Group Type'
                        onChange={(d) => dictioaryContext.setEditGroupContext(d)}
                    />
                </Grid>
                <Grid item xs={3} padding={2}>
                    <Button color="primary" onClick={handleAdd} startIcon={<AddIcon />} >
                        Add
                    </Button>
                </Grid>
                <Grid item xs={12} sm={12}>
                    <Divider>
                        <Chip label="Groups" size="medium" color="primary" />
                    </Divider>
                </Grid>
                {/* TileGrid Component */}
                <Grid item xs={12}>
                    <TileGrid
                        getIcon={(item) => (
                            <HiOutlineUsers
                                style={{
                                    fontSize: 40,
                                    color: item ? theme.palette.primary.main : theme.palette.error.light,
                                }}
                            />
                        )}
                        height={700}
                        tileData={dictioaryContext.dictioanries.map((v) => ({ ...v, id: v.id || '' }))}
                        getTitle={(item) => `#${item.displayName || ''}`}
                        getBody={tileBody}
                        handleEdit={(v) => {
                            setAddPopup(!addPopup);
                            dictioaryContext.setEditDictionaryContext(v)
                        }}
                    />
                </Grid>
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
            </Grid>


            {
                addPopup && dictioaryContext.editGroupContext &&
                <ShowForPermissionComponent component={true} permissions={[Codes.WM_EDIT_DICTIONARY]}><WindowPopup width="70%" open={addPopup} setOpen={setAddPopup}>
                    <AddGroupForm initialData={dictioaryContext.editDictionaryContext} dictionaryType={dictioaryContext.editGroupContext} setAddPopup={setAddPopup}></AddGroupForm>
                </WindowPopup></ShowForPermissionComponent>
            }

        </>
    );
}
