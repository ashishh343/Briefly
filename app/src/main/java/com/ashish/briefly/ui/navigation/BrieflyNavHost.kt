package com.ashish.briefly.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ashish.briefly.data.repository.BrieflyRepository
import com.ashish.briefly.ui.auth.AuthViewModel
import com.ashish.briefly.ui.screens.browser.InAppBrowserScreen
import com.ashish.briefly.ui.screens.expert.ExpertProfileScreen
import com.ashish.briefly.ui.screens.explore.ExploreScreen
import com.ashish.briefly.ui.screens.feed.CachedArticleFeedScreen
import com.ashish.briefly.ui.screens.perspectives.AllPerspectivesScreen
import com.ashish.briefly.ui.screens.profile.ProfileScreen
import com.ashish.briefly.ui.screens.saved.SavedScreen
import com.ashish.briefly.ui.screens.today.TodayScreen
import com.ashish.briefly.ui.theme.Coral
import com.ashish.briefly.ui.theme.TextTertiary
import com.ashish.briefly.ui.theme.White
import java.net.URLDecoder

@Composable
fun BrieflyNavHost(
    navController: NavHostController,
    repository: BrieflyRepository,
    authViewModel: AuthViewModel,
    startDestination: String
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Main.route) {
            MainScreen(
                repository = repository,
                authViewModel = authViewModel,
                rootNavController = navController
            )
        }

        composable(Screen.ArticleFeed.route) {
            CachedArticleFeedScreen(
                repository = repository,
                authViewModel = authViewModel,
                onBack = { navController.popBackStack() },
                onViewAllPerspectives = { id ->
                    navController.navigate(Screen.AllPerspectives.createRoute(id))
                },
                onExpertClick = { expertId ->
                    navController.navigate(Screen.ExpertProfile.createRoute(expertId))
                },
                onOpenSource = { url, title ->
                    navController.navigate(Screen.InAppBrowser.createRoute(url, title))
                }
            )
        }

        composable(
            route = Screen.AllPerspectives.route,
            arguments = listOf(navArgument("articleId") { type = NavType.StringType })
        ) { backStackEntry ->
            val articleId = backStackEntry.arguments?.getString("articleId") ?: return@composable
            AllPerspectivesScreen(
                articleId = articleId,
                repository = repository,
                authViewModel = authViewModel,
                onBack = { navController.popBackStack() },
                onExpertClick = { expertId ->
                    navController.navigate(Screen.ExpertProfile.createRoute(expertId))
                }
            )
        }

        composable(
            route = Screen.ExpertProfile.route,
            arguments = listOf(navArgument("expertId") { type = NavType.StringType })
        ) { backStackEntry ->
            val expertId = backStackEntry.arguments?.getString("expertId") ?: return@composable
            ExpertProfileScreen(
                expertId = expertId,
                repository = repository,
                authViewModel = authViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.InAppBrowser.route,
            arguments = listOf(
                navArgument("url") { type = NavType.StringType },
                navArgument("title") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val url = URLDecoder.decode(
                backStackEntry.arguments?.getString("url") ?: "",
                "UTF-8"
            )
            val title = URLDecoder.decode(
                backStackEntry.arguments?.getString("title") ?: "",
                "UTF-8"
            )
            InAppBrowserScreen(
                url = url,
                title = title,
                onBack = { navController.popBackStack() },
                onClose = { navController.popBackStack() }
            )
        }
    }
}

@Composable
fun MainScreen(
    repository: BrieflyRepository,
    authViewModel: AuthViewModel,
    rootNavController: NavHostController
) {
    val bottomNavController = rememberNavController()
    val navBackStackEntry by bottomNavController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val openFeed: (List<com.ashish.briefly.data.model.Article>, Int) -> Unit = { articles, startIndex ->
        ArticleFeedCache.set(articles, startIndex)
        rootNavController.navigate(Screen.ArticleFeed.route)
    }

    val onViewAllPerspectives: (String) -> Unit = { id ->
        rootNavController.navigate(Screen.AllPerspectives.createRoute(id))
    }

    val onExpertClick: (String) -> Unit = { expertId ->
        rootNavController.navigate(Screen.ExpertProfile.createRoute(expertId))
    }

    val onOpenSource: (String, String) -> Unit = { url, title ->
        rootNavController.navigate(Screen.InAppBrowser.createRoute(url, title))
    }

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = White) {
                BottomNavItem.entries.forEach { item ->
                    val selected = currentRoute == item.route
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            bottomNavController.navigate(item.route) {
                                popUpTo(bottomNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.label
                            )
                        },
                        label = {
                            Text(
                                text = item.label,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Coral,
                            selectedTextColor = Coral,
                            unselectedIconColor = TextTertiary,
                            unselectedTextColor = TextTertiary,
                            indicatorColor = Color.Transparent
                        )
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = bottomNavController,
            startDestination = BottomNavItem.TODAY.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(BottomNavItem.TODAY.route) {
                TodayScreen(
                    repository = repository,
                    authViewModel = authViewModel,
                    onViewAllPerspectives = onViewAllPerspectives,
                    onExpertClick = onExpertClick,
                    onOpenSource = onOpenSource
                )
            }
            composable(BottomNavItem.SAVED.route) {
                SavedScreen(
                    repository = repository,
                    authViewModel = authViewModel,
                    isActive = currentRoute == BottomNavItem.SAVED.route,
                    onViewAllPerspectives = onViewAllPerspectives,
                    onExpertClick = onExpertClick,
                    onOpenSource = onOpenSource
                )
            }
            composable(BottomNavItem.EXPLORE.route) {
                ExploreScreen(
                    repository = repository,
                    authViewModel = authViewModel,
                    onOpenFeed = openFeed,
                    onExpertClick = onExpertClick
                )
            }
            composable(BottomNavItem.PROFILE.route) {
                ProfileScreen(
                    profile = repository.getUserProfile(),
                    authViewModel = authViewModel
                )
            }
        }
    }
}
