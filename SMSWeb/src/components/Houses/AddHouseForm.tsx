import { FormProvider, useForm } from "react-hook-form";
import { IAddHouseReq, IBlocks, IHouse, IUpdateHouseReq, IUserRole } from "../../api/Payload";
import { useHouse } from "../../context/HouseContext";
import { HouseActions } from "../../api/actions/HouseActions";
import { IDictionary, IFloors, IVUser } from "../../api/Schema";
import { FormInputFieldProps } from "../Form/FormInputField";
import { Codes } from "../Utils/DictionaryCodes";
import GridForm, { GridInnerItemProp, GridTitleProp } from "../Form/GridForm";
import { Grid, Button, Box, Tab, Tabs, Paper, Table, TableBody, TableCell, TableHead, TableRow, TextField } from "@mui/material";
import { BlockActions } from "../../api/actions/BlockActions";
import DataDropdown, { DataDropdownProps } from "../DropDown/DataDropdown";
import { FloorActions } from "../../api/actions/FloorActions";
import { UserActions } from "../../api/actions/UserActions";
import React from "react";
import { ParkingActions, IParkingSlotsData } from "../../api/actions/ParkingActions";
import DictionaryDropdown from "../DropDown/DictionaryDropdown";
import { IconButton, Tooltip } from "@mui/material";
import EditIcon from "@mui/icons-material/Edit";
import DeleteIcon from "@mui/icons-material/Delete";
import { useAuth } from "../../context/AuthContext";

interface AddBlockFormProps {
    initialData?: IHouse;
    setAddPopup: React.Dispatch<React.SetStateAction<boolean>>
    isAdmin?: boolean
}

const AddHouseDataTab: React.FC<AddBlockFormProps> = ({ initialData, setAddPopup }) => {
    const methods = useForm<IHouse>({
        defaultValues: initialData,
    });

    const houseContext = useHouse();

    const getHouseListAndClose = () => {
        HouseActions.GetHousesList({}, 100, 0).then(results => {
            if (results !== null && !("error" in results))
                if (results?.payload)
                    houseContext.setHouses(results.payload)
            houseContext.setEditHouseContext(undefined)
            setAddPopup(false)
        })
    }

    const onSubmit = (formData: IHouse) => {
        if (houseContext.editHouseContext?.id) {
            HouseActions.UpdateHousesData({ ...formData, id: houseContext.editHouseContext.id } as IUpdateHouseReq).then(() => {
                getHouseListAndClose()
            })
        } else {
            HouseActions.AddHousesData(formData as IAddHouseReq).then(() => {
                getHouseListAndClose()
            })
        }
    }

    const handleDictionaryAreaChange = (value: IDictionary | null) => {
        methods.setValue('areaUnits', value?.id);
        return null
    };

    const handleDictionaryHouseGroupChange = (value: IDictionary | null) => {
        methods.setValue('houseGroup', value?.id);
        return null
    };

    const formDataProp: FormInputFieldProps<IHouse>[][] = [[
        {
            label: 'Name',
            name: 'name',
            value: initialData?.name,
            registerName: `name` as const,
            gridItem: { xs: 12, sm: 10 }
        },
        { label: 'Active', name: 'active', registerName: `active` as const, type: 'checkbox', value: initialData?.active, gridItem: { xs: 12, sm: 2 } },
        { label: 'House Number', name: 'number', registerName: `number` as const, type: 'number', value: initialData?.number, gridItem: { xs: 12, sm: 6 } },
        {
            label: 'House group',
            name: 'houseGroup',
            registerName: `houseGroup` as const,
            dictionaryDropdownProps: {
                onChange: (v) => handleDictionaryHouseGroupChange(v),
                valueId: initialData?.houseGroup,
                code: Codes.WM_HOUSE_GROUP_TYPES,
                label: 'House Group'
            },
            gridItem: { xs: 12, sm: 6 }
        },
        {
            label: 'Floor',
            name: 'floor',
            registerName: `floor` as const,
            dataDropdownProps: {
                onChange: (v: IFloors) => {
                    methods.setValue("floor", v.id);
                },
                valueId: initialData?.floor,
                getById: (valueId: string) => FloorActions.GetFloorsList({ blockId: initialData?.blockId, active: true }).then(res => res.payload),
                getByFilter: (obj, limit, offset) => FloorActions.GetFloorsList({ blockId: initialData?.blockId, active: true }).then(res => res.payload),
                label: 'Floor',
                labelColumn: "number",
                uniqueId: "id",
                filterKey: "number",
            } as DataDropdownProps<IFloors>,
            gridItem: { xs: 12, sm: 6 }
        },
        {
            label: 'Block',
            name: 'blockId',
            registerName: `blockId` as const,
            dataDropdownProps: {
                onChange: (v: IBlocks) => {
                    methods.setValue("blockId", v.id);
                },
                valueId: initialData?.blockId,
                getById: (valueId: string) => BlockActions.GetBlocksListFilter({}, 1000, 0, { id: valueId }).then(res => res.payload),
                getByFilter: (obj, limit, offset) => BlockActions.GetBlocksListFilter(obj, 1000, 0, {}).then(res => res.payload),
                label: 'Block',
                labelColumn: "name",
                uniqueId: "id",
                filterKey: "name",
            } as DataDropdownProps<IBlocks>,
            gridItem: { xs: 12, sm: 6 }
        },
        {
            label: 'Area',
            name: 'area',
            type: 'number',
            value: initialData?.area,
            registerName: `area` as const,
            gridItem: { xs: 12, sm: 6 }
        },
        {
            label: 'Area Units',
            name: 'areaUnits',
            registerName: `areaUnits` as const,
            dictionaryDropdownProps: {
                onChange: (v) => handleDictionaryAreaChange(v),
                valueId: initialData?.areaUnits,
                code: Codes.WM_AREA_UNITS,
                label: 'Area Units'
            },
            gridItem: { xs: 12, sm: 6 }
        },
        {
            label: 'Occupied By',
            name: 'occupiedBy',
            registerName: `occupiedBy` as const,
            dataDropdownProps: {
                onChange: (v: IVUser) => {
                    methods.setValue("occupiedBy", v.userRoleId);
                },
                valueId: initialData?.occupiedBy,
                getById: (valueId: string) => UserActions.GetUserListFilter({}, 1000, 0, { id: valueId }).then(res => res.payload),
                getByFilter: (obj, limit, offset) => UserActions.GetUserListFilter(obj, 1000, 0, {}).then(res => res.payload),
                label: 'Occupied By',
                labelColumn: "username",
                uniqueId: "userRoleId",
                filterKey: "username",
            } as DataDropdownProps<IUserRole>,
            gridItem: { xs: 12, sm: 6 }
        },
        {
            label: 'Owner',
            name: 'ownerId',
            registerName: `ownerId` as const,
            dataDropdownProps: {
                onChange: (v: IVUser) => {
                    methods.setValue("ownerId", v.userRoleId);
                },
                valueId: initialData?.ownerId,
                getById: (valueId: string) => UserActions.GetUserListFilter({}, 1000, 0, { id: valueId }).then(res => res.payload),
                getByFilter: (obj, limit, offset) => UserActions.GetUserListFilter(obj, 1000, 0, {}).then(res => res.payload),
                label: 'Owner',
                labelColumn: "username",
                uniqueId: "userRoleId",
                filterKey: "username",
            } as DataDropdownProps<IUserRole>,
            gridItem: { xs: 12, sm: 6 }
        },
    ]]

    const gridTitle: GridTitleProp = {
        title: '',
        xs: 12,
        sm: 12,
        variant: 'h6',
    };

    const gridInnerItem: GridInnerItemProp = {
        xs: 12,
        spacing: 2,
    };

    return <FormProvider {...methods}>
        <form onSubmit={methods.handleSubmit((data) => onSubmit(data))}>
            <GridForm
                items={formDataProp}
                xs={12}
                spacing={2}
                title={gridTitle}
                innerItem={gridInnerItem}
            />
            <Grid container justifyContent="flex-end" spacing={2}>
                <Grid item>
                    <Button
                        type="submit"
                        variant="contained"
                        sx={{ mt: 3, mb: 2 }}
                    >
                        {houseContext.editHouseContext?.id ? 'Update' : 'Create'}
                    </Button>
                </Grid>
                <Grid item>
                    <Button
                        type="submit"
                        onClick={(e) => {
                            houseContext.setEditHouseContext(undefined)
                            setAddPopup(false)
                        }}
                        style={{ backgroundColor: "red" }}
                        variant="contained"
                        sx={{ mt: 3, mb: 2 }}
                    >
                        Cancel
                    </Button>
                </Grid>
            </Grid>
        </form>
    </FormProvider >;
}

export const AddParkings: React.FC<AddBlockFormProps> = ({ initialData, setAddPopup, isAdmin = true }) => {
    const [parkingSlot, setParkingSlot] = React.useState<IParkingSlotsData[]>([]);
    const [editingIndex, setEditingIndex] = React.useState<number | null>(null); // Index of the row being edited
    const [newParking, setNewParking] = React.useState<Partial<IParkingSlotsData>>({ active: true });
    const auth = useAuth()

    const refreshData = () => {
        if (initialData?.id) {
            ParkingActions.GetHouseParking({ houseId: initialData.id }).then((res) => {
                if (res.payload) {
                    setParkingSlot(res.payload);
                }
            });
        }
    }
    React.useEffect(() => {
        refreshData()
    }, [initialData]);

    const handleAddOrUpdateParking = () => {
        if (!initialData && !newParking.parkingType) return;

        if (newParking.id) {
            const payload = {
                id: newParking.id,
                houseId: initialData?.id!,
                parkingSlot: newParking.parkingSlot!,
                parkingType: newParking.parkingType!,
                vehicleNumber: newParking.vehicleNumber!,
                occupiedBy: newParking.occupiedBy!,
                ownerId: isAdmin ? newParking.ownerId! : auth.authUser?.userRole.id!,
                status: newParking.status!,
                active: newParking.active!
            }
            ParkingActions.UpdateHouseParking(payload).then(res => {
                if (res.payload) {
                    refreshData()
                }
            })
        } else {
            const payload = {
                houseId: initialData?.id!,
                parkingSlot: newParking.parkingSlot!,
                parkingType: newParking.parkingType!,
                vehicleNumber: newParking.vehicleNumber!,
                occupiedBy: newParking.occupiedBy!,
                ownerId: isAdmin ? newParking.ownerId! : auth.authUser?.userRole.id!,
                status: newParking.status!
            }
            ParkingActions.AddHouseParking(payload).then(res => {
                if (res.payload) {
                    refreshData()
                }
            })
        }

        setNewParking({});
    };

    const handleEdit = (index: number) => {
        const parking = parkingSlot[index];
        setNewParking(parking);
        setEditingIndex(index);
    };

    return (
        <Grid container rowSpacing={2} columnSpacing={2}>
            {/* Dropdown for selecting parking type */}
            {isAdmin && <Grid item xs={12} sm={6}>
                <DictionaryDropdown
                    code={Codes.WM_PARKING_TYPES}
                    valueId={newParking.parkingType}
                    onlyRead={!isAdmin}
                    onChange={(dict) => {
                        setNewParking((prev) => ({
                            ...prev,
                            parkingType: dict.id,
                            dictParkingType: dict.id,
                            dictParkingTypeDisplayName: dict.displayName,
                        }));
                        return null;
                    }
                    } />
            </Grid>}
            {isAdmin && <Grid item xs={12} sm={6}>
                <TextField
                    fullWidth
                    label="Parking slot number"
                    value={newParking.parkingSlot}
                    disabled={!isAdmin}
                    onChange={(e) =>
                        setNewParking((prev) => ({
                            ...prev,
                            parkingSlot: e.target.value,
                        }))
                    }
                    InputLabelProps={{
                        shrink: true,
                    }}
                />
            </Grid>}
            {isAdmin && <Grid item xs={12} sm={6}>
                <TextField
                    fullWidth
                    label="Vehicle number"
                    disabled={!isAdmin}
                    value={newParking.vehicleNumber}
                    onChange={(e) =>
                        setNewParking((prev) => ({
                            ...prev,
                            vehicleNumber: e.target.value,
                        }))
                    }
                    InputLabelProps={{
                        shrink: true,
                    }}
                />
            </Grid>}
            {isAdmin && <Grid item xs={12} sm={6}>
                <DataDropdown
                    onChange={(v: IVUser) => {
                        setNewParking((prev) => ({
                            ...prev,
                            ownerId: v.userRoleId,
                        }))
                    }}
                    valueId={newParking?.ownerId}
                    getById={(valueId: string) => UserActions.GetUserListFilter({}, 1000, 0, { id: valueId }).then(res => res.payload || [])}
                    getByFilter={(obj, limit, offset) => UserActions.GetUserListFilter(obj, 1000, 0, {}).then(res => res.payload || [])}
                    label='Owner'
                    onlyRead={!isAdmin}
                    labelColumn="username"
                    uniqueId="userRoleId"
                    filterKey="username"

                ></DataDropdown>
            </Grid>}
            <Grid item xs={12} sm={6}>
                <DataDropdown
                    onChange={(v: IVUser) => {
                        setNewParking((prev) => ({
                            ...prev,
                            occupiedBy: v.userRoleId,
                        }))
                    }}
                    valueId={newParking?.occupiedBy}
                    getById={(valueId: string) => UserActions.GetUserListFilter({}, 1000, 0, { id: valueId }).then(res => res.payload || [])}
                    getByFilter={(obj, limit, offset) => UserActions.GetUserListFilter(obj, 1000, 0, {}).then(res => res.payload || [])}
                    label='Occupied user'
                    labelColumn="username"
                    uniqueId="userRoleId"
                    filterKey="username"

                ></DataDropdown>
            </Grid>
            {
                newParking.id && <Grid item xs={12} sm={6}>
                    <DictionaryDropdown
                        code={Codes.WM_PARKING_SLOT_STATUS}
                        valueId={newParking.status}
                        onChange={(dict) => {
                            setNewParking((prev) => ({
                                ...prev,
                                status: dict.id,
                                statusDisplayName: dict.displayName,
                            }));
                            return null;
                        }
                        } />
                </Grid>
            }
            {/* Buttons */}
            <Grid item xs={12} sm={isAdmin ? 4 : 12}>
                <Button type="button" onClick={handleAddOrUpdateParking} variant="contained">
                    {editingIndex !== null ? "Update" : "Add"}
                </Button>
            </Grid>
            {isAdmin && <><Grid item xs={12} sm={4}>
                <Button type="button" onClick={() => {
                    setNewParking({ active: true })
                    setEditingIndex(null)
                }} variant="contained">
                    {"Reset"}
                </Button>
            </Grid>
                <Grid item xs={12} sm={4}>
                    <Button
                        type="button"
                        onClick={() => setAddPopup(false)}
                        style={{ backgroundColor: "red" }}
                        variant="contained"
                    >
                        Cancel
                    </Button>
                </Grid></>}

            {/* Table to display parking slots */}
            <Grid item xs={12}>
                <Box
                    sx={{
                        overflowY: "auto", // Enable vertical scrolling
                        overflowX: "auto", // Enable horizontal scrolling
                        border: "1px solid #ccc", // Optional: Add a border for better visibility
                        borderRadius: "8px", // Optional: Rounded corners
                    }}
                >
                    <Table stickyHeader>
                        <TableHead>
                            <TableRow>
                                <TableCell>Parking Slot</TableCell>
                                <TableCell>Parking Type</TableCell>
                                <TableCell>Vehicle</TableCell>
                                <TableCell>Owner</TableCell>
                                <TableCell>Occupied By</TableCell>
                                <TableCell>Actions</TableCell>
                            </TableRow>
                        </TableHead>
                        <TableBody>
                            {parkingSlot.map((slot, index) => (
                                <TableRow key={index}>
                                    <TableCell>{slot.parkingSlot}</TableCell>
                                    <TableCell>{slot.parkingTypeDisplayName}</TableCell>
                                    <TableCell>{slot.vehicleNumber}</TableCell>
                                    <TableCell>{slot.ownerName}</TableCell>
                                    <TableCell>{slot.occupiedUsername}</TableCell>
                                    <TableCell>
                                        {/* Edit Icon */}
                                        <Tooltip title="Edit">
                                            <IconButton
                                                color="primary"
                                                onClick={() => handleEdit(index)}
                                            >
                                                <EditIcon />
                                            </IconButton>
                                        </Tooltip>

                                        {/* Delete Icon */}
                                        {isAdmin && <Tooltip title="Delete">
                                            <IconButton
                                                color="error"
                                                onClick={() =>
                                                    slot.id &&
                                                    ParkingActions.DeleteHouseParking({
                                                        id: slot.id,
                                                        parkingType: slot.parkingType!,
                                                    }).then((res) => {
                                                        if (res.payload) {
                                                            refreshData();
                                                        }
                                                    })
                                                }
                                            >
                                                <DeleteIcon />
                                            </IconButton>
                                        </Tooltip>}
                                    </TableCell>
                                </TableRow>
                            ))}
                        </TableBody>
                    </Table>
                </Box>
            </Grid>

        </Grid>
    );
};

interface TabPanelProps {
    children?: React.ReactNode;
    index: number;
    value: number;
}

function CustomTab(props: TabPanelProps) {
    const { children, value, index, ...other } = props;

    return (
        <div
            role="tabpanel"
            hidden={value !== index}
            id={`simple-tabpanel-${index}`}
            aria-labelledby={`simple-tab-${index}`}
            {...other}
        >
            {value === index && (
                <Box sx={{ p: 3 }}>
                    {children}
                </Box>
            )}
        </div>
    );
}

function a11yProps(index: number) {
    return {
        id: `simple-tab-${index}`,
        'aria-controls': `simple-tabpanel-${index}`,
    };
}

const AddHouseForm: React.FC<AddBlockFormProps> = ({ initialData, setAddPopup }) => {
    const [value, setValue] = React.useState(0);

    const handleChange = (event: React.SyntheticEvent, newValue: number) => {
        setValue(newValue);
    };

    return (
        <Box sx={{ width: '100%' }}>
            <Box sx={{ borderBottom: 1, borderColor: 'divider' }}>
                <Tabs
                    value={value}
                    onChange={handleChange}
                    aria-label="basic tabs example"
                    variant="scrollable"
                    scrollButtons="auto"
                    allowScrollButtonsMobile
                >
                    <Tab label="House Information" {...a11yProps(0)} />
                    <Tab label="Parking" {...a11yProps(1)} />
                </Tabs>
            </Box>
            <CustomTab value={value} index={0}>
                <AddHouseDataTab setAddPopup={setAddPopup} initialData={initialData} />
            </CustomTab>
            <CustomTab value={value} index={1}>
                <AddParkings setAddPopup={setAddPopup} initialData={initialData} />
            </CustomTab>
        </Box>
    );
}


export default AddHouseForm