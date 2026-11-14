import React, { useState } from 'react';
import { Alert, Pressable, ScrollView, Text, View } from 'react-native';
import { Button, Choice, CropPicker, Field, Panel, styles } from '../../components/UI';
import { useSession } from '../../context/SessionContext';
import { newKey, queue } from '../../offline/queue';
import { theme } from '../../theme/theme';

/** Crop booking: main crop (+ optional intercrop), area, sowing date, water source. Works offline. */
export default function BookingScreen({ parcelId, areaHa }: { parcelId: string; areaHa?: number }) {
  const { t, season, dict, label, lang, back, srv } = useSession();
  const [main, setMain] = useState<string>();
  const [mainArea, setMainArea] = useState(areaHa != null ? Number(areaHa).toFixed(2) : '');
  const [inter, setInter] = useState<string>();
  const [interArea, setInterArea] = useState('');
  const [showInter, setShowInter] = useState(false);
  const [sowing, setSowing] = useState('');
  const [irrigation, setIrrigation] = useState<string>();
  const [busy, setBusy] = useState(false);
  const [key] = useState(() => newKey('bk')); // stable across retries of this form

  const dateOk = !sowing || /^\d{4}-\d{2}-\d{2}$/.test(sowing);
  const submit = async () => {
    if (!season || !main) return;
    const items = [{ cropCode: main, areaHa: Number(mainArea), isIntercrop: false }];
    if (showInter && inter && Number(interArea) > 0) items.push({ cropCode: inter, areaHa: Number(interArea), isIntercrop: true });
    setBusy(true);
    try {
      const res = await queue.submit('booking', {
        parcelId, seasonId: season.id, sowingDate: sowing || null, irrigationCode: irrigation ?? null, items, notes: null,
        idempotencyKey: key, capturedAt: new Date().toISOString(),
      }, `${label('CS_CROP', main)} ${mainArea} ${t('ha')}`);
      Alert.alert(t('appName'), res === 'sent' ? t('saved') : t('queued'));
      back();
    } catch (e) {
      Alert.alert(t('appName'), srv((e as Error).message));
    } finally { setBusy(false); }
  };

  return (
    <ScrollView contentContainerStyle={{ padding: 18, paddingBottom: 110 }} keyboardShouldPersistTaps="handled">
      <Text style={[styles.big, { marginBottom: 14 }]}>{t('reportCrop')}</Text>
      <Panel title={t('whichCrop')}>
        <CropPicker value={main} onChange={setMain} />
        <View style={{ height: 12 }} />
        <Field label={t('cropArea')} value={mainArea} onChangeText={setMainArea} keyboardType="decimal-pad" />
        {!showInter ? (
          <Pressable onPress={() => setShowInter(true)}><Text style={{ color: theme.primary, fontWeight: '700', fontSize: 16 }}>+ {t('addIntercrop')}</Text></Pressable>
        ) : (<>
          <CropPicker value={inter} onChange={setInter} exclude={main ? [main] : []} />
          <View style={{ height: 12 }} />
          <Field label={t('cropArea')} value={interArea} onChangeText={setInterArea} keyboardType="decimal-pad" />
        </>)}
      </Panel>
      <View style={{ height: 14 }} />
      <Panel title={t('irrigation')}>
        <Choice value={irrigation} onChange={setIrrigation}
          options={(dict.CS_IRRIGATION ?? []).map(d => ({ code: d.code, label: lang === 'te' && d.displayNameTe ? d.displayNameTe : d.displayName }))} />
        <View style={{ height: 12 }} />
        <Field label={t('sowingDate')} value={sowing} onChangeText={setSowing} placeholder="2026-07-05" keyboardType="numbers-and-punctuation" />
      </Panel>
      <Button title={t('submit')} busy={busy} disabled={!main || !(Number(mainArea) > 0) || !dateOk} onPress={submit} />
      <Button title={t('cancel')} kind="secondary" onPress={back} />
    </ScrollView>
  );
}
