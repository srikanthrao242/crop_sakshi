import * as React from 'react';
import { styled } from '@mui/material/styles';
import Dialog from '@mui/material/Dialog';
import DialogTitle from '@mui/material/DialogTitle';
import DialogContent from '@mui/material/DialogContent';
import IconButton from '@mui/material/IconButton';
import CloseIcon from '@mui/icons-material/Close';
import { PropsWithChildren } from 'react';
import { DialogActions, Typography } from '@mui/material';

export interface IDialogProperties {
  title?: string | JSX.Element;
  icon?: JSX.Element;
  actions?: JSX.Element;
  open: boolean;
  height?: string;
  width?: string;
  fullScreen?: boolean;
  setOpen: React.Dispatch<React.SetStateAction<boolean>>;
}

const StyledDialog = styled(Dialog)<{ dialogWidth?: string; dialogHeight?: string }>(({ theme, dialogWidth, dialogHeight }) => ({
  '& .MuiDialog-paper': {
    borderRadius: theme.spacing(2),
    boxShadow: theme.shadows[5],
    overflow: 'hidden',
    width: dialogWidth || 'auto',   // Apply width from props or default to 'auto'
    height: dialogHeight || 'auto', // Apply height from props or default to 'auto'
    [theme.breakpoints.down('sm')]: {
      margin: theme.spacing(1),
      width: '100%',
      height: 'auto',
    },
  },
}));

const CloseButton = styled(IconButton)(({ theme }) => ({
  position: 'absolute',
  top: theme.spacing(1),
  right: theme.spacing(1),
  color: theme.palette.grey[500],
  '&:hover': {
    backgroundColor: theme.palette.grey[200],
  },
  [theme.breakpoints.down('sm')]: {
    top: theme.spacing(0.5),
    right: theme.spacing(0.5),
  },
}));

const DialogTitleStyled = styled(DialogTitle)(({ theme }) => ({
  display: 'flex',
  alignItems: 'center',
  justifyContent: 'space-between',
  padding: theme.spacing(2),
  borderBottom: `1px solid ${theme.palette.divider}`,
  [theme.breakpoints.down('sm')]: {
    flexDirection: 'column',
    alignItems: 'flex-start',
    padding: theme.spacing(1),
  },
}));

const TitleContent = styled('div')(({ theme }) => ({
  display: 'flex',
  alignItems: 'center',
  [theme.breakpoints.down('sm')]: {
    flexDirection: 'column',
    alignItems: 'flex-start',
  },
}));

const TitleText = styled(Typography)(({ theme }) => ({
  fontWeight: 500,
  [theme.breakpoints.down('sm')]: {
    fontSize: '1rem',
  },
}));

const DialogContentStyled = styled(DialogContent)(({ theme }) => ({
  padding: theme.spacing(2),
  [theme.breakpoints.down('sm')]: {
    padding: theme.spacing(1),
  },
}));

const DialogActionsStyled = styled(DialogActions)(({ theme }) => ({
  padding: theme.spacing(1),
  borderTop: `1px solid ${theme.palette.divider}`,
  [theme.breakpoints.down('sm')]: {
    padding: theme.spacing(0.5),
  },
}));

export default function WindowPopup(prop: PropsWithChildren<IDialogProperties>) {
  const handleClose = () => {
    prop.setOpen(false);
  };

  return (
    <StyledDialog
      fullScreen={prop.fullScreen}
      onClose={handleClose}
      aria-labelledby="customized-dialog-title"
      open={prop.open}
      dialogWidth={prop.width} // Pass width to the styled component
      dialogHeight={prop.height} // Pass height to the styled component
    >
      {prop.title && (
        <DialogTitleStyled id="customized-dialog-title">
          <TitleContent>
            {prop.title && <TitleText variant="h6">{prop.title}</TitleText>}
            {prop.icon && <div>{prop.icon}</div>}
          </TitleContent>
          <CloseButton aria-label="close" onClick={handleClose}>
            <CloseIcon />
          </CloseButton>
        </DialogTitleStyled>
      )}
      <DialogContentStyled dividers>
        {prop.children}
      </DialogContentStyled>
      <DialogActionsStyled>
        {prop.actions}
      </DialogActionsStyled>
    </StyledDialog>
  );
}
