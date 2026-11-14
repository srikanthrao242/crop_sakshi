import Geolocation from '@react-native-community/geolocation';
import React, { useState } from 'react';
import { Alert, PermissionsAndroid, Platform, ScrollView, Text } from 'react-native';
import { Banner, Button, CropPicker, Field, Panel, styles } from '../../components/UI';
import { useSession } from '../../context/SessionContext';
import { newKey, queue } from '../../offline/queue';
import { theme } from '../../theme/theme';

type Fix = { lat: number; lon: number; accuracy: number; at: string };

async function locate(): Promise<Fix> {
  if (Platform.OS === 'android') {
    const ok = await PermissionsAndroid.request(PermissionsAndroid.PERMISSIONS.ACCESS_FINE_LOCATION);
    if (ok !== PermissionsAndroid.RESULTS.GRANTED) throw new Error('Location permission denied');
  }
  return new Promise((resolve, reject) =>
    Geolocation.getCurrentPosition(
      p => resolve({ lat: p.coords.latitude, lon: p.coords.longitude, accuracy: p.coords.accuracy, at: new Date(p.timestamp).toISOString() }),
      e => reject(new Error(e.message)),
      { enableHighAccuracy: true, timeout: 30000, maximumAge: 10000 },
    ));
}

/** Officer inspection: observed crop + GPS fix (accuracy shown and stored separately from upload time). */
export default function InspectionScreen({ taskId, parcelId, predicted, farmer }: { taskId?: string; parcelId: string; predicted?: string; farmer?: string }) {
  const { t, season, label, back, srv } = useSession();
  const [crop, setCrop] = useState<string>();
  const [area, setArea] = useState('');
  const [notes, setNotes] = useState('');
  const [fix, setFix] = useState<Fix | null>(null);
  const [locating, setLocating] = useState(false);
  const [busy, setBusy] = useState(false);
  const [key] = useState(() => newKey('in'));

  const capture = async () => {
    setLocating(true);
    try { setFix(await locate()); } catch (e) { Alert.alert(t('captureGps'), (e as Error).message); } finally { setLocating(false); }
  };

  const submit = async () => {
    if (!season || !crop || !fix) return;
    setBusy(true);
    try {
      const res = await queue.submit('inspect', {
        taskId: taskId ?? null, parcelId, seasonId: season.id, cropCode: crop, sownAreaHa: area ? Number(area) : null,
        notes: notes || null, lat: fix.lat, lon: fix.lon, gpsAccuracyM: Math.round(fix.accuracy * 10) / 10,
        capturedAt: fix.at, idempotencyKey: key,
      }, `${t('inspect')}: ${label('CS_CROP', crop)}`);
      Alert.alert(t('appName'), res === 'sent' ? t('saved') : t('queued'));
      back();
    } catch (e) {
      Alert.alert(t('appName'), srv((e as Error).message));
    } finally { setBusy(false); }
  };

  const accuracyColor = !fix ? theme.muted : fix.accuracy <= 15 ? theme.good : fix.accuracy <= 50 ? theme.warning : theme.critical;
  return (
    <ScrollView contentContainerStyle={{ padding: 18, paddingBottom: 110 }} keyboardShouldPersistTaps="handled">
      <Text style={[styles.big, { marginBottom: 6 }]}>{t('inspect')}</Text>
      <Text style={[styles.muted, { marginBottom: 14 }]}>{t('farmerSays')}: {label('CS_CROP', farmer)} · {t('modelSays')}: {label('CS_CROP', predicted)}</Text>

      <Panel title={t('captureGps')}>
        {fix ? (
          <Text style={{ fontSize: 16, color: accuracyColor, fontWeight: '700' }}>
            {fix.lat.toFixed(6)}, {fix.lon.toFixed(6)} · ±{Math.round(fix.accuracy)} m {t('gpsAccuracy')}
          </Text>
        ) : <Banner text={t('gpsNeeded')} />}
        <Button title={fix ? `↻ ${t('captureGps')}` : t('captureGps')} kind={fix ? 'secondary' : 'primary'} busy={locating} onPress={capture} />
      </Panel>
      <Text style={{ height: 14 }} />
      <Panel title={t('observedCrop')}>
        <CropPicker value={crop} onChange={setCrop} />
        <Text style={{ height: 12 }} />
        <Field label={t('cropArea')} value={area} onChangeText={setArea} keyboardType="decimal-pad" />
        <Field label={t('notes')} value={notes} onChangeText={setNotes} multiline style={{ minHeight: 80, textAlignVertical: 'top', paddingTop: 12 }} />
      </Panel>
      <Button title={t('submit')} busy={busy} disabled={!crop || !fix} onPress={submit} />
      <Button title={t('cancel')} kind="secondary" onPress={back} />
    </ScrollView>
  );
}
