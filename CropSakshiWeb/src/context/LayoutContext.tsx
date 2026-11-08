import { Layout } from "react-grid-layout";
import React, { PropsWithChildren, useContext, useEffect, useState } from "react";


export interface ILayoutContext {
    inEdit: boolean,
    toggleEdit: () => null,
    updateConfigState: (layoutKey: string) => null,
    currentContext: string | null,
    setCurrentContext: (layoutKey: string) => null
}

interface ConfigState {
    layout: {
        [key: string]: ILayoutContext
    }
}

const defaultContext = {
    inEdit: true,
    toggleEdit: () => null,
    updateConfigState: (layoutKey: string) => null,
    currentContext: null,
    setCurrentContext: (layoutKey: string) => null
}
const LayoutContext = React.createContext<ILayoutContext>(defaultContext)


export function useLayout() {
    return useContext(LayoutContext)
}

export function LayoutProvider(props: PropsWithChildren) {
    const [layoutConfig, setLayoutConfig] = useState<ConfigState>({ layout: {} })
    const [currentContext, setCurrentContext] = useState<string>()
    const [inEdit, setInEdit] = useState<boolean>(true)

    const toggleEdit = () => {
        if (currentContext) {
            const isInEdit = layoutConfig.layout[currentContext].inEdit;
            setInEdit(!isInEdit)
            setLayoutConfig(
                { layout: { ...layoutConfig.layout, [currentContext]: { ...layoutConfig.layout[currentContext], inEdit: !isInEdit } } }
            )
        }
    }

    useEffect(() => {
        if (currentContext) {
            const isInEdit = layoutConfig.layout[currentContext] ? layoutConfig.layout[currentContext].inEdit : true;
            setInEdit(isInEdit)
            setLayoutConfig(
                { layout: { ...layoutConfig.layout, [currentContext]: { ...defaultValue, inEdit: isInEdit } } }
            )
        }
    }, [currentContext])


    const updateConfigState = (layoutKey: string) => {
        setCurrentContext(layoutKey)
    }

    const defaultValue = {
        inEdit: inEdit,
        toggleEdit: toggleEdit,
        currentContext: currentContext,
        updateConfigState: updateConfigState,
        setCurrentContext: setCurrentContext
    } as ILayoutContext



    function RegisterLayout(layoutKey: string, defaultLayout: Layout[]) {
    }

    return (
        <LayoutContext.Provider value={defaultValue}>
            {props.children}
        </LayoutContext.Provider>
    )

}