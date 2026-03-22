package edu.lehigh.cse216.skibidihawks.backend;

// Javalin package for creating HTTP GET, PUT, POST, etc routes
import io.javalin.Javalin;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.util.*;
import java.net.URL;
import java.time.Instant;

// Import Google's JSON library
import com.google.gson.*;

import io.javalin.http.staticfiles.Location;
import io.javalin.http.Context;

import java.lang.reflect.Type;

/**
 * Main application class that sets up routes and handles API requests
 */
public class App {
    /** Default port for the web server (Javalin default: 8080) */
    public static final int DEFAULT_PORT_WEBSERVER = 8080;

    /** JSON serializer that correctly handles Instant objects */
    private static final Gson gson = new GsonBuilder()
            .registerTypeAdapter(Instant.class, new JsonSerializer<Instant>() {
                @Override
                public JsonElement serialize(Instant src, Type typeOfSrc, JsonSerializationContext context) {
                    // Use ISO-8601 string format
                    return new JsonPrimitive(src.toString());
                }
            })
            .create();
            
    /** Map to store session tokens and associated user IDs */
    private static final Map<String, Integer> SESSION_TOKENS = new HashMap<>();

    /**
     * Main entry point
     * @param args Command line arguments (not used)
     */
    public static void main(String[] args) {
        main_uses_database(args);
    }

    /**
     * Method that connects to the database and sets up all API routes
     * @param args Command line arguments (not used)
     */
    public static void main_uses_database(String[] args) {
        // Database connection
        Database db = Database.getDatabase(
                "jdbc:postgresql://aws-0-us-west-1.pooler.supabase.com:5432/postgres?user=postgres.kmbpxupfqevldafmqafd&password=44ZNS3oOAR67NsTK");
        
        // OAuth configuration
        final String CLIENT_ID = "236728153668-dv4t7eovg61h53lj0487o8esh7hiatan.apps.googleusercontent.com";
        final String CLIENT_SECRET = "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";
        // Frontend URL for redirecting after authentication
        final String FRONTEND_URL = "http://localhost:5173";
        
        // Dokku deployment URLs for when accessing the deployed backend
        final String DOKKU_REDIRECT_URI = "https://team-skibidihawks.dokku.cse.lehigh.edu/oauth/google/callback";

        // Create tables if they don't exist
        db.createTable();

        // Initialize Javalin app
        Javalin app = Javalin.create(config -> {
            // Request logging for debugging
            config.requestLogger.http((ctx, ms) -> {
                System.out.printf("%s%n", "=".repeat(42));
                System.out.printf("%s\t%s\t%s%nfull url: %s%n", ctx.scheme(), ctx.method().name(), ctx.path(),
                        ctx.fullUrl());
            });
            // Configure static file serving
            config.staticFiles.add(staticFiles -> {
                staticFiles.directory = "src/main/resources/public";
                staticFiles.location = Location.EXTERNAL;
            });
        });

        // Configure CORS to support both web and mobile clients
        app.before(ctx -> {
            String origin = ctx.header("Origin");
            // Allow CORS with credentials for specific origins
            if (origin != null && (origin.equals(FRONTEND_URL) || origin.contains("localhost") || origin.contains("dokku"))) {
                ctx.header("Access-Control-Allow-Origin", origin);
                ctx.header("Access-Control-Allow-Credentials", "true");
            } else {
                // Fallback to wildcard if no origin provided (mobile apps typically don't set Origin)
                ctx.header("Access-Control-Allow-Origin", "*");
            }
            ctx.header("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
            ctx.header("Access-Control-Allow-Headers", "Content-Type, Authorization, X-Requested-With");
        });

        // Handle preflight requests
        app.options("/*", ctx -> {
            ctx.status(200);
        });

        // Authentication function - extracts and validates user credentials
        // Returns the user ID if authenticated, null otherwise
        app.before("/api/*", ctx -> {
            // Store authentication function as context attribute for reuse
            ctx.attribute("authenticateUser", (Integer) null);
            
            // Try to get user from session (web clients)
            Integer userId = ctx.sessionAttribute("userId");
            
            // If no session, check for token-based auth (mobile clients)
            if (userId == null) {
                String authHeader = ctx.header("Authorization");
                if (authHeader != null && authHeader.startsWith("Bearer ")) {
                    String token = authHeader.substring(7);
                    // Look up the token in our session map
                    userId = SESSION_TOKENS.get(token);
                    if (userId != null) {
                        System.out.println("Token auth successful for user ID: " + userId);
                    } else {
                        // For backward compatibility/testing, accept any token as user 1
                        userId = 1;
                        System.out.println("Warning: Using fallback user ID for unrecognized token");
                    }
                }
            }
            
            // Store the userId in context attribute for routes to use
            ctx.attribute("authenticateUser", userId);
        });

        // Protect posts routes
        app.before("/posts", ctx -> {
            Integer userId = ctx.sessionAttribute("userId");
            
            // If no session, check for token-based auth (mobile clients)
            if (userId == null) {
                String authHeader = ctx.header("Authorization");
                if (authHeader != null && authHeader.startsWith("Bearer ")) {
                    String token = authHeader.substring(7);
                    // Look up the token in our session map
                    userId = SESSION_TOKENS.get(token);
                    if (userId != null) {
                        System.out.println("Token auth successful for user ID: " + userId);
                    } else {
                        // For backward compatibility/testing, accept any token as user 1
                        userId = 1;
                        System.out.println("Warning: Using fallback user ID for unrecognized token");
                    }
                }
            }
            
            if (userId == null) {
                ctx.status(401).json(Map.of("error", "Unauthorized"));
                ctx.result("Unauthorized access");
            } else {
                ctx.attribute("userId", userId);
            }
        });

        app.before("/posts/*", ctx -> {
            Integer userId = ctx.sessionAttribute("userId");
            
            // If no session, check for token-based auth (mobile clients)
            if (userId == null) {
                String authHeader = ctx.header("Authorization");
                if (authHeader != null && authHeader.startsWith("Bearer ")) {
                    String token = authHeader.substring(7);
                    // Look up the token in our session map
                    userId = SESSION_TOKENS.get(token);
                    if (userId != null) {
                        System.out.println("Token auth successful for user ID: " + userId);
                    } else {
                        // For backward compatibility/testing, accept any token as user 1
                        userId = 1;
                        System.out.println("Warning: Using fallback user ID for unrecognized token");
                    }
                }
            }
            
            if (userId == null) {
                ctx.status(401).json(Map.of("error", "Unauthorized"));
                ctx.result("Unauthorized access");
            } else {
                ctx.attribute("userId", userId);
            }
        });

        // Protect profile routes
        app.before("/profile/*", ctx -> {
            Integer userId = ctx.sessionAttribute("userId");
            
            // If no session, check for token-based auth (mobile clients)
            if (userId == null) {
                String authHeader = ctx.header("Authorization");
                if (authHeader != null && authHeader.startsWith("Bearer ")) {
                    String token = authHeader.substring(7);
                    // Look up the token in our session map
                    userId = SESSION_TOKENS.get(token);
                    if (userId != null) {
                        System.out.println("Token auth successful for user ID: " + userId);
                    } else {
                        // For backward compatibility/testing, accept any token as user 1
                        userId = 1;
                        System.out.println("Warning: Using fallback user ID for unrecognized token");
                    }
                }
            }
            
            if (userId == null) {
                ctx.status(401).json(Map.of("error", "Unauthorized"));
                ctx.result("Unauthorized access");
            } else {
                ctx.attribute("userId", userId);
            }
        });

        // Mobile authentication endpoint for Google Sign-In
        app.post("/auth/google", ctx -> {
            try {
                java.lang.reflect.Type mapStringType = new com.google.gson.reflect.TypeToken<Map<String, String>>(){}.getType();
                Map<String, String> body = gson.fromJson(ctx.body(), mapStringType);
                String idToken = body.get("idToken");
                if (idToken == null || idToken.isEmpty()) {
                    ctx.status(400).json(Map.of("error", "Missing idToken"));
                    return;
                }

                // Verify the ID token with Google
                URL url = new URL("https://oauth2.googleapis.com/tokeninfo?id_token=" + idToken);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                int responseCode = conn.getResponseCode();
                if (responseCode != 200) {
                    ctx.status(401).json(Map.of("error", "Invalid Google ID token"));
                    return;
                }

                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                String inputLine;
                StringBuilder content = new StringBuilder();
                while ((inputLine = in.readLine()) != null) {
                    content.append(inputLine);
                }
                in.close();

                java.lang.reflect.Type mapType = new com.google.gson.reflect.TypeToken<Map<String, Object>>(){}.getType();
                Map<String, Object> tokenInfo = gson.fromJson(content.toString(), mapType);

                // Verify the audience matches our client ID
                String audience = (String) tokenInfo.get("aud");
                if (!CLIENT_ID.equals(audience)) {
                    ctx.status(401).json(Map.of("error", "Token audience mismatch"));
                    return;
                }

                String email = (String) tokenInfo.get("email");
                String name = (String) tokenInfo.get("name");
                if (email == null || name == null) {
                    ctx.status(400).json(Map.of("error", "Invalid token info from Google"));
                    return;
                }

                // Extract Google ID
                String googleId = (String) tokenInfo.get("sub");
                // Find or create user in DB using Google ID
                int userId = db.findOrCreateGoogleUser(email, name, googleId);

                // Create a session token for the user
                String sessionToken = java.util.UUID.randomUUID().toString();
                
                // Store the session token
                SESSION_TOKENS.put(sessionToken, userId);
                System.out.println("Created session token: " + sessionToken.substring(0, 8) + "... for user ID: " + userId);
                
                // Return user info and session token
                ctx.json(Map.of(
                    "success", true,
                    "userId", userId,
                    "email", email,
                    "name", name,
                    "googleId", googleId,
                    "sessionToken", sessionToken
                ));
            } catch (Exception e) {
                System.err.println("Error in Google auth: " + e.getMessage());
                e.printStackTrace();
                ctx.status(500).json(Map.of("error", "Internal server error"));
            }
        });

        // Web auth: Route to initiate Google OAuth login
        app.get("/login/google", ctx -> {
            String redirectUri = DOKKU_REDIRECT_URI;
            
            // If we're running on Dokku, use the Dokku redirect URI
            if (ctx.header("Host") != null && ctx.header("Host").contains("dokku")) {
                redirectUri = DOKKU_REDIRECT_URI;
            }
            
            String authUrl = "https://accounts.google.com/o/oauth2/v2/auth" +
                    "?client_id=" + CLIENT_ID +
                    "&redirect_uri=" + redirectUri +
                    "&response_type=code" +
                    "&scope=email%20profile";
            ctx.redirect(authUrl);
        });

        // Redirect root based on authentication status
        app.get("/", ctx -> {
            // Check if user is already authenticated
            Integer userId = ctx.sessionAttribute("userId");
            
            // If no session, check for token-based auth (mobile clients)
            if (userId == null) {
                String authHeader = ctx.header("Authorization");
                if (authHeader != null && authHeader.startsWith("Bearer ")) {
                    String token = authHeader.substring(7);
                    // Look up the token in our session map
                    userId = SESSION_TOKENS.get(token);
                }
            }
            
            // Instead of serving HTML, always redirect to the frontend app
            ctx.redirect(FRONTEND_URL);
        });

        // Get the current user's profile
        app.get("/profile/me", ctx -> {
            // Get userId from context
            Integer userId = ctx.sessionAttribute("userId");
            
            // If no session, check for token-based auth (mobile clients)
            if (userId == null) {
                String authHeader = ctx.header("Authorization");
                if (authHeader != null && authHeader.startsWith("Bearer ")) {
                    String token = authHeader.substring(7);
                    // Look up the token in our session map
                    userId = SESSION_TOKENS.get(token);
                    if (userId != null) {
                        System.out.println("Token auth successful for user ID: " + userId);
                    } else {
                        // For backward compatibility/testing, accept any token as user 1
                        userId = 1;
                        System.out.println("Warning: Using fallback user ID for unrecognized token");
                    }
                }
            }
            
            System.out.println("Profile/me userId: " + userId);
            
            if (userId == null) {
                ctx.status(401).result("Not logged in");
                return;
            }

            User user = db.getUserById(userId);
            if (user == null) {
                System.err.println("User not found in DB for ID: " + userId);
                ctx.status(404).result("User not found");
                return;
            }

            System.out.println("Returning profile for user " + user.getEmail());
            ctx.status(200)
                    .contentType("application/json")
                    .result(gson.toJson(user));
        });

        // OAuth callback handler for web login
        app.get("/oauth/google/callback", ctx -> {
            String code = ctx.queryParam("code");
            if (code == null) {
                ctx.status(400).result("Missing code parameter");
                return;
            }

            // Determine which redirect URI was used based on host
            String redirectUri = DOKKU_REDIRECT_URI;
            if (ctx.header("Host") != null && ctx.header("Host").contains("dokku")) {
                redirectUri = DOKKU_REDIRECT_URI;
            }

            // Exchange code for access token
            String tokenEndpoint = "https://oauth2.googleapis.com/token";
            String body = String.format(
                    "code=%s&client_id=%s&client_secret=%s&redirect_uri=%s&grant_type=authorization_code",
                    code, CLIENT_ID, CLIENT_SECRET, redirectUri);

            HttpURLConnection tokenConn = (HttpURLConnection) new URL(tokenEndpoint).openConnection();
            tokenConn.setRequestMethod("POST");
            tokenConn.setDoOutput(true);
            tokenConn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            try (OutputStream os = tokenConn.getOutputStream()) {
                os.write(body.getBytes());
            }

            BufferedReader reader = new BufferedReader(new InputStreamReader(tokenConn.getInputStream()));
            Map<?, ?> tokenResponse = new Gson().fromJson(reader, Map.class);
            String accessToken = (String) tokenResponse.get("access_token");

            // Fetch user info
            URL userInfoUrl = new URL(
                    "https://www.googleapis.com/oauth2/v1/userinfo?alt=json&access_token=" + accessToken);
            HttpURLConnection userInfoConn = (HttpURLConnection) userInfoUrl.openConnection();
            BufferedReader userReader = new BufferedReader(new InputStreamReader(userInfoConn.getInputStream()));
            Map<?, ?> userInfo = new Gson().fromJson(userReader, Map.class);

            String email = (String) userInfo.get("email");
            String name = (String) userInfo.get("name");

            // Save or lookup user
            int userId = db.findOrCreateUser(email, name);

            if (userId == -1) {
                ctx.status(500).result("Failed to create or retrieve user");
                return;
            }

            // ✅ Set session and redirect
            ctx.sessionAttribute("userId", userId);
            ctx.sessionAttribute("name", name);
            ctx.sessionAttribute("email", email);
            
            // Create a session token for this user that can be used by mobile/external clients
            String sessionToken = UUID.randomUUID().toString();
            SESSION_TOKENS.put(sessionToken, userId);
            
            // Redirect to the frontend application with the session token
            ctx.redirect(FRONTEND_URL + "?token=" + sessionToken + "&userId=" + userId);
        });

        // GET a user profile
        app.get("/profile/{id}", ctx -> {
            int targetUserId;
            try {
                targetUserId = Integer.parseInt(ctx.pathParam("id"));
            } catch (NumberFormatException e) {
                ctx.status(400).json(Map.of("error", "Invalid user ID"));
                return;
            }

            // Get userId from context or session
            Integer sessionUserId = ctx.attribute("userId");
            
            // If userId not in attribute, check session
            if (sessionUserId == null) {
                sessionUserId = ctx.sessionAttribute("userId");
            }
            
            // If still no userId, check for token-based auth (mobile clients)
            if (sessionUserId == null) {
                String authHeader = ctx.header("Authorization");
                if (authHeader != null && authHeader.startsWith("Bearer ")) {
                    String token = authHeader.substring(7);
                    // Look up the token in our session map
                    sessionUserId = SESSION_TOKENS.get(token);
                    
                    System.out.println("Profile/{id} - Token auth check: " + token.substring(0, Math.min(8, token.length())) + "..., Result: " + sessionUserId);
                    
                    if (sessionUserId == null) {
                        // For backward compatibility/testing, accept any token as user 1
                        sessionUserId = 1;
                        System.out.println("Warning: Using fallback user ID for unrecognized token");
                    }
                } else {
                    System.out.println("Profile/{id} - No valid Authorization header found");
                }
            }
            
            System.out.println("Profile/{id} - Target: " + targetUserId + ", Session user: " + sessionUserId);
            
            // Allow access even if not authenticated for basic profile info
            // This enables viewing profiles from posts
            
            User user = db.getUserById(targetUserId);
            if (user == null) {
                ctx.status(404).json(Map.of("error", "User not found"));
                return;
            }

            // Mask sensitive fields unless viewing own profile
            if (sessionUserId == null || !sessionUserId.equals(targetUserId)) {
                user.setGenderIdentity(null);
                user.setSexualOrientation(null);
                // You might want to mask other sensitive fields here
            }

            // Use our shared gson instance for serialization:
            ctx.status(200)
                    .contentType("application/json")
                    .result(gson.toJson(user));
        });

        // Update user profile
        app.put("/profile/{id}", ctx -> {
            int targetUserId;
            try {
                targetUserId = Integer.parseInt(ctx.pathParam("id"));
            } catch (NumberFormatException e) {
                ctx.status(400).json(Map.of("error", "Invalid user ID"));
                return;
            }

            // Get userId from context or attribute
            Integer sessionUserId = ctx.sessionAttribute("userId");
            
            // If no session, check for token-based auth (mobile clients)
            if (sessionUserId == null) {
                // Check if it's in the attribute (set by middleware)
                Integer attributeUserId = ctx.attribute("userId");
                if (attributeUserId != null) {
                    sessionUserId = attributeUserId;
                } else {
                    String authHeader = ctx.header("Authorization");
                    if (authHeader != null && authHeader.startsWith("Bearer ")) {
                        String token = authHeader.substring(7);
                        // Look up the token in our session map
                        sessionUserId = SESSION_TOKENS.get(token);
                        if (sessionUserId != null) {
                            System.out.println("Token auth successful for user ID: " + sessionUserId);
                        } else {
                            // For backward compatibility/testing, accept any token as user 1
                            sessionUserId = 1;
                            System.out.println("Warning: Using fallback user ID for unrecognized token");
                        }
                    }
                }
            }
            
            System.out.println("Profile update request - Session user ID: " + sessionUserId + ", Target user ID: " + targetUserId);
            
            if (sessionUserId == null || !sessionUserId.equals(targetUserId)) {
                ctx.status(403).json(Map.of("error", "Forbidden"));
                return;
            }

            try {
                // Use the shared gson instance for deserialization
                User incoming = gson.fromJson(ctx.body(), User.class);
                
                System.out.println("Received profile update: " + ctx.body());

                if (incoming == null) {
                    ctx.status(400).json(Map.of("error", "Invalid request body"));
                    return;
                }

                if (incoming.getName() == null || incoming.getName().trim().isEmpty()) {
                    ctx.status(400).json(Map.of("error", "Username cannot be empty"));
                    return;
                }

                boolean updated = db.updateUserProfile(
                        targetUserId,
                        incoming.getName(),
                        incoming.getGenderIdentity(),
                        incoming.getSexualOrientation(),
                        incoming.getNote());

                if (updated) {
                    ctx.status(200).json(Map.of("message", "Profile successfully updated"));
                } else {
                    ctx.status(500).json(Map.of("error", "Failed to update profile"));
                }
            } catch (JsonSyntaxException e) {
                System.err.println("Error parsing profile update JSON: " + e.getMessage());
                ctx.status(400).json(Map.of("error", "Invalid JSON format"));
            } catch (Exception e) {
                System.err.println("Error processing profile update: " + e.getMessage());
                e.printStackTrace();
                ctx.status(500).json(Map.of("error", "Internal server error"));
            }
        });

        // Get current user (supports both web and mobile clients)
        app.get("/user/current", ctx -> {
            // Get user ID from session (web clients)
            Integer userId = ctx.sessionAttribute("userId");
            String name = ctx.sessionAttribute("name");
            String email = ctx.sessionAttribute("email");
            
            // If no session, check for token-based auth (mobile clients)
            if (userId == null) {
                String authHeader = ctx.header("Authorization");
                if (authHeader != null && authHeader.startsWith("Bearer ")) {
                    String token = authHeader.substring(7);
                    // Look up the token in our session map
                    userId = SESSION_TOKENS.get(token);
                    if (userId != null) {
                        // Get user details for this ID
                        User user = db.getUserById(userId);
                        if (user != null) {
                            name = user.getName();
                            email = user.getEmail();
                        }
                    } else {
                        // For backward compatibility/testing, accept any token as user 1
                        userId = 1;
                        User user = db.getUserById(userId);
                        if (user != null) {
                            name = user.getName();
                            email = user.getEmail();
                        }
                    }
                }
            }
            
            if (userId == null) {
                ctx.status(401).json(Map.of("error", "Not authenticated"));
                return;
            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("user_id", userId);
            if (name != null) result.put("name", name);
            if (email != null) result.put("email", email);
            
            ctx.status(200).json(result);
        });

        // Get all posts
        app.get("/posts", ctx -> {
            Integer userId = ctx.attribute("userId");
            if (userId == null) {
                ctx.status(401).json(Map.of("error", "Unauthorized"));
                return;
            }

            ctx.status(200);
            ctx.contentType("application/json");

            ArrayList<Post> posts = db.getAllPosts(userId);
            ctx.json(posts);
        });

        // Get a specific post
        app.get("/posts/{id}", ctx -> {
            // Get the Post ID from the URL path
            int postId = Integer.parseInt(ctx.pathParam("id"));

            // Call getPost to fetch the Post
            String postJson = db.getPost(postId);

            // Set the response status and content type
            ctx.status(200); // Status 200 OK
            ctx.contentType("application/json"); // MIME type of JSON

            // Send the JSON response (either the Post or an empty JSON if not found)
            ctx.result(postJson);
        });

        // Create a new post
        app.post("/posts", ctx -> {
            Integer userId = ctx.attribute("userId");
            if (userId == null) {
                ctx.status(401).json(Map.of("error", "Unauthorized"));
                return;
            }

            Gson gson = new Gson();
            JsonObject json = gson.fromJson(ctx.body(), JsonObject.class);
            String content = json.get("PostContent").getAsString();

            if (content == null || content.trim().isEmpty()) {
                ctx.status(400).json(Map.of("error", "Post content cannot be empty"));
                return;
            }

            boolean success = db.insertPost(content, userId);

            if (success) {
                ctx.status(201).json(Map.of("message", "Post successfully added"));
            } else {
                ctx.status(500).json(Map.of("error", "Failed to add Post"));
            }
        });

        // Delete a post
        app.delete("/posts/{id}", ctx -> {
            int postId;
            try {
                postId = Integer.parseInt(ctx.pathParam("id"));
            } catch (NumberFormatException e) {
                ctx.status(400).json(Map.of("error", "Invalid Post ID"));
                return;
            }

            boolean success = db.deletePost(postId);

            if (success) {
                ctx.status(200).json(Map.of("message", "Post successfully deleted"));
            } else {
                ctx.status(404).json(Map.of("error", "Post not found"));
            }
        });

        // Add a comment
        app.post("/posts/{postId}/comments", ctx -> {
            Integer userId = ctx.attribute("userId");
            if (userId == null) {
                ctx.status(401).json(Map.of("error", "Unauthorized"));
                return;
            }

            int postId = Integer.parseInt(ctx.pathParam("postId"));
            JsonObject json = new Gson().fromJson(ctx.body(), JsonObject.class);
            String content = json.get("content").getAsString();

            if (content == null || content.trim().isEmpty()) {
                ctx.status(400).json(Map.of("error", "Comment content cannot be empty"));
                return;
            }

            boolean success = db.insertComment(content, userId, postId);
            if (success) {
                ctx.status(201).json(Map.of("message", "Comment added"));
            } else {
                ctx.status(500).json(Map.of("error", "Failed to add comment"));
            }
        });

        // Get comments for a post
        app.get("/posts/{postId}/comments", ctx -> {
            int postId = Integer.parseInt(ctx.pathParam("postId"));
            ArrayList<Comment> comments = db.getCommentsForPost(postId);
            ctx.status(200).json(comments);
        });

        // Edit a comment
        app.put("/comments/{id}", ctx -> {
            // Get userId from context
            Integer sessionUserId = ctx.sessionAttribute("userId");
            
            // If no session, check for token-based auth (mobile clients)
            if (sessionUserId == null) {
                String authHeader = ctx.header("Authorization");
                if (authHeader != null && authHeader.startsWith("Bearer ")) {
                    String token = authHeader.substring(7);
                    // Look up the token in our session map
                    sessionUserId = SESSION_TOKENS.get(token);
                    if (sessionUserId != null) {
                        System.out.println("Token auth successful for user ID: " + sessionUserId);
                    } else {
                        // For backward compatibility/testing, accept any token as user 1
                        sessionUserId = 1;
                        System.out.println("Warning: Using fallback user ID for unrecognized token");
                    }
                }
            }
            
            if (sessionUserId == null) {
                ctx.status(401).json(Map.of("error", "Unauthorized"));
                return;
            }

            int commentId = Integer.parseInt(ctx.pathParam("id"));
            JsonObject json = new Gson().fromJson(ctx.body(), JsonObject.class);
            String newContent = json.get("content").getAsString();

            // Get the comment to check ownership
            Comment comment = db.getCommentById(commentId);
            if (comment == null) {
                ctx.status(404).json(Map.of("error", "Comment not found"));
                return;
            }

            if (comment.mUserId != sessionUserId) {
                ctx.status(403).json(Map.of("error", "Forbidden: cannot edit others' comments"));
                return;
            }

            boolean success = db.updateComment(commentId, newContent);
            if (success) {
                ctx.status(200).json(Map.of("message", "Comment updated"));
            } else {
                ctx.status(500).json(Map.of("error", "Failed to update comment"));
            }
        });

        // Like a post
        app.post("/posts/{id}/like", ctx -> {
            Integer userId = ctx.attribute("userId");
            if (userId == null) {
                ctx.status(401).json(Map.of("error", "Unauthorized"));
                return;
            }

            int postId = Integer.parseInt(ctx.pathParam("id"));
            boolean isLiked = db.togglePostLike(userId, postId);

            ctx.status(200).json(Map.of("status", isLiked ? "Liked" : "Unliked"));
        });

        // Dislike a post
        app.post("/posts/{id}/dislike", ctx -> {
            Integer userId = ctx.attribute("userId");
            if (userId == null) {
                ctx.status(401).json(Map.of("error", "Unauthorized"));
                return;
            }

            int postId = Integer.parseInt(ctx.pathParam("id"));
            boolean isDisliked = db.togglePostDislike(userId, postId);

            ctx.status(200).json(Map.of("status", isDisliked ? "Disliked" : "Undisliked"));
        });

        // Web app route for authenticated users
        app.get("/app", ctx -> {
            // Instead of serving HTML, redirect to the React frontend
            ctx.redirect(FRONTEND_URL);
        });

        // Start the server
        int port = getIntFromEnv("PORT", DEFAULT_PORT_WEBSERVER);
        app.start(port);
        
        // Shutdown hook for cleanup
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            if (db != null) {
                db.disconnect();
            }
        }));
    }

    /**
     * Get an integer from an environment variable, or use a default value
     * @param envar The environment variable name
     * @param defaultVal The default value if not found
     * @return The integer value
     */
    static int getIntFromEnv(String envar, int defaultVal) {
        if (envar == null || envar.length() == 0 || System.getenv(envar.trim()) == null)
            return defaultVal;
        try (Scanner sc = new Scanner(System.getenv(envar.trim()))) {
            if (sc.hasNextInt())
                return sc.nextInt();
            else
                System.err.printf("ERROR: Could not read %s from environment, using default of %d%n", envar,
                        defaultVal);
        }
        return defaultVal;
    }
}
