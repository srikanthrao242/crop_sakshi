import React, { useEffect, useState } from 'react';
import { Alert, ScrollView, Text, View } from 'react-native';
import { Data, ParcelDetail } from '../../api/endpoints';
import { Banner, Button, CropPicker, Loading, Panel, StatusPill, styles } from '../../components/UI';
import { useSession } from '../../context/SessionContext';
import { newKey, queue } from '../../offline/queue';
import { theme } from '../../theme/theme';

/** Farmer parcel view: satellite estimate vs own report, with confirm / correct. */
export default function ParcelScreen({ parcelId }: { parcelId: string }) {
  const { t, season, label, navigate, back, vname, srv } = useSession();
  const [d, setD] = useState<ParcelDetail | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [correcting, setCorrecting] = useState(false);
  const [crop, setCrop] = useState<string>();
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    if (season) Data.parcelDetail(parcelId, season.id).then(r => setD(r.payload)).catch(e => setError(srv((e as Error).message)));
  }, [parcelId, season]);

  if (error) return <View style={{ padding: 18 }}><Banner text={error} tone="error" /><Button title={t('back')} kind="secondary" onPress={back} /></View>;
  if (!d || !season) return <Loading />;
  const p = d.summary;
  const pred = d.predictions[0];
  const booking = d.bookings.find(b => !b.superseded);
  const mine = d.verifications.find(v => v.sourceCode === 'FARMER');
  const officer = d.verifications.find(v => v.sourceCode !== 'FARMER');

  const verify = async (decisionCode: 'CONFIRMED' | 'CORRECTED' | 'REPORTED', cropCode: string) => {
    setBusy(true);
    try {
      const res = await queue.submit('farmerVerify', {
        parcelId, seasonId: season.id, predictionId: pred?.id ?? null, decisionCode, cropCode,
        capturedAt: new Date().toISOString(), idempotencyKey: newKey('fv'),
      }, `${t('survey')} ${p.surveyNumber}: ${label('CS_CROP', cropCode)}`);
      Alert.alert(t('appName'), res === 'sent' ? t('saved') : t('queued'));
      back();
    } catch (e) {
      Alert.alert(t('appName'), srv((e as Error).message));
    } finally { setBusy(false); }
  };

  return (
    <ScrollView contentContainerStyle={{ padding: 18, paddingBottom: 110 }}>
      <Text style={styles.muted}>{vname(p)} · {p.areaHa != null ? `${Number(p.areaHa).toFixed(2)} ${t('ha')}` : ''}</Text>
      <Text style={[styles.big, { marginBottom: 8 }]}>{t('survey')} {p.surveyNumber}{p.subdivision ? '/' + p.subdivision : ''}</Text>
      <View style={{ marginBottom: 14 }}><StatusPill status={p.registerStatus} /></View>
      {p.isDemo && <Banner text={t('demo')} />}

      <Panel title={t('satelliteSays')} accent="#eb6834">
        {!pred ? <Text style={styles.muted}>{t('noEstimate')}</Text>
          : pred.statusCode === 'INSUFFICIENT_DATA' ? <Text style={{ fontSize: 16, color: theme.inkSoft }}>{t('insufficient')}</Text>
          : pred.statusCode === 'TOO_EARLY' ? <Text style={{ fontSize: 16, color: theme.inkSoft }}>{t('tooEarly')}</Text>
            : (<>
              <Text style={{ fontSize: 30, fontWeight: '800', color: theme.ink }}>{label('CS_CROP', pred.cropCode)}</Text>
              {pred.statusCode === 'EARLY_ESTIMATE' && <Text style={{ color: theme.inkSoft, fontWeight: '700', marginTop: 4 }}>{t('earlyEstimate')}</Text>}
              {pred.confidence != null && <Text style={styles.muted}>{Math.round(pred.confidence * 100)}% {t('confidence')}</Text>}
              {pred.isIllustrative && <Text style={{ color: theme.warning, fontWeight: '700', marginTop: 6 }}>{t('illustrative')}</Text>}
            </>)}
      </Panel>
      <View style={{ height: 14 }} />

      {pred?.cropCode && !mine && p.registerStatus === 'AWAITING_FARMER' && (
        <Panel title={t('isThisRight')}>
          {!correcting ? (<>
            <Button title={`${t('yesCorrect')} — ${label('CS_CROP', pred.cropCode)}`} busy={busy} onPress={() => verify('CONFIRMED', pred.cropCode!)} />
            <Button title={t('noDifferent')} kind="secondary" onPress={() => setCorrecting(true)} />
          </>) : (<>
            <Text style={[styles.muted, { marginBottom: 8 }]}>{t('whichCrop')}</Text>
            <CropPicker value={crop} onChange={setCrop} exclude={[pred.cropCode]} />
            <Button title={t('submit')} busy={busy} disabled={!crop} onPress={() => verify('CORRECTED', crop!)} />
            <Button title={t('cancel')} kind="secondary" onPress={() => setCorrecting(false)} />
          </>)}
        </Panel>
      )}
      <View style={{ height: 14 }} />

      <Panel title={t('yourReport')} accent="#2a78d6" action={booking ? t('updateReport') : t('reportCrop')}
        onAction={() => navigate({ name: 'booking', parcelId, areaHa: p.areaHa })}>
        {booking ? booking.items.map(i => (
          <Text key={i.cropCode} style={{ fontSize: 18, color: theme.ink, marginBottom: 4 }}>
            {label('CS_CROP', i.cropCode)} · {i.areaHa} {t('ha')}{i.isIntercrop ? ' (+)' : ''}
          </Text>
        )) : <Button title={t('reportCrop')} onPress={() => navigate({ name: 'booking', parcelId, areaHa: p.areaHa })} />}
        {mine && <Text style={[styles.muted, { marginTop: 6 }]}>✓ {label('CS_CROP', mine.cropCode)}</Text>}
      </Panel>

      {officer && (<>
        <View style={{ height: 14 }} />
        <Panel title={t('officerCheck')} accent="#1baf7a">
          <Text style={{ fontSize: 18, color: theme.ink }}>{label('CS_CROP', officer.cropCode)}</Text>
        </Panel>
      </>)}
    </ScrollView>
  );
}
