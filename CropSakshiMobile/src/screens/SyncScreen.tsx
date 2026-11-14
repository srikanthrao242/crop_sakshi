import React, { useEffect, useState } from 'react';
import { ScrollView, Text } from 'react-native';
import { Banner, Button, Panel, Row, styles } from '../components/UI';
import { useSession } from '../context/SessionContext';
import { QueueItem, queue } from '../offline/queue';
import { theme } from '../theme/theme';

export default function SyncScreen() {
  const { t, srv } = useSession();
  const [items, setItems] = useState<QueueItem[]>([]);
  const [busy, setBusy] = useState(false);
  const [result, setResult] = useState<string | null>(null);
  useEffect(() => queue.subscribe(setItems), []);
  const flush = async () => {
    setBusy(true);
    try { const r = await queue.flush(); setResult(`✓ ${r.sent} · ! ${r.failed} · ${r.remaining}`); } finally { setBusy(false); }
  };
  return (
    <ScrollView contentContainerStyle={{ padding: 18, paddingBottom: 110 }}>
      <Text style={[styles.big, { marginBottom: 14 }]}>{t('sync')}</Text>
      {result && <Banner text={result} tone="info" />}
      <Panel title={`${t('pending')} · ${items.length}`}>
        {items.length === 0 && <Text style={{ fontSize: 16, color: theme.good, fontWeight: '700' }}>✓ {t('nothingPending')}</Text>}
        {items.map(i => (
          <Row key={i.key} title={i.label} meta={i.error ? `! ${srv(i.error)}` : new Date(i.createdAt).toLocaleString()}
            right={i.error ? <Text onPress={() => queue.discard(i.key)} style={{ color: theme.critical, fontWeight: '700', padding: 8 }}>✕</Text> : undefined} />
        ))}
        {items.length > 0 && <Button title={t('sendNow')} busy={busy} onPress={flush} />}
      </Panel>
    </ScrollView>
  );
}
