// CropSakshi field theme: warm paper canvas (from the water_measure mobile system) + leaf green primary.
// Status colors match the web dashboard and are always paired with an icon + label.
export const theme = {
  ink: '#16210F',
  inkSoft: '#4B5546',
  muted: '#76806F',
  canvas: '#F6F3EA',
  surface: '#FFFEFA',
  line: '#E3DED0',
  primary: '#2E6B3A',
  primaryDark: '#1F4D29',
  primaryPale: '#E3EEE0',
  soil: '#8A6D3B',
  good: '#0CA30C',
  warning: '#B97F00', // darker step of status-warning for text-on-paper contrast
  warningFill: '#FAB219',
  critical: '#D03B3B',
  neutral: '#8C8A82',
  radius: 18,
  touch: 52, // minimum touch target (outdoor, gloves, sunlight)
};

export type StatusGroup = 'verified' | 'awaiting' | 'disputed' | 'nodata';
export const statusGroup = (s?: string | null): StatusGroup => {
  switch (s) {
    case 'RESOLVED': case 'OFFICER_VERIFIED': case 'FARMER_CONFIRMED': return 'verified';
    case 'AWAITING_FARMER': return 'awaiting';
    case 'DISPUTED': return 'disputed';
    default: return 'nodata';
  }
};
export const GROUP_STYLE: Record<StatusGroup, { color: string; icon: string }> = {
  verified: { color: theme.good, icon: '✓' },
  awaiting: { color: theme.warning, icon: '⏳' },
  disputed: { color: theme.critical, icon: '!' },
  nodata: { color: theme.neutral, icon: '?' },
};
