import React, { PropsWithChildren, useContext, useState } from 'react'
import { IWaterReadings } from '../api/Payload'



interface IWaterReadingsContext {
    waterReadings: IWaterReadings[] | [],
    setWaterReadings: (waterReadings: IWaterReadings[] | []) => void,
    editWaterReadingsContext: IWaterReadings | undefined,
    setEditWaterReadingsContext: (user: IWaterReadings | undefined) => void,
}

const defaultContext = {
    waterReadings: [] as IWaterReadings[],
    setWaterReadings: (waterReadings: IWaterReadings[] | []) => null,
    editWaterReadingsContext: undefined,
    setEditWaterReadingsContext: (user: IWaterReadings | undefined) => null,
}


const WaterReadingsContext = React.createContext<IWaterReadingsContext>(defaultContext)

export function useWaterReadings() {
    return useContext(WaterReadingsContext)
}

export function WaterReadingsProvider(props: PropsWithChildren) {
    const [editWaterReadingsContext, setEditWaterReadingsContext] = useState<IWaterReadings>()
    const [waterReadings, setWaterReadings] = useState<IWaterReadings[] | []>([])

    const value = {
        waterReadings,
        setWaterReadings,
        editWaterReadingsContext,
        setEditWaterReadingsContext,
    }

    return (
        <WaterReadingsContext.Provider value={value}>
            {props.children}
        </WaterReadingsContext.Provider>
    )

}
