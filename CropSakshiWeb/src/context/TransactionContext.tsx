import React, { PropsWithChildren, useContext, useState } from 'react'
import { ITransaction } from '../api/Payload'



interface ITransactionContext {
    transactions: ITransaction[] | [],
    setTransactions: (societies: ITransaction[] | []) => void,
    editTransactionContext: ITransaction | undefined,
    setEditTransactionContext: (user: ITransaction | undefined) => void,
}

const defaultContext = {
    transactions: [] as ITransaction[],
    setTransactions: (transactions: ITransaction[] | []) => null,
    editTransactionContext: undefined,
    setEditTransactionContext: (block: ITransaction | undefined) => null,
}


const TransactionContext = React.createContext<ITransactionContext>(defaultContext)

export function useTransaction() {
    return useContext(TransactionContext)
}

export function TransactionProvider(props: PropsWithChildren) {
    const [editTransactionContext, setEditTransactionContext] = useState<ITransaction>()
    const [transactions, setTransactions] = useState<ITransaction[] | []>([])

    const value = {
        transactions,
        setTransactions,
        editTransactionContext,
        setEditTransactionContext,
    }

    return (
        <TransactionContext.Provider value={value}>
            {props.children}
        </TransactionContext.Provider>
    )

}
