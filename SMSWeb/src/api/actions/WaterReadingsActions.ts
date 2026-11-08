import { IResponsePayload, PaginatedFilterPayload, Payload, PostApi } from "../AuthWrapper";
import { IAddWaterReadingsReq, IGetFilterWaterReadingsReq, IUpdateWaterReadingsReq, IWaterReadings, IWaterReadingSettings } from "../Payload";


async function GetWaterReadingsListFilter(filter: IGetFilterWaterReadingsReq, limit: number, offset: number, payload: object = {}): Promise<IResponsePayload<IWaterReadings[]>> {
    return await PostApi("water/readings/filter", PaginatedFilterPayload(limit, offset, filter || {}, payload))
}

async function GetWaterReadingsList(payload: { dateRange: { from: string, to: string }, houseId: string }): Promise<IResponsePayload<IWaterReadings[]>> {
    return await PostApi("water/readings/by/range", Payload(payload))
}

async function AddWaterReadingsData(payload: IAddWaterReadingsReq): Promise<IResponsePayload<string>> {
    return await PostApi("water/readings/add", Payload(payload))
}

async function UpdateWaterReadingsData(payload: IUpdateWaterReadingsReq): Promise<IResponsePayload<string>> {
    return await PostApi("water/readings/update", Payload(payload))
}

async function GetWaterReadingSettings(payload: object = {}): Promise<IResponsePayload<IWaterReadingSettings>> {
    return await PostApi("water/settings/get", Payload(payload))
}

async function AddWaterReadingSettings(payload: object = {}): Promise<IResponsePayload<boolean>> {
    return await PostApi("water/settings/add", Payload(payload))
}

async function UpdateWaterReadingSettings(payload: object = {}): Promise<IResponsePayload<boolean>> {
    return await PostApi("water/settings/update", Payload(payload))
}


export const WaterReadingsActions = {
    GetWaterReadingsListFilter: GetWaterReadingsListFilter,
    GetWaterReadingsList: GetWaterReadingsList,
    AddWaterReadingsData: AddWaterReadingsData,
    UpdateWaterReadingsData: UpdateWaterReadingsData,
    GetWaterReadingSettings: GetWaterReadingSettings,
    AddWaterReadingSettings: AddWaterReadingSettings,
    UpdateWaterReadingSettings: UpdateWaterReadingSettings
}