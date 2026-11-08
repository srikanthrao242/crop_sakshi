import { IResponsePayload, Payload, PostApi } from "../AuthWrapper";
import { IBalanceResponse, IUserBalanceReq } from "../Payload";
import { IVHouse } from "../Schema";

export interface IHouseBalanceResponse {
    house: IVHouse,
    balance: IBalanceResponse
}

export interface IBlockBalanceReq {
    blockId: string,
    month: number,
    year: number
}

async function GetUserBalance(payload: IUserBalanceReq): Promise<IResponsePayload<IHouseBalanceResponse[]>> {
    return await PostApi("balance/user/get/all", Payload(payload))
}

async function GetBlockBalance(payload: IBlockBalanceReq): Promise<IResponsePayload<IBalanceResponse>> {
    return await PostApi("balance/block/get/all", Payload(payload))
}

async function GetSocietyBalance(payload: { month: number, year: number }): Promise<IResponsePayload<IBalanceResponse>> {
    return await PostApi("balance/society/get/all", Payload(payload))
}

async function GetHouseBalance(payload: { houseId: string, from: { month: number, year: number }, to: { month: number, year: number } }): Promise<IResponsePayload<any>> {
    return await PostApi("balance/house/get/by/range", Payload(payload))
}


export const BalanceActions = {
    GetUserBalance: GetUserBalance,
    GetBlockBalance: GetBlockBalance,
    GetSocietyBalance: GetSocietyBalance,
    GetHouseBalance: GetHouseBalance
}