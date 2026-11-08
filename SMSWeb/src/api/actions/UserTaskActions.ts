import { IResponsePayload, PaginatedFilterPayload, Payload, PostApi } from "../AuthWrapper";
import { IAssignUserTaskReq, IUpdateUserTaskAssignmentReq, IVUserTask } from "../Payload";
import { IUserTask } from "../Schema";

export interface IDateRange {
    from?: Date,
    to?: Date
}

export interface IUserTasksFilter {
    displayName?: string;
    description?: string;
    dateRange?: IDateRange;
}

export interface IGetAllTasksReq {
    blockId: string
}

export interface IAddUserTask {
    typeOfWork: string,
    displayName: string,
    description: string,
    dictWorkDuration: string,
    blockId?: string,
    active?: boolean
}

export interface IUpdateUserTask {
    id: string;
    typeOfWork: string,
    displayName: string,
    description: string,
    dictWorkDuration: string,
    blockId?: string,
    active?: boolean
}

async function GetAllTasks(filter: IUserTasksFilter, payload: IGetAllTasksReq, limit: number, offset: number): Promise<IResponsePayload<IVUserTask[]>> {
    return await PostApi("user/task/list", PaginatedFilterPayload(limit, offset, filter, payload, true))
}

async function AddTask(payload: IAddUserTask): Promise<IResponsePayload<boolean>> {
    return await PostApi("user/task/add", Payload(payload))
}

async function UpdateTask(payload: IUpdateUserTask): Promise<IResponsePayload<boolean>> {
    return await PostApi("user/task/update", Payload(payload))
}

async function DeleteTask(payload: { id: string }): Promise<IResponsePayload<boolean>> {
    return await PostApi("user/task/delete", Payload(payload))
}

async function AssignTask(payload: IAssignUserTaskReq): Promise<IResponsePayload<boolean>> {
    return await PostApi("user/task/assign", Payload(payload))
}

async function UpdateAssignTask(payload: IUpdateUserTaskAssignmentReq): Promise<IResponsePayload<boolean>> {
    return await PostApi("user/task/assign/update", Payload(payload))
}

async function UpdateUserTaskStatus(payload: { taskId: string, dictWorkApprovalStatus: string }): Promise<IResponsePayload<boolean>> {
    return await PostApi("user/task/tracking/update", Payload(payload))
}


export const UserTaskActions = {
    GetAllTasks,
    AddTask,
    UpdateTask,
    DeleteTask,
    AssignTask,
    UpdateAssignTask,
    UpdateUserTaskStatus
}