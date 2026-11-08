import { IResponsePayload, Payload, PostApi } from "../AuthWrapper";
import { IParkingSlots } from "../Payload";

export interface ParkingCount {
    id?: string;
    blockId: string;
    numberOfParking: number;
    dictParkingType: string;
    dictParkingTypeDisplayName: string;
}

export interface IParkingSlotsData {
    id?: string;
    parkingSlot?: string;
    parkingType?: string;
    parkingTypeDisplayName?: string;
    vehicleNumber?: string;
    ownerId?: string;
    ownerName?: string;
    occupiedBy?: string;
    occupiedUsername?: string;
    status?: string;
    statusDisplayName?: string;
    active: boolean;
}

async function GetBlockParking(payload: any): Promise<IResponsePayload<ParkingCount[]>> {
    return await PostApi("blocks/parking/all", Payload(payload))
}

async function AddBlockParking(payload: any): Promise<IResponsePayload<boolean>> {
    return await PostApi("blocks/parking/add", Payload(payload))
}

async function UpdateBlockParking(payload: any): Promise<IResponsePayload<boolean>> {
    return await PostApi("blocks/parking/update", Payload(payload))
}

async function DeleteBlockParking(payload: any): Promise<IResponsePayload<boolean>> {
    return await PostApi("blocks/parking/delete", Payload(payload))
}

async function GetHouseParking(payload: any): Promise<IResponsePayload<IParkingSlotsData[]>> {
    return await PostApi("house/parking/all", Payload(payload))
}

async function AddHouseParking(payload: any): Promise<IResponsePayload<boolean>> {
    return await PostApi("house/parking/add", Payload(payload))
}

async function UpdateHouseParking(payload: any): Promise<IResponsePayload<boolean>> {
    return await PostApi("house/parking/edit", Payload(payload))
}

async function DeleteHouseParking(payload: any): Promise<IResponsePayload<boolean>> {
    return await PostApi("house/parking/delete", Payload(payload))
}

export const ParkingActions = {
    GetBlockParking: GetBlockParking,
    AddBlockParking: AddBlockParking,
    UpdateBlockParking: UpdateBlockParking,
    DeleteBlockParking: DeleteBlockParking,
    GetHouseParking: GetHouseParking,
    AddHouseParking: AddHouseParking,
    UpdateHouseParking: UpdateHouseParking,
    DeleteHouseParking: DeleteHouseParking
}