package com.ashish.briefly.ui.screens.feed

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import com.ashish.briefly.data.repository.BrieflyRepository
import com.ashish.briefly.ui.auth.AuthViewModel
import com.ashish.briefly.ui.components.ArticleFeedPager
import com.ashish.briefly.ui.navigation.ArticleFeedCache
import com.ashish.briefly.ui.navigation.Screen
import com.ashish.briefly.ui.theme.DeepNavy
import com.ashish.briefly.ui.theme.White

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CachedArticleFeedScreen(
    repository: BrieflyRepository,
    authViewModel: AuthViewModel,
    onBack: () -> Unit,
    onViewAllPerspectives: (String) -> Unit,
    onExpertClick: (String) -> Unit,
    onOpenSource: (String, String) -> Unit
) {
    val articles = ArticleFeedCache.articles
    val startIndex = ArticleFeedCache.startIndex

    DisposableEffect(Unit) {
        onDispose { ArticleFeedCache.clear() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = DeepNavy)
                    }
                },
                title = { },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = White)
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            ArticleFeedPager(
                articles = articles,
                repository = repository,
                authViewModel = authViewModel,
                initialPage = startIndex,
                onViewAllPerspectives = onViewAllPerspectives,
                onExpertClick = onExpertClick,
                onOpenSource = onOpenSource
            )
        }
    }
}
