import * as React from 'react';
import { styled, useTheme, Theme, CSSObject } from '@mui/material/styles';
import Box from '@mui/material/Box';
import MuiDrawer from '@mui/material/Drawer';
import List from '@mui/material/List';
import CssBaseline from '@mui/material/CssBaseline';
import Divider from '@mui/material/Divider';
import IconButton from '@mui/material/IconButton';
import ChevronLeftIcon from '@mui/icons-material/ChevronLeft';
import ChevronRightIcon from '@mui/icons-material/ChevronRight';
import ListItem from '@mui/material/ListItem';
import ListItemButton from '@mui/material/ListItemButton';
import ListItemIcon from '@mui/material/ListItemIcon';
import ListItemText from '@mui/material/ListItemText';
import SMSBar from './SmsBar';
import ShowForPermissionComponent from '../Utils/ShowForPermissionComponent';
import { Codes } from '../Utils/DictionaryCodes';
import { useNavigate } from 'react-router';
import GenerateBillingForm from '../Billing/GenerateBillingForm';
import WindowPopup from '../Window/WindowPopup';

import { MdOutlineGroupWork, MdShoppingCart, MdOutlineVerifiedUser } from 'react-icons/md';
import { FaUsers, FaTasks, FaBalanceScale } from 'react-icons/fa';
import { IoSettings } from "react-icons/io5";
import { RiLayoutGridFill } from 'react-icons/ri';
import { GiHouse, GiPayMoney } from 'react-icons/gi';
import { AiOutlineDollarCircle } from 'react-icons/ai';
import { IoWaterSharp } from 'react-icons/io5';
import { HiOutlineUsers } from 'react-icons/hi';
import { BiCoinStack, BiBuildings } from 'react-icons/bi';
import { FaExchangeAlt, FaHome, FaFileAlt } from 'react-icons/fa';
import { Tooltip } from '@mui/material';


const drawerWidth = 240;

const openedMixin = (theme: Theme): CSSObject => ({
  width: drawerWidth,
  transition: theme.transitions.create('width', {
    easing: theme.transitions.easing.sharp,
    duration: theme.transitions.duration.enteringScreen,
  }),
  overflowX: 'hidden',
});

const closedMixin = (theme: Theme): CSSObject => ({
  transition: theme.transitions.create('width', {
    easing: theme.transitions.easing.sharp,
    duration: theme.transitions.duration.leavingScreen,
  }),
  overflowX: 'hidden',
  width: `calc(${theme.spacing(7)} + 0px)`,
  [theme.breakpoints.up('sm')]: {
    width: `calc(${theme.spacing(8)} + 0px)`,
  },
});

const DrawerHeader = styled('div')(({ theme }) => ({
  display: 'flex',
  alignItems: 'center',
  justifyContent: 'flex-end',
  padding: theme.spacing(0, 1),
  // necessary for content to be below app bar
  ...theme.mixins.toolbar,
}));

const Drawer = styled(MuiDrawer, { shouldForwardProp: (prop) => prop !== 'open' })(
  ({ theme, open }) => ({
    width: drawerWidth,
    flexShrink: 0,
    whiteSpace: 'nowrap',
    boxSizing: 'border-box',
    ...(open && {
      ...openedMixin(theme),
      '& .MuiDrawer-paper': openedMixin(theme),
    }),
    ...(!open && {
      ...closedMixin(theme),
      '& .MuiDrawer-paper': closedMixin(theme),
    })
  }),
);

export interface SMSAppBarProps extends React.PropsWithChildren {
}

export default function SMSAppBar(props: SMSAppBarProps) {
  const theme = useTheme();
  const navigate = useNavigate()
  const [open, setOpen] = React.useState(false);
  const [generateBill, setGenerateBill] = React.useState(false);

  const handleDrawerOpen = () => {
    setOpen(!open);
  };

  const handleDrawerClose = () => {
    setOpen(false);
  };

  const iconSize = 25;  // You can adjust this size to any value you prefer

  const drawerItems = [
    { text: 'Societies', icon: <MdOutlineGroupWork size={iconSize} />, link: '/dashboard/societies', permissions: [Codes.WM_SOCIETY_VIEW, Codes.WM_SOCIETY_EDIT] },
    { text: 'Society', icon: <BiBuildings size={iconSize} />, link: '/dashboard/society', permissions: [Codes.WM_VIEW_OWN_SOCIETY] },
    { text: 'Documents', icon: <FaFileAlt size={iconSize} />, link: '/dashboard/documents', permissions: [Codes.WM_VIEW_DOCUMENT] },
    { text: 'Users', icon: <FaUsers size={iconSize} />, link: '/dashboard/users', permissions: [Codes.WM_VIEW_USER] },
    { text: 'Blocks', icon: <RiLayoutGridFill size={iconSize} />, link: '/dashboard/blocks', permissions: [Codes.WM_VIEW_BLOCK] },
    { text: 'Houses', icon: <GiHouse size={iconSize} />, link: '/dashboard/houses', permissions: [Codes.WM_VIEW_HOUSE] },
    { text: 'Expenses', icon: <AiOutlineDollarCircle size={iconSize} />, link: '/dashboard/expenses', permissions: [Codes.WM_VIEW_EXPENSES] },
    { text: 'Subscriptions', icon: <MdShoppingCart size={iconSize} />, link: '/dashboard/subscriptions', permissions: [Codes.WM_VIEW_SUBSCRIPTIONS] },
    { text: 'Water Readings', icon: <IoWaterSharp size={iconSize} />, link: '/dashboard/water-readings', permissions: [Codes.WM_VIEW_WATER_SETTINGS] },
    { text: 'Permissions', icon: <MdOutlineVerifiedUser size={iconSize} />, link: '/dashboard/permissions', permissions: [Codes.WM_VIEW_PERMISSIONS, Codes.WM_EDIT_PERMISSIONS] },
    { text: 'Groups', icon: <HiOutlineUsers size={iconSize} />, link: '/dashboard/groups', permissions: [Codes.WM_VIEW_DICTIONARY, Codes.WM_EDIT_DICTIONARY] },
    { text: 'House', icon: <FaHome size={iconSize} />, link: '/dashboard/house', permissions: [Codes.WM_VIEW_OWN_HOUSE] },
    { text: 'Tasks', icon: <FaTasks size={iconSize} />, link: '/dashboard/tasks', permissions: [Codes.WM_VIEW_USER_TASK] },
    { text: 'Generate Bills', icon: <GiPayMoney size={iconSize} />, action: () => setGenerateBill(!generateBill), permissions: [Codes.WM_EDIT_BILLING] },
    { text: 'Block Balance', icon: <BiCoinStack size={iconSize} />, link: '/dashboard/block-balance', permissions: [Codes.WM_VIEW_BILLING] },
    { text: 'House Balance', icon: <FaBalanceScale size={iconSize} />, link: '/dashboard/house-balance', permissions: [Codes.WM_VIEW_BILLING] },
    { text: 'Transactions', icon: <FaExchangeAlt size={iconSize} />, link: '/dashboard/transactions', permissions: [Codes.WM_VIEW_TRANSACTION, Codes.WM_EDIT_TRANSACTION] },
    { text: 'Settings', icon: <IoSettings size={iconSize} />, link: '/dashboard/settings', permissions: [Codes.WM_VIEW_WATER_SETTINGS] },
  ];

  return (
    <Box sx={{ display: 'flex' }}>
      <CssBaseline />
      <SMSBar open={open} handleDrawerOpen={handleDrawerOpen}></SMSBar>
      <Drawer variant="permanent" open={open}>
        <DrawerHeader>
          <IconButton onClick={handleDrawerClose}>
            {theme.direction === 'rtl' ? <ChevronRightIcon /> : <ChevronLeftIcon />}
          </IconButton>
        </DrawerHeader>
        <Divider />
        <List>
          {/* Drawer Items */}
          {drawerItems.map((item, index) => (
            <ShowForPermissionComponent key={index} permissions={item.permissions}>
              <Tooltip title={item.text} key={index} arrow>
                <ListItem key={index} disablePadding sx={{ display: 'block' }} onClick={() => item.link ? navigate(item.link) : item.action?.()}>
                  <ListItemButton
                    sx={{
                      minHeight: 48,
                      justifyContent: open ? 'initial' : 'center',
                      px: 2.5,
                    }}
                  >
                    <ListItemIcon
                      sx={{
                        minWidth: 0,
                        mr: open ? 3 : 'auto',
                        justifyContent: 'center',
                      }}
                    >
                      {item.icon}
                    </ListItemIcon>
                    <ListItemText primary={item.text} sx={{ opacity: open ? 1 : 0 }} />
                  </ListItemButton>
                </ListItem>
              </Tooltip>
            </ShowForPermissionComponent>
          ))}
        </List>
      </Drawer>
      <Box component="main" sx={{ flexGrow: 1 }}>
        <DrawerHeader />
        <div style={{ height: '100vh' }}>
          {props.children}
        </div>
      </Box>
      <ShowForPermissionComponent permissions={[Codes.WM_EDIT_BILLING]}>
        {
          generateBill && <WindowPopup width="70%" open={generateBill} setOpen={setGenerateBill}>
            <GenerateBillingForm setAssignPopup={setGenerateBill}  ></GenerateBillingForm>
          </WindowPopup>
        }
      </ShowForPermissionComponent>
    </Box>
  );
}