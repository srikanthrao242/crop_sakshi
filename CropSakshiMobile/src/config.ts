import { Platform } from 'react-native';

// Dev defaults: Android emulator reaches the host via 10.0.2.2. Change on the login screen (stored) for a device.
export const DEFAULT_API_URL = Platform.OS === 'android' ? 'http://10.0.2.2:9100/' : 'http://localhost:9100/';
