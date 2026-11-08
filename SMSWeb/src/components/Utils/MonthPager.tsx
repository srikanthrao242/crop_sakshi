import { Box, IconButton, Typography } from '@mui/material';
import NavigateBeforeIcon from '@mui/icons-material/NavigateBefore';
import NavigateNextIcon from '@mui/icons-material/NavigateNext';

export interface MonthYearValue {
  month: number;
  year: number;
}

export const normalizeMonthYear = (
  month?: number | string | null,
  year?: number | string | null,
  fallbackDate: Date = new Date(),
): MonthYearValue => {
  const parsedMonth = Number(month);
  const parsedYear = Number(year);

  return {
    month: Number.isFinite(parsedMonth) && parsedMonth >= 1 && parsedMonth <= 12 ? parsedMonth : fallbackDate.getMonth() + 1,
    year: Number.isFinite(parsedYear) && parsedYear > 0 ? parsedYear : fallbackDate.getFullYear(),
  };
};

export const stepMonthYear = (value: MonthYearValue, step: number): MonthYearValue => {
  const nextDate = new Date(value.year, value.month - 1 + step, 1);

  return {
    month: nextDate.getMonth() + 1,
    year: nextDate.getFullYear(),
  };
};

export const formatMonthYearLabel = (value: MonthYearValue): string =>
  new Intl.DateTimeFormat(undefined, { month: 'long', year: 'numeric' }).format(new Date(value.year, value.month - 1, 1));

interface MonthPagerProps {
  value: MonthYearValue;
  onChange: (value: MonthYearValue) => void;
}

export default function MonthPager({ value, onChange }: MonthPagerProps) {
  return (
    <Box
      sx={{
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        gap: 1,
        border: 1,
        borderColor: 'divider',
        borderRadius: 1,
        px: 1,
        py: 0.5,
        minHeight: 40,
      }}
    >
      <IconButton size="small" onClick={() => onChange(stepMonthYear(value, -1))} aria-label="Previous month">
        <NavigateBeforeIcon />
      </IconButton>
      <Typography variant="body2" sx={{ minWidth: 120, textAlign: 'center', fontWeight: 600 }}>
        {formatMonthYearLabel(value)}
      </Typography>
      <IconButton size="small" onClick={() => onChange(stepMonthYear(value, 1))} aria-label="Next month">
        <NavigateNextIcon />
      </IconButton>
    </Box>
  );
}
