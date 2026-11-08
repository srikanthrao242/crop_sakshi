import * as React from 'react';
import { Button, Chip, Divider, Grid, Typography, useTheme } from '@mui/material';
import ShowForPermissionComponent from '../Utils/ShowForPermissionComponent';
import WindowPopup from '../Window/WindowPopup';
import { FormProvider, useForm } from 'react-hook-form';
import TileGrid from '../DataGrid/TileGrdComponent';
import GridForm, { GridInnerItemProp, GridTitleProp } from '../Form/GridForm';
import { Codes } from '../Utils/DictionaryCodes';
import { IGetFilterWaterReadingsReq, IWaterReadings } from '../../api/Payload';
import { useWaterReadings } from '../../context/WaterReadingsContext';
import { WaterReadingsActions } from '../../api/actions/WaterReadingsActions';
import AddWaterReadingsForm from './AddWaterReadingsForm';
import { IoWaterSharp } from 'react-icons/io5';
import MonthPager, { normalizeMonthYear } from '../Utils/MonthPager';

interface IEditorTool {
    filter: IGetFilterWaterReadingsReq;
    setFilter: (filter: IGetFilterWaterReadingsReq) => void;
}

function EditToolbar(props: IEditorTool) {
    const methods = useForm<any>({
        defaultValues: {
            houseNumber: props.filter.houseNumber || '',
            year: props.filter.year || new Date().getFullYear(),
            month: props.filter.month || new Date().getMonth() + 1,
        },
    });

    const waterReadingsContext = useWaterReadings()
    const [addPopup, setAddPopup] = React.useState(false);

    React.useEffect(() => {
        methods.reset({
            houseNumber: props.filter.houseNumber || '',
            year: props.filter.year || new Date().getFullYear(),
            month: props.filter.month || new Date().getMonth() + 1,
        });
    }, [methods, props.filter]);

    const currentMonthYear = normalizeMonthYear(methods.watch('month'), methods.watch('year'));

    const formDataProp: any = [
        [
            {
                label: 'House Number',
                name: 'houseNumber',
                type: 'text',
                registerName: `houseNumber`,
                gridItem: { xs: 12, sm: 3 },
            },
            {
                label: 'Year',
                name: 'year',
                type: 'year',
                value: methods.getValues()?.year || new Date().getFullYear(),
                registerName: `year`,
                gridItem: { xs: 12, sm: 3 },
            },
            {
                label: 'Month',
                name: 'month',
                type: 'month',
                value: methods.getValues()?.month || new Date().getMonth() + 1,
                registerName: `month`,
                gridItem: { xs: 12, sm: 3 },
            },
        ],
    ];

    const gridTitle: GridTitleProp = {
        title: '',
        xs: 12,
        sm: 12,
        variant: 'h6',
        sx: { color: 'primary.main', fontWeight: 'bold', textAlign: 'center', my: 2 },
    };

    const onSubmit = (data: any) => {
        const payload: any = {
            month: Number(data.month),
            year: Number(data.year),
            houseNumber: data.houseNumber || undefined,
        };
        props.setFilter(payload)
    };

    const onAddNew = () => {
        waterReadingsContext.setEditWaterReadingsContext(undefined);
        setAddPopup(!addPopup);
    };

    const gridInnerItem: GridInnerItemProp = {
        xs: 12,
        spacing: 1,
        otherItems: [
            <Grid item sx={{ marginTop: 1 }} xs={12} sm={3} key="monthPager">
                <MonthPager
                    value={currentMonthYear}
                    onChange={(next) => {
                        methods.setValue('month', next.month);
                        methods.setValue('year', next.year);
                        onSubmit({ ...methods.getValues(), ...next });
                    }}
                />
            </Grid>,
            <Grid item sx={{ marginTop: 1 }} xs={12} sm={1.5} key="filterButton">
                <Button
                    variant="contained"
                    color="primary"
                    startIcon={<IoWaterSharp />}
                    onClick={methods.handleSubmit(onSubmit)}
                >
                    Filter
                </Button>
            </Grid>,
            <Grid item sx={{ marginTop: 1 }} xs={12} sm={1.5} key="addButton">
                <Button
                    variant="contained"
                    color="secondary"
                    startIcon={<IoWaterSharp />}
                    onClick={onAddNew}
                >
                    Add New
                </Button>
            </Grid>
        ],
    };

    return (
        <>
            <FormProvider {...methods}>
                <form style={{ padding: '10px 20px' }}>
                    <GridForm items={formDataProp} xs={12} spacing={2} title={gridTitle} innerItem={gridInnerItem} />
                </form>
            </FormProvider>
            <ShowForPermissionComponent permissions={[Codes.WM_EDIT_WATER_SETTINGS]}>
                {
                    addPopup && <WindowPopup width="70%" open={addPopup} setOpen={setAddPopup}>
                        <AddWaterReadingsForm setAddPopup={setAddPopup} initialData={waterReadingsContext.editWaterReadingsContext}></AddWaterReadingsForm>
                    </WindowPopup>
                }
            </ShowForPermissionComponent>
        </>
    );
}

export default function WaterReadingsListPage() {
    const [addPopup, setAddPopup] = React.useState(false);
    const limit = 100;
    const [offset, setOffset] = React.useState(0);
    const [filter, setFilter] = React.useState<IGetFilterWaterReadingsReq>({ month: new Date().getMonth() + 1, year: new Date().getFullYear() });
    const waterReadingsContext = useWaterReadings()
    const theme = useTheme();
    const setWaterReadings = waterReadingsContext.setWaterReadings;
    const applyFilter = React.useCallback((nextFilter: IGetFilterWaterReadingsReq) => {
        setOffset(0);
        setFilter(nextFilter);
    }, []);

    const getData = React.useCallback(() => {
        WaterReadingsActions.GetWaterReadingsListFilter(filter, limit, offset, {}).then((results) => {
            if (results !== null && !('error' in results) && results.payload) {
                setWaterReadings(results.payload)
            }
        });
    }, [filter, limit, offset, setWaterReadings]);

    React.useEffect(() => {
        getData();
    }, [getData]);

    const tileBody = (item: IWaterReadings) => {
        return (
            <>
                <Typography variant="body2" sx={{ textAlign: 'center', marginY: 1 }}>
                    <strong>Previous:</strong> {item.previousReading}
                </Typography>
                <Typography variant="body2" sx={{ textAlign: 'center', marginY: 1 }}>
                    <strong>Current Reading:</strong> {item.reading}
                </Typography>
                <Typography variant="body2" sx={{ textAlign: 'center', marginY: 1 }}>
                    <strong>Consumption:</strong> {item.consumption}
                </Typography>
                <Typography variant="body2" sx={{ textAlign: 'center', marginY: 1 }}>
                    <strong>Water Bill:</strong> {item.waterBill}
                </Typography>
                <Typography variant="body2" sx={{ textAlign: 'center', marginY: 1 }}>
                    <strong>Cost Per ML:</strong> {item.globalCostPerMl}
                </Typography>
            </>
        );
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
                <Grid item xs={12}>
                    <EditToolbar filter={filter} setFilter={applyFilter} />
                </Grid>
                <Grid item xs={12} sm={12}>
                    <Divider>
                        <Chip label="Water Readings" size="medium" color="primary" />
                    </Divider>
                </Grid>
                {/* TileGrid Component */}
                <Grid item xs={12}>
                    <TileGrid
                        getIcon={(item) => (
                            <IoWaterSharp
                                style={{
                                    fontSize: 40,
                                    color: item ? theme.palette.primary.main : theme.palette.error.light,
                                }}
                            />
                        )}
                        height={750}
                        tileData={waterReadingsContext.waterReadings.map((v) => ({ ...v, id: v.id || '' }))}
                        getTitle={(item) => `#${item.houseNumber || ''}`}
                        getBody={tileBody}
                        handleEdit={(v) => {
                            setAddPopup(!addPopup);
                            waterReadingsContext.setEditWaterReadingsContext(v);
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
                            Previous Page
                        </Button>
                    </Grid>
                    <Grid item sx={{ margin: 0 }}>
                        <Button
                            variant="outlined"
                            onClick={() => handlePagination('next')}
                        >
                            Next Page
                        </Button>
                    </Grid>
                </Grid>
            </Grid>

            <ShowForPermissionComponent permissions={[Codes.WM_EDIT_WATER_SETTINGS]}>
                {
                    addPopup && <WindowPopup width="70%" open={addPopup} setOpen={setAddPopup}>
                        <AddWaterReadingsForm setAddPopup={setAddPopup} initialData={waterReadingsContext.editWaterReadingsContext}></AddWaterReadingsForm>
                    </WindowPopup>
                }
            </ShowForPermissionComponent>
        </>
    );
}
