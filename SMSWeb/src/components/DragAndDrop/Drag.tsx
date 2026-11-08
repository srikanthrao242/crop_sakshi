import { PropsWithChildren } from "react";
import { DragProp } from "./Index";
import { Draggable } from "react-beautiful-dnd";

export const Drag = (props: PropsWithChildren<DragProp>) => {

  const DraggableAny = Draggable as any
  return (
    <DraggableAny draggableId={props.id} index={props.index} key={props.id}>
      {(provided, snapshot) => {
        return (
          <div
            ref={provided.innerRef}
            className={snapshot.isDragging ? "draggable dragging" : "draggable"}
            {...provided.draggableProps}
            {...props}
          >
            <div {...provided.dragHandleProps}>
              {props.children}
            </div>
          </div>
        );
      }}
    </DraggableAny>
  );
};
