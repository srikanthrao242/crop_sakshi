import React, { PropsWithChildren, useContext, useState } from 'react'
import { ISocietyData } from '../api/Payload'
import { ISocietyBankAccount } from '../api/Schema'



interface ISocietyContext {
    societies: ISocietyData[] | [],
    setSocieties: (societies: ISocietyData[] | []) => void,
    bankDetails: ISocietyBankAccount | undefined,
    setBankDetails: (s: ISocietyBankAccount | undefined) => void,
    editSocietyContext: ISocietyData | undefined,
    setEditSocietyContext: (user: ISocietyData | undefined) => void,
}

const defaultContext = {
    societies: [] as ISocietyData[],
    setSocieties: (societies: ISocietyData[] | []) => null,
    bankDetails: undefined,
    setBankDetails: (s: ISocietyBankAccount | undefined) => null,
    editSocietyContext: undefined,
    setEditSocietyContext: (user: ISocietyData | undefined) => null,
}


const SocietyContext = React.createContext<ISocietyContext>(defaultContext)

export function useSociety() {
    return useContext(SocietyContext)
}

export function SocietyProvider(props: PropsWithChildren) {
    const [editSocietyContext, setEditSocietyContext] = useState<ISocietyData>()
    const [bankDetails, setBankDetails] = useState<ISocietyBankAccount>()
    const [societies, setSocieties] = useState<ISocietyData[] | []>([])

    const value = {
        societies,
        setSocieties,
        bankDetails,
        setBankDetails,
        editSocietyContext,
        setEditSocietyContext,
    }

    return (
        <SocietyContext.Provider value={value}>
            {props.children}
        </SocietyContext.Provider>
    )

}
