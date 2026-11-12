import DragHandleIcon from "@mui/icons-material/DragHandle";
import Typography from "@mui/material/Typography";
import React from "react";
import { Layout } from "react-grid-layout";
import { useApp } from "../context/AppContext";
import { useLayout } from "../context/LayoutContext";
import { StringKey } from "../i18n/strings";
import { AuditTile, DictionaryTile, JobsTile, RolesTile } from "./Tiles/AdminTiles";
import { UsersTile } from "./Tiles/UserTiles";
import { GeographyTile } from "./Tiles/GeographyTiles";
import { FarmersTile } from "./Tiles/FarmerTiles";
import { SeasonsTile } from "./Tiles/SeasonTiles";
import { CropRecordsTile } from "./Tiles/CropRecordTiles";
import { CropAreaTile, KpiTile, RegisterStatusTile } from "./Tiles/DashboardTiles";
import { AreaComparisonTile, InsuranceTile, ProcurementTile } from "./Tiles/InsightTiles";
import { ParcelListTile, StressTile, TaskQueueTile } from "./Tiles/ListTiles";
import ParcelDetailTile from "./Tiles/ParcelDetailTile";
import ParcelMapTile from "./Tiles/ParcelMapTile";
import WindowTile from "./Window/Tile/WindowTile";

/** Tile registry: layout item `i` -> title + component (same pattern as water_measure's ComponentLibrary). */
export const ComponentLibrary: Record<string, { title?: StringKey; render: () => React.JSX.Element }> = {
    KpiTile: { render: () => <KpiTile /> },
    CropAreaTile: { title: "cropArea", render: () => <CropAreaTile /> },
    RegisterStatusTile: { title: "registerStatus", render: () => <RegisterStatusTile /> },
    ParcelMapTile: { title: "gisMap", render: () => <ParcelMapTile /> },
    ParcelDetailTile: { title: "evidence", render: () => <ParcelDetailTile /> },
    ParcelListTile: { title: "parcels", render: () => <ParcelListTile /> },
    TaskQueueTile: { title: "verification", render: () => <TaskQueueTile /> },
    StressTile: { title: "stress", render: () => <StressTile /> },
    GeographyTile: { title: "geography", render: () => <GeographyTile /> },
    SeasonsTile: { title: "seasons", render: () => <SeasonsTile /> },
    FarmersTile: { title: "farmers", render: () => <FarmersTile /> },
    UsersTile: { title: "users", render: () => <UsersTile /> },
    RolesTile: { title: "roles", render: () => <RolesTile /> },
    DictionaryTile: { title: "dictionaries", render: () => <DictionaryTile /> },
    AuditTile: { title: "audit", render: () => <AuditTile /> },
    JobsTile: { title: "jobs", render: () => <JobsTile /> },
    CropRecordsTile: { title: "cropRecords", render: () => <CropRecordsTile /> },
    AreaComparisonTile: { title: "areaVsOfficial", render: () => <AreaComparisonTile /> },
    InsuranceTile: { title: "insurance", render: () => <InsuranceTile /> },
    ProcurementTile: { title: "procurement", render: () => <ProcurementTile /> },
};

export function WrapComponent(props: React.PropsWithChildren<{ layout: Layout; title?: string }>) {
    const layoutContext = useLayout();
    return (
        <WindowTile windowKey={props.layout.i} drag={layoutContext.inEdit} editable
            toolbar={layoutContext.inEdit ? <DragHandleIcon fontSize="small" /> : undefined}
            title={props.title ? <Typography variant="subtitle1" noWrap sx={{ flexGrow: 1, fontWeight: 600 }}>{props.title}</Typography> : undefined}
            body={props.children} />
    );
}

export function GetComponent(layout: Layout): React.JSX.Element {
    // eslint-disable-next-line react-hooks/rules-of-hooks
    const { t } = useApp();
    const entry = ComponentLibrary[layout.i];
    if (!entry) return <WrapComponent layout={layout}><Typography sx={{ p: 2 }}>Unknown tile {layout.i}</Typography></WrapComponent>;
    return <WrapComponent layout={layout} title={entry.title ? t(entry.title) : undefined}>{entry.render()}</WrapComponent>;
}
