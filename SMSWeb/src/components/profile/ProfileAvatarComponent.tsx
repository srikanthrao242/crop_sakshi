import React, { useState } from 'react';
import { IconButton, ImageList, ImageListItem, ImageListItemBar } from '@mui/material';
import EditIcon from '@mui/icons-material/Edit';
import { useAuth } from '../../context/AuthContext';
import { UserActions } from '../../api/actions/UserActions';

function srcset(image: string) {
    return {
        src: `${image}`,
        srcSet: `${image}`,
    };
}

const ProfileAvatarComponent: React.FC = () => {
    const authContext = useAuth();
    const [image, setImage] = useState(authContext.profileImg || '');

    const handleFileChange = (event: React.ChangeEvent<HTMLInputElement>) => {
        const file = event.target.files?.[0];
        if (file) {
            const reader = new FileReader();
            reader.onloadend = () => {
                const result = reader.result as string;
                if (authContext.authUser?.userRole) {
                    UserActions.UpdatePersonImage({ personId: authContext.authUser?.userRole.personId, img: result }).then((r) => {
                        if (r.payload && r.payload.img) {
                            setImage(r.payload.img);
                            authContext.setProfileImg(r.payload.img);
                        }
                    });
                }
            };
            reader.readAsDataURL(file);
        }
    };

    return (
        <>
            <ImageList
                sx={{
                    width: '100%',
                    height: '100%',
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                }}
            >
                <ImageListItem
                    key={image}
                    sx={{
                        width: '200px',  // Adjust the width as needed
                        height: '200px', // Adjust the height as needed
                        display: 'flex',
                        alignItems: 'center',
                        justifyContent: 'center',
                        position: 'relative',
                        overflow: 'hidden', // Ensures the image doesn't overflow
                        borderRadius: '50%', // Optional: to make it circular
                    }}
                >
                    <img
                        {...srcset(image)}
                        alt={`${authContext.loggedInUser?.firstName || ' '} ${authContext.loggedInUser?.middleName || ' '} ${authContext.loggedInUser?.lastName || ' '}`}
                        loading="lazy"
                        style={{
                            width: '100%',
                            height: '100%',
                            objectFit: 'cover',
                        }}
                    />
                    <ImageListItemBar
                        title={`${authContext.loggedInUser?.firstName || ' '} ${authContext.loggedInUser?.middleName || ' '} ${authContext.loggedInUser?.lastName || ' '}`}
                        subtitle={<>
                            <input
                                accept="image/*"
                                style={{ display: 'none' }}
                                id="raised-button-file"
                                type="file"
                                onChange={handleFileChange}
                            />
                            <label htmlFor="raised-button-file">
                                <IconButton
                                    sx={{
                                        color: 'rgba(255, 255, 255, 0.54)',
                                        backgroundColor: 'rgba(0, 0, 0, 0.5)', // Ensures visibility
                                        '&:hover': {
                                            backgroundColor: 'rgba(0, 0, 0, 0.7)', // Darker on hover
                                        },
                                    }}
                                    aria-label={`edit image for ${authContext.loggedInUser?.firstName || ' '} ${authContext.loggedInUser?.middleName || ' '} ${authContext.loggedInUser?.lastName || ' '}`}
                                    component="span"
                                >
                                    <EditIcon />
                                </IconButton>
                            </label>
                        </>}
                        actionIcon={
                            <></>
                        }
                        actionPosition="left"
                        sx={{
                            position: 'absolute',
                            bottom: 0,
                            left: 0,
                            width: '100%',
                            height: "25%",
                            color: 'white',
                            background: 'rgba(0, 0, 0, 0.5)',
                        }}
                    />
                </ImageListItem>
            </ImageList>
        </>
    );
};

export default ProfileAvatarComponent;
