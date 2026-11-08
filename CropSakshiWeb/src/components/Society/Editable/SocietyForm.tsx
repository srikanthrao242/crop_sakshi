import React, { useEffect, useState } from 'react';
import { FormInputFieldProps } from '../../Form/FormInputField';
import { ISocietyData, IUpdateSocietyData } from '../../../api/Payload';
import GridForm, { GridInnerItemProp, GridTitleProp } from '../../Form/GridForm';
import { FormProvider, useForm } from 'react-hook-form';
import { Button, Box } from '@mui/material';
import { useSociety } from '../../../context/SocietyContext';
import { SocietyActions } from '../../../api/actions/SocietyActions';
import { useAuth } from '../../../context/AuthContext';


const SocietyEditForm: React.FC = () => {

    const societyContext = useSociety()

    const auth = useAuth()

    const [societyData, setSocietyData] = useState<ISocietyData | undefined>(societyContext?.editSocietyContext)

    const dor = (value: any) => {
        const assignedValue = value && (value as string)
        const dVal = assignedValue && new Date(assignedValue).toISOString().split('.')[0]
        return dVal;
    }

    const formData = useForm<IUpdateSocietyData>({
        defaultValues: { ...societyData, dateOfRegistration: dor(societyData?.dateOfRegistration) as unknown as Date},
    });


    useEffect(() => {
        formData.reset({ ...societyContext.editSocietyContext, dateOfRegistration: dor(societyContext.editSocietyContext?.dateOfRegistration) as unknown as Date})
        setSocietyData(societyContext.editSocietyContext)
    }, [societyContext.editSocietyContext]);

    useEffect(() => {
        if (auth.society?.id) {
            SocietyActions.GetSocietyListFilter({}, 10, 0, { id: auth.society?.id }).then((res) => {
                if (res.payload && res.payload.length > 0) {
                    societyContext.setEditSocietyContext(res.payload[0]);
                }
            });
        }
    }, [auth.society]);

    const handleFormChange = (name: keyof IUpdateSocietyData, value: any) => {
        const dVal = value ? new Date(value).toISOString() : ''; // Formats to YYYY-MM-DDTHH:MM
        formData.setValue(name, dVal);
    };

    const formFields: FormInputFieldProps<IUpdateSocietyData>[][] = [[
        { label: 'Society Title', value: societyData?.title, name: 'title', type: 'text', isRequired: true, gridItem: { xs: 12 }, onValueChange: (value: any) => handleFormChange("title", value) },
        { label: 'Date of Registration', value: dor(societyData?.dateOfRegistration), name: 'dateOfRegistration', isRequired: true, type: 'datetime-local', gridItem: { xs: 12 }, onValueChange: (value: any) => handleFormChange("dateOfRegistration", value) },
        { label: 'Active', name: 'active', value: societyData?.active, type: 'checkbox', isRequired: true, gridItem: { xs: 12 }, onValueChange: (value: any) => handleFormChange("active", value) },
        // Add other fields as needed
    ]];

    const gridTitle: GridTitleProp = {
        title: '',
        xs: 12,
        sm: 12,
        variant: 'h6'
    };

    const gridInnerItem: GridInnerItemProp = {
        xs: 12,
        sm: 12,
        spacing: 2
    };

    const updateSoceity = () => {
        if (societyData?.id) {
            let values = formData.getValues()
            let paylaod = {
                id: societyData.id,
                title: values.title,
                dateOfRegistration: values.dateOfRegistration,
                active: values.active
            } as IUpdateSocietyData
            SocietyActions.UpdateSocietyData(paylaod).then(res => {
                SocietyActions.GetSocietyListFilter({}, 10, 0, { id: societyData?.id }).then(res => {
                    if (res.payload && res.payload.length > 0) {
                        societyContext.setEditSocietyContext(res.payload[0])
                    }
                })
            })
        }
    }

    return (<FormProvider {...formData}>
        <form>
            <div style={{ padding: 15 }}>
                <GridForm
                    items={formFields}
                    xs={12}
                    spacing={2}
                    title={gridTitle}
                    innerItem={gridInnerItem}
                    onChange={handleFormChange}
                /></div>
            <Box sx={{ textAlign: 'center', marginTop: 2 }}>
                <Button variant="contained" onClick={updateSoceity}>
                    update
                </Button>
            </Box>

        </form></FormProvider>
    );
};

export default SocietyEditForm;
