import { DragDropContext as DragAndDrop } from "react-beautiful-dnd";
import { Drag } from "./Drag";
import { Drop } from "./Drop";

interface DropProp {
    id: string
}

interface DragProp {
    id: string,
    index: number;
}

export { DragAndDrop, Drag, Drop };
export type { DropProp };
export type { DragProp };

