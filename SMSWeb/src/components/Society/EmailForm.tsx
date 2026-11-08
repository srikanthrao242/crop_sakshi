// EmailForm.tsx

import React, { useState } from 'react';
import { Grid, Button } from '@mui/material';
import { IAddContactEmailReq, ISocietyContact, ISocietyContactEmail, ISocietyData, IUpdateContactEmailReq } from '../../api/Payload';
import { Codes } from '../Utils/DictionaryCodes';
import { IDictionary } from '../../api/Schema';
import { UseFormReturn } from 'react-hook-form';
import { FormInputFieldProps } from '../Form/FormInputField';
import GridForm, { GridInnerItemProp, GridTitleProp } from '../Form/GridForm';
import { useSociety } from '../../context/SocietyContext';
import { ContactEmailActions } from '../../api/actions/ContactEmailActions';
import { SocietyActions } from '../../api/actions/SocietyActions';

interface EmailFormProps {
    formData: UseFormReturn<ISocietyData, any, any>;
}

const EmailForm: React.FC<EmailFormProps> = ({ formData }) => {

    const societyContext = useSociety()

    const [fieldProps, setFieldProps] = useState<FormInputFieldProps<ISocietyContactEmail>[][]>([])

    const emails = () => formData?.getValues()?.contactEmail || []

    React.useEffect(() => {
        setFieldProps(finalFormProps())
    }, [])

    React.useEffect(() => {
        //setFieldProps(finalFormProps())
    }, [emails()])

    const handleChange = (index: number, name: string, value: any) => {
        const updatedEmails = [...emails()];
        updatedEmails[index] = { ...updatedEmails[index], [name]: value };
        formData.setValue("contactEmail", updatedEmails);
    };

    const handleDictionaryChange = (index: number, value: IDictionary | null) => {
        const updatedEmails = [...emails()];
        updatedEmails[index] = { ...updatedEmails[index], dictEmailTypeCode: value?.code, dictEmailTypeDescription: value?.description, dictEmailTypeId: value?.id };
        formData.setValue("contactEmail", updatedEmails);
        return null
    };

    const handleCheckBoxChange = (index: number, name: string, value: any) => {
        var updatedEmails = [...emails()];
        if (value === true) {
            updatedEmails = [...emails().map(v => {
                v.isPrimary = false
                return v;
            })]
        }
        updatedEmails[index] = { ...updatedEmails[index], [name]: value };
        formData.setValue("contactEmail", updatedEmails);
    }



    const handleAddAddress = () => {
        formData.setValue("contactEmail", [...emails(), {
            email: '',
            dictEmailTypeId: '',
            isPrimary: emails().length === 0, // Set as primary if it's the first address
        }]);
        setFieldProps(finalFormProps())
    };

    const handleRemoveEmail = (index: number) => {
        let existingEmail = emails()
        let isContactEmailId = existingEmail[index] && existingEmail[index].emailId
        if (societyContext.editSocietyContext?.id && isContactEmailId) {
            ContactEmailActions.Delete({ contactsTo: { society: societyContext.editSocietyContext?.id, type: 'SocietyContact' } as ISocietyContact, id: isContactEmailId }).then(() => {
                SocietyActions.GetSocietyListFilter({}, 10, 0, { id: societyContext.editSocietyContext?.id }).then(res => {
                    if (res.payload && res.payload.length > 0) {
                        societyContext.setEditSocietyContext(res.payload[0])
                    }
                    setFieldProps(finalFormProps())
                })
            })
        }
    };

    const handleUpdateEmail = (index: number) => {
        let existingEmails = emails()
        let currenctEmail = existingEmails[index];
        let isContactEmailId = currenctEmail && currenctEmail.emailId
        if (societyContext.editSocietyContext?.id) {
            if (isContactEmailId) {
                let payload = {
                    id: isContactEmailId,
                    contactsTo: { society: societyContext.editSocietyContext?.id, type: 'SocietyContact' },
                    dictEmailTypeId: currenctEmail.dictEmailTypeId,
                    email: currenctEmail.email,
                    isPrimary: currenctEmail.isPrimary
                } as IUpdateContactEmailReq
                ContactEmailActions.Update(payload).then(() => {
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
                    dictEmailTypeId: currenctEmail.dictEmailTypeId,
                    email: currenctEmail.email,
                    isPrimary: currenctEmail.isPrimary
                } as IAddContactEmailReq
                ContactEmailActions.Add(payload).then(() => {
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

    const formDataProp = (email: ISocietyContactEmail, index: number): FormInputFieldProps<ISocietyContactEmail>[] => [
        { label: 'Email Address', name: 'email', registerName: `contactEmail.${index}.email` as const, type: 'text', value: email.email, onValueChange: (value: any) => handleChange(index, 'email', value), gridItem: { xs: 12 } },
        {
            label: 'Email Type',
            name: 'dictEmailTypeId',
            registerName: `contactEmail.${index}.emailType` as const,
            dictionaryDropdownProps: {
                onChange: (v) => handleDictionaryChange(index, v),
                valueId: email.dictEmailTypeId,
                code: Codes.WM_CONTACT_EMAIL,
                label: 'Email Type'
            },
            gridItem: { xs: 12, sm: 12 }
        },
        {
            label: 'Primary Email',
            name: 'isPrimary',
            registerName: `contactEmail.${index}.isPrimary` as const,
            type: 'checkbox',
            onValueChange: (value: any) => handleCheckBoxChange(index, "isPrimary", value),
            value: email.isPrimary || false,
            gridItem: { xs: 12, sm: 12 },
        }
    ]

    const gridTitle: GridTitleProp = {
        title: 'Email Information',
        xs: 12,
        sm: 12,
        variant: 'h6',
    };


    const innerOtherItems = emails().map((email, index) => {
        return <><Grid item xs={12} sm={6}>
            <Button variant="outlined" onClick={() => handleRemoveEmail(index)}>
                Remove Email
            </Button>
        </Grid>{societyContext.editSocietyContext?.id && <Grid item xs={12} sm={6}>
            <Button variant="outlined" onClick={() => handleUpdateEmail(index)}>
                Update Email
            </Button>
        </Grid>}</>;
    });


    const outerOtherItems = [
        <Grid item xs={12} sm={6}>
            <Button variant="contained" onClick={handleAddAddress}>
                Add Email
            </Button>
        </Grid>
    ]

    const gridInnerItem: GridInnerItemProp = {
        xs: 12,
        spacing: 2,
        otherItems: innerOtherItems
    };

    const finalFormProps = (): FormInputFieldProps<ISocietyContactEmail>[][] => emails().map((email, index) => {
        return formDataProp(email, index)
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

export default EmailForm;
