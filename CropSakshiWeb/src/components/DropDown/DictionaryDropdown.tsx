import React, { useEffect, useState } from "react";
import { Autocomplete, CircularProgress, debounce } from "@mui/material";
import { IDictionary } from "../../api/Schema";
import TextField from "@mui/material/TextField";
import { DictionaryActions } from "../../api/actions/DictionaryActions";


export interface DictionaryDropdownProps {
    style?: React.CSSProperties,
    onChange?: (value: IDictionary) => null,
    onChangeId?: (value: string) => null
    value?: IDictionary,
    valueId?: string,
    label?: string,
    code: string,
    onlyRead?: boolean
}

export default function DictionaryDropdown(props: DictionaryDropdownProps) {
    const [open, setOpen] = React.useState(false);
    const [options, setOptions] = React.useState<readonly IDictionary[]>([]);
    const loading = open && options.length === 0;
    const [filter, setFilter] = useState("")

    const [value, setValue] = useState<IDictionary | null>(props.value || null)

    useEffect(() => {
        if (props.valueId) {
            DictionaryActions.GetDictionaryById(props.valueId).then(res => {
                if (res && res.payload) {
                    setOptions(res.payload ? [res.payload, ...options] : options);
                    setValue(res.payload as IDictionary)
                }
            })
        }
    }, [props.valueId]);


    const getData = debounce(() =>
        DictionaryActions.GetDictionaryListFilter(
            { description: filter, code: filter, dictionaryTypeCode: props.code },
            100, 0
        ).then(results => {
            if (results !== null && !("error" in results))
                setOptions(results?.payload ? results.payload : [])
        }), 100)

    useEffect(() => {
        getData()
    }, [filter, open])

    return (
        <Autocomplete
            disabled={props.onlyRead}
            value={value}
            sx={{ width: 300 }}
            open={open}
            style={{ width: "100%", ...props.style }}
            onOpen={() => {
                setOpen(true);
            }}
            onClose={() => {
                setOpen(false);
            }}
            onChange={(event: any, newValue: IDictionary | null) => {
                setOptions(newValue ? [newValue, ...options] : options);
                setValue(newValue);
                if (newValue && props.onChange) {
                    props.onChange(newValue)
                }
            }}
            onInputChange={(event, newInputValue) => {
                setFilter(newInputValue);
            }}
            isOptionEqualToValue={(option, value) => option.id === value.id}
            getOptionLabel={(option) => option.displayName || option.description}
            options={options}
            loading={loading}
            renderInput={(params) => (
                <TextField
                    {...params}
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