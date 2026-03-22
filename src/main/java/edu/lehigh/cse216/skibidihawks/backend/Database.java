package edu.lehigh.cse216.skibidihawks.backend;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import com.google.gson.Gson;

/**
 * Database class for connecting and interacting with Supabase.
 */
public class Database {
    // SQL table creation statements
    private static final String SQL_CREATE_USER_TABLE = "CREATE TABLE IF NOT EXISTS users ("
            + "user_id SERIAL PRIMARY KEY, "
            + "google_id VARCHAR(255) UNIQUE, "  // Made nullable since not all users will have it
            + "name VARCHAR(255) NOT NULL, "
            + "email VARCHAR(255) UNIQUE NOT NULL, "
            + "gender_identity VARCHAR(100), "
            + "sexual_orientation VARCHAR(100), "
            + "note TEXT, "
            + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
            + ")";

    private static final String SQL_CREATE_POSTS_TABLE = "CREATE TABLE IF NOT EXISTS Posts ("
            + "Post_ID SERIAL PRIMARY KEY, "
            + "PostContent TEXT NOT NULL, "
            + "user_id INTEGER REFERENCES users(user_id) ON DELETE CASCADE, "
            + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
            + ")";

    private static final String SQL_CREATE_COMMENTS_TABLE = "CREATE TABLE IF NOT EXISTS comments ("
            + "id SERIAL PRIMARY KEY, "
            + "content TEXT NOT NULL, "
            + "user_id INTEGER REFERENCES users(user_id) ON DELETE CASCADE, "
            + "post_id INTEGER REFERENCES Posts(Post_ID) ON DELETE CASCADE, "
            + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
            + ")";

    private static final String SQL_CREATE_LIKES_TABLE = "CREATE TABLE IF NOT EXISTS likes ("
            + "id SERIAL PRIMARY KEY, "
            + "user_id INTEGER REFERENCES users(user_id) ON DELETE CASCADE, "
            + "post_id INTEGER REFERENCES Posts(Post_ID) ON DELETE CASCADE, "
            + "comment_id INTEGER REFERENCES comments(id) ON DELETE CASCADE, "
            + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
            + "UNIQUE(user_id, post_id, comment_id)"
            + ")";

    private static final String SQL_CREATE_DISLIKES_TABLE = "CREATE TABLE IF NOT EXISTS dislikes ("
            + "id SERIAL PRIMARY KEY, "
            + "user_id INTEGER REFERENCES users(user_id) ON DELETE CASCADE, "
            + "post_id INTEGER REFERENCES Posts(Post_ID) ON DELETE CASCADE, "
            + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
            + "UNIQUE(user_id, post_id)"
            + ")";

    private static final String SQL_DROP_TABLE = "DROP TABLE Posts";

    /** Connection to db. An open connection if non-null, null otherwise */
    private Connection mConnection;

    /**
     * Private constructor.
     */
    private Database() { }

    /**
     * Uses dbUri to create a connection to a database, and stores it in the returned Database object.
     * @param dbUri the connection string for the database
     * @return a Database object with active connection, or null on failure.
     */
    static Database getDatabase(String dbUri) {
        if (dbUri != null && dbUri.length() > 0) {
            Database returnedVal = new Database();
            System.out.println("Attempting to use provided DATABASE_URI env var.");
            try {
                returnedVal.mConnection = DriverManager.getConnection(dbUri);
                if (returnedVal.mConnection == null) {
                    System.err.println("Error: DriverManager.getConnection() returned a null object");
                    return null;
                } else {
                    System.out.println("... successfully connected");
                }
            } catch (SQLException e) {
                System.err.println("Error: DriverManager.getConnection() threw a SQLException");
                e.printStackTrace();
                return null;
            }
            return returnedVal;
        }
        return null;
    }

    /**
     * Closes the database connection.
     */
    public void disconnect() {
        if (mConnection != null) {
            try {
                mConnection.close();
                System.out.println("Database connection closed.");
            } catch (SQLException e) {
                System.err.println("Error closing database connection.");
                e.printStackTrace();
            }
        }
    }

    /**
     * Creates all necessary tables.
     */
    public void createTable() {
        try {
            // Create users table
            try (PreparedStatement stmt = mConnection.prepareStatement(SQL_CREATE_USER_TABLE)) {
                stmt.execute();
                System.out.println("Created users table");
            }
            // Create Posts table
            try (PreparedStatement stmt = mConnection.prepareStatement(SQL_CREATE_POSTS_TABLE)) {
                stmt.execute();
                System.out.println("Created Posts table");
            }
            // Create comments table
            try (PreparedStatement stmt = mConnection.prepareStatement(SQL_CREATE_COMMENTS_TABLE)) {
                stmt.execute();
                System.out.println("Created comments table");
            }
            // Create likes table
            try (PreparedStatement stmt = mConnection.prepareStatement(SQL_CREATE_LIKES_TABLE)) {
                stmt.execute();
                System.out.println("Created likes table");
            }
            // Create dislikes table
            try (PreparedStatement stmt = mConnection.prepareStatement(SQL_CREATE_DISLIKES_TABLE)) {
                stmt.execute();
                System.out.println("Created dislikes table");
            }
        } catch (SQLException e) {
            System.err.println("Error creating tables");
            e.printStackTrace();
        }
    }

    /**
     * Drops all tables in the correct order.
     */
    public void dropAllTables() {
        try {
            // Drop dislikes table first
            try (PreparedStatement stmt = mConnection.prepareStatement("DROP TABLE IF EXISTS dislikes")) {
                stmt.execute();
                System.out.println("Table 'dislikes' dropped.");
            }
            // Drop likes table
            try (PreparedStatement stmt = mConnection.prepareStatement("DROP TABLE IF EXISTS likes")) {
                stmt.execute();
                System.out.println("Table 'likes' dropped.");
            }
            // Drop comments table
            try (PreparedStatement stmt = mConnection.prepareStatement("DROP TABLE IF EXISTS comments")) {
                stmt.execute();
                System.out.println("Table 'comments' dropped.");
            }
            // Drop Posts table
            try (PreparedStatement stmt = mConnection.prepareStatement("DROP TABLE IF EXISTS Posts")) {
                stmt.execute();
                System.out.println("Table 'Posts' dropped.");
            }
            // Finally, drop users table
            try (PreparedStatement stmt = mConnection.prepareStatement("DROP TABLE IF EXISTS users")) {
                stmt.execute();
                System.out.println("Table 'users' dropped.");
            }
        } catch (SQLException e) {
            System.err.println("Error dropping tables.");
            e.printStackTrace();
        }
    }

    /**
     * Drops the 'Posts' table.
     */
    public void dropTable() {
        try (PreparedStatement stmt = mConnection.prepareStatement(SQL_DROP_TABLE)) {
            stmt.execute();
            System.out.println("Table 'Posts' dropped.");
        } catch (SQLException e) {
            System.err.println("Error dropping table.");
            e.printStackTrace();
        }
    }

    /**
     * Retrieves all posts for the given user, including counts and statuses for likes, dislikes, and comments.
     *
     * @param userId the current user's ID
     * @return an ArrayList of Post objects
     */
    public ArrayList<Post> getAllPosts(int userId) {
        ArrayList<Post> posts = new ArrayList<>();
        String query = "SELECT p.Post_ID, p.PostContent, p.user_id, u.name as author_name, " +
                "COUNT(DISTINCT l.id) as num_likes, " +
                "COUNT(DISTINCT d.id) as num_dislikes, " +
                "COUNT(DISTINCT c.id) as num_comments, " +
                "EXISTS(SELECT 1 FROM likes WHERE user_id = ? AND post_id = p.Post_ID AND comment_id IS NULL) as user_liked, " +
                "EXISTS(SELECT 1 FROM dislikes WHERE user_id = ? AND post_id = p.Post_ID) as user_disliked " +
                "FROM Posts p " +
                "LEFT JOIN users u ON p.user_id = u.user_id " +
                "LEFT JOIN likes l ON p.Post_ID = l.post_id AND l.comment_id IS NULL " +
                "LEFT JOIN dislikes d ON p.Post_ID = d.post_id " +
                "LEFT JOIN comments c ON p.Post_ID = c.post_id " +
                "GROUP BY p.Post_ID, p.PostContent, p.user_id, u.name " +
                "ORDER BY p.Post_ID DESC";
        try (PreparedStatement stmt = mConnection.prepareStatement(query)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                int postId = rs.getInt("Post_ID");
                String content = rs.getString("PostContent");
                int authorId = rs.getInt("user_id");
                String authorName = rs.getString("author_name");
                int numLikes = rs.getInt("num_likes");
                int numDislikes = rs.getInt("num_dislikes");
                int numComments = rs.getInt("num_comments");
                boolean userLiked = rs.getBoolean("user_liked");
                boolean userDisliked = rs.getBoolean("user_disliked");
                ArrayList<Comment> comments = getCommentsForPost(postId);
                posts.add(new Post(postId, content, authorId, authorName,
                        numLikes, numDislikes, numComments, userLiked, userDisliked, comments));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching posts.");
            e.printStackTrace();
        }
        return posts;
    }

    /**
     * Retrieves a single post (as a JSON string) by its Post_ID, including likes, dislikes, and comments.
     *
     * @param Post_ID the post's id
     * @return the JSON representation of the post, or an error JSON string
     */
    public String getPost(int Post_ID) {
        String query = "SELECT p.Post_ID as ID, p.PostContent, p.user_id, u.name as author_name, " +
                "COUNT(DISTINCT l.id) as num_likes, " +
                "COUNT(DISTINCT d.id) as num_dislikes, " +
                "COUNT(DISTINCT c.id) as num_comments, " +
                "EXISTS(SELECT 1 FROM likes WHERE user_id = ? AND post_id = p.Post_ID AND comment_id IS NULL) as user_liked, " +
                "EXISTS(SELECT 1 FROM dislikes WHERE user_id = ? AND post_id = p.Post_ID) as user_disliked " +
                "FROM Posts p " +
                "JOIN users u ON p.user_id = u.user_id " +
                "LEFT JOIN likes l ON p.Post_ID = l.post_id AND l.comment_id IS NULL " +
                "LEFT JOIN dislikes d ON p.Post_ID = d.post_id " +
                "LEFT JOIN comments c ON p.Post_ID = c.post_id " +
                "WHERE p.Post_ID = ? " +
                "GROUP BY p.Post_ID, p.PostContent, p.user_id, u.name";
        String returnPost = "";
        try (PreparedStatement stmt = mConnection.prepareStatement(query)) {
            stmt.setInt(1, 0);  // Default user ID for public access
            stmt.setInt(2, 0);
            stmt.setInt(3, Post_ID);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                int postId = rs.getInt("ID");
                String content = rs.getString("PostContent");
                int userId = rs.getInt("user_id");
                String authorName = rs.getString("author_name");
                int numLikes = rs.getInt("num_likes");
                int numDislikes = rs.getInt("num_dislikes");
                int numComments = rs.getInt("num_comments");
                boolean userLiked = rs.getBoolean("user_liked");
                boolean userDisliked = rs.getBoolean("user_disliked");
                ArrayList<Comment> comments = getCommentsForPost(postId);
                Post m = new Post(postId, content, userId, authorName,
                        numLikes, numDislikes, numComments, userLiked, userDisliked, comments);
                returnPost = new Gson().toJson(m);
            } else {
                returnPost = "{}";
            }
        } catch (SQLException e) {
            System.err.println("Error fetching post.");
            e.printStackTrace();
            returnPost = "{\"error\": \"Failed to fetch post.\"}";
        }
        return returnPost;
    }

    /**
     * Inserts a new post.
     *
     * @param content the post content
     * @param userId  the ID of the user creating the post
     * @return true if successful
     */
    public boolean insertPost(String content, int userId) {
        String query = "INSERT INTO Posts (PostContent, user_id) VALUES (?, ?)";
        try (PreparedStatement stmt = mConnection.prepareStatement(query)) {
            stmt.setString(1, content);
            stmt.setInt(2, userId);
            int rowsAffected = stmt.executeUpdate();
            System.out.println("Inserted post with user_id: " + userId + ", rows affected: " + rowsAffected);
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error inserting post. User ID: " + userId + ", Error: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Updates a post.
     *
     * @param Post_ID    the post's id
     * @param content    the post's content
     * @param Post_Likes the number of likes for the post (if applicable)
     * @return true if successful
     */
    public boolean updatePost(int Post_ID, String content, int Post_Likes) {
        String query = "UPDATE Posts SET Post_Content = ?, Post_Likes = ? WHERE Post_ID = ?";
        try (PreparedStatement stmt = mConnection.prepareStatement(query)) {
            stmt.setString(1, content);
            stmt.setInt(2, Post_Likes);
            stmt.setInt(3, Post_ID);
            int rowsUpdated = stmt.executeUpdate();
            return rowsUpdated > 0;
        } catch (SQLException e) {
            System.err.println("Error updating posts.");
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Deletes a post and its associated likes, dislikes, and comments.
     *
     * @param id the post's id
     * @return true if successful
     */
    public boolean deletePost(int id) {
        try {
            mConnection.setAutoCommit(false);
            // Delete likes
            try (PreparedStatement stmt = mConnection.prepareStatement("DELETE FROM likes WHERE post_id = ?")) {
                stmt.setInt(1, id);
                stmt.executeUpdate();
            }
            // Delete dislikes
            try (PreparedStatement stmt = mConnection.prepareStatement("DELETE FROM dislikes WHERE post_id = ?")) {
                stmt.setInt(1, id);
                stmt.executeUpdate();
            }
            // Delete comments
            try (PreparedStatement stmt = mConnection.prepareStatement("DELETE FROM comments WHERE post_id = ?")) {
                stmt.setInt(1, id);
                stmt.executeUpdate();
            }
            // Delete the post
            try (PreparedStatement stmt = mConnection.prepareStatement("DELETE FROM Posts WHERE Post_ID = ?")) {
                stmt.setInt(1, id);
                int rowsDeleted = stmt.executeUpdate();
                if (rowsDeleted > 0) {
                    mConnection.commit();
                    return true;
                } else {
                    mConnection.rollback();
                    return false;
                }
            }
        } catch (SQLException e) {
            try {
                mConnection.rollback();
            } catch (SQLException re) {
                System.err.println("Error rolling back transaction");
                re.printStackTrace();
            }
            System.err.println("Error deleting post.");
            e.printStackTrace();
            return false;
        } finally {
            try {
                mConnection.setAutoCommit(true);
            } catch (SQLException e) {
                System.err.println("Error resetting auto-commit");
                e.printStackTrace();
            }
        }
    }

    /**
     * Inserts a comment.
     *
     * @param content the comment content
     * @param userId  the ID of the user creating the comment
     * @param postId  the ID of the post this comment belongs to
     * @return true if successful
     */
    public boolean insertComment(String content, int userId, int postId) {
        String query = "INSERT INTO comments (content, user_id, post_id) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = mConnection.prepareStatement(query)) {
            stmt.setString(1, content);
            stmt.setInt(2, userId);
            stmt.setInt(3, postId);
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error inserting comment.");
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Retrieves all comments for a given post.
     *
     * @param postId the post's id
     * @return an ArrayList of Comment objects
     */
    public ArrayList<Comment> getCommentsForPost(int postId) {
        ArrayList<Comment> comments = new ArrayList<>();
        String query = "SELECT c.id, c.content, c.user_id, c.post_id, u.name as author_name " +
                "FROM comments c " +
                "JOIN users u ON c.user_id = u.user_id " +
                "WHERE c.post_id = ? " +
                "ORDER BY c.id ASC";
        try (PreparedStatement stmt = mConnection.prepareStatement(query)) {
            stmt.setInt(1, postId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                comments.add(new Comment(
                        rs.getInt("id"),
                        rs.getString("content"),
                        rs.getInt("user_id"),
                        rs.getInt("post_id"),
                        rs.getString("author_name")));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching comments.");
            e.printStackTrace();
        }
        return comments;
    }

    /**
     * Retrieves a comment by its id.
     *
     * @param commentId the comment's id
     * @return the Comment object, or null if not found
     */
    public Comment getCommentById(int commentId) {
        String query = "SELECT * FROM comments WHERE id = ?";
        try (PreparedStatement stmt = mConnection.prepareStatement(query)) {
            stmt.setInt(1, commentId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Comment(
                        rs.getInt("id"),
                        rs.getString("content"),
                        rs.getInt("user_id"),
                        rs.getInt("post_id"));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching comment.");
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Updates a comment's content.
     *
     * @param commentId the comment's id
     * @param content   the new content
     * @return true if successful
     */
    public boolean updateComment(int commentId, String content) {
        String query = "UPDATE comments SET content = ? WHERE id = ?";
        try (PreparedStatement stmt = mConnection.prepareStatement(query)) {
            stmt.setString(1, content);
            stmt.setInt(2, commentId);
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error updating comment.");
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Toggles a like on a post for a given user.
     *
     * @param userId the user ID
     * @param postId the post ID
     * @return true if the post is liked after the operation, false if unliked
     */
    public boolean togglePostLike(int userId, int postId) {
        try {
            mConnection.setAutoCommit(false);
            String checkPostExists = "SELECT Post_ID FROM Posts WHERE Post_ID = ? FOR UPDATE";
            try (PreparedStatement checkPost = mConnection.prepareStatement(checkPostExists)) {
                checkPost.setInt(1, postId);
                ResultSet postRs = checkPost.executeQuery();
                if (!postRs.next()) {
                    mConnection.rollback();
                    return false;
                }
            }
            String check = "SELECT * FROM likes WHERE user_id = ? AND post_id = ?";
            String insert = "INSERT INTO likes (user_id, post_id) VALUES (?, ?)";
            String delete = "DELETE FROM likes WHERE user_id = ? AND post_id = ?";
            try (PreparedStatement checkStmt = mConnection.prepareStatement(check)) {
                checkStmt.setInt(1, userId);
                checkStmt.setInt(2, postId);
                ResultSet rs = checkStmt.executeQuery();
                boolean isLiked = rs.next();
                if (isLiked) {
                    try (PreparedStatement deleteStmt = mConnection.prepareStatement(delete)) {
                        deleteStmt.setInt(1, userId);
                        deleteStmt.setInt(2, postId);
                        deleteStmt.executeUpdate();
                    }
                    isLiked = false;
                } else {
                    try (PreparedStatement insertStmt = mConnection.prepareStatement(insert)) {
                        insertStmt.setInt(1, userId);
                        insertStmt.setInt(2, postId);
                        insertStmt.executeUpdate();
                    }
                    isLiked = true;
                }
                mConnection.commit();
                return isLiked;
            }
        } catch (SQLException e) {
            try {
                mConnection.rollback();
            } catch (SQLException rollbackEx) {
                System.err.println("Error rolling back transaction");
                rollbackEx.printStackTrace();
            }
            e.printStackTrace();
            return false;
        } finally {
            try {
                mConnection.setAutoCommit(true);
            } catch (SQLException e) {
                System.err.println("Error resetting auto-commit");
                e.printStackTrace();
            }
        }
    }

    /**
     * Toggles a dislike on a post for a given user.
     *
     * @param userId the user ID
     * @param postId the post ID
     * @return true if the post is disliked after the operation, false if undisliked
     */
    public boolean togglePostDislike(int userId, int postId) {
        try {
            mConnection.setAutoCommit(false);
            String checkPostExists = "SELECT Post_ID FROM Posts WHERE Post_ID = ? FOR UPDATE";
            try (PreparedStatement checkPost = mConnection.prepareStatement(checkPostExists)) {
                checkPost.setInt(1, postId);
                ResultSet postRs = checkPost.executeQuery();
                if (!postRs.next()) {
                    mConnection.rollback();
                    return false;
                }
            }
            String check = "SELECT * FROM dislikes WHERE user_id = ? AND post_id = ?";
            try (PreparedStatement checkStmt = mConnection.prepareStatement(check)) {
                checkStmt.setInt(1, userId);
                checkStmt.setInt(2, postId);
                ResultSet rs = checkStmt.executeQuery();
                boolean isDisliked = rs.next();
                if (isDisliked) {
                    String delete = "DELETE FROM dislikes WHERE user_id = ? AND post_id = ?";
                    try (PreparedStatement deleteStmt = mConnection.prepareStatement(delete)) {
                        deleteStmt.setInt(1, userId);
                        deleteStmt.setInt(2, postId);
                        deleteStmt.executeUpdate();
                    }
                    isDisliked = false;
                } else {
                    String insert = "INSERT INTO dislikes (user_id, post_id) VALUES (?, ?)";
                    try (PreparedStatement insertStmt = mConnection.prepareStatement(insert)) {
                        insertStmt.setInt(1, userId);
                        insertStmt.setInt(2, postId);
                        insertStmt.executeUpdate();
                    }
                    isDisliked = true;
                }
                mConnection.commit();
                return isDisliked;
            }
        } catch (SQLException e) {
            try {
                mConnection.rollback();
            } catch (SQLException rollbackEx) {
                System.err.println("Error rolling back transaction");
                rollbackEx.printStackTrace();
            }
            e.printStackTrace();
            return false;
        } finally {
            try {
                mConnection.setAutoCommit(true);
            } catch (SQLException e) {
                System.err.println("Error resetting auto-commit");
                e.printStackTrace();
            }
        }
    }

    /**
     * Finds or creates a user by email.
     *
     * @param email the user's email
     * @param name  the user's name
     * @return the user_id if successful, or -1 on failure
     */
    public int findOrCreateUser(String email, String name) {
        try {
            String query = "SELECT user_id FROM users WHERE email = ?";
            PreparedStatement stmt = mConnection.prepareStatement(query);
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("user_id");
            }
            String insert = "INSERT INTO users (name, email) VALUES (?, ?)";
            PreparedStatement insertStmt = mConnection.prepareStatement(insert, Statement.RETURN_GENERATED_KEYS);
            insertStmt.setString(1, name);
            insertStmt.setString(2, email);
            insertStmt.executeUpdate();
            ResultSet keys = insertStmt.getGeneratedKeys();
            if (keys.next()) {
                return keys.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error in findOrCreateUser: " + e.getMessage());
            e.printStackTrace();
        }
        return -1;
    }

    /**
     * Finds or creates a user with Google OAuth information.
     *
     * @param email    the user's email
     * @param name     the user's name
     * @param googleId the user's Google ID
     * @return the user_id if successful, or -1 on failure
     */
    public int findOrCreateGoogleUser(String email, String name, String googleId) {
        try {
            String query = "SELECT user_id FROM users WHERE email = ? OR google_id = ?";
            PreparedStatement stmt = mConnection.prepareStatement(query);
            stmt.setString(1, email);
            stmt.setString(2, googleId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                int userId = rs.getInt("user_id");
                if (googleId != null) {
                    String update = "UPDATE users SET google_id = ? WHERE user_id = ? AND (google_id IS NULL OR google_id != ?)";
                    PreparedStatement updateStmt = mConnection.prepareStatement(update);
                    updateStmt.setString(1, googleId);
                    updateStmt.setInt(2, userId);
                    updateStmt.setString(3, googleId);
                    updateStmt.executeUpdate();
                }
                return userId;
            }
            String insert = "INSERT INTO users (name, email, google_id) VALUES (?, ?, ?)";
            PreparedStatement insertStmt = mConnection.prepareStatement(insert, Statement.RETURN_GENERATED_KEYS);
            insertStmt.setString(1, name);
            insertStmt.setString(2, email);
            insertStmt.setString(3, googleId);
            insertStmt.executeUpdate();
            ResultSet keys = insertStmt.getGeneratedKeys();
            if (keys.next()) {
                return keys.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error in findOrCreateGoogleUser: " + e.getMessage());
            e.printStackTrace();
        }
        return -1;
    }

    /**
     * Retrieves a user by email.
     *
     * @param email the user's email
     * @return the User object, or null if not found
     */
    public User getUserByEmail(String email) {
        String query = "SELECT * FROM users WHERE email = ?";
        try (PreparedStatement stmt = mConnection.prepareStatement(query)) {
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new User(
                        rs.getInt("user_id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("google_id"),
                        rs.getTimestamp("created_at").toInstant());
            }
        } catch (SQLException e) {
            System.err.println("Error fetching user by email: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Retrieves a user by user_id.
     *
     * @param userId the user's id
     * @return the User object, or null if not found
     */
    public User getUserById(int userId) {
        String query = "SELECT * FROM users WHERE user_id = ?";
        try (PreparedStatement stmt = mConnection.prepareStatement(query)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new User(
                        rs.getInt("user_id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("google_id"),
                        rs.getTimestamp("created_at").toInstant(),
                        rs.getString("gender_identity"),
                        rs.getString("sexual_orientation"),
                        rs.getString("note"));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching user by ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Updates a user's profile.
     *
     * @param userId            the user's id
     * @param username          the new username
     * @param genderIdentity    the gender identity
     * @param sexualOrientation the sexual orientation
     * @param note              the user's note
     * @return true if successful
     */
    public boolean updateUserProfile(int userId, String username, String genderIdentity, String sexualOrientation, String note) {
        String query = "UPDATE users SET name = ?, gender_identity = ?, sexual_orientation = ?, note = ? WHERE user_id = ?";
        try (PreparedStatement stmt = mConnection.prepareStatement(query)) {
            stmt.setString(1, username);
            stmt.setString(2, genderIdentity);
            stmt.setString(3, sexualOrientation);
            stmt.setString(4, note);
            stmt.setInt(5, userId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
