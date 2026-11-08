import React from 'react';
import { StyleSheet, Text, View } from 'react-native';
import TileLayoutComponent, { TileSpec } from '../components/Window/TileLayoutComponent';
import { Metric, MiniChart, Panel, Row } from '../components/UI';
import { theme } from '../theme/theme';

export type ScreenKey = 'home' | 'water' | 'houses' | 'billing' | 'tasks' | 'more';

const listContent: Record<Exclude<ScreenKey, 'home' | 'more'>, { title: string; summary: string; icon: string; rows: Array<[string, string, string, string]> }> = {
  water: { title: 'Water readings', summary: 'Latest meter readings across your properties', icon: '◒', rows: [['A-101', 'Recorded today · 09:42', '1,248 L', 'good'], ['B-204', 'Reading due today', '—', 'due'], ['C-302', 'Recorded yesterday', '932 L', 'good'], ['Pump room', 'Shared supply meter', '8,560 L', 'neutral']] },
  houses: { title: 'Homes & blocks', summary: 'Manage homes, blocks and residents', icon: '⌂', rows: [['Block A', '18 homes · 100% occupied', '₹12,400', 'good'], ['Block B', '24 homes · 2 readings due', '₹18,300', 'due'], ['Block C', '16 homes · 96% occupied', '₹9,850', 'good'], ['Green villa', 'Independent home', '₹1,240', 'neutral']] },
  billing: { title: 'Billing & payments', summary: 'Collect, review and reconcile payments', icon: '₹', rows: [['October cycle', '124 invoices generated', '₹2.41L', 'good'], ['Outstanding', '14 homes need follow-up', '₹18,600', 'due'], ['Recent payment', 'A-101 · UPI received', '₹1,240', 'good'], ['Expenses', 'Pump maintenance', '₹4,800', 'neutral']] },
  tasks: { title: 'Tasks', summary: 'Keep operations moving without losing context', icon: '✓', rows: [['Verify Block B meters', 'Assigned to Arun · Today', 'High', 'due'], ['Review September bills', 'Assigned to Meera · Tomorrow', 'Medium', 'neutral'], ['Upload pump invoice', 'Finance team · Oct 27', 'Low', 'good'], ['Resident onboarding', 'Block C · Oct 28', 'Medium', 'neutral']] },
};

function Dashboard() {
  const tiles: TileSpec[] = [
    { id: 'hero', span: 2, children: <Panel tone="navy"><Text style={styles.eyebrow}>WATER OVERVIEW · OCT 2026</Text><Text style={styles.heroNumber}>14,860 <Text style={styles.unit}>L</Text></Text><Text style={styles.heroCopy}>Total consumption this month</Text><View style={styles.progressTrack}><View style={styles.progress} /></View><Text style={styles.heroFoot}>8% lower than September · Great work</Text></Panel> },
    { id: 'consumed', children: <Panel><Metric label="Today's use" value="638 L" note="↓ 12% from yesterday" /></Panel> },
    { id: 'due', children: <Panel><Metric label="Readings due" value="02" note="Needs attention" color={theme.coral} /></Panel> },
    { id: 'chart', span: 2, children: <Panel title="Usage this week" action="View report"><MiniChart /></Panel> },
    { id: 'alert', span: 2, children: <Panel title="Attention"><Row icon="!" title="Two meter readings are due" meta="Block B · submit before 6:00 PM" value="Review" status="due" /></Panel> },
    { id: 'activity', span: 2, children: <Panel title="Recent activity" action="All activity"><Row icon="◒" title="A-101 reading recorded" meta="Today · 09:42" value="1,248 L" status="good" /><Row icon="₹" title="Payment received" meta="A-203 · UPI" value="₹1,240" status="good" /></Panel> },
  ];
  return <TileLayoutComponent tiles={tiles} />;
}

function Listing({ screen }: { screen: Exclude<ScreenKey, 'home' | 'more'> }) {
  const data = listContent[screen];
  return <TileLayoutComponent tiles={[
    { id: 'summary', span: 2, children: <Panel tone="navy"><Text style={styles.eyebrow}>WORKSPACE</Text><Text style={styles.listHero}>{data.title}</Text><Text style={styles.heroCopy}>{data.summary}</Text></Panel> },
    { id: 'stat-a', children: <Panel><Metric label={screen === 'water' ? 'This month' : screen === 'billing' ? 'Collected' : 'Open items'} value={screen === 'water' ? '14.8 kL' : screen === 'billing' ? '₹2.22L' : '12'} note="Updated moments ago" /></Panel> },
    { id: 'stat-b', children: <Panel><Metric label="Action needed" value={screen === 'water' ? '2' : screen === 'billing' ? '14' : '3'} note="Review today" color={theme.coral} /></Panel> },
    { id: 'list', span: 2, children: <Panel title={data.title} action="Filter">{data.rows.map(([title, meta, value, status]) => <Row key={title} icon={data.icon} title={title} meta={meta} value={value} status={status as 'good' | 'due' | 'neutral'} />)}</Panel> },
  ]} />;
}

function More() {
  const tiles: TileSpec[] = [{ id: 'profile', span: 2, children: <Panel tone="navy"><Text style={styles.eyebrow}>YOUR WORKSPACE</Text><Text style={styles.listHero}>Good morning, Asha</Text><Text style={styles.heroCopy}>Lakeview Residency · Administrator</Text></Panel> }, { id: 'manage', span: 2, children: <Panel title="Manage"><View style={styles.moreGrid}>{[['◈','Societies'],['▦','Blocks'],['♙','Users'],['☷','Documents'],['◌','Subscriptions'],['⚙','Settings'],['◉','Permissions'],['?','Help & support']].map(([icon, label]) => <View key={label} style={styles.moreItem}><Text style={styles.moreIcon}>{icon}</Text><Text style={styles.moreLabel}>{label}</Text></View>)}</View></Panel> }];
  return <TileLayoutComponent tiles={tiles} />;
}

export default function ScreenContent({ screen }: { screen: ScreenKey }) { return screen === 'home' ? <Dashboard /> : screen === 'more' ? <More /> : <Listing screen={screen} />; }

const styles = StyleSheet.create({
  eyebrow: { color: '#B8DED8', fontSize: 10, fontWeight: '800', letterSpacing: 1.2 }, heroNumber: { color: '#fff', fontFamily: theme.display, fontSize: 42, fontWeight: '700', letterSpacing: -1.5, marginTop: 16 }, unit: { fontFamily: theme.sans, fontSize: 19, letterSpacing: 0 }, heroCopy: { color: '#D9E7E5', fontSize: 13, marginTop: 3 }, progressTrack: { marginTop: 20, height: 7, borderRadius: 5, backgroundColor: '#346B78', overflow: 'hidden' }, progress: { height: '100%', width: '68%', backgroundColor: '#A8D7D1', borderRadius: 5 }, heroFoot: { color: '#B8DED8', fontSize: 11, fontWeight: '700', marginTop: 10 }, listHero: { color: '#fff', fontFamily: theme.display, fontSize: 29, fontWeight: '700', letterSpacing: -.8, marginTop: 10 },
  moreGrid: { flexDirection: 'row', flexWrap: 'wrap', marginHorizontal: -5 }, moreItem: { width: '25%', alignItems: 'center', paddingHorizontal: 5, paddingVertical: 12 }, moreIcon: { fontSize: 20, color: theme.aqua, marginBottom: 7 }, moreLabel: { fontSize: 11, color: theme.ink, fontWeight: '600', textAlign: 'center' },
});
