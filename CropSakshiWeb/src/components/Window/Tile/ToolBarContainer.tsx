import React from "react";
import Box from "@mui/material/Box";
import { Tooltip } from "@mui/material";
import IconButton from "@mui/material/IconButton";
import Grid from "@mui/material/Grid";
import DragHandleIcon from '@mui/icons-material/DragHandle';

export interface ToolBarContainerProps extends React.PropsWithChildren {

}

export function ToolBarContainer(props: ToolBarContainerProps) {
    return (
        <Grid gap={1} className={"cs-tile-toolbar-container"}>
            {props.children}
        </Grid>
    )
}



export function DragIconContainer() {
    return (
        <Grid gap={1} className={"cs-tile-toolbar-drag-container"}>
            <DragHandleIcon sx={{ color: "black" }} />
        </Grid>
    )
}

export interface ToolBarButtonProps extends React.PropsWithChildren {
    icon: React.JSX.Element,
    tooltip?: string,
}

export function ToolBarButton(props: ToolBarButtonProps) {
    return (
        <Box className="cs-toolbar-button">
            <Tooltip title={props.tooltip}>
                <IconButton color={"primary"}
                    onClick={e => {
                        e.stopPropagation()
                        e.preventDefault()
                    }}>
                    {props.icon}
                </IconButton>
            </Tooltip>
            {props.children}
        </Box>
    )
}
