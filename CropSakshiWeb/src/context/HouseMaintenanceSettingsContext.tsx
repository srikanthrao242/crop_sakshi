import React, { PropsWithChildren, useContext, useState } from 'react'
import { IHouseMaintenanceSettings } from '../api/Payload'



interface IHouseMaintenanceSettingsContext {
    waterReadings: IHouseMaintenanceSettings[] | [],
    setHouseMaintenanceSettings: (waterReadings: IHouseMaintenanceSettings[] | []) => void,
    editHouseMaintenanceSettingsContext: IHouseMaintenanceSettings | undefined,
    setEditHouseMaintenanceSettingsContext: (user: IHouseMaintenanceSettings | undefined) => void,
}

const defaultContext = {
    waterReadings: [] as IHouseMaintenanceSettings[],
    setHouseMaintenanceSettings: (waterReadings: IHouseMaintenanceSettings[] | []) => null,
    editHouseMaintenanceSettingsContext: undefined,
    setEditHouseMaintenanceSettingsContext: (user: IHouseMaintenanceSettings | undefined) => null,
}


const HouseMaintenanceSettingsContext = React.createContext<IHouseMaintenanceSettingsContext>(defaultContext)

export function useHouseMaintenanceSettings() {
    return useContext(HouseMaintenanceSettingsContext)
}

export function HouseMaintenanceSettingsProvider(props: PropsWithChildren) {
    const [editHouseMaintenanceSettingsContext, setEditHouseMaintenanceSettingsContext] = useState<IHouseMaintenanceSettings>()
    const [waterReadings, setHouseMaintenanceSettings] = useState<IHouseMaintenanceSettings[] | []>([])

    const value = {
        waterReadings,
        setHouseMaintenanceSettings,
        editHouseMaintenanceSettingsContext,
        setEditHouseMaintenanceSettingsContext,
    }

    return (
        <HouseMaintenanceSettingsContext.Provider value={value}>
            {props.children}
        </HouseMaintenanceSettingsContext.Provider>
    )

}
