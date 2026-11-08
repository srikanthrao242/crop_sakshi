import React, { PropsWithChildren, useContext, useState } from 'react'
import { IUserTasksFilter } from '../api/actions/UserTaskActions'
import { IVUserTask } from '../api/Payload'



interface IUserTaskContext {
    userTasks: IVUserTask[] | [],
    setUserTasks: (userTasks: IVUserTask[] | []) => void,
    blockId: string | undefined,
    setBlockId: (id: string | undefined) => void,
    filter: IUserTasksFilter,
    setFilter: (f: IUserTasksFilter) => void,
    editUserTaskContext: IVUserTask | undefined,
    setEditUserTaskContext: (user: IVUserTask | undefined) => void,
}

const defaultContext = {
    userTasks: [] as IVUserTask[],
    setUserTasks: (userTasks: IVUserTask[] | []) => null,
    blockId: undefined,
    setBlockId: (id: string | undefined) => null,
    filter: {},
    setFilter: (f: IUserTasksFilter) => null,
    editUserTaskContext: undefined,
    setEditUserTaskContext: (user: IVUserTask | undefined) => null,
}


const UserTaskContext = React.createContext<IUserTaskContext>(defaultContext)

export function useUserTask() {
    return useContext(UserTaskContext)
}

export function UserTaskProvider(props: PropsWithChildren) {
    const [editUserTaskContext, setEditUserTaskContext] = useState<IVUserTask>()
    const [userTasks, setUserTasks] = useState<IVUserTask[] | []>([])
    const [blockId, setBlockId] = useState<string | undefined>()
    const [filter, setFilter] = useState<IUserTasksFilter>({})

    const value = {
        userTasks,
        setUserTasks,
        blockId,
        setBlockId,
        filter,
        setFilter,
        editUserTaskContext,
        setEditUserTaskContext,
    }

    return (
        <UserTaskContext.Provider value={value}>
            {props.children}
        </UserTaskContext.Provider>
    )

}
