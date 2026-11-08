import React, { PropsWithChildren, useContext, useState } from 'react'
import { ISubscriptions } from '../api/Payload'



interface ISubscriptionsContext {
    subscriptions: ISubscriptions[] | [],
    setSubscriptions: (societies: ISubscriptions[] | []) => void,
    editSubscriptionContext: ISubscriptions | undefined,
    setEditSubscriptionContext: (user: ISubscriptions | undefined) => void,
}

const defaultContext = {
    subscriptions: [] as ISubscriptions[],
    setSubscriptions: (subscriptions: ISubscriptions[] | []) => null,
    editSubscriptionContext: undefined,
    setEditSubscriptionContext: (block: ISubscriptions | undefined) => null,
}


const SubscriptionContext = React.createContext<ISubscriptionsContext>(defaultContext)

export function useSubscription() {
    return useContext(SubscriptionContext)
}

export function SubscriptionProvider(props: PropsWithChildren) {
    const [editSubscriptionContext, setEditSubscriptionContext] = useState<ISubscriptions>()
    const [subscriptions, setSubscriptions] = useState<ISubscriptions[] | []>([])

    const value = {
        subscriptions,
        setSubscriptions,
        editSubscriptionContext,
        setEditSubscriptionContext,
    }

    return (
        <SubscriptionContext.Provider value={value}>
            {props.children}
        </SubscriptionContext.Provider>
    )

}
