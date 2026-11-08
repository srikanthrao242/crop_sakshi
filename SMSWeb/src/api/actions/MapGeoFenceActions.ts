import { IGeoFenceLayers } from "../../context/MapContext";
import { IResponsePayload, Payload, PostApi } from "../AuthWrapper";


async function GetEntityListJson(req: any): Promise<IResponsePayload<[IGeoFenceLayers]>> {
    return await PostApi("geo/get/all", Payload(req))
}

async function CreateEntity(entity: any): Promise<IResponsePayload<[IGeoFenceLayers]>> {
    return await PostApi("geo/add", Payload(entity))
}

async function UpdateEntity(entity: any): Promise<IResponsePayload<[IGeoFenceLayers]>> {
    return await PostApi("geo/update", Payload(entity))
}

export const MapGeoFenceActions = {
    GetEntityListJson,
    CreateEntity,
    UpdateEntity
}