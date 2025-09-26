package com.shulepearl.app.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.shulepearl.app.presentation.auth.AuthScreen
import com.shulepearl.app.presentation.auth.AuthViewModel
import com.shulepearl.app.presentation.communities.CommunitiesScreen
import com.shulepearl.app.presentation.components.BottomNavigationBar
import com.shulepearl.app.presentation.feed.FeedScreen
import com.shulepearl.app.presentation.marketplace.MarketplaceScreen
import com.shulepearl.app.presentation.post.CreatePostScreen
import com.shulepearl.app.presentation.profile.ProfileScreen
import com.shulepearl.app.presentation.story.CreateStoryScreen
import com.shulepearl.app.presentation.story.StoryViewerScreen

@Composable
fun ShulePearlNavigation(
    navController: NavHostController = rememberNavController()
) {
    val authViewModel: AuthViewModel = hiltViewModel()
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route
    
    // Check if user is authenticated
    val isAuthenticated = authViewModel.isUserAuthenticated()
    
    if (!isAuthenticated) {
        AuthScreen(
            onAuthSuccess = {
                navController.navigate(Screen.Feed.route) {
                    popUpTo(Screen.Auth.route) { inclusive = true }
                }
            }
        )
    } else {
        Scaffold(
            bottomBar = {
                if (shouldShowBottomBar(currentRoute)) {
                    BottomNavigationBar(
                        navController = navController,
                        currentRoute = currentRoute
                    )
                }
            }
        ) { paddingValues ->
            NavHost(
                navController = navController,
                startDestination = Screen.Feed.route,
                modifier = Modifier.padding(paddingValues)
            ) {
                composable(Screen.Feed.route) {
                    FeedScreen(navController = navController)
                }
                
                composable(Screen.Communities.route) {
                    CommunitiesScreen(navController = navController)
                }
                
                composable(Screen.Marketplace.route) {
                    MarketplaceScreen(navController = navController)
                }
                
                composable(Screen.Profile.route) {
                    ProfileScreen(navController = navController)
                }
                
                composable(Screen.CreatePost.route) {
                    CreatePostScreen(navController = navController)
                }
                
                composable(Screen.CreateStory.route) {
                    CreateStoryScreen(navController = navController)
                }
                
                composable(
                    route = Screen.StoryViewer.route
                ) { backStackEntry ->
                    val storyId = backStackEntry.arguments?.getString("storyId") ?: ""
                    StoryViewerScreen(
                        storyId = storyId,
                        navController = navController
                    )
                }
                
                composable(Screen.Auth.route) {
                    AuthScreen(
                        onAuthSuccess = {
                            navController.navigate(Screen.Feed.route) {
                                popUpTo(Screen.Auth.route) { inclusive = true }
                            }
                        }
                    )
                }
            }
        }
    }
}

private fun shouldShowBottomBar(currentRoute: String?): Boolean {
    return when (currentRoute) {
        Screen.Feed.route,
        Screen.Communities.route,
        Screen.Marketplace.route,
        Screen.Profile.route -> true
        else -> false
    }
}
