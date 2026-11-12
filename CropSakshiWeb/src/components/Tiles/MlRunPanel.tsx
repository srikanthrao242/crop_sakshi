import PlayArrowIcon from "@mui/icons-material/PlayArrow";
import SchoolIcon from "@mui/icons-material/School";
import { Alert, Box, Button, Checkbox, FormControlLabel, LinearProgress, MenuItem, Stack, TextField, Typography } from "@mui/material";
import { useEffect, useState } from "react";
import { MlServiceActions } from "../../api/actions/Actions";
import { MlRun, MlServiceStatus } from "../../api/Types";
import { useApp } from "../../context/AppContext";
import { useAuth } from "../../context/AuthContext";
import { useNotify } from "../../context/NotifyContext";
import { INK, STATUS } from "../Common/viz";
import { tr } from "../../i18n/tr";

/* Start the satellite update and model training from the web (replaces the command line for day-to-day use).
 * browser -> backend (permission + area check, audit) -> geo/ML service (does the work, records a processing job).
 * One job at a time; the service may take many minutes, so we poll its progress every 5 s. */

const today = () => new Date().toISOString().slice(0, 10);

function describe(run: MlRun): string {
    const r = run.result ?? {};
    if (run.kind === "train") {
        const m = r.model ?? {};
        const rel = r.metrics?.release;
        return `Model ${m.name ?? ""} ${m.version ?? ""}: ${m.isExperimental ? "experimental (results stay PROVISIONAL)" : "RELEASED"}`
            + (rel?.blockedBecause?.length ? `, because ${rel.blockedBecause.join("; ")}` : "")
            + (m.trainingData ? `. Trained on ${m.trainingData}` : "");
    }
    const i = r.ingest ?? {}, p = r.predict;
    const parts: string[] = [];
    if (i.parcels != null) parts.push(`${i.parcels} field(s)`);
    if (i.scenesProcessed != null) parts.push(`${i.scenesProcessed} of ${i.scenesFound ?? "?"} new optical scene(s) read`);
    if (i.radarScenesProcessed != null) parts.push(`${i.radarScenesProcessed} radar date(s)`);
    if (i.features != null) parts.push(`${i.features} field readings`);
    if ((i.scenesFailed?.length ?? 0) + (i.radarScenesFailed?.length ?? 0)) parts.push(`${(i.scenesFailed?.length ?? 0) + (i.radarScenesFailed?.length ?? 0)} scene(s) failed`);
    if (p) parts.push(`${p.written ?? 0} prediction(s)` + (p.byStatus ? ` (${Object.entries(p.byStatus).map(([k, v]) => `${k} ${v}`).join(", ")})` : ""));
    if (p?.reviewTasksCreated) parts.push(`${p.reviewTasksCreated} inspection task(s)`);
    if (p?.stressAlerts != null) parts.push(`${p.stressAlerts} stress alert(s)${p.stressAlertsNew ? `, ${p.stressAlertsNew} new (see Crop stress)` : ""}`);
    if (p?.areaAlerts) parts.push(`${p.areaAlerts} area-wide drop(s)${p.areaAlertsNew ? `, ${p.areaAlertsNew} new (see Crop stress)` : ""}`);
    return parts.join(" · ") || "Done";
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

    useEffect(() => { if (!seasonId && season) setSeasonId(season.id); }, [season, seasonId]);
    useEffect(() => { MlServiceActions.status().then(r => setStatus(r.payload)).catch(() => undefined); }, [run?.state]);
    // Poll the running job.
    useEffect(() => {
        if (!run || run.state !== "RUNNING") return;
        const t = setInterval(() => MlServiceActions.run(run.id).then(r => {
            setRun(r.payload);
            if (r.payload.state !== "RUNNING") onFinished();
        }).catch(e => { notify.error(e); setRun(null); }), 5000);
        return () => clearInterval(t);
    }, [run, notify, onFinished]);

    const chosen = seasons.find(s => s.id === seasonId);
    const ended = chosen ? chosen.endDate < today() : false;
    const village = villages.find(v => v.id === villageId);
    const busy = run?.state === "RUNNING" || !!status?.busy;
    const down = status && (!status.configured || !status.reachable);

    const startSeason = () => MlServiceActions.runSeason(seasonId, where === "village" && villageId ? [villageId] : null, reprocess)
        .then(r => { setRun(r.payload); notify.success(r.message); onFinished(); }).catch(notify.error);
    const startTrain = () => MlServiceActions.train(records, farmer)
        .then(r => { setRun(r.payload); notify.success(r.message); onFinished(); }).catch(notify.error);

    return (
        <Box sx={{ p: 1.5, borderBottom: `1px solid ${INK.grid}` }}>
            {down && (
                <Alert severity="warning" sx={{ mb: 1.5 }}>
                    {status!.message}. {status!.configured ? "Ask the system operator to start it (scripts/dev-ml-service.sh in development)." : ""}
                </Alert>
            )}
            <Stack direction={{ xs: "column", lg: "row" }} spacing={3} divider={<Box sx={{ borderLeft: { lg: `1px solid ${INK.grid}` } }} />}>
                {canRun && (
                    <Box sx={{ flex: 3 }}>
                        <Typography variant="subtitle2">{tr("Satellite update")}</Typography>
                        <Typography variant="caption" component="div" sx={{ color: INK.secondary, mb: 1 }}>
                            Fetches new Sentinel-2 and radar images for the season, reads every mapped field, and{" "}
                            {ended ? "stops there: this season has ended, so its imagery is used for training only." : "writes crop predictions (and inspection tasks where unsure)."}
                            {" "}Takes a few minutes per village.
                        </Typography>
                        <Stack direction={{ xs: "column", sm: "row" }} spacing={1.5} alignItems={{ sm: "center" }}>
                            <TextField select size="small" label={tr("Season")} value={seasonId} onChange={e => setSeasonId(e.target.value)} sx={{ minWidth: 200 }}>
                                {seasons.map(s => <MenuItem key={s.id} value={s.id}>{label("CS_SEASON_TYPE", s.seasonCode) || s.seasonName} {s.agriYear}</MenuItem>)}
                            </TextField>
                            <TextField select size="small" label={tr("Where")} value={where} onChange={e => setWhere(e.target.value as any)} sx={{ minWidth: 220 }}>
                                <MenuItem value="village" disabled={!village}>{village ? `${village.name} (selected village)` : "Selected village"}</MenuItem>
                                <MenuItem value="all">{tr("Every village in my area with fields")}</MenuItem>
                            </TextField>
                            <FormControlLabel control={<Checkbox size="small" checked={reprocess} onChange={e => setReprocess(e.target.checked)} />}
                                label={<Typography variant="body2">{tr("Re-read images already done")}</Typography>} />
                            <Button variant="contained" startIcon={<PlayArrowIcon />} disabled={!seasonId || busy || !!down} onClick={startSeason}>{tr("Run")}</Button>
                        </Stack>
                    </Box>
                )}
                {canTrain && (
                    <Box sx={{ flex: 2 }}>
                        <Typography variant="subtitle2">{tr("Train crop model")}</Typography>
                        <Typography variant="caption" component="div" sx={{ color: INK.secondary, mb: 1 }}>
                            Learns from verified fields (and, if ticked, past records / farmer confirmations). Released only if it passes on
                            officer-verified fields; otherwise saved as experimental. Check Training readiness first.
                        </Typography>
                        <Stack direction={{ xs: "column", sm: "row" }} spacing={1} alignItems={{ sm: "center" }}>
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
                    {run.state === "RUNNING" && <LinearProgress sx={{ mb: 0.5 }} />}
                    <Stack direction="row" spacing={1} alignItems="center">
                        <Box component="span" sx={{ width: 8, height: 8, borderRadius: "50%", flexShrink: 0,
                            bgcolor: run.state === "SUCCEEDED" ? STATUS.good : run.state === "FAILED" ? STATUS.critical : STATUS.neutral }} />
                        <Typography variant="body2">
                            <b>{run.kind === "train" ? "Training" : "Satellite update"}: {run.state === "RUNNING" ? "running…" : run.state.toLowerCase()}</b>
                            {run.state === "SUCCEEDED" && ` · ${describe(run)}`}
                            {run.state === "FAILED" && ` · ${run.error?.startsWith("NotEnoughLabels:") ? `Not enough labelled fields to train: ${run.error.slice(16).trim()}` : run.error}`}
                        </Typography>
                    </Stack>
                    {run.state === "RUNNING" && <Typography variant="caption" sx={{ color: INK.muted }}>{tr("You can leave this page; the job keeps running and appears in the list below.")}</Typography>}
                </Box>
            )}
            {!run && status?.busy && <Typography variant="caption" sx={{ color: INK.secondary, display: "block", mt: 1 }}>{tr("A job is already running (started elsewhere); see the list below.")}</Typography>}
        </Box>
    );
}
