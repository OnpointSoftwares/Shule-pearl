package com.shulepearl.app.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(
    val route: String,
    val title: String,
    val selectedIcon: ImageVector? = null,
    val unselectedIcon: ImageVector? = null
) {
    object Auth : Screen("auth", "Authentication")
    
    object Feed : Screen(
        route = "feed",
        title = "Home",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home
    )
    
    object Communities : Screen(
        route = "communities",
        title = "Communities",
        selectedIcon = Icons.Filled.Group,
        unselectedIcon = Icons.Outlined.Group
    )
    
    object Marketplace : Screen(
        route = "marketplace",
        title = "Marketplace",
        selectedIcon = Icons.Filled.ShoppingBag,
        unselectedIcon = Icons.Outlined.ShoppingBag
    )
    
    object Profile : Screen(
        route = "profile",
        title = "Profile",
        selectedIcon = Icons.Filled.Person,
        unselectedIcon = Icons.Outlined.Person
    )
    
    // Detail screens
    object PostDetail : Screen("post_detail/{postId}", "Post")
    object UserProfile : Screen("user_profile/{userId}", "Profile")
    object CommunityDetail : Screen("community_detail/{communityId}", "Community")
    object LiveStream : Screen("live_stream/{streamId}", "Live")
    object CreatePost : Screen("create_post", "Create Post")
    object CreateStory : Screen("create_story", "Create Story")
    object StoryViewer : Screen("story_viewer/{storyId}", "Story")
    object Camera : Screen("camera", "Camera")
    object Settings : Screen("settings", "Settings")
}

// Bottom navigation items
val bottomNavigationItems = listOf(
    Screen.Feed,
    Screen.Communities,
    Screen.Marketplace,
    Screen.Profile
)
