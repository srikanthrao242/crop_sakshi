import { IResponsePayload, PaginatedFilterPayload, Payload, PostApi } from "../AuthWrapper";
import { ICreateUserRequestByAdmin, IPermissionGroup, IUpdateUserRequest, IUser, IUserLoginReq } from "../Payload";
import { IVUser } from "../Schema";


async function RegisterAdminUser(entity: ICreateUserRequestByAdmin): Promise<IResponsePayload<IUser>> {
    return await PostApi("user/register/to/society", Payload(entity))
}

async function RegisterUser(entity: IUserLoginReq): Promise<IResponsePayload<Boolean>> {
    return await PostApi("user/login/add", Payload(entity))
}

async function UpdateUserProfile(entity: IUpdateUserRequest): Promise<IResponsePayload<Boolean>> {
    return await PostApi("user/update", Payload(entity))
}

export interface IUserFilter {
    firstName?: string;
    userName?: string;
    lastName?: string;
    genderName?: string;
    searchAll?: string;
    email?: string;
    dictPermissionGroupDisplayName?: string;
    societyId?: string;
    id?: string;
    ids?: string[]
}


async function GetUserListFilter(filter: IUserFilter, limit: number, offset: number, payload: object = {}): Promise<IResponsePayload<IVUser[]>> {
    return await PostApi("user/filter/all", PaginatedFilterPayload(limit, offset, filter || {}, payload || { activeOnly: true, searchAll: "" }))
}

export interface IPersonImageReq {
    personId: string,
    img?: string
}

export interface IPersonImageRes {
    img: string
}

async function UpdatePersonImage(payload: IPersonImageReq): Promise<IResponsePayload<IPersonImageRes>> {
    return await PostApi("person/image/update", Payload(payload))
}

async function GetPersonImage(payload: IPersonImageReq): Promise<IResponsePayload<IPersonImageRes>> {
    return await PostApi("person/image/get", Payload(payload))
}

async function GetUserPermission(payload: { userRoleId: string }): Promise<IResponsePayload<IPermissionGroup>> {
    return await PostApi("user/permission/get", Payload(payload))
}

async function UpdateUserPermission(payload: { userRoleId: string, personId: string, dictPermissionGroupId: string, active: boolean }): Promise<IResponsePayload<IPermissionGroup>> {
    return await PostApi("user/permission/update", Payload(payload))
}

async function AddPerson(payload: any): Promise<IResponsePayload<boolean>> {
    return await PostApi("person/create", Payload(payload))
}


export const UserActions = {
    RegisterAdminUser,
    RegisterUser,
    GetUserListFilter,
    UpdateUserProfile,
    GetPersonImage,
    UpdatePersonImage,
    GetUserPermission,
    UpdateUserPermission,
    AddPerson
}