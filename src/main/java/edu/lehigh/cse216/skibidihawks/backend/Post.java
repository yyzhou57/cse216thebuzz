package edu.lehigh.cse216.skibidihawks.backend;

import java.util.ArrayList;

/**
 * Post class to represent a post in the database
 */
public class Post {
    /**
     * The ID of the post
     */
    public int mId;

    /**
     * The content of the post
     */
    public String mContent;

    /**
     * The ID of the user who created the post
     */
    public int mUserId;

    /**
     * The name of the user who created the post
     */
    public String mAuthorName;

    /**
     * The number of likes on the post
     */
    public int mNumLikes;

    /**
     * The number of dislikes on the post
     */
    public int mNumDislikes;

    /**
     * The number of comments on the post
     */
    public int mNumComments;

    /**
     * Whether the current user has liked this post
     */
    public boolean mUserLiked;

    /**
     * Whether the current user has disliked this post
     */
    public boolean mUserDisliked;

    /**
     * The comments on the post
     */
    public ArrayList<Comment> mComments;

    /**
     * Constructor for Post
     * 
     * @param id The ID of the post
     * @param content The content of the post
     * @param userId The ID of the user who created the post
     * @param authorName The name of the user who created the post
     * @param numLikes The number of likes on the post
     * @param numDislikes The number of dislikes on the post
     * @param numComments The number of comments on the post
     * @param userLiked Whether the current user has liked this post
     * @param userDisliked Whether the current user has disliked this post
     * @param comments The comments on the post
     */
    public Post(int id, String content, int userId, String authorName, 
                int numLikes, int numDislikes, int numComments, 
                boolean userLiked, boolean userDisliked, ArrayList<Comment> comments) {
        mId = id;
        mContent = content;
        mUserId = userId;
        mAuthorName = authorName;
        mNumLikes = numLikes;
        mNumDislikes = numDislikes;
        mNumComments = numComments;
        mUserLiked = userLiked;
        mUserDisliked = userDisliked;
        mComments = comments;
    }
}