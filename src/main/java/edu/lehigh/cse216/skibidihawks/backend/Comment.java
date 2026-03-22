package edu.lehigh.cse216.skibidihawks.backend;

/**
 * Comment class to represent a comment in the database
 */
public class Comment {
    /**
     * The ID of the comment
     */
    public int mId;

    /**
     * The content of the comment
     */
    public String mContent;

    /**
     * The ID of the user who created the comment
     */
    public int mUserId;

    /**
     * The ID of the post this comment belongs to
     */
    public int mPostId;

    /**
     * The name of the user who created the comment
     */
    public String mAuthorName;

    /**
     * Constructor for Comment
     * 
     * @param id The ID of the comment
     * @param content The content of the comment
     * @param userId The ID of the user who created the comment
     * @param postId The ID of the post this comment belongs to
     */
    public Comment(int id, String content, int userId, int postId) {
        mId = id;
        mContent = content;
        mUserId = userId;
        mPostId = postId;
        mAuthorName = ""; // Will be set later
    }

    /**
     * Constructor for Comment with author name
     * 
     * @param id The ID of the comment
     * @param content The content of the comment
     * @param userId The ID of the user who created the comment
     * @param postId The ID of the post this comment belongs to
     * @param authorName The name of the user who created the comment
     */
    public Comment(int id, String content, int userId, int postId, String authorName) {
        mId = id;
        mContent = content;
        mUserId = userId;
        mPostId = postId;
        mAuthorName = authorName;
    }
}
