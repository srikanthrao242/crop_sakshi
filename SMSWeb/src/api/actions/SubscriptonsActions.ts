import { IResponsePayload, PaginatedFilterPayload, Payload, PostApi } from "../AuthWrapper";
import { IAddSubscriptionReq, IFilterSubscription, IUpdateSocietyData, ISubscriptions } from "../Payload";


async function GetSubscriptoinListFilter(filter: IFilterSubscription, limit: number, offset: number, payload: object = {}): Promise<IResponsePayload<ISubscriptions[]>> {
    return await PostApi("subscriptions/get/filter", PaginatedFilterPayload(limit, offset, filter || {}, payload))
}

async function AddSubscriptionData(payload: IAddSubscriptionReq): Promise<IResponsePayload<string>> {
    return await PostApi("subscriptions/add", Payload(payload))
}

async function AddSubscriptionToHouse(payload: object): Promise<IResponsePayload<string>> {
    return await PostApi("subscriptions/house/add", Payload(payload))
}

async function AddSubscriptionToBlock(payload: object): Promise<IResponsePayload<string>> {
    return await PostApi("subscriptions/block/add", Payload(payload))
}

async function DeleteSubscriptionToHouse(payload: object): Promise<IResponsePayload<string>> {
    return await PostApi("subscriptions/house/delete", Payload(payload))
}

async function DeleteSubscriptionToBlock(payload: object): Promise<IResponsePayload<string>> {
    return await PostApi("subscriptions/block/delete", Payload(payload))
}

async function GetSubscriptionToHouse(payload: object): Promise<IResponsePayload<ISubscriptions>> {
    return await PostApi("subscriptions/house/get", Payload(payload))
}

async function GetSubscriptionToBlock(payload: object): Promise<IResponsePayload<ISubscriptions>> {
    return await PostApi("subscriptions/block/get", Payload(payload))
}

async function UpdateSubscriptionData(payload: IUpdateSocietyData): Promise<IResponsePayload<string>> {
    return await PostApi("subscriptions/update", Payload(payload))
}

export interface AddSubscriptionToAllBlocksReq {
    subscriptionId: string
}

async function AddSubscriptionToAllBlock(payload: AddSubscriptionToAllBlocksReq): Promise<IResponsePayload<string>> {
    return await PostApi("subscriptions/block/add/all", Payload(payload))
}

export interface AddSubscriptionToAllHousesInBlockReq {
    subscriptionId: string;
    blockId: string
}

async function AddSubscriptionToAllHousesInBlock(payload: AddSubscriptionToAllHousesInBlockReq): Promise<IResponsePayload<string>> {
    return await PostApi("subscriptions/block/add/all/houses", Payload(payload))
}

export interface AddSubscriptionToAllHousesReq {
    subscriptionId: string
}

async function AddSubscriptionToAllHousesInSociety(payload: AddSubscriptionToAllHousesReq): Promise<IResponsePayload<string>> {
    return await PostApi("subscriptions/add/all/houses", Payload(payload))
}


export const SubscriptionsActions = {
    GetSubscriptoinListFilter: GetSubscriptoinListFilter,
    AddSubscriptionData: AddSubscriptionData,
    AddSubscriptionToHouse: AddSubscriptionToHouse,
    AddSubscriptionToBlock: AddSubscriptionToBlock,
    DeleteSubscriptionToHouse: DeleteSubscriptionToHouse,
    DeleteSubscriptionToBlock: DeleteSubscriptionToBlock,
    GetSubscriptionToHouse: GetSubscriptionToHouse,
    GetSubscriptionToBlock: GetSubscriptionToBlock,
    UpdateSubscriptionData: UpdateSubscriptionData,
    AddSubscriptionToAllBlock: AddSubscriptionToAllBlock,
    AddSubscriptionToAllHousesInBlock: AddSubscriptionToAllHousesInBlock,
    AddSubscriptionToAllHousesInSociety: AddSubscriptionToAllHousesInSociety
}