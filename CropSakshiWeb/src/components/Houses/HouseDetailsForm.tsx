import { useHouse } from "../../context/HouseContext";
import { Divider, Chip, Grid, Paper, Box, Button } from "@mui/material";
import HouseFilterForm from "./HouseFilterForm";
import { HouseStatusForm } from "./HouseStatusForm";
import { AddParkings } from "./AddHouseForm";
import { useState } from "react";
import { Codes } from "../Utils/DictionaryCodes";
import ShowForPermissionComponent from "../Utils/ShowForPermissionComponent";
import WindowPopup from "../Window/WindowPopup";
import EventNotificationForm from "../Dashboard/EventNotificationForm";

const HouseDetailsForm: React.FC = () => {
    const houseContext = useHouse();
    const [addPopup, setAddPopup] = useState(false);

    return (
        <Box
            sx={{
                overflowY: "auto", // Enable scrolling
                padding: 2,
            }}
        >
            <Grid container spacing={2}>
                {/* Filter and Status Forms */}
                <Grid item xs={12}>
                    <HouseFilterForm />
                </Grid>
                <Grid item xs={12}>
                    <HouseStatusForm />
                </Grid>

                {/* Display Other Details */}
                {houseContext.editHouseContext?.id && (
                    <>
                        <Grid item xs={12}>
                            <Divider sx={{ marginY: 2 }}>
                                <Chip label="Other Details" color="primary" size="medium" />
                            </Divider>
                        </Grid>
                        <Grid item xs={12}>
                            <Button variant="contained" color="primary" onClick={() => setAddPopup(!addPopup)}>
                                Notifications
                            </Button>
                        </Grid>
                        <Grid item xs={12} sm={12}>
                            <AddParkings initialData={houseContext.editHouseContext} setAddPopup={() => null} isAdmin={false} />
                        </Grid>
                        {addPopup && (<ShowForPermissionComponent component={true} permissions={[Codes.WM_EDIT_OWN_HOUSE]}>
                            <WindowPopup width="70%" open={addPopup} setOpen={setAddPopup}>
                                <EventNotificationForm meetingId={houseContext.editHouseContext?.id} />
                            </WindowPopup>
                        </ShowForPermissionComponent>)}
                    </>
                )}
            </Grid>
        </Box>
    );
};

export default HouseDetailsForm;
