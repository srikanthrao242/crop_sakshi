import React, { useEffect, useState } from 'react';
import { Grid, Button, Typography, Box, Paper } from '@mui/material';
import { IAddContactEmailReq, IContactsTo, ISocietyContact, ISocietyContactEmail, IUpdateContactEmailReq } from '../../../api/Payload';
import { Codes } from '../../Utils/DictionaryCodes';
import GridForm, { GridTitleProp, GridInnerItemProp } from '../../Form/GridForm';
import { FormInputFieldProps } from '../../Form/FormInputField';
import { FormProvider, useForm } from 'react-hook-form';
import { useSociety } from '../../../context/SocietyContext';
import { ContactEmailActions } from '../../../api/actions/ContactEmailActions';
import { SocietyActions } from '../../../api/actions/SocietyActions';

interface EmailEditFormProps {
    initialData?: ISocietyContactEmail;
}

const EmailsForm: React.FC<EmailEditFormProps> = ({ initialData }) => {
    const societyContext = useSociety();

    const formData = useForm<ISocietyContactEmail>({
        defaultValues: initialData,
    });

    const handleRemoveEmail = () => {
        const isContactEmailId = initialData?.emailId;
        if (societyContext.editSocietyContext?.id && isContactEmailId) {
            ContactEmailActions.Delete({ contactsTo: { society: societyContext.editSocietyContext?.id, type: 'SocietyContact' } as ISocietyContact, id: isContactEmailId }).then(() => {
                SocietyActions.GetSocietyListFilter({}, 10, 0, { id: societyContext.editSocietyContext?.id }).then((res) => {
                    if (res.payload && res.payload.length > 0) {
                        societyContext.setEditSocietyContext(res.payload[0]);
                    }
                });
            });
        }
    };

    const handleUpdateEmail = () => {
        const isContactEmailId = initialData?.emailId;
        const currentEmail = formData.getValues();
        if (societyContext.editSocietyContext?.id && currentEmail.dictEmailTypeId && currentEmail.email) {
            const payload = {
                id: isContactEmailId,
                contactsTo: { society: societyContext.editSocietyContext?.id, type: 'SocietyContact' } as IContactsTo,
                dictEmailTypeId: currentEmail.dictEmailTypeId,
                email: currentEmail.email,
                isPrimary: currentEmail.isPrimary || false
            };

            if (isContactEmailId) {
                ContactEmailActions.Update(payload as IUpdateContactEmailReq).then(() => {
                    refreshSocietyContext();
                });
            } else {
                ContactEmailActions.Add(payload as IAddContactEmailReq).then(() => {
                    refreshSocietyContext();
                });
            }
        }
    };

    const refreshSocietyContext = () => {
        if (societyContext.editSocietyContext?.id) {
            SocietyActions.GetSocietyListFilter({}, 10, 0, { id: societyContext.editSocietyContext?.id }).then((res) => {
                if (res.payload && res.payload.length > 0) {
                    societyContext.setEditSocietyContext(res.payload[0]);
                }
            });
        }
    };

    const formDataProp: FormInputFieldProps<ISocietyContactEmail>[] = [
        { label: 'Email Address', name: 'email', registerName: `email` as const, type: 'text', value: initialData?.email, gridItem: { xs: 12 } },
        {
            label: 'Email Type',
            name: 'dictEmailTypeId',
            registerName: `emailType` as const,
            dictionaryDropdownProps: {
                onChange: (v) => { formData.setValue("dictEmailTypeId", v.id); return null },
                valueId: initialData?.dictEmailTypeId,
                code: Codes.WM_CONTACT_EMAIL,
                label: 'Email Type'
            },
            gridItem: { xs: 12, sm: 12 }
        },
        {
            label: 'Primary Email',
            name: 'isPrimary',
            registerName: `isPrimary` as const,
            type: 'checkbox',
            value: initialData?.isPrimary || false,
            gridItem: { xs: 12, sm: 12 },
        }
    ];

    const gridTitle: GridTitleProp = {
        title: '',
        xs: 12,
        sm: 12,
        variant: 'h6',
    };

    const innerOtherItems = () => {
        return (
            <>
                <Grid item xs={12} sm={6}>
                    <Button variant="outlined" color="error" onClick={handleRemoveEmail}>
                        Remove Email
                    </Button>
                </Grid>
                {societyContext.editSocietyContext?.id && (
                    <Grid item xs={12} sm={6}>
                        <Button variant="contained" color="primary" onClick={handleUpdateEmail}>
                            {initialData?.emailId ? 'Update Email' : 'Add Email'}
                        </Button>
                    </Grid>
                )}
            </>
        );
    };

    const gridInnerItem: GridInnerItemProp = {
        xs: 12,
        spacing: 2,
        otherItems: [innerOtherItems()],
    };

    return (
        <FormProvider {...formData}>
            <form>
                <GridForm items={[formDataProp]} xs={12} spacing={2} title={gridTitle} innerItem={gridInnerItem} />
            </form>
        </FormProvider>
    );
};

const EmailEditForm: React.FC = () => {
    const societyContext = useSociety();

    const [emails, setEmails] = useState<ISocietyContactEmail[]>([]);

    useEffect(() => {
        if (societyContext.editSocietyContext?.contactEmail) setEmails(societyContext.editSocietyContext?.contactEmail);
    }, [societyContext.editSocietyContext?.contactEmail]);

    const handleAddEmails = () => {
        setEmails([
            ...emails,
            {
                email: '',
                dictEmailTypeId: '',
                isPrimary: emails.length === 0,
            },
        ]);
    };

    return (
        <>
            <Box
                sx={{
                    padding: 1,
                    maxHeight: '750px', // Set a fixed or maximum height for the Box
                    overflowY: 'auto',  // Enable vertical scrolling
                    overflowX: 'hidden' // Optionally hide horizontal scrolling if not needed
                }}
            >
                {emails.map((v, index) => (
                    <EmailsForm key={index} initialData={v} />
                ))}
                <Box sx={{ textAlign: 'center', marginTop: 2 }}>
                    <Button variant="contained" onClick={handleAddEmails}>
                        Add New Email
                    </Button>
                </Box>
            </Box>
        </>
    );
};

export default EmailEditForm;
