// AddressForm.tsx

import React, { useState } from 'react';
import { Grid, Button, useMediaQuery, useTheme } from '@mui/material';
import { IAddContactAddressReq, IPersonContact, IUpdateContactAddressReq } from '../../api/Payload';
import { Codes } from '../Utils/DictionaryCodes';
import GridForm, { GridInnerItemProp } from '../Form/GridForm';
import { FormInputFieldProps } from '../Form/FormInputField';
import { FormProvider, useForm } from 'react-hook-form';
import { ContactAddressActions } from '../../api/actions/ContactAddressActions';
import { useUser } from '../../context/UserContext';
import { IUserContactsAddress } from '../../api/actions/OtherPayloads';

interface AddressFormProps {
}

interface InnerAddressFormData {
    index: number
    address: IUserContactsAddress
    handleRemoveAddress: (index: number) => void
}

const InnerAddressForm: React.FC<InnerAddressFormData> = ({ index, address, handleRemoveAddress }) => {
    const userContext = useUser()

    const methods = useForm<IUserContactsAddress>({
        defaultValues: address,
    });

    const handleChange = (name: string, value: any) => {
        methods.setValue(name as keyof IUserContactsAddress, value);
        return null;
    };

    const handleUpdateAddress = () => {
        let currenctAddress = methods.getValues()
        let isContactAddId = currenctAddress.contactAddressId
        if (userContext.editUserContext?.personId) {
            if (isContactAddId) {
                let payload = {
                    id: isContactAddId,
                    contactsTo: { person: userContext.editUserContext?.personId, type: 'PersonContact' },
                    dictAddressTypeId: currenctAddress.dictAddressTypeId,
                    street1: currenctAddress.street1,
                    street2: currenctAddress.street2,
                    city: currenctAddress.city,
                    zipCode: currenctAddress.zipCode,
                    stateId: currenctAddress.stateId,
                    countryId: currenctAddress.countryId,
                    isPrimary: currenctAddress.isPrimary
                } as IUpdateContactAddressReq
                ContactAddressActions.Update(payload).then((res) => {
                    if (res.payload) {
                        userContext.setAddresses(res.payload)
                    }
                })
            } else {
                let payload = {
                    contactsTo: { person: userContext.editUserContext?.personId, type: 'PersonContact' },
                    dictAddressTypeId: currenctAddress.dictAddressTypeId,
                    street1: currenctAddress.street1,
                    street2: currenctAddress.street2,
                    city: currenctAddress.city,
                    zipCode: currenctAddress.zipCode,
                    stateId: currenctAddress.stateId,
                    countryId: currenctAddress.countryId,
                    isPrimary: currenctAddress.isPrimary
                } as IAddContactAddressReq
                ContactAddressActions.Add(payload).then((res) => {
                    if (res.payload) {
                        userContext.setAddresses(res.payload)
                    }
                })
            }
        }

    };

    const formDataProp = (): FormInputFieldProps<IUserContactsAddress>[] => [
        {
            label: 'Address Type',
            name: 'dictAddressTypeId',
            registerName: `dictAddressTypeId` as const,
            dictionaryDropdownProps: {
                onChange: (v) => handleChange('dictAddressTypeId', v?.id),
                valueId: address.dictAddressTypeId,
                code: Codes.WM_ADDRESS,
                label: 'Address Type'
            }
            , gridItem: { xs: 12 }
        },
        { label: 'Street 1', name: 'street1', registerName: `street1` as const, type: 'text', value: address.street1, gridItem: { xs: 12 } },
        { label: 'Street 2', name: 'street2', registerName: `street2` as const, type: 'text', value: address.street2, gridItem: { xs: 12 } },
        { label: 'City', name: 'city', registerName: `city` as const, type: 'text', value: address.city, gridItem: { xs: 12, sm: 6 } },
        { label: 'Zip Code', name: 'zipCode', registerName: `zipCode` as const, type: 'text', value: address.zipCode, gridItem: { xs: 12, sm: 6 } },
        {
            label: 'State',
            name: 'stateId',
            registerName: `stateId` as const,
            dictionaryDropdownProps: {
                onChange: (v) => handleChange('stateId', v?.id),
                valueId: address.stateId,
                code: Codes.WM_STATES,
                label: 'State'
            },
            gridItem: { xs: 12, sm: 6 }
        },
        {
            label: 'Country',
            name: 'countryId',
            registerName: `countryId` as const,
            dictionaryDropdownProps: {
                onChange: (v) => handleChange('countryId', v?.id),
                valueId: address.countryId,
                code: Codes.WM_COUNTRIES,
                label: 'Country'
            }
            , gridItem: { xs: 12, sm: 6 }
        },
        {
            label: 'Primary Address',
            name: 'isPrimary',
            registerName: `isPrimary` as const,
            type: 'checkbox',
            onValueChange: (value: any) => handleChange('isPrimary', value.value),
            value: address.isPrimary || false,
            gridItem: { xs: 12, sm: 12 },
        }
    ]

    const handleRemoveAddressApi = () => {
        let existingAddress = methods.getValues()
        let isContactAddId = existingAddress.contactAddressId
        if (userContext.editUserContext?.userRoleId && isContactAddId) {
            ContactAddressActions.Delete({ contactsTo: { person: userContext.editUserContext?.personId, type: 'PersonContact' } as IPersonContact, id: isContactAddId }).then((res) => {
                if (res.payload) {
                    userContext.setAddresses(res.payload)
                }
            })
        } else {
            handleRemoveAddress(index)
        }

    };

    const innerOtherItems = [<><Grid item xs={12} sm={6}>
        <Button variant="outlined" onClick={() => handleRemoveAddressApi()}>
            Remove Address
        </Button>
    </Grid>
        <Grid item xs={12} sm={6}>
            <Button variant="outlined" onClick={() => handleUpdateAddress()}>
                Update Address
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

const AddressForm: React.FC<AddressFormProps> = ({ }) => {

    const userContext = useUser()

    const theme = useTheme();

    const isMobile = useMediaQuery(theme.breakpoints.down('sm'));

    const [addresses, setAddresses] = useState<IUserContactsAddress[]>(userContext.addresses)


    React.useEffect(() => {
        setAddresses(userContext.addresses)
    }, [userContext.addresses])

    React.useEffect(() => {
        ContactAddressActions.Get({ id: { person: userContext.editUserContext?.userRoleId, type: 'PersonContact' } }).then((res) => {
            if (res.payload) {
                userContext.setAddresses(res.payload)
            }
        })
    }, [userContext.editUserContext])

    const handleAddAddress = () => {
        setAddresses([...addresses, {
            street1: '',
            street2: '',
            city: '',
            zipCode: '',
            stateId: '',
            countryId: '',
            isPrimary: addresses.length === 0, // Set as primary if it's the first address
        }]);
    };

    const handleRemoveAddress = (index: number) => {
        setAddresses(addresses.filter((v, i) => i !== index))
    }

    return <div style={{
        position: 'relative',
        maxHeight: isMobile ? '500px' : '500px', // Adjust max height based on screen size
        overflowY: 'auto',
        padding: '5px',
        width: '100%',
        boxSizing: 'border-box' // Ensure padding and border are included in the element's total width and height
    }}>
        {
            addresses.map((add, i) => {
                return <><InnerAddressForm index={i} address={add} handleRemoveAddress={handleRemoveAddress}></InnerAddressForm><br></br></>
            })
        }
        <Grid item xs={12} sm={6}>
            <Button variant="contained" onClick={handleAddAddress}>
                Add Address
            </Button>
        </Grid>
    </div>
};

export default AddressForm;
