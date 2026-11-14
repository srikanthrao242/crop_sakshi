import { serverText } from "./serverText";
import { Lang } from "./strings";

/* Phrase table for short UI labels (column headers, field labels, buttons) on admin and tool screens.
 * tr("English") returns the Telugu phrase when Telugu is selected, else the English text unchanged, so a missing entry
 * falls back to English instead of breaking. AppProvider sets the language before its children render. */
let current: Lang = "en";
export const setTrLang = (l: Lang) => { current = l; };
export const tr = (en: string): string => (current === "te" ? TE[en] ?? en : en);
/** Inline pair for sentences built with values, usable outside components: bi(`${n} rows`, `${n} వరుసలు`). */
export const bi = (en: string, te: string): string => (current === "te" ? te : en);
/** Server / ML / file-check text in the UI language (see serverText.ts). */
export const srv = (msg: string | null | undefined): string => serverText(msg, current);

const TE: Record<string, string> = {
    "Built from villages": "గ్రామాల నుండి నిర్మించబడింది", "Parcel": "భూమి", "Training": "శిక్షణ", "Uploaded": "అప్‌లోడ్ చేసినది",
    "Optional. Use it for official district boundaries or Telugu names; otherwise districts come from the village file.":
        "ఐచ్ఛికం. అధికారిక జిల్లా సరిహద్దులు లేదా తెలుగు పేర్ల కోసం వాడండి; లేకుంటే జిల్లాలు గ్రామాల ఫైల్ నుండి వస్తాయి.",
    "Optional. Each mandal names its district by district_code, so import districts first (or import only the village file).":
        "ఐచ్ఛికం. ప్రతి మండలం district_code తో తన జిల్లాను సూచిస్తుంది, కాబట్టి ముందుగా జిల్లాలు దిగుమతి చేయండి (లేదా గ్రామాల ఫైల్ మాత్రమే).",
    "Required. Districts and mandals named in the rows are created if missing; outlines not uploaded are built from the villages.":
        "తప్పనిసరి. వరుసల్లోని జిల్లాలు, మండలాలు లేకుంటే సృష్టించబడతాయి; అప్‌లోడ్ చేయని సరిహద్దులు గ్రామాల నుండి నిర్మించబడతాయి.",
    "One row per survey number (and sub-division) from the Revenue / SS&LR land records. The village must already be loaded. Rows without a boundary are stored with geometry status MISSING.":
        "రెవెన్యూ / SS&LR భూ రికార్డుల నుండి ప్రతి సర్వే నంబర్ (మరియు ఉప-విభాగం) కు ఒక వరుస. గ్రామం ముందే లోడ్ అయి ఉండాలి. సరిహద్దు లేని వరుసలు MISSING స్థితితో సేవ్ అవుతాయి.",
    "10+ characters with a letter and a digit": "10+ అక్షరాలు, కనీసం ఒక అక్షరం మరియు ఒక అంకె",
    "10+ characters with a letter and a digit. Signs the user out everywhere.": "10+ అక్షరాలు, కనీసం ఒక అక్షరం మరియు ఒక అంకె. వినియోగదారు అన్ని చోట్లా లాగౌట్ అవుతారు.",
    "A farmer's village comes from the farmer record.": "రైతు గ్రామం రైతు రికార్డు నుండి వస్తుంది.",
    "A job is already running (started elsewhere); see the list below.": "ఒక పని ఇప్పటికే నడుస్తోంది (వేరే చోట ప్రారంభించారు); కింది జాబితా చూడండి.",
    "Aadhaar — last 4 digits only": "ఆధార్ — చివరి 4 అంకెలు మాత్రమే",
    "Action": "చర్య", "Active": "క్రియాశీలం", "Add": "జోడించు", "Add farmer": "రైతును జోడించు",
    "Add or correct a holding": "భూమిని జోడించు లేదా సరిచేయి",
    "After the farmer is created you can add the survey numbers they hold.": "రైతు సృష్టించిన తర్వాత వారి సర్వే నంబర్లను జోడించవచ్చు.",
    "Agricultural year": "వ్యవసాయ సంవత్సరం", "App language": "యాప్ భాష", "Area": "విస్తీర్ణం", "Area (ha)": "విస్తీర్ణం (హె)",
    "Area held": "కలిగిన విస్తీర్ణం", "Area held (ha)": "కలిగిన విస్తీర్ణం (హె)", "Area on map (ha)": "పటంలో విస్తీర్ణం (హె)",
    "Area updated": "విస్తీర్ణం నవీకరించబడింది", "Boundary": "సరిహద్దు", "Browse": "చూడండి", "By": "ద్వారా",
    "CSV template": "CSV నమూనా", "Can sign in": "లాగిన్ చేయగలరు", "Cancel": "రద్దు", "Change dates": "తేదీలు మార్చు",
    "Choose farmer file": "రైతుల ఫైల్ ఎంచుకోండి", "Choose file": "ఫైల్ ఎంచుకోండి", "Choose records file": "రికార్డుల ఫైల్ ఎంచుకోండి",
    "Close": "మూసివేయి", "Code": "కోడ్", "Crop": "పంట", "Crop records imported": "పంట రికార్డులు దిగుమతి అయ్యాయి",
    "Detail": "వివరం", "Details": "వివరాలు", "Dictionary": "నిఘంటువు", "Difference": "తేడా", "District": "జిల్లా", "Districts": "జిల్లాలు",
    "Done": "పూర్తి", "End": "ముగింపు", "Ended": "ముగిసింది", "Ends": "ముగుస్తుంది", "English": "ఇంగ్లీష్", "Entity": "అంశం",
    "Every village in my area with fields": "నా ప్రాంతంలో పొలాలు ఉన్న ప్రతి గ్రామం", "Expected": "అంచనా విలువ",
    "Farmer": "రైతు", "Farmer registry file (CSV): one row per farmer per survey number": "రైతుల రిజిస్ట్రీ ఫైల్ (CSV): ప్రతి రైతుకు ప్రతి సర్వే నంబర్‌కు ఒక వరుస",
    "Farmer-confirmed": "రైతు నిర్ధారించినవి", "Farmers": "రైతులు", "Farmers (phones)": "రైతులు (ఫోన్లు)", "Farmers imported": "రైతులు దిగుమతి అయ్యారు",
    "File": "ఫైల్", "Find a district, mandal or village (name or code)": "జిల్లా, మండలం లేదా గ్రామం వెతకండి (పేరు లేదా కోడ్)",
    "For example aeo.kokkirala (letters, digits, . _ -)": "ఉదాహరణ aeo.kokkirala (అక్షరాలు, అంకెలు, . _ -)",
    "Format": "ఫార్మాట్", "Full name": "పూర్తి పేరు", "Gender": "లింగం", "GeoJSON template": "GeoJSON నమూనా",
    "Geography imported": "భౌగోళిక వివరాలు దిగుమతి అయ్యాయి", "Holdings saved": "భూములు సేవ్ అయ్యాయి", "Home village": "స్వగ్రామం",
    "Hover for names, click to open": "పేర్ల కోసం మౌస్ ఉంచండి, తెరవడానికి క్లిక్ చేయండి", "Import": "దిగుమతి", "Import history": "దిగుమతి చరిత్ర",
    "Imported": "దిగుమతి అయింది", "In village?": "గ్రామంలో ఉందా?", "Land parcels": "భూములు", "Last sign-in": "చివరి లాగిన్",
    "Last updated": "చివరి నవీకరణ", "Level": "స్థాయి", "Line": "వరుస", "Mandal": "మండలం", "Mandals": "మండలాలు",
    "Mandals named in the file": "ఫైల్‌లో పేర్కొన్న మండలాలు", "Metric": "కొలత", "Mobile (OTP login)": "మొబైల్ (OTP లాగిన్)",
    "Name, phone or passbook": "పేరు, ఫోన్ లేదా పాస్‌బుక్", "Never": "ఎప్పుడూ లేదు", "New password": "కొత్త పాస్‌వర్డ్", "New season": "కొత్త సీజన్",
    "No boundary": "సరిహద్దు లేదు", "No farmer files imported yet.": "ఇంకా రైతుల ఫైళ్ళు దిగుమతి కాలేదు.",
    "No files imported from this screen yet.": "ఈ స్క్రీన్ నుండి ఇంకా ఫైళ్ళు దిగుమతి కాలేదు.",
    "No land parcels in this village yet. Import them under Import → 4. Land parcels.": "ఈ గ్రామంలో ఇంకా భూములు లేవు. దిగుమతి → 4. భూములు లో దిగుమతి చేయండి.",
    "No records imported yet.": "ఇంకా రికార్డులు దిగుమతి కాలేదు.", "No survey numbers linked yet.": "ఇంకా సర్వే నంబర్లు అనుసంధానం కాలేదు.",
    "No: check": "లేదు: తనిఖీ చేయండి", "None.": "ఏదీ లేదు.", "OK": "సరే", "Observed": "గమనించిన విలువ",
    "Only a system administrator can change this account.": "ఈ ఖాతాను సిస్టమ్ అడ్మినిస్ట్రేటర్ మాత్రమే మార్చగలరు.",
    "Order": "క్రమం", "Parcel area": "భూమి విస్తీర్ణం", "Parcels": "భూములు", "Passbook": "పాస్‌బుక్", "Password reset": "పాస్‌వర్డ్ రీసెట్ అయింది",
    "Past crop records": "గత పంట రికార్డులు",
    "Past-season crop records (CSV): one row per survey number, season and crop": "గత సీజన్ పంట రికార్డులు (CSV): ప్రతి సర్వే నంబర్, సీజన్, పంటకు ఒక వరుస",
    "Pattadar passbook number": "పట్టాదారు పాస్‌బుక్ నంబర్", "Phone": "ఫోన్", "Problem": "సమస్య",
    "Re-read images already done": "ఇప్పటికే చదివిన చిత్రాలను మళ్ళీ చదవండి", "Record area (ha)": "రికార్డు విస్తీర్ణం (హె)",
    "Recorded by": "నమోదు చేసినవారు", "Reset": "రీసెట్", "Reset password": "పాస్‌వర్డ్ రీసెట్", "Result": "ఫలితం",
    "Rows read": "చదివిన వరుసలు", "Rows ready": "సిద్ధమైన వరుసలు", "Rows with problems": "సమస్యలున్న వరుసలు", "Run": "నడపండి",
    "Satellite update": "ఉపగ్రహ నవీకరణ", "Save": "సేవ్", "Save area (transfer)": "విస్తీర్ణం సేవ్ (బదిలీ)", "Save details": "వివరాలు సేవ్",
    "Saved": "సేవ్ అయింది", "Season": "సీజన్", "Select a role": "ఒక పాత్రను ఎంచుకోండి", "Share": "వాటా", "Share (0–1)": "వాటా (0–1)",
    "Show retired": "విరమించినవి చూపు", "Signed in": "లాగిన్ అయ్యారు", "Simulated / test data": "అనుకరణ / పరీక్ష డేటా", "Skipped": "వదిలివేయబడింది",
    "Source": "మూలం", "Source reference": "మూల సూచన", "Sown": "విత్తినది", "Starts": "మొదలవుతుంది", "Survey number": "సర్వే నంబర్",
    "Survey numbers": "సర్వే నంబర్లు", "Survey numbers with a crop booked (your area)": "పంట నమోదైన సర్వే నంబర్లు (మీ ప్రాంతం)",
    "Survey numbers × seasons": "సర్వే నంబర్లు × సీజన్లు", "Sy.No": "సర్వే నం.", "Tenant rows": "కౌలుదారు వరుసలు", "Tenure": "హక్కు రకం",
    "Train": "శిక్షణ", "Train crop model": "పంట మోడల్ శిక్షణ", "Training readiness": "శిక్షణ సన్నద్ధత", "Uploads": "అప్‌లోడ్‌లు",
    "User created": "వినియోగదారు సృష్టించబడ్డారు", "Village": "గ్రామం", "Village code": "గ్రామ కోడ్", "Villages": "గ్రామాలు",
    "Villages drawn": "గీసిన గ్రామాలు", "Warning": "హెచ్చరిక", "When": "ఎప్పుడు", "Where": "ఎక్కడ",
    "Where these boundaries come from": "ఈ సరిహద్దులు ఎక్కడి నుండి వచ్చాయి", "Where these records come from": "ఈ రికార్డులు ఎక్కడి నుండి వచ్చాయి",
    "Where this file comes from": "ఈ ఫైల్ ఎక్కడి నుండి వచ్చింది", "Who": "ఎవరు", "With boundary": "సరిహద్దుతో", "Withdraw": "ఉపసంహరించు",
    "Withdraw this upload?": "ఈ అప్‌లోడ్‌ను ఉపసంహరించాలా?", "Works at": "పని చేసే చోటు",
    "You can leave this page; the job keeps running and appears in the list below.": "మీరు ఈ పేజీ వదిలి వెళ్ళవచ్చు; పని కొనసాగుతుంది, కింది జాబితాలో కనిపిస్తుంది.",
    "e.g. DAO Nalgonda crop booking, Kharif 2025-26, letter no. …": "ఉదా. DAO నల్గొండ పంట నమోదు, ఖరీఫ్ 2025-26, లేఖ నం. …",
    "e.g. PMFBY portal export, Nalgonda, 1 Aug 2026": "ఉదా. PMFBY పోర్టల్ ఎగుమతి, నల్గొండ, 1 ఆగస్టు 2026",
    "e.g. Revenue RoR-1B extract, Chinthapally, Nov 2026": "ఉదా. రెవెన్యూ RoR-1B సారం, చింతపల్లి, నవంబర్ 2026",
    "No labelled crops yet. Labels come from AEO inspections, MAO resolutions, past crop records and farmer confirmations, never from satellite runs.": "ఇంకా లేబుల్ చేసిన పంటలు లేవు. లేబుళ్లు AEO తనిఖీలు, MAO పరిష్కారాలు, గత పంట రికార్డులు, రైతు నిర్ధారణల నుండి వస్తాయి — ఉపగ్రహ రన్‌ల నుండి ఎప్పుడూ కాదు.",
    "Skipped rows are not imported; fix the file and import it again (safe to repeat). Warnings are imported but worth checking.": "వదిలిన వరుసలు దిగుమతి కావు; ఫైల్ సరిచేసి మళ్ళీ దిగుమతి చేయండి (మళ్ళీ చేయడం సురక్షితం). హెచ్చరికలు దిగుమతి అవుతాయి కానీ తనిఖీ చేయదగినవి.",
    "Saved by hand = \"Verified by officer\". End a holding when the land is sold or the tenancy stops; the history is kept.": "చేతితో సేవ్ చేసినది = \"అధికారి ధృవీకరించినది\". భూమి అమ్మినప్పుడు లేదా కౌలు ముగిసినప్పుడు హోల్డింగ్‌ను ముగించండి; చరిత్ర ఉంచబడుతుంది.",
    "From the Revenue land record (RoR-1B / pattadar passbook extract). A farmer holding three survey numbers has three rows with the same phone. Owners and tenants of the same survey number each get a row. Villages and survey numbers must already be loaded under Geography. The phone becomes the farmer's OTP login. Give only the last 4 digits of Aadhaar, never the full number.": "రెవెన్యూ భూ రికార్డు (RoR-1B / పట్టాదారు పాస్‌బుక్ సారం) నుండి. మూడు సర్వే నంబర్లు ఉన్న రైతుకు ఒకే ఫోన్‌తో మూడు వరుసలు. ఒకే సర్వే నంబర్ యజమానులు, కౌలుదారులు ఒక్కొక్కరికి ఒక వరుస. గ్రామాలు, సర్వే నంబర్లు ముందుగా భౌగోళికంలో లోడ్ అయి ఉండాలి. ఫోన్ రైతు OTP లాగిన్ అవుతుంది. ఆధార్ చివరి 4 అంకెలు మాత్రమే ఇవ్వండి, పూర్తి నంబర్ ఎప్పుడూ కాదు.",
    "Every farmer file imported from this screen, newest first. Click a row for the skipped rows and warnings.": "ఈ స్క్రీన్ నుండి దిగుమతి చేసిన ప్రతి రైతు ఫైల్, కొత్తవి ముందు. వదిలిన వరుసలు, హెచ్చరికల కోసం వరుసపై క్లిక్ చేయండి.",
    "Rows with problems are skipped (rows without a boundary are still imported). Fix the file and import again.": "సమస్యలున్న వరుసలు వదిలివేయబడతాయి (సరిహద్దు లేని వరుసలు ఇంకా దిగుమతి అవుతాయి). ఫైల్ సరిచేసి మళ్ళీ దిగుమతి చేయండి.",
    "Your role cannot edit geography (CS_EDIT_GEOGRAPHY). Sign out and in again after a permission change.": "మీ పాత్ర భౌగోళిక వివరాలు మార్చలేదు (CS_EDIT_GEOGRAPHY). అనుమతి మారిన తర్వాత లాగౌట్ చేసి మళ్ళీ లాగిన్ అవ్వండి.",
    "Districts without an outline, built from their villages. Uploaded outlines are not touched.": "సరిహద్దు లేని జిల్లాలు, వాటి గ్రామాల నుండి తయారవుతాయి. అప్‌లోడ్ చేసిన సరిహద్దులు మారవు.",
    "Every file imported from this screen, newest first. Click a row for the full result and the rows that were skipped.": "ఈ స్క్రీన్ నుండి దిగుమతి చేసిన ప్రతి ఫైల్, కొత్తవి ముందు. పూర్తి ఫలితం, వదిలిన వరుసల కోసం వరుసపై క్లిక్ చేయండి.",
    "The insurer's or scheme portal's list of policies: which crop and how much area each farmer insured on which survey number. Each declaration is then compared with the crop register and the mapped field. A mismatch is a reason to check, not proof of fraud.": "బీమా సంస్థ లేదా పథకం పోర్టల్ పాలసీల జాబితా: ఏ రైతు ఏ సర్వే నంబర్‌లో ఏ పంటకు ఎంత విస్తీర్ణం బీమా చేశారు. ప్రతి ప్రకటనను పంట రిజిస్టర్ మరియు కొలిచిన పొలంతో పోలుస్తారు. తేడా తనిఖీకి కారణం మాత్రమే, మోసానికి రుజువు కాదు.",
    "SIMULATED sample (Kokkirala Gouraram)": "SIMULATED నమూనా (కొక్కిరాల గౌరారం)",
    "R2 insured as paddy (verified cotton), R6 at 0.45 ha (field 0.20 ha), R4 as paddy (satellite: cotton)": "R2 వరిగా బీమా (ధృవీకరణ: పత్తి), R6 0.45 హె (పొలం 0.20 హె), R4 వరిగా (ఉపగ్రహం: పత్తి)",
    "Real declarations: make sure the data agreement allows this use. Names are shown only to officers in the area.": "నిజమైన ప్రకటనలు: డేటా ఒప్పందం ఈ వినియోగాన్ని అనుమతిస్తుందని నిర్ధారించుకోండి. పేర్లు ఆ ప్రాంత అధికారులకు మాత్రమే కనిపిస్తాయి.",
    "The season is created with booking closed. Open booking when farmers should start reporting crops.": "సీజన్ నమోదు మూసివేసి సృష్టించబడుతుంది. రైతులు పంటలు నమోదు చేయాల్సినప్పుడు నమోదు తెరవండి.",
    "A season is what farmers book crops against and what satellite runs and reports are grouped by. Farmers can report a crop only while its booking is open.": "రైతులు పంటలు నమోదు చేసేది, ఉపగ్రహ రన్‌లు మరియు నివేదికలు సమూహం చేయబడేది సీజన్ ఆధారంగా. నమోదు తెరిచి ఉన్నప్పుడే రైతులు పంట నమోదు చేయగలరు.",
    "Minimum to run training. Records and farmer reports help the model learn, but it is released only if, on officer-verified fields in villages it hasn't seen,": "శిక్షణకు కనీస అవసరం. రికార్డులు, రైతు నివేదికలు మోడల్ నేర్చుకోవడానికి సహాయపడతాయి, కానీ అది చూడని గ్రామాలలో అధికారి ధృవీకరించిన పొలాలపై ఈ షరతులు నెరవేరితేనే విడుదల అవుతుంది:",
    "every crop, with ≥ 5 verified fields per crop": "ప్రతి పంటకు, ఒక్కో పంటకు ≥ 5 ధృవీకరించిన పొలాలతో",
};
