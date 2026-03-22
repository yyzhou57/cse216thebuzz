import 'dart:convert';
import 'package:flutter/material.dart';
import 'package:google_sign_in/google_sign_in.dart';
import 'package:http/http.dart' as http;

// Backend configuration class to manage the backend URL
class BackendConfig {
  static const String backendUrl =
      'https://team-skibidihawks.dokku.cse.lehigh.edu';
}

void main() {
  runApp(const SkibidiHawksApp());
}

class SkibidiHawksApp extends StatelessWidget {
  const SkibidiHawksApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'SkibidiHawks',
      theme: ThemeData(
        primarySwatch: Colors.blue,
      ),
      home: const AuthPage(),
    );
  }
}

class AuthPage extends StatefulWidget {
  const AuthPage({super.key});

  @override
  State<AuthPage> createState() => _AuthPageState();
}

class _AuthPageState extends State<AuthPage> {
  final GoogleSignIn _googleSignIn = GoogleSignIn(
    serverClientId:
        '236728153668-dv4t7eovg61h53lj0487o8esh7hiatan.apps.googleusercontent.com',
    scopes: ['email', 'profile', 'openid'],
  );

  String? sessionToken;
  int? userId;
  String? userEmail;
  String? userName;
  bool isLoading = false;
  int currentIndex = 0;
  final TextEditingController _contentController = TextEditingController();
  final Map<int, TextEditingController> _commentControllers = {};

  // Function to make API requests with authentication
  Future<http.Response> makeApiRequest(
    String endpoint, {
    String method = 'GET',
    Map<String, dynamic>? body,
  }) async {
    // Add extensive logging for debugging
    print('Making API request to: ${BackendConfig.backendUrl}$endpoint');
    print('Method: $method');
    if (body != null) {
      print('Request body: ${jsonEncode(body)}');
    }

    final headers = {
      'Content-Type': 'application/json',
    };

    // Add auth token if available
    if (sessionToken != null) {
      headers['Authorization'] = 'Bearer $sessionToken';
      print(
          'Using session token: ${sessionToken!.substring(0, Math.min(8, sessionToken!.length))}...');
    } else {
      print('No session token available');
    }

    http.Response response;

    try {
      if (method == 'GET') {
        response = await http.get(
          Uri.parse('${BackendConfig.backendUrl}$endpoint'),
          headers: headers,
        );
      } else if (method == 'POST') {
        response = await http.post(
          Uri.parse('${BackendConfig.backendUrl}$endpoint'),
          headers: headers,
          body: body != null ? jsonEncode(body) : null,
        );
      } else if (method == 'PUT') {
        response = await http.put(
          Uri.parse('${BackendConfig.backendUrl}$endpoint'),
          headers: headers,
          body: body != null ? jsonEncode(body) : null,
        );
      } else if (method == 'DELETE') {
        response = await http.delete(
          Uri.parse('${BackendConfig.backendUrl}$endpoint'),
          headers: headers,
        );
      } else {
        throw Exception('Unsupported method: $method');
      }

      // Log the response for debugging
      print('Response status: ${response.statusCode}');
      print(
          'Response body: ${response.body.substring(0, Math.min(200, response.body.length))}${response.body.length > 200 ? "..." : ""}');

      return response;
    } catch (e) {
      print('Error making API request: $e');
      rethrow;
    }
  }

  // Function to verify backend connection
  Future<void> verifyBackendConnection() async {
    try {
      final response =
          await http.get(Uri.parse('${BackendConfig.backendUrl}/'));
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
            content:
                Text('Backend connection successful: ${response.statusCode}')),
      );
    } catch (e) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('Error connecting to backend: $e')),
      );
    }
  }

  Future<void> signInWithGoogle() async {
    setState(() {
      isLoading = true;
    });

    try {
      final GoogleSignInAccount? googleUser = await _googleSignIn.signIn();

      if (googleUser == null) {
        setState(() {
          isLoading = false;
        });
        return;
      }

      final GoogleSignInAuthentication googleAuth =
          await googleUser.authentication;

      // Send the ID token to our backend
      final response = await http.post(
        Uri.parse('${BackendConfig.backendUrl}/auth/google'),
        headers: {'Content-Type': 'application/json'},
        body: jsonEncode({'idToken': googleAuth.idToken}),
      );

      if (response.statusCode == 200) {
        final data = jsonDecode(response.body);
        setState(() {
          sessionToken = data['sessionToken'];
          userId = data['userId'];
          userEmail = data['email'];
          userName = data['name'];
        });

        print(
            'Login successful! Token: ${sessionToken?.substring(0, Math.min(8, sessionToken?.length ?? 0))}... User ID: $userId');
      } else {
        throw Exception(
            'Failed to authenticate with backend: ${response.body}');
      }
    } catch (e) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('Sign-in failed: ${e.toString()}')),
      );
    } finally {
      setState(() {
        isLoading = false;
      });
    }
  }

  Future<void> signOut() async {
    await _googleSignIn.signOut();
    setState(() {
      sessionToken = null;
      userId = null;
      userEmail = null;
      userName = null;
      currentIndex = 0;
    });
  }

  Future<Map<String, dynamic>?> fetchUserProfile() async {
    if (userId == null) return null;

    try {
      final response = await makeApiRequest('/profile/$userId');
      if (response.statusCode == 200) {
        return jsonDecode(response.body);
      }
    } catch (e) {
      print('Error fetching profile: $e');
    }
    return null;
  }

  Future<void> updateProfile(Map<String, dynamic> profile) async {
    if (userId == null) return;

    try {
      final response = await makeApiRequest(
        '/profile/$userId',
        method: 'PUT',
        body: profile,
      );

      if (response.statusCode == 200) {
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(content: Text('Profile updated successfully')),
        );
      } else {
        throw Exception('Failed to update profile: ${response.body}');
      }
    } catch (e) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('Failed to update profile: $e')),
      );
    }
  }

  Future<List<dynamic>> fetchPosts() async {
    try {
      // Log the raw API response for debugging
      final response = await makeApiRequest('/posts');
      print('FULL RAW POSTS RESPONSE: ${response.body}');

      if (response.statusCode == 200) {
        // Parse the JSON response
        final List<dynamic> posts = jsonDecode(response.body);

        // Log the structure of the first post if available
        if (posts.isNotEmpty) {
          print('First post structure: ${posts[0].keys.join(', ')}');
          print('First post content: ${posts[0]}');
        }

        return posts;
      } else {
        print('Failed to fetch posts: ${response.statusCode}');
        return [];
      }
    } catch (e) {
      print('Error fetching posts: $e');
      return [];
    }
  }

  Future<List<dynamic>> fetchComments(int postId) async {
    try {
      final response = await makeApiRequest('/posts/$postId/comments');
      print('COMMENTS FOR POST $postId: ${response.body}');

      if (response.statusCode == 200) {
        return jsonDecode(response.body);
      } else {
        print('Failed to fetch comments: ${response.statusCode}');
        return [];
      }
    } catch (e) {
      print('Error fetching comments: $e');
      return [];
    }
  }

  Future<void> createPost() async {
    if (sessionToken == null) return;

    try {
      final response = await makeApiRequest(
        '/posts',
        method: 'POST',
        body: {'PostContent': _contentController.text},
      );

      if (response.statusCode == 201) {
        _contentController.clear();
        setState(() {});
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(content: Text('Post created successfully')),
        );
      } else {
        throw Exception('Failed to create post: ${response.body}');
      }
    } catch (e) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('Failed to create post: $e')),
      );
    }
  }

  Future<void> deletePost(dynamic postId) async {
    if (sessionToken == null) return;

    try {
      print('Attempting to delete post with ID: $postId');
      final response = await makeApiRequest(
        '/posts/$postId',
        method: 'DELETE',
      );

      print('Delete post response status: ${response.statusCode}');
      print('Delete post response body: ${response.body}');

      if (response.statusCode >= 200 && response.statusCode < 300) {
        setState(() {});
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(content: Text('Post deleted successfully')),
        );
        // Refresh posts after deletion
        await fetchPosts();
      } else {
        throw Exception(
            'Failed to delete post: Status ${response.statusCode}, Response: ${response.body}');
      }
    } catch (e) {
      print('Error deleting post: $e');
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('Failed to delete post: $e')),
      );
    }
  }

  Future<void> editComment(dynamic commentId, String content) async {
    if (sessionToken == null || content.trim().isEmpty) return;

    try {
      final response = await makeApiRequest(
        '/comments/$commentId',
        method: 'PUT',
        body: {'content': content.trim()},
      );

      if (response.statusCode == 200) {
        setState(() {});
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(content: Text('Comment updated successfully')),
        );
      } else {
        throw Exception('Failed to update comment: ${response.body}');
      }
    } catch (e) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('Failed to update comment: $e')),
      );
    }
  }

  Future<void> likePost(dynamic postId) async {
    if (sessionToken == null) return;

    try {
      print('Liking post: $postId');
      final response = await makeApiRequest(
        '/posts/$postId/like',
        method: 'POST',
      );

      print('Like response: ${response.body}');

      if (response.statusCode == 200) {
        setState(() {});
      } else {
        throw Exception('Failed to like post: ${response.body}');
      }
    } catch (e) {
      print('Error liking post: $e');
    }
  }

  Future<void> dislikePost(dynamic postId) async {
    if (sessionToken == null) return;

    try {
      print('Disliking post: $postId');
      final response = await makeApiRequest(
        '/posts/$postId/dislike',
        method: 'POST',
      );

      print('Dislike response: ${response.body}');

      if (response.statusCode == 200) {
        setState(() {});
      } else {
        throw Exception('Failed to dislike post: ${response.body}');
      }
    } catch (e) {
      print('Error disliking post: $e');
    }
  }

  Future<void> addComment(dynamic postId, String content) async {
    if (sessionToken == null || content.trim().isEmpty) return;

    try {
      final response = await makeApiRequest(
        '/posts/$postId/comments',
        method: 'POST',
        body: {'content': content.trim()},
      );

      if (response.statusCode == 201) {
        _commentControllers[postId]?.clear();
        setState(() {});
      } else {
        throw Exception('Failed to add comment: ${response.body}');
      }
    } catch (e) {
      print('Error adding comment: $e');
    }
  }

  // Debug function to inspect a post and show all fields
  void _debugPostStructure(BuildContext context) {
    TextEditingController postIdController = TextEditingController();

    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        title: Text('Debug Specific Post'),
        content: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            TextField(
              controller: postIdController,
              decoration: InputDecoration(labelText: 'Post ID'),
              keyboardType: TextInputType.number,
            ),
          ],
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(context),
            child: Text('Cancel'),
          ),
          TextButton(
            onPressed: () async {
              Navigator.pop(context);
              if (postIdController.text.isNotEmpty) {
                try {
                  final postId = int.parse(postIdController.text);

                  // Get post details
                  final postResponse = await makeApiRequest('/posts/$postId');
                  if (postResponse.statusCode == 200) {
                    final post = jsonDecode(postResponse.body);

                    // Get comments for this post
                    final commentsResponse =
                        await makeApiRequest('/posts/$postId/comments');
                    final comments = commentsResponse.statusCode == 200
                        ? jsonDecode(commentsResponse.body)
                        : [];

                    // Show all fields in a dialog
                    showDialog(
                      context: context,
                      builder: (context) => AlertDialog(
                        title: Text('Post ID: $postId'),
                        content: SingleChildScrollView(
                          child: Column(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            mainAxisSize: MainAxisSize.min,
                            children: [
                              Text('POST DATA:',
                                  style:
                                      TextStyle(fontWeight: FontWeight.bold)),
                              Text(const JsonEncoder.withIndent('  ')
                                  .convert(post)),
                              SizedBox(height: 20),
                              Text('COMMENTS:',
                                  style:
                                      TextStyle(fontWeight: FontWeight.bold)),
                              Text(const JsonEncoder.withIndent('  ')
                                  .convert(comments)),
                            ],
                          ),
                        ),
                        actions: [
                          TextButton(
                            onPressed: () => Navigator.pop(context),
                            child: Text('Close'),
                          ),
                        ],
                      ),
                    );
                  } else {
                    ScaffoldMessenger.of(context).showSnackBar(
                      SnackBar(
                          content: Text(
                              'Failed to get post: ${postResponse.statusCode}')),
                    );
                  }
                } catch (e) {
                  ScaffoldMessenger.of(context).showSnackBar(
                    SnackBar(content: Text('Error: $e')),
                  );
                }
              }
            },
            child: Text('Debug'),
          ),
        ],
      ),
    );
  }

  void _showDeletePostConfirmation(BuildContext context, dynamic postId) {
    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        title: Text('Delete Post'),
        content: Text('Are you sure you want to delete this post?'),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(context),
            child: Text('Cancel'),
          ),
          TextButton(
            onPressed: () {
              Navigator.pop(context);
              deletePost(postId);
            },
            child: Text('Delete', style: TextStyle(color: Colors.red)),
          ),
        ],
      ),
    );
  }

  void _showEditCommentDialog(
      BuildContext context, dynamic commentId, String initialContent) {
    final TextEditingController controller =
        TextEditingController(text: initialContent);

    showDialog(
      context: context,
      builder: (context) => AlertDialog(
        title: Text('Edit Comment'),
        content: TextField(
          controller: controller,
          decoration: InputDecoration(
            hintText: 'Enter your updated comment',
          ),
          maxLines: 3,
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(context),
            child: Text('Cancel'),
          ),
          TextButton(
            onPressed: () {
              Navigator.pop(context);
              if (controller.text.trim().isNotEmpty) {
                editComment(commentId, controller.text);
              }
            },
            child: Text('Save'),
          ),
        ],
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: Text('SkibidiHawks'),
        actions: sessionToken != null
            ? [
                IconButton(
                  icon: const Icon(Icons.person),
                  onPressed: () => setState(() => currentIndex = 1),
                ),
                IconButton(
                  icon: const Icon(Icons.logout),
                  onPressed: signOut,
                ),
              ]
            : null,
      ),
      body: sessionToken == null
          ? Center(
              child: Column(
                mainAxisAlignment: MainAxisAlignment.center,
                children: [
                  if (isLoading)
                    const CircularProgressIndicator()
                  else
                    ElevatedButton.icon(
                      onPressed: signInWithGoogle,
                      icon: const Icon(Icons.login),
                      label: const Text('Sign in with Google'),
                    ),
                  SizedBox(height: 20),
                  Text('Backend URL: ${BackendConfig.backendUrl}'),
                  SizedBox(height: 10),
                  ElevatedButton(
                    onPressed: verifyBackendConnection,
                    child: Text('Verify Backend Connection'),
                  ),
                ],
              ),
            )
          : IndexedStack(
              index: currentIndex,
              children: [
                Column(
                  children: [
                    // Debug panel
                    Container(
                      color: Colors.amber.shade100,
                      padding: EdgeInsets.all(8),
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Text('DEBUG PANEL',
                              style: TextStyle(fontWeight: FontWeight.bold)),
                          Row(
                            children: [
                              ElevatedButton(
                                onPressed: () {
                                  fetchPosts().then((posts) {
                                    showDialog(
                                      context: context,
                                      builder: (context) => AlertDialog(
                                        title: Text('Posts Debug Info'),
                                        content: Text(
                                            'Found ${posts.length} posts. Check console logs for details.'),
                                        actions: [
                                          TextButton(
                                            onPressed: () =>
                                                Navigator.pop(context),
                                            child: Text('Close'),
                                          ),
                                        ],
                                      ),
                                    );
                                  });
                                },
                                child: Text('Inspect Posts'),
                              ),
                              SizedBox(width: 8),
                              ElevatedButton(
                                onPressed: () => _debugPostStructure(context),
                                child: Text('Debug Specific Post'),
                              ),
                              SizedBox(width: 8),
                              ElevatedButton(
                                onPressed: () {
                                  fetchPosts().then((posts) {
                                    if (posts.isEmpty) {
                                      ScaffoldMessenger.of(context)
                                          .showSnackBar(
                                        SnackBar(
                                            content: Text('No posts found')),
                                      );
                                      return;
                                    }

                                    final post = posts.first;
                                    final allFields =
                                        Map<String, dynamic>.from(post);

                                    showDialog(
                                      context: context,
                                      builder: (context) => AlertDialog(
                                        title: Text('All Fields in Post'),
                                        content: SingleChildScrollView(
                                          child: Column(
                                            crossAxisAlignment:
                                                CrossAxisAlignment.start,
                                            mainAxisSize: MainAxisSize.min,
                                            children: [
                                              Text('POST KEYS:'),
                                              Text(allFields.keys.join(', ')),
                                              SizedBox(height: 20),
                                              Text('COMPLETE RAW POST:'),
                                              Text(const JsonEncoder.withIndent(
                                                      '  ')
                                                  .convert(allFields)),
                                            ],
                                          ),
                                        ),
                                        actions: [
                                          TextButton(
                                            onPressed: () =>
                                                Navigator.pop(context),
                                            child: Text('Close'),
                                          ),
                                        ],
                                      ),
                                    );
                                  });
                                },
                                child: Text('Show All Fields'),
                              ),
                            ],
                          ),
                        ],
                      ),
                    ),
                    Padding(
                      padding: const EdgeInsets.all(16.0),
                      child: Column(
                        children: [
                          TextField(
                            controller: _contentController,
                            decoration: const InputDecoration(
                                labelText: 'Post Content'),
                          ),
                          ElevatedButton(
                            onPressed: createPost,
                            child: const Text('Create Post'),
                          ),
                        ],
                      ),
                    ),
                    Expanded(
                      child: FutureBuilder<List<dynamic>>(
                        future: fetchPosts(),
                        builder: (context, snapshot) {
                          if (snapshot.connectionState ==
                              ConnectionState.waiting) {
                            return const Center(
                                child: CircularProgressIndicator());
                          }
                          if (snapshot.hasError) {
                            return Center(
                                child: Text(
                                    'Error loading posts: ${snapshot.error}'));
                          }
                          if (!snapshot.hasData || snapshot.data!.isEmpty) {
                            return Center(child: Text('No posts available'));
                          }

                          final posts = snapshot.data!;
                          return ListView.builder(
                            itemCount: posts.length,
                            itemBuilder: (context, index) {
                              final post = posts[index];

                              // Try to extract data using various field names
                              dynamic postId =
                                  post['mId'] ?? post['id'] ?? 'Unknown ID';
                              dynamic content =
                                  post['mContent'] ?? post['content'] ?? '';
                              dynamic likeCount = post['mNumLikes'] ??
                                  post['mLikes'] ??
                                  post['likes'] ??
                                  0;
                              dynamic dislikeCount = post['mNumDislikes'] ??
                                  post['mDislikes'] ??
                                  post['dislikes'] ??
                                  0;
                              dynamic timestamp = post['mTimestamp'] ??
                                  post['timestamp'] ??
                                  post['created_at'] ??
                                  '';

                              // Get post user ID to check if current user is the owner
                              dynamic postUserId =
                                  post['mUserId'] ?? post['userId'] ?? -1;
                              bool isPostOwner =
                                  postUserId.toString() == userId.toString();

                              // Extract user info - might be nested
                              dynamic username = 'Unknown';
                              try {
                                username = post['mAuthorName'] ??
                                    post['authorName'] ??
                                    'Unknown';
                                if (username == 'Unknown' &&
                                    post['mUser'] != null) {
                                  username = post['mUser']['mName'] ??
                                      post['mUser']['name'] ??
                                      'Unknown';
                                } else if (username == 'Unknown' &&
                                    post['user'] != null) {
                                  username = post['user']['name'] ?? 'Unknown';
                                }
                              } catch (e) {
                                print('Error extracting username: $e');
                              }

                              print(
                                  'Post $postId - Like count: $likeCount, Dislike count: $dislikeCount');

                              _commentControllers.putIfAbsent(
                                  postId, () => TextEditingController());

                              return Card(
                                margin: const EdgeInsets.all(8),
                                child: Padding(
                                  padding: const EdgeInsets.all(8),
                                  child: Column(
                                    crossAxisAlignment:
                                        CrossAxisAlignment.start,
                                    children: [
                                      Text('By: $username',
                                          style: TextStyle(
                                              fontWeight: FontWeight.bold,
                                              color: Colors.blue)),
                                      Padding(
                                        padding: const EdgeInsets.symmetric(
                                            vertical: 8.0),
                                        child: Text('$content',
                                            style: TextStyle(fontSize: 16)),
                                      ),
                                      Text('Posted: $timestamp',
                                          style: TextStyle(
                                              color: Colors.grey,
                                              fontSize: 12)),
                                      Row(
                                        children: [
                                          IconButton(
                                            icon: const Icon(Icons.thumb_up),
                                            onPressed: () => likePost(postId),
                                          ),
                                          Text('$likeCount'),
                                          IconButton(
                                            icon: const Icon(Icons.thumb_down),
                                            onPressed: () =>
                                                dislikePost(postId),
                                          ),
                                          Text('$dislikeCount'),
                                          if (isPostOwner)
                                            IconButton(
                                              icon: const Icon(Icons.delete,
                                                  color: Colors.red),
                                              onPressed: () =>
                                                  _showDeletePostConfirmation(
                                                      context, postId),
                                            ),
                                        ],
                                      ),
                                      FutureBuilder<List<dynamic>>(
                                        future: fetchComments(postId),
                                        builder: (context, commentSnapshot) {
                                          if (commentSnapshot.connectionState ==
                                              ConnectionState.waiting) {
                                            return const Center(
                                                child: Text(
                                                    'Loading comments...'));
                                          }
                                          if (commentSnapshot.hasError) {
                                            return Text(
                                                'Error loading comments: ${commentSnapshot.error}');
                                          }
                                          if (!commentSnapshot.hasData ||
                                              commentSnapshot.data!.isEmpty) {
                                            return const Text(
                                                'No comments yet');
                                          }

                                          final comments =
                                              commentSnapshot.data!;
                                          return Column(
                                            crossAxisAlignment:
                                                CrossAxisAlignment.start,
                                            children: [
                                              Padding(
                                                padding: const EdgeInsets.only(
                                                    top: 8.0, bottom: 4.0),
                                                child: Text('Comments:',
                                                    style: TextStyle(
                                                        fontWeight:
                                                            FontWeight.bold)),
                                              ),
                                              ...comments.map((comment) {
                                                try {
                                                  // Try all possible field names for comment data
                                                  dynamic commentId =
                                                      comment['mId'] ??
                                                          comment['id'] ??
                                                          'Unknown';
                                                  dynamic commentContent =
                                                      comment['mContent'] ??
                                                          comment['content'] ??
                                                          '';
                                                  dynamic commentTimestamp =
                                                      comment['mTimestamp'] ??
                                                          comment[
                                                              'timestamp'] ??
                                                          comment[
                                                              'created_at'] ??
                                                          '';

                                                  // Get comment user ID to check if current user is the owner
                                                  dynamic commentUserId =
                                                      comment['mUserId'] ??
                                                          comment['userId'] ??
                                                          -1;
                                                  bool isCommentOwner =
                                                      commentUserId
                                                              .toString() ==
                                                          userId.toString();

                                                  // Extract comment author name
                                                  dynamic commentAuthor =
                                                      'Unknown';
                                                  try {
                                                    commentAuthor = comment[
                                                            'mAuthorName'] ??
                                                        comment['authorName'] ??
                                                        'Unknown';
                                                  } catch (e) {
                                                    print(
                                                        'Error extracting comment author: $e');
                                                  }

                                                  print(
                                                      'Comment $commentId - Content: $commentContent');

                                                  return ListTile(
                                                    dense: true,
                                                    title: Row(
                                                      children: [
                                                        Text(commentAuthor,
                                                            style: TextStyle(
                                                                fontWeight:
                                                                    FontWeight
                                                                        .bold,
                                                                fontSize: 12,
                                                                color: Colors
                                                                    .blue)),
                                                        SizedBox(width: 8),
                                                        Expanded(
                                                            child: Text(
                                                                commentContent
                                                                    .toString())),
                                                        if (isCommentOwner)
                                                          IconButton(
                                                            icon: const Icon(
                                                                Icons.edit,
                                                                size: 16),
                                                            constraints:
                                                                BoxConstraints(),
                                                            padding:
                                                                EdgeInsets.zero,
                                                            onPressed: () =>
                                                                _showEditCommentDialog(
                                                              context,
                                                              commentId,
                                                              commentContent
                                                                  .toString(),
                                                            ),
                                                          ),
                                                      ],
                                                    ),
                                                    subtitle: Text(
                                                        '$commentTimestamp',
                                                        style: TextStyle(
                                                            fontSize: 11)),
                                                  );
                                                } catch (e) {
                                                  return Text(
                                                      'Error displaying comment: $e');
                                                }
                                              }).toList(),
                                              Padding(
                                                padding:
                                                    const EdgeInsets.symmetric(
                                                        horizontal: 8.0),
                                                child: TextField(
                                                  controller:
                                                      _commentControllers[
                                                          postId],
                                                  decoration:
                                                      const InputDecoration(
                                                    labelText:
                                                        'Add a comment...',
                                                    isDense: true,
                                                  ),
                                                  onSubmitted: (value) =>
                                                      addComment(postId, value),
                                                ),
                                              ),
                                            ],
                                          );
                                        },
                                      ),
                                    ],
                                  ),
                                ),
                              );
                            },
                          );
                        },
                      ),
                    ),
                  ],
                ),
                FutureBuilder<Map<String, dynamic>?>(
                  future: fetchUserProfile(),
                  builder: (context, snapshot) {
                    if (snapshot.connectionState == ConnectionState.waiting) {
                      return const Center(child: CircularProgressIndicator());
                    }
                    if (snapshot.hasError) {
                      return Center(
                          child:
                              Text('Error loading profile: ${snapshot.error}'));
                    }
                    if (snapshot.data == null) {
                      return const Center(child: Text('Profile not available'));
                    }

                    final profile = Map<String, dynamic>.from(snapshot.data!);

                    // Create a mutable copy for editing
                    final editableProfile = {
                      'name': profile['mName'] ?? profile['name'] ?? '',
                      'email': profile['mEmail'] ?? profile['email'] ?? '',
                      'genderIdentity': profile['mGenderIdentity'] ??
                          profile['genderIdentity'] ??
                          '',
                      'sexualOrientation': profile['mSexualOrientation'] ??
                          profile['sexualOrientation'] ??
                          '',
                      'note': profile['mNote'] ?? profile['note'] ?? '',
                    };

                    return Padding(
                      padding: const EdgeInsets.all(16.0),
                      child: ListView(
                        children: [
                          TextFormField(
                            initialValue: editableProfile['name'],
                            onChanged: (value) =>
                                editableProfile['name'] = value,
                            decoration:
                                const InputDecoration(labelText: 'Name'),
                          ),
                          TextFormField(
                            initialValue: editableProfile['email'],
                            enabled: false, // Email shouldn't be editable
                            decoration:
                                const InputDecoration(labelText: 'Email'),
                          ),
                          TextFormField(
                            initialValue: editableProfile['genderIdentity'],
                            onChanged: (value) =>
                                editableProfile['genderIdentity'] = value,
                            decoration: const InputDecoration(
                                labelText: 'Gender Identity'),
                          ),
                          TextFormField(
                            initialValue: editableProfile['sexualOrientation'],
                            onChanged: (value) =>
                                editableProfile['sexualOrientation'] = value,
                            decoration: const InputDecoration(
                                labelText: 'Sexual Orientation'),
                          ),
                          TextFormField(
                            initialValue: editableProfile['note'],
                            onChanged: (value) =>
                                editableProfile['note'] = value,
                            decoration:
                                const InputDecoration(labelText: 'Note'),
                          ),
                          ElevatedButton(
                            onPressed: () => updateProfile(editableProfile),
                            child: const Text('Update Profile'),
                          ),
                          ElevatedButton(
                            onPressed: () => setState(() => currentIndex = 0),
                            child: const Text('Back to Feed'),
                          ),
                        ],
                      ),
                    );
                  },
                ),
              ],
            ),
    );
  }
}

// Simple Math utility class for min operations
class Math {
  static int min(int a, int b) {
    return a < b ? a : b;
  }
}
