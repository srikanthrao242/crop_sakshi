// EmailForm.tsx

import React, { useState } from 'react';
import { Grid, Button } from '@mui/material';
import { IAddContactEmailReq, IContactEmailData, IPersonContact, IUpdateContactEmailReq } from '../../api/Payload';
import { Codes } from '../Utils/DictionaryCodes';
import { FormProvider, useForm } from 'react-hook-form';
import { FormInputFieldProps } from '../Form/FormInputField';
import GridForm, { GridInnerItemProp } from '../Form/GridForm';
import { ContactEmailActions } from '../../api/actions/ContactEmailActions';
import { useUser } from '../../context/UserContext';
import { IUserContactEmail } from '../../api/actions/OtherPayloads';

interface EmailFormProps {

}

interface InnerEmailFormData {
    index: number
    email: IUserContactEmail
    handleRemoveEmail: (index: number) => void
}
const InnerEmailForm: React.FC<InnerEmailFormData> = ({ index, email, handleRemoveEmail }) => {

    const userContext = useUser()

    const methods = useForm<IContactEmailData>({
        defaultValues: email,
    });

    const handleChange = (name: string, value: any) => {
        methods.setValue(name as keyof IContactEmailData, value);
        return null;
    };

    const handleUpdateEmail = () => {
        let currenctEmail = methods.getValues()
        let isContactEmailId = currenctEmail && currenctEmail.emailId
        if (userContext.editUserContext?.personId) {
            if (isContactEmailId) {
                let payload = {
                    id: isContactEmailId,
                    contactsTo: { person: userContext.editUserContext?.personId, type: 'PersonContact' },
                    dictEmailTypeId: currenctEmail.dictEmailTypeId,
                    email: currenctEmail.email,
                    isPrimary: currenctEmail.isPrimary
                } as IUpdateContactEmailReq
                ContactEmailActions.Update(payload).then((res) => {
                    if (res.payload) {
                        userContext.setEmails(res.payload)
                    }
                })
            } else {
                let payload = {
                    contactsTo: { person: userContext.editUserContext?.personId, type: 'PersonContact' },
                    dictEmailTypeId: currenctEmail.dictEmailTypeId,
                    email: currenctEmail.email,
                    isPrimary: currenctEmail.isPrimary
                } as IAddContactEmailReq
                ContactEmailActions.Add(payload).then((res) => {
                    if (res.payload) {
                        userContext.setEmails(res.payload)
                    }
                })
            }
        }

    };

    const formDataProp = (): FormInputFieldProps<IContactEmailData>[] => [
        { label: 'Email Address', name: 'email', registerName: `email` as const, type: 'text', value: email.email, gridItem: { xs: 12 } },
        {
            label: 'Email Type',
            name: 'dictEmailTypeId',
            registerName: `emailType` as const,
            dictionaryDropdownProps: {
                onChange: (v) => handleChange("dictEmailTypeId", v.id),
                valueId: email.dictEmailTypeId,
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
            onValueChange: (value: any) => handleChange("isPrimary", value),
            value: email.isPrimary || false,
            gridItem: { xs: 12, sm: 12 },
        }
    ]

    const handleRemoveEmailApi = () => {
        let existingEmail = methods.getValues()
        let isContactEmailId = existingEmail.emailId
        if (userContext.editUserContext?.userRoleId && isContactEmailId) {
            ContactEmailActions.Delete({ contactsTo: { person: userContext.editUserContext?.personId, type: 'PersonContact' } as IPersonContact, id: isContactEmailId }).then((res) => {
                if (res.payload) {
                    userContext.setEmails(res.payload)
                }
            })
        } else {
            handleRemoveEmail(index)
        }

    };

    const innerOtherItems = [<><Grid item xs={12} sm={6}>
        <Button variant="outlined" onClick={() => handleRemoveEmailApi()}>
            Remove Email
        </Button>
    </Grid>
        <Grid item xs={12} sm={6}>
            <Button variant="outlined" onClick={() => handleUpdateEmail()}>
                Update Email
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

const EmailForm: React.FC<EmailFormProps> = ({ }) => {
    const userContext = useUser()

    const [emails, setEmails] = useState<IContactEmailData[]>(userContext.emails)


    React.useEffect(() => {
        setEmails(userContext.emails)
    }, [userContext.emails])

    React.useEffect(() => {
        ContactEmailActions.Get({ id: { person: userContext.editUserContext?.userRoleId, type: 'PersonContact' } }).then((res) => {
            if (res.payload) {
                userContext.setEmails(res.payload)
            }
        })
    }, [userContext.editUserContext])

    const handleAddEmails = () => {
        setEmails([...emails, {
            email: '',
            dictEmailTypeId: '',
            isPrimary: emails.length === 0,// Set as primary if it's the first emails
        }]);
    };

    const handleRemoveEmails = (index: number) => {
        setEmails(emails.filter((v, i) => i !== index))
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
            emails.map((email, i) => {
                return <><InnerEmailForm index={i} email={email} handleRemoveEmail={handleRemoveEmails}></InnerEmailForm><br></br></>
            })
        }
        <Grid item xs={12} sm={6}>
            <Button variant="contained" onClick={handleAddEmails}>
                Add Email
            </Button>
        </Grid>
    </div>
};

export default EmailForm;
