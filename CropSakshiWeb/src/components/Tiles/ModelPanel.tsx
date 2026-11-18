import { Accordion, AccordionDetails, AccordionSummary, Box, Button, Chip, Dialog, DialogActions, DialogContent, DialogTitle, LinearProgress, Stack,
    Table, TableBody, TableCell, TableHead, TableRow, ToggleButton, ToggleButtonGroup, Tooltip, Typography } from "@mui/material";
import ExpandMoreIcon from "@mui/icons-material/ExpandMore";
import { useEffect, useRef, useState } from "react";
import { CropReadiness, EarlyDayMetrics, ModelVersion, TrainingReadiness } from "../../api/Types";
import { useApp } from "../../context/AppContext";
import { bi, tr } from "../../i18n/tr";
import { INK, SERIES, STATUS } from "../Common/viz";

/** Right panel of Processing jobs: one card per season type (which crops its model can name, how accurate it is in plain
 *  words, which crops it learns next), then training readiness, then the model history. Every number comes from the
 *  readiness endpoint or the model's stored validation metrics; nothing here is a setting. */
export function ModelPanel({ r, models }: { r: TrainingReadiness | null; models: ModelVersion[] }) {
    const { dict } = useApp();
    const [accuracyOf, setAccuracyOf] = useState<{ model: ModelVersion; seasonType: string } | null>(null);
    const labelled = r?.bySeasonType ?? [];
    const seasonTypes = (dict["CS_SEASON_TYPE"] ?? []).map(e => e.code);
    const types = [...labelled.map(s => s.seasonType), ...seasonTypes.filter(c => !labelled.some(s => s.seasonType === c))];
    return (
        <Box>
            <SectionTitle>{bi("Crop models", "పంట మోడళ్లు")}</SectionTitle>
            <Stack spacing={1.25} sx={{ mb: 2 }}>
                {types.map(st => (
                    <SeasonCard key={st} seasonType={st} r={r} models={models}
                        onAccuracy={m => setAccuracyOf({ model: m, seasonType: st })} />
                ))}
            </Stack>
            {r && <ReadinessSection r={r} />}
            <ModelHistory models={models} />
            {accuracyOf && <AccuracyDialog model={accuracyOf.model} seasonType={accuracyOf.seasonType} onClose={() => setAccuracyOf(null)} />}
        </Box>
    );
}

const NOT_CROPS = new Set(["FALLOW", "OTHER"]);
const pct = (x: number | null | undefined) => (x == null ? "–" : `${Math.round(100 * x)}%`);
const newest = (models: ModelVersion[], name: string) =>
    models.filter(m => m.name === name).sort((a, b) => b.createdAt.localeCompare(a.createdAt))[0];
const fmtDate = (s: string) => new Date(s).toLocaleDateString("en-IN", { day: "numeric", month: "short", year: "numeric" });

function SectionTitle({ children }: { children: React.ReactNode }) {
    return <Typography variant="overline" component="div" sx={{ color: INK.secondary, lineHeight: 1.6, mb: 0.5 }}>{children}</Typography>;
}

function StateChip({ kind }: { kind: "released" | "experimental" | "rules" | "none" }) {
    const spec = {
        released: { c: STATUS.good, t: bi("Released", "విడుదలైంది") },
        experimental: { c: STATUS.warning, t: bi("Experimental", "ప్రయోగాత్మకం") },
        rules: { c: STATUS.neutral, t: bi("Expert rules", "నిపుణుల నియమాలు") },
        none: { c: STATUS.neutral, t: bi("No model yet", "ఇంకా మోడల్ లేదు") },
    }[kind];
    return <Chip size="small" variant="outlined" label={spec.t} sx={{ height: 22, borderColor: spec.c, color: INK.primary }}
        icon={<span style={{ width: 8, height: 8, borderRadius: 4, marginLeft: 8, background: spec.c }} />} />;
}

function SeasonCard({ seasonType, r, models, onAccuracy }: {
    seasonType: string; r: TrainingReadiness | null; models: ModelVersion[]; onAccuracy: (m: ModelVersion) => void;
}) {
    const { label, dict } = useApp();
    const st = seasonType.toLowerCase();
    const full = newest(models, `cropsakshi-rf-${st}`);
    const early = newest(models, `cropsakshi-early-${st}`);
    const rules = !full && seasonType === "KHARIF" ? newest(models, "cropsakshi-phenology-rules") : undefined;
    const m = full ?? rules;
    const known = (m?.cropClasses ?? []).filter(c => !NOT_CROPS.has(c));
    const stReady = r?.bySeasonType?.find(s => s.seasonType === seasonType);
    const waiting = (stReady?.crops ?? []).filter(c => !known.includes(c.cropCode) && !NOT_CROPS.has(c.cropCode));
    const labelledHere = new Set((stReady?.crops ?? []).map(c => c.cropCode));
    const unseen = (dict["CS_CROP"] ?? []).map(e => e.code).filter(c => !NOT_CROPS.has(c) && !known.includes(c) && !labelledHere.has(c));
    const kind = !m ? "none" : rules ? "rules" : m.isExperimental ? "experimental" : "released";
    const byDay = early?.metrics?.byDay;
    const days = byDay ? Object.keys(byDay).map(Number).sort((a, b) => a - b) : [];
    const at = (d: number) => byDay?.[String(d)];
    const firstGood = days.find(d => (at(d)?.accuracy ?? 0) >= 0.8);
    const sureLo = days.length ? Math.min(...days.map(d => at(d)?.sureAccuracy ?? 1)) : null;
    const sureHi = days.length ? Math.max(...days.map(d => at(d)?.sureAccuracy ?? 0)) : null;

    return (
        <Box sx={{ border: `1px solid ${INK.grid}`, borderRadius: 2, p: 1.25, bgcolor: "#fff" }}>
            <Stack direction="row" alignItems="center" justifyContent="space-between" spacing={1}>
                <Typography variant="subtitle2" sx={{ fontWeight: 700 }}>{label("CS_SEASON_TYPE", seasonType)}</Typography>
                <StateChip kind={kind} />
            </Stack>
            {full && <Typography variant="caption" component="div" sx={{ color: INK.muted }}>
                {bi(`Trained ${fmtDate(full.createdAt)}`, `శిక్షణ ${fmtDate(full.createdAt)}`)}{full.trainingData ? ` · ${full.trainingData}` : ""}
            </Typography>}

            <Typography variant="caption" component="div" sx={{ color: INK.secondary, mt: 1, mb: 0.5 }}>
                {bi("Can name", "గుర్తించగల పంటలు")}
            </Typography>
            {known.length
                ? <Box>{known.map(c => <Chip key={c} size="small" label={label("CS_CROP", c)} sx={{ mr: 0.5, mb: 0.5, bgcolor: "#E3F1E5", color: "#1F5F2E" }} />)}</Box>
                : <Typography variant="body2" sx={{ color: INK.secondary }}>{bi("Nothing yet: every field goes to an officer.", "ఇంకా ఏదీ లేదు: ప్రతి పొలం అధికారికి వెళ్తుంది.")}</Typography>}

            {early && at(days[0]) && (
                <Box sx={{ mt: 1, p: 1, borderRadius: 1.5, bgcolor: INK.surface, border: `1px solid ${INK.grid}` }}>
                    <Typography variant="caption" component="div" sx={{ color: INK.secondary }}>
                        {bi("Early estimate, tested on villages it never saw", "తొలి అంచనా, మోడల్ చూడని గ్రామాలపై పరీక్ష")}
                    </Typography>
                    <Stack direction="row" spacing={1.5} sx={{ mt: 0.5 }}>
                        <Stat value={pct(at(days[0])!.accuracy)} caption={bi("right at sowing", "విత్తే సమయంలో సరైనవి")} />
                        {firstGood != null && <Stat value={pct(at(firstGood)!.accuracy)} caption={bi(`right by week ${Math.round(firstGood / 7)}`, `${Math.round(firstGood / 7)}వ వారానికి సరైనవి`)} />}
                        {sureLo != null && <Stat value={`${Math.round(100 * sureLo)}–${pct(sureHi)}`} caption={bi("right when sure", "నిశ్చితమైనప్పుడు సరైనవి")} />}
                    </Stack>
                    <Button size="small" sx={{ mt: 0.5, px: 0.5, minWidth: 0, textTransform: "none" }} onClick={() => onAccuracy(early)}>
                        {bi("How accurate, week by week →", "వారం వారీగా ఖచ్చితత్వం →")}
                    </Button>
                </Box>
            )}

            {waiting.length > 0 && <Box sx={{ mt: 1 }}>
                <Typography variant="caption" component="div" sx={{ color: INK.secondary, mb: 0.25 }}>{bi("Learns next, once enough are verified", "సరిపడా ధృవీకరణ తర్వాత నేర్చుకునేవి")}</Typography>
                {waiting.map(c => <CropBar key={c.cropCode} c={c} r={r!} withRecords />)}
            </Box>}

            {unseen.length > 0 && (
                <Tooltip title={bi("No field of these crops is labelled for this season type, so the model cannot name them. Such fields go to officers; their verifications teach the model.",
                    "ఈ సీజన్ రకంలో ఈ పంటల పొలాలు ఏవీ లేబుల్ కాలేదు, కాబట్టి మోడల్ వాటిని చెప్పలేదు. అలాంటి పొలాలు అధికారులకు వెళ్తాయి; వారి ధృవీకరణలతో మోడల్ నేర్చుకుంటుంది.")}>
                    <Typography variant="caption" component="div" sx={{ color: INK.muted, mt: 0.75 }}>
                        {bi("Cannot name yet (goes to officers): ", "ఇంకా చెప్పలేదు (అధికారులకు వెళ్తుంది): ")}{unseen.map(c => label("CS_CROP", c)).join(", ")}
                    </Typography>
                </Tooltip>
            )}
        </Box>
    );
}

function Stat({ value, caption }: { value: string; caption: string }) {
    return (
        <Box sx={{ minWidth: 0 }}>
            <Typography sx={{ fontSize: 18, fontWeight: 700, lineHeight: 1.2, fontVariantNumeric: "tabular-nums", color: INK.primary }}>{value}</Typography>
            <Typography variant="caption" component="div" sx={{ color: INK.secondary, lineHeight: 1.2 }}>{caption}</Typography>
        </Box>
    );
}

/** One crop's progress towards the per-crop minimum: officer-verified fields, plus past records when they count. */
function CropBar({ c, r, withRecords }: { c: CropReadiness; r: TrainingReadiness; withRecords?: boolean }) {
    const { label } = useApp();
    const n = c.officerVerified + (withRecords ? c.fromRecords : 0);
    const villages = withRecords ? c.villagesWithRecords : c.villagesWithFarmer;
    return (
        <Box sx={{ mb: 0.5 }}>
            <Stack direction="row" justifyContent="space-between">
                <Typography variant="caption">{label("CS_CROP", c.cropCode)}</Typography>
                <Typography variant="caption" sx={{ fontVariantNumeric: "tabular-nums", color: INK.secondary }}>
                    {withRecords
                        ? bi(`${n}/${r.minPerCrop} fields · ${villages}/${r.minVillages} villages`, `${n}/${r.minPerCrop} పొలాలు · ${villages}/${r.minVillages} గ్రామాలు`)
                        : bi(`${c.officerVerified}/${r.minPerCrop} verified · ${c.fromRecords} records`, `${c.officerVerified}/${r.minPerCrop} ధృవీకరించినవి · ${c.fromRecords} రికార్డులు`)}
                </Typography>
            </Stack>
            <LinearProgress variant="determinate" value={Math.min(100, (100 * n) / r.minPerCrop)} sx={{ height: 5, borderRadius: 3 }} />
        </Box>
    );
}

function ReadinessSection({ r }: { r: TrainingReadiness }) {
    const { label } = useApp();
    const [state, color, text] = r.ready ? ["ok", STATUS.good, bi("Ready to train on officer-verified fields", "అధికారి ధృవీకరించిన పొలాలపై శిక్షణకు సిద్ధం")]
        : r.readyWithRecords ? ["records", STATUS.warning, bi("Ready only with past crop records (tick “Past crop records”)", "పాత పంట రికార్డులతో మాత్రమే సిద్ధం (“గత పంట రికార్డులు” ఎంచుకోండి)")]
        : r.readyWithFarmer ? ["farmer", STATUS.warning, bi("Ready only with records and farmer confirmations", "రికార్డులు మరియు రైతు నిర్ధారణలతో మాత్రమే సిద్ధం")]
        : ["no", STATUS.critical, bi("Not enough labelled fields yet", "ఇంకా సరిపడా లేబుల్ చేసిన పొలాలు లేవు")];
    return (
        <Box sx={{ mb: 2 }}>
            <SectionTitle>{tr("Training readiness")}</SectionTitle>
            <Stack direction="row" spacing={0.75} alignItems="flex-start" sx={{ mb: 1 }}>
                <Box component="span" sx={{ width: 10, height: 10, mt: 0.5, borderRadius: "50%", bgcolor: color, flexShrink: 0 }} />
                <Typography variant="body2" sx={{ fontWeight: 600 }} data-state={state}>{text}</Typography>
            </Stack>
            <Stack direction="row" spacing={1} sx={{ mb: 1 }}>
                <LabelTile n={r.officerVerified} caption={bi("verified by AEO/MAO", "AEO/MAO ధృవీకరించినవి")} strong />
                <LabelTile n={r.fromRecords} caption={bi("from past records", "పాత రికార్డుల నుండి")} />
                <LabelTile n={r.farmerConfirmed} caption={bi("farmer only", "రైతు మాత్రమే")} />
            </Stack>
            <Typography variant="caption" component="div" sx={{ color: INK.secondary, mb: 1 }}>
                {bi("Labels come only from people: inspections, resolutions, past records and farmer confirmations. Satellite runs never add any.",
                    "లేబుళ్లు మనుషుల నుండే వస్తాయి: తనిఖీలు, పరిష్కారాలు, పాత రికార్డులు, రైతు నిర్ధారణలు. ఉపగ్రహ రన్‌లు ఎప్పుడూ జోడించవు.")}
            </Typography>
            {(r.bySeasonType ?? []).map(s => (
                <Stack key={s.seasonType} direction="row" justifyContent="space-between" sx={{ py: 0.25, borderTop: `1px solid ${INK.grid}` }}>
                    <Typography variant="caption" sx={{ fontWeight: 600 }}>{label("CS_SEASON_TYPE", s.seasonType)}</Typography>
                    <Typography variant="caption" sx={{ color: INK.secondary, fontVariantNumeric: "tabular-nums" }}>
                        {bi(`${s.officerVerified} verified + ${s.fromRecords} records · ${s.villagesWithRecords} villages`, `${s.officerVerified} ధృవీకరించినవి + ${s.fromRecords} రికార్డులు · ${s.villagesWithRecords} గ్రామాలు`)}
                    </Typography>
                </Stack>
            ))}
            {r.crops.length > 0 && (
                <Accordion disableGutters elevation={0} sx={{ mt: 1, border: `1px solid ${INK.grid}`, borderRadius: 1.5, "&:before": { display: "none" } }}>
                    <AccordionSummary expandIcon={<ExpandMoreIcon fontSize="small" />} sx={{ minHeight: 36, "& .MuiAccordionSummary-content": { my: 0.5 } }}>
                        <Typography variant="caption" sx={{ fontWeight: 600 }}>{bi(`Officer-verified fields per crop (${r.crops.length} crops)`, `పంట వారీగా అధికారి ధృవీకరించిన పొలాలు (${r.crops.length} పంటలు)`)}</Typography>
                    </AccordionSummary>
                    <AccordionDetails sx={{ pt: 0 }}>
                        {r.crops.map(c => <CropBar key={c.cropCode} c={c} r={r} />)}
                    </AccordionDetails>
                </Accordion>
            )}
            <Typography variant="caption" component="div" sx={{ color: INK.muted, mt: 1 }}>
                {bi(`Released only if, on officer-verified fields in villages it hasn't seen, macro-F1 ≥ ${r.releaseMacroF1} and every crop's recall ≥ ${r.releaseMinRecall} (≥ 5 verified fields per crop). Until then it stays experimental.`,
                    `మోడల్ చూడని గ్రామాల్లో అధికారి ధృవీకరించిన పొలాలపై macro-F1 ≥ ${r.releaseMacroF1}, ప్రతి పంట recall ≥ ${r.releaseMinRecall} (ఒక్కో పంటకు ≥ 5 ధృవీకరించిన పొలాలు) అయితేనే విడుదల. అప్పటివరకు ప్రయోగాత్మకం.`)}
            </Typography>
        </Box>
    );
}

function LabelTile({ n, caption, strong }: { n: number; caption: string; strong?: boolean }) {
    return (
        <Box sx={{ flex: 1, minWidth: 0, p: 0.75, borderRadius: 1.5, border: `1px solid ${INK.grid}`, bgcolor: "#fff" }}>
            <Typography sx={{ fontSize: 18, fontWeight: 700, lineHeight: 1.2, fontVariantNumeric: "tabular-nums", color: strong ? INK.primary : INK.secondary }}>
                {n.toLocaleString("en-IN")}
            </Typography>
            <Typography variant="caption" component="div" sx={{ color: INK.secondary, lineHeight: 1.2 }}>{caption}</Typography>
        </Box>
    );
}

function ModelHistory({ models }: { models: ModelVersion[] }) {
    const { t, label } = useApp();
    const shown = models.filter(m => !(m.name === "cropsakshi-no-model" && models.some(x => x.name === `cropsakshi-rf-${m.version}`)));
    if (!shown.length) return null;
    return (
        <Accordion disableGutters elevation={0} sx={{ border: `1px solid ${INK.grid}`, borderRadius: 1.5, "&:before": { display: "none" } }}>
            <AccordionSummary expandIcon={<ExpandMoreIcon fontSize="small" />} sx={{ minHeight: 36, "& .MuiAccordionSummary-content": { my: 0.5 } }}>
                <Typography variant="caption" sx={{ fontWeight: 600 }}>{bi(`All model versions (${shown.length})`, `అన్ని మోడల్ వెర్షన్లు (${shown.length})`)}</Typography>
            </AccordionSummary>
            <AccordionDetails sx={{ pt: 0 }}>
                {shown.map(m => (
                    <Box key={m.id} sx={{ py: 0.75, borderTop: `1px solid ${INK.grid}` }}>
                        <Stack direction="row" justifyContent="space-between" alignItems="center" spacing={1}>
                            <Typography variant="body2" sx={{ fontWeight: 600, wordBreak: "break-all" }}>{m.name} {m.version}</Typography>
                            {m.isExperimental && <Typography variant="caption" sx={{ color: INK.muted, flexShrink: 0 }}>{t("experimental")}</Typography>}
                        </Stack>
                        <Typography variant="caption" component="div" sx={{ color: INK.secondary }}>{m.algorithm}</Typography>
                        <Typography variant="caption" component="div" sx={{ color: INK.muted }}>{m.cropClasses.map(c => label("CS_CROP", c)).join(", ")}</Typography>
                        {m.trainingData && <Typography variant="caption" component="div" sx={{ color: INK.muted }}>{m.trainingData}</Typography>}
                    </Box>
                ))}
            </AccordionDetails>
        </Accordion>
    );
}

/** Week-by-week validation of an early-season model, as a chart with a worked example in plain words.
 *  Numbers are the stored cross-validation results (CropSakshiML early.py): measured, not tuned. */
function AccuracyDialog({ model, seasonType, onClose }: { model: ModelVersion; seasonType: string; onClose: () => void }) {
    const { label } = useApp();
    const mm = model.metrics!;
    const hasMandal = Object.keys(mm.byDayNewMandal ?? {}).length > 0;
    const [test, setTest] = useState<"village" | "mandal">("village");
    const [view, setView] = useState<"chart" | "table">("chart");
    const src = (test === "mandal" && hasMandal ? mm.byDayNewMandal : mm.byDay) ?? {};
    const rows = Object.entries(src).map(([d, v]) => ({ day: Number(d), v })).sort((a, b) => a.day - b.day);
    const days = rows.map(r => r.day);
    const [day, setDay] = useState(() => days.find(d => d >= 42) ?? days[0] ?? 0);
    const ex = src[String(day)];
    const sure = (mm.sureThreshold ?? 0.6) * 100;
    const season = label("CS_SEASON_TYPE", seasonType);
    const where = test === "mandal" ? bi("a mandal", "ఒక మండలం") : bi("a village", "ఒక గ్రామం");

    return (
        <Dialog open onClose={onClose} maxWidth="md" fullWidth>
            <DialogTitle sx={{ pb: 0.5 }}>
                {bi(`How accurate is the ${season} early estimate?`, `${season} తొలి అంచనా ఎంత ఖచ్చితం?`)}
                <Typography variant="body2" sx={{ color: INK.secondary }}>
                    {bi(`${model.name} ${model.version} · experimental · tested on fields the model never saw (${model.trainingData ?? ""})`,
                        `${model.name} ${model.version} · ప్రయోగాత్మకం · మోడల్ చూడని పొలాలపై పరీక్ష (${model.trainingData ?? ""})`)}
                </Typography>
            </DialogTitle>
            <DialogContent>
                <Stack direction="row" spacing={1} alignItems="center" flexWrap="wrap" useFlexGap sx={{ mb: 1 }}>
                    {hasMandal && <ToggleButtonGroup size="small" exclusive value={test} onChange={(_, v) => v && setTest(v)}>
                        <ToggleButton value="village" sx={{ py: 0.25, textTransform: "none" }}>{bi("New village", "కొత్త గ్రామం")}</ToggleButton>
                        <ToggleButton value="mandal" sx={{ py: 0.25, textTransform: "none" }}>{bi("New mandal (stricter)", "కొత్త మండలం (కఠినం)")}</ToggleButton>
                    </ToggleButtonGroup>}
                    <Box sx={{ flex: 1 }} />
                    <ToggleButtonGroup size="small" exclusive value={view} onChange={(_, v) => v && setView(v)}>
                        <ToggleButton value="chart" sx={{ py: 0.25, textTransform: "none" }}>{bi("Chart", "చార్ట్")}</ToggleButton>
                        <ToggleButton value="table" sx={{ py: 0.25, textTransform: "none" }}>{bi("Table", "పట్టిక")}</ToggleButton>
                    </ToggleButtonGroup>
                </Stack>

                {view === "chart"
                    ? <AccuracyChart rows={rows} selected={day} onSelect={setDay} />
                    : <AccuracyTable rows={rows} selected={day} onSelect={setDay} />}

                {ex && (
                    <Box sx={{ mt: 2, p: 1.5, borderRadius: 2, bgcolor: INK.surface, border: `1px solid ${INK.grid}` }}>
                        <Typography variant="subtitle2" sx={{ fontWeight: 700, mb: 0.5 }}>
                            {bi(`Example: 100 ${season} fields in ${where} the model never saw, ${day} days (week ${Math.round(day / 7)}) after the season starts`,
                                `ఉదాహరణ: మోడల్ చూడని ${where}లో 100 ${season} పొలాలు, సీజన్ ప్రారంభమైన ${day} రోజుల తర్వాత (${Math.round(day / 7)}వ వారం)`)}
                        </Typography>
                        <Typography variant="caption" component="div" sx={{ color: INK.secondary, mb: 1 }}>
                            {bi("Click any week on the chart to change the example.", "ఉదాహరణ మార్చడానికి చార్ట్‌లో ఏ వారమైనా నొక్కండి.")}
                        </Typography>
                        <Example ex={ex} sure={sure} />
                    </Box>
                )}

                <Box component="dl" sx={{ mt: 2, mb: 0, display: "grid", gridTemplateColumns: { xs: "1fr", sm: "180px 1fr" }, columnGap: 2, rowGap: 0.75, "& dt": { fontWeight: 600, fontSize: 13 }, "& dd": { m: 0, fontSize: 13, color: INK.secondary } }}>
                    <dt>{bi("Right", "సరైనవి")}</dt>
                    <dd>{bi("Out of all fields, how many the model's top guess got right.", "అన్ని పొలాల్లో, మోడల్ మొదటి అంచనా సరైనవి ఎన్ని.")}</dd>
                    <dt>{bi("Sure", "నిశ్చితం")}</dt>
                    <dd>{bi(`Fields where the model is at least ${sure}% confident. Only these are shown as an early estimate; the rest say "too early to tell".`, `మోడల్ కనీసం ${sure}% నమ్మకంతో ఉన్న పొలాలు. ఇవే తొలి అంచనాగా చూపబడతాయి; మిగిలినవి "ఇంకా చెప్పలేం".`)}</dd>
                    <dt>{bi("Right when sure", "నిశ్చితమైనప్పుడు సరైనవి")}</dt>
                    <dd>{bi("Of the estimates people actually see, how many are right. The number that matters most.", "ప్రజలు నిజంగా చూసే అంచనాల్లో సరైనవి ఎన్ని. ఇదే ముఖ్యమైన సంఖ్య.")}</dd>
                    <dt>{bi("Odd one out", "భిన్నమైన పొలాలు")}</dt>
                    <dd>{bi("Fields growing a different crop from most of their village. Labelled fields cluster by place, so a model can score well just by learning where it is; this shows whether it sees the crop itself.",
                        "గ్రామంలోని చాలా పొలాల కంటే వేరే పంట వేసిన పొలాలు. లేబుల్ చేసిన పొలాలు ప్రదేశం వారీగా గుంపులుగా ఉంటాయి, కాబట్టి మోడల్ ప్రదేశం నేర్చుకుని కూడా బాగా స్కోర్ చేయగలదు; ఇది పంటనే గుర్తిస్తుందో చూపిస్తుంది.")}</dd>
                    <dt>{bi("New village / new mandal", "కొత్త గ్రామం / కొత్త మండలం")}</dt>
                    <dd>{bi("Whole villages (or, stricter, whole mandals) were held out of training and tested on afterwards, like rolling out to a new area.",
                        "మొత్తం గ్రామాలను (లేదా, మరింత కఠినంగా, మొత్తం మండలాలను) శిక్షణ నుండి పక్కన పెట్టి తర్వాత పరీక్షించారు, కొత్త ప్రాంతానికి విస్తరించినట్లుగా.")}</dd>
                </Box>
                <Typography variant="caption" component="div" sx={{ color: INK.muted, mt: 1.5 }}>
                    {bi("Satellite only (including the field's previous season); no sowing date or booking used. Measured on past crop records, not officer inspections, so the model stays experimental.",
                        "ఉపగ్రహం మాత్రమే (పొలం గత సీజన్‌తో సహా); విత్తన తేదీ లేదా బుకింగ్ వాడలేదు. పాత పంట రికార్డులపై కొలిచినది, అధికారి తనిఖీలపై కాదు, కాబట్టి మోడల్ ప్రయోగాత్మకంగానే ఉంటుంది.")}
                </Typography>
            </DialogContent>
            <DialogActions><Button onClick={onClose}>{bi("Close", "మూసివేయి")}</Button></DialogActions>
        </Dialog>
    );
}

/** The worked example: 100 fields split into what the model shows and how much of it is right. */
function Example({ ex, sure }: { ex: EarlyDayMetrics; sure: number }) {
    const right = Math.round(100 * ex.accuracy);
    const shown = Math.round(100 * ex.sureShare);
    const shownRight = Math.round(shown * (ex.sureAccuracy ?? 0));
    const odd = ex.oddOneOut ? Math.round(100 * ex.oddOneOut.accuracy) : null;
    const bar = [
        { n: shownRight, c: SERIES.register, t: bi("estimate shown, right", "చూపిన అంచనా, సరైనది") },
        { n: shown - shownRight, c: SERIES.model, t: bi("estimate shown, wrong", "చూపిన అంచనా, తప్పు") },
        { n: 100 - shown, c: STATUS.neutral, t: bi(`"too early to tell"`, `"ఇంకా చెప్పలేం"`) },
    ];
    return (
        <Box>
            <Box sx={{ display: "flex", height: 18, borderRadius: 1, overflow: "hidden", gap: "2px", mb: 0.75 }} role="img"
                aria-label={bar.map(b => `${b.n} ${b.t}`).join(", ")}>
                {bar.filter(b => b.n > 0).map(b => <Box key={b.t} sx={{ flex: b.n, bgcolor: b.c }} />)}
            </Box>
            <Stack direction="row" spacing={2} flexWrap="wrap" useFlexGap sx={{ mb: 1 }}>
                {bar.map(b => (
                    <Stack key={b.t} direction="row" spacing={0.5} alignItems="center">
                        <Box sx={{ width: 10, height: 10, borderRadius: 0.5, bgcolor: b.c }} />
                        <Typography variant="caption"><b>{b.n}</b> {b.t}</Typography>
                    </Stack>
                ))}
            </Stack>
            <Box component="ul" sx={{ m: 0, pl: 2.5, "& li": { fontSize: 14, mb: 0.5 } }}>
                <li>{bi(`The model's top guess is right for ${right} of the 100 (Right = ${right}%).`, `100లో ${right} పొలాలకు మోడల్ మొదటి అంచనా సరైనది (సరైనవి = ${right}%).`)}</li>
                <li>{bi(`It is at least ${sure}% confident on ${shown} of them, so only those ${shown} show an early estimate (Sure = ${shown}%). The other ${100 - shown} say "too early to tell".`,
                    `వాటిలో ${shown} పొలాలపై కనీసం ${sure}% నమ్మకం ఉంది, కాబట్టి ఆ ${shown} మాత్రమే తొలి అంచనా చూపుతాయి (నిశ్చితం = ${shown}%). మిగిలిన ${100 - shown} "ఇంకా చెప్పలేం".`)}</li>
                <li>{bi(`Of those ${shown} estimates, about ${shownRight} are right and ${shown - shownRight} wrong (Right when sure = ${pct(ex.sureAccuracy)}).`,
                    `ఆ ${shown} అంచనాల్లో సుమారు ${shownRight} సరైనవి, ${shown - shownRight} తప్పు (నిశ్చితమైనప్పుడు సరైనవి = ${pct(ex.sureAccuracy)}).`)}</li>
                {odd != null && <li>{bi(`On a field growing a different crop from most of its village, it is right ${odd}% of the time (Odd one out). ${odd < 55 ? "That is weak: much of the score comes from where the field is, not what the satellite sees. Officer checks in mixed villages fix this." : "So it reads the crop itself, not just the place."}`,
                    `గ్రామంలో చాలా పొలాలకంటే వేరే పంట వేసిన పొలంపై ${odd}% సరైనది (భిన్నమైన పొలాలు). ${odd < 55 ? "ఇది బలహీనం: స్కోరులో చాలా భాగం పొలం ఎక్కడ ఉందో దాని నుండి వస్తుంది. మిశ్రమ గ్రామాల్లో అధికారి తనిఖీలు దీనిని సరిచేస్తాయి." : "కాబట్టి ఇది ప్రదేశం మాత్రమే కాకుండా పంటను గుర్తిస్తుంది."}`)}</li>}
            </Box>
        </Box>
    );
}

type Row = { day: number; v: EarlyDayMetrics };
const LINES: { key: "accuracy" | "sureAccuracy" | "odd"; color: string; en: string; te: string; get: (v: EarlyDayMetrics) => number | null }[] = [
    { key: "sureAccuracy", color: SERIES.register, en: "Right when sure", te: "నిశ్చితమైనప్పుడు సరైనవి", get: v => v.sureAccuracy },
    { key: "accuracy", color: SERIES.farmer, en: "Right (all fields)", te: "సరైనవి (అన్ని పొలాలు)", get: v => v.accuracy },
    { key: "odd", color: SERIES.model, en: "Odd one out", te: "భిన్నమైన పొలాలు", get: v => v.oddOneOut?.accuracy ?? null },
];

/** Three accuracy lines over the season, with the share of "sure" fields as a grey band underneath. One y-axis (0–100%). */
function AccuracyChart({ rows, selected, onSelect }: { rows: Row[]; selected: number; onSelect: (d: number) => void }) {
    const wrap = useRef<HTMLDivElement>(null);
    const [width, setWidth] = useState(560);
    const [hover, setHover] = useState<number | null>(null);
    useEffect(() => {
        if (!wrap.current) return;
        const ro = new ResizeObserver(e => setWidth(Math.max(280, e[0].contentRect.width)));
        ro.observe(wrap.current);
        return () => ro.disconnect();
    }, []);
    if (!rows.length) return null;
    const H = 240, M = { l: 40, r: 112, t: 12, b: 30 };
    const iw = width - M.l - M.r, ih = H - M.t - M.b;
    const maxDay = rows[rows.length - 1].day || 1;
    const x = (d: number) => M.l + (d / maxDay) * iw;
    const y = (v: number) => M.t + (1 - v) * ih;
    const lines = LINES.filter(l => rows.some(r => l.get(r.v) != null));
    const path = (get: (v: EarlyDayMetrics) => number | null) =>
        rows.filter(r => get(r.v) != null).map((r, i) => `${i ? "L" : "M"}${x(r.day).toFixed(1)},${y(get(r.v)!).toFixed(1)}`).join("");
    const band = `M${x(rows[0].day)},${y(0)}` + rows.map(r => `L${x(r.day).toFixed(1)},${y(r.v.sureShare).toFixed(1)}`).join("") + `L${x(maxDay)},${y(0)}Z`;
    const nearest = (px: number) => rows.reduce((b, r) => (Math.abs(x(r.day) - px) < Math.abs(x(b.day) - px) ? r : b), rows[0]).day;
    const hv = hover != null ? rows.find(r => r.day === hover) : undefined;
    const last = rows[rows.length - 1];
    // Direct end labels, nudged apart so they never overlap.
    const ends = lines.map(l => ({ l, y: y(l.get(last.v) ?? 0) })).sort((a, b) => a.y - b.y);
    for (let i = 1; i < ends.length; i++) if (ends[i].y - ends[i - 1].y < 14) ends[i].y = ends[i - 1].y + 14;

    return (
        <Box>
            <Stack direction="row" spacing={2} flexWrap="wrap" useFlexGap sx={{ mb: 0.5 }}>
                {lines.map(l => (
                    <Stack key={l.key} direction="row" spacing={0.5} alignItems="center">
                        <svg width="20" height="10"><line x1="1" y1="5" x2="19" y2="5" stroke={l.color} strokeWidth="2" /></svg>
                        <Typography variant="caption" sx={{ color: INK.secondary }}>{bi(l.en, l.te)}</Typography>
                    </Stack>
                ))}
                <Stack direction="row" spacing={0.5} alignItems="center">
                    <Box sx={{ width: 14, height: 10, bgcolor: INK.grid }} />
                    <Typography variant="caption" sx={{ color: INK.secondary }}>{bi("Sure (share shown as an estimate)", "నిశ్చితం (అంచనాగా చూపిన భాగం)")}</Typography>
                </Stack>
            </Stack>
            <Box ref={wrap} sx={{ position: "relative", width: "100%" }}>
                <svg width={width} height={H} role="img" style={{ display: "block", cursor: "pointer" }}
                    aria-label={bi("Accuracy by day of the season; use the Table view for exact values", "సీజన్ రోజు వారీగా ఖచ్చితత్వం; ఖచ్చితమైన విలువలకు పట్టిక చూడండి")}
                    onMouseMove={e => setHover(nearest(e.clientX - e.currentTarget.getBoundingClientRect().left))}
                    onMouseLeave={() => setHover(null)}
                    onClick={e => onSelect(nearest(e.clientX - e.currentTarget.getBoundingClientRect().left))}>
                    <path d={band} fill={INK.grid} opacity={0.7} />
                    {[0, 0.25, 0.5, 0.75, 1].map(v => (
                        <g key={v}>
                            <line x1={M.l} x2={M.l + iw} y1={y(v)} y2={y(v)} stroke={INK.grid} strokeWidth={1} />
                            <text x={M.l - 6} y={y(v) + 4} textAnchor="end" fontSize={11} fill={INK.muted}>{v * 100}%</text>
                        </g>
                    ))}
                    {rows.filter((_, i) => i % 2 === 0).map(r => (
                        <text key={r.day} x={x(r.day)} y={H - 12} textAnchor="middle" fontSize={11} fill={INK.muted}>{bi(`wk ${Math.round(r.day / 7)}`, `వా ${Math.round(r.day / 7)}`)}</text>
                    ))}
                    <text x={M.l + iw / 2} y={H - 0} textAnchor="middle" fontSize={11} fill={INK.secondary}>{bi("weeks after the season starts", "సీజన్ ప్రారంభం తర్వాత వారాలు")}</text>
                    <line x1={x(selected)} x2={x(selected)} y1={M.t} y2={M.t + ih} stroke={INK.secondary} strokeDasharray="3 3" />
                    {hover != null && hover !== selected && <line x1={x(hover)} x2={x(hover)} y1={M.t} y2={M.t + ih} stroke={INK.muted} />}
                    {lines.map(l => <path key={l.key} d={path(l.get)} fill="none" stroke={l.color} strokeWidth={2} strokeLinejoin="round" />)}
                    {lines.map(l => rows.filter(r => l.get(r.v) != null && (r.day === selected || r.day === hover)).map(r => (
                        <circle key={`${l.key}${r.day}`} cx={x(r.day)} cy={y(l.get(r.v)!)} r={4.5} fill={l.color} stroke="#fff" strokeWidth={2} />
                    )))}
                    {ends.map(({ l, y: ly }) => (
                        <text key={l.key} x={M.l + iw + 6} y={ly + 4} fontSize={11} fill={INK.primary}>
                            {pct(l.get(last.v))} <tspan fill={INK.secondary}>{bi(l.en.replace(" (all fields)", ""), l.te.replace(" (అన్ని పొలాలు)", ""))}</tspan>
                        </text>
                    ))}
                </svg>
                {hv && (
                    <Box sx={{
                        position: "absolute", top: 6, pointerEvents: "none", bgcolor: "#fff", border: `1px solid ${INK.grid}`, borderRadius: 1,
                        px: 1, py: 0.5, boxShadow: 1, fontSize: 12, color: INK.primary, whiteSpace: "nowrap",
                        ...(x(hv.day) > width / 2 ? { right: width - x(hv.day) + 8 } : { left: x(hv.day) + 8 }),
                    }}>
                        <b>{bi(`Day ${hv.day} (week ${Math.round(hv.day / 7)})`, `రోజు ${hv.day} (${Math.round(hv.day / 7)}వ వారం)`)}</b>
                        {lines.map(l => <div key={l.key}><span style={{ color: l.color }}>━</span> {bi(l.en, l.te)}: {pct(l.get(hv.v))}</div>)}
                        <div style={{ color: INK.secondary }}>{bi("Sure", "నిశ్చితం")}: {pct(hv.v.sureShare)}</div>
                    </Box>
                )}
            </Box>
        </Box>
    );
}

function AccuracyTable({ rows, selected, onSelect }: { rows: Row[]; selected: number; onSelect: (d: number) => void }) {
    const hasOdd = rows.some(r => r.v.oddOneOut);
    return (
        <Box sx={{ maxHeight: 280, overflow: "auto" }}>
            <Table size="small" stickyHeader>
                <TableHead><TableRow>
                    <TableCell>{bi("Day (week)", "రోజు (వారం)")}</TableCell>
                    <TableCell align="right">{bi("Right", "సరైనవి")}</TableCell>
                    <TableCell align="right">{bi("Sure", "నిశ్చితం")}</TableCell>
                    <TableCell align="right">{bi("Right when sure", "నిశ్చితమైనప్పుడు సరైనవి")}</TableCell>
                    {hasOdd && <TableCell align="right">{bi("Odd one out", "భిన్నమైన పొలాలు")}</TableCell>}
                </TableRow></TableHead>
                <TableBody>
                    {rows.map(r => (
                        <TableRow key={r.day} hover selected={r.day === selected} onClick={() => onSelect(r.day)} sx={{ cursor: "pointer", "& td": { fontVariantNumeric: "tabular-nums" } }}>
                            <TableCell>{r.day} ({Math.round(r.day / 7)})</TableCell>
                            <TableCell align="right">{pct(r.v.accuracy)}</TableCell>
                            <TableCell align="right">{pct(r.v.sureShare)}</TableCell>
                            <TableCell align="right">{pct(r.v.sureAccuracy)}</TableCell>
                            {hasOdd && <TableCell align="right">{pct(r.v.oddOneOut?.accuracy)}</TableCell>}
                        </TableRow>
                    ))}
                </TableBody>
            </Table>
        </Box>
    );
}
