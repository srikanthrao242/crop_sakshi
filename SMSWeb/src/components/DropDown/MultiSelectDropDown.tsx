import React, { useEffect, useState } from "react";
import { Autocomplete, CircularProgress } from "@mui/material";
import TextField from "@mui/material/TextField";

export interface MultiSelectDataDropdownProps<T> {
    style?: React.CSSProperties;
    onChange?: (value: T[]) => void; // Change to an array of T
    onChangeId?: (value: string) => void;
    getById: (valueIds: string[]) => Promise<T[]>;
    getByFilter: (obj: object, limit?: number, offset?: number) => Promise<T[]>;
    value?: T[]; // Change to an array of T
    valueIds?: string[];
    label?: string;
    filterKey?: string;
    filterObj?: object;
    uniqueId: string;
    labelColumn: string;
    onlyRead?: boolean;
}

export default function MultiSelectDataDropdown<T extends {}>(props: MultiSelectDataDropdownProps<T>) {
    const [open, setOpen] = useState(false);
    const [options, setOptions] = useState<readonly T[]>([]);
    const loading = open && options.length === 0;
    const [filter, setFilter] = useState("");
    const [value, setValue] = useState<T[]>(props.value || []); // Change to an array

    useEffect(() => {
        if (props.getByFilter) {
            props.getByFilter(props.filterObj || {}, 1000, 0).then(results => {
                setOptions(results || []);
            }).catch(err => {
                console.error("Error fetching by filter:", err);
            });
        }
    }, []);

    useEffect(() => {
        if (props.valueIds && props.getById) {
            props.getById(props.valueIds).then(res => {
                const foundVal = props.valueIds && props.uniqueId && res.filter(v => props.valueIds && props.valueIds?.indexOf(v[props.uniqueId as keyof T] as string) > -1);
                if (foundVal) {
                    setOptions(foundVal ? [...foundVal, ...options] : options);
                    setValue([...foundVal]); // Set value as an array
                }
            }).catch(err => {
                console.error("Error fetching by ID:", err);
            });
        }
    }, [props.valueIds]);

    useEffect(() => {
        if (props.getByFilter && filter && props.filterKey) {
            const f = props.filterObj ? { ...props.filterObj, [props.filterKey]: filter } : { [props.filterKey]: filter };
            props.getByFilter(f, 1000, 0).then(results => {
                setOptions(results || []);
            }).catch(err => {
                console.error("Error fetching by filter:", err);
            });
        }
    }, [filter, open]);

    return (
        <Autocomplete
            multiple // Enable multi-select
            value={value}
            sx={{ width: 300 }}
            disabled={props.onlyRead}
            open={open}
            style={{ width: "100%", ...props.style }}
            onOpen={() => setOpen(true)}
            onClose={() => setOpen(false)}
            onChange={(event: any, newValue: T[]) => {
                setValue(newValue); // Handle array of values
                setOptions(newValue ? [...newValue, ...options] : options); // Update options array
                if (props.onChange) {
                    props.onChange(newValue); // Pass array to onChange
                }
            }}
            onInputChange={(event, newInputValue) => {
                setFilter(newInputValue);
            }}
            isOptionEqualToValue={(option, value) => option[props.uniqueId as keyof T] === value[props.uniqueId as keyof T]}
            getOptionLabel={(option) => option[props.labelColumn as keyof T] + ""}
            options={options}
            loading={loading}
            renderInput={(params) => (
                <TextField
                    {...params}
                    disabled={props.onlyRead}
                    label={props.label}
                    InputProps={{
                        ...params.InputProps,
                        endAdornment: (
                            <React.Fragment>
                                {loading ? <CircularProgress color="inherit" size={20} /> : null}
                                {params.InputProps.endAdornment}
                            </React.Fragment>
                        ),
                    }}
                />
            )}
        />
    );
}
