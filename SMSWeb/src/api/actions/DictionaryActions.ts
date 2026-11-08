import { IDictionary, IDictionaryType } from "../Schema";
import { IResponsePayload, PaginatedFilterPayload, PaginatedPayload, Payload, PostApi } from "../AuthWrapper";


async function GetDictionaryById(id: string, active: boolean = true): Promise<IResponsePayload<IDictionary>> {
    return await PostApi("dictionary/get", Payload(id))
}

export interface IDictionaryFilter {
    code?: string,
    description?: string,
    dictionaryTypeCode?: string,
}

async function GetDictionaryListFilter(filter: IDictionaryFilter, limit: number, offset: number): Promise<IResponsePayload<[IDictionary]>> {
    return await PostApi("dictionary/search", PaginatedFilterPayload(limit, offset, filter, { allDict: false, active: true }))
}

export interface IDictionaryTypeSearchFilter {
    code?: string,
    description?: string,
    displayName?: string,
    active?: boolean
}

async function GetDictionaryTypeListFilter(payload: IDictionaryTypeSearchFilter, limit: number, offset: number, active: boolean): Promise<IResponsePayload<[IDictionaryType]>> {
    return await PostApi("dictionary/type/search", PaginatedPayload(limit, offset, active, payload))
}


async function AddDictionryToType(payload: IDictionary): Promise<IResponsePayload<boolean>> {
    return await PostApi("dictionary/create", Payload(payload))
}

async function UpdateDictionryToType(payload: IDictionary): Promise<IResponsePayload<boolean>> {
    return await PostApi("dictionary/update", Payload(payload))
}


export const DictionaryActions = {
    GetDictionaryById,
    GetDictionaryListFilter,
    GetDictionaryTypeListFilter,
    AddDictionryToType,
    UpdateDictionryToType
}