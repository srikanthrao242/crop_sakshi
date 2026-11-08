import { DataGrid, GridActionsCellItem, GridColDef, GridRowParams, GridValidRowModel } from '@mui/x-data-grid';
import EditIcon from '@mui/icons-material/Edit';
import DeleteIcon from '@mui/icons-material/DeleteOutlined';
import { useEffect, useState } from 'react';
import Tooltip from '@mui/material/Tooltip';
import { useTheme } from '@mui/material/styles';
import useMediaQuery from '@mui/material/useMediaQuery';

export interface IGridDataProperties<T> {
  data: T[],
  actionButtons: boolean,
  columnDefinitions: GridColDef[],
  pageSizeOptions?: number[],
  initialPageSize?: number,
  limit?: number,
  padding?: number,
  rowIdCol?: string,
  rowCount?: number,
  setLimit?: (n: number) => void,
  setOffset?: (n: number) => void,
  handleEdit?: (v: T) => any,
  handleDelete?: (v: T) => any,
  ToolBar?: () => JSX.Element,
  otherActions?: (v: T) => JSX.Element[]
}

export default function GridDataComponent<T extends GridValidRowModel>(prop: IGridDataProperties<T>) {
  const [data, setData] = useState<T[]>([] as T[]);
  const theme = useTheme();
  const isMobile = useMediaQuery(theme.breakpoints.down('sm'));

  useEffect(() => {
    if (prop.data) {
      setData(prop.data);
    }
  }, [prop.data]);

  const columns: GridColDef[] = prop?.actionButtons ? [
    ...prop.columnDefinitions,
    {
      field: 'actions',
      type: 'actions',
      headerName: 'Actions',
      width: isMobile ? 70 : 100,
      cellClassName: 'actions',
      getActions: (v: GridRowParams<T>) => [...(prop?.otherActions && prop.otherActions(v.row) || []),
      prop?.handleEdit ? <Tooltip title="Edit" arrow>
        <GridActionsCellItem
          icon={<EditIcon />}
          label="Edit"
          onClick={(e) => prop?.handleEdit && prop?.handleEdit(v.row)}
          color="inherit"
        />
      </Tooltip> : null,
      prop?.handleDelete ? (
        <Tooltip title="Delete" arrow>
          <GridActionsCellItem
            icon={<DeleteIcon />}
            label="Delete"
            onClick={(e) => prop?.handleDelete && prop?.handleDelete(v.row)}
            color="inherit"
          />
        </Tooltip>
      ) : null,
      ].filter(Boolean) as React.ReactElement[], // Filter out null values and cast as ReactElement array
    }
  ] : prop?.columnDefinitions;

  return (
    <div style={{ display: 'flex', padding: prop.padding || 10, flexDirection: 'column', height: '100%', width: '100%' }}>
      <DataGrid
        rows={data}
        rowCount={prop.rowCount || 100}
        columns={columns}
        getRowId={v => prop.rowIdCol ? v[prop.rowIdCol] : v["id"]}
        onPaginationModelChange={(p) => {
          const newLimit = p.pageSize;
          const newOffset = p.page * p.pageSize;

          if (prop.setLimit) prop.setLimit(newLimit);
          if (prop.setOffset) prop.setOffset(newOffset);
        }}
        initialState={{
          pagination: {
            paginationModel: {
              pageSize: prop.limit || 5,
            },
          },
        }}
        slots={{
          toolbar: prop?.ToolBar,
        }}
        paginationMode='server'
        pageSizeOptions={prop.pageSizeOptions || [5, 10, 20, 50, 100]}
        disableRowSelectionOnClick
        sx={{
          height: isMobile ? '300px' : '500px',  // Set a fixed height to enable vertical scrolling
          '& .MuiDataGrid-columnHeaders': {
            backgroundColor: theme.palette.primary.main,
            color: theme.palette.primary.contrastText,
            fontSize: isMobile ? '0.8rem' : '1rem',
          },
          '& .MuiDataGrid-row': {
            fontSize: isMobile ? '0.75rem' : '0.875rem',
          },
          '& .MuiDataGrid-cell': {
            padding: isMobile ? '8px' : '16px',
          },
          '& .actions': {
            justifyContent: isMobile ? 'center' : 'flex-start',
          },
          '& .MuiDataGrid-virtualScroller': {
            overflowY: 'auto', // Enable vertical scrolling
          },
        }}
      />
    </div>
  );
}
