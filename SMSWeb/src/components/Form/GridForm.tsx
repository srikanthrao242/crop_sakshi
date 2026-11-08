import { Grid, Typography } from '@mui/material';
import FormInputField, { FormInputFieldProps } from '../Form/FormInputField';

export interface GridTitleProp {
    title: string;
    xs: number;
    sm: number;
    sx?: any;
    variant: "h1" | "h2" | "h3" | "h4" | "h5" | "h6";
}

export interface GridInnerItemProp {
    xs?: number;
    sm?: number;
    spacing?: number;
    otherItems?: JSX.Element[]
}

export interface GridFormProps<T> {
    items: FormInputFieldProps<T>[][];
    xs?: number;
    spacing?: number;
    title?: GridTitleProp;
    innerItem: GridInnerItemProp;
    onChange?: (name: keyof T, value: any) => void; // Optional onChange handler
    otherItems?: JSX.Element[]
}

const GridForm = <T extends object>({
    items,
    xs = 12,
    spacing = 2,
    title,
    innerItem,
    onChange,
    otherItems
}: GridFormProps<T>) => {
    return (
        <Grid container spacing={spacing}>
            {title && (
                <Grid item xs={title.xs} sx={{ ...title.sx }}>
                    <Typography variant={title.variant} gutterBottom>
                        {title.title}
                    </Typography>
                </Grid>
            )}
            {
                items.map((inner, i) => (
                    <Grid container item xs={innerItem.xs} key={`grid-row-${i}`} spacing={innerItem.spacing}>
                        {inner.map((field, index) => (
                            <Grid item xs={field.gridItem?.xs} sm={field.gridItem?.sm} key={index}>
                                <FormInputField {...field} />
                            </Grid>
                        ))}
                        {
                            innerItem.otherItems && innerItem.otherItems.length > 0 ? <>{
                                innerItem.otherItems.map(v => v)
                            }</> : <></>
                        }
                    </Grid>
                ))
            }
            {
                otherItems ? <>{otherItems.map(v => { return v })}</> : <></>
            }
        </Grid>
    );
};

export default GridForm;
