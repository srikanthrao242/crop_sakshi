// UI strings. Crop/status names come from bilingual dictionaries (display_name / display_name_te), not from here.
export type Lang = "en" | "te";

const en = {
    appName: "CropSakshi",
    tagline: "Crop intelligence & verification",
    signIn: "Sign in", username: "Username", password: "Password", signOut: "Sign out",
    dashboard: "Dashboard", gisMap: "GIS crop map", parcels: "Parcels", verification: "Verification queue",
    stress: "Crop stress", administration: "Administration", users: "Users", roles: "Roles & permissions",
    dictionaries: "Dictionaries", audit: "Audit log", models: "Models",
    season: "Season", village: "Village", allVillages: "All villages in scope",
    totalParcels: "Parcels", totalArea: "Area (ha)", withBooking: "Farmer reported", withPrediction: "With prediction",
    openTasks: "Open inspections", newAlerts: "New stress alerts",
    cropArea: "Crop area by evidence source", registerStatus: "Register status", predictionStatus: "Prediction status",
    farmerReported: "Farmer reported", predicted: "Model predicted", register: "Crop register",
    farmer: "Farmer", model: "Model", officer: "Field officer", supervisor: "Supervisor",
    survey: "Survey no.", area: "Area", status: "Status", confidence: "Confidence", reason: "Reason", assignee: "Assigned to",
    due: "Due", actions: "Actions", assign: "Assign", resolve: "Resolve", dismiss: "Dismiss", createTask: "Request inspection",
    selectParcel: "Select a parcel on the map or list to see its evidence.",
    demoData: "DEMO DATA — synthetic parcels and illustrative predictions. Not official records.",
    illustrative: "Illustrative", experimental: "Experimental model", insufficient: "Insufficient data",
    evidence: "Evidence", history: "History", noData: "No data yet", save: "Save", cancel: "Cancel", search: "Search",
    editLayout: "Edit layout", lockLayout: "Lock layout", language: "తెలుగు",
    newUser: "New user", fullName: "Full name", phone: "Mobile (+91…)", role: "Role", scope: "Area scope", active: "Active",
    observations: "Observations", evidenceCutoff: "Evidence up to", note: "Note", crop: "Crop",
    mine: "Only mine", all: "All",
};
export type StringKey = keyof typeof en;

const te: Record<StringKey, string> = {
    appName: "పంటసాక్షి",
    tagline: "పంట సమాచారం & ధృవీకరణ",
    signIn: "లాగిన్", username: "యూజర్ పేరు", password: "పాస్‌వర్డ్", signOut: "లాగౌట్",
    dashboard: "డాష్‌బోర్డ్", gisMap: "జీఐఎస్ పంట పటం", parcels: "భూములు", verification: "ధృవీకరణ జాబితా",
    stress: "పంట ఒత్తిడి", administration: "నిర్వహణ", users: "వినియోగదారులు", roles: "పాత్రలు & అనుమతులు",
    dictionaries: "నిఘంటువులు", audit: "ఆడిట్ లాగ్", models: "మోడల్స్",
    season: "సీజన్", village: "గ్రామం", allVillages: "అన్ని గ్రామాలు",
    totalParcels: "భూములు", totalArea: "విస్తీర్ణం (హె)", withBooking: "రైతు నమోదు", withPrediction: "అంచనా ఉన్నవి",
    openTasks: "పెండింగ్ తనిఖీలు", newAlerts: "కొత్త ఒత్తిడి సంకేతాలు",
    cropArea: "సాక్ష్య మూలం వారీగా పంట విస్తీర్ణం", registerStatus: "రిజిస్టర్ స్థితి", predictionStatus: "అంచనా స్థితి",
    farmerReported: "రైతు నమోదు", predicted: "మోడల్ అంచనా", register: "పంట రిజిస్టర్",
    farmer: "రైతు", model: "మోడల్", officer: "క్షేత్ర అధికారి", supervisor: "పర్యవేక్షకుడు",
    survey: "సర్వే నం.", area: "విస్తీర్ణం", status: "స్థితి", confidence: "నమ్మకం", reason: "కారణం", assignee: "కేటాయింపు",
    due: "గడువు", actions: "చర్యలు", assign: "కేటాయించు", resolve: "పరిష్కరించు", dismiss: "తోసిపుచ్చు", createTask: "తనిఖీ కోరండి",
    selectParcel: "సాక్ష్యాలు చూడటానికి పటం లేదా జాబితాలో భూమిని ఎంచుకోండి.",
    demoData: "డెమో డేటా — కృత్రిమ భూములు, ఉదాహరణ అంచనాలు. అధికారిక రికార్డులు కావు.",
    illustrative: "ఉదాహరణ", experimental: "ప్రయోగాత్మక మోడల్", insufficient: "సమాచారం సరిపోదు",
    evidence: "సాక్ష్యం", history: "చరిత్ర", noData: "ఇంకా సమాచారం లేదు", save: "సేవ్", cancel: "రద్దు", search: "వెతకండి",
    editLayout: "లేఅవుట్ మార్చు", lockLayout: "లేఅవుట్ లాక్", language: "English",
    newUser: "కొత్త వినియోగదారు", fullName: "పూర్తి పేరు", phone: "మొబైల్ (+91…)", role: "పాత్ర", scope: "ప్రాంత పరిధి", active: "క్రియాశీలం",
    observations: "పరిశీలనలు", evidenceCutoff: "సాక్ష్యం తేదీ వరకు", note: "గమనిక", crop: "పంట",
    mine: "నావి మాత్రమే", all: "అన్నీ",
};

export const strings: Record<Lang, Record<StringKey, string>> = { en, te };
