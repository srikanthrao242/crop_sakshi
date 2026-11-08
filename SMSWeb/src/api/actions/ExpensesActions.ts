import { IResponsePayload, PaginatedFilterPayload, Payload, PostApi } from "../AuthWrapper";
import { IVExpenses } from "../Schema";


export interface IGetExpensesFilter {
  description?: string,
  dictExpensesCategoryTypeCode?: string,
  dictExpensesCategoryTypeDescription?: string,
  dictExpensesCategoryTypeDisplayName?: string,
  dictExpensesTypeCode?: string,
  dictExpensesTypeDescription?: string,
  dictExpensesTypeDisplayName?: string,
  month?: number,
  year?: number
}

async function GetExpensesFilterList(limit: number, offset: number, filter: IGetExpensesFilter, payload: object = {}, active: boolean = true): Promise<IResponsePayload<IVExpenses[]>> {
  return await PostApi("expenses/filter/all", PaginatedFilterPayload(limit, offset, filter, payload, active))
}

async function AddExpenses(payload: any): Promise<IResponsePayload<IVExpenses[]>> {
  return await PostApi("expenses/add", Payload(payload))
}

async function UpdateExpenses(payload: any): Promise<IResponsePayload<IVExpenses[]>> {
  return await PostApi("expenses/update", Payload(payload))
}

export const ExpensesActions = {
  GetExpensesFilterList: GetExpensesFilterList,
  AddExpenses: AddExpenses,
  UpdateExpenses: UpdateExpenses
}