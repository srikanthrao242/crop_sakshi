import { Layout, Layouts, ReactGridLayoutProps, Responsive, WidthProvider } from "react-grid-layout";
import React, { useEffect, useMemo, useState } from "react";
import { GetComponent } from "../WindowLibrary";
import { BreakPoints } from "../../config/Global";
import { useLayout } from "../../context/LayoutContext";

export interface WindowGridComponentProps extends ReactGridLayoutProps {
    defaultLayout: Layout[];
    preferenceKey: string;
    component?: (i: number) => JSX.Element;
}

export default function TileLayoutComponent(props: WindowGridComponentProps) {
    const ResponsiveGridLayout = useMemo(() => WidthProvider(Responsive), []);
    const [layouts, setLayouts] = useState<Layouts>();
    const layoutContext = useLayout();

    useEffect(() => {
        // Phones/tablets: stack tiles in reading order, full width; give short tiles more height.
        const stacked: Layout[] = [...props.defaultLayout]
            .sort((a, b) => a.y - b.y || a.x - b.x)
            .reduce<Layout[]>((acc, l) => {
                const y = acc.length ? acc[acc.length - 1].y + acc[acc.length - 1].h : 0;
                return [...acc, { ...l, x: 0, y, w: 4, h: l.i === "KpiTile" ? 5 : Math.max(l.h, 5) }];
            }, []);
        setLayouts({ lg: props.defaultLayout, md: props.defaultLayout, sm: stacked, xs: stacked, xxs: stacked });
        layoutContext.updateConfigState(props?.preferenceKey ? props.preferenceKey : "no-key-defined");
    // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [props?.preferenceKey]);

    const RenderChildren = React.useCallback(() => {
        // eslint-disable-next-line react-hooks/exhaustive-deps
        if (layouts && layouts['lg']) {
            return layouts['lg'].map((c) => (
                <div key={c.i}>
                    <GetComponent {...c} />
                </div>
            ));
        } else {
            return null;
        }
    }, [layouts]);

    async function updateLayout(currentLayout: Layout[], allLayouts: Layouts) {
        //console.log(allLayouts)
    }

    const ResponsiveGridLayoutAny = ResponsiveGridLayout as any

    return (
        <ResponsiveGridLayoutAny
            key={props.preferenceKey}
            style={{
                height: "calc(100% - 60px)",
                width: "100%",
                overflowY: "auto",
                overflowX: "hidden",
                padding: '1px', // Padding around the layout
                backgroundColor: '#f3f4ef',
            }}
            onLayoutChange={updateLayout}
            draggableHandle=".cs-tile-header"
            isDraggable={layoutContext.inEdit}
            isResizable={true}
            layouts={layouts || undefined}
            autoSize={true}
            rowHeight={90}
            breakpoints={BreakPoints}
            cols={{ lg: 12, md: 12, sm: 4, xs: 4, xxs: 4 }}
        >
            {RenderChildren()}
        </ResponsiveGridLayoutAny>
    );
}
