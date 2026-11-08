import React, { PropsWithChildren, useContext, useState } from 'react'


interface ISuccessContext {
    success: Array<string>,
    handleSuccess: (error: string) => void
}

const defaultContext = {
    success: new Array<string>,
    handleSuccess: (error: string) => null
}


const SuccessContext = React.createContext<ISuccessContext>(defaultContext)

export function useSuccessContext() {
    return useContext(SuccessContext)
}

export function SuccessProvider(props: PropsWithChildren) {
    const [success, setSuccesss] = useState<Array<string>>(new Array<string>)

    function handleSuccess(error: string) {
        setSuccesss([...success, error])
    }

    const value: ISuccessContext = {
        success,
        handleSuccess
    }

    return (
        <SuccessContext.Provider value={value}>
            {props.children}
        </SuccessContext.Provider>
    )
}
