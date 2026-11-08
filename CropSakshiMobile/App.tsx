import React from 'react';
import { Image, Pressable, SafeAreaView, ScrollView, StatusBar, StyleSheet, Text, View } from 'react-native';
import ScreenContent, { ScreenKey } from './src/screens/ScreenContent';
import { theme } from './src/theme/theme';
import { SessionProvider, useSession } from './src/context/SessionContext';

const navigation: Array<{ key: ScreenKey; icon: string; label: string }> = [
  { key: 'home', icon: '⌂', label: 'Home' }, { key: 'water', icon: '◒', label: 'Water' }, { key: 'houses', icon: '▦', label: 'Homes' }, { key: 'billing', icon: '₹', label: 'Billing' }, { key: 'tasks', icon: '✓', label: 'Tasks' }, { key: 'more', icon: '•••', label: 'More' },
];

export default function App() {
  return <SessionProvider><WaterMeasureApp /></SessionProvider>;
}

function WaterMeasureApp() {
  const { activeScreen: screen, isRestoring, setActiveScreen } = useSession();
  const title = navigation.find((item) => item.key === screen)?.label ?? 'Home';
  if (isRestoring) return <SafeAreaView style={styles.loading}><StatusBar barStyle="dark-content" /><Text style={styles.loadingBrand}>water measure</Text><Text style={styles.loadingCopy}>Restoring your workspace…</Text></SafeAreaView>;
  return <SafeAreaView style={styles.safe}><StatusBar barStyle="dark-content" />
    <View style={styles.topbar}><View style={styles.brand} accessibilityLabel="Water Measure"><Image source={require('./assets/sms-logo.png')} style={styles.logo} /><View><Text style={styles.brandName}>water measure</Text><Text style={styles.place}>LAKEVIEW RESIDENCY</Text></View></View><Pressable style={styles.bell}><Text>♧</Text><View style={styles.badge} /></Pressable></View>
    <ScrollView contentContainerStyle={styles.content} showsVerticalScrollIndicator={false}><View style={styles.headingRow}><View><Text style={styles.kicker}>LIVE WORKSPACE</Text><Text style={styles.heading}>{screen === 'home' ? 'Overview' : title}</Text></View><Pressable style={styles.filter}><Text style={styles.filterText}>{screen === 'home' ? 'October ▾' : '+ Add'}</Text></Pressable></View><ScreenContent screen={screen} /></ScrollView>
    <View style={styles.nav}>{navigation.map((item) => <Pressable key={item.key} style={styles.navItem} onPress={() => setActiveScreen(item.key)}><Text style={[styles.navIcon, screen === item.key && styles.navActive]}>{item.icon}</Text><Text style={[styles.navLabel, screen === item.key && styles.navLabelActive]}>{item.label}</Text></Pressable>)}</View>
  </SafeAreaView>;
}

const styles = StyleSheet.create({ loading: { flex: 1, alignItems: 'center', justifyContent: 'center', backgroundColor: theme.canvas }, loadingBrand: { color: theme.ink, fontFamily: theme.display, fontWeight: '700', fontSize: 29 }, loadingCopy: { color: theme.muted, fontSize: 12, marginTop: 9 }, safe: { flex: 1, backgroundColor: theme.canvas }, topbar: { height: 70, backgroundColor: theme.surface, paddingHorizontal: 20, flexDirection: 'row', alignItems: 'center', justifyContent: 'space-between', borderBottomWidth: 1, borderBottomColor: theme.line }, brand: { flexDirection: 'row', alignItems: 'center' }, logo: { height: 38, width: 38, resizeMode: 'contain', marginRight: 9 }, brandName: { color: theme.ink, fontFamily: theme.display, fontSize: 19, fontWeight: '700', letterSpacing: -.4 }, place: { color: theme.muted, fontSize: 8, fontWeight: '800', letterSpacing: 1, marginTop: 2 }, bell: { height: 36, width: 36, alignItems: 'center', justifyContent: 'center', backgroundColor: theme.canvas, borderRadius: 12 }, badge: { position: 'absolute', width: 7, height: 7, borderRadius: 4, backgroundColor: theme.coral, top: 8, right: 8 }, content: { padding: 20, paddingBottom: 106 }, headingRow: { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'flex-end', marginBottom: 18 }, kicker: { color: theme.aqua, fontWeight: '800', fontSize: 10, letterSpacing: 1.1 }, heading: { color: theme.ink, fontFamily: theme.display, fontSize: 31, fontWeight: '700', letterSpacing: -.8, marginTop: 3 }, filter: { backgroundColor: theme.aquaPale, paddingVertical: 9, paddingHorizontal: 12, borderRadius: 12 }, filterText: { color: theme.aqua, fontSize: 12, fontWeight: '800' }, nav: { height: 68, backgroundColor: theme.surface, borderTopWidth: 1, borderTopColor: theme.line, flexDirection: 'row', justifyContent: 'space-around', paddingTop: 8 }, navItem: { alignItems: 'center', minWidth: 45 }, navIcon: { fontSize: 19, color: theme.muted, height: 25 }, navActive: { color: theme.aqua }, navLabel: { fontSize: 9, fontWeight: '700', color: theme.muted, marginTop: 2 }, navLabelActive: { color: theme.aqua } });
