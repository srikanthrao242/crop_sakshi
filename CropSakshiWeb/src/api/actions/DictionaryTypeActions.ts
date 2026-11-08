import { IDictionaryType } from "../Schema";
import { IResponsePayload, PaginatedFilterPayload, PaginatedPayload, Payload, PostApi } from "../AuthWrapper";
import { url } from "../../config/Global";


async function GetEntityById(id: string): Promise<IResponsePayload<IDictionaryType>> {
    return await PostApi("dictionary/type/get", Payload({ id }))
}

async function DeleteEntityById(id: string): Promise<IResponsePayload<number>> {
    return await PostApi("dictionary/type/delete", Payload(id))
}

async function CreateEntity(entity: IDictionaryType): Promise<IResponsePayload<string>> {
    return await PostApi("dictionary/type/create", Payload(entity))
}

async function UpdateEntity(entity: IDictionaryType): Promise<IResponsePayload<IDictionaryType>> {
    return await PostApi("dictionary/type/update", Payload(entity))
}

async function GetEntityList(limit: number, offset: number): Promise<IResponsePayload<[IDictionaryType]>> {
    return await PostApi("dictionary/type/get/list", PaginatedPayload(limit, offset))
}

export interface IDictionaryTypeFilter {
    code?: string,
    description?: string
}

async function GetEntityListFilter(payload: IDictionaryTypeFilter, limit: number, offset: number): Promise<IResponsePayload<[IDictionaryType]>> {
    return await PostApi("dictionary/type/search", PaginatedPayload(limit, offset, true, payload))
}

export const DictionaryTypeActions = {
    GetEntityById,
    DeleteEntityById,
    CreateEntity,
    UpdateEntity,
    GetEntityList,
    GetEntityListFilter
}