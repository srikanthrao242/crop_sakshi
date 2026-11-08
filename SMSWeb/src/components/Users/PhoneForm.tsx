// PhoneForm.tsx

import React, { useState } from 'react';
import { Grid, Button } from '@mui/material';
import { IAddContactPhoneReq, IContactPhoneData, IPersonContact, IUpdateContactPhoneReq } from '../../api/Payload';
import { Codes } from '../Utils/DictionaryCodes';
import { FormProvider, useForm } from 'react-hook-form';
import { FormInputFieldProps } from '../Form/FormInputField';
import GridForm, { GridInnerItemProp } from '../Form/GridForm';
import { ContactPhoneActions } from '../../api/actions/ContactPhoneActions';
import { useUser } from '../../context/UserContext';
import { IUserContactPhone } from '../../api/actions/OtherPayloads';

interface PhoneFormProps {

}

interface InnerPhoneFormData {
    index: number
    phone: IUserContactPhone
    handleRemovePhone: (index: number) => void
}
const InnerPhoneForm: React.FC<InnerPhoneFormData> = ({ index, phone, handleRemovePhone }) => {

    const userContext = useUser()

    const methods = useForm<IContactPhoneData>({
        defaultValues: phone,
    });

    const handleChange = (name: string, value: any) => {
        methods.setValue(name as keyof IContactPhoneData, value);
        return null;
    };

    const handleUpdatePhone = () => {
        let currenctPhone = methods.getValues()
        let isContactPhoneId = currenctPhone && currenctPhone.phoneId
        if (userContext.editUserContext?.personId) {
            if (isContactPhoneId) {
                let payload = {
                    id: isContactPhoneId,
                    contactsTo: { person: userContext.editUserContext?.personId, type: 'PersonContact' },
                    dictPhoneTypeId: currenctPhone.dictPhoneTypeId,
                    phone: currenctPhone.phone,
                    isPrimary: currenctPhone.isPrimary
                } as IUpdateContactPhoneReq
                ContactPhoneActions.Update(payload).then((res) => {
                    if (res.payload) {
                        userContext.setPhones(res.payload)
                    }
                })
            } else {
                let payload = {
                    contactsTo: { person: userContext.editUserContext?.personId, type: 'PersonContact' },
                    dictPhoneTypeId: currenctPhone.dictPhoneTypeId,
                    phone: currenctPhone.phone,
                    isPrimary: currenctPhone.isPrimary
                } as IAddContactPhoneReq
                ContactPhoneActions.Add(payload).then((res) => {
                    if (res.payload) {
                        userContext.setPhones(res.payload)
                    }
                })
            }
        }

    };

    const formDataProp = (): FormInputFieldProps<IContactPhoneData>[] => [
        { label: 'Phone Number', name: 'phone', registerName: `phone` as const, type: 'text', value: phone.phone, gridItem: { xs: 12 } },
        {
            label: 'Phone Type',
            name: 'dictPhoneTypeId',
            registerName: `phoneType` as const,
            dictionaryDropdownProps: {
                onChange: (v) => handleChange("dictPhoneTypeId", v.id),
                valueId: phone.dictPhoneTypeId,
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
            onValueChange: (value: any) => handleChange("isPrimary", value),
            value: phone.isPrimary || false,
            gridItem: { xs: 12, sm: 12 },
        }
    ]

    const handleRemovePhoneApi = () => {
        let existingPhone = methods.getValues()
        let isContactPhoneId = existingPhone.phoneId
        if (userContext.editUserContext?.userRoleId && isContactPhoneId) {
            ContactPhoneActions.Delete({ contactsTo: { person: userContext.editUserContext?.personId, type: 'PersonContact' } as IPersonContact, id: isContactPhoneId }).then((res) => {
                if (res.payload) {
                    userContext.setPhones(res.payload)
                }
            })
        } else {
            handleRemovePhone(index)
        }

    };

    const innerOtherItems = [<><Grid item xs={12} sm={6}>
        <Button variant="outlined" onClick={() => handleRemovePhoneApi()}>
            Remove Phone
        </Button>
    </Grid>
        <Grid item xs={12} sm={6}>
            <Button variant="outlined" onClick={() => handleUpdatePhone()}>
                Update Phone
            </Button>
        </Grid></>];


    const gridInnerItem: GridInnerItemProp = {
        xs: 12,
        spacing: 2,
        otherItems: innerOtherItems
    };

    return <FormProvider {...methods}>
        <form>
            <GridForm
                items={[formDataProp()]}
                xs={12}
                spacing={2}
                innerItem={gridInnerItem}
            />
        </form>
    </FormProvider>;

}

const PhoneForm: React.FC<PhoneFormProps> = ({ }) => {
    const userContext = useUser()

    const [phones, setPhones] = useState<IContactPhoneData[]>(userContext.phones)


    React.useEffect(() => {
        setPhones(userContext.phones)
    }, [userContext.phones])

    React.useEffect(() => {
        ContactPhoneActions.Get({ id: { person: userContext.editUserContext?.userRoleId, type: 'PersonContact' } }).then((res) => {
            if (res.payload) {
                userContext.setPhones(res.payload)
            }
        })
    }, [userContext.editUserContext])

    const handleAddPhones = () => {
        setPhones([...phones, {
            phone: '',
            dictPhoneTypeId: '',
            isPrimary: phones.length === 0,// Set as primary if it's the first phones
        }]);
    };

    const handleRemovePhones = (index: number) => {
        setPhones(phones.filter((v, i) => i !== index))
    }

    return <div style={{
        position: 'relative',
        maxHeight: '500px', // Adjust max height based on screen size
        overflowY: 'auto',
        padding: '5px',
        width: '100%',
        boxSizing: 'border-box' // Ensure padding and border are included in the element's total width and height
    }}>
        {
            phones.map((phone, i) => {
                return <><InnerPhoneForm index={i} phone={phone} handleRemovePhone={handleRemovePhones}></InnerPhoneForm><br></br></>
            })
        }
        <Grid item xs={12} sm={6}>
            <Button variant="contained" onClick={handleAddPhones}>
                Add Phone
            </Button>
        </Grid>
    </div>
};

export default PhoneForm;
