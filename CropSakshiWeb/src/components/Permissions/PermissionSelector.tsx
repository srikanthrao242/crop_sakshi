import React, { useState } from 'react';
import {
  IconButton,
  Grid,
  Button,
  Box,
  Divider,
  Chip,
} from '@mui/material';
import RemoveIcon from '@mui/icons-material/Remove';
import AddIcon from '@mui/icons-material/Add';
import { IPermissionGroup } from '../../api/Payload';
import DictionaryDropdown from '../DropDown/DictionaryDropdown';
import { Codes } from '../Utils/DictionaryCodes';
import { PermissionsActions } from '../../api/actions/PermissionsActions';
import { IDictionary } from '../../api/Schema';

const PermissionSelector: React.FC = () => {
  const [permissionGroups, setPermissionGroups] = useState<IPermissionGroup>();
  const [selectedGroup, setSelectedGroup] = useState<IDictionary | null>(null);
  const [selectedAddPermissions, setSelectedAddPermissions] = useState<IDictionary>();


  React.useEffect(() => {
    PermissionsActions.GetPermissions({ code: selectedGroup?.code }).then((res) => {
      if (res.payload && res.payload.length > 0)
        setPermissionGroups(res.payload[0]);
    });
  }, [selectedGroup]);

  const handleAddPermission = () => {
    if (selectedAddPermissions && selectedAddPermissions.id && selectedGroup && selectedGroup.id) {
      PermissionsActions.AddPermissions({
        permissionId: selectedAddPermissions.id,
        permissionGroupId: selectedGroup.id,
      }).then(() => {
        PermissionsActions.GetPermissions({ code: selectedGroup?.code }).then((res) => {
          if (res.payload && res.payload.length > 0)
            setPermissionGroups(res.payload[0]);
        });
      });
    }
  };

  const handleRemovePermission = (permissionId: string) => {
    if (selectedGroup && selectedGroup.id) {
      PermissionsActions.RemovePermissions({
        permissionId: permissionId,
        permissionGroupId: selectedGroup.id,
      }).then(() => {
        PermissionsActions.GetPermissions({ code: selectedGroup?.code }).then((res) => {
          if (res.payload && res.payload.length > 0)
            setPermissionGroups(res.payload[0]);
        });
      });
    }
  };

  return (
    <div style={{ padding: 20, width: "100%" }}>
      <Grid container sx={{ gap: 2 }}>
        {/* Permission Group Selector */}
        <Grid item xs={12} sm={4}>
          <DictionaryDropdown
            label='Select Permission Group'
            onChange={(v) => {
              setSelectedGroup(v);
              return null;
            }}
            code={Codes.WM_PERMISSION_GROUP}
          />
        </Grid>

        {/* Permission Selector */}
        <Grid item xs={12} sm={4}>
          <DictionaryDropdown
            label='Select Permission'
            onChange={(v) => {
              setSelectedAddPermissions(v);
              return null;
            }}
            code={Codes.WM_PERMISSION}
          />
        </Grid>

        {/* Add Button */}
        <Grid item xs={12} sm={2} alignItems="center">
          <Button
            variant="contained"
            color="primary"
            startIcon={<AddIcon />}
            onClick={handleAddPermission}
            fullWidth
          >
            Add
          </Button>
        </Grid>
        <Grid item xs={12} sm={12} alignItems="center">
          <Divider>
            <Chip label="Existing Permissions" size="small" />
          </Divider>
        </Grid>


        {/* Selected Permissions */}
        {permissionGroups && (
          <Grid item xs={12} sm={12}>
            <Box
              sx={{
                display: 'flex',
                flexWrap: 'wrap',
                gap: 1,
                overflowX: 'auto',
                maxHeight: '550px'
              }}
            >
              {permissionGroups.permissions.map((permission) => (
                <Button
                  key={permission.id}
                  variant="outlined"
                  endIcon={
                    <IconButton
                      color="error"
                      size="small"
                      onClick={() => handleRemovePermission(permission.id)}
                    >
                      <RemoveIcon />
                    </IconButton>
                  }
                  sx={{
                    whiteSpace: 'nowrap',
                  }}
                >
                  {permission.displayName}
                </Button>
              ))}
            </Box>
          </Grid>
        )}
      </Grid>
    </div>);
};

export default PermissionSelector;
