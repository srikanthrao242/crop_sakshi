import { useUser } from "../../context/UserContext";
import { useAuth } from "../../context/AuthContext";
import UserComponent from "../Users/UserComponent";
import React from "react";

interface ProfilePageProps {
}


const ProfilePage: React.FC<ProfilePageProps> = ({ }) => {

    const authContext = useAuth()
    const userContext = useUser()

    React.useEffect(() => {
        userContext.setEditUserContext(authContext.loggedInUser || undefined)
    }, [])



    return <UserComponent />
}

export default ProfilePage