import React, { useState, useEffect } from 'react';
import { Calendar as BigCalendar, momentLocalizer, Views as CalendarViews } from 'react-big-calendar';
import moment from 'moment';
import 'react-big-calendar/lib/css/react-big-calendar.css';
import { Box, useMediaQuery, useTheme } from '@mui/material';
import WindowPopup from '../Window/WindowPopup';
import { SchedulerActions } from '../../api/actions/SchedulerActions';
import { useAuth } from '../../context/AuthContext';
import AddSchedulerForm from './AddSchedulerForm';
import { Codes } from '../Utils/DictionaryCodes';
import ShowForPermissionComponent from '../Utils/ShowForPermissionComponent';
import { useScheduler } from '../../context/SchedulerContext';

const localizer = momentLocalizer(moment);

export interface CalendarEvent {
    id?: string;
    title: string;
    start: Date | null;
    end: Date | null;
    description: string;
    participants: string[];
    meetingTypeId?: string;
    recurrenceRule?: string;
    recurrenceStart?: Date | null;
    recurrenceEnd?: Date | null;
    createdBy?: string
}

const SMSCalendar: React.FC = () => {
    const [events, setEvents] = useState<CalendarEvent[]>([]);
    const [view, setView] = useState<"month" | "week" | "work_week" | "day" | "agenda">(CalendarViews.MONTH);
    const [showCreateEvent, setShowCreateEvent] = useState(false);
    const [newEvent, setNewEvent] = useState<CalendarEvent>();

    const theme = useTheme();
    const auth = useAuth()
    const scheduler = useScheduler()
    const isSmallScreen = useMediaQuery(theme.breakpoints.down('sm'));

    const fetchMeetingData = () => {
        if (auth?.authUser?.userRole.id) {
            const monthYear = { month: new Date().getMonth() + 1, year: new Date().getFullYear() };
            SchedulerActions.GetSchedulers({ userId: auth.authUser?.userRole.id, monthYear })
                .then(res => {
                    if (res && res.payload && res.payload.length > 0) {
                        const formattedEvents = res.payload.map(event => ({
                            ...event,
                            start: new Date(event.start || new Date()),
                            end: new Date(event.end || new Date()),
                        }));
                        setEvents(formattedEvents);
                    }
                });
        }
    };

    useEffect(() => {
        if (newEvent?.id) {
            scheduler.setEditSchedulerContext(newEvent)
        } else {
            scheduler.setEditSchedulerContext(undefined)
        }
    }, [newEvent])

    useEffect(() => {
        fetchMeetingData()
    }, [auth.authUser?.userRole.id]);

    const TypedBigCalendar = BigCalendar as any;

    return (
        <Box sx={{ height: '100%', width: '100%', padding: 2 }}>
            <TypedBigCalendar
                localizer={localizer}
                events={events}
                startAccessor="start"
                endAccessor="end"
                view={view}
                onView={setView}
                titleAccessor="title"
                onSelectEvent={(event: React.SetStateAction<CalendarEvent | undefined>) => {
                    setNewEvent(event)
                    setShowCreateEvent(true)
                }}
                enableAutoScroll={true}
                onSelectSlot={({ start, end }) => {
                    setShowCreateEvent(true);
                    setNewEvent({
                        title: '',
                        start: start,
                        end: end,
                        description: '',
                        participants: [],
                        recurrenceStart: start,
                        recurrenceEnd: end,
                    });
                }}
                onNavigate={(date, view, action) => {
                    if (date instanceof Date && auth?.authUser?.userRole.id) {
                        const monthYear = { month: date.getMonth() + 1, year: date.getFullYear() };
                        SchedulerActions.GetSchedulers({ userId: auth.authUser?.userRole.id, monthYear })
                            .then(res => {
                                if (res && res.payload && res.payload.length > 0) {
                                    const formattedEvents = res.payload.map(event => ({
                                        ...event,
                                        start: new Date(event.start || new Date()),
                                        end: new Date(event.end || new Date()),
                                    }));
                                    setEvents(formattedEvents);
                                }
                            });
                    }
                }}
                selectable
            />
            {showCreateEvent && (<ShowForPermissionComponent component={true} permissions={[Codes.WM_CREATE_SCHEDULER]}>
                <WindowPopup width={isSmallScreen ? '90%' : '70%'} open={showCreateEvent} setOpen={setShowCreateEvent}>
                    <AddSchedulerForm initialData={newEvent} setAddPopup={setShowCreateEvent}></AddSchedulerForm>
                </WindowPopup>
            </ShowForPermissionComponent>)}
        </Box>
    );
};

export default SMSCalendar;
