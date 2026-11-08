import { FormProvider, useForm } from 'react-hook-form';
import GridForm, { GridInnerItemProp, GridTitleProp } from '../Form/GridForm';
import { FormInputFieldProps } from '../Form/FormInputField';
import { PropsWithChildren, useEffect, useState } from 'react';
import { Grid, Button } from '@mui/material';

interface DateRangeFormProp {
    onSubmit: (from: Date, to: Date) => void;
    setAddPopup: React.Dispatch<React.SetStateAction<boolean>>;
}

interface DateRange {
    from: Date,
    to: Date
}

const DateRangeForm = (prop: PropsWithChildren<DateRangeFormProp>) => {

    const methods = useForm<any>({
        defaultValues: {},
    });

    const [from, setFrom] = useState<Date>(new Date())
    const [to, setTo] = useState<Date>(new Date())

    useEffect(() => {
        var today = new Date();
        setFrom(today.addMonths(-12))
        setTo(today)
    }, [])



    const formDataProp: FormInputFieldProps<DateRange>[][] = [[
        { label: 'From', name: 'from', value: from, type: 'date', onlyRead: false, isRequired: true, gridItem: { xs: 12, sm: 6 } },
        { label: 'To', name: 'to', value: to, type: 'date', onlyRead: false, isRequired: true, gridItem: { xs: 12, sm: 6 } }
    ]]

    const gridTitle: GridTitleProp = {
        title: 'Select Date Range',
        xs: 12,
        sm: 12,
        variant: 'h6',
    };

    const gridInnerItem: GridInnerItemProp = {
        xs: 12,
        spacing: 2,
    };

    const onSubmit = (data: DateRange) => {
        prop.onSubmit(data.from, data.to);
        prop.setAddPopup(false)
    }


    return <FormProvider {...methods}>
        <form onSubmit={methods.handleSubmit((data) => onSubmit(data))}>
            <GridForm
                items={formDataProp}
                xs={12}
                spacing={2}
                title={gridTitle}
                innerItem={gridInnerItem}
            />
            <Grid container justifyContent="flex-end" spacing={2}>
                <Grid item>
                    <Button type="submit" variant="contained" sx={{ mt: 3, mb: 2 }}>
                        Select
                    </Button>
                </Grid>
                <Grid item>
                    <Button
                        onClick={() => {
                            prop.setAddPopup(false);
                        }}
                        style={{ backgroundColor: "red" }}
                        variant="contained"
                        sx={{ mt: 3, mb: 2 }}
                    >
                        Cancel
                    </Button>
                </Grid>
            </Grid>
        </form>
    </FormProvider>
}

export default DateRangeForm


