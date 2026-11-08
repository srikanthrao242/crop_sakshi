import { AxiosError } from "axios";

export interface IResponseError {
    message: string,
    code: string,
    error: boolean
}

export const UnhandledAPIError: (message: string) => IResponseError = (message: string) => {
    return {
        message,
        code: "UNK-100",
        error: true
    }
}

export function asResponseError(error: AxiosError) {

    return error?.response?.data as IResponseError || undefined


}