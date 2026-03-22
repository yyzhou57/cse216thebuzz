import React from 'react';
import './UserProfileCard.css'; // Optional, for styling

// Match the backend property names to the frontend interface
export interface UserProfile {
    name: string;
    email: string;
    genderIdentity?: string;
    sexualOrientation?: string;
    note?: string;
}

interface UserProfileCardProps {
    userProfile: UserProfile;
    onClose: () => void;
}

export const fetchUserProfile = async (userId: number) => {
    try {
        console.log(`Fetching user profile for ID: ${userId}`);
        const response = await fetch(`/profile/${userId}`, {
            method: 'GET',
            headers: {
                'Accept': 'application/json',
            },
            credentials: 'include'
        });

        if (!response.ok) {
            const errorText = await response.text();
            console.error(`Error fetching profile: ${response.status} - ${errorText}`);
            throw new Error(`Error fetching profile: ${response.status} - ${errorText}`);
        }

        const userProfileData = await response.json();
        console.log('Fetched user profile data:', userProfileData);
        
        // Return the user profile directly from the backend
        return userProfileData;
    } catch (error) {
        console.error("Failed to fetch user profile:", error);
        throw error;
    }
};

const UserProfileCard: React.FC<UserProfileCardProps> = ({ userProfile, onClose }) => {
    // Debug data received by the component
    console.log('UserProfileCard rendering with data:', userProfile);
    
    return (
        <div className="user-profile-card">
            <h3>{userProfile.name}'s Profile</h3>
            <p><strong>Email:</strong> {userProfile.email}</p>
            
            {/* Only show these fields if they exist */}
            {userProfile.genderIdentity && (
                <p><strong>Gender Identity:</strong> {userProfile.genderIdentity}</p>
            )}
            
            {userProfile.sexualOrientation && (
                <p><strong>Sexual Orientation:</strong> {userProfile.sexualOrientation}</p>
            )}
            
            {userProfile.note && (
                <p><strong>Note:</strong> {userProfile.note}</p>
            )}
            
            {/* Show placeholders if fields are hidden */}
            {!userProfile.genderIdentity && !userProfile.sexualOrientation && !userProfile.note && (
                <p>This user has chosen not to share additional profile information.</p>
            )}
            
            <button onClick={onClose} className="close-profile">
                Close
            </button>
        </div>
    );
};

export default UserProfileCard;
