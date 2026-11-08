import { Icon, IconProps } from "@mui/material";
import React from "react";

export interface SvgIconProps extends IconProps {
    src: string,
    svgStyle?: React.CSSProperties
}


export default function SvgIcon(props: SvgIconProps) {

    return (
        <Icon className={"sms-svg-icon-container"} {...props}>
            <img src={props.src} className={"sms-svg-icon"} style={props.svgStyle} alt={"image"} />
        </Icon>
    )
}