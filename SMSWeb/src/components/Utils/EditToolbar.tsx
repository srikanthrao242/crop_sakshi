import { Grid, Paper, InputBase, IconButton, Button } from "@mui/material";
import React from "react";
import SearchIcon from '@mui/icons-material/Search';
import AddIcon from '@mui/icons-material/Add';

interface IEditorTool {
    submitFilter: (v: string) => void;
    handleAdd: () => void;
    buttonText?: string
}

const EditToolbar: React.FC<IEditorTool> = ({ submitFilter, handleAdd, buttonText }) => {
    const textRef = React.useRef<HTMLInputElement>(null);

    return (
        <Grid container spacing={0} alignItems="center">
            <Grid item xs={6} sx={{ paddingBottom: 0 }}>
                <Paper
                    sx={{ display: 'flex', alignItems: 'center' }}
                >
                    <InputBase
                        sx={{ ml: 1, flex: 1 }}
                        inputRef={textRef}
                        placeholder="Search"
                        inputProps={{ 'aria-label': 'search' }}
                    />
                    <IconButton onClick={() => textRef.current ? submitFilter(textRef.current.value) : ""} aria-label="search">
                        <SearchIcon />
                    </IconButton>
                </Paper>
            </Grid>
            <Grid item xs={6} display="flex" justifyContent="flex-end" sx={{ paddingBottom: 0 }}>
                <Button
                    color="primary"
                    onClick={handleAdd}
                    startIcon={<AddIcon />}
                >
                    {buttonText}
                </Button>
            </Grid>
        </Grid>
    );
}