import { EventNotificationData } from "../../components/Dashboard/EventNotificationForm";
import { IResponsePaginatedPayload, IResponsePayload, PaginatedPayload, Payload, PostApi } from "../AuthWrapper";


export interface INotifications {
    id: string,
    message: string,
    userId: string,
    isRead?: boolean,
    createdAt?: string
}

async function MarkReadNotifications(entity: any): Promise<IResponsePayload<boolean>> {
    return await PostApi("notifications/read", Payload(entity))
}

async function GetAllEventNotifications(limit: number, offset: number, entity: any): Promise<IResponsePaginatedPayload<EventNotificationData[]>> {
    return await PostApi("event/notifications/get/all", PaginatedPayload(limit, offset, true, entity))
}

async function AddEventNotifications(entity: any): Promise<IResponsePayload<boolean>> {
    return await PostApi("event/notifications/add", Payload(entity))
}

async function UpdateEventNotifications(entity: any): Promise<IResponsePayload<boolean>> {
    return await PostApi("event/notifications/update", Payload(entity))
}

async function RemoveEventNotifications(entity: any): Promise<IResponsePayload<boolean>> {
    return await PostApi("event/notifications/remove", Payload(entity))
}

export const NotificationsActions = {
    MarkReadNotifications,
    GetAllEventNotifications,
    AddEventNotifications,
    UpdateEventNotifications,
    RemoveEventNotifications
}