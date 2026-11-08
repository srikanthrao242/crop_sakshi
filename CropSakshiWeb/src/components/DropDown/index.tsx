import React, { useCallback, useEffect, useState } from "react";
import {
    Autocomplete,
    CircularProgress, debounce,
    FormControl,
    InputLabel,
    MenuItem,
    Select,
    SelectChangeEvent
} from "@mui/material";
import { IDictionaryType } from "../../api/Schema";
import uuid from "react-uuid";
import TextField from "@mui/material/TextField";
import {
    AutocompleteChangeDetails,
    AutocompleteChangeReason,
    AutocompleteValue
} from "@mui/material/useAutocomplete/useAutocomplete";
import { DictionaryTypeActions } from "../../api/actions/DictionaryTypeActions";


export interface DictionaryTypeDropdownProps {
    style?: React.CSSProperties,
    onChange?: (value: IDictionaryType) => void | null,
    onChangeId?: (value: string) => null
    value?: IDictionaryType,
    valueId?: string,
    code?: string,
    label?: string,
}

export default function DictionaryTypeDropdown(props: DictionaryTypeDropdownProps) {
    const [open, setOpen] = React.useState(false);
    const [options, setOptions] = React.useState<readonly IDictionaryType[]>([]);
    const loading = open && options.length === 0;
    const [filter, setFilter] = useState("")

    useEffect(() => {
        DictionaryTypeActions.GetEntityListFilter(
            { description: filter, code: filter },
            100, 0
        ).then(results => {
            if (results !== null && !("error" in results))
                setOptions(results?.payload ? results.payload : [])
        })
    }, [])

    useEffect(() => {
        debounce(() =>
            DictionaryTypeActions.GetEntityListFilter(
                { description: filter, code: filter },
                100, 0
            ).then(results => {
                if (results !== null && !("error" in results))
                    setOptions(results?.payload ? results.payload : [])
            }), 100)
    }, [filter, open])

    const [value, setValue] = useState<IDictionaryType | null>()

    useEffect(() => {
        if (props.code)
            setFilter(props.code)
    }, [props.code]);

    const onChange = (e: React.SyntheticEvent<Element, Event>,
        value: IDictionaryType | null,
        reason: AutocompleteChangeReason,
        details?: AutocompleteChangeDetails<IDictionaryType>) => {


    }
    // const handleChange = (event: SelectChangeEvent) => {
    //     setValue(event.target.value);
    // };
    let id = uuid()
    return (
        <Autocomplete
            id="asynchronous-demo"
            sx={{ width: 300 }}
            open={open}
            style={{ width: "100%", ...props.style }}
            onOpen={() => {
                setOpen(true);
            }}
            onClose={() => {
                setOpen(false);
            }}
            onChange={(event: any, newValue: IDictionaryType | null) => {
                setOptions(newValue ? [newValue, ...options] : options);
                setValue(newValue);
                if (props.onChange && newValue)
                    props.onChange(newValue)
            }}
            onInputChange={(event, newInputValue) => {
                setFilter(newInputValue);
            }}
            isOptionEqualToValue={(option, value) => option.id === value.id}
            getOptionLabel={(option) => option.description}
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