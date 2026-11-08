import { IResponsePayload, PaginatedFilterPayload, Payload, PostApi } from "../AuthWrapper";
import { IBlocks } from "../Payload";

export interface IBlocksFilter {
    title?: string,
    id?: string
}

async function GetBlocksListFilter(filter: IBlocksFilter, limit: number, offset: number, payload: object = {}): Promise<IResponsePayload<IBlocks[]>> {
    return await PostApi("blocks/all/filter", PaginatedFilterPayload(limit, offset, filter || {}, payload))
}

async function AddBlocksData(payload: IBlocks): Promise<IResponsePayload<string>> {
    return await PostApi("blocks/for/society/add", Payload(payload))
}

async function UpdateBlocksData(payload: IBlocks): Promise<IResponsePayload<string>> {
    return await PostApi("blocks/for/society/update", Payload(payload))
}


export const BlockActions = {
    GetBlocksListFilter: GetBlocksListFilter,
    AddBlocksData: AddBlocksData,
    UpdateBlocksData: UpdateBlocksData
}