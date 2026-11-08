import * as React from 'react';
import { styled, alpha } from '@mui/material/styles';
import MuiAppBar, { AppBarProps as MuiAppBarProps } from '@mui/material/AppBar';
import Box from '@mui/material/Box';
import Toolbar from '@mui/material/Toolbar';
import IconButton from '@mui/material/IconButton';
import Typography from '@mui/material/Typography';
import InputBase from '@mui/material/InputBase';
import Badge from '@mui/material/Badge';
import MenuItem from '@mui/material/MenuItem';
import Menu from '@mui/material/Menu';
import MenuIcon from '@mui/icons-material/Menu';
import SearchIcon from '@mui/icons-material/Search';
import MailIcon from '@mui/icons-material/Mail';
import MoreIcon from '@mui/icons-material/MoreVert';
import HomeIcon from '@mui/icons-material/Home';
import { useAuth } from '../../context/AuthContext';
import { useNavigate } from 'react-router';
import { Avatar } from '@mui/material';
import ShowForPermissionComponent from '../Utils/ShowForPermissionComponent';
import WindowPopup from '../Window/WindowPopup';
import Chat from '../Chat/Chat';
import NotificationsComponent from '../Websocket/NotificationsComponent';

const drawerWidth = 240;

const Search = styled('div')(({ theme }) => ({
  position: 'relative',
  borderRadius: theme.shape.borderRadius,
  backgroundColor: alpha(theme.palette.common.white, 0.15),
  '&:hover': {
    backgroundColor: alpha(theme.palette.common.white, 0.25),
  },
  marginRight: theme.spacing(2),
  marginLeft: 0,
  width: '100%',
  [theme.breakpoints.up('sm')]: {
    marginLeft: theme.spacing(3),
    width: 'auto',
  },
}));

const SearchIconWrapper = styled('div')(({ theme }) => ({
  padding: theme.spacing(0, 2),
  height: '100%',
  position: 'absolute',
  pointerEvents: 'none',
  display: 'flex',
  alignItems: 'center',
  justifyContent: 'center',
}));

const StyledInputBase = styled(InputBase)(({ theme }) => ({
  color: 'inherit',
  '& .MuiInputBase-input': {
    padding: theme.spacing(1, 1, 1, 0),
    // vertical padding + font size from searchIcon
    paddingLeft: `calc(1em + ${theme.spacing(4)})`,
    transition: theme.transitions.create('width'),
    width: '100%',
    [theme.breakpoints.up('md')]: {
      width: '20ch',
    },
  },
}));



interface AppBarProps extends MuiAppBarProps {
  open?: boolean;
}

const AppBar = styled(MuiAppBar, {
  shouldForwardProp: (prop) => prop !== 'open',
})<AppBarProps>(({ theme, open }) => ({
  zIndex: theme.zIndex.drawer + 1,
  transition: theme.transitions.create(['width', 'margin'], {
    easing: theme.transitions.easing.sharp,
    duration: theme.transitions.duration.leavingScreen,
  }),
  ...(open && {
    marginLeft: drawerWidth,
    width: `calc(100% - ${drawerWidth}px)`,
    transition: theme.transitions.create(['width', 'margin'], {
      easing: theme.transitions.easing.sharp,
      duration: theme.transitions.duration.enteringScreen,
    }),
  }),
}));

export interface SMSBarProps extends React.PropsWithChildren {
  open: boolean;
  handleDrawerOpen: () => void;
}

export const searchNavigations = [
  '/dashboard/societies',
  '/dashboard/society',
  '/dashboard/users',
  '/dashboard/blocks',
  '/dashboard/houses',
  '/dashboard/expenses',
  '/dashboard/subscriptions',
  '/dashboard/water-readings',
  '/dashboard/permissions',
  '/dashboard/groups',
  '/dashboard/tasks',
  '/dashboard/all-tasks',
  '/dashboard/block-balance',
  '/dashboard/house-balance',
  '/dashboard/transactions',
  '/dashboard/settings',
  '/dashboard/profile',
  '/dashboard/home'
]

export default function SMSBar(props: SMSBarProps) {
  const auth = useAuth()
  const navigate = useNavigate()
  const [anchorEl, setAnchorEl] = React.useState<null | HTMLElement>(null);
  const [searchQuery, setSearchQuery] = React.useState('');
  const [mobileMoreAnchorEl, setMobileMoreAnchorEl] =
    React.useState<null | HTMLElement>(null);

  const isMenuOpen = Boolean(anchorEl);
  const isMobileMenuOpen = Boolean(mobileMoreAnchorEl);

  const [chatOpen, setChatOpen] = React.useState<boolean>(false)

  const handleProfileMenuOpen = (event: React.MouseEvent<HTMLElement>) => {
    setAnchorEl(event.currentTarget);
  };

  const handleMobileMenuClose = () => {
    setMobileMoreAnchorEl(null);
  };

  const handleMenuClose = () => {
    setAnchorEl(null);
    handleMobileMenuClose();
  };

  const handleProfileMenu = () => {
    setAnchorEl(null);
    handleMobileMenuClose();
    navigate("/dashboard/profile")
  };

  const handleLogout = () => {
    setAnchorEl(null);
    handleMobileMenuClose();
    auth.logout()
  };

  const handleMobileMenuOpen = (event: React.MouseEvent<HTMLElement>) => {
    setMobileMoreAnchorEl(event.currentTarget);
  };

  const handleSearch = () => {
    if (searchQuery.trim()) {
      const matchedNavigation = searchNavigations.find(path =>
        path.toLowerCase().includes(searchQuery.trim().toLowerCase())
      );

      // If a match is found, navigate to the corresponding path
      if (matchedNavigation) {
        navigate(matchedNavigation);
      }
      setSearchQuery("")
    }
  }

  const menuId = 'primary-search-account-menu';
  const renderMenu = (
    <Menu
      anchorEl={anchorEl}
      anchorOrigin={{
        vertical: 'top',
        horizontal: 'right',
      }}
      id={menuId}
      keepMounted
      transformOrigin={{
        vertical: 'top',
        horizontal: 'right',
      }}
      open={isMenuOpen}
      onClose={handleMenuClose}
    >
      <MenuItem onClick={handleProfileMenu}>Profile</MenuItem>
      <MenuItem onClick={handleLogout}>Logout</MenuItem>
    </Menu>
  );

  const mobileMenuId = 'primary-search-account-menu-mobile';

  const renderMobileMenu = (
    <Menu
      anchorEl={mobileMoreAnchorEl}
      anchorOrigin={{
        vertical: 'top',
        horizontal: 'right',
      }}
      id={mobileMenuId}
      keepMounted
      transformOrigin={{
        vertical: 'top',
        horizontal: 'right',
      }}
      open={isMobileMenuOpen}
      onClose={handleMobileMenuClose}
    >
      {/* Home Menu Item */}
      <MenuItem>
        <Box sx={{ display: 'flex', flexDirection: 'row', alignItems: 'center' }}>
          <IconButton
            size="large"
            aria-label="go to home"
            color="inherit"
            onClick={() => navigate("/dashboard/home")}
            sx={{ mr: 1 }}  // Margin to the right of the icon
          >
            <Badge>
              <HomeIcon />
            </Badge>
          </IconButton>
          <Typography variant="body2" sx={{ textAlign: 'left' }}>
            Home
          </Typography>
        </Box>
      </MenuItem>

      {/* Messages Menu Item 
      <MenuItem>
        <Box sx={{ display: 'flex', flexDirection: 'row', alignItems: 'center' }}>
          <IconButton
            size="large"
            aria-label="show 4 new mails"
            color="inherit"
            onClick={() => setChatOpen(!chatOpen)}
            sx={{ mr: 1 }}  // Margin to the right of the icon
          >
            <Badge badgeContent={4} color="error">
              <MailIcon />
            </Badge>
          </IconButton>
          <Typography variant="body2" sx={{ textAlign: 'left' }}>
            Messages
          </Typography>
        </Box>
      </MenuItem>*/}

      {/* Notifications Menu Item */}
      <MenuItem>
        <Box sx={{ display: 'flex', flexDirection: 'row', alignItems: 'center' }}>
          <NotificationsComponent />
        </Box>
      </MenuItem>

      {/* Profile Menu Item */}
      <MenuItem onClick={handleProfileMenuOpen}>
        <Box sx={{ display: 'flex', flexDirection: 'row', alignItems: 'center' }}>
          <IconButton
            size="large"
            aria-label="account of current user"
            aria-controls="primary-search-account-menu"
            aria-haspopup="true"
            color="inherit"
            sx={{ mr: 1 }}  // Margin to the right of the icon
          >
            <Avatar src={auth.profileImg || ''} />
          </IconButton>
          <Typography variant="body2" sx={{ textAlign: 'left' }}>
            Profile
          </Typography>
        </Box>
      </MenuItem>
    </Menu>
  );


  return (<>
    <AppBar position="fixed">
      <Toolbar>
        <IconButton
          color="inherit"
          aria-label="open drawer"
          onClick={props.handleDrawerOpen}
          edge="start"
          sx={{
            marginRight: 5,
          }}
        >
          <MenuIcon />
        </IconButton>
        <Typography
          variant="h6"
          noWrap
          component="div"
          onClick={() => navigate("/dashboard/home")}
          sx={{ display: { xs: 'none', sm: 'block' } }}
        >
          SMS
        </Typography>
        <Search>
          <SearchIconWrapper>
            <SearchIcon />
          </SearchIconWrapper>
          <StyledInputBase
            placeholder="Search…"
            inputProps={{ 'aria-label': 'search' }}
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            onKeyPress={(e) => {
              if (e.key === 'Enter') {
                handleSearch();
              }
            }}
          />
        </Search>
        <Box sx={{ flexGrow: 1 }} />
        <Box sx={{ display: { xs: 'none', md: 'flex' } }}>
          {/*<IconButton size="large" aria-label="show 4 new mails" color="inherit" onClick={() => setChatOpen(!chatOpen)}>
            <Badge badgeContent={4} color="error">
              <MailIcon />
            </Badge>
          </IconButton>*/}
          <IconButton
            size="large"
            aria-label="show 17 new notifications"
            color="inherit"
          >
            <NotificationsComponent />
          </IconButton>
          <IconButton
            size="large"
            edge="end"
            aria-label="account of current user"
            aria-controls={menuId}
            aria-haspopup="true"
            onClick={handleProfileMenuOpen}
            color="inherit"
          >
            <Avatar src={auth.profileImg || ''} />
          </IconButton>
        </Box>
        <Box sx={{ display: { xs: 'flex', md: 'none' } }}>
          <IconButton
            size="large"
            aria-label="show more"
            aria-controls={mobileMenuId}
            aria-haspopup="true"
            onClick={handleMobileMenuOpen}
            color="inherit"
          >
            <MoreIcon />
          </IconButton>
        </Box>
      </Toolbar>
    </AppBar>
    {renderMobileMenu}
    {renderMenu}
    <ShowForPermissionComponent permissions={[]}>
      {
        chatOpen && <WindowPopup title={<Typography
          variant="h6"
          noWrap
          sx={{ flexGrow: 1, overflow: "hidden" }}>
          {auth.society?.title || "Society"}
        </Typography>} width="90%" height="83%" open={chatOpen} setOpen={setChatOpen}>
          <Chat></Chat>
        </WindowPopup>
      }
    </ShowForPermissionComponent>
  </>
  );
}
