import { IResponsePayload, PaginatedFilterPayload, Payload, PostApi } from "../AuthWrapper";
import { IFloors } from "../Schema";


async function GetFloorsList(payload: object = {}): Promise<IResponsePayload<IFloors[]>> {
    return await PostApi("floor/get/all", Payload(payload))
}

export const FloorActions = {
    GetFloorsList: GetFloorsList
}