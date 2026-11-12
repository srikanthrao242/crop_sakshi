import React from 'react';
import { View } from 'react-native';

/* Small line icons drawn with plain Views (no icon font or SVG dependency), 24x24, single colour.
 * Used in the bottom tab bar instead of emoji, which render differently on every phone. */
type P = { color: string; size?: number };
const box = (size: number) => ({ width: size, height: size, alignItems: 'center' as const, justifyContent: 'center' as const });

/** Fields: three crop rows inside a plot. */
export function FieldsIcon({ color, size = 24 }: P) {
  return (
    <View style={box(size)}>
      <View style={{ width: size * 0.84, height: size * 0.72, borderWidth: 2, borderColor: color, borderRadius: 4, justifyContent: 'space-evenly', paddingHorizontal: 3 }}>
        {[0, 1, 2].map(i => <View key={i} style={{ height: 2, borderRadius: 1, backgroundColor: color }} />)}
      </View>
    </View>
  );
}

/** Inspections: a clipboard with two lines. */
export function TasksIcon({ color, size = 24 }: P) {
  return (
    <View style={box(size)}>
      <View style={{ width: size * 0.7, height: size * 0.84, borderWidth: 2, borderColor: color, borderRadius: 4, paddingTop: 6, paddingHorizontal: 3 }}>
        <View style={{ height: 2, backgroundColor: color, borderRadius: 1, marginBottom: 3 }} />
        <View style={{ height: 2, width: '65%', backgroundColor: color, borderRadius: 1 }} />
      </View>
      <View style={{ position: 'absolute', top: size * 0.04, width: size * 0.34, height: 5, borderRadius: 2, backgroundColor: color }} />
    </View>
  );
}

const Arrow = ({ color, up, size }: { color: string; up: boolean; size: number }) => (
  <View style={{ alignItems: 'center', transform: [{ rotate: up ? '0deg' : '180deg' }] }}>
    <View style={{ width: 0, height: 0, borderLeftWidth: 5, borderRightWidth: 5, borderBottomWidth: 6, borderLeftColor: 'transparent', borderRightColor: 'transparent', borderBottomColor: color }} />
    <View style={{ width: 2, height: size * 0.5, backgroundColor: color }} />
  </View>
);

/** Sync: one arrow up, one arrow down. */
export function SyncIcon({ color, size = 24 }: P) {
  return (
    <View style={[box(size), { flexDirection: 'row', gap: 4 }]}>
      <Arrow color={color} up size={size} />
      <Arrow color={color} up={false} size={size} />
    </View>
  );
}

/** Profile: head and shoulders. */
export function ProfileIcon({ color, size = 24 }: P) {
  return (
    <View style={box(size)}>
      <View style={{ width: size * 0.38, height: size * 0.38, borderRadius: size, borderWidth: 2, borderColor: color, marginBottom: 2 }} />
      <View style={{ width: size * 0.72, height: size * 0.32, borderTopLeftRadius: size, borderTopRightRadius: size, borderWidth: 2, borderBottomWidth: 0, borderColor: color }} />
    </View>
  );
}
