import React, { PropsWithChildren, useContext, useState } from 'react'
import { IDictionary, IDictionaryType } from '../api/Schema'



interface IGroupContext {
    groups: IDictionaryType[] | [],
    setGroups: (groups: IDictionaryType[] | []) => void,
    dictioanries: IDictionary[] | [],
    setDictionaries: (dicts: IDictionary[] | []) => void,
    editGroupContext: IDictionaryType | undefined,
    setEditGroupContext: (user: IDictionaryType | undefined) => void,
    editDictionaryContext: IDictionary | undefined,
    setEditDictionaryContext: (user: IDictionary | undefined) => void,
}

const defaultContext = {
    groups: [] as IDictionaryType[],
    setGroups: (groups: IDictionaryType[] | []) => null,
    dictioanries: [] as IDictionary[],
    setDictionaries: (dicts: IDictionary[] | []) => null,
    editGroupContext: undefined,
    setEditGroupContext: (user: IDictionaryType | undefined) => null,
    editDictionaryContext: undefined,
    setEditDictionaryContext: (user: IDictionary | undefined) => null,
}


const GroupContext = React.createContext<IGroupContext>(defaultContext)

export function useGroup() {
    return useContext(GroupContext)
}

export function GroupProvider(props: PropsWithChildren) {
    const [editGroupContext, setEditGroupContext] = useState<IDictionaryType>()
    const [editDictionaryContext, setEditDictionaryContext] = useState<IDictionary>()
    const [groups, setGroups] = useState<IDictionaryType[] | []>([])
    const [dictioanries, setDictionaries] = useState<IDictionary[] | []>([])

    const value = {
        groups,
        setGroups,
        dictioanries,
        setDictionaries,
        editGroupContext,
        setEditGroupContext,
        editDictionaryContext,
        setEditDictionaryContext
    }

    return (
        <GroupContext.Provider value={value}>
            {props.children}
        </GroupContext.Provider>
    )

}
