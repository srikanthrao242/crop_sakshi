import { IResponsePayload, PaginatedFilterPayload, Payload, PostApi } from "../AuthWrapper";
import { ITransaction } from "../Payload";


async function AddTransaction(payload: object = {}): Promise<IResponsePayload<ITransaction>> {
    return await PostApi("transaction/add", Payload(payload))
}

async function VerifyTransaction(payload: object = {}): Promise<IResponsePayload<Boolean>> {
    return await PostApi("transaction/verify", Payload(payload))
}

export interface IDateRange {
    start: Date;
    end: Date;
}

export interface ITransactionFilter {
    houseNumber?: number;
    id?: string;
    range?: IDateRange;
    status?: string;
    description?: string
}

async function GetTransactionListFilter(filter: ITransactionFilter, limit: number, offset: number): Promise<IResponsePayload<[ITransaction]>> {
    return await PostApi("transaction/get/all", PaginatedFilterPayload(limit, offset, filter, {}))
}

async function RefreshTransactions(payload: { payment_id: string }): Promise<IResponsePayload<Boolean>> {
    return await PostApi("transaction/refresh", Payload(payload))
}

export const TransactionActions = {
    AddTransaction: AddTransaction,
    VerifyTransaction: VerifyTransaction,
    GetTransactionListFilter: GetTransactionListFilter,
    RefreshTransactions: RefreshTransactions
}