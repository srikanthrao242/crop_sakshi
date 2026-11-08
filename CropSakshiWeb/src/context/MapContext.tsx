import { LatLng } from 'leaflet'
import React, { PropsWithChildren, useContext, useState } from 'react'
import { AxiosError } from 'axios'
import { IResponseError, UnhandledAPIError } from '../error/ResponseError'
import { useErrorContext } from './ErrorContext'
import { MapGeoFenceActions } from '../api/actions/MapGeoFenceActions'

export interface ILatLng {
    type: string,
    coordinates: LatLng[]
}

export interface IGeoFenceLayers {
    id?: string,
    geo: ILatLng,
    active: boolean
}

export interface IMapContext {
    geoFences: IGeoFenceLayers[];
    getGeoFences: (active?: boolean, createdBy?: string, updatedBy?: string) => void,
}

const defaultContext = {
    geoFences: [] as IGeoFenceLayers[],
    getGeoFences: (active?: boolean, createdBy?: string, updatedBy?: string) => null,
}


const MapContext = React.createContext<IMapContext>(defaultContext)

export function useMapPanel() {
    return useContext(MapContext)
}

export function MapProvider(props: PropsWithChildren) {

    const [geoFences, setGeoFences] = useState([] as IGeoFenceLayers[]);

    const { handleError } = useErrorContext()

    const getGeoFences = async (active?: boolean, createdBy?: string, updatedBy?: string) => {
        let response = await MapGeoFenceActions.GetEntityListJson({ active, createdBy, updatedBy })
            .catch((error: AxiosError) => {
                let e = error?.response?.data as IResponseError
                handleError(e)
                return e
            })
            .catch((e: Error) => {
                handleError(UnhandledAPIError(e.message))
            })
        if (response !== undefined) {
            if ("error" in (response as any)) {
                handleError(response as IResponseError)
            } else {
                setGeoFences((response as any).payload ? (response as any).payload : [])
            }
        } else {
            handleError(UnhandledAPIError("Server did not respond."))
        }
    }



    const value = {
        geoFences: geoFences,
        getGeoFences: getGeoFences,
    }

    return (
        <MapContext.Provider value={value}>
            {props.children}
        </MapContext.Provider>
    )
}

