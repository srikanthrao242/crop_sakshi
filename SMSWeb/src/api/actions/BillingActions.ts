import { IResponsePayload, Payload, PostApi } from "../AuthWrapper";
import { IBills } from "../Payload";

async function GenerateToAllHousesInSociety(payload: any): Promise<IResponsePayload<IBills[]>> {
    return await PostApi("billing/house/generate/all", Payload(payload))
}


async function GenerateToAllHousesInBlock(payload: any): Promise<IResponsePayload<IBills[]>> {
    return await PostApi("billing/block/generate/all", Payload(payload))
}



export const BillingActions = {
    GenerateToAllHousesInSociety: GenerateToAllHousesInSociety,
    GenerateToAllHousesInBlock: GenerateToAllHousesInBlock
}