import React from "react";
import { Grid, Paper, Typography, IconButton, Box, Divider, Tooltip } from "@mui/material";
import { FaEdit, FaTrash } from "react-icons/fa";

export interface TileOtherActions<T> {
  getIcon: (item: T) => React.ReactNode;
  onClick: (item: T) => void;
  label: string;
  sx?: object;
  color: 'inherit' | 'default' | 'primary' | 'secondary' | 'error' | 'info' | 'success' | 'warning';
}

interface RibbonProp {
  color: string,
  text: string,
  hoverText?: JSX.Element
}

interface TileProps<T> {
  tileData: T[];
  height: number;
  getTitle: (item: T) => string;
  getBody: (item: T) => JSX.Element;
  getIcon?: (item: T) => React.ReactNode;
  handleEdit?: (item: T) => void;
  handleDelete?: (item: T) => void;
  otherActions?: TileOtherActions<T>[];
  getStatus?: (item: T) => RibbonProp[]; // Update to return an array of statuses
}

const TileGrid = <T extends { id: number | string }>({
  tileData,
  height,
  getTitle,
  getBody,
  getIcon,
  handleEdit,
  handleDelete,
  otherActions,
  getStatus
}: TileProps<T>) => {

  if (!tileData || tileData.length === 0) {
    return <Typography>No tiles available</Typography>;
  }

  return (
    <Box
      sx={{
        height,
        overflowY: "auto",
        padding: 1,
        borderRadius: "12px",
      }}
    >
      <Grid
        container
        spacing={3}
        sx={{ justifyContent: "left", alignItems: "flex-start" }}
      >
        {tileData.map((tile) => (
          <Grid
            item
            xs={12} sm={6} md={4} lg={3}
            key={tile.id}
            sx={{ display: 'flex', justifyContent: 'center' }}
          >
            <Paper
              elevation={5}
              sx={{
                padding: 2, // Increased padding for more space
                width: "100%",
                display: "flex",
                flexDirection: "column",
                alignItems: "center",
                justifyContent: "space-between",
                backgroundColor: "#fff",
                borderRadius: "16px",
                transition: "transform 0.3s ease",
                position: "relative", // Important for ribbon positioning
                "&:hover": { transform: "scale(1.02)", boxShadow: 6 },
              }}
            >
              {/* Ribbons for Sale/Rent */}
              {getStatus && (
                <Box
                  sx={{
                    display: 'flex',
                    overflowX: 'auto', // Enable horizontal scrolling
                    position: 'absolute',
                    top: 10,
                    left: 10,
                    gap: 0.5,
                    maxWidth: "90%",
                    paddingBottom: "5px",
                  }}
                >
                  {getStatus(tile).map((status, index) => (
                    <Box
                      key={index}
                      sx={{
                        backgroundColor: status.color,
                        color: 'white',
                        padding: '5px 10px',
                        zIndex: 1,
                        fontWeight: 'bold',
                        borderTopLeftRadius: '16px',
                        borderBottomRightRadius: '16px',
                        whiteSpace: "nowrap", // Prevent ribbon text from breaking
                      }}
                    >
                      <Tooltip title={status.hoverText || status.text} arrow>
                        <Typography variant="caption">{status.text}</Typography>
                      </Tooltip>
                    </Box>
                  ))}
                </Box>
              )}



              <Box sx={{ textAlign: "center", mb: 1, marginTop: 4 }}> {/* Add marginTop to avoid overlap */}
                {getIcon?.(tile) || <FaEdit size={24} />} {/* Default icon */}
              </Box>

              <Typography
                variant="h6"
                sx={{
                  fontWeight: 600,
                  color: "primary.main",
                  marginBottom: 1,
                  fontSize: { xs: "1rem", sm: "1.25rem", md: "1.5rem" },
                }}
              >
                {getTitle(tile)}
              </Typography>

              <Box sx={{ textAlign: "left", width: "100%" }}>
                {getBody(tile)}
              </Box>

              <Divider sx={{ my: 2, width: "100%" }} />

              <Box sx={{ display: 'flex', justifyContent: 'center', gap: 1 }}>
                {handleEdit && (
                  <IconButton
                    onClick={() => handleEdit?.(tile)}
                    color="primary"
                    sx={{ transition: "color 0.2s" }}
                  >
                    <FaEdit />
                  </IconButton>
                )}
                {handleDelete && (
                  <IconButton
                    onClick={() => handleDelete?.(tile)}
                    color="error"
                    sx={{ transition: "color 0.2s" }}
                  >
                    <FaTrash />
                  </IconButton>
                )}
                {otherActions?.map((action, index) => (
                  <IconButton
                    key={index}
                    onClick={() => action.onClick(tile)}
                    color={action.color}
                    sx={action.sx}
                  >
                    {action.getIcon(tile)}
                  </IconButton>
                ))}
              </Box>
            </Paper>
          </Grid>
        ))}
      </Grid>
    </Box>
  );
};

export default TileGrid;
