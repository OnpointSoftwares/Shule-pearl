package com.shulepearl.app.domain.repository

import com.shulepearl.app.domain.model.Comment
import com.shulepearl.app.domain.model.Post
import kotlinx.coroutines.flow.Flow

interface PostRepository {
    suspend fun getFeedPosts(userId: String, lastPostId: String? = null, limit: Int = 20): List<Post>
    suspend fun getPostById(postId: String): Post?
    suspend fun getPostsByUser(userId: String, lastPostId: String? = null): List<Post>
    suspend fun getPostsByClass(classId: String, lastPostId: String? = null): List<Post>
    suspend fun getPostsByCommunity(communityId: String, lastPostId: String? = null): List<Post>
    suspend fun createPost(post: Post): Post
    suspend fun updatePost(post: Post): Post
    suspend fun deletePost(postId: String): Boolean
    suspend fun toggleLike(postId: String, userId: String): Post
    suspend fun sharePost(postId: String): Boolean
    suspend fun reportPost(postId: String, reason: String): Boolean
    suspend fun approvePost(postId: String, approverId: String): Post
    suspend fun addComment(comment: Comment): Comment
    suspend fun getComments(postId: String, lastCommentId: String? = null): List<Comment>
    suspend fun deleteComment(commentId: String): Boolean
    suspend fun toggleCommentLike(commentId: String, userId: String): Comment
    fun observePost(postId: String): Flow<Post?>
    suspend fun searchPosts(query: String, schoolId: String): List<Post>
    suspend fun getPostAnalytics(postId: String): Map<String, Any>
}
