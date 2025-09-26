package com.shulepearl.app.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.shulepearl.app.domain.model.Post
import com.shulepearl.app.presentation.theme.ShulePearlPrimary
import com.shulepearl.app.presentation.theme.TextSecondary

@Composable
fun PostCard(
    post: Post,
    currentUserId: String,
    onLikeClick: (String) -> Unit,
    onCommentClick: (String) -> Unit,
    onShareClick: (String) -> Unit,
    onUserClick: (String) -> Unit,
    onPostClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var isLiked by remember { mutableStateOf(post.likes.contains(currentUserId)) }
    val likeCount = post.likes.size
    
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onPostClick(post.id) },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(0.dp) // Instagram-like sharp corners
    ) {
        Column {
            // Header with profile info
            PostHeader(
                authorProfileImageUrl = post.authorProfileImageUrl,
                authorDisplayName = post.authorDisplayName,
                authorUsername = post.authorUsername,
                location = post.location,
                onUserClick = { onUserClick(post.authorId) },
                onMoreClick = { /* TODO: Show options menu */ }
            )
            
            // Media content
            if (post.mediaUrls.isNotEmpty()) {
                PostMedia(
                    mediaUrl = post.mediaUrls.first(), // For now, show first image
                    contentDescription = post.caption
                )
            }
            
            // Action buttons (like, comment, share)
            PostActions(
                isLiked = isLiked,
                onLikeClick = {
                    isLiked = !isLiked
                    onLikeClick(post.id)
                },
                onCommentClick = { onCommentClick(post.id) },
                onShareClick = { onShareClick(post.id) }
            )
            
            // Like count and caption
            PostContent(
                likeCount = likeCount,
                authorUsername = post.authorUsername,
                caption = post.caption,
                commentCount = post.comments.size,
                timeAgo = formatTimeAgo(post.createdAt),
                onViewCommentsClick = { onCommentClick(post.id) }
            )
        }
    }
}

@Composable
private fun PostHeader(
    authorProfileImageUrl: String,
    authorDisplayName: String,
    authorUsername: String,
    location: String,
    onUserClick: () -> Unit,
    onMoreClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Profile picture
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(authorProfileImageUrl)
                .crossfade(true)
                .build(),
            contentDescription = "Profile picture",
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .clickable { onUserClick() },
            contentScale = ContentScale.Crop
        )
        
        Spacer(modifier = Modifier.width(12.dp))
        
        // User info
        Column(
            modifier = Modifier
                .weight(1f)
                .clickable { onUserClick() }
        ) {
            Text(
                text = authorUsername,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (location.isNotEmpty()) {
                Text(
                    text = location,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
        
        // More options
        IconButton(onClick = onMoreClick) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = "More options",
                tint = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun PostMedia(
    mediaUrl: String,
    contentDescription: String
) {
    AsyncImage(
        model = ImageRequest.Builder(LocalContext.current)
            .data(mediaUrl)
            .crossfade(true)
            .build(),
        contentDescription = contentDescription,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f), // Square aspect ratio like Instagram
        contentScale = ContentScale.Crop
    )
}

@Composable
private fun PostActions(
    isLiked: Boolean,
    onLikeClick: () -> Unit,
    onCommentClick: () -> Unit,
    onShareClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Like button
        IconButton(onClick = onLikeClick) {
            Icon(
                imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                contentDescription = if (isLiked) "Unlike" else "Like",
                tint = if (isLiked) Color.Red else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(24.dp)
            )
        }
        
        // Comment button
        IconButton(onClick = onCommentClick) {
            Icon(
                imageVector = Icons.Outlined.ChatBubbleOutline,
                contentDescription = "Comment",
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(24.dp)
            )
        }
        
        // Share button
        IconButton(onClick = onShareClick) {
            Icon(
                imageVector = Icons.Default.Send,
                contentDescription = "Share",
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(24.dp)
            )
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        // Bookmark button
        IconButton(onClick = { /* TODO: Implement bookmark */ }) {
            Icon(
                imageVector = Icons.Outlined.BookmarkBorder,
                contentDescription = "Save",
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun PostContent(
    likeCount: Int,
    authorUsername: String,
    caption: String,
    commentCount: Int,
    timeAgo: String,
    onViewCommentsClick: () -> Unit
) {
    Column(
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        // Like count
        if (likeCount > 0) {
            Text(
                text = "$likeCount likes",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
        }
        
        // Caption
        if (caption.isNotEmpty()) {
            Row {
                Text(
                    text = authorUsername,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = caption,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
        
        // View comments
        if (commentCount > 0) {
            Text(
                text = "View all $commentCount comments",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                modifier = Modifier.clickable { onViewCommentsClick() }
            )
            Spacer(modifier = Modifier.height(4.dp))
        }
        
        // Time ago
        Text(
            text = timeAgo,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        
        Spacer(modifier = Modifier.height(12.dp))
    }
}

private fun formatTimeAgo(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    
    return when {
        diff < 60_000 -> "now"
        diff < 3600_000 -> "${diff / 60_000}m"
        diff < 86400_000 -> "${diff / 3600_000}h"
        diff < 604800_000 -> "${diff / 86400_000}d"
        else -> "${diff / 604800_000}w"
    }
}
