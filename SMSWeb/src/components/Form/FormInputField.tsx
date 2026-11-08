import { useFormContext, Controller, ControllerProps } from 'react-hook-form';
import { TextField, Checkbox, FormControlLabel, MenuItem, TextareaAutosize } from '@mui/material';
import DictionaryDropdown, { DictionaryDropdownProps } from '../DropDown/DictionaryDropdown';
import DataDropdown, { DataDropdownProps } from '../DropDown/DataDropdown';
import { DatePicker, DateTimePicker, LocalizationProvider } from '@mui/x-date-pickers';
import { AdapterMoment } from '@mui/x-date-pickers/AdapterMoment';
import moment from 'moment';
import MultiSelectDataDropdown, { MultiSelectDataDropdownProps } from '../DropDown/MultiSelectDropDown';
import { useEffect, useState } from 'react';


export interface GridItemProps {
  xs?: number;
  sm?: number;
}

export interface FormInputFieldProps<T> {
  label: string;
  name: keyof T; // Use keyof T to ensure name is a valid key of type T
  registerName?: string; // Use keyof T to ensure name is a valid key of type T
  type?: 'text' | 'number' | 'checkbox' | 'date' | 'datetime-local' | 'password' | 'double' | 'react-node' | 'year' | 'month' | 'secure-text' | 'text-area' | 'file';
  isRequired?: boolean; // Changed from required to isRequired
  isRequiredFC?: () => boolean; // Changed from required to isRequired
  validate?: (value: T[keyof T]) => string | undefined;
  controlProps?: Partial<ControllerProps>; // Additional props for Controller
  onValueChange?: (value: T[keyof T]) => void; // Optional onChange callback
  onFileChange?: (value: string) => void; // Optional onChange callback
  gridItem?: GridItemProps;
  value?: T[keyof T];
  onlyRead?: boolean;
  onlyReadFC?: () => boolean;
  inputData?: any;
  dictionaryDropdownProps?: DictionaryDropdownProps;
  dataDropdownProps?: DataDropdownProps<any>;
  multiSelectDataDropdownProps?: MultiSelectDataDropdownProps<any>;
  reactNode?: JSX.Element
}

export const FormInputField = <T extends {}, H extends {}>({
  label,
  name,
  registerName,
  type = 'text',
  isRequired = false, // Default isRequired to false
  validate: externalValidate, // Store external validate prop
  controlProps = {},
  onValueChange,
  value,
  dictionaryDropdownProps,
  multiSelectDataDropdownProps,
  dataDropdownProps,
  onlyRead = false,
  onlyReadFC = () => onlyRead,
  isRequiredFC = () => isRequired,
  onFileChange,
  reactNode,
  inputData
}: FormInputFieldProps<T>) => {
  const { control, formState: { errors }, setValue } = useFormContext();

  // Default validation function based on isRequired prop
  const validate = (value: T[keyof T]) => {
    if (isRequiredFC() && !value) {
      return `${label} is required`; // Default error message for required fields
    }
    if (externalValidate) {
      return externalValidate(value); // Use external validate function if provided
    }
    return undefined; // No validation errors
  };
  const [image, setImage] = useState('');

  useEffect(() => {
    if (image && onFileChange) {
      onFileChange(image)
    }
  }, [image])

  const handleFileChange = (event: React.ChangeEvent<HTMLInputElement>) => {
    const file = event.target.files?.[0];
    if (file) {
      const reader = new FileReader();
      reader.onloadend = () => {
        const result = reader.result as string;
        setImage(result)
        if (result && onValueChange) {
          onValueChange(result as T[keyof T]);
        }
      };
      reader.readAsDataURL(file);
    }
  };
  const renderInput = () => {
    switch (type) {
      case 'checkbox':
        return (
          <FormControlLabel
            control={
              <Checkbox
                disabled={onlyReadFC()}
                defaultChecked={value} // Use defaultChecked instead of checked for controlled components with RHF
                name={name as string}
                color="primary"
                error={errors[name as string] ? errors[name as string] : undefined}
                {...(control as any).register(registerName || name as string, { validate })}
                onChange={(e) => {
                  if (onValueChange) {
                    onValueChange(e.target.checked as T[keyof T]);
                  }
                }}
                {...controlProps}
              />
            }
            label={label}
          />
        );
      case 'password':
        return (
          <TextField
            disabled={onlyReadFC()}
            fullWidth
            label={label}
            type="password"
            InputLabelProps={{
              shrink: true,
            }}
            name={name as string}
            defaultValue={value} // Use defaultValue for date inputs with RHF
            error={errors[name as string] ? errors[name as string] : undefined}
            helperText={<>{errors[name as string]?.message}</>}
            {...(control as any).register(registerName || name as string, { validate })}
            onChange={(e) => {
              if (onValueChange) onValueChange(e.target.value as T[keyof T]);
            }}
            {...controlProps}
          />
        );
      case 'date':
        return (
          <TextField
            disabled={onlyReadFC()}
            label={label}
            sx={{ width: "100%" }}
            type="date"
            defaultValue={value}
            InputLabelProps={{
              shrink: true,
            }}
            {...(control as any).register(registerName || name as string, { validate })}
            onChange={(e) => {
              if (onValueChange) onValueChange(e.target.value as T[keyof T]);
            }}
            {...controlProps}
          />
        );
      case 'year':
        return (
          <TextField
            select
            fullWidth
            label={label}
            InputLabelProps={{
              shrink: true,
            }}
            name={name as string}
            defaultValue={value}
            error={errors[name as string] ? errors[name as string] : undefined}
            helperText={<>{errors[name as string]?.message}</>}
            {...(control as any).register(registerName || name as string, { validate })}
            onChange={(e) => {
              if (onValueChange) onValueChange(e.target.value as T[keyof T]);
            }}
            {...controlProps}
            SelectProps={{
              MenuProps: {
                PaperProps: {
                  style: {
                    maxHeight: 200, // Limits the height of the dropdown to 200px
                  },
                },
              },
            }}
          >
            {Array.from({ length: 50 }, (_, i) => (
              <MenuItem key={i} value={new Date().getUTCFullYear() - i}>
                {new Date().getUTCFullYear() - i}
              </MenuItem>
            ))}
          </TextField>
        );
      case 'month':
        return (
          <TextField
            select
            fullWidth
            label={label}
            InputLabelProps={{
              shrink: true,
            }}
            name={name as string}
            defaultValue={value}
            error={errors[name as string] ? errors[name as string] : undefined}
            helperText={<>{errors[name as string]?.message}</>}
            {...(control as any).register(registerName || name as string, { validate })}
            onChange={(e) => {
              if (onValueChange) onValueChange(e.target.value as T[keyof T]);
            }}
            SelectProps={{
              MenuProps: {
                PaperProps: {
                  style: {
                    maxHeight: 200, // Limits the height of the dropdown to 200px
                  },
                },
              },
            }}
            {...controlProps}
          >
            {Array.from({ length: 12 }, (_, i) => {
              const value = i + 1;
              return (
                <MenuItem key={i} value={value}>
                  {value}
                </MenuItem>
              );
            })}

          </TextField>
        )
      case 'text-area':
        return (
          <TextareaAutosize
            disabled={onlyReadFC()}
            maxRows={8}
            fullWidth
            label={label}
            inputProps={{
              step: 0.1,
            }}
            name={name as string}
            defaultValue={value}
            error={!!errors[name as string]}
            helperText={<>{errors[name as string]?.message}</>}
            {...(control as any).register(registerName || name as string, { validate })}
            onChange={(e) => {
              if (onValueChange) {
                onValueChange(e.target.value as T[keyof T]);
              }
            }}
            {...controlProps}
          />
        );
      case 'double':
        return (
          <TextField
            disabled={onlyReadFC()}
            fullWidth
            label={label}
            inputProps={{
              step: 0.1,
            }}
            type={type}
            name={name as string}
            defaultValue={value}
            error={!!errors[name as string]}
            helperText={<>{errors[name as string]?.message}</>}
            {...(control as any).register(registerName || name as string, { validate })}
            onChange={(e) => {
              if (onValueChange) {
                onValueChange(e.target.value as T[keyof T]);
              }
            }}
            {...controlProps}
          />
        );
      case 'file':
        return (
          <TextField
            disabled={onlyReadFC()}
            fullWidth
            label={label}
            inputProps={{
              step: 0.1,
            }}
            type={'file'}
            name={name as string}
            error={!!errors[name as string]}
            helperText={<>{errors[name as string]?.message}</>}
            {...(control as any).register(registerName || name as string, { validate })}
            onChange={handleFileChange}
            {...controlProps}
          />
        );
      case 'react-node':
        return <>{reactNode}</>;
      case 'text':
      case 'number':
      default:
        return (
          <TextField
            disabled={onlyReadFC()}
            fullWidth
            label={label}
            type={type}
            name={name as string}
            defaultValue={value}
            error={!!errors[name as string]}
            helperText={<>{errors[name as string]?.message}</>}
            {...(control as any).register(registerName || name as string, { validate })}
            onChange={(e) => {
              if (onValueChange) {
                onValueChange(e.target.value as T[keyof T]);
              }
            }}
            {...controlProps}
          />
        );
    }
  };

  return (
    <>
      {type === "datetime-local" ? (
        <Controller
          name={registerName || name as string}
          control={control}
          rules={{ required: isRequired }}
          render={({ field }) => (
            <LocalizationProvider dateAdapter={AdapterMoment}>
              <DateTimePicker
                {...field} // Spread all field properties, including error and helperText
                label={label}
                defaultValue={value && moment(value)}
                value={field.value ? moment(field.value) : null} // Ensure value is a moment object
                onChange={(newValue) => field.onChange(newValue ? newValue.toISOString() : null)}
                sx={{ width: '100%' }}
              />
            </LocalizationProvider>
          )}
        />
      ) : multiSelectDataDropdownProps ? (<MultiSelectDataDropdown {...multiSelectDataDropdownProps}
        onlyRead={onlyReadFC()}
        onChange={(value) => {
          if (multiSelectDataDropdownProps.onChange) {
            multiSelectDataDropdownProps.onChange(value)
          }
          return (control as any).register(registerName || name as string, (value as any).id, { validate })
        }} />) : dataDropdownProps ? (
          <DataDropdown
            {...dataDropdownProps}
            onlyRead={onlyReadFC()}
            onChange={(value) => {
              if (dataDropdownProps.onChange) {
                dataDropdownProps.onChange(value)
              }
              return (control as any).register(registerName || name as string, (value as any).id, { validate })
            }} />) :
        dictionaryDropdownProps ? (
          <DictionaryDropdown
            {...dictionaryDropdownProps}
            onlyRead={onlyReadFC()}
            onChange={(value) => {
              if (dictionaryDropdownProps.onChange) {
                dictionaryDropdownProps.onChange(value)
              }
              return (control as any).register(registerName || name as string, value.id, { validate })
            }}
          />
        ) : (
          <Controller
            name={(registerName || name) as string}
            control={control}
            defaultValue={value}
            render={({ field }) => renderInput()}
          />
        )}
    </>
  );
};

export default FormInputField;
