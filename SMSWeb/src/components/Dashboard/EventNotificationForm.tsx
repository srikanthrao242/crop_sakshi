import React, { useEffect, useState } from "react";
import { FormProvider, useForm, useFieldArray } from "react-hook-form";
import { Grid, Button, Divider, Pagination } from "@mui/material";
import GridForm, { GridInnerItemProp, GridTitleProp } from "../Form/GridForm";
import { NotificationsActions } from "../../api/actions/NotificationsActions";

export interface EventNotificationData {
    id?: string;
    referenceId: string;
    active: boolean;
    displayMessage: string;
    reason: string;
    dueDate: string;
    inactiveDate: string;
    image: string;
    userRoleId: string;
}

export interface EventNotificationProp {
    initialData?: EventNotificationData[];
    meetingId: string;
}

const ITEMS_PER_PAGE = 5;

const EventNotificationForm: React.FC<EventNotificationProp> = ({ initialData = [], meetingId }) => {
    const methods = useForm<{ notifications: EventNotificationData[] }>({
        defaultValues: { notifications: initialData },
    });
    const { fields, append, remove } = useFieldArray({
        control: methods.control,
        name: "notifications",
    });

    const [currentPage, setCurrentPage] = useState(1);
    const [totalPages, setTotalPages] = useState(1);
    const [imagesStack, setImagesStack] = useState({} as any);

    const fetchData = (page: number) => {
        NotificationsActions.GetAllEventNotifications(
            ITEMS_PER_PAGE,
            (page - 1) * ITEMS_PER_PAGE,
            { referenceId: meetingId, withImage: false }
        )
            .then((response) => {
                if (response.payload) {
                    methods.reset({ notifications: response.payload });
                    setTotalPages(Math.ceil(response.totalCount / ITEMS_PER_PAGE));
                }
            })
            .catch((error) => console.error("Error fetching notifications:", error));
    };

    // Fetch initial notifications when meetingId or page changes
    useEffect(() => {
        fetchData(currentPage);
    }, [meetingId, currentPage]);

    // Handle create new notification
    const addNotification = () => {
        const newNotification = {
            referenceId: meetingId,
            active: false,
            displayMessage: "",
            reason: "",
            dueDate: "",
            inactiveDate: "",
            image: "",
            userRoleId: "",
        };
        append(newNotification); // Add to form state
    };

    // Handle update notification
    const handleUpdate = (index: number) => {
        const updatedNotification = methods.getValues(`notifications.${index}`);
        const payload = {
            ...updatedNotification,
            image: imagesStack[index],
            dueDate: updatedNotification.dueDate.replaceAll("Z", ""),
            inactiveDate: updatedNotification.inactiveDate.replaceAll("Z", ""),
        };

        if (updatedNotification.id) {
            NotificationsActions.UpdateEventNotifications(payload)
                .then(() => fetchData(currentPage))
                .catch((error) => console.error("Error updating notification:", error));
        } else {
            NotificationsActions.AddEventNotifications(payload)
                .then(() => fetchData(currentPage))
                .catch((error) => console.error("Error adding notification:", error));
        }
    };

    // Handle remove notification
    const handleRemove = (index: number) => {
        const notification = fields[index];
        if (notification.id) {
            NotificationsActions.RemoveEventNotifications({ id: notification.id })
                .then(() => fetchData(currentPage))
                .catch((error) => console.error("Error removing notification:", error));
        } else {
            remove(index); // Remove unsaved notification from the form
        }
    };

    const handlePageChange = (_: React.ChangeEvent<unknown>, page: number) => {
        setCurrentPage(page);
    };

    const gridTitle: GridTitleProp = {
        title: "",
        xs: 12,
        sm: 12,
        variant: "h6",
    };

    const gridInnerItem: GridInnerItemProp = {
        xs: 12,
        spacing: 2,
    };

    return (<Grid container padding={2}>
        <FormProvider {...methods}>
            <form onSubmit={methods.handleSubmit((data) => console.log("Submitted notifications:", data.notifications))}>
                {fields.map((item, index) => (
                    <Grid container key={item.id} spacing={2}>
                        <GridForm
                            items={[[
                                {
                                    label: 'Display Message',
                                    name: `notifications[${index}].displayMessage`,
                                    isRequired: true,
                                    registerName: `notifications[${index}].displayMessage` as const,
                                    gridItem: { xs: 12, sm: 10 },
                                },
                                {
                                    label: 'Active',
                                    name: `notifications[${index}].active`,
                                    isRequired: true,
                                    type: 'checkbox',
                                    registerName: `notifications[${index}].active` as const,
                                    gridItem: { xs: 12, sm: 2 },
                                },
                                {
                                    label: 'Reason',
                                    name: `notifications[${index}].reason`,
                                    isRequired: true,
                                    registerName: `notifications[${index}].reason` as const,
                                    type: 'text',
                                    gridItem: { xs: 12, sm: 12 },
                                },
                                {
                                    label: '',
                                    name: `notifications[${index}].image`,
                                    isRequired: false,
                                    registerName: `notifications[${index}].image` as const,
                                    type: 'file',
                                    onFileChange: (image => image && setImagesStack({ ...imagesStack, [index]: image })),
                                    gridItem: { xs: 12, sm: 12 },
                                },
                                {
                                    label: 'Due Date & Time',
                                    name: `notifications[${index}].dueDate`,
                                    isRequired: true,
                                    type: 'datetime-local',
                                    registerName: `notifications[${index}].dueDate` as const,
                                    gridItem: { xs: 12, sm: 6 },
                                },
                                {
                                    label: 'Inactive Date & Time',
                                    name: `notifications[${index}].inactiveDate`,
                                    isRequired: true,
                                    type: 'datetime-local',
                                    registerName: `notifications[${index}].inactiveDate` as const,
                                    gridItem: { xs: 12, sm: 6 },
                                }
                            ]]}
                            xs={12}
                            spacing={2}
                            title={gridTitle}
                            innerItem={gridInnerItem}
                        />
                        <Grid item xs={6} container justifyContent="flex-end">
                            <Button
                                variant="contained"
                                color="primary"
                                onClick={() => handleUpdate(index)}
                            >
                                Update
                            </Button>
                        </Grid>
                        <Grid item xs={6} container justifyContent="flex-end">
                            <Button
                                variant="contained"
                                color="secondary"
                                onClick={() => handleRemove(index)}
                            >
                                Remove
                            </Button>
                        </Grid>
                        <Grid item xs={12}><Divider /></Grid>
                    </Grid>
                ))}

                <Grid container>
                    <Grid item sm={9}>
                        <Pagination
                            count={totalPages}
                            page={currentPage}
                            onChange={handlePageChange}
                            color="primary"
                        />
                    </Grid>
                    <Grid item sm={3}>
                        <Button
                            variant="contained"
                            color="primary"
                            onClick={addNotification}
                            sx={{ mt: 3, mb: 2 }}
                        >
                            Add
                        </Button>
                    </Grid>
                </Grid>
            </form>
        </FormProvider>
    </Grid>);
};

export default EventNotificationForm;
