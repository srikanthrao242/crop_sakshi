/* Telugu for text that the SERVER writes in English: API messages (toasts, errors, import problems) and the
 * explanations the satellite/ML service stores (prediction reasons, stress "why flagged").
 *
 * The backend keeps one language (English) so logs, audit and the database stay uniform; the app translates what it
 * shows. Lookup order: exact message → pattern with numbers/names → the same for each "; "-separated part
 * (ML reasons are built that way). Anything unknown stays in English rather than breaking.
 *
 * Master copy: CropSakshiWeb/src/i18n/serverText.ts; CropSakshiMobile/src/serverText.ts is a copy — keep them identical. */

export type TextLang = "en" | "te";

const CROPS: Record<string, string> = {
    cotton: "పత్తి", paddy: "వరి", maize: "మొక్కజొన్న", redgram: "కంది", "red gram": "కంది", soybean: "సోయాబీన్",
    chilli: "మిరప", groundnut: "వేరుశనగ", jowar: "జొన్న", bengalgram: "శనగ", "bengal gram": "శనగ", sugarcane: "చెరకు",
    turmeric: "పసుపు", fallow: "బీడు", other: "ఇతర",
};
const crop = (c: string) => CROPS[c.toLowerCase().replace(/_/g, " ")] ?? CROPS[c.toLowerCase().replace(/_/g, "")] ?? c;

const EXACT: Record<string, string> = {
    // sign-in and session
    "DEV mode: OTP is printed in the backend log": "డెవలప్‌మెంట్ మోడ్: OTP సర్వర్ లాగ్‌లో ఉంది (SMS పంపబడదు)",
    "If the number is registered, an OTP has been sent": "నంబర్ నమోదై ఉంటే, OTP పంపబడింది",
    "Incorrect OTP": "OTP తప్పు", "OTP expired. Request a new one.": "OTP గడువు ముగిసింది. కొత్తది అడగండి.",
    "Too many attempts. Request a new OTP.": "చాలా ప్రయత్నాలు. కొత్త OTP అడగండి.",
    "Please wait 30 seconds before requesting another OTP": "మరో OTP అడగడానికి 30 సెకన్లు ఆగండి",
    "Enter a 10-digit Indian mobile number with +91": "+91 తో 10 అంకెల భారతీయ మొబైల్ నంబర్ ఇవ్వండి",
    "Enter a 10-digit Indian mobile number": "10 అంకెల భారతీయ మొబైల్ నంబర్ ఇవ్వండి",
    "Valid +91 mobile number required": "సరైన +91 మొబైల్ నంబర్ అవసరం",
    "Invalid username or password": "యూజర్ పేరు లేదా పాస్‌వర్డ్ తప్పు", "Account not found": "ఖాతా కనబడలేదు",
    "Session expired": "సెషన్ గడువు ముగిసింది. మళ్ళీ లాగిన్ అవ్వండి", "No connection": "ఇంటర్నెట్ కనెక్షన్ లేదు",
    "You do not have permission for this action": "ఈ చర్యకు మీకు అనుమతి లేదు",
    "Unexpected server error": "అనుకోని సర్వర్ లోపం", "Request failed": "అభ్యర్థన విఫలమైంది",
    "Something went wrong": "ఏదో తప్పు జరిగింది",
    "Farmers sign in with OTP and have no password": "రైతులు OTP తో లాగిన్ అవుతారు, వారికి పాస్‌వర్డ్ ఉండదు",
    "Password changed": "పాస్‌వర్డ్ మార్చబడింది", "Password is required": "పాస్‌వర్డ్ తప్పనిసరి",
    "Password must be at least 10 characters with a letter and a digit": "పాస్‌వర్డ్ కనీసం 10 అక్షరాలు, ఒక అక్షరం మరియు ఒక అంకెతో ఉండాలి",
    "Password reset; user must sign in again": "పాస్‌వర్డ్ రీసెట్ అయింది; వినియోగదారు మళ్ళీ లాగిన్ అవ్వాలి",
    "Password reset": "పాస్‌వర్డ్ రీసెట్ అయింది",
    // farmer crop booking and confirmation
    "Crop booking saved": "పంట నమోదు సేవ్ అయింది", "Crop booking is open": "పంట నమోదు తెరవబడింది",
    "Crop booking is closed": "పంట నమోదు మూసివేయబడింది", "Crop booking is closed for this season": "ఈ సీజన్‌కు పంట నమోదు మూసివేయబడింది",
    "Add at least one crop": "కనీసం ఒక పంటను జోడించండి", "A crop is listed twice": "ఒక పంట రెండుసార్లు ఇవ్వబడింది",
    "Each crop area must be greater than zero": "ప్రతి పంట విస్తీర్ణం సున్నా కంటే ఎక్కువ ఉండాలి",
    "Sowing date must be within the season": "విత్తిన తేదీ సీజన్‌లోనే ఉండాలి",
    "Several farmers hold this survey number: choose who is reporting": "ఈ సర్వే నంబర్ పలువురు రైతులకు ఉంది: ఎవరు నమోదు చేస్తున్నారో ఎంచుకోండి",
    "This farmer does not hold the survey number": "ఈ రైతుకు ఈ సర్వే నంబర్ లేదు",
    "Only farmers have linked parcels": "అనుసంధానించిన భూములు రైతులకు మాత్రమే ఉంటాయి",
    "Only the linked farmer can confirm this crop": "అనుసంధానించిన రైతు మాత్రమే ఈ పంటను నిర్ధారించగలరు",
    "Confirmed crop must match the predicted crop": "నిర్ధారించిన పంట అంచనా పంటతో సరిపోలాలి",
    "Nothing to confirm: no crop was predicted": "నిర్ధారించడానికి ఏమీ లేదు: ఏ పంటా అంచనా వేయబడలేదు",
    "Thank you for confirming.": "నిర్ధారించినందుకు ధన్యవాదాలు.",
    "Thank you. A field officer will verify the crop.": "ధన్యవాదాలు. క్షేత్ర అధికారి పంటను ధృవీకరిస్తారు.",
    "The prediction has been updated. Please review the latest result.": "అంచనా నవీకరించబడింది. తాజా ఫలితాన్ని చూడండి.",
    // inspections, tasks, stress
    "GPS location is required for a field inspection": "క్షేత్ర తనిఖీకి GPS స్థానం తప్పనిసరి",
    "Invalid GPS coordinates": "GPS నిర్దేశాంకాలు చెల్లవు", "Inspection recorded": "తనిఖీ నమోదైంది",
    "Inspection assigned": "తనిఖీ కేటాయించబడింది", "Inspection task created": "తనిఖీ పని సృష్టించబడింది",
    "Task assigned": "పని కేటాయించబడింది", "Task resolved": "పని పూర్తయింది", "Task is already resolved": "పని ఇప్పటికే పూర్తయింది",
    "Task belongs to a different parcel": "ఈ పని వేరే భూమికి చెందినది",
    "This task is assigned to another officer": "ఈ పని మరో అధికారికి కేటాయించబడింది",
    "Tasks can only be assigned to field officers": "పనులను క్షేత్ర అధికారులకు మాత్రమే కేటాయించవచ్చు",
    "Field officer is not assigned to this parcel's village": "ఈ భూమి గ్రామానికి ఆ క్షేత్ర అధికారి కేటాయించబడలేదు",
    "A reason is required to resolve a task": "పనిని ముగించడానికి కారణం తప్పనిసరి", "A reason is required": "కారణం తప్పనిసరి",
    "An open task with this reason already exists for the parcel": "ఈ కారణంతో ఈ భూమికి ఇప్పటికే ఒక తెరిచిన పని ఉంది",
    "An open stress inspection already exists for this parcel": "ఈ భూమికి ఇప్పటికే ఒక తెరిచిన ఒత్తిడి తనిఖీ ఉంది",
    "Alert dismissed": "హెచ్చరిక తోసిపుచ్చబడింది",
    "Say what was found or why it is dismissed": "ఏమి కనుగొన్నారో లేదా ఎందుకు తోసిపుచ్చారో రాయండి",
    // seasons
    "Season created (booking is closed until you open it)": "సీజన్ సృష్టించబడింది (మీరు తెరిచే వరకు నమోదు మూసి ఉంటుంది)",
    "Season updated": "సీజన్ నవీకరించబడింది", "The end date must be after the start date": "ముగింపు తేదీ ప్రారంభ తేదీ తర్వాత ఉండాలి",
    "Close booking before retiring the season": "సీజన్‌ను విరమించే ముందు నమోదును మూసివేయండి",
    "This season is retired; make it active first": "ఈ సీజన్ విరమించబడింది; ముందుగా దాన్ని క్రియాశీలం చేయండి",
    "Agricultural year must look like 2026-27": "వ్యవసాయ సంవత్సరం 2026-27 లాగా ఉండాలి",
    "Unknown season type code": "తెలియని సీజన్ రకం కోడ్",
    // farmers and holdings
    "Farmer saved": "రైతు వివరాలు సేవ్ అయ్యాయి", "Farmers imported": "రైతులు దిగుమతి అయ్యారు", "Farmer name is missing": "రైతు పేరు లేదు",
    "Full name is required": "పూర్తి పేరు తప్పనిసరి", "Land holding saved": "భూమి వివరాలు సేవ్ అయ్యాయి",
    "Land holding ended": "భూమి హక్కు ముగించబడింది", "Farmer linked to parcel": "రైతు భూమికి అనుసంధానించబడ్డారు",
    "Farmer is already linked to this parcel": "రైతు ఇప్పటికే ఈ భూమికి అనుసంధానించబడ్డారు",
    "Another farmer already has this phone number": "ఈ ఫోన్ నంబర్ ఇప్పటికే వేరే రైతుకు ఉంది",
    "Another farmer already has this passbook number": "ఈ పాస్‌బుక్ నంబర్ ఇప్పటికే వేరే రైతుకు ఉంది",
    "Aadhaar: give only the last 4 digits (never the full number)": "ఆధార్: చివరి 4 అంకెలు మాత్రమే ఇవ్వండి (పూర్తి నంబర్ ఎప్పుడూ కాదు)",
    "Aadhaar: give only the last 4 digits": "ఆధార్: చివరి 4 అంకెలు మాత్రమే ఇవ్వండి",
    "Area held must be between 0 and 1000 ha": "కలిగిన విస్తీర్ణం 0 నుండి 1000 హె. మధ్య ఉండాలి",
    "Area must be between 0 and 1000 ha": "విస్తీర్ణం 0 నుండి 1000 హె. మధ్య ఉండాలి", "Areas must be >= 0": "విస్తీర్ణాలు 0 లేదా ఎక్కువ ఉండాలి",
    "Share must be more than 0 and at most 1 (e.g. 0.5 for half)": "వాటా 0 కంటే ఎక్కువ, గరిష్ఠం 1 ఉండాలి (ఉదా. సగానికి 0.5)",
    "Passbook number may use only letters, digits, / and - (max 40)": "పాస్‌బుక్ నంబర్‌లో అక్షరాలు, అంకెలు, / మరియు - మాత్రమే (గరిష్ఠం 40)",
    "Passbook number may use only letters, digits, / and -": "పాస్‌బుక్ నంబర్‌లో అక్షరాలు, అంకెలు, / మరియు - మాత్రమే",
    "A farmer's village is set from the farmer record, not here": "రైతు గ్రామం రైతు రికార్డు నుండి వస్తుంది, ఇక్కడ కాదు",
    "Survey number is missing": "సర్వే నంబర్ లేదు", "Record already exists": "రికార్డు ఇప్పటికే ఉంది",
    // users and administration
    "User created": "వినియోగదారు సృష్టించబడ్డారు", "User updated": "వినియోగదారు నవీకరించబడ్డారు", "Area updated": "విస్తీర్ణం నవీకరించబడింది",
    "Saved": "సేవ్ అయింది", "Ended": "ముగిసింది",
    "Username is required (letters, digits, . _ -)": "యూజర్ పేరు తప్పనిసరి (అక్షరాలు, అంకెలు, . _ -)",
    "Choose at least one village": "కనీసం ఒక గ్రామాన్ని ఎంచుకోండి",
    "Only a system administrator can change this user's area": "ఈ వినియోగదారు ప్రాంతాన్ని సిస్టమ్ నిర్వాహకులు మాత్రమే మార్చగలరు",
    "Only a system administrator can create this role": "ఈ పాత్రను సిస్టమ్ నిర్వాహకులు మాత్రమే సృష్టించగలరు",
    "Only a system administrator can edit this user": "ఈ వినియోగదారుని సిస్టమ్ నిర్వాహకులు మాత్రమే మార్చగలరు",
    "Only a system administrator can grant state-wide access": "రాష్ట్రవ్యాప్త అనుమతిని సిస్టమ్ నిర్వాహకులు మాత్రమే ఇవ్వగలరు",
    "Only a system administrator can reset this password": "ఈ పాస్‌వర్డ్‌ను సిస్టమ్ నిర్వాహకులు మాత్రమే రీసెట్ చేయగలరు",
    "Dictionary entry created": "నిఘంటువు అంశం సృష్టించబడింది", "Dictionary entry updated": "నిఘంటువు అంశం నవీకరించబడింది",
    "Code and display name are required": "కోడ్ మరియు పేరు తప్పనిసరి",
    // imports
    "Geography imported": "భౌగోళిక వివరాలు దిగుమతి అయ్యాయి", "Parcels imported": "భూములు దిగుమతి అయ్యాయి",
    "Crop records imported": "పంట రికార్డులు దిగుమతి అయ్యాయి", "Insurance declarations imported": "బీమా ప్రకటనలు దిగుమతి అయ్యాయి",
    "Mandal and district boundaries rebuilt": "మండల మరియు జిల్లా సరిహద్దులు తిరిగి నిర్మించబడ్డాయి",
    "Nothing to import": "దిగుమతి చేయడానికి ఏమీ లేదు",
    "Some mandals/villages reference an unknown district/mandal code": "కొన్ని మండలాలు/గ్రామాలు తెలియని జిల్లా/మండల కోడ్‌ను సూచిస్తున్నాయి",
    "OFFICIAL parcels must come from the authorised cadastral import": "అధికారిక భూములు అనుమతించిన కాడాస్ట్రల్ దిగుమతి నుండే రావాలి",
    "Unknown crop code": "తెలియని పంట కోడ్", "Unknown crop code in rows": "వరుసలలో తెలియని పంట కోడ్", "Invalid crop code": "పంట కోడ్ చెల్లదు",
    "Insured area must be between 0 and 1000 ha": "బీమా విస్తీర్ణం 0 నుండి 1000 హె. మధ్య ఉండాలి",
    "Sum insured can't be negative": "బీమా మొత్తం ప్రతికూలంగా ఉండకూడదు",
    "Policy reference is missing (or longer than 60 characters)": "పాలసీ నంబర్ లేదు (లేదా 60 అక్షరాల కంటే పొడవు)",
    "Scheme is missing (or longer than 60 characters)": "పథకం పేరు లేదు (లేదా 60 అక్షరాల కంటే పొడవు)",
    "Say where the file comes from (insurer / portal export and date)": "ఫైల్ ఎక్కడి నుండి వచ్చిందో రాయండి (బీమా సంస్థ / పోర్టల్ ఎగుమతి మరియు తేదీ)",
    "Say where the records come from (e.g. 'DAO Nalgonda crop booking Kharif 2025-26, letter no. ...')":
        "రికార్డులు ఎక్కడి నుండి వచ్చాయో రాయండి (ఉదా. 'DAO నల్లగొండ పంట నమోదు ఖరీఫ్ 2025-26, లేఖ నం. ...')",
    "Recorded-by role is too long (max 40 characters)": "నమోదు చేసిన వారి పాత్ర చాలా పొడవు (గరిష్ఠం 40 అక్షరాలు)",
    // satellite / ML jobs
    "Satellite update started": "ఉపగ్రహ నవీకరణ ప్రారంభమైంది", "Training started": "శిక్షణ ప్రారంభమైంది",
    "A job is running": "ఒక పని నడుస్తోంది", "Job already finished": "పని ఇప్పటికే పూర్తయింది",
    "No mapped survey numbers in the chosen area": "ఎంచుకున్న ప్రాంతంలో పటంలో ఉన్న సర్వే నంబర్లు లేవు",
    "Another satellite or training job is still running. Wait for it to finish (see the list below).":
        "మరో ఉపగ్రహ లేదా శిక్షణ పని ఇంకా నడుస్తోంది. అది పూర్తయ్యే వరకు ఆగండి (కింది జాబితా చూడండి).",
    "Run (the ML service may have restarted; see Processing jobs)": "పని (ML సేవ పునఃప్రారంభమై ఉండవచ్చు; ప్రాసెసింగ్ పనులు చూడండి)",
    // file checks done in the browser before upload
    "The file is empty": "ఫైల్ ఖాళీగా ఉంది",
    "Not valid JSON": "సరైన JSON కాదు", "Expected a GeoJSON FeatureCollection": "GeoJSON FeatureCollection కావాలి",
    "No geometry: imported without boundary": "జ్యామితి లేదు: సరిహద్దు లేకుండా దిగుమతి అవుతుంది",
    "village_code and survey_number are required": "village_code మరియు survey_number తప్పనిసరి",
    "aadhaar_last4: give only the last 4 digits (never the full Aadhaar number)": "aadhaar_last4: చివరి 4 అంకెలు మాత్రమే ఇవ్వండి (పూర్తి ఆధార్ నంబర్ ఎప్పుడూ కాదు)",
    // ML explanation parts
    "no peak": "గరిష్ఠం లేదు", "early flooding signal": "ప్రారంభ నీటి నిల్వ సంకేతం",
    "No cloud-free observation after July": "జూలై తర్వాత మేఘాలు లేని పరిశీలన లేదు",
    "RandomForest on season phenology features": "సీజన్ పంట-దశ లక్షణాలపై RandomForest నమూనా",
};

type Rule = [RegExp, (m: RegExpMatchArray) => string];
const RULES: Rule[] = [
    // --- API messages with values
    [/^Stopped by the operator at site (\d+) of (\d+); run the same update again to continue \(stored scenes are skipped\)$/,
        m => `ఆపరేటర్ ${m[2]} ప్రాంతాల్లో ${m[1]}వ ప్రాంతం వద్ద ఆపారు; కొనసాగించడానికి అదే నవీకరణ మళ్ళీ నడపండి (సేవ్ అయిన చిత్రాలు దాటవేయబడతాయి)`],
    [/^Stopped by the operator after (\d+) of (\d+) sites(?: \((.+)\))?; restart the same run to continue - stored scenes are skipped$/,
        m => `ఆపరేటర్ ${m[2]} ప్రాంతాల్లో ${m[1]} తర్వాత ఆపారు${m[3] ? ` (${m[3]})` : ""}; కొనసాగించడానికి అదే రన్ మళ్ళీ ప్రారంభించండి - సేవ్ అయిన చిత్రాలు దాటవేయబడతాయి`],
    [/^Total crop area ([\d.]+) ha exceeds parcel area ([\d.]+) ha$/, m => `మొత్తం పంట విస్తీర్ణం ${m[1]} హె., భూమి విస్తీర్ణం ${m[2]} హె. కంటే ఎక్కువ`],
    [/^You appear to be ([\d.]+) m from the parcel\. Inspect on site\.$/, m => `మీరు భూమి నుండి ${m[1]} మీ. దూరంలో ఉన్నట్లు కనిపిస్తోంది. స్థలంలోనే తనిఖీ చేయండి.`],
    [/^A season can last at most (\d+) days$/, m => `సీజన్ గరిష్ఠంగా ${m[1]} రోజులు ఉండవచ్చు`],
    [/^Agricultural year '(.+)' must look like 2025-26$/, m => `వ్యవసాయ సంవత్సరం '${m[1]}' 2025-26 లాగా ఉండాలి`],
    [/^The season must start between 1 Apr (\d+) and 31 Mar (\d+) for agricultural year (\S+)$/, m => `వ్యవసాయ సంవత్సరం ${m[3]} కు సీజన్ 1 ఏప్రిల్ ${m[1]} నుండి 31 మార్చి ${m[2]} మధ్య ప్రారంభం కావాలి`],
    [/^This season ended on (\S+); booking cannot be opened$/, m => `ఈ సీజన్ ${m[1]} న ముగిసింది; నమోదు తెరవలేము`],
    [/^Season (\S+) (\S+) does not exist \(create it under Seasons first\)$/, m => `సీజన్ ${m[1]} ${m[2]} లేదు (ముందుగా సీజన్లలో సృష్టించండి)`],
    [/^Season (\S+) (\S+) has not ended; its crops come from booking and field inspections$/, m => `సీజన్ ${m[1]} ${m[2]} ఇంకా ముగియలేదు; దాని పంటలు నమోదు మరియు క్షేత్ర తనిఖీల నుండి వస్తాయి`],
    [/^Crop '(.+)' is not in the crop dictionary( \(add it.*\))?$/, m => `'${m[1]}' పంట నిఘంటువులో లేదు` + (m[2] ? " (పరిపాలన → నిఘంటువులు లో జోడించండి, లేదా దాని కోడ్ వాడండి)" : "")],
    [/^Declared on (\S+) is far outside this season \((.+)\)$/, m => `ప్రకటన తేదీ ${m[1]} ఈ సీజన్‌కు (${m[2]}) చాలా దూరంగా ఉంది`],
    [/^Phone '(.+)' is not a 10-digit Indian mobile number$/, m => `ఫోన్ '${m[1]}' 10 అంకెల భారతీయ మొబైల్ నంబర్ కాదు`],
    [/^Phone (\S+) already belongs to the officer account '([^']*)'/, m => `ఫోన్ ${m[1]} ఇప్పటికే అధికారి ఖాతా '${m[2]}' కు చెందినది`],
    [/^This phone belongs to the officer account '([^']*)'/, m => `ఈ ఫోన్ అధికారి ఖాతా '${m[1]}' కు చెందినది`],
    [/^Passbook (\S+) already belongs to another farmer/, m => `పాస్‌బుక్ ${m[1]} ఇప్పటికే వేరే రైతుకు చెందినది`],
    [/^Phone (\S+) has (\d+) different passbook numbers in this file/, m => `ఫోన్ ${m[1]} కు ఈ ఫైల్‌లో ${m[2]} వేర్వేరు పాస్‌బుక్ నంబర్లు ఉన్నాయి`],
    [/^Phone (\S+) has different names/, m => `ఫోన్ ${m[1]} కు ఈ ఫైల్‌లో వేర్వేరు పేర్లు ఉన్నాయి`],
    [/^Tenure '(.+)' must be one of (.+)$/, m => `హక్కు రకం '${m[1]}' వీటిలో ఒకటి కావాలి: ${m[2]}`],
    [/^Policy (.+) repeats row (\d+)$/, m => `పాలసీ ${m[1]} వరుస ${m[2]} ను పునరావృతం చేస్తోంది`],
    [/^Repeats row (\d+) \(same farmer and survey number\)$/, m => `వరుస ${m[1]} పునరావృతం (అదే రైతు మరియు సర్వే నంబర్)`],
    [/^Repeats row (\d+) \(same survey number, season and crop\)$/, m => `వరుస ${m[1]} పునరావృతం (అదే సర్వే నంబర్, సీజన్ మరియు పంట)`],
    [/^Survey number (.+) is not in village (\S+) \(import the parcel first\)$/, m => `సర్వే నంబర్ ${m[1]} గ్రామం ${m[2]} లో లేదు (ముందుగా భూమిని దిగుమతి చేయండి)`],
    [/^Survey number (.+) is not mapped in village (\S+)$/, m => `సర్వే నంబర్ ${m[1]} గ్రామం ${m[2]} లో పటంలో లేదు`],
    [/^Survey number (.+) matches (\d+) parcels/, m => `సర్వే నంబర్ ${m[1]} కు ${m[2]} భూములు సరిపోలుతున్నాయి`],
    [/^Sy\. (.+): insured ([\d.]+) ha, mapped field is ([\d.]+) ha$/, m => `సర్వే ${m[1]}: బీమా ${m[2]} హె., పటంలో పొలం ${m[3]} హె.`],
    [/^Sy\. (.+) has (\d+) policies in this file \(rows (.+)\)$/, m => `సర్వే ${m[1]} కు ఈ ఫైల్‌లో ${m[2]} పాలసీలు ఉన్నాయి (వరుసలు ${m[3]})`],
    [/^Sy\. (.+): crops total ([\d.]+) ha, mapped field is ([\d.]+) ha$/, m => `సర్వే ${m[1]}: పంటలు మొత్తం ${m[2]} హె., పటంలో పొలం ${m[3]} హె.`],
    [/^Sy\. (.+) has (\d+) crops and none covers 75% of the area: stored, but not used for training$/, m => `సర్వే ${m[1]} లో ${m[2]} పంటలు, ఏదీ 75% విస్తీర్ణంలో లేదు: సేవ్ చేయబడింది, కానీ శిక్షణకు వాడబడదు`],
    [/^Sy\.No (.+): owners hold ([\d.]+) ha in total but the mapped field is ([\d.]+) ha$/, m => `సర్వే నం. ${m[1]}: యజమానుల మొత్తం ${m[2]} హె., కానీ పటంలో పొలం ${m[3]} హె.`],
    [/^Sy\.No (.+): shares add up to (\d+)%$/, m => `సర్వే నం. ${m[1]}: వాటాల మొత్తం ${m[2]}%`],
    [/^Village code (\S+) is not loaded( \(import it under Geography first\))?$/, m => `గ్రామ కోడ్ ${m[1]} లోడ్ కాలేదు` + (m[2] ? " (ముందుగా భౌగోళికంలో దిగుమతి చేయండి)" : "")],
    [/^Village code (\S+) is outside your assigned area$/, m => `గ్రామ కోడ్ ${m[1]} మీకు కేటాయించిన ప్రాంతానికి బయట ఉంది`],
    [/^The satellite\/ML service is not running at .+$/, () => "ఉపగ్రహ/ML సేవ నడవడం లేదు"],
    [/^The satellite\/ML service is not configured: (.+)$/, m => `ఉపగ్రహ/ML సేవ అమర్చబడలేదు: ${m[1]}`],
    // --- file checks done in the browser (column names stay as in the file)
    [/^Missing column\(s\): (.+)$/, m => `ఫైల్‌లో లేని కాలమ్‌లు: ${m[1]}`],
    [/^Missing propert\(ies\): (.+)$/, m => `ఫైల్‌లో లేని లక్షణాలు: ${m[1]}`],
    [/^Empty: (.+)$/, m => `ఖాళీగా ఉన్నాయి: ${m[1]}`],
    [/^(\w+) is empty$/, m => `${m[1]} ఖాళీగా ఉంది`],
    [/^(\w+) '(.*)' must be (?:a number )?above 0$/, m => `${m[1]} '${m[2]}' 0 కంటే ఎక్కువ సంఖ్య కావాలి`],
    [/^(\w+) '(.*)' must be above 0 and at most 1$/, m => `${m[1]} '${m[2]}' 0 కంటే ఎక్కువ, గరిష్ఠం 1 ఉండాలి`],
    [/^(\w+) '(.*)' must be yyyy-mm-dd$/, m => `${m[1]} '${m[2]}' yyyy-mm-dd రూపంలో ఉండాలి`],
    [/^(\w+) '(.*)' must look like 2025-26$/, m => `${m[1]} '${m[2]}' 2025-26 లాగా ఉండాలి`],
    [/^(\w+) '(.*)' must be one of (.+)$/, m => `${m[1]} '${m[2]}' వీటిలో ఒకటి కావాలి: ${m[3]}`],
    [/^Geometry is (\w+), expected Polygon or MultiPolygon: imported without boundary$/, m => `జ్యామితి ${m[1]}, Polygon లేదా MultiPolygon కావాలి: సరిహద్దు లేకుండా దిగుమతి అవుతుంది`],
    [/^District code (\S+) is "(.*)" on line (\d+) but "(.*)" here$/, m => `జిల్లా కోడ్ ${m[1]} వరుస ${m[3]} లో "${m[2]}", ఇక్కడ "${m[4]}"`],
    [/^Mandal code (\S+) is "(.*)" \(district (\S+)\) on line (\d+) but "(.*)" \(district (\S+)\) here$/, m => `మండల కోడ్ ${m[1]} వరుస ${m[4]} లో "${m[2]}" (జిల్లా ${m[3]}), ఇక్కడ "${m[5]}" (జిల్లా ${m[6]})`],
    [/^recorded_area_ha "(.*)" is not a positive number$/, m => `recorded_area_ha "${m[1]}" ధన సంఖ్య కాదు`],
    [/^(.+) is already used on line (\d+)$/, m => `${m[1]} ఇప్పటికే వరుస ${m[2]} లో వాడబడింది`],
    // --- ML: prediction reasons (one "; " part each)
    [/^Early estimate on day (\d+) of the season: (\S+) ([\d.]+)$/, m => `సీజన్ ${m[1]}వ రోజున ముందస్తు అంచనా: ${crop(m[2])} ${m[3]}`],
    [/^Too early to tell on day (\d+): best guesses (\S+) ([\d.]+)(?:, (\S+) ([\d.]+))?$/,
        m => `${m[1]}వ రోజున ఇంకా చెప్పలేం: ఉత్తమ అంచనాలు ${crop(m[2])} ${m[3]}` + (m[4] ? `, ${crop(m[4])} ${m[5]}` : "")],
    [/^day-(\d+) model: right on (\d+)% of the fields it was sure about in (mandals|villages) it never saw \((\d+)% of fields were sure\)$/,
        m => `${m[1]}వ రోజు మోడల్: చూడని ${m[3] === "mandals" ? "మండలాల్లో" : "గ్రామాల్లో"} నిశ్చితమైన పొలాల్లో ${m[2]}% సరైనవి (${m[4]}% పొలాలు నిశ్చితం)`],
    [/^(\d+)% right on fields growing a different crop from the rest of their village$/,
        m => `గ్రామంలోని మిగతా పొలాల కంటే వేరే పంట వేసిన పొలాల్లో ${m[1]}% సరైనవి`],
    [/^No crop model for (\w+) yet: officer verifications in this season train one \(15 verified fields per crop from 3 villages\)$/,
        m => `${m[1] === "Rabi" ? "రబీ" : m[1] === "Kharif" ? "ఖరీఫ్" : m[1]} కి ఇంకా పంట మోడల్ లేదు: ఈ సీజన్‌లో అధికారుల ధృవీకరణలతో ఒకటి తయారవుతుంది (3 గ్రామాల నుండి ఒక్కో పంటకు 15 ధృవీకరించిన పొలాలు)`],
    [/^Experimental phenology rules: (.+)$/, m => "ప్రయోగాత్మక పంట-దశ నియమాలు: " + m[1].split(", ").map(part).join(", ")],
    [/^peak NDVI ([\d.]+) on day (\d+)$/, m => `గరిష్ఠ NDVI ${m[1]} (రోజు ${m[2]})`],
    [/^(\d+) green days$/, m => `${m[1]} పచ్చని రోజులు`],
    [/^radar VV min (-?[\d.]+) dB$/, m => `రాడార్ VV కనిష్ఠం ${m[1]} dB`],
    [/^(\d+) clear scenes$/, m => `${m[1]} మేఘాలు లేని చిత్రాలు`],
    [/^top two classes too close \((\S+) ([\d.]+) vs (\S+) ([\d.]+)\)$/, m => `మొదటి రెండు పంటలు చాలా దగ్గరగా ఉన్నాయి (${crop(m[1])} ${m[2]}, ${crop(m[3])} ${m[4]})`],
    [/^harvest (expected|observed) ~(\S+)$/, m => `కోత ${m[1] === "observed" ? "గమనించబడింది" : "అంచనా"} ~${m[2]}`],
    [/^Only (\d+) days of the season observed \(need (\d+)\)$/, m => `సీజన్‌లో ${m[1]} రోజులే గమనించబడ్డాయి (కనీసం ${m[2]} కావాలి)`],
    [/^(\d+) cloud-free observations \(need (\d+)\)$/, m => `${m[1]} మేఘాలు లేని పరిశీలనలు (కనీసం ${m[2]} కావాలి)`],
    // --- ML: crop stress "why flagged" (field alerts and area-wide drops)
    [/^NDVI fell ([\d.]+) below its own best \(([\d.]+)\) in the previous (\d+) days$/, m => `గత ${m[3]} రోజుల్లో తన అత్యుత్తమ విలువ (${m[2]}) కంటే NDVI ${m[1]} తగ్గింది`],
    [/^(\d+) other (.+) fields in the village fell (-?[\d.]+) \(median\) on (\S+)$/, m => `అదే రోజు (${m[4]}) గ్రామంలోని మరో ${m[1]} ${crop(m[2])} పొలాలు ${m[3]} (మధ్యస్థం) తగ్గాయి`],
    [/^own best NDVI ([\d.]+) in the previous (\d+) days \(fewer than (\d+) same-crop fields to compare\)$/, m => `గత ${m[2]} రోజుల్లో తన అత్యుత్తమ NDVI ${m[1]} (పోల్చడానికి అదే పంట పొలాలు ${m[3]} కంటే తక్కువ)`],
    [/^(\d+) of (\d+) growing (.+) fields fell >= ([\d.]+) NDVI below their own best in the previous (\d+) days$/, m => `పెరుగుతున్న ${m[2]} ${crop(m[3])} పొలాలలో ${m[1]}, గత ${m[5]} రోజుల్లో తమ అత్యుత్తమ విలువ కంటే NDVI ${m[4]} లేదా ఎక్కువ తగ్గాయి`],
    [/^median ([\d.]+) -> ([\d.]+)$/, m => `మధ్యస్థం ${m[1]} → ${m[2]}`],
];

function part(s: string): string {
    const t = s.trim();
    if (EXACT[t]) return EXACT[t];
    for (const [re, f] of RULES) { const m = t.match(re); if (m) return f(m); }
    return s;
}

/** The server/ML text in the chosen language (unknown text is returned unchanged). */
export function serverText(msg: string | null | undefined, lang: TextLang): string {
    if (!msg) return msg ?? "";
    if (lang !== "te") return msg;
    if (EXACT[msg.trim()]) return EXACT[msg.trim()];   // whole sentences that contain "; " themselves
    const whole = part(msg);                             // whole-message patterns (some contain "; " themselves)
    if (whole !== msg) return whole;
    return msg.includes("; ") ? msg.split("; ").map(part).join("; ") : part(msg);
}
