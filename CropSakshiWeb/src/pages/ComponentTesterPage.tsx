import React from "react";
import Grid from '@mui/material/Unstable_Grid2';
import { useNavigate } from "react-router";
import Button from "@mui/material/Button";
import { Card, CardContent, CardHeader } from "@mui/material";
import DictionaryTypeDropdown from "../components/DropDown/DictionaryTypeDropdown";
import DictionaryDropdown from "../components/DropDown/DictionaryDropdown";

export interface ComponentTesterPageProps extends React.PropsWithChildren {

}

export interface TestComponentWrapperProps extends React.PropsWithChildren {
    title: string,
    style?: React.CSSProperties
}

function ComponentWrapper(props: TestComponentWrapperProps) {

    return (
        <Card elevation={4} style={{ width: "100%", ...props.style }}>
            <CardHeader title={props.title}>

            </CardHeader>
            <CardContent>
                {props.children}
            </CardContent>
        </Card>
    )
}

export function ComponentTesterPage(props: ComponentTesterPageProps) {
    const navigate = useNavigate()

    return (
        <div style={{ overflow: 'auto', maxHeight: '600px', position: 'relative' }}>
            <Grid container spacing={4} style={{ paddingLeft: 20, paddingRight: 20 }}>
                <Grid xs={12}>
                    <Button onClick={(e) => {
                        navigate("/dashboard/home")
                    }}>Go To Dashboard</Button>
                </Grid>
                <Grid xs={6}>
                    <ComponentWrapper title={"Dictionary Type Dropdown"}>
                        <DictionaryTypeDropdown label={"Dictionary Types"} />
                    </ComponentWrapper>
                </Grid>
                <Grid xs={6}>
                    <ComponentWrapper title={"Dictionary Dropdown"}>
                        <Grid container spacing={1.5}>
                            <Grid xs={12}>
                            </Grid>
                            <Grid xs={12}>
                            </Grid>
                        </Grid>
                    </ComponentWrapper>
                </Grid>
                <Grid xs={6}>
                    <ComponentWrapper title={"Users Dropdown"}>
                    </ComponentWrapper>
                </Grid>
            </Grid>
        </div>
    )

}