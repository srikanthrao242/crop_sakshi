import Grid from "@mui/material/Grid";
import { useTheme } from "@mui/material/styles";
import { DragIconContainer, ToolBarContainer } from "./ToolBarContainer";
import React, { ReactNode } from "react";

export interface WindowTileProps extends React.PropsWithChildren {
    headerSize?: string,
    title?: React.JSX.Element,
    body?: ReactNode,
    footer?: React.JSX.Element,
    editable?: boolean,
    windowKey: string,
    toolbar?: React.JSX.Element,
    drag?: boolean
}

export default function WindowTile(props: WindowTileProps) {
    const headerSize = props.headerSize || (props.title ? "45px" : "0px");
    const theme = useTheme();

    const styles = {
        body: {
            boxShadow: "none",
            display: "flex",
            flexGrow: 1,
            overflow: "auto",
            background: theme.palette.background.paper,
            height: `calc(100% - ${headerSize})`,
        },
        main: {
            boxShadow: "0 1px 2px rgba(16,24,16,0.06)",
            display: "flex",
            border: "1px solid #e6e5e0",
            borderRadius: "12px", height: "100%", flexDirection: "column", flexWrap: "nowrap",
            backgroundColor: theme.palette.background.paper,
            overflow: "hidden",
        },
        header: {
            flexGrow: 0,
            height: headerSize,
            background: theme.palette.background.paper,
            color: theme.palette.text.primary,
            borderBottom: "1px solid #e6e5e0",
            borderTop: `3px solid ${theme.palette.primary.main}`,
            display: "flex",
            alignItems: "center",
            padding: "0 16px",
            position: "relative",
        },
        menu: {
            zIndex: 100,
            position: "absolute",
            width: "40px",
            height: "40px",
            top: "10px",
            right: "10px",
            backgroundColor: theme.palette.secondary.main,
            color: "#FFF",
            borderRadius: "50%",
            textAlign: "center",
            boxShadow: "0 2px 5px rgba(0,0,0,0.3)",
            display: "flex",
            alignItems: "center",
            justifyContent: "center",
            cursor: "pointer",
            transition: "background-color 0.3s ease",
            "&:hover": {
                backgroundColor: theme.palette.secondary.dark
            }
        }
    }

    return (
        <Grid container
            key={props.windowKey}
            sx={styles.main}
            className="cs-tile-container"
            role="region"
            aria-label={props.title ? 'Window Tile - ' + props.title : 'Window Tile'}
        >
            {props.toolbar && (
                <ToolBarContainer>
                    {props.toolbar}
                </ToolBarContainer>
            )}
            {props.title && (
                <Grid item className="cs-tile-header" sx={styles.header}>
                    {props.title}
                </Grid>
            )}
            <Grid item xs={12} className={props.title ? "cs-tile-body" : "cs-tile-body"} sx={styles.body}>
                {props.body}
            </Grid>
            {props.footer && (
                <Grid item className="cs-tile-footer" sx={{ padding: '8px', backgroundColor: theme.palette.grey[200] }}>
                    {props.footer}
                </Grid>
            )}
        </Grid>
    );
}