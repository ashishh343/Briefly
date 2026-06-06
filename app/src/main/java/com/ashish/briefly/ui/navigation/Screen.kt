package com.ashish.briefly.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Today
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String) {
    data object LanguageSelection : Screen("language_selection")
    data object InterestSelection : Screen("interest_selection")
    data object Main : Screen("main")
    data object ArticleFeed : Screen("article_feed")
    data object ExpertProfile : Screen("expert/{expertId}") {
        fun createRoute(expertId: String) = "expert/$expertId"
    }
    data object InAppBrowser : Screen("browser?url={url}&title={title}") {
        fun createRoute(url: String, title: String) =
            "browser?url=${java.net.URLEncoder.encode(url, "UTF-8")}&title=${java.net.URLEncoder.encode(title, "UTF-8")}"
    }
    data object AllPerspectives : Screen("perspectives/{articleId}") {
        fun createRoute(articleId: String) = "perspectives/$articleId"
    }
}

enum class BottomNavItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    TODAY("today", "Today", Icons.Filled.Today, Icons.Outlined.Today),
    SAVED("saved", "Saved", Icons.Filled.Bookmark, Icons.Outlined.BookmarkBorder),
    EXPLORE("explore", "Explore", Icons.Filled.Explore, Icons.Outlined.Explore),
    PROFILE("profile", "Profile", Icons.Filled.Person, Icons.Outlined.Person)
}
