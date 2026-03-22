import './Post.css';
import { useState } from 'react';
import { fetchUserProfile } from './UserProfileCard';
import UserProfileCard, { UserProfile } from './UserProfileCard';

export interface PostType {
    ID: number;
    PostContent: string;
    userId: number;
    numLikes: number;
    numDislikes: number;
    isLiking: boolean;
    isDisliking: boolean;
    liked: boolean;
    disliked: boolean;
    isDeleting: boolean;
    authorName: string;
    comments: CommentType[];
}

export interface CommentType {
    id: number;
    content: string;
    authorName: string;
    userId?: number;
}

export interface PostProps {
    post: PostType;
    onLike: (postId: number) => void;
    onDislike: (postId: number) => void;
    onDelete: (postId: number) => void;
    onComment: (postId: number, content: string) => void;
    onEditComment?: (commentId: number, content: string) => void;
    isDeleting: boolean;
    currentUserId?: number | null;
}

const Post = ({ post, onLike, onDislike, onDelete, onComment, onEditComment, isDeleting, currentUserId }: PostProps) => {
    const [commentContent, setCommentContent] = useState('');
    const [isSubmitting, setIsSubmitting] = useState(false);
    const [editingCommentId, setEditingCommentId] = useState<number | null>(null);
    const [editContent, setEditContent] = useState('');
    const [userProfile, setUserProfile] = useState<UserProfile | null>(null);
    const [showProfile, setShowProfile] = useState(false);

    if (!post || typeof post.ID !== 'number') {
        console.error('Invalid post data:', post);
        return null;
    }

    const handleCommentSubmit = (e: React.FormEvent) => {
        e.preventDefault();
        if (commentContent.trim() && !isSubmitting) {
            setIsSubmitting(true);
            onComment(post.ID, commentContent);
            setCommentContent('');
            setTimeout(() => setIsSubmitting(false), 1000);
        }
    };

    const handleEditComment = (comment: CommentType) => {
        setEditingCommentId(comment.id);
        setEditContent(comment.content);
    };

    const handleSaveEdit = (commentId: number) => {
        if (onEditComment && editContent.trim()) {
            onEditComment(commentId, editContent);
            setEditingCommentId(null);
        }
    };

    const handleCancelEdit = () => {
        setEditingCommentId(null);
        setEditContent('');
    };

    const handleProfileClick = async () => {
        try {
            const profile = await fetchUserProfile(post.userId);
            setUserProfile(profile);
            setShowProfile(true);
        } catch (error) {
            console.error("Could not load user profile:", error);
            alert("Failed to load user profile.");
        }
    };

    return (
        <div className="post">
            <div className="post-header">
                <span className="post-author">{post.authorName || 'Anonymous'}</span>
                <button className="profile-button" onClick={handleProfileClick}>Profile</button>
            </div>

            {showProfile && userProfile && (
                <UserProfileCard 
                    userProfile={userProfile} 
                    onClose={() => setShowProfile(false)} 
                />
            )}

            <p className="post-content">{post.PostContent || ''}</p>

            <div className="post-actions">
                {!post.disliked && (
                <button
                    className={`like-button ${post.liked ? 'liked' : ''}`}
                    onClick={() => onLike(post.ID)}
                    disabled={isDeleting || post.isLiking}
                >
                    {post.isLiking ? '⌛' : post.liked ? '⬆️' : '⬆️'} {post.numLikes || 0}
                </button>
                )}

                {!post.liked && (
                <button
                    className={`dislike-button ${post.disliked ? 'disliked' : ''}`}
                    onClick={() => onDislike(post.ID)}
                    disabled={isDeleting || post.isDisliking}
                >
                    {post.isDisliking ? '⌛' : post.disliked ? '⬇️' : '⬇️'} {post.numDislikes || 0}
                </button>
                )}

                {currentUserId === post.userId && (
                    <button
                        className="delete-button"
                        onClick={() => onDelete(post.ID)}
                        disabled={isDeleting || post.isLiking}
                    >
                        {isDeleting ? 'Deleting...' : 'Delete'}
                    </button>
                )}
            </div>

            <div className="post-comments">
                <form onSubmit={handleCommentSubmit} className="comment-form">
                    <input
                        type="text"
                        value={commentContent}
                        onChange={(e) => setCommentContent(e.target.value)}
                        placeholder="Write a comment..."
                        className="comment-input"
                        disabled={isSubmitting}
                    />
                    <button
                        type="submit"
                        className="comment-submit"
                        disabled={isSubmitting || !commentContent.trim()}
                    >
                        {isSubmitting ? 'Submitting...' : 'Comment'}
                    </button>
                </form>

                {Array.isArray(post.comments) && post.comments.length > 0 ? (
                    post.comments.map(comment => (
                        <div key={comment.id} className="comment">
                            <span className="comment-author">{comment.authorName || 'Anonymous'}</span>
                            {editingCommentId === comment.id ? (
                                <div className="comment-edit-form">
                                    <input
                                        type="text"
                                        value={editContent}
                                        onChange={(e) => setEditContent(e.target.value)}
                                        className="comment-edit-input"
                                    />
                                    <button onClick={() => handleSaveEdit(comment.id)} className="comment-save-button">
                                        Save
                                    </button>
                                    <button onClick={handleCancelEdit} className="comment-cancel-button">
                                        Cancel
                                    </button>
                                </div>
                            ) : (
                                <>
                                    <p className="comment-content">{comment.content || ''}</p>
                                    {onEditComment && currentUserId === comment.userId && (
                                        <button onClick={() => handleEditComment(comment)} className="comment-edit-button">
                                            Edit
                                        </button>
                                    )}
                                </>
                            )}
                        </div>
                    ))
                ) : (
                    <p className="no-comments">No comments yet</p>
                )}
            </div>
        </div>
    );
};

export default Post;
