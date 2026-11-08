import React, { useEffect, useState } from 'react';
import { Grid, Button, Card, CardContent, Typography, Box, Paper } from '@mui/material';
import { IAddContactAddressReq, IContactsTo, ISocietyContact, ISocietyContactsAddress, IUpdateContactAddressReq } from '../../../api/Payload';
import { Codes } from '../../Utils/DictionaryCodes';
import GridForm, { GridTitleProp, GridInnerItemProp } from '../../Form/GridForm';
import { FormInputFieldProps } from '../../Form/FormInputField';
import { FormProvider, useForm } from 'react-hook-form';
import { useSociety } from '../../../context/SocietyContext';
import { ContactAddressActions } from '../../../api/actions/ContactAddressActions';
import { SocietyActions } from '../../../api/actions/SocietyActions';

interface AddressEditFormProps {
    initialData?: ISocietyContactsAddress;
}

const AddressForm: React.FC<AddressEditFormProps> = ({ initialData }) => {
    const societyContext = useSociety();

    const formData = useForm<ISocietyContactsAddress>({
        defaultValues: initialData,
    });

    const handleRemoveAddress = () => {
        const isContactAddId = initialData?.contactAddressId;
        if (societyContext.editSocietyContext?.id && isContactAddId) {
            ContactAddressActions.Delete({ contactsTo: { society: societyContext.editSocietyContext?.id, type: 'SocietyContact' } as ISocietyContact, id: isContactAddId }).then(() => {
                SocietyActions.GetSocietyListFilter({}, 10, 0, { id: societyContext.editSocietyContext?.id }).then((res) => {
                    if (res.payload && res.payload.length > 0) {
                        societyContext.setEditSocietyContext(res.payload[0]);
                    }
                });
            });
        }
    };

    const handleUpdateAddress = () => {
        const isContactAddId = initialData?.contactAddressId;
        const currentAddress = formData.getValues();
        if (societyContext.editSocietyContext?.id && currentAddress.dictAddressTypeId) {
            const payload = {
                id: isContactAddId,
                contactsTo: { society: societyContext.editSocietyContext?.id, type: 'SocietyContact' } as IContactsTo,
                dictAddressTypeId: currentAddress.dictAddressTypeId,
                street1: currentAddress.street1,
                street2: currentAddress.street2,
                city: currentAddress.city,
                zipCode: currentAddress.zipCode,
                stateId: currentAddress.stateId,
                countryId: currentAddress.countryId,
                isPrimary: currentAddress.isPrimary || false,
            };

            if (isContactAddId) {
                ContactAddressActions.Update(payload as IUpdateContactAddressReq).then(() => {
                    refreshSocietyContext();
                });
            } else {
                ContactAddressActions.Add(payload as IAddContactAddressReq).then(() => {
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

    const formDataProp: FormInputFieldProps<ISocietyContactsAddress>[] = [
        {
            label: 'Address Type',
            name: 'dictAddressTypeId',
            registerName: `dictAddressTypeId` as const,
            dictionaryDropdownProps: {
                onChange: (v) => {
                    formData.setValue('dictAddressTypeId', v.id);
                    return null;
                },
                valueId: initialData?.dictAddressTypeId,
                code: Codes.WM_ADDRESS,
                label: 'Address Type',
            },
            gridItem: { xs: 12 },
        },
        { label: 'Street 1', name: 'street1', registerName: `street1` as const, type: 'text', value: initialData?.street1, gridItem: { xs: 12 } },
        { label: 'Street 2', name: 'street2', registerName: `street2` as const, type: 'text', value: initialData?.street2, gridItem: { xs: 12 } },
        { label: 'City', name: 'city', registerName: `city` as const, type: 'text', value: initialData?.city, gridItem: { xs: 12, sm: 6 } },
        { label: 'Zip Code', name: 'zipCode', registerName: `zipCode` as const, type: 'text', value: initialData?.zipCode, gridItem: { xs: 12, sm: 6 } },
        {
            label: 'State',
            name: 'stateId',
            registerName: `stateId` as const,
            dictionaryDropdownProps: {
                onChange: (v) => {
                    formData.setValue('stateId', v.id);
                    return null;
                },
                valueId: initialData?.stateId,
                code: Codes.WM_STATES,
                label: 'State',
            },
            gridItem: { xs: 12, sm: 6 },
        },
        {
            label: 'Country',
            name: 'countryId',
            registerName: `countryId` as const,
            dictionaryDropdownProps: {
                onChange: (v) => {
                    formData.setValue('countryId', v.id);
                    return null;
                },
                valueId: initialData?.countryId,
                code: Codes.WM_COUNTRIES,
                label: 'Country',
            },
            gridItem: { xs: 12, sm: 6 },
        },
        {
            label: 'Primary Address',
            name: 'isPrimary',
            registerName: `isPrimary` as const,
            type: 'checkbox',
            value: initialData?.isPrimary || false,
            gridItem: { xs: 12, sm: 12 },
        },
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
                    <Button variant="outlined" color="error" onClick={handleRemoveAddress}>
                        Remove Address
                    </Button>
                </Grid>
                {societyContext.editSocietyContext?.id && (
                    <Grid item xs={12} sm={6}>
                        <Button variant="contained" color="primary" onClick={handleUpdateAddress}>
                            {initialData?.contactAddressId ? 'Update Address' : 'Add Address'}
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

const AddressEditForm: React.FC = () => {
    const societyContext = useSociety();

    const [addresses, setAddresses] = useState<ISocietyContactsAddress[]>([]);

    useEffect(() => {
        if (societyContext.editSocietyContext?.contactAddress) setAddresses(societyContext.editSocietyContext?.contactAddress);
    }, [societyContext.editSocietyContext?.contactAddress]);

    const handleAddAddress = () => {
        setAddresses([
            ...addresses,
            {
                street1: '',
                street2: '',
                city: '',
                zipCode: '',
                stateId: '',
                countryId: '',
                isPrimary: addresses.length === 0, // Set as primary if it's the first address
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
                {addresses.map((v, index) => (
                    <AddressForm key={index} initialData={v} />
                ))}
                <Box sx={{ textAlign: 'center', marginTop: 2 }}>
                    <Button variant="contained" onClick={handleAddAddress}>
                        Add New Address
                    </Button>
                </Box>
            </Box>
        </>
    );
};

export default AddressEditForm;
