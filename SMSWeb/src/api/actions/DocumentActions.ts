import { Payload, PostApi, PostFormApi } from "../AuthWrapper";

export interface FileData {
    fileId: string;
    fileName: string;
    title: string;
    displayName?: string;
    ownerId: string;
    createdAt: string;
    active: boolean;
}

export interface DocumentDownloadResponse {
    fileBase64?: string;
    fileName?: string;
    fileMetaData?: string;
    fileChunkSize?: number
}

export const fetchFiles = async (userId: string): Promise<FileData[]> => {
    const response = await PostApi("document/get/all", Payload({ ownerId: userId }))
    return response.payload;
};

export const uploadFile = async (formData: FormData): Promise<void> => {
    return await PostFormApi("document/create", formData)
};

export const downloadFile = async (fileId: string): Promise<DocumentDownloadResponse> => {
    const response = await PostApi("document/download", Payload({ fileId: fileId }))
    return response.payload;
};

export const deleteFile = async (fileId: string): Promise<void> => {
    const response = await PostApi("document/delete", Payload({ fileId: fileId }))
    return response.payload;
};

export const editFile = async (fileId: string, displayName: string, title: string): Promise<void> => {
    const response = await PostApi("document/edit", Payload({ fileId: fileId, displayName: displayName, title: title }))
    return response.payload;
};

export const shareFile = async (fileId: string, shareWith: { userId: string, access: string }[]): Promise<void> => {
    const response = await PostApi("document/share", Payload({ fileId: fileId, shareWith: shareWith }))
    return response.payload;
};

export const DocumentActions = {
    fetchFiles: fetchFiles,
    uploadFile: uploadFile,
    downloadFile: downloadFile,
    deleteFile: deleteFile,
    editFile: editFile,
    shareFile: shareFile
}
