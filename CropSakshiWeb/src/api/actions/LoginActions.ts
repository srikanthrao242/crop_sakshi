import { IRequestPayload, IResponsePayload, PostApi } from "../AuthWrapper";
import axios from "axios";
import { getTenantId, url } from "../../config/Global";
import { IDictionary, IUserRole } from "../Schema";
import { IPermission, ISMSSession, ISociety, IUserPermissionInfo } from "../Payload";

export interface LoginPayload {
    username: string,
    password: string,
    mfaToken?: string
}

export interface ILoginPayload extends IRequestPayload<LoginPayload> {
    payload: LoginPayload
}


export interface IResetPassword {
    token: string,
    username: string,
    password: string,
    renterPassword: string
}

export interface IResetPasswordPayload extends IRequestPayload<IResetPassword> {
    payload: IResetPassword
}

export interface IResetPasswordResponse extends IResponsePayload<boolean> {
    payload: boolean
}


export interface IGeneratePasswordToken {
    username: string
}

export interface IGeneratePasswordTokenPayload extends IRequestPayload<IGeneratePasswordToken> {
    payload: IGeneratePasswordToken
}

export interface IGeneratePasswordTokenResponse extends IResponsePayload<boolean> {
    payload: boolean
}

export interface SessionValidationPayload {
    token: string
}

export interface ISessionValidationPayload extends IRequestPayload<SessionValidationPayload> {
    payload: SessionValidationPayload
}

export interface ILoginResponse extends IResponsePayload<IUserPermissionInfo> {
    payload: IUserPermissionInfo
}

export async function GeneratePasswordToken(payload: IGeneratePasswordTokenPayload): Promise<IGeneratePasswordTokenResponse | void> {
    let response = await PostApi("reset/token/send", payload)

    if (response.payload.status === 500) {
        console.log("Internal server error")
        return;
    } else {
        return response
    }

}

export async function ResetPassword(payload: IResetPasswordPayload): Promise<IResetPasswordResponse | void> {
    let response = await PostApi("user/password/change", payload)

    if (response.status === 500) {
        console.log("Internal server error")
        return;
    } else {
        return response;
    }

}

export async function Login(payload: ILoginPayload): Promise<ILoginResponse | void> {
    // We need to create a new instance of axios to by-pass the interceptors for authentication.
    const a = axios.create();
    let config = {
        headers: { "TENANT-ID": getTenantId(), DEV: true }
    }
    let response = await a.post<ILoginResponse>(url("session/login"), payload, config)
    if (response && response.data && response.data.payload) {
        localStorage.setItem('session', response.data.payload.sessionToken.token)
        localStorage.setItem('refreshToken', response.data.payload.refreshToken.token)
    }
    // console.log(decodeToken(token))

    return response.data
    // .catch((reason: AxiosError) => {
    //     if (reason.response?.status === 400) {
    //         // Handle 400
    //     } else {
    //         // Handle else
    //     }
    //     console.error(reason)
    // })
}

export async function ValidateSession(payload: ISessionValidationPayload): Promise<ILoginResponse | void> {
    const response = await PostApi("session/validate", payload);
    return response;
}

export const LoginActions =
{
    Login: Login,
    ValidateSession: ValidateSession,
    GeneratePasswordToken: GeneratePasswordToken,
    ResetPassword: ResetPassword
}
