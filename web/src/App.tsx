import './App.css';
import { useState, useEffect } from 'react';
import Header from './components/Header';
import PostInput from './components/PostInput';
import PostList from './components/PostList';
import { PostType } from './components/Post';
import './components/UserInfo.css';
import { UserProfile } from './components/UserInfo';
import ProfilePage from './components/UserInfo';

function App() {
  const [posts, setPosts] = useState<PostType[]>([]);
  const [deletingIds, setDeletingIds] = useState<number[]>([]);
  const [content, setContent] = useState('');
  const [currentUserId, setCurrentUserId] = useState<number | null>(null);
  const [showProfilePage, setShowProfilePage] = useState(false);
  const [currentUser, setCurrentUser] = useState<UserProfile | null>(null);

  //OLD STUFF STARTS HERE!!! DO NOT CHANGE THE CODE WRITTEN BELOW!!!
  const fetchPosts = async () => {
    console.log('Fetching posts...');
    try {
      // Check if we have a stored token
      const storedToken = localStorage.getItem('authToken');
      const headers: HeadersInit = { 'Content-Type': 'application/json' };
      
      if (storedToken) {
        headers['Authorization'] = `Bearer ${storedToken}`;
      }
      
      const response = await fetch('/posts', {
        method: 'GET',
        headers,
        credentials: 'include'
      });

      if (!response.ok) {
        if (response.status === 401) {
          // Redirect to login if unauthorized
          window.location.href = '/login/google';
          return;
        }
        throw new Error(`Error: Failed to fetch posts (${response.status})`);
      }

      const contentType = response.headers.get('content-type');
      if (contentType && contentType.includes('application/json')) {
        const data = await response.json();
        console.log('Fetched posts:', data);
        setPosts(data.map((post: any) => {
          if (!post) {
            console.warn('Empty post data');
            return null;
          }

          const postId = post.mId || post.ID;
          if (!postId) {
            console.warn('Invalid post data - missing ID:', post);
            return null;
          }

          return {
            ID: postId,
            PostContent: post.mContent || post.PostContent || '',
            userId: post.mUserId,
            numLikes: typeof post.mNumLikes === 'number' ? post.mNumLikes : 0,
            numDislikes: typeof post.mNumDislikes === 'number' ? post.mNumDislikes : 0,
            isLiking: false,
            isDisliking: false,
            isDeleting: false,
            liked: post.mUserLiked || post.liked || false,
            disliked: post.mUserDisliked || post.disliked || false,
            authorName: post.mAuthorName || post.authorName || 'Anonymous',
            comments: post.mComments
              ? Array.isArray(post.mComments)
                ? post.mComments.map((comment: any) => ({
                  id: comment.mId || comment.id,
                  content: comment.mContent || comment.content,
                  authorName: comment.mAuthorName || comment.authorName,
                  userId: comment.mUserId || comment.userId,
                }))
                : []
              : [],
          };
        })
          .filter(Boolean));
      } else {
        throw new Error('Invalid response format from server');
      }
    } catch (error: any) {
      console.warn('Fetch posts error:', error);
    }
  };

  useEffect(() => {
    // Check for token in URL (from OAuth redirect)
    const params = new URLSearchParams(window.location.search);
    const token = params.get('token');
    const userId = params.get('userId');
    
    if (token && userId) {
      console.log('Found auth token in URL, setting up session');
      // Store the token in localStorage
      localStorage.setItem('authToken', token);
      localStorage.setItem('userId', userId);
      
      // Clean up the URL
      window.history.replaceState({}, document.title, window.location.pathname);
      
      // Set the current user ID from the token
      setCurrentUserId(parseInt(userId));
      
      // Fetch posts with the new token
      fetchPosts();
      return;
    }
    
    // Fetch current user ID when component mounts
    const fetchCurrentUser = async () => {
      try {
        // Check if we have a stored token
        const storedToken = localStorage.getItem('authToken');
        const headers: HeadersInit = { 'Content-Type': 'application/json' };
        
        if (storedToken) {
          headers['Authorization'] = `Bearer ${storedToken}`;
        }
        
        const response = await fetch('/user/current', {
          credentials: 'include',
          headers
        });

        if (response.ok) {
          const data = await response.json();
          setCurrentUserId(data.user_id);
        } else if (response.status === 401) {
          // Redirect to login if unauthorized and no token in URL
          window.location.href = '/login/google';
        }
      } catch (error) {
        console.error('Error fetching current user:', error);
      }
    };

    fetchCurrentUser();
    fetchPosts();
  }, []);

  const handleSubmit = async (content: string) => {
    console.log('Submitting post:', content);
    try {
      // Check if we have a stored token
      const storedToken = localStorage.getItem('authToken');
      const headers: HeadersInit = { 'Content-Type': 'application/json' };
      
      if (storedToken) {
        headers['Authorization'] = `Bearer ${storedToken}`;
      }
      
      const response = await fetch("/posts", {
        method: 'POST',
        headers,
        credentials: 'include',
        body: JSON.stringify({ PostContent: content })
      });

      if (!response.ok) {
        if (response.status === 401) {
          window.location.href = '/login/google';
          return;
        }
        const errorText = await response.text();
        console.error(`Post submission error: ${response.status} - ${errorText}`);
        throw new Error(`Failed to create post: ${errorText}`);
      }

      const result = await response.text();
      console.log('Post submission result:', result);
      setContent('');
      console.log('Fetching posts after submission...');
      fetchPosts();
    } catch (error: any) {
      console.error('Submit post error:', error);
      // You might want to show this error to the user in a more user-friendly way
    }
  };

  const handleDeletePost = async (postId: number) => {
    setDeletingIds((prev) => [...prev, postId]);

    try {
      // Check if we have a stored token
      const storedToken = localStorage.getItem('authToken');
      const headers: HeadersInit = {};
      
      if (storedToken) {
        headers['Authorization'] = `Bearer ${storedToken}`;
      }
      
      const response = await fetch(`/posts/${postId}`, {
        method: 'DELETE',
        headers,
        credentials: 'include'
      });

      if (!response.ok) {
        if (response.status === 401) {
          window.location.href = '/login/google';
          return;
        }
        if (response.status === 404) {
          console.warn(`Post ${postId} not found, removing from UI`);
          // Remove the post from the UI even if it's not found on the server
          setPosts((prev) => prev.filter((post) => post.ID !== postId));
          return;
        }
        throw new Error(`Error: Failed to delete post (${response.status})`);
      }

      // Don't try to parse response as JSON since server returns plain text
      await response.text();
      setPosts((prev) => prev.filter((post) => post.ID !== postId));
    } catch (error: any) {
      console.warn('Delete post error:', error);
    } finally {
      setDeletingIds((prev) => prev.filter((id) => id !== postId));
    }
  };

  const handleLikePost = async (postId: number) => {
    if (!postId) {
      console.error('Invalid post ID for like action:', postId);
      return;
    }
    console.log(`Attempting to like post ${postId}`);
    try {
      // Optimistically update the UI
      setPosts(prevPosts =>
        prevPosts.map(post =>
          post.ID === postId
            ? {
              ...post,
              isLiking: true,
              liked: !post.liked,
              numLikes: post.liked ? Math.max(0, post.numLikes - 1) : post.numLikes + 1
            }
            : post
        )
      );

      // Check if we have a stored token
      const storedToken = localStorage.getItem('authToken');
      const headers: HeadersInit = {};
      
      if (storedToken) {
        headers['Authorization'] = `Bearer ${storedToken}`;
      }
      
      const response = await fetch(`/posts/${postId}/like`, {
        method: 'POST',
        headers,
        credentials: 'include'
      });

      if (!response.ok) {
        if (response.status === 401) {
          window.location.href = '/login/google';
          return;
        }
        throw new Error(`Failed to toggle like: ${response.status}`);
      }

      const responseText = await response.text();
      console.log(`Like response: ${responseText}`);

      // Refresh posts to get the updated like count from the server
      fetchPosts();
    } catch (error: any) {
      console.warn('Toggle like error:', error);
      // Revert optimistic update on error
      fetchPosts();
    }
  };

  const handleComment = async (postId: number, content: string) => {
    if (!postId) {
      console.error('Invalid post ID for comment:', postId);
      return;
    }
    if (!content.trim()) {
      console.error('Empty comment content');
      return;
    }
    console.log(`Attempting to add comment to post ${postId}: ${content}`);
    try {
      // Check if we have a stored token
      const storedToken = localStorage.getItem('authToken');
      const headers: HeadersInit = { 'Content-Type': 'application/json' };
      
      if (storedToken) {
        headers['Authorization'] = `Bearer ${storedToken}`;
      }
      
      const response = await fetch(`/posts/${postId}/comments`, {
        method: 'POST',
        headers,
        credentials: 'include',
        body: JSON.stringify({ content })
      });

      if (!response.ok) {
        if (response.status === 401) {
          window.location.href = '/login/google';
          return;
        }
        const errorText = await response.text();
        console.error(`Comment error response: ${errorText}`);
        throw new Error(`Failed to add comment: ${response.status} - ${errorText}`);
      }

      const responseText = await response.text();
      console.log(`Comment response: ${responseText}`);

      // Refresh posts to get updated comments
      fetchPosts();
    } catch (error: any) {
      console.error('Comment error:', error);
    }
  };

  const handleEditComment = async (commentId: number, content: string) => {
    if (!commentId) {
      console.error('Invalid comment ID for edit:', commentId);
      return;
    }
    if (!content.trim()) {
      console.error('Empty comment content');
      return;
    }
    console.log(`Attempting to edit comment ${commentId}: ${content}`);
    try {
      // Check if we have a stored token
      const storedToken = localStorage.getItem('authToken');
      const headers: HeadersInit = { 'Content-Type': 'application/json' };
      
      if (storedToken) {
        headers['Authorization'] = `Bearer ${storedToken}`;
      }
      
      const response = await fetch(`/comments/${commentId}`, {
        method: 'PUT',
        headers,
        credentials: 'include',
        body: JSON.stringify({ content: content.trim() })
      });

      if (!response.ok) {
        if (response.status === 401) {
          window.location.href = '/login/google';
          return;
        }
        const errorText = await response.text();
        console.error(`Comment edit error response: ${errorText}`);
        throw new Error(`Failed to edit comment: ${response.status} - ${errorText}`);
      }

      const responseText = await response.text();
      console.log(`Comment edit response: ${responseText}`);

      // Refresh posts to get updated comments
      fetchPosts();
    } catch (error: any) {
      console.error('Comment edit error:', error);
    }
  };
  //OLD STUFF DO NOT CHANGE ENDS HERE!!! DO NOT CHANGE THE CODE WRITTEN ABOVE!!!

  const handleCurrentUser = async (): Promise<UserProfile | null> => {
    try {
      console.log('Fetching current user profile...');
      // Check if we have a stored token
      const storedToken = localStorage.getItem('authToken');
      const headers: HeadersInit = { 'Content-Type': 'application/json' };
      
      if (storedToken) {
        headers['Authorization'] = `Bearer ${storedToken}`;
      }
      
      const response = await fetch('/profile/me', {
        method: 'GET',
        headers,
        credentials: 'include' // Important for session cookies
      });

      if (!response.ok) {
        if (response.status === 401) {
          console.log('Not authenticated, redirecting to login...');
          window.location.href = '/login/google';
          return null;
        }
        const errorText = await response.text();
        console.error(`User fetch error: ${response.status} - ${errorText}`);
        throw new Error(`Failed to fetch current user: ${errorText}`);
      }

      const data = await response.json();
      console.log("Raw user data from API:", data);
      
      // Map backend camelCase properties to frontend snake_case
      const user: UserProfile = {
        userId: data.userId,
        name: data.name,
        email: data.email,
        gender_identity: data.genderIdentity || '',  // Ensure it's not undefined
        sexual_orientation: data.sexualOrientation || '',  // Ensure it's not undefined
        note: data.note || ''
      };

      console.log("Mapped user data for frontend:", user);
      return user;
    } catch (error) {
      console.error('Error in handleCurrentUser:', error);
      return null;
    }
  };
  
  const handleDislikePost = async (postId: number) => {
    console.log(`Attempting to toggle dislike on post ${postId}`);
    try {
      // Set the UI state to "disliking" for visual feedback.
      setPosts(prevPosts =>
        prevPosts.map(post =>
          post.ID === postId ? { ...post, isDisliking: true } : post
        )
      );
      
      // Check if we have a stored token
      const storedToken = localStorage.getItem('authToken');
      const headers: HeadersInit = {};
      
      if (storedToken) {
        headers['Authorization'] = `Bearer ${storedToken}`;
      }
  
      const response = await fetch(`/posts/${postId}/dislike`, {
        method: 'POST',
        headers,
        credentials: 'include'
      });
  
      if (!response.ok) {
        if (response.status === 401) {
          window.location.href = '/login/google';
          return;
        }
        throw new Error(`Failed to toggle dislike: ${response.status}`);
      }
  
      const responseText = await response.text();
      console.log(`Dislike response: ${responseText}`);
  
      // Refresh posts to update the dislike count and status from the server.
      fetchPosts();
    } catch (error: any) {
      console.warn('Toggle dislike error:', error);
      // In case of an error, re-fetch posts to ensure the UI remains in sync.
      fetchPosts();
    }
  };
  

  useEffect(() => {
    const fetchCurrentUser = async () => {
      const user = await handleCurrentUser();
      if (user) {
        console.log('Setting current user:', user);
        setCurrentUser(user);
        setCurrentUserId(user.userId); // still needed for posts & comments
      } else {
        console.warn('Failed to fetch current user or user not authenticated');
      }
    };

    fetchCurrentUser();
    fetchPosts();
  }, []);

  if (showProfilePage) {
    return (
      <ProfilePage
        currentUser={currentUser}
        setShowProfilePage={setShowProfilePage}
        setCurrentUser={setCurrentUser}
      />
    );
  }

  return (
    <div className="app">
      <Header />
      <div className="app__content">
        <main className="app__main">
          <h2>Latest Buzz</h2>
          <PostInput onSubmit={handleSubmit} />
          <PostList
            posts={posts}
            onLike={handleLikePost}
            onDislike={handleDislikePost}
            onDelete={handleDeletePost}
            onComment={handleComment}
            onEditComment={handleEditComment}
            deletingIds={deletingIds}
            currentUserId={currentUserId}
          />
          <button
            type="button"
            className="profile"
            onClick={() => setShowProfilePage(true)}
          >
            View Your Profile
          </button>
        </main>
      </div>
    </div>
  );
}

export default App;