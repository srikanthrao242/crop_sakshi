import { useHouse } from "../../context/HouseContext";
import { Grid } from "@mui/material";
import { AddParkings } from "./AddHouseForm";

export default function ParkingListPage() {
    const houseContext = useHouse();

    return (
        <Grid container spacing={3} padding={3}>
            <Grid item xs={12} sm={12}>
                <AddParkings initialData={houseContext.editHouseContext} setAddPopup={() => null} isAdmin={false} />
            </Grid>
        </Grid>
    );
}