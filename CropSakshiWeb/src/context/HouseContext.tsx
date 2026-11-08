import React, { PropsWithChildren, useContext, useState } from 'react'
import { IHouse, IHouseSales, IHouseTenants } from '../api/Payload'
import { IHouseFilter } from '../api/actions/HouseActions'



interface IHouseContext {
    houses: IHouse[] | [],
    setHouses: (houses: IHouse[] | []) => void,
    houseTenants: IHouseTenants[] | [],
    setHouseTenants: (tenants: IHouseTenants[] | []) => void,
    houseSales: IHouseSales[] | [],
    setHouseSales: (tenants: IHouseSales[] | []) => void,
    houseFilter: IHouseFilter,
    setHouseFilter: (filter: IHouseFilter) => void,
    editHouseContext: IHouse | undefined,
    setEditHouseContext: (user: IHouse | undefined) => void,
    editHouseTenantContext: IHouseTenants | undefined,
    setEditHouseTenantContext: (user: IHouseTenants | undefined) => void,
    editHouseSaleContext: IHouseSales | undefined,
    setEditHouseSaleContext: (user: IHouseSales | undefined) => void,
}

const defaultContext = {
    houses: [] as IHouse[],
    setHouses: (houses: IHouse[] | []) => null,
    houseTenants: [] as IHouseTenants[],
    setHouseTenants: (tenants: IHouseTenants[] | []) => null,
    houseSales: [] as IHouseSales[],
    setHouseSales: (tenants: IHouseSales[] | []) => null,
    houseFilter: {} as IHouseFilter,
    setHouseFilter: (filter: IHouseFilter) => null,
    editHouseContext: undefined,
    setEditHouseContext: (house: IHouse | undefined) => null,
    editHouseTenantContext: undefined,
    setEditHouseTenantContext: (house: IHouseTenants | undefined) => null,
    editHouseSaleContext: undefined,
    setEditHouseSaleContext: (user: IHouseSales | undefined) => null,
}


const HouseContext = React.createContext<IHouseContext>(defaultContext)

export function useHouse() {
    return useContext(HouseContext)
}

export function HouseProvider(props: PropsWithChildren) {
    const [editHouseContext, setEditHouseContext] = useState<IHouse>()
    const [houseFilter, setHouseFilter] = useState<IHouseFilter>({})
    const [houses, setHouses] = useState<IHouse[] | []>([])
    const [houseTenants, setHouseTenants] = useState<IHouseTenants[] | []>([])
    const [editHouseTenantContext, setEditHouseTenantContext] = useState<IHouseTenants>()
    const [houseSales, setHouseSales] = useState<IHouseSales[] | []>([])
    const [editHouseSaleContext, setEditHouseSaleContext] = useState<IHouseSales>()

    const value = {
        houses,
        setHouses,
        houseTenants,
        setHouseTenants,
        houseSales,
        setHouseSales,
        houseFilter,
        setHouseFilter,
        editHouseContext,
        setEditHouseContext,
        editHouseTenantContext,
        setEditHouseTenantContext,
        editHouseSaleContext,
        setEditHouseSaleContext
    }

    return (
        <HouseContext.Provider value={value}>
            {props.children}
        </HouseContext.Provider>
    )

}
