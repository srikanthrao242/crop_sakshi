import { ICalendarEvent } from "../../components/Dashboard/AddSchedulerForm";
import { CalendarEvent } from "../../components/Dashboard/MeetingCalendar";
import { IResponsePayload, Payload, PostApi } from "../AuthWrapper";

async function GetSchedulers(payload: { userId: string, monthYear: { month: number, year: number } }): Promise<IResponsePayload<CalendarEvent[]>> {
    return await PostApi("scheduler/get/all", Payload(payload))
}

async function AddScheduler(payload: ICalendarEvent): Promise<IResponsePayload<boolean>> {
    return await PostApi("scheduler/add", Payload(payload))
}

async function UpdateScheduler(payload: ICalendarEvent): Promise<IResponsePayload<boolean>> {
    return await PostApi("scheduler/update", Payload(payload))
}

export const SchedulerActions = {
    GetSchedulers: GetSchedulers,
    AddScheduler: AddScheduler,
    UpdateScheduler: UpdateScheduler
}