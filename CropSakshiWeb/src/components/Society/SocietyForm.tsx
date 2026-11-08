import React from 'react';
import { FormInputFieldProps } from '../Form/FormInputField';
import { ISocietyData, IUpdateSocietyData } from '../../api/Payload';
import GridForm, { GridInnerItemProp, GridTitleProp } from '../Form/GridForm';
import { UseFormReturn } from 'react-hook-form';
import { Grid, Button } from '@mui/material';
import { useSociety } from '../../context/SocietyContext';
import { SocietyActions } from '../../api/actions/SocietyActions';

interface SocietyFormProps {
    formData: UseFormReturn<ISocietyData, any, any>;
}

const SocietyForm: React.FC<SocietyFormProps> = ({ formData }) => {

    const societyContext = useSociety()

    const handleFormChange = (name: keyof ISocietyData, value: any) => {
        formData.setValue(name, value);
    };

    const formFields: FormInputFieldProps<ISocietyData>[][] = [[
        { label: 'Society Title', value: societyContext.editSocietyContext?.title, name: 'title', type: 'text', isRequired: true, gridItem: { xs: 12 }, onValueChange: (value: any) => handleFormChange("title", value) },
        { label: 'Date of Registration', value: societyContext.editSocietyContext?.dateOfRegistration, name: 'dateOfRegistration', isRequired: true, type: 'datetime-local', gridItem: { xs: 12 }, onValueChange: (value: any) => handleFormChange("dateOfRegistration", value) },
        { label: 'Active', name: 'active', value: societyContext.editSocietyContext?.active, type: 'checkbox', isRequired: true, gridItem: { xs: 12 }, onValueChange: (value: any) => handleFormChange("active", value) },
        // Add other fields as needed
    ]];

    const gridTitle: GridTitleProp = {
        title: 'Society Information',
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
        if (societyContext.editSocietyContext?.id) {
            let values = formData.getValues()
            if (values.title && values.dateOfRegistration) {
                let paylaod = {
                    id: societyContext.editSocietyContext.id,
                    title: values.title,
                    dateOfRegistration: values.dateOfRegistration,
                    active: values.active || true
                } as IUpdateSocietyData
                SocietyActions.UpdateSocietyData(paylaod).then(res => {
                    SocietyActions.GetSocietyListFilter({}, 10, 0, { id: societyContext.editSocietyContext?.id }).then(res => {
                        if (res.payload && res.payload.length > 0) {
                            societyContext.setEditSocietyContext(res.payload[0])
                        }
                    })
                })
            }
        }
    }

    return (
        <GridForm
            items={formFields}
            xs={12}
            spacing={2}
            title={gridTitle}
            innerItem={gridInnerItem}
            onChange={handleFormChange}
            otherItems={
                [societyContext?.editSocietyContext?.id ? <Grid container item xs={12} sx={{ alignItems: "center", justifyContent: "flex-end" }}>
                    <Button type="submit" variant="contained" onClick={updateSoceity} color="primary">
                        Update
                    </Button>
                </Grid>
                    : <></>]
            }
        />
    );
};

export default SocietyForm;
