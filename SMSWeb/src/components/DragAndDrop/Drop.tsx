import { PropsWithChildren } from "react";
import { Droppable, DroppableProps } from "react-beautiful-dnd";
import { DropProp } from "./Index";

import { useEffect, useState } from "react";

export const StrictModeDroppable = ({ children, ...props }: DroppableProps) => {
  const [enabled, setEnabled] = useState(false);
  useEffect(() => {
    const animation = requestAnimationFrame(() => setEnabled(true));
    return () => {
      cancelAnimationFrame(animation);
      setEnabled(false);
    };
  }, []);
  if (!enabled) {
    return null;
  }
  const DroppableAny = Droppable as any
  return <DroppableAny {...props}>{children}</DroppableAny>;
};

export const Drop = (props: PropsWithChildren<DropProp>) => {
  return (
    <StrictModeDroppable droppableId={props.id}>
      {(provided, snapshot) => {
        return (<>
          <div
            ref={provided.innerRef}
            className={
              snapshot.isDraggingOver ? "droppable dropping" : "droppable"
            }
            {...provided.droppableProps}
            {...props}
          ><>
            {props.children}
            {provided.placeholder}
            </>
          </div>
        </>);
      }}
    </StrictModeDroppable>
  );
};
