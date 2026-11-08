import axios, { AxiosInstance } from "axios";
import { getApiBaseUrl, getTenantId, url } from "../config/Global";
import createAuthRefreshInterceptor from 'axios-auth-refresh';

export interface IRequestPayload<A> {
    payload: A,
    active: boolean
}

export const axiosPublic = axios.create({
    baseURL: getApiBaseUrl(),
    headers: {
        "Content-Type": "application/json",
    },
});

export interface IRequestPaginatedFilteredPayload extends IRequestPayload<any> {
    payload: object | null,
    filter: Object,
    limit: number,
    offset: number,
    active: boolean
}

export interface IRequestPaginatedPayload extends IRequestPayload<any> {
    payload: object | null,
    limit: number,
    offset: number,
    active: boolean
}

export function Payload<A>(params: A, active: boolean = true): IRequestPayload<A> {
    return {
        payload: params,
        active
    }
}

export function PaginatedFilterPayload(limit: number, offset: number, filter: object, payload: object = {}, active: boolean = true): IRequestPaginatedFilteredPayload {
    return {
        filter: filter,
        active: active,
        limit: limit,
        offset: offset,
        payload: payload
    }
}

export function PaginatedPayload(limit: number, offset: number, active: boolean = true, payload: object = {}): IRequestPaginatedPayload {
    return {
        payload: payload,
        active, limit, offset
    }
}

export interface IResponsePayload<A> {
    payload?: A,
    start: Date,
    end: Date,
    errorCode?: string,
    errorMessage?: string,
    message?: string
}

export interface IResponsePaginatedPayload<A> {
    payload?: A,
    totalCount: number,
    hasNextPage: boolean,
    start: Date,
    end: Date,
    errorCode?: string,
    errorMessage?: string,
    message?: string
}

const axiosApiInstance: AxiosInstance = axios.create();


axiosApiInstance.interceptors.request.use((request) => {
    request.headers["X-AUTH-TOKEN"] = `${getAccessToken()}`;
    request.headers["TENANT-ID"] = `${getTenantId()}`;
    return request;

});

async function clearSession() {
    localStorage.removeItem("session");
    localStorage.removeItem("token");
    localStorage.removeItem("refreshToken");
    window.location.href = '/login';
}


const refreshAuthLogic = (failedRequest: any): Promise<any> => {
    const refreshToken = getRefreshToken();
    if (refreshToken !== null) {
        return axios.post(url("session/refreshToken"), {
            payload: {
                tenantId: getTenantId(),
                token: refreshToken
            }
        }).then((tokenRefreshResponse) => {
            if (tokenRefreshResponse.status === 200 && tokenRefreshResponse.data && tokenRefreshResponse.data.payload) {
                const newAccessToken = tokenRefreshResponse.data.payload.sessionToken.token;
                const newRefreshToken = tokenRefreshResponse.data.payload.refreshToken.token;

                // Store new tokens
                localStorage.setItem("session", newAccessToken);
                localStorage.setItem('refreshToken', newRefreshToken);

                // Update the failed request's headers with the new token
                failedRequest.response.config.headers["X-AUTH-TOKEN"] = newAccessToken;
                return Promise.resolve();
            } else {
                return Promise.reject(new Error('Token refresh failed'));
            }
        }).catch((error) => {
            clearSession(); // Clear session if refresh fails
            return Promise.reject(error);
        });
    } else {
        clearSession(); // Clear session if refresh token is missing
        return Promise.reject(new Error('No refresh token available'));
    }
};

export async function PostApi<A>(partialUrl: String, params: IRequestPayload<A>): Promise<any> {
    try {
        const response = await axiosApiInstance.post(url(partialUrl), params);
        return response.data;
    } catch (e) {
        if (axios.isAxiosError(e)) {
            return e?.response?.data ? e.response.data : null;
        } else {
            throw e; // Re-throw non-Axios errors for further handling
        }
    }
}

export async function PostFormApi<A>(partialUrl: String, params: A): Promise<any> {
    try {
        const response = await axiosApiInstance.postForm(url(partialUrl), params);
        return response.data;
    } catch (e) {
        if (axios.isAxiosError(e)) {
            return e?.response?.data ? e.response.data : null;
        } else {
            throw e; // Re-throw non-Axios errors for further handling
        }
    }
}

function getAccessToken() {
    return localStorage.getItem('session') || localStorage.getItem('token');
}

function getRefreshToken() {
    return localStorage.getItem('refreshToken');
}


createAuthRefreshInterceptor(axiosApiInstance, refreshAuthLogic);
