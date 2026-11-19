import React, { useCallback, useEffect, useState } from 'react';
import { Linking, Platform, RefreshControl, ScrollView, Text, View } from 'react-native';
import { Data, Task } from '../../api/endpoints';
import TileLayoutComponent from '../../components/Window/TileLayoutComponent';
import { Banner, Button, Loading, Panel, styles, SeasonPicker } from '../../components/UI';
import { useSession } from '../../context/SessionContext';
import { cached } from '../../offline/queue';
import { theme } from '../../theme/theme';

export function openNavigation(lat?: number, lon?: number, label?: string) {
  if (lat == null || lon == null) return;
  const url = Platform.OS === 'ios'
    ? `http://maps.apple.com/?daddr=${lat},${lon}&q=${encodeURIComponent(label ?? 'Parcel')}`
    : `geo:${lat},${lon}?q=${lat},${lon}(${encodeURIComponent(label ?? 'Parcel')})`;
  void Linking.openURL(url).catch(() => Linking.openURL(`https://www.google.com/maps/dir/?api=1&destination=${lat},${lon}`));
}

/** Field officer home: today's assigned inspections, highest priority and earliest due first. Cached for no-signal areas. */
export default function TasksScreen() {
  const { t, season, label, navigate, vname, srv } = useSession();
  const [tasks, setTasks] = useState<Task[] | null>(null);
  const [offline, setOffline] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [refreshing, setRefreshing] = useState(false);

  const load = useCallback(async () => {
    if (!season) return;
    try {
      const r = await cached(`tasks:${season.id}`, () => Data.myTasks(season.id));
      setTasks((r.data ?? []).filter(x => x.statusCode !== 'RESOLVED' && x.statusCode !== 'CANCELLED'));
      setOffline(r.offline); setError(null);
    } catch (e) { setError(srv((e as Error).message)); }
  }, [season]);
  useEffect(() => { void load(); }, [load]);

  if (!tasks && !error) return <Loading />;
  return (
    <ScrollView contentContainerStyle={{ padding: 18, paddingBottom: 110 }}
      refreshControl={<RefreshControl refreshing={refreshing} onRefresh={async () => { setRefreshing(true); await load(); setRefreshing(false); }} />}>
      <SeasonPicker />
      <Text style={styles.muted}>{t('todayTasks')}</Text>
      <Text style={[styles.big, { marginBottom: 14 }]}>{t('tasks')} · {tasks?.filter(x => x.statusCode !== 'INSPECTED').length ?? 0}</Text>
      {offline && <Banner text={t('offline')} tone="info" />}
      {error && <Banner text={error} tone="error" />}
      {tasks?.length === 0 && <Panel><Text style={{ fontSize: 16, color: theme.inkSoft }}>{t('noTasks')}</Text></Panel>}
      <TileLayoutComponent tiles={(tasks ?? []).map(task => ({
        id: task.id,
        children: (
          <Panel title={`${t('survey')} ${task.surveyNumber}${task.subdivision ? '/' + task.subdivision : ''} · ${vname(task)}`}
            accent={task.priority === 1 ? theme.critical : task.statusCode === 'INSPECTED' ? theme.good : theme.warningFill}>
            <Text style={{ fontSize: 17, fontWeight: '700', color: theme.ink }}>{label('CS_TASK_REASON', task.reasonCode)}</Text>
            <Text style={[styles.muted, { marginTop: 4 }]}>
              {t('farmerSays')}: {label('CS_CROP', task.farmerCropCode)} · {t('modelSays')}: {label('CS_CROP', task.predictedCropCode)}
            </Text>
            {task.dueDate && <Text style={[styles.muted, { marginTop: 2 }]}>{t('due')}: {task.dueDate}</Text>}
            {task.statusCode === 'INSPECTED'
              ? <Text style={{ marginTop: 10, color: theme.good, fontWeight: '700' }}>✓ {label('CS_TASK_STATUS', task.statusCode)}</Text>
              : (
                <View style={{ flexDirection: 'row', gap: 10 }}>
                  <View style={{ flex: 1 }}><Button title={t('navigate')} kind="secondary" onPress={() => openNavigation(task.centroidLat, task.centroidLon, `Sy ${task.surveyNumber}`)} /></View>
                  <View style={{ flex: 1 }}><Button title={t('inspect')} onPress={() => navigate({ name: 'inspect', taskId: task.id, parcelId: task.parcelId, predicted: task.predictedCropCode, farmer: task.farmerCropCode })} /></View>
                </View>
              )}
          </Panel>
        ),
      }))} />
    </ScrollView>
  );
}
