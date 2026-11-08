import React, { PropsWithChildren, useContext, useState } from 'react'
import { IVUser } from '../api/Schema';
import { IContactEmailData, IContactPhoneData, IContactsAddressData, IPermissionGroup } from '../api/Payload';



interface IUserContext {
    users: IVUser[] | [],
    setUsers: (user: IVUser[] | []) => void,
    permission: IPermissionGroup | undefined,
    setPermission: (user: IPermissionGroup | undefined) => void,
    addresses: IContactsAddressData[] | [],
    setAddresses: (addresses: IContactsAddressData[] | []) => void,
    emails: IContactEmailData[] | [],
    setEmails: (emails: IContactEmailData[] | []) => void,
    phones: IContactPhoneData[] | [],
    setPhones: (phones: IContactPhoneData[] | []) => void,
    editUserContext: IVUser | undefined,
    setEditUserContext: (user: IVUser | undefined) => void,
}

const defaultContext = {
    users: [] as IVUser[],
    setUsers: (users: IVUser[] | []) => null,
    permission: undefined,
    setPermission: (user: IPermissionGroup | undefined) => null,
    addresses: [] as IContactsAddressData[] | [],
    setAddresses: (addresses: IContactsAddressData[] | []) => null,
    emails: [] as IContactEmailData[] | [],
    setEmails: (addresses: IContactEmailData[] | []) => null,
    phones: [] as IContactPhoneData[] | [],
    setPhones: (phones: IContactPhoneData[] | []) => null,
    editUserContext: undefined,
    setEditUserContext: (user: IVUser | undefined) => null,
}


const UserContext = React.createContext<IUserContext>(defaultContext)

export function useUser() {
    return useContext(UserContext)
}

export function UserProvider(props: PropsWithChildren) {
    const [editUserContext, setEditUserContext] = useState<IVUser>()
    const [permission, setPermission] = useState<IPermissionGroup>()
    const [users, setUsers] = useState<IVUser[] | []>([])
    const [addresses, setAddresses] = useState<IContactsAddressData[] | []>([])
    const [emails, setEmails] = useState<IContactEmailData[] | []>([])
    const [phones, setPhones] = useState<IContactPhoneData[] | []>([])

    const value = {
        users,
        setUsers,
        permission,
        setPermission,
        addresses,
        setAddresses,
        emails,
        setEmails,
        phones,
        setPhones,
        editUserContext,
        setEditUserContext,
    }

    return (
        <UserContext.Provider value={value}>
            {props.children}
        </UserContext.Provider>
    )

}
