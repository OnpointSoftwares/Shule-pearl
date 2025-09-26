package com.shulepearl.app.presentation.feed

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.shulepearl.app.presentation.components.PostCard
import com.shulepearl.app.presentation.components.StoriesRow
import com.shulepearl.app.presentation.navigation.Screen
import com.shulepearl.app.presentation.theme.ShulePearlPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(
    navController: NavController,
    viewModel: FeedViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate(Screen.CreatePost.route) },
                containerColor = ShulePearlPrimary,
                contentColor = Color.White
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Create Post"
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
        // Top App Bar (Instagram-like)
        TopAppBar(
            title = {
                Text(
                    text = "ShulePearl",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            actions = {
                IconButton(onClick = { /* TODO: Open camera */ }) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = "Camera",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(onClick = { /* TODO: Open messages */ }) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "Messages",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        )
        
        // Feed Content
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = ShulePearlPrimary)
                }
            }
            
            uiState.error != null -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Something went wrong",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = uiState.error!!,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { viewModel.refreshFeed() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ShulePearlPrimary
                            )
                        ) {
                            Text("Retry")
                        }
                    }
                }
            }
            
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    // Stories section
                    item {
                        StoriesRow(
                            stories = uiState.stories,
                            currentUserId = uiState.currentUser?.id ?: "",
                            currentUserProfileImage = uiState.currentUser?.profileImageUrl ?: "",
                            currentUserUsername = uiState.currentUser?.username ?: "",
                            onStoryClick = { storyId ->
                                navController.navigate("story_viewer/$storyId")
                            },
                            onAddStoryClick = {
                                navController.navigate(Screen.CreateStory.route)
                            },
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                        
                        Divider(
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                            thickness = 0.5.dp
                        )
                    }
                    
                    // Posts
                    items(
                        items = uiState.posts,
                        key = { post -> post.id }
                    ) { post ->
                        PostCard(
                            post = post,
                            currentUserId = uiState.currentUser?.id ?: "",
                            onLikeClick = { postId ->
                                viewModel.toggleLike(postId)
                            },
                            onCommentClick = { postId ->
                                // TODO: Navigate to comments
                            },
                            onShareClick = { postId ->
                                viewModel.sharePost(postId)
                            },
                            onUserClick = { userId ->
                                // TODO: Navigate to user profile
                            },
                            onPostClick = { postId ->
                                // TODO: Navigate to post detail
                            }
                        )
                        
                        Divider(
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                            thickness = 0.5.dp
                        )
                    }
                    
                    // Loading more indicator
                    if (uiState.isLoadingMore) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    color = ShulePearlPrimary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
        }
    }
    
    // Load initial data
    LaunchedEffect(Unit) {
        viewModel.loadFeed()
    }
}
