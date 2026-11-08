import React from 'react';
import './KeyValuePair.css'; // Importing the CSS file
import { Card, CardContent, Grid, List, ListItem, ListItemText, Paper, Table, TableBody, TableCell, TableContainer, TableHead, TableRow, Typography } from '@mui/material';

export interface IKeyValuePairPro {
    keyName: string;
    value: string;
}

export const KeyValuePair: React.FC<IKeyValuePairPro> = ({ keyName, value }) => {
    return (
        <div className="key-value-pair">
            <span className="key-name">{keyName}:</span>
            <span className="value">{value}</span>
        </div>
    );
};

export interface IKeyValuePairsPro {
    data: IKeyValuePairPro[];
    maxHeight: string
}

export const convertToKeyValuePairsPro = (data: Record<string, any>[]): IKeyValuePairPro[] => {
    return data.flatMap(item =>
        Object.entries(item).map(([key, value]) => ({
            keyName: key, // Use dynamic key
            value: String(value), // Convert value to string if necessary
        }))
    );
};

export const KeyValuePairsAsTable: React.FC<IKeyValuePairsPro> = ({ data, maxHeight }) => {
    return (
        <TableContainer component={Paper} style={{ maxHeight }}>
            <Table stickyHeader>
                <TableHead>
                    <TableRow>
                        <TableCell><strong>Key</strong></TableCell>
                        <TableCell><strong>Value</strong></TableCell>
                    </TableRow>
                </TableHead>
                <TableBody>
                    {data.map((v, index) => (
                        <TableRow key={index}>
                            <TableCell>{v.keyName}</TableCell>
                            <TableCell>{v.value}</TableCell>
                        </TableRow>
                    ))}
                </TableBody>
            </Table>
        </TableContainer>
    );
};

export const KeyValuePairsAsList: React.FC<IKeyValuePairsPro> = ({ data, maxHeight }) => {
    return (
        <div className="scrollable-container" style={{ maxHeight }}>
            <List>
                {data.map((v, index) => (
                    <ListItem key={index}>
                        <ListItemText primary={v.keyName} secondary={v.value} />
                    </ListItem>
                ))}
            </List>
        </div>
    );
};

export const KeyValuePairs: React.FC<IKeyValuePairsPro> = ({ data, maxHeight }) => {
    return (
        <div className="scrollable-container" style={{ maxHeight }}>
            {data.map((v, index) => (
                <Card key={index} variant="outlined" style={{ marginBottom: '8px' }}>
                    <CardContent>
                        <Typography variant="body1" component="span" style={{ fontWeight: 'bold' }}>
                            {v.keyName}:
                        </Typography>
                        <Typography variant="body2" component="span" style={{ marginLeft: '8px' }}>
                            {v.value}
                        </Typography>
                    </CardContent>
                </Card>
            ))}
        </div>
    );
};

export const KeyValuePairsGrid: React.FC<IKeyValuePairsPro> = ({ data, maxHeight }) => {
    return (
        <div className="scrollable-container" style={{ maxHeight }}>
            <Grid container spacing={2}>
                {data.map((v, index) => (
                    <Grid item xs={12} sm={6} md={4} key={index}>
                        <div className="key-value-pair">
                            <span className="key-name">{v.keyName}:</span>
                            <span className="value">{v.value}</span>
                        </div>
                    </Grid>
                ))}
            </Grid>
        </div>
    );
};

export default KeyValuePairs;

