import { IResponsePayload, Payload, PostApi } from "../AuthWrapper";
import { IAssignPermissionToPermissionGroup, IPermissionGroup, IRemovePermissionFromPermissionGroup } from "../Payload";


export interface IGetPermissions {
    code?: string,
    description?: string,
    displayName?: string
}

async function GetPermissions(payload: IGetPermissions): Promise<IResponsePayload<IPermissionGroup[]>> {
    return await PostApi("permissions/group/get", Payload(payload))
}

async function AddPermissions(payload: IAssignPermissionToPermissionGroup): Promise<IResponsePayload<boolean>> {
    return await PostApi("permissions/group/permission/add", Payload(payload))
}

async function RemovePermissions(payload: IRemovePermissionFromPermissionGroup): Promise<IResponsePayload<boolean>> {
    return await PostApi("permissions/group/permission/remove", Payload(payload))
}

export const PermissionsActions = {
    GetPermissions: GetPermissions,
    AddPermissions: AddPermissions,
    RemovePermissions: RemovePermissions
}