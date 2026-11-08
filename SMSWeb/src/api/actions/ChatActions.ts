import { IResponsePayload, PaginatedPayload, Payload, PostApi } from "../AuthWrapper";
import { IChatMessageGroup, IChatMessages, IFetchMessagesInGroup, ISendMessage } from "../Payload";


async function FetchMessagesInGroup(payload: IFetchMessagesInGroup, limit: number, offset: number): Promise<IResponsePayload<IChatMessages[]>> {
    return await PostApi("chat/get/messages", PaginatedPayload(limit, offset, true, payload))
}

async function SendMessage(payload: ISendMessage): Promise<IResponsePayload<boolean>> {
    return await PostApi("chat/send/message", Payload(payload))
}

async function GetGroups(payload: {}): Promise<IResponsePayload<IChatMessageGroup[]>> {
    return await PostApi("chat/groups/all", Payload(payload))
}


export const ChatActions = {
    FetchMessagesInGroup: FetchMessagesInGroup,
    SendMessage: SendMessage,
    GetGroups: GetGroups
}