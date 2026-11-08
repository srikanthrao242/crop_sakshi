import React from "react";
import { Layout } from "react-grid-layout";
import WindowTile from "./Window/Tile/WindowTile";
import Typography from "@mui/material/Typography";
import DragHandleIcon from '@mui/icons-material/DragHandle';
import { useLayout } from "../context/LayoutContext";
import SocietyListPage from "../pages/SocietyListPage";
import BlocksListPage from "../pages/BlocksListPage";
import HousesListPage from "./Houses/HousesListPage";
import ExpensesListPage from "./Expenses/ExpensesListPage";
import UsersListPage from "./Users/UserListPage";
import ProfilePage from "./profile/ProfilePage";
import ProfileAvatarComponent from "./profile/ProfileAvatarComponent";
import PasswordChangeComponent from "./profile/PasswordChangeComponent";
import SubscriptionsList from "./Subscriptions/SubscriptionsList";
import WaterReadingsListPage from "./WaterReadings/WaterReadingsList";
import WaterSettingsForm from "./WaterReadings/WaterSettingsForm";
import HouseBalanceSheetComponent from "./Balance/HouseBalanceComponent";
import PermissionSelector from "./Permissions/PermissionSelector";
import WaterUsageGraph from "./Dashboard/WaterUsageGraph";
import BlockBalanceSheetComponent from "./Balance/BlockBalanceComponent";
import SocietyBalanceSheetComponent from "./Balance/SocietyBalanceComponent";
import HouseBalanceSheet from "./Balance/HouseBalanceSheet";
import BlockBalanceSheet from "./Balance/BlockBalanceSheet";
import GroupsTypeListPage from "./Groups/GroupsTypeListPage";
import TaskListComponent from "./Tasks/TaskListComponent";
import TaskFilterComponent from "./Tasks/TaskFilterComponent";
import AllTasksListForm from "./Tasks/AllTasksListForm";
import SocietyBankDetails from "./Society/SocietyBankDetails";
import SocietyEditForm from "./Society/Editable/SocietyForm";
import AddressEditForm from "./Society/Editable/AddressForm";
import EmailEditForm from "./Society/Editable/EmailForm";
import PhoneEditForm from "./Society/Editable/PhoneForm";
import MapComponent from "./Map/MapComponent";
import HouseSettingsComponent from "./Houses/HouseSettingsComponent";
import MaintenanceBillGraph from "./Dashboard/MaintenanceBillGraph";
import TransactionsComponent from "./Payments/TransactionsComponent";
import HouseDetailsForm from "./Houses/HouseDetailsForm";
import HouseFilterForm from "./Houses/HouseFilterForm";
import HouseTenantsList from "./Houses/HouseTenantsList";
import HouseSalesGraph from "./Houses/HouseSalesGraph";
import SMSCalendar from "./Dashboard/MeetingCalendar";
import CarouselWithIndicator from "./Dashboard/CarouselWithIndicator";
import FileManagementComponent from "./Documents/FileManagement";
import ParkingListPage from "./Houses/ParkingsList";
import { HouseStatusForm } from "./Houses/HouseStatusForm";

export const ComponentLibrary = {
    HouseBalanceSheetComponent: "HouseBalanceSheetComponent",
    SocietyListComponent: "SocietyListComponent",
    BlocksListComponent: "BlocksListComponent",
    HousesListComponent: "HousesListComponent",
    ExpensesListComponent: "ExpensesListComponent",
    UserListComponent: "UserListComponent",
    ProfilePageComponent: "ProfilePageComponent",
    ProfileAvatarComponent: "ProfileAvatarComponent",
    PasswordResetComponent: "PasswordResetComponent",
    SubscriptionsListComponent: "SubscriptionsListComponent",
    WaterReadingsComponent: "WaterReadingsComponent",
    WaterReadingsSettingsComponent: "WaterReadingsSettingsComponent",
    HouseMaintenanceSettingsComponent: "HouseMaintenanceSettingsComponent",
    PermissionsComponent: "PermissionsComponent",
    WaterUsageGraph: "WaterUsageGraph",
    BlockBalanceSheetComponent: "BlockBalanceSheetComponent",
    SocietyBalanceSheetComponent: "SocietyBalanceSheetComponent",
    HouseBalanceSheet: "HouseBalanceSheet",
    BlockBalanceSheetLayout: "BlockBalanceSheetLayout",
    GroupsTypeListLayout: "GroupsTypeListLayout",
    TaskListLayout: "TaskListLayout",
    TaskFilterComponent: "TaskFilterComponent",
    AllTaskListLayout: "AllTaskListLayout",
    SocietyPageLayout: "SocietyForm",
    SocietyBankDetails: "SocietyBankDetails",
    SocietyAddress: "SocietyAddress",
    SocietyEmail: "SocietyEmail",
    SocietyPhone: "SocietyPhone",
    SocietyLocation: "SocietyLocation",
    MaintenanceGraph: "MaintenanceGraph",
    AllTransactionsListLayout: "AllTransactionsListLayout",
    HouseDetailSheet: "HouseDetailSheet",
    HouseFilterForm: "HouseFilterForm",
    HouseStatusForm: "HouseStatusForm",
    HouseTenantsList: "HouseTenantsList",
    HouseSalesGraph: "HouseSalesGraph",
    SMSCalendar: "SMSCalendar",
    NotificationsComponent: "NotificationsComponent",
    FileManagementComponent: "FileManagementComponent",
    ParkingList: "ParkingList"

}

function ComponentNotFound(layout: Layout) {
    const layoutContext = useLayout()
    return (
        <WindowTile windowKey={layout.i}
            key={layout.i}
            drag={layoutContext.inEdit}
            body={<Typography
                component="h1"
                variant="h6"
                color="inherit"
                noWrap
                sx={{ flexGrow: 1 }}>
                Component Under Development!
            </Typography>}>

        </WindowTile>
    )
}

interface WrapComponentProps extends React.PropsWithChildren {
    layout: Layout,
    headerSize?: string,
    title?: React.JSX.Element,
    footer?: React.JSX.Element
}

export function WrapComponent(props: WrapComponentProps) {
    const { layout } = props
    const layoutContext = useLayout()
    return (
        <WindowTile windowKey={layout.i}
            key={layout.i}
            drag={layoutContext.inEdit}
            toolbar={<DragHandleIcon />}
            title={props.title}
            footer={props.footer}
            editable={true}
            body={props.children}>
        </WindowTile>
    )
}

export function GetComponent(layout: Layout): React.JSX.Element {
    switch (layout.i) {
        case ComponentLibrary.HouseBalanceSheetComponent:
            return (
                <WrapComponent layout={layout}>
                    <HouseBalanceSheetComponent />
                </WrapComponent>)
        case ComponentLibrary.SocietyBalanceSheetComponent:
            return (
                <WrapComponent layout={layout}>
                    <SocietyBalanceSheetComponent />
                </WrapComponent>)
        case ComponentLibrary.HouseBalanceSheet:
            return (
                <WrapComponent layout={layout}>
                    <HouseBalanceSheet />
                </WrapComponent>)
        case ComponentLibrary.BlockBalanceSheetComponent:
            return (
                <WrapComponent layout={layout}>
                    <BlockBalanceSheetComponent />
                </WrapComponent>)
        case ComponentLibrary.SocietyListComponent:
            return (
                <WrapComponent title={<Typography
                    variant="h6"
                    noWrap
                    sx={{ flexGrow: 1, overflow: "hidden" }}>
                    Society List
                </Typography>} layout={layout}>
                    <SocietyListPage></SocietyListPage>
                </WrapComponent>)
        case ComponentLibrary.BlocksListComponent:
            return (
                <WrapComponent title={<Typography
                    variant="h6"
                    noWrap
                    sx={{ flexGrow: 1, overflow: "hidden" }}>
                    Blocks
                </Typography>} layout={layout}>
                    <BlocksListPage />
                </WrapComponent>)
        case ComponentLibrary.HousesListComponent:
            return (
                <WrapComponent title={<Typography
                    variant="h6"
                    noWrap
                    sx={{ flexGrow: 1, overflow: "hidden" }}>
                    Houses
                </Typography>} layout={layout}>
                    <HousesListPage />
                </WrapComponent>)
        case ComponentLibrary.ExpensesListComponent:
            return (
                <WrapComponent title={<Typography
                    variant="h6"
                    noWrap
                    sx={{ flexGrow: 1, overflow: "hidden" }}>
                    Expenses List
                </Typography>} layout={layout}>
                    <ExpensesListPage />
                </WrapComponent>)
        case ComponentLibrary.UserListComponent:
            return (
                <WrapComponent title={<Typography
                    variant="h6"
                    noWrap
                    sx={{ flexGrow: 1, overflow: "hidden" }}>
                    User List
                </Typography>} layout={layout}>
                    <UsersListPage />
                </WrapComponent>)
        case ComponentLibrary.SubscriptionsListComponent:
            return (
                <WrapComponent title={<Typography
                    variant="h6"
                    noWrap
                    sx={{ flexGrow: 1, overflow: "hidden" }}>
                    Subscriptions
                </Typography>} layout={layout}>
                    <SubscriptionsList />
                </WrapComponent>)
        case ComponentLibrary.ProfilePageComponent:
            return (
                <WrapComponent layout={layout}>
                    <ProfilePage />
                </WrapComponent>)
        case ComponentLibrary.ProfileAvatarComponent:
            return (
                <WrapComponent layout={layout}>
                    <ProfileAvatarComponent />
                </WrapComponent>)
        case ComponentLibrary.PasswordResetComponent:
            return (
                <WrapComponent layout={layout}>
                    <PasswordChangeComponent />
                </WrapComponent>)
        case ComponentLibrary.WaterReadingsComponent:
            return (
                <WrapComponent title={<Typography
                    variant="h6"
                    noWrap
                    sx={{ flexGrow: 1, overflow: "hidden" }}>
                    Water Readings
                </Typography>} layout={layout}>
                    <WaterReadingsListPage />
                </WrapComponent>)
        case ComponentLibrary.WaterReadingsSettingsComponent:
            return (
                <WrapComponent title={<Typography
                    variant="h6"
                    noWrap
                    sx={{ flexGrow: 1, overflow: "hidden" }}>
                    Water Settings
                </Typography>} layout={layout}>
                    <WaterSettingsForm />
                </WrapComponent>)
        case ComponentLibrary.HouseMaintenanceSettingsComponent:
            return (
                <WrapComponent title={<Typography
                    variant="h6"
                    noWrap
                    sx={{ flexGrow: 1, overflow: "hidden" }}>
                    House Settings
                </Typography>} layout={layout}>
                    <HouseSettingsComponent />
                </WrapComponent>)
        case ComponentLibrary.PermissionsComponent:
            return (
                <WrapComponent title={<Typography
                    variant="h6"
                    noWrap
                    sx={{ flexGrow: 1, overflow: "hidden" }}>
                    Permissions Settings
                </Typography>} layout={layout}>
                    <PermissionSelector />
                </WrapComponent>)
        case ComponentLibrary.WaterUsageGraph:
            return (
                <WrapComponent layout={layout}>
                    <WaterUsageGraph />
                </WrapComponent>)
        case ComponentLibrary.BlockBalanceSheetLayout:
            return (
                <WrapComponent layout={layout}>
                    <BlockBalanceSheet />
                </WrapComponent>)
        case ComponentLibrary.GroupsTypeListLayout:
            return (
                <WrapComponent title={<Typography
                    variant="h6"
                    noWrap
                    sx={{ flexGrow: 1, overflow: "hidden" }}>
                    Groups
                </Typography>} layout={layout}>
                    <GroupsTypeListPage />
                </WrapComponent>)
        case ComponentLibrary.TaskListLayout:
            return (
                <WrapComponent title={<Typography
                    variant="h6"
                    noWrap
                    sx={{ flexGrow: 1, overflow: "hidden" }}>
                    Tasks
                </Typography>} layout={layout}>
                    <TaskListComponent />
                </WrapComponent>)
        case ComponentLibrary.TaskFilterComponent:
            return (
                <WrapComponent layout={layout}>
                    <TaskFilterComponent />
                </WrapComponent>)
        case ComponentLibrary.AllTaskListLayout:
            return (
                <WrapComponent title={<Typography
                    variant="h6"
                    noWrap
                    sx={{ flexGrow: 1, overflow: "hidden" }}>
                    Task List
                </Typography>} layout={layout}>
                    <AllTasksListForm />
                </WrapComponent>
            )
        case ComponentLibrary.SocietyPageLayout:
            return (
                <WrapComponent title={<Typography
                    variant="h6"
                    noWrap
                    sx={{ flexGrow: 1, overflow: "hidden" }}>
                    Society Information
                </Typography>} layout={layout}>
                    <SocietyEditForm />
                </WrapComponent>
            )
        case ComponentLibrary.SocietyBankDetails:
            return (
                <WrapComponent title={<Typography
                    variant="h6"
                    noWrap
                    sx={{ flexGrow: 1, overflow: "hidden" }}>
                    Bank Information
                </Typography>} layout={layout}>
                    <SocietyBankDetails />
                </WrapComponent>
            )
        case ComponentLibrary.SocietyAddress:
            return (
                <WrapComponent title={<Typography
                    variant="h6"
                    noWrap
                    sx={{ flexGrow: 1, overflow: "hidden" }}>
                    Manage Addresses
                </Typography>} layout={layout}>
                    <AddressEditForm />
                </WrapComponent>
            )
        case ComponentLibrary.SocietyEmail:
            return (
                <WrapComponent title={<Typography
                    variant="h6"
                    noWrap
                    sx={{ flexGrow: 1, overflow: "hidden" }}>
                    Manage Emails
                </Typography>} layout={layout}>
                    <EmailEditForm />
                </WrapComponent>
            )
        case ComponentLibrary.SocietyPhone:
            return (
                <WrapComponent title={<Typography
                    variant="h6"
                    noWrap
                    sx={{ flexGrow: 1, overflow: "hidden" }}>
                    Manage Phone
                </Typography>} layout={layout}>
                    <PhoneEditForm />
                </WrapComponent>
            )
        case ComponentLibrary.SocietyLocation:
            return (
                <WrapComponent title={<Typography
                    variant="h6"
                    noWrap
                    sx={{ flexGrow: 1, overflow: "hidden" }}>
                    Society Location
                </Typography>} layout={layout}>
                    <MapComponent />
                </WrapComponent>
            )
        case ComponentLibrary.MaintenanceGraph:
            return (
                <WrapComponent layout={layout}>
                    <MaintenanceBillGraph />
                </WrapComponent>
            )
        case ComponentLibrary.AllTransactionsListLayout:
            return (
                <WrapComponent title={<Typography
                    variant="h6"
                    noWrap
                    sx={{ flexGrow: 1, overflow: "hidden" }}>
                    Transactions
                </Typography>} layout={layout}>
                    <TransactionsComponent />
                </WrapComponent>
            )
        case ComponentLibrary.HouseDetailSheet:
            return (
                <WrapComponent layout={layout}>
                    <HouseDetailsForm />
                </WrapComponent>
            )
        case ComponentLibrary.HouseFilterForm:
            return (
                <WrapComponent title={<Typography
                    variant="h6"
                    noWrap
                    sx={{ flexGrow: 1, overflow: "hidden" }}>
                    House Filter
                </Typography>} layout={layout}>
                    <HouseFilterForm />
                </WrapComponent>
            )
        case ComponentLibrary.HouseStatusForm:
            return (
                <WrapComponent title={<Typography
                    variant="h6"
                    noWrap
                    sx={{ flexGrow: 1, overflow: "hidden" }}>
                    House Status Update
                </Typography>} layout={layout}>
                    <HouseStatusForm />
                </WrapComponent>
            )
        case ComponentLibrary.HouseTenantsList:
            return (
                <WrapComponent title={<Typography
                    variant="h6"
                    noWrap
                    sx={{ flexGrow: 1, overflow: "hidden" }}>
                    House Tenants History
                </Typography>} layout={layout}>
                    <HouseTenantsList />
                </WrapComponent>
            )
        case ComponentLibrary.HouseSalesGraph:
            return (
                <WrapComponent title={<Typography
                    variant="h6"
                    noWrap
                    sx={{ flexGrow: 1, overflow: "hidden" }}>
                    House Sales History
                </Typography>} layout={layout}>
                    <HouseSalesGraph />
                </WrapComponent>
            )
        case ComponentLibrary.SMSCalendar:
            return (
                <WrapComponent layout={layout}>
                    <SMSCalendar />
                </WrapComponent>
            )
        case ComponentLibrary.NotificationsComponent:
            return (
                <WrapComponent layout={layout}>
                    <CarouselWithIndicator />
                </WrapComponent>
            )
        case ComponentLibrary.FileManagementComponent:
            return (
                <WrapComponent layout={layout}>
                    <FileManagementComponent />
                </WrapComponent>
            )
        case ComponentLibrary.ParkingList:
            return (
                <WrapComponent layout={layout}>
                    <ParkingListPage />
                </WrapComponent>
            )
        default:
            return ComponentNotFound(layout)
    }
}
