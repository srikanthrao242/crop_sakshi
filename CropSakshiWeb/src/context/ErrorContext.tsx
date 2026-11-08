import React, { PropsWithChildren, useContext, useState } from 'react'
import { IResponseError } from "../error/ResponseError";


interface IErrorContext {
    errors: Array<IResponseError>,
    handleError: (error: IResponseError) => void
}

const defaultContext = {
    errors: new Array<IResponseError>,
    handleError: (error: IResponseError) => null
}


const ErrorContext = React.createContext<IErrorContext>(defaultContext)

export function useErrorContext() {
    return useContext(ErrorContext)
}

export function ErrorProvider(props: PropsWithChildren) {
    const [errors, setErrors] = useState<Array<IResponseError>>(new Array<IResponseError>)

    function handleError(error: IResponseError) {
        setErrors([...errors, error])
    }

    const value: IErrorContext = {
        errors,
        handleError
    }

    return (
        <ErrorContext.Provider value={value}>
            {props.children}
        </ErrorContext.Provider>
    )
}
