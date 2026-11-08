import * as React from 'react';
import { debounce, Grid, InputBase, Paper, Button, Box, IconButton, useTheme, Typography, Chip, Divider } from '@mui/material';
import ShowForPermissionComponent from '../Utils/ShowForPermissionComponent';
import { Codes } from '../Utils/DictionaryCodes';
import WindowPopup from '../Window/WindowPopup';
import { useHouse } from '../../context/HouseContext';
import { HouseActions, IHouseFilter } from '../../api/actions/HouseActions';
import AddHouseForm from './AddHouseForm';
import TileGrid from '../DataGrid/TileGrdComponent';
import { IHouse, IParkingSlots } from '../../api/Payload';
import { Add as AddIcon, Search as SearchIcon } from '@mui/icons-material';
import HomeIcon from '@mui/icons-material/Home';
import { UserActions } from '../../api/actions/UserActions';

interface IVHouses extends IHouse {
    id: string;
}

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
                    Add New House
                </Button>
            </Grid>
        </Grid>
    );
}

interface ContactInfo {
    email?: string
    phone?: string
}

export default function HousesListPage() {
    const [addPopup, setAddPopup] = React.useState(false);
    const [limit, setLimit] = React.useState(40);
    const [offset, setOffset] = React.useState(0);
    const houseContext = useHouse();
    const [filter, setFilter] = React.useState<IHouseFilter>(houseContext.houseFilter);
    const [contactDetails, setContactDetails] = React.useState<ContactInfo>()
    const [owner, setOwner] = React.useState<string>()
    const [ribbonPopup, setRibbonPopup] = React.useState<JSX.Element>()

    const theme = useTheme()

    React.useEffect(() => {
        setFilter(houseContext.houseFilter)
    }, [houseContext.houseFilter])

    const getData = React.useCallback(
        debounce(() => {
            HouseActions.GetHousesList(filter, limit, offset, {}).then(results => {
                if (results !== null && !("error" in results)) {
                    if (results?.payload) {
                        houseContext.setHouses(results.payload);
                    }
                }
            });
        }, 100),
        [filter, limit, offset, houseContext]
    );

    React.useEffect(() => {
        getData();
    }, []);

    React.useEffect(() => {
        getData();
    }, [filter]);

    React.useEffect(() => {
        getData();
    }, [offset]);

    React.useEffect(() => {
        if (contactDetails) {
            setRibbonPopup(<>
                <Typography variant="h6" gutterBottom>
                    Contact Details
                </Typography>
                <Divider />
                {contactDetails.phone && <Typography variant="body2">
                    <strong>Phone:</strong> {contactDetails?.phone}
                </Typography>}
                {contactDetails.email && <Typography variant="body2">
                    <strong>Email:</strong> {contactDetails.email}
                </Typography>}
            </>)
        }
    }, [contactDetails]);

    React.useEffect(() => {
        UserActions.GetUserListFilter({ id: owner }, 1, 0, {}).then(res => {
            if (res.payload && res.payload.length > 0) {
                const contacts = {
                    "phone": res.payload[0].phone,
                    "email": res.payload[0].email
                } as ContactInfo
                setContactDetails(contacts)
            }
        })
    }, [owner]);

    const handleAdd = () => {
        houseContext.setEditHouseContext(undefined);
        setAddPopup(true);
    };

    const handleEdit = (item: IVHouses) => {
        houseContext.setEditHouseContext(item);
        setAddPopup(true);
    };

    const submitFilter = (value: string) => {
        try {
            const numberFilter = parseInt(value);
            if (!isNaN(numberFilter)) {
                setFilter({ number: numberFilter } as IHouseFilter);
            } else {
                setFilter({});
            }
        } catch (e) {
            console.error("Filter submission error:", e);
        }
    };

    const handlePagination = (direction: 'next' | 'prev') => {
        if (direction === 'next') {
            setOffset(prevOffset => prevOffset + limit);
        } else if (direction === 'prev') {
            setOffset(prevOffset => Math.max(prevOffset - limit, 0));
        }
    };

    const parkingStatus = (parking: IParkingSlots[]) => {
        return parking.flatMap(item => {
            switch (item.statusCode) {
                case "OCCUPIED_BY_OWNER_FOR_RENT":
                    return [{ color: "green", text: `${item.parkingTypeDisplayName} Parking Occupied` }, { color: "yellow", text: `${item.parkingTypeDisplayName} Parking For Rent`, hoverText: ribbonPopup }];
                case "OCCUPIED_BY_OWNER_FOR_SALE":
                    return [{ color: "green", text: `${item.parkingTypeDisplayName} Parking Occupied` }, { color: "red", text: `${item.parkingTypeDisplayName} Parking For Sale`, hoverText: ribbonPopup }];
                case "OCCUPIED_BY_OWNER":
                    return [{ color: "green", text: `${item.parkingTypeDisplayName} Parking Occupied` }];
                case "OCCUPIED_BY_TENANT":
                    return [{ color: "green", text: `${item.parkingTypeDisplayName} Parking Occupied` }];
                case "VACANT_FOR_RENT":
                    return [{ color: "red", text: `${item.parkingTypeDisplayName} Parking Vacant` }, { color: "Yellow", text: `${item.parkingTypeDisplayName} Parking For Rent`, hoverText: ribbonPopup }];
                case "VACANT_FOR_SALE":
                    return [{ color: "red", text: `${item.parkingTypeDisplayName} Parking Vacant` }, { color: "red", text: `${item.parkingTypeDisplayName} Parking For Sale`, hoverText: ribbonPopup }];
                default:
                    return []
            }
        })
    }

    const findStatus = (item: IVHouses) => {
        setOwner(item.ownerId)
        switch (item.dictHouseStatusCode) {
            case "OCCUPIED_BY_OWNER_FOR_RENT":
                return [{ color: "green", text: "Occupied" }, { color: "yellow", text: "For Rent", hoverText: ribbonPopup }].concat(parkingStatus(item.parking || []));
            case "OCCUPIED_BY_OWNER_FOR_SALE":
                return [{ color: "green", text: "Occupied" }, { color: "red", text: "For Sale", hoverText: ribbonPopup }].concat(parkingStatus(item.parking || []));
            case "OCCUPIED_BY_OWNER":
                return [{ color: "green", text: "Occupied" }].concat(parkingStatus(item.parking || []));
            case "OCCUPIED_BY_TENANT":
                return [{ color: "green", text: "Occupied" }].concat(parkingStatus(item.parking || []));
            case "VACANT_FOR_RENT":
                return [{ color: "red", text: "Vacant" }, { color: "Yellow", text: "For Rent", hoverText: ribbonPopup }].concat(parkingStatus(item.parking || []));
            case "VACANT_FOR_SALE":
                return [{ color: "red", text: "Vacant" }, { color: "red", text: "For Sale", hoverText: ribbonPopup }].concat(parkingStatus(item.parking || []));
            default:
                return parkingStatus(item.parking || [])
        }
    }

    const tileBody = (item: IVHouses) => {
        return <>
            <Typography variant="body2" sx={{ textAlign: 'center', marginY: 0.5 }}>
                Floor: {item.floorNumber}
            </Typography>
            <Typography variant="body2" sx={{ textAlign: 'center', marginY: 0.5 }}>
                Block: {item.blockName}
            </Typography>
        </>
    }


    return (
        <Grid container rowGap={0} rowSpacing={0} sx={{ padding: 1 }}>
            {/* Edit Toolbar with Search and Add Button */}
            <Grid item xs={12}>
                <EditToolbar submitFilter={submitFilter} handleAdd={handleAdd} />
            </Grid>
            <Grid item xs={12} sm={12} sx={{ marginTop: -8 }} alignItems="center">
                <Divider>
                    <Chip label="House list" size="small" />
                </Divider>
            </Grid>
            {/* TileGrid Component */}
            <Grid item xs={12} sx={{ marginTop: -12, paddingTop: 0, paddingBottom: 0 }}>
                <TileGrid
                    getIcon={(item) => <HomeIcon sx={{ fontSize: 40, color: item?.active ? theme.palette.primary.main : theme.palette.error.light }} />}
                    height={400}
                    tileData={houseContext.houses as IVHouses[]}
                    getTitle={(item) => `House #${item.number as unknown as string || ""}`}
                    getBody={tileBody}
                    handleEdit={handleEdit}
                    getStatus={findStatus}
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

            {addPopup && (<ShowForPermissionComponent component={true} permissions={[Codes.WM_EDIT_HOUSE]}>
                <WindowPopup width="70%" open={addPopup} setOpen={setAddPopup}>
                    <AddHouseForm
                        initialData={houseContext.editHouseContext}
                        setAddPopup={setAddPopup}
                    />
                </WindowPopup>
            </ShowForPermissionComponent>)}

        </Grid>
    );
}
