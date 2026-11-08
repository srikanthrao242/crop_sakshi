import React, { PropsWithChildren, useContext, useState } from 'react'
import { IVExpenses } from '../api/Schema'


interface IExpensesContext {
    expenses: IVExpenses[] | [],
    setExpenses: (societies: IVExpenses[] | []) => void,
    editExpenseContext: IVExpenses | undefined,
    setEditExpenseContext: (user: IVExpenses | undefined) => void,
}

const defaultContext = {
    expenses: [] as IVExpenses[],
    setExpenses: (expenses: IVExpenses[] | []) => null,
    editExpenseContext: undefined,
    setEditExpenseContext: (block: IVExpenses | undefined) => null,
}


const ExpenseContext = React.createContext<IExpensesContext>(defaultContext)

export function useExpense() {
    return useContext(ExpenseContext)
}

export function ExpenseProvider(props: PropsWithChildren) {
    const [editExpenseContext, setEditExpenseContext] = useState<IVExpenses>()
    const [expenses, setExpenses] = useState<IVExpenses[] | []>([])

    const value = {
        expenses,
        setExpenses,
        editExpenseContext,
        setEditExpenseContext,
    }

    return (
        <ExpenseContext.Provider value={value}>
            {props.children}
        </ExpenseContext.Provider>
    )

}
