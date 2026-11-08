// PhoneForm.tsx

import React, { useState } from 'react';
import { TextField, Grid, FormControlLabel, Checkbox, Typography, Button, FormControl } from '@mui/material';
import { IAddContactPhoneReq, ISocietyContact, ISocietyContactPhone, ISocietyData, IUpdateContactPhoneReq } from '../../api/Payload';
import DictionaryDropdown from '../DropDown/DictionaryDropdown';
import { Codes } from '../Utils/DictionaryCodes';
import { IDictionary } from '../../api/Schema';
import { UseFormReturn } from 'react-hook-form';
import { FormInputFieldProps } from '../Form/FormInputField';
import GridForm, { GridInnerItemProp, GridTitleProp } from '../Form/GridForm';
import { useSociety } from '../../context/SocietyContext';
import { ContactPhoneActions } from '../../api/actions/ContactPhoneActions';
import { SocietyActions } from '../../api/actions/SocietyActions';

interface PhoneFormProps {
    formData: UseFormReturn<ISocietyData, any, any>;
}

const PhoneForm: React.FC<PhoneFormProps> = ({ formData }) => {

    const societyContext = useSociety()

    const [fieldProps, setFieldProps] = useState<FormInputFieldProps<ISocietyContactPhone>[][]>([])

    const phones = () => formData?.getValues()?.contactPhone || []

    React.useEffect(() => {
        setFieldProps(finalFormProps())
    }, [])

    React.useEffect(() => {
        //setFieldProps(finalFormProps())
    }, [phones()])

    const handleChange = (index: number, name: string, value: any) => {
        const updatedPhones = [...phones()];
        updatedPhones[index] = { ...updatedPhones[index], [name]: value };
        formData.setValue("contactPhone", updatedPhones);
    };

    const handleDictionaryChange = (index: number, value: IDictionary | null) => {
        const updatedPhones = [...phones()];
        updatedPhones[index] = { ...updatedPhones[index], dictPhoneTypeCode: value?.code, dictPhoneTypeDescription: value?.description, dictPhoneTypeId: value?.id };
        formData.setValue("contactPhone", updatedPhones);
        return null
    };

    const handleCheckBoxChange = (index: number, name: string, value: any) => {
        var updatedPhones = [...phones()];
        if (value === true) {
            updatedPhones = [...phones().map(v => {
                v.isPrimary = false
                return v;
            })]
        }
        updatedPhones[index] = { ...updatedPhones[index], [name]: value };
        formData.setValue("contactPhone", updatedPhones);
    }



    const handleAddAddress = () => {
        formData.setValue("contactPhone", [...phones(), {
            phone: '',
            dictPhoneTypeId: '',
            isPrimary: phones().length === 0, // Set as primary if it's the first address
        }]);
        setFieldProps(finalFormProps())
    };

    const handleRemovePhone = (index: number) => {
        let existingPhone = phones()
        let isContactPhoneId = existingPhone[index] && existingPhone[index].phoneId
        if (societyContext.editSocietyContext?.id && isContactPhoneId) {
            ContactPhoneActions.Delete({ contactsTo: { society: societyContext.editSocietyContext?.id, type: 'SocietyContact' } as ISocietyContact, id: isContactPhoneId }).then(() => {
                SocietyActions.GetSocietyListFilter({}, 10, 0, { id: societyContext.editSocietyContext?.id }).then(res => {
                    if (res.payload && res.payload.length > 0) {
                        societyContext.setEditSocietyContext(res.payload[0])
                    }
                    setFieldProps(finalFormProps())
                })
            })
        }
    };

    const handleUpdatePhone = (index: number) => {
        let existingPhones = phones()
        let currenctPhone = existingPhones[index];
        let isContactPhoneId = currenctPhone && currenctPhone.phoneId
        if (societyContext.editSocietyContext?.id) {
            if (isContactPhoneId) {
                let payload = {
                    id: isContactPhoneId,
                    contactsTo: { society: societyContext.editSocietyContext?.id, type: 'SocietyContact' },
                    dictPhoneTypeId: currenctPhone.dictPhoneTypeId,
                    phone: currenctPhone.phone,
                    isPrimary: currenctPhone.isPrimary
                } as IUpdateContactPhoneReq
                ContactPhoneActions.Update(payload).then(() => {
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
                    dictPhoneTypeId: currenctPhone.dictPhoneTypeId,
                    phone: currenctPhone.phone,
                    isPrimary: currenctPhone.isPrimary
                } as IAddContactPhoneReq
                ContactPhoneActions.Add(payload).then(() => {
                    SocietyActions.GetSocietyListFilter({}, 10, 0, { id: societyContext.editSocietyContext?.id }).then(res => {
                        if (res.payload && res.payload.length > 0) {
                            societyContext.setEditSocietyContext(res.payload[0])
                        }
                        setFieldProps(finalFormProps())
                    })
                })
            }
        }
    }

    const formDataProp = (phone: ISocietyContactPhone, index: number): FormInputFieldProps<ISocietyContactPhone>[] => [
        { label: 'Phone Address', name: 'phone', registerName: `contactPhone.${index}.phone` as const, type: 'text', value: phone.phone, onValueChange: (value: any) => handleChange(index, 'phone', value), gridItem: { xs: 12 } },
        {
            label: 'Phone Type',
            name: 'dictPhoneTypeId',
            registerName: `contactPhone.${index}.dictPhoneTypeId` as const,
            dictionaryDropdownProps: {
                onChange: (v) => handleDictionaryChange(index, v),
                valueId: phone.dictPhoneTypeId,
                code: Codes.WM_CONTACT_PHONE,
                label: 'Phone Type'
            },
            gridItem: { xs: 12, sm: 12 }
        },
        {
            label: 'Primary Email',
            name: 'isPrimary',
            registerName: `contactPhone.${index}.isPrimary` as const,
            type: 'checkbox',
            onValueChange: (value: any) => handleCheckBoxChange(index, "isPrimary", value),
            value: phone.isPrimary || false,
            gridItem: { xs: 12, sm: 12 },
        }
    ]

    const gridTitle: GridTitleProp = {
        title: 'Phone Information',
        xs: 12,
        sm: 12,
        variant: 'h6',
    };


    const innerOtherItems = phones().map((phone, index) => {
        return <><Grid item xs={12} sm={6}>
            <Button variant="outlined" onClick={() => handleRemovePhone(index)}>
                Remove Phone
            </Button>
        </Grid>{societyContext.editSocietyContext?.id && <Grid item xs={12} sm={6}>
            <Button variant="outlined" onClick={() => handleUpdatePhone(index)}>
                Update Address
            </Button>
        </Grid>}</>;
    });


    const outerOtherItems = [
        <Grid item xs={12} sm={6}>
            <Button variant="contained" onClick={handleAddAddress}>
                Add Phone
            </Button>
        </Grid>
    ]

    const gridInnerItem: GridInnerItemProp = {
        xs: 12,
        spacing: 2,
        otherItems: innerOtherItems
    };

    const finalFormProps = (): FormInputFieldProps<ISocietyContactPhone>[][] => phones().map((phone, index) => {
        return formDataProp(phone, index)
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

export default PhoneForm;
