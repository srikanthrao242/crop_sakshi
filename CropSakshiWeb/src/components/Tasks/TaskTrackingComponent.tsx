import React, { useEffect, useState } from "react";
import { Box, Typography, Button, Card, CardContent, Grid } from "@mui/material";
import { ITaskTracking } from "../../api/Schema";

interface TaskTracking {
  id: string;
  taskAssignmentId: string;
  status: string;
  approvedBy: string;
  startDate: string;
  endDate?: string;
}

const TaskTrackingComponent: React.FC = () => {
  const [trackingTasks, setTrackingTasks] = useState<ITaskTracking[]>([]);

  useEffect(() => {
    /*getAssignedTasks().then((response) => {
      setTrackingTasks(response.data);
    });*/
  }, []);

  const handleUpdateStatus = (taskId: string, status: string) => {
    /*updateTaskStatus(taskId, status).then(() => {
      // Update the UI after the status change
      setTrackingTasks((prev) =>
        prev.map((task) =>
          task.id === taskId ? { ...task, status } : task
        )
      );
    });*/
  };

  return (
    <Box>
      <Typography variant="h4">Task Tracking</Typography>
      <Grid container spacing={2}>
        {trackingTasks.map((task) => (
          <Grid item xs={12} sm={6} key={task.id}>
            <Card>
              <CardContent>
                <Typography variant="h6">Task ID: {task.taskAssignmentId}</Typography>
                <Typography>Status: {task.dictWorkStatusId}</Typography>
                <Typography>Approved By: {task.approvedBy}</Typography>
                <Button
                  variant="contained"
                  onClick={() => handleUpdateStatus(task.id, "Completed")}
                >
                  Mark as Completed
                </Button>
              </CardContent>
            </Card>
          </Grid>
        ))}
      </Grid>
    </Box>
  );
};

export default TaskTrackingComponent;
