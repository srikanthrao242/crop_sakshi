import React, { PropsWithChildren, useContext, useState } from 'react'
import { IBlocks } from '../api/Payload'



interface IBlocksContext {
    blocks: IBlocks[] | [],
    setBlocks: (societies: IBlocks[] | []) => void,
    editBlockContext: IBlocks | undefined,
    setEditBlockContext: (user: IBlocks | undefined) => void,
}

const defaultContext = {
    blocks: [] as IBlocks[],
    setBlocks: (blocks: IBlocks[] | []) => null,
    editBlockContext: undefined,
    setEditBlockContext: (block: IBlocks | undefined) => null,
}


const BlockContext = React.createContext<IBlocksContext>(defaultContext)

export function useBlock() {
    return useContext(BlockContext)
}

export function BlockProvider(props: PropsWithChildren) {
    const [editBlockContext, setEditBlockContext] = useState<IBlocks>()
    const [blocks, setBlocks] = useState<IBlocks[] | []>([])

    const value = {
        blocks,
        setBlocks,
        editBlockContext,
        setEditBlockContext,
    }

    return (
        <BlockContext.Provider value={value}>
            {props.children}
        </BlockContext.Provider>
    )

}
