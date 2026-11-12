import React, { useCallback, useEffect, useState } from 'react';
import { RefreshControl, ScrollView, Text, View } from 'react-native';
import { Data, ParcelSummary } from '../../api/endpoints';
import TileLayoutComponent from '../../components/Window/TileLayoutComponent';
import { Banner, Loading, Panel, StatusPill, styles } from '../../components/UI';
import { useSession } from '../../context/SessionContext';
import { cached } from '../../offline/queue';
import { theme } from '../../theme/theme';

export default function MyLandsScreen() {
  const { t, season, label, navigate, lang, vname, srv } = useSession();
  const [parcels, setParcels] = useState<ParcelSummary[] | null>(null);
  const [offline, setOffline] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [refreshing, setRefreshing] = useState(false);

  const load = useCallback(async () => {
    if (!season) return;
    try {
      const r = await cached(`myParcels:${season.id}`, () => Data.myParcels(season.id));
      setParcels(r.data ?? []); setOffline(r.offline); setError(null);
    } catch (e) { setError(srv((e as Error).message)); }
  }, [season]);
  useEffect(() => { void load(); }, [load]);

  if (!parcels && !error) return <Loading />;
  return (
    <ScrollView contentContainerStyle={{ padding: 18, paddingBottom: 110 }}
      refreshControl={<RefreshControl refreshing={refreshing} onRefresh={async () => { setRefreshing(true); await load(); setRefreshing(false); }} />}>
      <Text style={styles.muted}>{t('season')}: {season ? `${lang === 'te' && season.seasonNameTe ? season.seasonNameTe : season.seasonName} ${season.agriYear}` : '—'}</Text>
      <Text style={[styles.big, { marginBottom: 14 }]}>{t('myLands')}</Text>
      {offline && <Banner text={t('offline')} tone="info" />}
      {error && <Banner text={error} tone="error" />}
      {parcels?.some(p => p.isDemo) && <Banner text={t('demo')} />}
      {parcels && parcels.length === 0 && <Panel><Text style={{ fontSize: 16, color: theme.inkSoft }}>{t('noLands')}</Text></Panel>}
      <TileLayoutComponent tiles={(parcels ?? []).map(p => ({
        id: p.id,
        children: (
          <Panel title={`${t('survey')} ${p.surveyNumber}${p.subdivision ? '/' + p.subdivision : ''}`} action={'›'} onAction={() => navigate({ name: 'parcel', parcelId: p.id })}>
            <Text style={{ fontSize: 15, color: theme.inkSoft }}>{vname(p)} · {p.areaHa != null ? `${Number(p.areaHa).toFixed(2)} ${t('ha')}` : ''}</Text>
            <View style={{ flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center', marginTop: 12 }}>
              {(() => {
                // An officer's or supervisor's decision is the official crop: show it first, with the farmer's own
                // answer underneath when it differs. Otherwise: the farmer's report, else the satellite estimate.
                const official = (p.registerStatus === 'RESOLVED' || p.registerStatus === 'OFFICER_VERIFIED') && p.registerCropCode;
                const own = p.farmerVerifiedCropCode ?? p.farmerCropCode;
                return (
                  <View style={{ flexShrink: 1 }}>
                    <Text style={styles.muted}>{official ? t('finalCrop') : own ? t('yourReport') : t('satelliteSays')}</Text>
                    <Text style={{ fontSize: 22, fontWeight: '800', color: theme.ink }}>
                      {label('CS_CROP', official ? p.registerCropCode : own ?? p.predictedCropCode)}
                    </Text>
                    {official && own && own !== p.registerCropCode && (
                      <Text style={styles.muted}>{t('youReported')}: {label('CS_CROP', own)}</Text>
                    )}
                  </View>
                );
              })()}
              <StatusPill status={p.registerStatus} />
            </View>
            {p.registerStatus === 'AWAITING_FARMER' && (
              <Text onPress={() => navigate({ name: 'parcel', parcelId: p.id })} style={{ marginTop: 12, color: theme.primary, fontWeight: '800', fontSize: 16 }}>
                {t('isThisRight')} ›
              </Text>
            )}
          </Panel>
        ),
      }))} />
    </ScrollView>
  );
}
