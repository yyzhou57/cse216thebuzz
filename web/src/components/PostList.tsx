import React from 'react';
import Post, { PostType } from './Post';

export interface PostListProps {
    posts: PostType[];
    onLike: (postId: number) => void;
    onDislike: (postId: number) => void; // Ensure this is defined in the interface
    onDelete: (postId: number) => void;
    onComment: (postId: number, content: string) => void;
    onEditComment?: (commentId: number, content: string) => void;
    deletingIds: number[];
    currentUserId?: number | null;
}

const PostList = ({ posts, onLike, onDislike, onDelete, onComment, onEditComment, deletingIds, currentUserId }: PostListProps) => {
    return (
        <div className="post-list">
            {posts.length === 0 ? (
                <p className="no-posts">No posts yet. Be the first to post!</p>
            ) : (
                posts.map((post) => (
                    <Post
                        key={post.ID}
                        post={post}
                        onLike={onLike}
                        onDislike={onDislike}  // Now passing onDislike correctly
                        onDelete={onDelete}
                        onComment={onComment}
                        onEditComment={onEditComment}
                        isDeleting={deletingIds.includes(post.ID)}
                        currentUserId={currentUserId}
                    />
                ))
            )}
        </div>
    );
};

export default PostList;
