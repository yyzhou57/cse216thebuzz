import { useState, useEffect } from 'react';
import './UserInfo.css';

export interface UserProfile {
  userId: number;
  name: string;
  email: string;
  gender_identity?: string;
  sexual_orientation?: string;
  note?: string;
}

interface ProfilePageProps {
  currentUser: UserProfile | null;
  setShowProfilePage: (show: boolean) => void;
  setCurrentUser: (user: UserProfile | null) => void;
}

function ProfilePage({ currentUser, setShowProfilePage, setCurrentUser }: ProfilePageProps) {
  const [profile, setProfile] = useState<UserProfile>({
    userId: currentUser?.userId || 0,
    name: currentUser?.name || '',
    email: currentUser?.email || '',
    gender_identity: currentUser?.gender_identity || '',
    sexual_orientation: currentUser?.sexual_orientation || '',
    note: currentUser?.note || '',
  });

  const [isSubmitting, setIsSubmitting] = useState(false);
  const [hasChanges, setHasChanges] = useState(false);

  // Update profile if currentUser changes
  useEffect(() => {
    if (currentUser) {
      setProfile({
        userId: currentUser.userId || 0,
        name: currentUser.name || '',
        email: currentUser.email || '',
        gender_identity: currentUser.gender_identity || '',
        sexual_orientation: currentUser.sexual_orientation || '',
        note: currentUser.note || '',
      });
      setHasChanges(false);
    }
  }, [currentUser]);

  const handleChange = (e: React.ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => {
    const { name, value } = e.target;
    setProfile(prev => ({
      ...prev,
      [name]: value,
    }));
    setHasChanges(true);
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setIsSubmitting(true);
    
    try {
      // Convert snake_case frontend properties to camelCase for backend
      const backendProfile = {
        name: profile.name,
        genderIdentity: profile.gender_identity,
        sexualOrientation: profile.sexual_orientation,
        note: profile.note
      };

      console.log('Submitting profile update:', backendProfile);
      
      // Include auth token if available
      const storedToken = localStorage.getItem('authToken');
      const headers: HeadersInit = { 'Content-Type': 'application/json' };
      
      if (storedToken) {
        headers['Authorization'] = `Bearer ${storedToken}`;
        console.log('Using stored auth token for profile update');
      }
      
      const response = await fetch(`/profile/${profile.userId}`, {
        method: 'PUT',
        headers,
        credentials: 'include',
        body: JSON.stringify(backendProfile),
      });

      if (response.ok) {
        setCurrentUser(profile);
        setHasChanges(false);
        alert('Profile updated successfully!');
      } else {
        const errorData = await response.json().catch(() => null);
        const errorText = errorData ? JSON.stringify(errorData) : await response.text();
        console.error('Profile update error:', errorText);
        throw new Error(`Failed to update profile: ${errorText}`);
      }
    } catch (error) {
      console.error('Error updating profile:', error);
      alert('Failed to update profile. Please try again.');
    } finally {
      setIsSubmitting(false);
    }
  };

  const handleReset = () => {
    // Reset form to original values
    if (currentUser) {
      setProfile({
        userId: currentUser.userId || 0,
        name: currentUser.name || '',
        email: currentUser.email || '',
        gender_identity: currentUser.gender_identity || '',
        sexual_orientation: currentUser.sexual_orientation || '',
        note: currentUser.note || '',
      });
      setHasChanges(false);
    }
  };

  const getInitial = (name: string) => {
    return name ? name.charAt(0).toUpperCase() : '?';
  };

  return (
    <div className="user-profile">
      <div className="user-profile__container">
        <div className="user-profile__header">
          <h1 className="user-profile__title">Your Profile</h1>
          <button 
            className="user-profile__back-button"
            onClick={() => setShowProfilePage(false)}
          >
            <span>←</span> Back to Feed
          </button>
        </div>

        <div className="user-profile__card">
          <div className="user-profile__avatar">
            {getInitial(profile.name)}
          </div>

          <form className="user-profile__form" onSubmit={handleSubmit}>
            <div className="form-group">
              <label htmlFor="name">Name</label>
              <input
                type="text"
                id="name"
                name="name"
                value={profile.name}
                onChange={handleChange}
                disabled={isSubmitting}
                required
              />
            </div>

            <div className="form-group">
              <label htmlFor="email">Email</label>
              <input
                type="email"
                id="email"
                name="email"
                value={profile.email}
                disabled
              />
            </div>

            <div className="form-group">
              <label htmlFor="gender_identity">Gender Identity</label>
              <input
                type="text"
                id="gender_identity"
                name="gender_identity"
                value={profile.gender_identity || ''}
                onChange={handleChange}
                disabled={isSubmitting}
                placeholder="Enter your gender identity"
              />
            </div>

            <div className="form-group">
              <label htmlFor="sexual_orientation">Sexual Orientation</label>
              <input
                type="text"
                id="sexual_orientation"
                name="sexual_orientation"
                value={profile.sexual_orientation || ''}
                onChange={handleChange}
                disabled={isSubmitting}
                placeholder="Enter your sexual orientation"
              />
            </div>

            <div className="form-group">
              <label htmlFor="note">Note</label>
              <textarea
                id="note"
                name="note"
                value={profile.note || ''}
                onChange={handleChange}
                disabled={isSubmitting}
                rows={4}
                placeholder="Something about yourself..."
              />
            </div>

            <div className="user-profile__actions">
              <button 
                type="submit" 
                className="user-profile__save-button"
                disabled={isSubmitting || !hasChanges}
              >
                {isSubmitting ? 'Saving...' : 'Update Profile'}
              </button>
              {hasChanges && (
                <button 
                  type="button" 
                  className="user-profile__cancel-button"
                  onClick={handleReset}
                  disabled={isSubmitting}
                >
                  Reset Changes
                </button>
              )}
            </div>
          </form>
        </div>
      </div>
    </div>
  );
}

export default ProfilePage;
