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
        setLayouts({ lg: props.defaultLayout });
        layoutContext.updateConfigState(props?.preferenceKey ? props.preferenceKey : "no-key-defined");
    }, [props?.preferenceKey]);

    const RenderChildren = React.useCallback(() => {
        if (layouts && layouts['lg']) {
            return layouts['lg'].map((c, i) => (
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
                backgroundColor: '#f0f0f0', // Background color for the layout
            }}
            onLayoutChange={updateLayout}
            draggableHandle=".sms-tile-toolbar-container"
            isDraggable={layoutContext.inEdit}
            isResizable={true}
            layouts={layouts || undefined}
            autoSize={true}
            breakpoints={BreakPoints}
            cols={{ lg: 12, md: 12, sm: 4, xs: 4, xxs: 4 }}
        >
            {RenderChildren()}
        </ResponsiveGridLayoutAny>
    );
}
