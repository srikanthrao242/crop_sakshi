import { IResponsePayload, PaginatedFilterPayload, Payload, PostApi } from "../AuthWrapper";
import { IAddHouseReq, IHouse, IHouseSales, IHouseTenants, IUpdateHouseReq } from "../Payload";
import { IVHouse } from "../Schema";

export interface IHouseFilter {
    id?: string,
    name?: string,
    number?: number,
    blockId?: string,
    blockName?: string,
    occupiedByUser?: string,
    ownerUser?: string,
    floorNumber?: number
}


async function GetHousesList(filter: IHouseFilter, limit: number, offset: number, payload: object = {}): Promise<IResponsePayload<IHouse[]>> {
    return await PostApi("house/for/society/get/all", PaginatedFilterPayload(limit, offset, filter, payload, true))
}

async function AddHousesData(payload: IAddHouseReq): Promise<IResponsePayload<string>> {
    return await PostApi("house/to/society/add", Payload(payload))
}

async function UpdateHousesData(payload: IUpdateHouseReq): Promise<IResponsePayload<string>> {
    return await PostApi("house/to/society/update", Payload(payload))
}

async function UpdateHousesStatus(payload: { dictHouseStatusId: string, houseId: string }): Promise<IResponsePayload<boolean>> {
    return await PostApi("house/status/update", Payload(payload))
}

export interface IHouseTenantFilter {

}

async function GetHousesTenantsList(filter: IHouseTenantFilter, limit: number, offset: number, payload: object = {}): Promise<IResponsePayload<IHouseTenants[]>> {
    return await PostApi("house/tenant/get/all", PaginatedFilterPayload(limit, offset, filter, payload, true))
}

async function UpdateHouseTenantsData(payload: any): Promise<IResponsePayload<boolean>> {
    return await PostApi("house/tenant/update", Payload(payload))
}

export interface IHouseSaleFilter {

}

async function GetHousesSalesList(filter: IHouseSaleFilter, limit: number, offset: number, payload: object = {}): Promise<IResponsePayload<IHouseSales[]>> {
    return await PostApi("house/sales/get/all", PaginatedFilterPayload(limit, offset, filter, payload, true))
}

async function CreateHouseSalesData(payload: any): Promise<IResponsePayload<boolean>> {
    return await PostApi("house/sales/create", Payload(payload))
}

async function UpdateHouseSalesData(payload: any): Promise<IResponsePayload<boolean>> {
    return await PostApi("house/sales/update", Payload(payload))
}


export const HouseActions = {
    GetHousesList: GetHousesList,
    AddHousesData: AddHousesData,
    UpdateHousesData: UpdateHousesData,
    UpdateHousesStatus: UpdateHousesStatus,
    GetHousesTenantsList: GetHousesTenantsList,
    UpdateHouseTenantsData: UpdateHouseTenantsData,
    GetHousesSalesList: GetHousesSalesList,
    CreateHouseSalesData: CreateHouseSalesData,
    UpdateHouseSalesData: UpdateHouseSalesData
}