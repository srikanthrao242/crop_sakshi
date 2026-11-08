import * as React from 'react';
import { Button, Chip, Divider, Grid, Typography, useTheme } from '@mui/material';
import { MdShoppingCart } from 'react-icons/md';
import ShowForPermissionComponent from '../Utils/ShowForPermissionComponent';
import WindowPopup from '../Window/WindowPopup';
import { FormProvider, useForm } from 'react-hook-form';
import TileGrid, { TileOtherActions } from '../DataGrid/TileGrdComponent';
import GridForm, { GridInnerItemProp, GridTitleProp } from '../Form/GridForm';
import { Codes } from '../Utils/DictionaryCodes';
import { useSubscription } from '../../context/SubscriptionContext';
import AddSubscriptionForm from './AddSubscriptionForm';
import { SubscriptionsActions } from '../../api/actions/SubscriptonsActions';
import AssignSubscriptionForm from './AssignSubscriptionForm';
import AssignmentReturnedIcon from '@mui/icons-material/AssignmentReturned';
import { IFilterSubscription, ISubscriptions } from '../../api/Payload';
import MonthPager, { normalizeMonthYear } from '../Utils/MonthPager';

interface IEditorTool {
    filter: IFilterSubscription;
    setFilter: (filter: IFilterSubscription) => void;
}

function EditToolbar(props: IEditorTool) {
    const methods = useForm<any>({
        defaultValues: {
            description: props.filter.displayName || '',
            year: props.filter.year || new Date().getFullYear(),
            month: props.filter.month || new Date().getMonth() + 1,
        },
    });

    const subscriptionContext = useSubscription()
    const [addPopup, setAddPopup] = React.useState(false);

    React.useEffect(() => {
        methods.reset({
            description: props.filter.displayName || '',
            year: props.filter.year || new Date().getFullYear(),
            month: props.filter.month || new Date().getMonth() + 1,
        });
    }, [methods, props.filter]);

    const currentMonthYear = normalizeMonthYear(methods.watch('month'), methods.watch('year'));

    const formDataProp: any = [
        [
            {
                label: 'Description',
                name: 'description',
                type: 'text',
                registerName: `description`,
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
            displayName: data.description || undefined,
        };
        props.setFilter(payload)
    };

    const onAddNew = () => {
        subscriptionContext.setEditSubscriptionContext(undefined);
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
                    startIcon={<MdShoppingCart />}
                    onClick={methods.handleSubmit(onSubmit)}
                >
                    Filter
                </Button>
            </Grid>,
            <Grid item sx={{ marginTop: 1 }} xs={12} sm={1.5} key="addButton">
                <Button
                    variant="contained"
                    color="secondary"
                    startIcon={<MdShoppingCart />}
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

            {
                addPopup && <ShowForPermissionComponent component={true} permissions={[Codes.WM_EDIT_SUBSCRIPTIONS]}><WindowPopup width="70%" open={addPopup} setOpen={setAddPopup}>
                    <AddSubscriptionForm setAddPopup={setAddPopup} initialData={subscriptionContext.editSubscriptionContext} ></AddSubscriptionForm>
                </WindowPopup></ShowForPermissionComponent>
            }

        </>
    );
}

export default function SubscriptionList() {
    const [addPopup, setAddPopup] = React.useState(false)
    const [assignPopup, setAssignPopup] = React.useState(false)
    const limit = 100
    const [offset, setOffset] = React.useState(0)
    const [filter, setFilter] = React.useState<IFilterSubscription>({ month: new Date().getMonth() + 1, year: new Date().getFullYear() } as IFilterSubscription);
    const subscriptionContext = useSubscription()
    const theme = useTheme();
    const setSubscriptions = subscriptionContext.setSubscriptions;
    const applyFilter = React.useCallback((nextFilter: IFilterSubscription) => {
        setOffset(0);
        setFilter(nextFilter);
    }, []);

    const getData = React.useCallback(() => {
        SubscriptionsActions.GetSubscriptoinListFilter(filter, limit, offset).then(results => {
            if (results !== null && !("error" in results))
                if (results?.payload)
                    setSubscriptions(results.payload)
        });
    }, [filter, limit, offset, setSubscriptions]);

    React.useEffect(() => {
        getData()
    }, [getData])


    const tileBody = (item: ISubscriptions) => {
        return (
            <>
                <Typography variant="body2" sx={{ textAlign: 'center', marginY: 1 }}>
                    <strong>Amount:</strong> {item.amount}
                </Typography>
                <Typography variant="body2" sx={{ textAlign: 'center', marginY: 1 }}>
                    <strong>Validity </strong> {new Date().diff(item.validEnd || "", 'days')} days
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

    const actions = [
        {
            label: "Assign",
            getIcon: (item: ISubscriptions) => <AssignmentReturnedIcon />,
            onClick: (item: ISubscriptions) => {
                subscriptionContext.setEditSubscriptionContext(item)
                setAssignPopup(!assignPopup)
            },
            color: 'primary',
            sx: {}
        } as TileOtherActions<ISubscriptions>
    ]

    return (
        <>
            <Grid container alignContent={'top'}>
                {/* Edit Toolbar with Search and Add Button */}
                <Grid item xs={12}>
                    <EditToolbar filter={filter} setFilter={applyFilter} />
                </Grid>
                <Grid item xs={12} sm={12}>
                    <Divider>
                        <Chip label="Subscription List" size="medium" color="primary" />
                    </Divider>
                </Grid>
                {/* TileGrid Component */}
                <Grid item xs={12}>
                    <TileGrid
                        getIcon={(item) => (
                            <MdShoppingCart
                                style={{
                                    fontSize: 40,
                                    color: item ? theme.palette.primary.main : theme.palette.error.light,
                                }}
                            />
                        )}
                        height={700}
                        tileData={subscriptionContext.subscriptions.map((v) => ({ ...v, id: v.id || '' }))}
                        getTitle={(item) => `#${item.displayName || ''}`}
                        getBody={tileBody}
                        handleEdit={(v) => {
                            setAddPopup(!addPopup);
                            subscriptionContext.setEditSubscriptionContext(v);
                        }}
                        otherActions={actions}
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


            {
                addPopup && <ShowForPermissionComponent component={true} permissions={[Codes.WM_EDIT_SUBSCRIPTIONS]}><WindowPopup width="70%" open={addPopup} setOpen={setAddPopup}>
                    <AddSubscriptionForm setAddPopup={setAddPopup} initialData={subscriptionContext.editSubscriptionContext} ></AddSubscriptionForm>
                </WindowPopup></ShowForPermissionComponent>
            }


            {
                assignPopup && <ShowForPermissionComponent component={true} permissions={[Codes.WM_EDIT_SUBSCRIPTIONS]}> <WindowPopup width="70%" open={assignPopup} setOpen={setAssignPopup}>
                    <AssignSubscriptionForm setAssignPopup={setAssignPopup} initialData={subscriptionContext.editSubscriptionContext} ></AssignSubscriptionForm>
                </WindowPopup> </ShowForPermissionComponent>
            }

        </>
    );
}
