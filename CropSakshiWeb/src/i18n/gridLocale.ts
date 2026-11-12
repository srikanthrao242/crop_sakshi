import { GridLocaleText } from "@mui/x-data-grid";
import { Lang } from "./strings";

/** Telugu labels for the MUI data grid's own text (empty state, pagination, column menu). MUI ships no Telugu locale. */
const te: Partial<GridLocaleText> = {
    noRowsLabel: "వరుసలు లేవు",
    noResultsOverlayLabel: "ఫలితాలు లేవు",
    columnMenuLabel: "మెనూ",
    columnMenuSortAsc: "ఆరోహణ క్రమం",
    columnMenuSortDesc: "అవరోహణ క్రమం",
    columnMenuUnsort: "క్రమం తీసివేయి",
    columnMenuFilter: "ఫిల్టర్",
    columnMenuHideColumn: "కాలమ్ దాచు",
    columnMenuManageColumns: "కాలమ్‌లు నిర్వహించు",
    columnHeaderSortIconLabel: "క్రమం",
    filterPanelInputLabel: "విలువ",
    filterPanelColumns: "కాలమ్",
    filterPanelOperator: "షరతు",
    filterOperatorContains: "కలిగి ఉంది",
    filterOperatorEquals: "సమానం",
    filterOperatorStartsWith: "తో మొదలవుతుంది",
    filterOperatorEndsWith: "తో ముగుస్తుంది",
    filterOperatorIsEmpty: "ఖాళీ",
    filterOperatorIsNotEmpty: "ఖాళీ కాదు",
    footerRowSelected: count => `${count.toLocaleString()} ఎంపిక చేయబడింది`,
    MuiTablePagination: {
        labelRowsPerPage: "ఒక పేజీకి వరుసలు:",
        labelDisplayedRows: ({ from, to, count }) => `${from}–${to} / ${count !== -1 ? count : `${to} కంటే ఎక్కువ`}`,
    },
};

export const gridLocale = (lang: Lang): Partial<GridLocaleText> | undefined => (lang === "te" ? te : undefined);
