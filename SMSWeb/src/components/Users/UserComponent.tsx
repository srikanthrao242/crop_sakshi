import * as React from 'react';
import Tabs from '@mui/material/Tabs';
import Tab from '@mui/material/Tab';
import Box from '@mui/material/Box';
import UpdateUserForm from './UpdateUserForm';
import AddressForm from './AddressForm';
import EmailForm from './EmailForm';
import PhoneForm from './PhoneForm';
import PermissionUpdateForm from './PermissionUpdateForm';

interface TabPanelProps {
  children?: React.ReactNode;
  index: number;
  value: number;
}

function CustomTab(props: TabPanelProps) {
  const { children, value, index, ...other } = props;

  return (
    <div
      role="tabpanel"
      hidden={value !== index}
      id={`simple-tabpanel-${index}`}
      aria-labelledby={`simple-tab-${index}`}
      {...other}
    >
      {value === index && (
        <Box sx={{ p: 3 }}>
          {children}
        </Box>
      )}
    </div>
  );
}

function a11yProps(index: number) {
  return {
    id: `simple-tab-${index}`,
    'aria-controls': `simple-tabpanel-${index}`,
  };
}

interface AddUserFormProps {
  setEditPopup?: React.Dispatch<React.SetStateAction<boolean>>
}

const UserComponent: React.FC<AddUserFormProps> = ({ setEditPopup }) => {
  const [value, setValue] = React.useState(0);

  const handleChange = (event: React.SyntheticEvent, newValue: number) => {
    setValue(newValue);
  };

  return (
    <Box sx={{ width: '100%' }}>
      <Box sx={{ borderBottom: 1, borderColor: 'divider' }}>
        <Tabs
          value={value}
          onChange={handleChange}
          aria-label="basic tabs example"
          variant="scrollable"
          scrollButtons="auto"
          allowScrollButtonsMobile
        >
          <Tab label="User Info" {...a11yProps(0)} />
          <Tab label="Address" {...a11yProps(1)} />
          <Tab label="Email" {...a11yProps(2)} />
          <Tab label="Phone" {...a11yProps(3)} />
          <Tab label="Permissions" {...a11yProps(4)} />
        </Tabs>
      </Box>
      <CustomTab value={value} index={0}>
        <UpdateUserForm setEditPopup={setEditPopup} />
      </CustomTab>
      <CustomTab value={value} index={1}>
        <AddressForm />
      </CustomTab>
      <CustomTab value={value} index={2}>
        <EmailForm />
      </CustomTab>
      <CustomTab value={value} index={3}>
        <PhoneForm />
      </CustomTab>
      <CustomTab value={value} index={4}>
        <PermissionUpdateForm />
      </CustomTab>
    </Box>
  );
}

export default UserComponent;
