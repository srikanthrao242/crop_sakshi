import * as React from 'react';
import TileLayoutComponent from "../components/Window/TileLayoutComponent";
import { Route, Routes } from "react-router";
import { LayoutProvider } from '../context/LayoutContext';
import { UserProvider } from '../context/UserContext';
import SMSAppBar from '../components/AppBar/SMSAppBar';
import { SocietyProvider } from '../context/SocietyContext';
import { BlockProvider } from '../context/BlockContext';
import { HouseProvider } from '../context/HouseContext';
import { ExpenseProvider } from '../context/ExpensesContext';
import { SubscriptionProvider } from '../context/SubscriptionContext';
import { WaterReadingsProvider } from '../context/WaterReadingsContext';
import { GroupProvider } from '../context/GroupsContext';
import { UserTaskProvider } from '../context/UserTaskContext';
import { useTheme } from '@mui/material/styles';
import useMediaQuery from '@mui/material/useMediaQuery';
import { HouseMaintenanceSettingsProvider } from '../context/HouseMaintenanceSettingsContext';
import { TransactionProvider } from '../context/TransactionContext';
import { SchedulerProvider } from '../context/SchedulerContext';

const testLayout = [
    { i: "HomeComponent", x: 6, y: 0, w: 6, h: 6, params: {} },
    { i: "b", x: 0, y: 0, w: 6, h: 4 },
    { i: "c", x: 0, y: 0, w: 6, h: 4 }
];


interface WrapScreenProps extends React.PropsWithChildren {

}

function WrapScreen(props: WrapScreenProps) {
    return (
        <>
            <div className={"sms-main-page-container"}>
                <LayoutProvider>
                    <SMSAppBar>
                        {props.children}
                    </SMSAppBar>
                </LayoutProvider>
            </div>
        </>
    )
}

export default function HomePage() {


    const theme = useTheme();
    const isMobile = useMediaQuery(theme.breakpoints.down('sm'));

    let HomePageLayout = [
        { i: "HouseBalanceSheetComponent", x: 0, y: 0, w: 4, h: 2 },
        { i: "BlockBalanceSheetComponent", x: 0, y: 2, w: 4, h: 2 },
        { i: "WaterUsageGraph", x: 4, y: 0, w: 8, h: 3 },
        { i: "SocietyBalanceSheetComponent", x: 0, y: 4, w: 4, h: 2 },
        { i: "MaintenanceGraph", x: 4, y: 3, w: 8, h: 3 },
        { i: "SMSCalendar", x: 4, y: 6, w: 8, h: 2 },
        { i: "NotificationsComponent", x: 0, y: 6, w: 4, h: 2 },
    ];
    let SocietiesListLayout = [
        { i: "SocietyListComponent", x: 0, y: 0, w: 12, h: 4 },
    ];

    let BlocksListLayout = [
        { i: "BlocksListComponent", x: 0, y: 0, w: 12, h: 5 },
    ];

    let HousesListLayout = [
        { i: "HousesListComponent", x: 0, y: 0, w: 12, h: 5 },
    ];
    let ExpensesListLayout = [
        { i: "ExpensesListComponent", x: 0, y: 0, w: 12, h: 8 },
    ];
    let UserListLayout = [
        { i: "UserListComponent", x: 0, y: 0, w: 12, h: 4 },
    ];

    let SubscriptionsListLayout = [
        { i: "SubscriptionsListComponent", x: 0, y: 0, w: 12, h: 8 },
    ];

    let WaterReadingsPageLayout = [
        { i: "WaterReadingsComponent", x: 0, y: 0, w: 12, h: 8 },
    ];

    let SettingsPageLayout = [
        { i: "WaterReadingsSettingsComponent", x: 0, y: 0, w: 6, h: 4 },
        { i: "HouseMaintenanceSettingsComponent", x: 6, y: 0, w: 6, h: isMobile ? 6 : 4 },
    ];

    let ProfilePageLayout = [
        { i: "ProfileAvatarComponent", x: 0, y: 0, w: 4, h: 2 },
        { i: "PasswordResetComponent", x: 0, y: 2, w: 4, h: 2 },
        { i: "ProfilePageComponent", x: 4, y: 0, w: 8, h: 4 },
    ];
    let PermissionsLayout = [
        { i: "PermissionsComponent", x: 0, y: 0, w: 12, h: 6 },
    ];

    let BlockBalanceSheetLayout = [
        { i: "BlockBalanceSheetLayout", x: 0, y: 0, w: 12, h: 8 },
    ];

    let HouseBalanceSheetLayout = [
        { i: "HouseBalanceSheet", x: 0, y: 0, w: 12, h: 8 },
    ];

    let HouseDetailSheetLayout = [
        { i: "HouseDetailSheet", x: 0, y: 0, w: 4, h: 6 },
        { i: "HouseTenantsList", x: 4, y: 0, w: 8, h: 3 },
        { i: "HouseSalesGraph", x: 4, y: 3, w: 8, h: 3 }
    ];


    let GroupsTypeListLayout = [
        { i: "GroupsTypeListLayout", x: 0, y: 0, w: 12, h: 7 },
    ];

    let TaskListLayout = [
        { i: "TaskFilterComponent", x: 0, y: 2, w: 4, h: 3.8 },
        { i: "TaskListLayout", x: 4, y: 0, w: 8, h: 3.8 },
    ];

    let AllTaskListLayout = [
        { i: "AllTaskListLayout", x: 0, y: 0, w: 12, h: 5 },
    ];

    let AllTransactionsListLayout = [
        { i: "AllTransactionsListLayout", x: 0, y: 0, w: 12, h: 5 },
    ];

    let SocietyPageLayout = [
        { i: "SocietyForm", x: 0, y: 0, w: 4, h: 2.5 },
        { i: "SocietyAddress", x: 4, y: 0, w: 4, h: 2.5 },
        { i: "SocietyBankDetails", x: 0, y: 2, w: 4, h: 2.5 },
        { i: "SocietyEmail", x: 8, y: 0, w: 4, h: 2.5 },
        { i: "SocietyPhone", x: 4, y: 0, w: 4, h: 2.5 },
        { i: "SocietyLocation", x: 8, y: 0, w: 4, h: 2.5 },
    ];
    let DocumentsPageLayout = [
        { i: "FileManagementComponent", x: 0, y: 0, w: 12, h: 6 }
    ];
    return (
        <>
            <Routes>
                <Route path="/home" element={
                    <UserProvider>
                        <SchedulerProvider>
                            <WrapScreen>
                                <TileLayoutComponent
                                    defaultLayout={HomePageLayout}
                                    preferenceKey={"homePageLayout"} />
                            </WrapScreen>
                        </SchedulerProvider>
                    </UserProvider>
                } />
                <Route path="/societies" element={
                    <UserProvider>
                        <SocietyProvider>
                            <WrapScreen>
                                <TileLayoutComponent
                                    defaultLayout={SocietiesListLayout}
                                    preferenceKey={"societyLayout"} />
                            </WrapScreen>
                        </SocietyProvider>
                    </UserProvider>
                } />
                <Route path="/blocks" element={
                    <UserProvider>
                        <HouseProvider>
                            <BlockProvider>
                                <WrapScreen>
                                    <TileLayoutComponent
                                        defaultLayout={BlocksListLayout}
                                        preferenceKey={"blocksLayout"} />
                                </WrapScreen>
                            </BlockProvider>
                        </HouseProvider>
                    </UserProvider>
                } />
                <Route path="/house" element={
                    <UserProvider>
                        <HouseProvider>
                            <WrapScreen>
                                <TileLayoutComponent
                                    defaultLayout={HouseDetailSheetLayout}
                                    preferenceKey={"houseDetailLayout"} />
                            </WrapScreen>
                        </HouseProvider>
                    </UserProvider>
                } />
                <Route path="/houses" element={
                    <UserProvider>
                        <HouseProvider>
                            <WrapScreen>
                                <TileLayoutComponent
                                    defaultLayout={HousesListLayout}
                                    preferenceKey={"housesLayout"} />
                            </WrapScreen>
                        </HouseProvider>
                    </UserProvider>
                } />
                <Route path="/expenses" element={
                    <UserProvider>
                        <ExpenseProvider>
                            <WrapScreen>
                                <TileLayoutComponent
                                    defaultLayout={ExpensesListLayout}
                                    preferenceKey={"expensesLayout"} />
                            </WrapScreen>
                        </ExpenseProvider>
                    </UserProvider>
                } />
                <Route path="/users" element={
                    <UserProvider>
                        <ExpenseProvider>
                            <WrapScreen>
                                <TileLayoutComponent
                                    defaultLayout={UserListLayout}
                                    preferenceKey={"userListLayout"} />
                            </WrapScreen>
                        </ExpenseProvider>
                    </UserProvider>
                } />
                <Route path="/subscriptions" element={
                    <UserProvider>
                        <SubscriptionProvider>
                            <ExpenseProvider>
                                <WrapScreen>
                                    <TileLayoutComponent
                                        defaultLayout={SubscriptionsListLayout}
                                        preferenceKey={"subscriptionsListLayout"} />
                                </WrapScreen>
                            </ExpenseProvider>
                        </SubscriptionProvider>
                    </UserProvider>
                } />
                <Route path="/water-readings" element={
                    <UserProvider>
                        <WaterReadingsProvider>
                            <WrapScreen>
                                <TileLayoutComponent
                                    defaultLayout={WaterReadingsPageLayout}
                                    preferenceKey={"waterReadingsPageLayout"} />
                            </WrapScreen>
                        </WaterReadingsProvider>
                    </UserProvider>
                } />
                <Route path="/profile" element={
                    <UserProvider>
                        <WrapScreen>
                            <TileLayoutComponent
                                defaultLayout={ProfilePageLayout}
                                preferenceKey={"profilePageLayout"} />
                        </WrapScreen>
                    </UserProvider>
                } />
                <Route path="/permissions" element={
                    <UserProvider>
                        <WrapScreen>
                            <TileLayoutComponent
                                defaultLayout={PermissionsLayout}
                                preferenceKey={"permissionsLayout"} />
                        </WrapScreen>
                    </UserProvider>
                } />
                <Route path="/block-balance" element={
                    <UserProvider>
                        <WrapScreen>
                            <TileLayoutComponent
                                defaultLayout={BlockBalanceSheetLayout}
                                preferenceKey={"blockBalanceSheetLayout"} />
                        </WrapScreen>
                    </UserProvider>
                } />
                <Route path="/house-balance" element={
                    <UserProvider>
                        <WrapScreen>
                            <TileLayoutComponent
                                defaultLayout={HouseBalanceSheetLayout}
                                preferenceKey={"houseBalanceSheetLayout"} />
                        </WrapScreen>
                    </UserProvider>
                } />
                <Route path="/groups" element={
                    <UserProvider>
                        <GroupProvider>
                            <WrapScreen>
                                <TileLayoutComponent
                                    defaultLayout={GroupsTypeListLayout}
                                    preferenceKey={"groupsTypeListLayout"} />
                            </WrapScreen>
                        </GroupProvider>
                    </UserProvider>
                } />
                <Route path="/tasks" element={
                    <UserProvider>
                        <GroupProvider>
                            <WrapScreen>
                                <UserTaskProvider>
                                    <TileLayoutComponent
                                        defaultLayout={TaskListLayout}
                                        preferenceKey={"taskListLayout"} />
                                </UserTaskProvider>
                            </WrapScreen>
                        </GroupProvider>
                    </UserProvider>
                } />
                <Route path="/all-tasks" element={
                    <UserProvider>
                        <GroupProvider>
                            <WrapScreen>
                                <UserTaskProvider>
                                    <TileLayoutComponent
                                        defaultLayout={AllTaskListLayout}
                                        preferenceKey={"allTaskListLayout"} />
                                </UserTaskProvider>
                            </WrapScreen>
                        </GroupProvider>
                    </UserProvider>
                } />
                <Route path="/society" element={
                    <UserProvider>
                        <SocietyProvider>
                            <WrapScreen>
                                <UserTaskProvider>
                                    <TileLayoutComponent
                                        defaultLayout={SocietyPageLayout}
                                        preferenceKey={"societyPageLayout"} />
                                </UserTaskProvider>
                            </WrapScreen>
                        </SocietyProvider>
                    </UserProvider>
                } />
                <Route path="/settings" element={
                    <UserProvider>
                        <SocietyProvider>
                            <WrapScreen>
                                <WaterReadingsProvider>
                                    <HouseMaintenanceSettingsProvider>
                                        <TileLayoutComponent
                                            defaultLayout={SettingsPageLayout}
                                            preferenceKey={"settingsPageLayout"} />
                                    </HouseMaintenanceSettingsProvider>
                                </WaterReadingsProvider>
                            </WrapScreen>
                        </SocietyProvider>
                    </UserProvider>
                } />
                <Route path="/transactions" element={
                    <UserProvider>
                        <TransactionProvider>
                            <WrapScreen>
                                <TileLayoutComponent
                                    defaultLayout={AllTransactionsListLayout}
                                    preferenceKey={"transactionsListLayout"} />
                            </WrapScreen>
                        </TransactionProvider>
                    </UserProvider>
                } />
                <Route path="/documents" element={
                    <UserProvider>
                        <WrapScreen>
                            <TileLayoutComponent
                                defaultLayout={DocumentsPageLayout}
                                preferenceKey={"DocumentsPageLayout"} />
                        </WrapScreen>
                    </UserProvider>
                } />
            </Routes>
        </>
    );
}
