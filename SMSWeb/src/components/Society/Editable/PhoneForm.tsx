import React, { useEffect, useState } from 'react';
import { Grid, Button, Box } from '@mui/material';
import { IAddContactPhoneReq, IContactsTo, ISocietyContact, ISocietyContactPhone, IUpdateContactPhoneReq } from '../../../api/Payload';
import { Codes } from '../../Utils/DictionaryCodes';
import GridForm, { GridTitleProp, GridInnerItemProp } from '../../Form/GridForm';
import { FormInputFieldProps } from '../../Form/FormInputField';
import { FormProvider, useForm } from 'react-hook-form';
import { useSociety } from '../../../context/SocietyContext';
import { ContactPhoneActions } from '../../../api/actions/ContactPhoneActions';
import { SocietyActions } from '../../../api/actions/SocietyActions';

interface PhoneEditFormProps {
    initialData?: ISocietyContactPhone;
}

const PhonesForm: React.FC<PhoneEditFormProps> = ({ initialData }) => {
    const societyContext = useSociety();

    const formData = useForm<ISocietyContactPhone>({
        defaultValues: initialData,
    });

    const handleRemovePhone = () => {
        const isContactPhoneId = initialData?.phoneId;
        if (societyContext.editSocietyContext?.id && isContactPhoneId) {
            ContactPhoneActions.Delete({ contactsTo: { society: societyContext.editSocietyContext?.id, type: 'SocietyContact' } as ISocietyContact, id: isContactPhoneId }).then(() => {
                SocietyActions.GetSocietyListFilter({}, 10, 0, { id: societyContext.editSocietyContext?.id }).then((res) => {
                    if (res.payload && res.payload.length > 0) {
                        societyContext.setEditSocietyContext(res.payload[0]);
                    }
                });
            });
        }
    };

    const handleUpdatePhone = () => {
        const isContactPhoneId = initialData?.phoneId;
        const currentPhone = formData.getValues();
        if (societyContext.editSocietyContext?.id && currentPhone.dictPhoneTypeId && currentPhone.phone) {
            const payload = {
                id: isContactPhoneId,
                contactsTo: { society: societyContext.editSocietyContext?.id, type: 'SocietyContact' } as IContactsTo,
                dictPhoneTypeId: currentPhone.dictPhoneTypeId,
                phone: currentPhone.phone,
                isPrimary: currentPhone.isPrimary || false
            };

            if (isContactPhoneId) {
                ContactPhoneActions.Update(payload as IUpdateContactPhoneReq).then(() => {
                    refreshSocietyContext();
                });
            } else {
                ContactPhoneActions.Add(payload as IAddContactPhoneReq).then(() => {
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

    const formDataProp: FormInputFieldProps<ISocietyContactPhone>[] = [
        { label: 'Phone Address', name: 'phone', registerName: `phone` as const, type: 'text', value: initialData?.phone, gridItem: { xs: 12 } },
        {
            label: 'Phone Type',
            name: 'dictPhoneTypeId',
            registerName: `phoneType` as const,
            dictionaryDropdownProps: {
                onChange: (v) => { formData.setValue("dictPhoneTypeId", v.id); return null },
                valueId: initialData?.dictPhoneTypeId,
                code: Codes.WM_CONTACT_PHONE,
                label: 'Phone Type'
            },
            gridItem: { xs: 12, sm: 12 }
        },
        {
            label: 'Primary Phone',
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
                    <Button variant="outlined" color="error" onClick={handleRemovePhone}>
                        Remove Phone
                    </Button>
                </Grid>
                {societyContext.editSocietyContext?.id && (
                    <Grid item xs={12} sm={6}>
                        <Button variant="contained" color="primary" onClick={handleUpdatePhone}>
                            {initialData?.phoneId ? 'Update Phone' : 'Add Phone'}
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

const PhoneEditForm: React.FC = () => {
    const societyContext = useSociety();

    const [phones, setPhones] = useState<ISocietyContactPhone[]>([]);

    useEffect(() => {
        if (societyContext.editSocietyContext?.contactPhone) setPhones(societyContext.editSocietyContext?.contactPhone);
    }, [societyContext.editSocietyContext?.contactPhone]);

    const handleAddPhones = () => {
        setPhones([
            ...phones,
            {
                phone: '',
                dictPhoneTypeId: '',
                isPrimary: phones.length === 0,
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
                {phones.map((v, index) => (
                    <PhonesForm key={index} initialData={v} />
                ))}
                <Box sx={{ textAlign: 'center', marginTop: 2 }}>
                    <Button variant="contained" onClick={handleAddPhones}>
                        Add New Phone
                    </Button>
                </Box>
            </Box>
        </>
    );
};

export default PhoneEditForm;
