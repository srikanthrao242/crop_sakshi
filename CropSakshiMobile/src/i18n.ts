export type Lang = 'te' | 'en';

const en = {
  appName: 'CropSakshi', tagline: 'Your crop, your record',
  farmerLogin: 'Farmer', officerLogin: 'Officer', phone: 'Mobile number', sendOtp: 'Send OTP', otp: 'Enter OTP', verify: 'Verify & sign in',
  username: 'Username', password: 'Password', signIn: 'Sign in', serverUrl: 'Server URL', changeNumber: 'Change number',
  myLands: 'My lands', tasks: 'Inspections', sync: 'Sync', profile: 'Profile',
  season: 'Season', survey: 'Survey no.', area: 'Area', noLands: 'No land is linked to your number yet. Contact your AEO.',
  satelliteSays: 'Satellite estimate', yourReport: 'Your report', finalCrop: 'Final crop (after field check)', youReported: 'You reported', officerCheck: 'Field officer check',
  isThisRight: 'Is this crop correct?', yesCorrect: 'Yes, correct', noDifferent: 'No, it is different',
  reportCrop: 'Report crop', updateReport: 'Update report', whichCrop: 'Which crop is sown?', confidence: 'confidence',
  sowingDate: 'Sowing date (YYYY-MM-DD)', irrigation: 'Water source', cropArea: 'Area (hectares)', addIntercrop: 'Add intercrop',
  submit: 'Submit', cancel: 'Cancel', back: 'Back', saved: 'Saved', queued: 'Saved on phone. Will send when online.',
  illustrative: 'Demo estimate (illustrative)', insufficient: 'Not enough clear satellite images yet',
  tooEarly: 'Too early in the season to tell from the satellite. Please book your crop.', earlyEstimate: 'Early-season estimate — please confirm or correct',
  noEstimate: 'No satellite estimate yet', pending: 'Waiting to send', sendNow: 'Send now', nothingPending: 'Everything is sent',
  todayTasks: 'Inspections assigned to you', noTasks: 'No inspections assigned', navigate: 'Navigate', inspect: 'Inspect',
  captureGps: 'Capture GPS', gpsAccuracy: 'accuracy', gpsNeeded: 'GPS location is required', observedCrop: 'Crop seen in field',
  notes: 'Notes', farmerSays: 'Farmer says', modelSays: 'Model says', reason: 'Reason', due: 'Due',
  language: 'భాష: తెలుగు', signOut: 'Sign out', demo: 'DEMO data — not official records', offline: 'Offline — showing saved data',
  verified: 'Verified', awaiting: 'Please confirm', disputed: 'Under verification', nodata: 'Not reported', ha: 'ha',
};
export type StringKey = keyof typeof en;

const te: Record<StringKey, string> = {
  appName: 'పంటసాక్షి', tagline: 'మీ పంట, మీ రికార్డు',
  farmerLogin: 'రైతు', officerLogin: 'అధికారి', phone: 'మొబైల్ నంబర్', sendOtp: 'OTP పంపండి', otp: 'OTP నమోదు చేయండి', verify: 'ధృవీకరించి లాగిన్',
  username: 'యూజర్ పేరు', password: 'పాస్‌వర్డ్', signIn: 'లాగిన్', serverUrl: 'సర్వర్ URL', changeNumber: 'నంబర్ మార్చండి',
  myLands: 'నా భూములు', tasks: 'తనిఖీలు', sync: 'సింక్', profile: 'ప్రొఫైల్',
  season: 'సీజన్', survey: 'సర్వే నం.', area: 'విస్తీర్ణం', noLands: 'మీ నంబర్‌కు ఇంకా భూమి అనుసంధానం కాలేదు. మీ AEO ని సంప్రదించండి.',
  satelliteSays: 'ఉపగ్రహ అంచనా', yourReport: 'మీ నమోదు', finalCrop: 'తుది పంట (క్షేత్ర తనిఖీ తర్వాత)', youReported: 'మీరు నమోదు చేసింది', officerCheck: 'క్షేత్ర అధికారి తనిఖీ',
  isThisRight: 'ఈ పంట సరైనదేనా?', yesCorrect: 'అవును, సరైనది', noDifferent: 'కాదు, వేరే పంట',
  reportCrop: 'పంట నమోదు', updateReport: 'నమోదు మార్చండి', whichCrop: 'ఏ పంట వేశారు?', confidence: 'నమ్మకం',
  sowingDate: 'విత్తిన తేదీ (YYYY-MM-DD)', irrigation: 'నీటి వనరు', cropArea: 'విస్తీర్ణం (హెక్టార్లు)', addIntercrop: 'అంతర పంట జోడించండి',
  submit: 'సమర్పించండి', cancel: 'రద్దు', back: 'వెనక్కి', saved: 'సేవ్ అయింది', queued: 'ఫోన్‌లో సేవ్ అయింది. నెట్ వచ్చాక పంపుతుంది.',
  illustrative: 'డెమో అంచనా (ఉదాహరణ)', insufficient: 'ఇంకా స్పష్టమైన ఉపగ్రహ చిత్రాలు లేవు',
  tooEarly: 'సీజన్ ఇంకా మొదట్లో ఉంది, ఉపగ్రహం ఇంకా చెప్పలేదు. దయచేసి మీ పంటను నమోదు చేయండి.', earlyEstimate: 'సీజన్ తొలి అంచనా — దయచేసి నిర్ధారించండి లేదా సరిచేయండి',
  noEstimate: 'ఇంకా ఉపగ్రహ అంచనా లేదు', pending: 'పంపాల్సినవి', sendNow: 'ఇప్పుడు పంపండి', nothingPending: 'అన్నీ పంపబడ్డాయి',
  todayTasks: 'మీకు కేటాయించిన తనిఖీలు', noTasks: 'తనిఖీలు లేవు', navigate: 'దారి చూపు', inspect: 'తనిఖీ',
  captureGps: 'GPS తీసుకోండి', gpsAccuracy: 'ఖచ్చితత్వం', gpsNeeded: 'GPS స్థానం అవసరం', observedCrop: 'పొలంలో కనిపించిన పంట',
  notes: 'గమనికలు', farmerSays: 'రైతు చెప్పింది', modelSays: 'మోడల్ అంచనా', reason: 'కారణం', due: 'గడువు',
  language: 'Language: English', signOut: 'లాగౌట్', demo: 'డెమో డేటా — అధికారిక రికార్డులు కావు', offline: 'ఆఫ్‌లైన్ — సేవ్ చేసిన సమాచారం',
  verified: 'ధృవీకరించబడింది', awaiting: 'దయచేసి నిర్ధారించండి', disputed: 'ధృవీకరణలో ఉంది', nodata: 'నమోదు కాలేదు', ha: 'హె.',
};

export const strings: Record<Lang, Record<StringKey, string>> = { en, te };
