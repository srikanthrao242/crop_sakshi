import React from 'react';
import { IBlocks, IParkingSlots } from '../../api/Payload';
import { Codes } from '../Utils/DictionaryCodes';
import { IDictionary } from '../../api/Schema';
import GridForm, { GridTitleProp, GridInnerItemProp } from '../Form/GridForm';
import { FormInputFieldProps } from '../Form/FormInputField';
import { FormProvider, useForm } from 'react-hook-form';
import { Grid, Button, Box, Tabs, Tab, TextField, Paper, Table, TableBody, TableCell, TableHead, TableRow } from '@mui/material';
import { BlockActions } from '../../api/actions/BlockActions';
import { useBlock } from '../../context/BlockContext';
import DictionaryDropdown from '../DropDown/DictionaryDropdown';
import { ParkingActions, ParkingCount } from '../../api/actions/ParkingActions';

interface AddBlockFormProps {
    initialData?: IBlocks;
    setAddPopup: React.Dispatch<React.SetStateAction<boolean>>
}

const AddBlockFormTab: React.FC<AddBlockFormProps> = ({ initialData, setAddPopup }) => {

    const methods = useForm<IBlocks>({
        defaultValues: initialData,
    });

    const blockContext = useBlock();

    const getBlockListAndClose = () => {
        BlockActions.GetBlocksListFilter({}, 100, 0, {}).then(results => {
            if (results !== null && !("error" in results))
                if (results?.payload)
                    blockContext.setBlocks(results.payload)
            blockContext.setEditBlockContext(undefined)
            setAddPopup(false)
        })
    }

    const onSubmit = (formData: IBlocks) => {
        if (blockContext.editBlockContext?.id) {
            BlockActions.UpdateBlocksData({ ...formData, id: blockContext.editBlockContext.id }).then(() => {
                getBlockListAndClose()
            })
        } else {
            BlockActions.AddBlocksData(formData).then(() => {
                getBlockListAndClose()
            })
        }
    }

    const handleDictionaryAreaChange = (value: IDictionary | null) => {
        methods.setValue('areaUnits', value?.id);
        return null
    };

    const formDataProp: FormInputFieldProps<IBlocks>[][] = [[
        {
            label: 'Name',
            name: 'name',
            value: initialData?.name,
            registerName: `name` as const,
            gridItem: { xs: 12, sm: 10 }
        },
        { label: 'Active', name: 'active', registerName: `active` as const, type: 'checkbox', value: initialData?.active, gridItem: { xs: 12, sm: 2 } },
        { label: 'Number Of Houses', name: 'numberOfHouses', registerName: `numberOfHouses` as const, type: 'number', value: initialData?.numberOfHouses, gridItem: { xs: 12, sm: 6 } },
        { label: 'Number Of Floors', name: 'numberOfFloors', registerName: `numberOfFloors` as const, type: 'number', value: initialData?.numberOfFloors, gridItem: { xs: 12, sm: 6 } },
        { label: 'Area', name: 'area', registerName: `area` as const, type: 'number', value: initialData?.area, gridItem: { xs: 12, sm: 6 } },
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
        }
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
                        {blockContext.editBlockContext?.id ? 'Update' : 'Create'}
                    </Button>
                </Grid>
                <Grid item>
                    <Button
                        type="submit"
                        onClick={(e) => {
                            blockContext.setEditBlockContext(undefined)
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
};

const AddParkings: React.FC<AddBlockFormProps> = ({ initialData, setAddPopup }) => {
    const [parkingSlot, setParkingSlot] = React.useState<ParkingCount[]>([]);
    const [editingIndex, setEditingIndex] = React.useState<number | null>(null); // Index of the row being edited
    const [newParking, setNewParking] = React.useState<Partial<ParkingCount>>({
        dictParkingType: "",
        dictParkingTypeDisplayName: "",
        numberOfParking: 0,
    });

    const refreshData = () => {
        if (initialData?.id) {
            ParkingActions.GetBlockParking({ blockId: initialData.id }).then((res) => {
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
        if (!initialData && !newParking.dictParkingType || !newParking.numberOfParking) return;

        if (newParking.id) {
            const payload = {
                id: newParking.id,
                numberOfParking: newParking.numberOfParking!,
                dictParkingType: newParking.dictParkingType!
            }
            ParkingActions.UpdateBlockParking(payload).then(res => {
                if (res.payload) {
                    refreshData()
                }
            })
        } else {
            const payload = {
                blockId: initialData?.id!,
                numberOfParking: newParking.numberOfParking!,
                dictParkingType: newParking.dictParkingType!
            }
            ParkingActions.AddBlockParking(payload).then(res => {
                if (res.payload) {
                    refreshData()
                }
            })
        }

        setNewParking({ dictParkingType: "", dictParkingTypeDisplayName: "", numberOfParking: 0 });
    };

    const handleEdit = (index: number) => {
        const parking = parkingSlot[index];
        setNewParking(parking);
        setEditingIndex(index);
    };

    return (
        <Grid container rowSpacing={2} columnSpacing={2}>
            {/* Dropdown for selecting parking type */}
            <Grid item xs={12} sm={8}>
                <DictionaryDropdown
                    code={Codes.WM_PARKING_TYPES}
                    valueId={newParking.dictParkingType}
                    onChange={(dict) => {
                        setNewParking((prev) => ({
                            ...prev,
                            dictParkingType: dict.id,
                            dictParkingTypeDisplayName: dict.displayName,
                        }));
                        return null;
                    }
                    } />
            </Grid>

            {/* Input for parking count */}
            <Grid item xs={12} sm={4}>
                <TextField
                    fullWidth
                    label="Count"
                    type="number"
                    value={newParking.numberOfParking}
                    onChange={(e) =>
                        setNewParking((prev) => ({
                            ...prev,
                            numberOfParking: parseInt(e.target.value, 10) || 0,
                        }))
                    }
                    InputLabelProps={{
                        shrink: true,
                    }}
                />
            </Grid>

            {/* Buttons */}
            <Grid item xs={12} sm={2}>
                <Button type="button" onClick={handleAddOrUpdateParking} variant="contained">
                    {editingIndex !== null ? "Update" : "Add"}
                </Button>
            </Grid>
            <Grid item xs={12} sm={2}>
                <Button
                    type="button"
                    onClick={() => setAddPopup(false)}
                    style={{ backgroundColor: "red" }}
                    variant="contained"
                >
                    Cancel
                </Button>
            </Grid>

            {/* Table to display parking slots */}
            <Grid item xs={12}>
                <Paper>
                    <Table>
                        <TableHead>
                            <TableRow>
                                <TableCell>Parking Type</TableCell>
                                <TableCell>Count</TableCell>
                                <TableCell>Actions</TableCell>
                            </TableRow>
                        </TableHead>
                        <TableBody>
                            {parkingSlot.map((slot, index) => (
                                <TableRow key={index}>
                                    <TableCell>{slot.dictParkingTypeDisplayName}</TableCell>
                                    <TableCell>{slot.numberOfParking}</TableCell>
                                    <TableCell>
                                        <Button
                                            variant="outlined"
                                            color="primary"
                                            onClick={() => handleEdit(index)}
                                            style={{ marginRight: "8px" }}
                                        >
                                            Edit
                                        </Button>
                                        <Button
                                            variant="outlined"
                                            color="error"
                                            onClick={() =>
                                                slot.id && ParkingActions.DeleteBlockParking({ id: slot.id, dictParkingType: slot.dictParkingType! }).then(res => {
                                                    if (res.payload) {
                                                        refreshData()
                                                    }
                                                })
                                            }
                                        >
                                            Remove
                                        </Button>
                                    </TableCell>
                                </TableRow>
                            ))}
                        </TableBody>
                    </Table>
                </Paper>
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

const AddBlockForm: React.FC<AddBlockFormProps> = ({ initialData, setAddPopup }) => {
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
                    <Tab label="Block Information" {...a11yProps(0)} />
                    <Tab label="Parking" {...a11yProps(1)} />
                </Tabs>
            </Box>
            <CustomTab value={value} index={0}>
                <AddBlockFormTab setAddPopup={setAddPopup} initialData={initialData} />
            </CustomTab>
            <CustomTab value={value} index={1}>
                <AddParkings setAddPopup={setAddPopup} initialData={initialData} />
            </CustomTab>
        </Box>
    );
}

export default AddBlockForm;