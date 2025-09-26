package com.shulepearl.app.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.shulepearl.app.domain.model.Comment
import com.shulepearl.app.domain.model.Post
import com.shulepearl.app.domain.repository.AuthRepository
import com.shulepearl.app.domain.repository.PostRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebasePostRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val authRepository: AuthRepository
) : PostRepository {
    
    private val postsCollection = firestore.collection("posts")
    private val commentsCollection = firestore.collection("comments")
    
    override suspend fun getFeedPosts(userId: String, lastPostId: String?, limit: Int): List<Post> {
        return try {
            var query = postsCollection
                .whereEqualTo("isApproved", true)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(limit.toLong())
            
            if (lastPostId != null) {
                val lastDoc = postsCollection.document(lastPostId).get().await()
                query = query.startAfter(lastDoc)
            }
            
            val documents = query.get().await()
            documents.documents.mapNotNull { doc ->
                doc.toObject(Post::class.java)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    override suspend fun getPostById(postId: String): Post? {
        return try {
            val document = postsCollection.document(postId).get().await()
            document.toObject(Post::class.java)
        } catch (e: Exception) {
            null
        }
    }
    
    override suspend fun getPostsByUser(userId: String, lastPostId: String?): List<Post> {
        return try {
            var query = postsCollection
                .whereEqualTo("authorId", userId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(20)
            
            if (lastPostId != null) {
                val lastDoc = postsCollection.document(lastPostId).get().await()
                query = query.startAfter(lastDoc)
            }
            
            val documents = query.get().await()
            documents.documents.mapNotNull { doc ->
                doc.toObject(Post::class.java)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    override suspend fun getPostsByClass(classId: String, lastPostId: String?): List<Post> {
        return try {
            var query = postsCollection
                .whereEqualTo("classId", classId)
                .whereEqualTo("isApproved", true)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(20)
            
            if (lastPostId != null) {
                val lastDoc = postsCollection.document(lastPostId).get().await()
                query = query.startAfter(lastDoc)
            }
            
            val documents = query.get().await()
            documents.documents.mapNotNull { doc ->
                doc.toObject(Post::class.java)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    override suspend fun getPostsByCommunity(communityId: String, lastPostId: String?): List<Post> {
        return try {
            var query = postsCollection
                .whereEqualTo("communityId", communityId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(20)
            
            if (lastPostId != null) {
                val lastDoc = postsCollection.document(lastPostId).get().await()
                query = query.startAfter(lastDoc)
            }
            
            val documents = query.get().await()
            documents.documents.mapNotNull { doc ->
                doc.toObject(Post::class.java)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    override suspend fun createPost(post: Post): Post {
        return try {
            val newPost = post.copy(
                id = postsCollection.document().id,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            postsCollection.document(newPost.id).set(newPost).await()
            newPost
        } catch (e: Exception) {
            throw e
        }
    }
    
    override suspend fun updatePost(post: Post): Post {
        return try {
            val updatedPost = post.copy(updatedAt = System.currentTimeMillis())
            postsCollection.document(post.id).set(updatedPost).await()
            updatedPost
        } catch (e: Exception) {
            throw e
        }
    }
    
    override suspend fun deletePost(postId: String): Boolean {
        return try {
            postsCollection.document(postId).delete().await()
            true
        } catch (e: Exception) {
            false
        }
    }
    
    override suspend fun toggleLike(postId: String, userId: String): Post {
        return try {
            val post = getPostById(postId) ?: throw Exception("Post not found")
            
            val updatedLikes = if (post.likes.contains(userId)) {
                post.likes - userId
            } else {
                post.likes + userId
            }
            
            val updatedPost = post.copy(
                likes = updatedLikes,
                updatedAt = System.currentTimeMillis()
            )
            
            postsCollection.document(postId).set(updatedPost).await()
            updatedPost
        } catch (e: Exception) {
            throw e
        }
    }
    
    override suspend fun sharePost(postId: String): Boolean {
        return try {
            postsCollection.document(postId)
                .update("shares", com.google.firebase.firestore.FieldValue.increment(1))
                .await()
            true
        } catch (e: Exception) {
            false
        }
    }
    
    override suspend fun reportPost(postId: String, reason: String): Boolean {
        return try {
            val reportData = mapOf(
                "postId" to postId,
                "reason" to reason,
                "reportedBy" to authRepository.getCurrentUserId(),
                "reportedAt" to System.currentTimeMillis()
            )
            firestore.collection("reports").add(reportData).await()
            true
        } catch (e: Exception) {
            false
        }
    }
    
    override suspend fun approvePost(postId: String, approverId: String): Post {
        return try {
            val post = getPostById(postId) ?: throw Exception("Post not found")
            val updatedPost = post.copy(
                isApproved = true,
                approvedBy = approverId,
                updatedAt = System.currentTimeMillis()
            )
            postsCollection.document(postId).set(updatedPost).await()
            updatedPost
        } catch (e: Exception) {
            throw e
        }
    }
    
    override suspend fun addComment(comment: Comment): Comment {
        return try {
            val newComment = comment.copy(
                id = commentsCollection.document().id,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )
            commentsCollection.document(newComment.id).set(newComment).await()
            newComment
        } catch (e: Exception) {
            throw e
        }
    }
    
    override suspend fun getComments(postId: String, lastCommentId: String?): List<Comment> {
        return try {
            var query = commentsCollection
                .whereEqualTo("postId", postId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(20)
            
            if (lastCommentId != null) {
                val lastDoc = commentsCollection.document(lastCommentId).get().await()
                query = query.startAfter(lastDoc)
            }
            
            val documents = query.get().await()
            documents.documents.mapNotNull { doc ->
                doc.toObject(Comment::class.java)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    override suspend fun deleteComment(commentId: String): Boolean {
        return try {
            commentsCollection.document(commentId).delete().await()
            true
        } catch (e: Exception) {
            false
        }
    }
    
    override suspend fun toggleCommentLike(commentId: String, userId: String): Comment {
        return try {
            val document = commentsCollection.document(commentId).get().await()
            val comment = document.toObject(Comment::class.java) ?: throw Exception("Comment not found")
            
            val updatedLikes = if (comment.likes.contains(userId)) {
                comment.likes - userId
            } else {
                comment.likes + userId
            }
            
            val updatedComment = comment.copy(
                likes = updatedLikes,
                updatedAt = System.currentTimeMillis()
            )
            
            commentsCollection.document(commentId).set(updatedComment).await()
            updatedComment
        } catch (e: Exception) {
            throw e
        }
    }
    
    override fun observePost(postId: String): Flow<Post?> = flow {
        try {
            postsCollection.document(postId)
                .addSnapshotListener { snapshot, error ->
                    if (error == null && snapshot != null) {
                        val post = snapshot.toObject(Post::class.java)
                        // Note: In a real implementation, you'd use callbackFlow
                    }
                }
        } catch (e: Exception) {
            emit(null)
        }
    }
    
    override suspend fun searchPosts(query: String, schoolId: String): List<Post> {
        return try {
            val documents = postsCollection
                .whereEqualTo("schoolId", schoolId)
                .whereEqualTo("isApproved", true)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()
            
            documents.documents.mapNotNull { doc ->
                doc.toObject(Post::class.java)
            }.filter { post ->
                post.caption.contains(query, ignoreCase = true) ||
                post.authorDisplayName.contains(query, ignoreCase = true) ||
                post.location.contains(query, ignoreCase = true)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    override suspend fun getPostAnalytics(postId: String): Map<String, Any> {
        return try {
            val post = getPostById(postId) ?: return emptyMap()
            
            mapOf(
                "likes" to post.likes.size,
                "comments" to post.comments.size,
                "shares" to post.shares,
                "views" to post.views,
                "engagement_rate" to calculateEngagementRate(post)
            )
        } catch (e: Exception) {
            emptyMap()
        }
    }
    
    private fun calculateEngagementRate(post: Post): Double {
        val totalEngagement = post.likes.size + post.comments.size + post.shares
        return if (post.views > 0) {
            (totalEngagement.toDouble() / post.views) * 100
        } else 0.0
    }
}
