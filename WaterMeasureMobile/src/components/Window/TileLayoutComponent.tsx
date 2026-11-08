import React, { ReactNode, useMemo } from 'react';
import { Dimensions, DimensionValue, StyleSheet, View } from 'react-native';

export type TileSpec = {
  id: string;
  span?: 1 | 2;
  children: ReactNode;
};

type Props = { tiles: TileSpec[]; gap?: number };

/**
 * The mobile counterpart to the web grid. Tiles become a single calm column on
 * narrow phones and retain a two-column composition on larger handsets/tablets.
 */
export default function TileLayoutComponent({ tiles, gap = 14 }: Props) {
  const width = Dimensions.get('window').width;
  const columns = width >= 680 ? 2 : 1;
  const halfWidth = useMemo<DimensionValue>(() => (columns === 2 ? '50%' : '100%'), [columns]);

  return (
    <View style={[styles.grid, { marginHorizontal: -gap / 2 }]}>
      {tiles.map((tile) => {
        const isFull = columns === 1 || tile.span === 2;
        return (
          <View
            key={tile.id}
            style={[
              styles.tile,
              { paddingHorizontal: gap / 2, marginBottom: gap, width: isFull ? '100%' : halfWidth },
            ]}
          >
            {tile.children}
          </View>
        );
      })}
    </View>
  );
}

const styles = StyleSheet.create({ grid: { flexDirection: 'row', flexWrap: 'wrap' }, tile: { minWidth: 0 } });
