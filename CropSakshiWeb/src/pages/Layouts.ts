import { Layout } from "react-grid-layout";

/** Page layouts (12-column grid, rowHeight 90). Same idea as water_measure HomePage layouts. */
export interface PageDef { path: string; nav: string; permissions: string[]; layout: Layout[] }

export const PAGES: PageDef[] = [
    {
        path: "dashboard", nav: "dashboard", permissions: ["CS_VIEW_DASHBOARD"], layout: [
            { i: "KpiTile", x: 0, y: 0, w: 12, h: 2 },
            { i: "ParcelMapTile", x: 0, y: 2, w: 7, h: 6 },
            { i: "RegisterStatusTile", x: 7, y: 2, w: 5, h: 3 },
            { i: "CropAreaTile", x: 7, y: 5, w: 5, h: 4 },
            { i: "TaskQueueTile", x: 0, y: 8, w: 12, h: 4 },
        ],
    },
    {
        path: "map", nav: "gisMap", permissions: ["CS_VIEW_PARCEL"], layout: [
            { i: "ParcelMapTile", x: 0, y: 0, w: 7, h: 8 },
            { i: "ParcelDetailTile", x: 7, y: 0, w: 5, h: 8 },
        ],
    },
    {
        path: "parcels", nav: "parcels", permissions: ["CS_VIEW_PARCEL"], layout: [
            { i: "ParcelListTile", x: 0, y: 0, w: 7, h: 8 },
            { i: "ParcelDetailTile", x: 7, y: 0, w: 5, h: 8 },
        ],
    },
    {
        path: "verification", nav: "verification", permissions: ["CS_VIEW_TASK"], layout: [
            { i: "TaskQueueTile", x: 0, y: 0, w: 7, h: 8 },
            { i: "ParcelDetailTile", x: 7, y: 0, w: 5, h: 8 },
        ],
    },
    {
        path: "stress", nav: "stress", permissions: ["CS_VIEW_STRESS"], layout: [
            { i: "StressTile", x: 0, y: 0, w: 7, h: 6 },
            { i: "ParcelDetailTile", x: 7, y: 0, w: 5, h: 8 },
        ],
    },
    { path: "area-stats", nav: "areaVsOfficial", permissions: ["CS_VIEW_AREA_STATS"], layout: [{ i: "AreaComparisonTile", x: 0, y: 0, w: 12, h: 7 }] },
    {
        path: "insurance", nav: "insurance", permissions: ["CS_VIEW_INSURANCE"], layout: [
            { i: "InsuranceTile", x: 0, y: 0, w: 8, h: 8 },
            { i: "ParcelDetailTile", x: 8, y: 0, w: 4, h: 8 },
        ],
    },
    { path: "procurement", nav: "procurement", permissions: ["CS_VIEW_PROCUREMENT"], layout: [{ i: "ProcurementTile", x: 0, y: 0, w: 12, h: 8 }] },
    { path: "admin/geography", nav: "geography", permissions: ["CS_VIEW_GEOGRAPHY"], layout: [{ i: "GeographyTile", x: 0, y: 0, w: 12, h: 11 }] },
    { path: "admin/seasons", nav: "seasons", permissions: ["CS_VIEW_SEASON"], layout: [{ i: "SeasonsTile", x: 0, y: 0, w: 12, h: 9 }] },
    { path: "admin/farmers", nav: "farmers", permissions: ["CS_VIEW_FARMER"], layout: [{ i: "FarmersTile", x: 0, y: 0, w: 12, h: 11 }] },
    { path: "admin/users", nav: "users", permissions: ["CS_VIEW_USER"], layout: [{ i: "UsersTile", x: 0, y: 0, w: 12, h: 7 }] },
    { path: "admin/roles", nav: "roles", permissions: ["CS_VIEW_PERMISSIONS"], layout: [{ i: "RolesTile", x: 0, y: 0, w: 12, h: 7 }] },
    { path: "admin/dictionaries", nav: "dictionaries", permissions: ["CS_VIEW_DICTIONARY"], layout: [{ i: "DictionaryTile", x: 0, y: 0, w: 12, h: 7 }] },
    { path: "admin/crop-records", nav: "cropRecords", permissions: ["CS_IMPORT_CROP_RECORD"], layout: [{ i: "CropRecordsTile", x: 0, y: 0, w: 12, h: 11 }] },
    { path: "admin/jobs", nav: "jobs", permissions: ["CS_MANAGE_JOBS", "CS_RUN_SATELLITE", "CS_TRAIN_MODEL"], layout: [{ i: "JobsTile", x: 0, y: 0, w: 12, h: 7 }] },
    { path: "admin/audit", nav: "audit", permissions: ["CS_VIEW_AUDIT"], layout: [{ i: "AuditTile", x: 0, y: 0, w: 12, h: 7 }] },
];
