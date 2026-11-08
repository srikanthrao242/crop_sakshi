import { IResponsePayload, PaginatedFilterPayload, Payload, PostApi } from "../AuthWrapper";
import { IAddSocietyBankDetailsReq, ISocietyData, IUpdateSocietyBankDetailsReq, IUpdateSocietyData } from "../Payload";
import { ISocietyBankAccount } from "../Schema";

export interface ISocietiesFilter {
    title?: string
    id?: string
}

async function GetSocietyListFilter(filter: ISocietiesFilter, limit: number, offset: number, payload: object = {}): Promise<IResponsePayload<ISocietyData[]>> {
    return await PostApi("society/get/all", PaginatedFilterPayload(limit, offset, filter || {}, payload))
}

async function AddSocietyData(payload: ISocietyData): Promise<IResponsePayload<string>> {
    return await PostApi("society/add", Payload(payload))
}

async function UpdateSocietyData(payload: IUpdateSocietyData): Promise<IResponsePayload<string>> {
    return await PostApi("society/update", Payload(payload))
}

interface ISocietiesBankFilter {
    id?: string,
    bankName?: string
}

async function GetSocietyBankListFilter(filter: ISocietiesBankFilter): Promise<IResponsePayload<ISocietyBankAccount[]>> {
    return await PostApi("society/bank/get", Payload(filter))
}

async function AddSocietyBankData(payload: IAddSocietyBankDetailsReq): Promise<IResponsePayload<string>> {
    return await PostApi("society/bank/add", Payload(payload))
}

async function UpdateSocietyBankData(payload: IUpdateSocietyBankDetailsReq): Promise<IResponsePayload<string>> {
    return await PostApi("society/bank/update", Payload(payload))
}


export const SocietyActions = {
    GetSocietyListFilter: GetSocietyListFilter,
    AddSocietyData: AddSocietyData,
    UpdateSocietyData: UpdateSocietyData,
    GetSocietyBankListFilter: GetSocietyBankListFilter,
    AddSocietyBankData: AddSocietyBankData,
    UpdateSocietyBankData: UpdateSocietyBankData
}