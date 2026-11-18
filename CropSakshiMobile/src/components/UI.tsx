import React, { ReactNode, useEffect, useRef, useState } from 'react';
import { ActivityIndicator, Animated, Pressable, StyleSheet, Text, TextInput, TextInputProps, View } from 'react-native';
import { useSession } from '../context/SessionContext';
import { GROUP_STYLE, statusGroup, theme } from '../theme/theme';

export function Panel({ title, action, onAction, children, accent }: { title?: string; action?: string; onAction?: () => void; children: ReactNode; accent?: string }) {
  const rise = useRef(new Animated.Value(8)).current;
  useEffect(() => { Animated.spring(rise, { toValue: 0, useNativeDriver: true, friction: 8 }).start(); }, [rise]);
  return (
    <Animated.View style={[styles.panel, accent ? { borderTopColor: accent, borderTopWidth: 4 } : null, { transform: [{ translateY: rise }] }]}>
      {(title || action) && (
        <View style={styles.panelTop}>
          <Text style={styles.panelTitle}>{title}</Text>
          {action && <Pressable onPress={onAction} hitSlop={12}><Text style={styles.action}>{action}</Text></Pressable>}
        </View>
      )}
      {children}
    </Animated.View>
  );
}

export function Button({ title, onPress, kind = 'primary', disabled, busy }: { title: string; onPress: () => void; kind?: 'primary' | 'secondary' | 'danger'; disabled?: boolean; busy?: boolean }) {
  const bg = kind === 'primary' ? theme.primary : kind === 'danger' ? theme.critical : theme.surface;
  const fg = kind === 'secondary' ? theme.primary : '#fff';
  return (
    <Pressable accessibilityRole="button" disabled={disabled || busy} onPress={onPress}
      style={({ pressed }) => [styles.button, { backgroundColor: bg, borderColor: kind === 'secondary' ? theme.primary : bg }, (pressed || disabled) && { opacity: 0.6 }]}>
      {busy ? <ActivityIndicator color={fg} /> : <Text style={[styles.buttonText, { color: fg }]}>{title}</Text>}
    </Pressable>
  );
}

export function Field(props: TextInputProps & { label: string }) {
  return (
    <View style={{ marginBottom: 14 }}>
      <Text style={styles.label}>{props.label}</Text>
      <TextInput placeholderTextColor={theme.muted} {...props} style={[styles.input, props.style]} />
    </View>
  );
}

/** Big tappable crop grid: farmers pick by name, not by typing. */
export function CropPicker({ value, onChange, exclude = [] }: { value?: string; onChange: (code: string) => void; exclude?: string[] }) {
  const { dict, label } = useSession();
  return (
    <View style={styles.cropGrid}>
      {(dict.CS_CROP ?? []).filter(c => !exclude.includes(c.code)).map(c => {
        const on = c.code === value;
        return (
          <Pressable key={c.code} accessibilityRole="radio" accessibilityState={{ selected: on }} onPress={() => onChange(c.code)}
            style={[styles.cropChoice, on && styles.cropChoiceOn]}>
            <Text style={[styles.cropChoiceText, on && { color: '#fff' }]}>{label('CS_CROP', c.code)}</Text>
          </Pressable>
        );
      })}
    </View>
  );
}

export function Choice({ options, value, onChange }: { options: { code: string; label: string }[]; value?: string; onChange: (c: string) => void }) {
  return (
    <View style={styles.cropGrid}>
      {options.map(o => (
        <Pressable key={o.code} onPress={() => onChange(o.code)} style={[styles.cropChoice, o.code === value && styles.cropChoiceOn]}>
          <Text style={[styles.cropChoiceText, o.code === value && { color: '#fff' }]}>{o.label}</Text>
        </Pressable>
      ))}
    </View>
  );
}

/** "Season: Kharif 2026-27 ▾": tap to switch season. Seasons overlap (Kharif to 30 Nov, Rabi from 1 Oct), so the
 *  farmer or officer picks which one they are reporting for; the choice is remembered on this phone. */
export function SeasonPicker() {
  const { t, season, seasons, setSeasonId, seasonName } = useSession();
  const [open, setOpen] = useState(false);
  // Current and recent seasons only: the past-season training data (e.g. 2023-24) is not something to report on.
  const yearAgo = new Date(Date.now() - 365 * 864e5).toISOString().slice(0, 10);
  const recent = seasons.filter(s => s.endDate >= yearAgo || s.id === season?.id);
  const canSwitch = recent.length > 1;
  return (
    <View style={{ marginBottom: 2 }}>
      <Pressable disabled={!canSwitch} onPress={() => setOpen(o => !o)} accessibilityRole="button"
        accessibilityLabel={`${t('season')}: ${seasonName(season)}`} hitSlop={8}>
        <Text style={[styles.muted, canSwitch && { color: theme.primary, fontWeight: '700' }]}>
          {t('season')}: {seasonName(season)}{canSwitch ? (open ? '  ▴' : '  ▾') : ''}
        </Text>
      </Pressable>
      {open && (
        <View style={{ marginTop: 8 }}>
          <Choice value={season?.id} options={recent.map(s => ({ code: s.id, label: seasonName(s) }))}
            onChange={id => { setSeasonId(id); setOpen(false); }} />
        </View>
      )}
    </View>
  );
}

/** Register status: icon + label + color, never color alone. */
export function StatusPill({ status }: { status?: string }) {
  const { t } = useSession();
  const g = statusGroup(status);
  const s = GROUP_STYLE[g];
  return (
    <View style={[styles.pill, { borderColor: s.color }]}>
      <Text style={[styles.pillText, { color: s.color }]}>{s.icon} {t(g)}</Text>
    </View>
  );
}

export function Banner({ text, tone = 'warning' }: { text: string; tone?: 'warning' | 'info' | 'error' | 'success' }) {
  const color = tone === 'warning' ? theme.warning : tone === 'error' ? theme.critical : tone === 'success' ? theme.good : theme.primary;
  return <View style={[styles.banner, { borderColor: color }]}><Text style={[styles.bannerText, { color }]}>{text}</Text></View>;
}

export function Row({ title, meta, right, onPress }: { title: string; meta?: string; right?: ReactNode; onPress?: () => void }) {
  return (
    <Pressable onPress={onPress} disabled={!onPress} style={({ pressed }) => [styles.row, pressed && { opacity: 0.6 }]}>
      <View style={{ flex: 1 }}>
        <Text style={styles.rowTitle}>{title}</Text>
        {meta ? <Text style={styles.rowMeta}>{meta}</Text> : null}
      </View>
      {right}
      {onPress && <Text style={styles.chevron}>›</Text>}
    </Pressable>
  );
}

export function Loading() {
  return <View style={{ padding: 40 }}><ActivityIndicator color={theme.primary} size="large" /></View>;
}

export const styles = StyleSheet.create({
  panel: { backgroundColor: theme.surface, borderRadius: theme.radius, padding: 18, borderWidth: 1, borderColor: 'rgba(22,33,15,.07)', shadowColor: '#16210F', shadowOpacity: 0.05, shadowRadius: 14, shadowOffset: { width: 0, height: 5 }, elevation: 2 },
  panelTop: { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center', marginBottom: 12 },
  panelTitle: { fontSize: 15, fontWeight: '700', color: theme.inkSoft, letterSpacing: 0.2 },
  action: { fontSize: 14, fontWeight: '700', color: theme.primary },
  button: { minHeight: theme.touch, borderRadius: 14, alignItems: 'center', justifyContent: 'center', paddingHorizontal: 18, borderWidth: 1.5, marginTop: 10 },
  buttonText: { fontSize: 17, fontWeight: '700' },
  label: { fontSize: 14, color: theme.inkSoft, marginBottom: 6, fontWeight: '600' },
  input: { minHeight: theme.touch, borderWidth: 1.5, borderColor: theme.line, borderRadius: 12, paddingHorizontal: 14, fontSize: 18, color: theme.ink, backgroundColor: '#fff' },
  cropGrid: { flexDirection: 'row', flexWrap: 'wrap', marginHorizontal: -4 },
  cropChoice: { minHeight: theme.touch, minWidth: '30%', flexGrow: 1, margin: 4, borderRadius: 12, borderWidth: 1.5, borderColor: theme.line, alignItems: 'center', justifyContent: 'center', paddingHorizontal: 8, backgroundColor: '#fff' },
  cropChoiceOn: { backgroundColor: theme.primary, borderColor: theme.primary },
  cropChoiceText: { fontSize: 16, fontWeight: '600', color: theme.ink, textAlign: 'center' },
  pill: { borderWidth: 1.5, borderRadius: 999, paddingHorizontal: 10, paddingVertical: 4, alignSelf: 'flex-start', backgroundColor: '#fff' },
  pillText: { fontSize: 13, fontWeight: '700' },
  banner: { borderWidth: 1.5, borderRadius: 12, padding: 10, marginBottom: 14, backgroundColor: '#fff' },
  bannerText: { fontSize: 13, fontWeight: '600' },
  row: { flexDirection: 'row', alignItems: 'center', minHeight: 64, paddingVertical: 10, borderBottomWidth: 1, borderBottomColor: theme.line },
  rowTitle: { color: theme.ink, fontSize: 17, fontWeight: '700' },
  rowMeta: { color: theme.muted, fontSize: 14, marginTop: 3 },
  chevron: { fontSize: 26, color: theme.muted, marginLeft: 8 },
  big: { fontSize: 28, fontWeight: '800', color: theme.ink },
  muted: { color: theme.muted, fontSize: 14 },
});
