import React, { PropsWithChildren, useContext, useEffect, useState } from 'react'
import { ILoginResponse, ISessionValidationPayload, LoginActions } from "../api/actions/LoginActions";
import { useNavigate } from 'react-router';
import { Payload } from '../api/AuthWrapper';
import { AxiosError } from 'axios';
import { IResponseError, UnhandledAPIError } from '../error/ResponseError';
import { useErrorContext } from './ErrorContext';
import { IUserRole, IVUser } from '../api/Schema';
import { IPermission, ISociety } from '../api/Payload';
import { updateTenantId } from '../config/Global';
import { UserActions } from '../api/actions/UserActions';
import { Codes } from '../components/Utils/DictionaryCodes';

interface IUser {
    id: String,
    username: String,
    userRole: IUserRole,
    permissions: IPermission[],
    isAdmin: boolean
}

interface IAuthContext {
    authUser: IUser | null,
    setAuthUser: (user: IUser | null) => void,
    society: ISociety | null,
    setSociety: (user: ISociety | null) => void,
    loggedInUser: IVUser | null,
    setLoggedInUser: (user: IVUser | null) => void,
    profileImg: string | null,
    setProfileImg: (img: string | null) => void,
    isLoggedIn: boolean,
    setIsLoggedIn: (newState: boolean) => void,
    login: (data: ILoginResponse, redirectURL?: string) => void,
    logout: () => void
}

const defaultContext = {
    authUser: null,
    setAuthUser: (user: IUser | null) => null,
    society: null,
    setSociety: (s: ISociety | null) => null,
    loggedInUser: null,
    setLoggedInUser: (user: IVUser | null) => null,
    profileImg: null,
    setProfileImg: (img: string | null) => null,
    isLoggedIn: false,
    setIsLoggedIn: (newState: boolean) => null,
    login: (data: ILoginResponse, redirectURL?: string) => null,
    logout: () => null
}


const AuthContext = React.createContext<IAuthContext>(defaultContext)

export function useAuth() {
    return useContext(AuthContext)
}

export function AuthProvider(props: PropsWithChildren) {
    const [authUser, setAuthUser] = useState<IUser | null>(null)
    const [society, setSociety] = useState<ISociety | null>(null)
    const [loggedInUser, setLoggedInUser] = useState<IVUser | null>(null)
    const [profileImg, setProfileImg] = useState<string | null>(null)
    const [isLoggedIn, setIsLoggedIn] = useState(false)
    const [redirectURL, setRedirectURL] = useState("/dashboard/home")
    const navigate = useNavigate()
    const { handleError } = useErrorContext()

    const refreshAndRedirect = async () => {
        const token = localStorage.getItem("session")
        if (token) {
            const payload: ISessionValidationPayload = Payload({
                token: localStorage.getItem("session") || ""
            })
            let response = await LoginActions.ValidateSession(payload)
                .catch((error: AxiosError) => {
                    let e = error?.response?.data as IResponseError
                    handleError(e)
                    return e
                })
                .catch((e: Error) => {
                    handleError(UnhandledAPIError(e.message))
                })
            if (response) {
                if ("error" in response) {
                    handleError(response as IResponseError)
                } else
                    login(response as ILoginResponse)
            } else {
                handleError(UnhandledAPIError("Server did not respond."))
            }
        }
    }

    useEffect(() => {
        refreshAndRedirect()
    }, [])

    useEffect(() => {
        if (isLoggedIn)
            navigate(redirectURL)
    }, [isLoggedIn])

    const login = async (data: ILoginResponse, redirectURL?: string) => {
        if (data?.payload) {
            let refreshToken = data.payload?.refreshToken.token
            let sessionToken = data.payload?.sessionToken.token
            updateTenantId(data.payload?.tenantId);
            let userRole = data.payload?.userRole;
            localStorage.setItem("session", sessionToken)
            localStorage.setItem("refreshToken", refreshToken)
            setSociety(data.payload.society)
            if (userRole) {
                const admin = data.payload.permissionGroup?.code == Codes.WM_ADMIN
                setAuthUser({ id: userRole.id, username: userRole.username, userRole: userRole, permissions: data.payload.permissionInfo || [], isAdmin: admin })
                UserActions.GetUserListFilter({ id: userRole.id }, 100, 0).then(res => {
                    if (res?.payload && res.payload.length > 0) {
                        setLoggedInUser(res.payload[0]);
                    }
                    UserActions.GetPersonImage({ personId: userRole.personId }).then(res => {
                        if (res?.payload && res.payload.img) {
                            setProfileImg(res.payload.img)
                        }
                    })
                })
            }
            if (redirectURL)
                setRedirectURL(redirectURL)
            setIsLoggedIn(true)
        }
    }
    const logout = () => {
        localStorage.clear()
        setProfileImg("")
        setIsLoggedIn(false)
        updateTenantId("");

    }
    const value = {
        authUser,
        setAuthUser,
        society,
        setSociety,
        loggedInUser,
        setLoggedInUser,
        profileImg,
        setProfileImg,
        isLoggedIn,
        setIsLoggedIn,
        login,
        logout
    }

    return (
        <AuthContext.Provider value={value}>
            {props.children}
        </AuthContext.Provider>
    )
}

