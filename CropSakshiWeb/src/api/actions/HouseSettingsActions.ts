import { IResponsePayload, Payload, PostApi } from "../AuthWrapper"
import { IHouseMaintenanceSettings } from "../Payload"

async function GetHouseMaintenanceSettings(payload: object = {}): Promise<IResponsePayload<IHouseMaintenanceSettings>> {
    return await PostApi("house/settings/get", Payload(payload))
}

async function AddHouseMaintenanceSettings(payload: object = {}): Promise<IResponsePayload<boolean>> {
    return await PostApi("house/settings/add", Payload(payload))
}

async function UpdateHouseMaintenanceSettings(payload: object = {}): Promise<IResponsePayload<boolean>> {
    return await PostApi("house/settings/update", Payload(payload))
}


export const HouseMaintenanceSettingsActions = {
    GetHouseMaintenanceSettings: GetHouseMaintenanceSettings,
    AddHouseMaintenanceSettings: AddHouseMaintenanceSettings,
    UpdateHouseMaintenanceSettings: UpdateHouseMaintenanceSettings
}