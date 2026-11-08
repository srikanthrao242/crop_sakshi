import React, { useEffect, useState } from "react";
import { Autocomplete, CircularProgress } from "@mui/material";
import TextField from "@mui/material/TextField";

export interface DataDropdownProps<T> {
    style?: React.CSSProperties;
    onChange?: (value: T) => void;
    onChangeId?: (value: string) => void;
    getById: (valueId: string) => Promise<T[]>;
    getByFilter: (obj: object, limit?: number, offset?: number) => Promise<T[]>;
    value?: T;
    valueId?: string;
    label?: string;
    filterKey?: string;
    filterObj?: object;
    uniqueId: string;
    labelColumn: string;
    onlyRead?: boolean;
}

export default function DataDropdown<T extends {}>(props: DataDropdownProps<T>) {
    const [open, setOpen] = useState(false);
    const [options, setOptions] = useState<readonly T[]>([]);
    const loading = open && options.length === 0;
    const [filter, setFilter] = useState("");
    const [value, setValue] = useState<T | null>(props.value || null);

    useEffect(() => {
        if (props.getByFilter) {
            props.getByFilter(props.filterObj || {}, 1000, 0).then(results => {
                setOptions(results || []);
            }).catch(err => {
                console.error("Error fetching by filter:", err);
            });
        }
    }, [])

    useEffect(() => {
        if (props.valueId && props.getById) {
            props.getById(props.valueId).then(res => {
                const foundVal = res.find(v => v[props.uniqueId as keyof T] == props.valueId)
                if (foundVal) {
                    setOptions(foundVal ? [foundVal, ...options] : options);
                    setValue(foundVal);
                }
            }).catch(err => {
                console.error("Error fetching by ID:", err);
            });
        }
    }, [props.valueId]);

    useEffect(() => {
        if (props.getByFilter && filter && props.filterKey) {
            const f = props.filterObj ? { ...props.filterObj, [props.filterKey]: filter } : { [props.filterKey]: filter }
            props.getByFilter(f, 1000, 0).then(results => {
                setOptions(results || []);
            }).catch(err => {
                console.error("Error fetching by filter:", err);
            });
        }
    }, [filter, open]);

    return (
        <Autocomplete
            value={value}
            sx={{ width: 300 }}
            disabled={props.onlyRead}
            open={open}
            style={{ width: "100%", ...props.style }}
            onOpen={() => setOpen(true)}
            onClose={() => setOpen(false)}
            onChange={(event: any, newValue: T | null) => {
                setOptions(newValue ? [newValue, ...options] : options);
                setValue(newValue);
                if (newValue && props.onChange) {
                    props.onChange(newValue);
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
