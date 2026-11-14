import React, { useEffect } from 'react';
import { AppState, Pressable, SafeAreaView, StatusBar, StyleSheet, Text, View } from 'react-native';
import { SessionProvider, useSession } from './src/context/SessionContext';
import { queue } from './src/offline/queue';
import BookingScreen from './src/screens/farmer/BookingScreen';
import MyLandsScreen from './src/screens/farmer/MyLandsScreen';
import ParcelScreen from './src/screens/farmer/ParcelScreen';
import LoginScreen from './src/screens/LoginScreen';
import InspectionScreen from './src/screens/officer/InspectionScreen';
import TasksScreen from './src/screens/officer/TasksScreen';
import ProfileScreen from './src/screens/ProfileScreen';
import SyncScreen from './src/screens/SyncScreen';
import { FieldsIcon, ProfileIcon, SyncIcon, TasksIcon } from './src/components/Icons';
import { theme } from './src/theme/theme';

export default function App() {
  return <SessionProvider><CropSakshiApp /></SessionProvider>;
}

function CropSakshiApp() {
  const { isRestoring, user, isFarmer, route, navigate, back, t } = useSession();

  // Retry queued submissions whenever the app returns to the foreground.
  useEffect(() => {
    if (!user) return;
    void queue.flush().catch(() => undefined);
    const sub = AppState.addEventListener('change', s => { if (s === 'active') void queue.flush().catch(() => undefined); });
    return () => sub.remove();
  }, [user]);

  if (isRestoring) return <SafeAreaView style={styles.loading}><Text style={styles.brand}>CropSakshi · పంటసాక్షి</Text></SafeAreaView>;
  if (!user) return <SafeAreaView style={styles.safe}><StatusBar barStyle="dark-content" backgroundColor={theme.canvas} /><LoginScreen /></SafeAreaView>;

  const tabs = [
    { key: 'home' as const, Icon: isFarmer ? FieldsIcon : TasksIcon, label: isFarmer ? t('myLands') : t('tasks') },
    { key: 'sync' as const, Icon: SyncIcon, label: t('sync') },
    { key: 'profile' as const, Icon: ProfileIcon, label: t('profile') },
  ];
  const screen = (() => {
    switch (route.name) {
      case 'home': return isFarmer ? <MyLandsScreen /> : <TasksScreen />;
      case 'parcel': return <ParcelScreen parcelId={route.parcelId} />;
      case 'booking': return <BookingScreen parcelId={route.parcelId} areaHa={route.areaHa} />;
      case 'inspect': return <InspectionScreen taskId={route.taskId} parcelId={route.parcelId} predicted={route.predicted} farmer={route.farmer} />;
      case 'sync': return <SyncScreen />;
      case 'profile': return <ProfileScreen />;
    }
  })();
  const isRoot = ['home', 'sync', 'profile'].includes(route.name);

  return (
    <SafeAreaView style={styles.safe}>
      <StatusBar barStyle="light-content" backgroundColor={theme.primary} />
      <View style={styles.topbar}>
        {!isRoot && <Pressable onPress={back} hitSlop={16} style={{ paddingRight: 14 }}><Text style={styles.backText}>‹ {t('back')}</Text></Pressable>}
        <Text style={styles.topTitle}>{t('appName')}</Text>
      </View>
      <View style={{ flex: 1 }}>{screen}</View>
      <View style={styles.nav}>
        {tabs.map(tab => {
          const on = route.name === tab.key || (tab.key === 'home' && !isRoot);
          return (
            <Pressable key={tab.key} accessibilityRole="tab" accessibilityState={{ selected: on }} style={styles.navItem} onPress={() => navigate({ name: tab.key })}>
              <View style={[styles.navPill, on && styles.navPillOn]}><tab.Icon color={on ? theme.primaryDark : theme.muted} /></View>
              <Text style={[styles.navLabel, on && styles.navLabelOn]}>{tab.label}</Text>
            </Pressable>
          );
        })}
      </View>
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  loading: { flex: 1, alignItems: 'center', justifyContent: 'center', backgroundColor: theme.canvas },
  brand: { fontSize: 26, fontWeight: '800', color: theme.primaryDark },
  safe: { flex: 1, backgroundColor: theme.canvas },
  topbar: { height: 56, backgroundColor: theme.primary, flexDirection: 'row', alignItems: 'center', paddingHorizontal: 18 },
  topTitle: { color: '#fff', fontSize: 20, fontWeight: '800' },
  backText: { color: '#fff', fontSize: 17, fontWeight: '700' },
  nav: { height: 76, backgroundColor: theme.surface, borderTopWidth: 1, borderTopColor: theme.line, flexDirection: 'row' },
  navItem: { flex: 1, alignItems: 'center', justifyContent: 'center', minHeight: theme.touch },
  navPill: { width: 60, height: 32, borderRadius: 16, alignItems: 'center', justifyContent: 'center' },
  navPillOn: { backgroundColor: theme.primaryPale },
  navLabel: { fontSize: 13, fontWeight: '600', color: theme.muted, marginTop: 4 },
  navLabelOn: { color: theme.primary, fontWeight: '800' },
});
