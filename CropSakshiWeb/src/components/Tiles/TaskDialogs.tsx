import { Button, Dialog, DialogActions, DialogContent, DialogTitle, MenuItem, Stack, TextField } from "@mui/material";
import { useEffect, useState } from "react";
import { TaskActions } from "../../api/actions/Actions";
import { Assignee } from "../../api/Types";
import { useApp } from "../../context/AppContext";
import { useNotify } from "../../context/NotifyContext";

function AssigneeSelect({ value, onChange, villageId }: { value: string; onChange: (v: string) => void; villageId?: string }) {
    const { t, tx } = useApp();
    const [list, setList] = useState<Assignee[]>([]);
    useEffect(() => { TaskActions.assignees(villageId).then(r => setList(r.payload)).catch(() => setList([])); }, [villageId]);
    return (
        <TextField select label={t("assignee")} value={value} onChange={e => onChange(e.target.value)} fullWidth>
            <MenuItem value="">—</MenuItem>
            {list.map(a => <MenuItem key={a.id} value={a.id}>{tx(a.name, a.nameTe || a.name)} ({a.openTasks} {tx("open", "తెరిచి ఉన్నవి")})</MenuItem>)}
        </TextField>
    );
}

export function RequestInspectionDialog({ parcelId, villageId, open, onClose }: { parcelId: string; villageId?: string; open: boolean; onClose: (changed: boolean) => void }) {
    const { t, season, dict, label } = useApp();
    const notify = useNotify();
    const [reason, setReason] = useState("RANDOM_AUDIT");
    const [assignee, setAssignee] = useState("");
    const [due, setDue] = useState("");
    const submit = () =>
        TaskActions.create({ parcelId, seasonId: season!.id, reasonCode: reason, assigneeId: assignee || undefined, dueDate: due || undefined })
            .then(r => { notify.success(r.message); onClose(true); }).catch(notify.error);
    return (
        <Dialog open={open} onClose={() => onClose(false)} fullWidth maxWidth="xs">
            <DialogTitle>{t("createTask")}</DialogTitle>
            <DialogContent>
                <Stack spacing={2} sx={{ mt: 1 }}>
                    <TextField select label={t("reason")} value={reason} onChange={e => setReason(e.target.value)}>
                        {(dict.CS_TASK_REASON ?? []).map(r => <MenuItem key={r.code} value={r.code}>{label("CS_TASK_REASON", r.code)}</MenuItem>)}
                    </TextField>
                    <AssigneeSelect value={assignee} onChange={setAssignee} villageId={villageId} />
                    <TextField type="date" label={t("due")} value={due} onChange={e => setDue(e.target.value)} InputLabelProps={{ shrink: true }} />
                </Stack>
            </DialogContent>
            <DialogActions><Button onClick={() => onClose(false)}>{t("cancel")}</Button><Button variant="contained" onClick={submit}>{t("save")}</Button></DialogActions>
        </Dialog>
    );
}

export function AssignDialog({ taskId, villageId, open, onClose }: { taskId: string; villageId?: string; open: boolean; onClose: (changed: boolean) => void }) {
    const { t } = useApp();
    const notify = useNotify();
    const [assignee, setAssignee] = useState("");
    const [due, setDue] = useState("");
    const submit = () => TaskActions.assign(taskId, assignee, due || undefined)
        .then(r => { notify.success(r.message); onClose(true); }).catch(notify.error);
    return (
        <Dialog open={open} onClose={() => onClose(false)} fullWidth maxWidth="xs">
            <DialogTitle>{t("assign")}</DialogTitle>
            <DialogContent>
                <Stack spacing={2} sx={{ mt: 1 }}>
                    <AssigneeSelect value={assignee} onChange={setAssignee} villageId={villageId} />
                    <TextField type="date" label={t("due")} value={due} onChange={e => setDue(e.target.value)} InputLabelProps={{ shrink: true }} />
                </Stack>
            </DialogContent>
            <DialogActions><Button onClick={() => onClose(false)}>{t("cancel")}</Button><Button variant="contained" disabled={!assignee} onClick={submit}>{t("assign")}</Button></DialogActions>
        </Dialog>
    );
}

export function ResolveDialog({ taskId, suggestedCrop, open, onClose }: { taskId: string; suggestedCrop?: string; open: boolean; onClose: (changed: boolean) => void }) {
    const { t, tx, dict, label } = useApp();
    const notify = useNotify();
    const [crop, setCrop] = useState(suggestedCrop ?? "");
    const [note, setNote] = useState("");
    useEffect(() => setCrop(suggestedCrop ?? ""), [suggestedCrop]);
    const submit = () => TaskActions.resolve(taskId, crop, note).then(r => { notify.success(r.message); onClose(true); }).catch(notify.error);
    return (
        <Dialog open={open} onClose={() => onClose(false)} fullWidth maxWidth="xs">
            <DialogTitle>{t("resolve")}</DialogTitle>
            <DialogContent>
                <Stack spacing={2} sx={{ mt: 1 }}>
                    <TextField select label={t("crop")} value={crop} onChange={e => setCrop(e.target.value)}>
                        {(dict.CS_CROP ?? []).map(c => <MenuItem key={c.code} value={c.code}>{label("CS_CROP", c.code)}</MenuItem>)}
                    </TextField>
                    <TextField label={t("note")} value={note} onChange={e => setNote(e.target.value)} multiline minRows={2} required
                        helperText={tx("Recorded in the audit trail with your name", "మీ పేరుతో ఆడిట్ రికార్డులో నమోదు అవుతుంది")} />
                </Stack>
            </DialogContent>
            <DialogActions><Button onClick={() => onClose(false)}>{t("cancel")}</Button><Button variant="contained" disabled={!crop || !note.trim()} onClick={submit}>{t("resolve")}</Button></DialogActions>
        </Dialog>
    );
}
