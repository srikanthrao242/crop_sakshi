import React, { ReactNode, useEffect, useRef } from 'react';
import { Animated, Pressable, StyleSheet, Text, View } from 'react-native';
import { theme } from '../theme/theme';

export function Panel({ title, action, children, tone = 'light' }: { title?: string; action?: string; children: ReactNode; tone?: 'light' | 'navy' }) {
  const rise = useRef(new Animated.Value(8)).current;
  useEffect(() => { Animated.spring(rise, { toValue: 0, useNativeDriver: true, friction: 8 }).start(); }, [rise]);
  return <Animated.View style={[styles.panel, tone === 'navy' && styles.navyPanel, { transform: [{ translateY: rise }] }]}>
    {(title || action) && <View style={styles.panelTop}><Text style={[styles.panelTitle, tone === 'navy' && styles.lightText]}>{title}</Text>{action && <Text style={styles.action}>{action}</Text>}</View>}
    {children}
  </Animated.View>;
}

export function Metric({ label, value, note, color = theme.aqua }: { label: string; value: string; note: string; color?: string }) {
  return <View style={styles.metric}><View style={[styles.metricDot, { backgroundColor: color }]} /><Text style={styles.metricLabel}>{label}</Text><Text style={styles.metricValue}>{value}</Text><Text style={[styles.note, { color }]}>{note}</Text></View>;
}

export function Row({ icon, title, meta, value, status }: { icon: string; title: string; meta: string; value?: string; status?: 'good' | 'due' | 'neutral' }) {
  return <Pressable style={({ pressed }) => [styles.row, pressed && styles.pressed]}><View style={styles.iconBubble}><Text>{icon}</Text></View><View style={styles.rowCopy}><Text style={styles.rowTitle}>{title}</Text><Text style={styles.rowMeta}>{meta}</Text></View>{value && <View><Text style={styles.rowValue}>{value}</Text>{status && <Text style={[styles.status, status === 'good' ? styles.good : status === 'due' ? styles.due : styles.neutral]}>{status === 'good' ? 'On track' : status === 'due' ? 'Due' : 'Active'}</Text>}</View>}</Pressable>;
}

export function MiniChart() {
  const heights = [30, 44, 35, 57, 50, 72, 64];
  return <View style={styles.chart}>{heights.map((h, i) => <View key={i} style={styles.barWrap}><View style={[styles.bar, { height: h, backgroundColor: i === 6 ? theme.aqua : '#A9E6E8' }]} /><Text style={styles.day}>{['M','T','W','T','F','S','S'][i]}</Text></View>)}</View>;
}

const styles = StyleSheet.create({
  panel: { backgroundColor: theme.surface, borderRadius: theme.radius, padding: 18, borderWidth: 1, borderColor: 'rgba(19, 33, 43, .06)', shadowColor: '#13212B', shadowOpacity: .055, shadowRadius: 18, shadowOffset: { width: 0, height: 6 }, elevation: 2 },
  navyPanel: { backgroundColor: theme.navy }, panelTop: { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center', marginBottom: 14 }, panelTitle: { fontSize: 15, fontWeight: '700', color: theme.ink }, lightText: { color: '#fff' }, action: { fontSize: 12, fontWeight: '700', color: theme.aqua },
  metric: { minHeight: 125 }, metricDot: { width: 8, height: 8, borderRadius: 4, marginBottom: 14 }, metricLabel: { fontSize: 12, color: theme.inkSoft, marginBottom: 5 }, metricValue: { fontFamily: theme.display, fontSize: 29, letterSpacing: -.8, fontWeight: '700', color: theme.ink }, note: { marginTop: 7, fontSize: 11, fontWeight: '700' },
  row: { flexDirection: 'row', alignItems: 'center', paddingVertical: 12, borderBottomWidth: 1, borderBottomColor: theme.line }, pressed: { opacity: .62 }, iconBubble: { width: 35, height: 35, borderRadius: 12, backgroundColor: theme.aquaPale, alignItems: 'center', justifyContent: 'center', marginRight: 11 }, rowCopy: { flex: 1 }, rowTitle: { color: theme.ink, fontSize: 14, fontWeight: '700' }, rowMeta: { color: theme.muted, fontSize: 12, marginTop: 3 }, rowValue: { textAlign: 'right', color: theme.ink, fontWeight: '800', fontSize: 13 }, status: { marginTop: 3, textAlign: 'right', fontSize: 10, fontWeight: '700' }, good: { color: theme.green }, due: { color: theme.coral }, neutral: { color: theme.blue },
  chart: { height: 104, flexDirection: 'row', alignItems: 'flex-end', justifyContent: 'space-between', paddingTop: 7 }, barWrap: { alignItems: 'center', width: '12%' }, bar: { width: 10, borderRadius: 8 }, day: { color: theme.muted, fontSize: 10, marginTop: 6 },
});
