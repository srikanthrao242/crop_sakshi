import React, { useEffect, useState } from "react";
import {
    Box,
    Button,
    CircularProgress,
    FormControlLabel,
    Grid,
    IconButton,
    Paper,
    Radio,
    RadioGroup,
    Skeleton,
    Table,
    TableBody,
    TableCell,
    TableContainer,
    TableHead,
    TableRow,
    TextField,
    Typography,
    useMediaQuery,
    useTheme,
} from "@mui/material";
import { Delete, Edit, Share } from "@mui/icons-material";
import { DocumentActions, DocumentDownloadResponse, FileData } from "../../api/actions/DocumentActions";
import { useAuth } from "../../context/AuthContext";
import ShowForPermissionComponent from "../Utils/ShowForPermissionComponent";
import { Codes } from "../Utils/DictionaryCodes";
import WindowPopup from "../Window/WindowPopup";
import MultiSelectDataDropdown from "../DropDown/MultiSelectDropDown";
import { UserActions } from "../../api/actions/UserActions";

interface FileUploadComponentProps {
    onUpload: (formData: FormData) => Promise<void>;
    setUploadPopup: React.Dispatch<React.SetStateAction<boolean>>;
}

const FileUploadComponent: React.FC<FileUploadComponentProps> = ({ onUpload, setUploadPopup }) => {
    const [file, setFile] = useState<File | null>(null);
    const [title, setTitle] = useState("");
    const [displayName, setDisplayName] = useState("");
    const [uploading, setUploading] = useState(false);

    const handleFileChange = (event: React.ChangeEvent<HTMLInputElement>) => {
        if (event.target.files && event.target.files.length > 0) {
            setFile(event.target.files[0]);
        }
    };

    const handleUpload = async () => {
        if (!file || !title || !displayName) {
            alert("Please fill in all fields and select a file to upload.");
            return;
        }

        const formData = new FormData();
        formData.append("fileName", file);
        formData.append("displayName", displayName);
        formData.append("title", title);
        formData.append("active", "true");

        setUploading(true);
        try {
            await onUpload(formData);
            setFile(null);
            setTitle("");
            setDisplayName("");
        } catch (err) {
            console.error("Error uploading file:", err);
        } finally {
            setUploading(false);
        }
        setUploadPopup(false)
    };

    return (
        <Box
            display="flex"
            flexDirection="column"
            gap={2}
            width="100%"
            maxWidth="400px"
            margin="0 auto"
        >
            <Typography variant="h6">Upload File</Typography>

            <TextField
                label="Title"
                value={title}
                onChange={(e) => setTitle(e.target.value)}
                fullWidth
            />
            <TextField
                label="Display Name"
                value={displayName}
                onChange={(e) => setDisplayName(e.target.value)}
                fullWidth
            />

            <input
                type="file"
                id="upload-file"
                style={{ display: "none" }}
                onChange={handleFileChange}
                accept="application/pdf"
            />
            <label htmlFor="upload-file">
                <Button variant="contained" component="span">
                    Choose File
                </Button>
            </label>
            <TextField
                value={file ? file.name : ""}
                placeholder="No file chosen"
                InputProps={{ readOnly: true }}
                fullWidth
            />

            <Button
                variant="contained"
                color="primary"
                onClick={handleUpload}
                disabled={uploading || !file || !title || !displayName}
            >
                {uploading ? <CircularProgress size={24} /> : "Upload"}
            </Button>
        </Box>
    );
};

interface FileShareComponentProp {
    fileId: string;
    setSharePopup: React.Dispatch<React.SetStateAction<boolean>>;
}

const FileShareComponent: React.FC<FileShareComponentProp> = ({ fileId, setSharePopup }) => {

    const [access, setAccess] = useState<string>('read')
    const [users, setUsers] = useState<string[]>([])

    const handleShare = () => {
        DocumentActions.shareFile(fileId, users.map(v => ({ userId: v, access: access }))).then((res) => {
            setSharePopup(false)
        })
    }

    const ShareComponent = () => {
        return <Box
            display="flex"
            flexDirection="column"
            gap={2}
            width="100%"
            maxWidth="400px"
            margin="0 auto"
        >
            <Typography variant="h6">Share File</Typography>

            <MultiSelectDataDropdown
                onChange={(ids) => setUsers(ids.flatMap(v => {
                    return v.userRoleId ? [v.userRoleId] : []
                }))}
                valueIds={users}
                getById={(valueIds: string[]) => UserActions.GetUserListFilter({}, 1000, 0, { ids: valueIds }).then(res => res.payload || [])}
                getByFilter={(obj, limit, offset) => UserActions.GetUserListFilter(obj, 1000, 0, {}).then(res => res.payload || [])}
                label='Users'
                labelColumn="username"
                uniqueId="userRoleId"
                filterKey="username"
            ></MultiSelectDataDropdown>
            <RadioGroup
                aria-labelledby="demo-controlled-radio-buttons-group"
                name="controlled-radio-buttons-group"
                value={access}
                onChange={(e) => setAccess(e.target.value)}
            >
                <FormControlLabel value="read" control={<Radio />} label="Read" />
                <FormControlLabel value="write" control={<Radio />} label="Write" />
            </RadioGroup>
            <Button
                variant="contained"
                color="primary"
                onClick={handleShare}
            >
                {"Share"}
            </Button>
        </Box>
    }

    return <ShareComponent />
}


interface FileEditComponentProps {
    fileId: string;
    _title?: string;
    _displayName?: string;
    setEditPopup: React.Dispatch<React.SetStateAction<boolean>>;
}

const FileEditComponent: React.FC<FileEditComponentProps> = ({ fileId, _title, _displayName, setEditPopup }) => {

    const [title, setTitle] = useState(_title);
    const [displayName, setDisplayName] = useState(_displayName)
    const [uploading, setUploading] = useState(false);

    const handleUpdate = async () => {
        if (!title || !displayName) {
            alert("Please fill in all fields and select a file to upload.");
            return;
        }
        try {
            await DocumentActions.editFile(fileId, displayName, title);
            setTitle("");
            setDisplayName("");
        } catch (err) {
            console.error("Error updating file:", err);
        } finally {
            setUploading(false);
        }
        setEditPopup(false)
    }
    return (
        <Box
            display="flex"
            flexDirection="column"
            gap={2}
            width="100%"
            maxWidth="400px"
            margin="0 auto"
        >
            <Typography variant="h6">Edit File</Typography>

            <TextField
                label="Title"
                value={title}
                onChange={(e) => setTitle(e.target.value)}
                fullWidth
            />
            <TextField
                label="Display Name"
                value={displayName}
                onChange={(e) => setDisplayName(e.target.value)}
                fullWidth
            />

            <Button
                variant="contained"
                color="primary"
                onClick={handleUpdate}
                disabled={uploading || !title || !displayName}
            >
                {uploading ? <CircularProgress size={24} /> : "Update"}
            </Button>
        </Box>
    );
}

const FileManagementComponent: React.FC = () => {
    const [files, setFiles] = useState<FileData[]>([]);
    const [loading, setLoading] = useState(false);
    const [showUploadDialog, setShowUploadDialog] = useState(false);
    const [selectedFile, setSelectedFile] = useState<FileData | null>(null);
    const [openEditDialog, setOpenEditDialog] = useState(false);
    const [openShareDialog, setOpenShareDialog] = useState(false);
    const [activeFilePreview, setActiveFilePreview] = useState<string | null>(null);
    const [activeFilePreviewData, setActiveFilePreviewData] = useState<DocumentDownloadResponse | null>(null);
    const theme = useTheme();
    const isMobile = useMediaQuery(theme.breakpoints.down('sm'));
    const auth = useAuth();

    const fetchUserFiles = async () => {
        setLoading(true);
        try {
            if (auth.authUser?.userRole.id) {
                const data = auth.authUser?.id && await DocumentActions.fetchFiles(auth.authUser?.userRole.id);
                data && setFiles(data);
            }
        } catch (err) {
            console.error("Error fetching files:", err);
        } finally {
            setLoading(false);
        }
    };

    const handleView = async (fileId: string, fileName: string) => {
        try {
            setActiveFilePreview(fileName);
            const fileBlob = await DocumentActions.downloadFile(fileId);
            if (fileBlob.fileBase64) {
                setActiveFilePreviewData(fileBlob);
            } else {
                setActiveFilePreviewData(null);
            }
        } catch (err) {
            console.error("Error downloading file:", err);
            setActiveFilePreviewData(null);
        }
    };

    const handleDelete = async (fileId: string) => {
        try {
            await DocumentActions.deleteFile(fileId);
            fetchUserFiles();
        } catch (err) {
            console.error("Error deleting file:", err);
        }
    };

    useEffect(() => {
        fetchUserFiles();
    }, [auth.authUser?.userRole.id]);

    return (
        <Grid container spacing={4} padding={3}>
            {/* File Management Panel */}
            <Grid item xs={12} md={4}>
                <div>
                    <>
                        <Typography variant="h5" gutterBottom>
                            File Management
                        </Typography>
                        <Button
                            fullWidth
                            variant="contained"
                            color="primary"
                            onClick={() => setShowUploadDialog(true)}
                        >
                            Upload File
                        </Button>
                        <TableContainer component={Paper} style={{ marginTop: 16 }}>
                            {loading ? (
                                Array.from({ length: 5 }).map((_, index) => (
                                    <Skeleton key={index} variant="rectangular" height={50} style={{ marginBottom: 8 }} />
                                ))
                            ) : (
                                <Table>
                                    <TableHead>
                                        <TableRow>
                                            <TableCell>Title</TableCell>
                                            <TableCell align="right">Actions</TableCell>
                                        </TableRow>
                                    </TableHead>
                                    <TableBody>
                                        {files.map((file) => (
                                            <TableRow key={file.fileId}>
                                                <TableCell
                                                    onClick={() => handleView(file.fileId, file.title)}
                                                    style={{ cursor: "pointer", color: "blue" }}
                                                >
                                                    {file.title}
                                                </TableCell>
                                                <TableCell align="right">
                                                    <IconButton
                                                        onClick={() => {
                                                            setSelectedFile(file);
                                                            setOpenShareDialog(true);
                                                        }}
                                                        color="primary"
                                                    >
                                                        <Share />
                                                    </IconButton>
                                                    <ShowForPermissionComponent permissions={[Codes.WM_EDIT_DOCUMENT]}>
                                                        <IconButton
                                                            onClick={() => {
                                                                setSelectedFile(file);
                                                                setOpenEditDialog(true);
                                                            }}
                                                            color="primary"
                                                        >
                                                            <Edit />
                                                        </IconButton>
                                                        <IconButton
                                                            onClick={() => handleDelete(file.fileId)}
                                                            color="error"
                                                        >
                                                            <Delete />
                                                        </IconButton>
                                                    </ShowForPermissionComponent>
                                                </TableCell>
                                            </TableRow>
                                        ))}
                                    </TableBody>
                                </Table>
                            )}
                        </TableContainer>
                    </>
                </div>
            </Grid>

            {/* Preview Panel */}
            <Grid item xs={12} md={8}>
                <Paper style={{ padding: 16, display: "flex", flexDirection: "column", minHeight: isMobile ? '400px' : '100vh' }}>
                    {activeFilePreview ? (
                        <>
                            <Typography variant="h6" gutterBottom>
                                Preview: {activeFilePreview}
                            </Typography>
                            {activeFilePreviewData?.fileBase64 ? (
                                <iframe
                                    src={`data:application/pdf;base64,${activeFilePreviewData.fileBase64}`}
                                    title={activeFilePreview}
                                    width="100%"
                                    height="100%"
                                    style={{ border: "none", flexGrow: 1 }}
                                />
                            ) : (
                                <Typography>No preview available for this file.</Typography>
                            )}
                        </>
                    ) : (
                        <Typography variant="h6" align="center">
                            Select a file to view details
                        </Typography>
                    )}
                </Paper>
            </Grid>

            {/* Upload Dialog */}
            {showUploadDialog && (<ShowForPermissionComponent component={true} permissions={[Codes.WM_CREATE_DOCUMENT]}>
                <WindowPopup width="70%" open={showUploadDialog} setOpen={setShowUploadDialog}>
                    <FileUploadComponent
                        onUpload={async (formData) => {
                            await DocumentActions.uploadFile(formData);
                            fetchUserFiles();
                        }}
                        setUploadPopup={setShowUploadDialog}
                    />
                </WindowPopup></ShowForPermissionComponent>
            )}

            {openShareDialog && selectedFile?.fileId && (<ShowForPermissionComponent component={true} permissions={[Codes.WM_EDIT_DOCUMENT]}>
                <WindowPopup width="70%" open={openShareDialog} setOpen={setOpenShareDialog}>
                    <FileShareComponent fileId={selectedFile.fileId} setSharePopup={setOpenShareDialog} />
                </WindowPopup></ShowForPermissionComponent>
            )}

            {/* Edit Dialog */}
            {openEditDialog && selectedFile?.fileId && (<ShowForPermissionComponent component={true} permissions={[Codes.WM_EDIT_DOCUMENT]}>
                <WindowPopup width="70%" open={openEditDialog} setOpen={setOpenEditDialog}>
                    <FileEditComponent
                        _title={selectedFile.title}
                        _displayName={selectedFile.displayName}
                        fileId={selectedFile.fileId}
                        setEditPopup={setOpenEditDialog}
                    />
                </WindowPopup></ShowForPermissionComponent>
            )}
        </Grid>
    );
};

export default FileManagementComponent;
