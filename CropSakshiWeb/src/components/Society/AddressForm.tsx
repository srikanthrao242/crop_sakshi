// AddressForm.tsx

import React, { useState } from 'react';
import { Grid, Button } from '@mui/material';
import { IAddContactAddressReq, ISocietyContact, ISocietyContactsAddress, ISocietyData, IUpdateContactAddressReq } from '../../api/Payload';
import { Codes } from '../Utils/DictionaryCodes';
import { IDictionary } from '../../api/Schema';
import GridForm, { GridTitleProp, GridInnerItemProp } from '../Form/GridForm';
import { FormInputFieldProps } from '../Form/FormInputField';
import { UseFormReturn } from 'react-hook-form';
import { useSociety } from '../../context/SocietyContext';
import { ContactAddressActions } from '../../api/actions/ContactAddressActions';
import { SocietyActions } from '../../api/actions/SocietyActions';

interface AddressFormProps {
    formData: UseFormReturn<ISocietyData, any, any>;
}

const AddressForm: React.FC<AddressFormProps> = ({ formData }) => {

    const societyContext = useSociety()

    const [fieldProps, setFieldProps] = useState<FormInputFieldProps<ISocietyContactsAddress>[][]>([])

    const addresses = () => formData?.getValues()?.contactAddress || []

    React.useEffect(() => {
        setFieldProps(finalFormProps())
    }, [])

    React.useEffect(() => {
        //setFieldProps(finalFormProps())
    }, [addresses()])

    const handleChange = (index: number, name: string, value: any) => {
        const updatedAddresses = [...addresses()];
        updatedAddresses[index] = { ...updatedAddresses[index], [name]: value };
        formData.setValue("contactAddress", updatedAddresses);
    };

    const handleDictionaryAddressTypeChange = (index: number, value: IDictionary | null) => {
        const updatedFormData = [...addresses()];
        updatedFormData[index] = { ...updatedFormData[index], dictAddressTypeCode: value?.code, dictAddressTypeDisplayName: value?.displayName, dictAddressTypeId: value?.id };
        formData.setValue("contactAddress", updatedFormData);
        return null
    };

    const handleDictionaryStateChange = (index: number, value: IDictionary | null) => {
        const updatedFormData = [...addresses()];
        updatedFormData[index] = { ...updatedFormData[index], stateCode: value?.code, stateDisplayName: value?.displayName, stateId: value?.id };
        formData.setValue("contactAddress", updatedFormData);
        return null
    };

    const handleDictionaryCountryChange = (index: number, value: IDictionary | null) => {
        const updatedFormData = [...addresses()];
        updatedFormData[index] = { ...updatedFormData[index], countryCode: value?.code, countryDisplayName: value?.displayName, countryId: value?.id };
        formData.setValue("contactAddress", updatedFormData);
        return null
    };

    const handleCheckBoxChange = (index: number, name: string, checked: boolean) => {
        let updatedAddresses = [...addresses()]
        if (checked === true) {
            updatedAddresses = [...addresses().map(v => {
                v.isPrimary = false
                return v;
            })]
        }
        updatedAddresses[index] = { ...updatedAddresses[index], [name]: checked };
        formData.setValue("contactAddress", updatedAddresses);
    }

    const handleAddAddress = () => {
        formData.setValue("contactAddress", [...addresses(), {
            street1: '',
            street2: '',
            city: '',
            zipCode: '',
            stateId: '',
            countryId: '',
            isPrimary: addresses().length === 0, // Set as primary if it's the first address
        }]);
        setFieldProps(finalFormProps())
    };

    const handleRemoveAddress = (index: number) => {
        let existingAddress = addresses()
        let isContactAddId = existingAddress[index] && existingAddress[index].contactAddressId
        if (societyContext.editSocietyContext?.id && isContactAddId) {
            ContactAddressActions.Delete({ contactsTo: { society: societyContext.editSocietyContext?.id, type: 'SocietyContact' } as ISocietyContact, id: isContactAddId }).then(() => {
                SocietyActions.GetSocietyListFilter({}, 10, 0, { id: societyContext.editSocietyContext?.id }).then(res => {
                    if (res.payload && res.payload.length > 0) {
                        societyContext.setEditSocietyContext(res.payload[0])
                    }
                    setFieldProps(finalFormProps())
                })
            })
        }

    };

    const handleUpdateAddress = (index: number) => {
        let existingAddress = addresses()
        let currenctAddress = existingAddress[index];
        let isContactAddId = currenctAddress && currenctAddress.contactAddressId
        if (societyContext.editSocietyContext?.id) {
            if (isContactAddId) {
                let payload = {
                    id: isContactAddId,
                    contactsTo: { society: societyContext.editSocietyContext?.id, type: 'SocietyContact' },
                    dictAddressTypeId: currenctAddress.dictAddressTypeId,
                    street1: currenctAddress.street1,
                    street2: currenctAddress.street2,
                    city: currenctAddress.city,
                    zipCode: currenctAddress.zipCode,
                    stateId: currenctAddress.stateId,
                    countryId: currenctAddress.countryId,
                    isPrimary: currenctAddress.isPrimary
                } as IUpdateContactAddressReq
                ContactAddressActions.Update(payload).then(() => {
                    SocietyActions.GetSocietyListFilter({}, 10, 0, { id: societyContext.editSocietyContext?.id }).then(res => {
                        if (res.payload && res.payload.length > 0) {
                            societyContext.setEditSocietyContext(res.payload[0])
                        }
                        setFieldProps(finalFormProps())
                    })
                })
            } else {
                let payload = {
                    contactsTo: { society: societyContext.editSocietyContext?.id, type: 'SocietyContact' },
                    dictAddressTypeId: currenctAddress.dictAddressTypeId,
                    street1: currenctAddress.street1,
                    street2: currenctAddress.street2,
                    city: currenctAddress.city,
                    zipCode: currenctAddress.zipCode,
                    stateId: currenctAddress.stateId,
                    countryId: currenctAddress.countryId,
                    isPrimary: currenctAddress.isPrimary
                } as IAddContactAddressReq
                ContactAddressActions.Add(payload).then(() => {
                    SocietyActions.GetSocietyListFilter({}, 10, 0, { id: societyContext.editSocietyContext?.id }).then(res => {
                        if (res.payload && res.payload.length > 0) {
                            societyContext.setEditSocietyContext(res.payload[0])
                        }
                        setFieldProps(finalFormProps())
                    })
                })
            }
        }

    };

    const formDataProp = (address: ISocietyContactsAddress, index: number): FormInputFieldProps<ISocietyContactsAddress>[] => [
        {
            label: 'Address Type',
            name: 'dictAddressTypeId',
            registerName: `contactAddress.${index}.dictAddressTypeId` as const,
            dictionaryDropdownProps: {
                onChange: (v) => handleDictionaryAddressTypeChange(index, v),
                valueId: address.dictAddressTypeId,
                code: Codes.WM_ADDRESS,
                label: 'Address Type'
            }
            , gridItem: { xs: 12 }
        },
        { label: 'Street 1', name: 'street1', registerName: `contactAddress.${index}.street1` as const, type: 'text', value: address.street1, onValueChange: (value: any) => handleChange(index, 'street1', value), gridItem: { xs: 12 } },
        { label: 'Street 2', name: 'street2', registerName: `contactAddress.${index}.street2` as const, type: 'text', value: address.street2, onValueChange: (value: any) => handleChange(index, 'street2', value), gridItem: { xs: 12 } },
        { label: 'City', name: 'city', registerName: `contactAddress.${index}.city` as const, type: 'text', value: address.city, onValueChange: (value: any) => handleChange(index, 'city', value), gridItem: { xs: 12, sm: 6 } },
        { label: 'Zip Code', name: 'zipCode', registerName: `contactAddress.${index}.zipCode` as const, type: 'text', value: address.zipCode, onValueChange: (value: any) => handleChange(index, 'zipCode', value), gridItem: { xs: 12, sm: 6 } },
        {
            label: 'State',
            name: 'stateId',
            registerName: `contactAddress.${index}.stateId` as const,
            dictionaryDropdownProps: {
                onChange: (v) => handleDictionaryStateChange(index, v),
                valueId: address.stateId,
                code: Codes.WM_STATES,
                label: 'State'
            },
            gridItem: { xs: 12, sm: 6 }
        },
        {
            label: 'Country',
            name: 'countryId',
            registerName: `contactAddress.${index}.countryId` as const,
            dictionaryDropdownProps: {
                onChange: (v) => handleDictionaryCountryChange(index, v),
                valueId: address.countryId,
                code: Codes.WM_COUNTRIES,
                label: 'Country'
            }
            , gridItem: { xs: 12, sm: 6 }
        },
        {
            label: 'Primary Address',
            name: 'isPrimary',
            registerName: `contactAddress.${index}.isPrimary` as const,
            type: 'checkbox',
            onValueChange: (value: any) => handleCheckBoxChange(index, "isPrimary", value),
            value: address.isPrimary || false,
            gridItem: { xs: 12, sm: 12 },
        }
    ]

    const gridTitle: GridTitleProp = {
        title: 'Address Information',
        xs: 12,
        sm: 12,
        variant: 'h6',
    };


    const innerOtherItems = addresses().map((address, index) => {
        return <><Grid item xs={12} sm={6}>
            <Button variant="outlined" onClick={() => handleRemoveAddress(index)}>
                Remove Address
            </Button>
        </Grid>
            {societyContext.editSocietyContext?.id && <Grid item xs={12} sm={6}>
                <Button variant="outlined" onClick={() => handleUpdateAddress(index)}>
                    Update Address
                </Button>
            </Grid>}</>;
    });


    const outerOtherItems = [
        <Grid item xs={12} sm={6}>
            <Button variant="contained" onClick={handleAddAddress}>
                Add Address
            </Button>
        </Grid>
    ]

    const gridInnerItem: GridInnerItemProp = {
        xs: 12,
        spacing: 2,
        otherItems: innerOtherItems
    };

    const finalFormProps = (): FormInputFieldProps<ISocietyContactsAddress>[][] => addresses().map((address, index) => {
        return formDataProp(address, index)
    });

    return <GridForm
        items={fieldProps}
        xs={12}
        spacing={2}
        title={gridTitle}
        innerItem={gridInnerItem}
        otherItems={outerOtherItems}
    />;
};

export default AddressForm;
