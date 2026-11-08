import React, { useEffect, useState } from "react";
import { FormProvider, useForm } from "react-hook-form";
import { Grid, Button, Chip, Divider, Tab, Tabs, Typography, Box } from "@mui/material";
import { DataDropdownProps } from "../DropDown/DataDropdown";
import GridForm, { GridInnerItemProp, GridTitleProp } from "../Form/GridForm";
import { FormInputFieldProps } from "../Form/FormInputField";
import { CalendarEvent } from "./MeetingCalendar";
import { UserActions } from "../../api/actions/UserActions";
import { IVUser } from "../../api/Schema";
import { RRule } from "rrule";
import moment from "moment";
import { SchedulerActions } from "../../api/actions/SchedulerActions";
import { MultiSelectDataDropdownProps } from "../DropDown/MultiSelectDropDown";
import { Codes } from "../Utils/DictionaryCodes";
import uuid from "react-uuid";
import EventNotificationForm from "./EventNotificationForm";
import ProposalsComponent from "../Proposals/ProposalsComponent";

interface SchedulerAddProp extends CalendarEvent {
    interval?: number;
    meetingTypeId?: string
}

export interface ICalendarEvent {
    id?: string;
    title: string;
    start: string | null;
    end: string | null;
    description: string;
    participants: string[];
    meetingTypeId?: string;
    recurrenceRule?: string; // Stores the full rrule string
    recurrenceStart?: string | null; // Recurrence start date
    recurrenceEnd?: string | null; // Recurrence end date
    createdBy?: string
}

interface AddSchedulerFormProps {
    initialData?: CalendarEvent;
    setAddPopup: React.Dispatch<React.SetStateAction<boolean>>;
}

const recurrenceData = [
    {
        "menuValue": "NONE",
        "menuName": "None"
    },
    {
        "menuValue": "DAILY",
        "menuName": "Daily"
    },
    {
        "menuValue": "WEEKLY",
        "menuName": "Weekly"
    },
    {
        "menuValue": "MONTHLY",
        "menuName": "Monthly"
    },
    {
        "menuValue": "YEARLY",
        "menuName": "Yearly"
    }
]

interface TabPanelProps {
    children?: React.ReactNode;
    dir?: string;
    index: number;
    value: number;
}

function TabPanel(props: TabPanelProps) {
    const { children, value, index, ...other } = props;

    return (
        <div
            role="tabpanel"
            hidden={value !== index}
            id={`full-width-tabpanel-${index}`}
            aria-labelledby={`full-width-tab-${index}`}
            {...other}
        >
            {value === index && (
                <Box sx={{ p: 3 }}>
                    <Typography>{children}</Typography>
                </Box>
            )}
        </div>
    );
}

function a11yProps(index: number) {
    return {
        id: `full-width-tab-${index}`,
        'aria-controls': `full-width-tabpanel-${index}`,
    };
}

const AddSchedulerForm: React.FC<AddSchedulerFormProps> = ({ initialData, setAddPopup }) => {
    const methods = useForm<SchedulerAddProp>({
        defaultValues: initialData,
    });

    const [tabIndex, setTabIndex] = React.useState(0);

    const [recurrenceFreq, setRecurrenceFreq] = useState<'DAILY' | 'WEEKLY' | 'MONTHLY' | 'YEARLY' | 'NONE'>('NONE');
    const [interval, setInterval] = useState<number>(1); // Interval for rrule (e.g., every 2nd week)
    const [recurrenceEnd, setRecurrenceEnd] = useState<Date | null>(null); // State for recurrence end date


    const handleCreateEvent = (newEvent: SchedulerAddProp) => {
        var event = [newEvent]
        if (newEvent) {
            let rule: RRule;
            if (recurrenceFreq !== 'NONE' && newEvent.start) {
                // Build the recurrence rule
                rule = new RRule({
                    freq: RRule[recurrenceFreq],
                    interval: interval,
                    dtstart: newEvent.start,
                    until: recurrenceEnd || null,
                });
                event = rule.all().map((date) => ({
                    ...newEvent,
                    start: date,
                    end: moment(date).add(moment(newEvent.end)!.diff(moment(newEvent.start!))).toDate(),
                    recurrenceRule: rule.toString(),
                    recurrenceStart: newEvent.start, // Include recurrence start
                    recurrenceEnd: recurrenceEnd, // Include recurrence end
                }))
            }
            if (event[0]) {
                const req = event[0]
                const payload = {
                    id: newEvent.id,
                    title: req.title,
                    start: req.start && new Date(req.start).toISOString().replaceAll('Z', ''),
                    end: req.end && new Date(req.end).toISOString().replaceAll('Z', ''),
                    description: req.description,
                    participants: req.participants,
                    meetingTypeId: req?.meetingTypeId,
                    recurrenceRule: req?.recurrenceRule, // Stores the full rrule string
                    recurrenceStart: req.recurrenceStart && new Date(req.recurrenceStart)?.toISOString().replaceAll('Z', ''), // Recurrence start date
                    recurrenceEnd: req.recurrenceEnd && new Date(req.recurrenceEnd)?.toISOString().replaceAll('Z', '')
                } as ICalendarEvent
                if (newEvent.id) {
                    SchedulerActions.UpdateScheduler(payload).then(res => {
                        setRecurrenceFreq('NONE');
                        setInterval(1);
                        setRecurrenceEnd(null);
                    })
                } else {
                    SchedulerActions.AddScheduler(payload).then(res => {
                        setRecurrenceFreq('NONE');
                        setInterval(1);
                        setRecurrenceEnd(null);
                    })
                }
            }
        }
    };

    const recurrenctById = async (s: any) => {
        return recurrenceData.filter(v => v.menuValue === s)
    }

    const formFieldsData: FormInputFieldProps<SchedulerAddProp>[] = [
        {
            label: 'Title',
            name: 'title',
            isRequired: true,
            value: initialData?.title,
            registerName: `title` as const,
            gridItem: { xs: 12, sm: 8 },
        },
        {
            label: 'Meeting Type',
            name: 'meetingTypeId',
            isRequired: true,
            registerName: `meetingTypeId` as const,
            dictionaryDropdownProps: {
                onChange: (v) => { methods.setValue("meetingTypeId", v.id); return null },
                valueId: initialData?.meetingTypeId,
                code: Codes.WM_MEETING_TYPE,
                label: 'Meeting Type',
            },
            gridItem: { xs: 12, sm: 4 },
        },
        {
            label: 'Description',
            name: 'description',
            isRequired: true,
            value: initialData?.description,
            registerName: `description` as const,
            gridItem: { xs: 12, sm: 12 },
        },
        {
            label: 'Start Date & Time',
            name: 'start',
            isRequired: true,
            value: initialData?.start,
            type: 'datetime-local',
            registerName: `start` as const,
            gridItem: { xs: 12, sm: 6 },
        },
        {
            label: 'End Date & Time',
            name: 'end',
            isRequired: true,
            value: initialData?.start,
            type: 'datetime-local',
            registerName: `end` as const,
            gridItem: { xs: 12, sm: 6 },
        },
        {
            label: 'Participants',
            name: 'participants',
            registerName: `participants` as const,
            multiSelectDataDropdownProps: {
                onChange: (v: IVUser[]) => {
                    methods.setValue("participants", v ? v.map(s => s.userRoleId || "").filter(s => s !== "") : [])
                },
                valueIds: initialData?.participants,
                getById: (valueIds: string[]) => UserActions.GetUserListFilter({}, 1000, 0, { ids: valueIds }).then(res => res.payload),
                getByFilter: (obj, limit, offset) => UserActions.GetUserListFilter(obj, 1000, 0, {}).then(res => res.payload),
                label: 'Participants',
                labelColumn: "username",
                uniqueId: "userRoleId",
                filterKey: "username",
            } as MultiSelectDataDropdownProps<IVUser>,
            gridItem: { xs: 12, sm: 12 }
        },
        {
            label: 'Recurrence',
            name: 'recurrenceRule',
            isRequired: false,
            value: initialData?.recurrenceRule,
            registerName: `recurrenceRule` as const,
            dataDropdownProps: {
                onChange: (v: any) => {
                    methods.setValue("recurrenceRule", v.menuValue);
                },
                valueId: initialData?.recurrenceRule,
                getById: recurrenctById,
                getByFilter: (obj, limit, offset) => (async () => (recurrenceData))(),
                label: 'Recurrence',
                labelColumn: "menuName",
                uniqueId: "menu",
                filterKey: "menuName",
            } as DataDropdownProps<any>,
            gridItem: { xs: 12, sm: 4 },
        },
        {
            label: 'Recurrence End At',
            name: 'recurrenceEnd',
            isRequired: true,
            value: initialData?.recurrenceEnd,
            type: 'datetime-local',
            registerName: `recurrenceEnd` as const,
            gridItem: { xs: 12, sm: 4 },
        },
        {
            label: 'Interval',
            name: 'interval',
            isRequired: true,
            type: 'number',
            value: interval,
            registerName: `interval` as const,
            gridItem: { xs: 12, sm: 4 },
        },
    ];

    useEffect(() => {
        if (initialData) {
            methods.reset(initialData); // Ensures the form is initialized correctly
        }
    }, [initialData]);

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

    const MeetingsForm = () => {
        return <FormProvider {...methods}>
            <form onSubmit={methods.handleSubmit(handleCreateEvent)}>
                <GridForm
                    items={[formFieldsData]}
                    xs={12}
                    spacing={2}
                    title={gridTitle}
                    innerItem={gridInnerItem}
                />
                <Grid container justifyContent="flex-end" spacing={2}>
                    <Grid item>
                        <Button type="submit" variant="contained" sx={{ mt: 3, mb: 2 }}>
                            {'Create'}
                        </Button>
                    </Grid>
                    <Grid item>
                        <Button
                            onClick={() => {
                                setAddPopup(false);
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
        </FormProvider>
    }

    const handleTabChange = (event: React.SyntheticEvent, newValue: number) => {
        setTabIndex(newValue);
    };

    const TabsNode = () => {
        return <Box
            sx={{ bgcolor: 'background.paper' }}
        >
            <Tabs
                variant="scrollable"
                value={tabIndex}
                scrollButtons={true}
                onChange={handleTabChange}
            >
                <Tab label="Schedule" {...a11yProps(0)} />
                <Tab label="Notifications" {...a11yProps(1)} />
                <Tab label="Proposals" {...a11yProps(2)} />
            </Tabs>
            <TabPanel value={tabIndex} index={0}>
                <MeetingsForm />
            </TabPanel>
            {initialData?.id && <><TabPanel value={tabIndex} index={1}>
                <EventNotificationForm meetingId={initialData.id} />
            </TabPanel>
                <TabPanel value={tabIndex} index={2}>
                    <ProposalsComponent meetingId={initialData.id} />
                </TabPanel></>}
        </Box>
    }

    return <TabsNode />;

};

export default AddSchedulerForm;
