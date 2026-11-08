import React, { useState } from 'react';
import { Stepper, Step, StepLabel, Button, Container, Grid } from '@mui/material';
import SocietyForm from './SocietyForm';
import AddressForm from './AddressForm';
import { ISocietyData } from '../../api/Payload';
import EmailForm from './EmailForm';
import PhoneForm from './PhoneForm';
import { FormProvider, useForm } from 'react-hook-form';

interface MultiStepFormProps {
    initialData?: ISocietyData; // Optional initial data for editing
    onSubmit: (data: ISocietyData) => void; // Submit function to handle form submission
}

const steps = ['Society Details', 'Address Details', 'Email Contacts', 'Phone Contacts'];

const AddSocietyComponent: React.FC<MultiStepFormProps> = ({ initialData, onSubmit }) => {
    const methods = useForm<ISocietyData>({
        defaultValues: initialData,
    });


    const [activeStep, setActiveStep] = useState<number>(0);

    React.useEffect(() => {
        const subscription = methods.watch((value, { name, type }) =>
            null
        )
        return () => subscription.unsubscribe()

    }, [methods.watch])


    const handleNext = async () => {
        const isValid = await methods.trigger();
        if (isValid) {
            setActiveStep((prevActiveStep) => prevActiveStep + 1);
        }
    };

    const handleBack = () => {
        setActiveStep((prevActiveStep) => prevActiveStep - 1);
    };

    const getStepContent = (step: number) => {
        switch (step) {
            case 0:
                return <SocietyForm formData={methods} />;
            case 1:
                return <AddressForm formData={methods} />;
            case 2:
                return <EmailForm formData={methods} />;
            case 3:
                return <PhoneForm formData={methods} />;
            default:
                return 'Unknown step';
        }
    };

    return (
        <Container>
            <Stepper activeStep={activeStep} alternativeLabel>
                {steps.map((label) => (
                    <Step key={label}>
                        <StepLabel>{label}</StepLabel>
                    </Step>
                ))}
            </Stepper>

            <FormProvider {...methods}>
                <form onSubmit={methods.handleSubmit((data) => onSubmit(data))}>
                    <Grid container justifyContent="center">
                        <Grid item xs={12}>
                            <br></br>
                            {getStepContent(activeStep)}
                            <br></br>
                            <Grid container justifyContent="center" spacing={2}>
                                <Grid item xs={12} sm={4}>
                                    {activeStep !== 0 && (
                                        <Button variant="outlined" onClick={handleBack}>
                                            Back
                                        </Button>
                                    )}
                                </Grid>
                                <Grid item xs={12} sm={4}>
                                    {activeStep !== steps.length - 1 ? (
                                        <Button type="submit" variant="contained" onClick={handleNext}>
                                            Next
                                        </Button>
                                    ) : (
                                        <Button type="submit" variant="contained" color="primary">
                                            Submit
                                        </Button>
                                    )}

                                </Grid>
                            </Grid>
                        </Grid>
                    </Grid>
                </form>
            </FormProvider>
        </Container>
    );
};

export default AddSocietyComponent;
