import PlayArrowIcon from "@mui/icons-material/PlayArrow";
import SchoolIcon from "@mui/icons-material/School";
import StopIcon from "@mui/icons-material/Stop";
import { Alert, Box, Button, Checkbox, FormControlLabel, LinearProgress, MenuItem, Stack, TextField, Typography } from "@mui/material";
import { useEffect, useState } from "react";
import { MlServiceActions } from "../../api/actions/Actions";
import { MlRun, MlRunProgress, MlServiceStatus, WeeklyRunStatus } from "../../api/Types";
import { useApp } from "../../context/AppContext";
import { useAuth } from "../../context/AuthContext";
import { useNotify } from "../../context/NotifyContext";
import { INK, STATUS } from "../Common/viz";
import { bi, srv, tr } from "../../i18n/tr";

/* Start the satellite update and model training from the web (replaces the command line for day-to-day use).
 * browser -> backend (permission + area check, audit) -> geo/ML service (does the work, records a processing job).
 * One job at a time; the service may take many minutes, so we poll its progress every 5 s. */

const today = () => new Date().toISOString().slice(0, 10);

function describe(run: MlRun): string {
    const r = run.result ?? {};
    if (run.kind === "area") {
        const ha = r.cropHa ?? {};
        return bi(`${r.mandal ?? ""}: `, `${r.mandal ?? ""}: `) + Object.entries(ha).map(([k, v]) => `${k} ${Number(v).toLocaleString("en-IN")} ha`).join(", ")
            + bi(` · ${(r.cellsCropland ?? 0).toLocaleString("en-IN")} cropland cells, ${r.scenes ?? 0} images (see Area vs official)`,
                 ` · ${(r.cellsCropland ?? 0).toLocaleString("en-IN")} సాగు కణాలు, ${r.scenes ?? 0} చిత్రాలు (అధికారిక గణాంకాలతో పోలిక చూడండి)`);
    }
    if (run.kind === "train" && r.bySeasonType) {
        // One full-season model per season type, plus early-season sets (CropSakshiML pipeline.train_model).
        const full = Object.entries(r.bySeasonType as Record<string, any>).map(([st, v]) => v.trained
            ? `${st}: ${v.model?.name ?? ""} ${v.model?.version ?? ""} ` + (v.model?.isExperimental ? bi("(experimental)", "(ప్రయోగాత్మకం)") : bi("(RELEASED)", "(విడుదలైంది)"))
              + (v.metrics?.macroF1 != null ? ` macro-F1 ${Number(v.metrics.macroF1).toFixed(2)}` : "")
            : `${st}: ` + bi("not trained", "శిక్షణ కాలేదు") + (v.why ? ` (${v.why})` : ""));
        const early = Object.entries((r.early ?? {}) as Record<string, any>).map(([st, v]) =>
            `${st}: ` + (v.trained ? bi("early-season models trained (see Models)", "తొలి సీజన్ మోడళ్లు సిద్ధం (మోడళ్లు చూడండి)") : bi("early-season: not enough labels", "తొలి సీజన్: లేబుళ్లు సరిపోవు")));
        return [...full, ...early].join(" · ");
    }
    if (run.kind === "train") {
        const m = r.model ?? {};
        const rel = r.metrics?.release;
        return bi(`Model ${m.name ?? ""} ${m.version ?? ""}: `, `నమూనా ${m.name ?? ""} ${m.version ?? ""}: `)
            + (m.isExperimental ? bi("experimental (results stay PROVISIONAL)", "ప్రయోగాత్మకం (ఫలితాలు తాత్కాలికంగానే ఉంటాయి)") : bi("RELEASED", "విడుదలైంది"))
            + (rel?.blockedBecause?.length ? bi(`, because ${rel.blockedBecause.join("; ")}`, `, కారణం: ${rel.blockedBecause.join("; ")}`) : "")
            + (m.trainingData ? bi(`. Trained on ${m.trainingData}`, `. శిక్షణ డేటా: ${m.trainingData}`) : "");
    }
    const i = r.ingest ?? {}, p = r.predict;
    const parts: string[] = [];
    const failed = (i.scenesFailed?.length ?? 0) + (i.radarScenesFailed?.length ?? 0);
    if (i.parcels != null) parts.push(bi(`${i.parcels} field(s)`, `${i.parcels} పొలాలు`));
    if (i.scenesProcessed != null) parts.push(bi(`${i.scenesProcessed} of ${i.scenesFound ?? "?"} new optical scene(s) read`, `${i.scenesFound ?? "?"} కొత్త ఉపగ్రహ చిత్రాలలో ${i.scenesProcessed} చదవబడ్డాయి`));
    if (i.radarScenesProcessed != null) parts.push(bi(`${i.radarScenesProcessed} radar date(s)`, `${i.radarScenesProcessed} రాడార్ తేదీలు`));
    if (i.features != null) parts.push(bi(`${i.features} field readings`, `${i.features} పొలం రీడింగ్‌లు`));
    if (failed) parts.push(bi(`${failed} scene(s) failed`, `${failed} చిత్రాలు విఫలమయ్యాయి`));
    if (p) parts.push(bi(`${p.written ?? 0} prediction(s)`, `${p.written ?? 0} అంచనాలు`) + (p.byStatus ? ` (${Object.entries(p.byStatus).map(([k, v]) => `${k} ${v}`).join(", ")})` : ""));
    if (p?.reviewTasksCreated) parts.push(bi(`${p.reviewTasksCreated} inspection task(s)`, `${p.reviewTasksCreated} తనిఖీ పనులు`));
    if (p?.stressAlerts != null) parts.push(bi(`${p.stressAlerts} stress alert(s)`, `${p.stressAlerts} ఒత్తిడి హెచ్చరికలు`)
        + (p.stressAlertsNew ? bi(`, ${p.stressAlertsNew} new (see Crop stress)`, `, ${p.stressAlertsNew} కొత్తవి (పంట ఒత్తిడి చూడండి)`) : ""));
    if (p?.areaAlerts) parts.push(bi(`${p.areaAlerts} area-wide drop(s)`, `${p.areaAlerts} ప్రాంతవ్యాప్త తగ్గుదలలు`)
        + (p.areaAlertsNew ? bi(`, ${p.areaAlertsNew} new (see Crop stress)`, `, ${p.areaAlertsNew} కొత్తవి (పంట ఒత్తిడి చూడండి)`) : ""));
    return parts.join(" · ") || tr("Done");
}

const hm = (m: number) => m >= 60 ? `${Math.floor(m / 60)} h ${Math.round(m % 60)} min` : `${Math.round(m)} min`;

/** "Group 15 of 172 · 140 of 1,074 fields · 312 scenes read · about 6 h 50 min left". */
function progressLine(p: MlRunProgress): string {
    if (p.kind === "area") {
        const left = p.minutesLeft != null ? bi(` · about ${hm(p.minutesLeft)} left`, ` · సుమారు ${hm(p.minutesLeft)} మిగిలి ఉంది`) : "";
        if (p.phase === "classify") return bi(`Classifying ${(p.cellsTotal ?? 0).toLocaleString()} cropland cells…`, `${(p.cellsTotal ?? 0).toLocaleString()} సాగు కణాలను వర్గీకరిస్తోంది…`);
        if (p.phase === "radar") return bi(`Radar ${p.radarRead} of ${p.radarTotal ?? "?"} dates read`, `రాడార్ ${p.radarTotal ?? "?"}లో ${p.radarRead} తేదీలు చదివాం`);
        return bi(`Mandal images: ${p.scenesRead} of ${p.scenesTotal ?? "?"} read`, `మండల చిత్రాలు: ${p.scenesTotal ?? "?"}లో ${p.scenesRead} చదివాం`)
            + (p.scenesFailed ? bi(`, ${p.scenesFailed} failed`, `, ${p.scenesFailed} విఫలం`) : "") + left;
    }
    if (p.sitesTotal && p.sitesDone >= p.sitesTotal) return bi("All imagery read; estimating crops…", "అన్ని చిత్రాలు చదివాం; పంటలను అంచనా వేస్తోంది…");
    const parts = [
        bi(`Group of nearby villages ${p.site || 1} of ${p.sitesTotal}`, `దగ్గరి గ్రామాల సమూహం ${p.sitesTotal}లో ${p.site || 1}`)
            + (p.phase === "radar" ? bi(" (radar)", " (రాడార్)") : ""),
        bi(`${p.parcelsDone.toLocaleString()} of ${p.parcelsTotal.toLocaleString()} fields done`, `${p.parcelsTotal.toLocaleString()} పొలాలలో ${p.parcelsDone.toLocaleString()} పూర్తి`),
        bi(`${p.scenesRead} scene(s) read`, `${p.scenesRead} చిత్రాలు చదివాం`) + (p.radarRead ? bi(`, ${p.radarRead} radar`, `, ${p.radarRead} రాడార్`) : ""),
    ];
    const failed = p.scenesFailed + p.radarFailed;
    if (failed) parts.push(bi(`${failed} failed`, `${failed} విఫలం`));
    parts.push(p.minutesLeft != null ? bi(`about ${hm(p.minutesLeft)} left`, `సుమారు ${hm(p.minutesLeft)} మిగిలి ఉంది`)
        : bi("estimating time left…", "మిగిలిన సమయం లెక్కిస్తోంది…"));
    return parts.join(" · ");
}

export function MlRunPanel({ onFinished }: { onFinished: () => void }) {
    const { seasons, season, villages, villageId, label } = useApp();
    const { has } = useAuth();
    const notify = useNotify();
    const canRun = has("CS_RUN_SATELLITE"), canTrain = has("CS_TRAIN_MODEL");
    const [status, setStatus] = useState<MlServiceStatus | null>(null);
    const [seasonId, setSeasonId] = useState(season?.id ?? "");
    const [where, setWhere] = useState<"village" | "all">("village");
    const [reprocess, setReprocess] = useState(false);
    const [records, setRecords] = useState(true);
    const [farmer, setFarmer] = useState(false);
    const [run, setRun] = useState<MlRun | null>(null);
    const [weekly, setWeekly] = useState<WeeklyRunStatus | null>(null);
    useEffect(() => { MlServiceActions.weekly().then(r => setWeekly(r.payload)).catch(() => undefined); }, [run?.state]);

    useEffect(() => { if (!seasonId && season) setSeasonId(season.id); }, [season, seasonId]);
    useEffect(() => { MlServiceActions.status().then(r => setStatus(r.payload)).catch(() => undefined); }, [run?.state]);
    // A job started elsewhere (another tab, the command line, before a page reload): follow it so it can be stopped here.
    useEffect(() => {
        if (!run && status?.busy && status.runId) MlServiceActions.run(status.runId).then(r => setRun(r.payload)).catch(() => undefined);
    }, [run, status]);
    const live = (s?: string) => s === "RUNNING" || s === "STOPPING";
    // Poll the running job.
    useEffect(() => {
        if (!run || !live(run.state)) return;
        const t = setInterval(() => MlServiceActions.run(run.id).then(r => {
            setRun(r.payload);
            if (!live(r.payload.state)) onFinished();
        }).catch(e => { notify.error(e); setRun(null); }), 5000);
        return () => clearInterval(t);
    }, [run, notify, onFinished]);

    const chosen = seasons.find(s => s.id === seasonId);
    const ended = chosen ? chosen.endDate < today() : false;
    const village = villages.find(v => v.id === villageId);
    const busy = live(run?.state) || !!status?.busy;
    // An ended season is fetched only to train on, so the useful choice is every village with labels for it (the
    // backend picks them); a single selected village is rarely what is meant there.
    useEffect(() => { setWhere(ended ? "all" : "village"); }, [seasonId, ended]);
    const down = status && (!status.configured || !status.reachable);

    const startSeason = () => MlServiceActions.runSeason(seasonId, where === "village" && villageId ? [villageId] : null, reprocess)
        .then(r => { setRun(r.payload); notify.success(r.message); onFinished(); }).catch(notify.error);
    const stop = () => run && MlServiceActions.stop(run.id).then(r => { setRun(r.payload); notify.success(r.message); }).catch(notify.error);
    const startTrain = () => MlServiceActions.train(records, farmer)
        .then(r => { setRun(r.payload); notify.success(r.message); onFinished(); }).catch(notify.error);

    return (
        <Box sx={{ p: 1.5, borderBottom: `1px solid ${INK.grid}` }}>
            {down && (
                <Alert severity="warning" sx={{ mb: 1.5 }}>
                    {srv(status!.message)}. {status!.configured ? bi("Ask the system operator to start it (scripts/dev-ml-service.sh in development).", "దాన్ని ప్రారంభించమని సిస్టమ్ ఆపరేటర్‌ను అడగండి (డెవలప్‌మెంట్‌లో scripts/dev-ml-service.sh).") : ""}
                </Alert>
            )}
            {weekly && (
                <Typography variant="caption" component="div" sx={{ color: INK.secondary, mb: 1 }}>
                    {weekly.enabled
                        ? bi(`Weekly satellite update: every ${weekly.day.toLowerCase()} at ${weekly.hour}:00 (${weekly.zone}), every season in progress, all villages with fields.`,
                             `వారపు ఉపగ్రహ నవీకరణ: ప్రతి ${weekly.day.toLowerCase()} ${weekly.hour}:00 (${weekly.zone}), నడుస్తున్న ప్రతి సీజన్, పొలాలున్న అన్ని గ్రామాలు.`)
                          + (weekly.nextRunAt ? bi(` Next: ${new Date(weekly.nextRunAt).toLocaleString()}.`, ` తదుపరి: ${new Date(weekly.nextRunAt).toLocaleString()}.`) : "")
                          + (weekly.lastRunAt ? bi(` Last: ${new Date(weekly.lastRunAt).toLocaleString()} (${weekly.lastRunSummary ?? ""}).`, ` చివరిది: ${new Date(weekly.lastRunAt).toLocaleString()} (${weekly.lastRunSummary ?? ""}).`) : "")
                        : bi("Weekly satellite update is off: start updates below (a pilot turns it on with CS_ML_WEEKLY_RUN=true).",
                             "వారపు ఉపగ్రహ నవీకరణ ఆఫ్‌లో ఉంది: కింద నవీకరణ ప్రారంభించండి (పైలట్‌లో CS_ML_WEEKLY_RUN=true తో ఆన్ అవుతుంది).")}
                </Typography>
            )}
            <Stack direction={{ xs: "column", lg: "row" }} spacing={3} divider={<Box sx={{ borderLeft: { lg: `1px solid ${INK.grid}` } }} />}>
                {canRun && (
                    <Box sx={{ flex: 3, minWidth: 0 }}>
                        <Typography variant="subtitle2">{tr("Satellite update")}</Typography>
                        <Typography variant="caption" component="div" sx={{ color: INK.secondary, mb: 1 }}>
                            {bi("Fetches new Sentinel-2 and radar images for the season, reads every mapped field, and ", "సీజన్‌కు కొత్త Sentinel-2 మరియు రాడార్ చిత్రాలు తెచ్చి, పటంలోని ప్రతి పొలాన్ని చదివి, ")}
                            {ended ? bi("stops there: this season has ended, so its imagery is used for training only.", "అక్కడే ఆగుతుంది: ఈ సీజన్ ముగిసింది, కాబట్టి దాని చిత్రాలు శిక్షణకు మాత్రమే వాడబడతాయి.")
                                : bi("writes crop predictions (and inspection tasks where unsure).", "పంట అంచనాలు రాస్తుంది (అనిశ్చితంగా ఉన్నచోట తనిఖీ పనులు కూడా).")}
                            {" "}{bi("Takes a few minutes per village.", "ఒక్కో గ్రామానికి కొన్ని నిమిషాలు పడుతుంది.")}
                        </Typography>
                        <Stack direction={{ xs: "column", sm: "row" }} spacing={1.5} alignItems={{ sm: "center" }} useFlexGap flexWrap="wrap">
                            <TextField select size="small" label={tr("Season")} value={seasonId} onChange={e => setSeasonId(e.target.value)} sx={{ minWidth: 200 }}>
                                {seasons.map(s => <MenuItem key={s.id} value={s.id}>{label("CS_SEASON_TYPE", s.seasonCode) || s.seasonName} {s.agriYear}</MenuItem>)}
                            </TextField>
                            <TextField select size="small" label={tr("Where")} value={where} onChange={e => setWhere(e.target.value as any)} sx={{ minWidth: 220 }}>
                                <MenuItem value="village" disabled={!village}>{village ? bi(`${village.name} (selected village)`, `${village.nameTe || village.name} (ఎంచుకున్న గ్రామం)`) : bi("Selected village", "ఎంచుకున్న గ్రామం")}</MenuItem>
                                <MenuItem value="all">{ended ? bi("Every village with crop records for this season", "ఈ సీజన్ పంట రికార్డులు ఉన్న అన్ని గ్రామాలు") : tr("Every village in my area with fields")}</MenuItem>
                            </TextField>
                            <FormControlLabel control={<Checkbox size="small" checked={reprocess} onChange={e => setReprocess(e.target.checked)} />}
                                label={<Typography variant="body2">{tr("Re-read images already done")}</Typography>} />
                            <Button variant="contained" startIcon={<PlayArrowIcon />} disabled={!seasonId || busy || !!down} onClick={startSeason}>{tr("Run")}</Button>
                        </Stack>
                    </Box>
                )}
                {canTrain && (
                    <Box sx={{ flex: 2, minWidth: 0 }}>
                        <Typography variant="subtitle2">{tr("Train crop model")}</Typography>
                        <Typography variant="caption" component="div" sx={{ color: INK.secondary, mb: 1 }}>
                            {bi("Learns from verified fields (and, if ticked, past records / farmer confirmations). Released only if it passes on officer-verified fields; otherwise saved as experimental. Check Training readiness first.",
                                "ధృవీకరించిన పొలాల నుండి నేర్చుకుంటుంది (టిక్ చేస్తే పాత రికార్డులు / రైతు నిర్ధారణల నుండి కూడా). అధికారి ధృవీకరించిన పొలాలపై పరీక్షలో నెగ్గితేనే విడుదల అవుతుంది; లేకుంటే ప్రయోగాత్మకంగా సేవ్ అవుతుంది. ముందుగా శిక్షణ సన్నద్ధత చూడండి.")}
                        </Typography>
                        <Stack direction={{ xs: "column", sm: "row" }} spacing={1} alignItems={{ sm: "center" }} useFlexGap flexWrap="wrap">
                            <FormControlLabel control={<Checkbox size="small" checked={records} onChange={e => setRecords(e.target.checked)} />}
                                label={<Typography variant="body2">{tr("Past crop records")}</Typography>} />
                            <FormControlLabel control={<Checkbox size="small" checked={farmer} onChange={e => setFarmer(e.target.checked)} />}
                                label={<Typography variant="body2">{tr("Farmer-confirmed")}</Typography>} />
                            <Button variant="outlined" startIcon={<SchoolIcon />} disabled={busy || !!down} onClick={startTrain}>{tr("Train")}</Button>
                        </Stack>
                    </Box>
                )}
            </Stack>
            {run && (
                <Box sx={{ mt: 1.5 }}>
                    {live(run.state) && (run.progress?.kind === "area" && run.progress.scenesTotal && run.progress.phase === "optical"
                        ? <LinearProgress variant="determinate" value={100 * run.progress.scenesRead / run.progress.scenesTotal} sx={{ mb: 0.5 }} />
                        : run.progress?.sitesTotal && run.progress.sitesDone < run.progress.sitesTotal
                        ? <LinearProgress variant="determinate" value={100 * run.progress.parcelsDone / Math.max(1, run.progress.parcelsTotal)} sx={{ mb: 0.5 }} />
                        : <LinearProgress sx={{ mb: 0.5 }} />)}
                    <Stack direction="row" spacing={1} alignItems="center">
                        <Box component="span" sx={{ width: 8, height: 8, borderRadius: "50%", flexShrink: 0,
                            bgcolor: run.state === "SUCCEEDED" ? STATUS.good : run.state === "FAILED" ? STATUS.critical : STATUS.neutral }} />
                        <Typography variant="body2">
                            <b>{run.kind === "train" ? tr("Training") : run.kind === "area" ? bi("Mandal area estimate", "మండల విస్తీర్ణ అంచనా") : tr("Satellite update")}: {run.state === "RUNNING" ? bi("running…", "నడుస్తోంది…")
                                : run.state === "STOPPING" ? bi("stopping after the scenes being read…", "చదువుతున్న చిత్రాలు పూర్తయ్యాక ఆగుతోంది…")
                                : run.state === "STOPPED" ? bi("stopped", "ఆపివేయబడింది")
                                : run.state === "SUCCEEDED" ? bi("succeeded", "విజయవంతం") : run.state === "FAILED" ? bi("failed", "విఫలమైంది") : run.state.toLowerCase()}</b>
                            {run.state === "SUCCEEDED" && ` · ${describe(run)}`}
                            {run.state === "STOPPED" && ` · ${bi("Everything read so far is kept. Run the same update again to continue from here.", "ఇప్పటివరకు చదివినవన్నీ ఉంటాయి. ఇక్కడి నుండి కొనసాగించడానికి అదే అప్‌డేట్‌ను మళ్లీ నడపండి.")}`}
                            {run.state === "FAILED" && ` · ${run.error?.startsWith("NotEnoughLabels:") ? bi(`Not enough labelled fields to train: ${run.error.slice(16).trim()}`, `శిక్షణకు సరిపడా ధృవీకరించిన పొలాలు లేవు: ${run.error.slice(16).trim()}`) : run.error}`}
                        </Typography>
                        {run.state === "RUNNING" && (run.kind === "season" || run.kind === "area") && (canRun || canTrain) && (
                            <Button size="small" color="warning" variant="outlined" startIcon={<StopIcon />} onClick={stop} sx={{ ml: "auto" }}>{bi("Stop", "ఆపు")}</Button>
                        )}
                    </Stack>
                    {live(run.state) && (run.progress?.sitesTotal || run.progress?.kind === "area") ? <Typography variant="body2" sx={{ color: INK.secondary, mt: 0.5 }}>{progressLine(run.progress)}</Typography> : null}
                    {run.state === "RUNNING" && <Typography variant="caption" sx={{ color: INK.muted }}>{tr("You can leave this page; the job keeps running and appears in the list below.")}</Typography>}
                </Box>
            )}
            {!run && status?.busy && <Typography variant="caption" sx={{ color: INK.secondary, display: "block", mt: 1 }}>{tr("A job is already running (started elsewhere); see the list below.")}</Typography>}
        </Box>
    );
}
