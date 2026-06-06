package com.ashish.briefly.ui.screens.saved

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ashish.briefly.data.model.Article
import com.ashish.briefly.data.repository.BrieflyRepository
import com.ashish.briefly.ui.auth.AuthViewModel
import com.ashish.briefly.ui.components.ArticleFeedPager
import com.ashish.briefly.ui.theme.TextSecondary
import com.ashish.briefly.ui.theme.White

@Composable
fun SavedScreen(
    repository: BrieflyRepository,
    authViewModel: AuthViewModel,
    isActive: Boolean,
    onViewAllPerspectives: (String) -> Unit,
    onExpertClick: (String) -> Unit,
    onOpenSource: (String, String) -> Unit
) {
    val articles = remember { mutableStateListOf<Article>() }

    LaunchedEffect(isActive) {
        if (isActive) {
            articles.clear()
            articles.addAll(repository.getSavedArticles())
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(White)
    ) {
        if (articles.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No saved articles yet.\nSwipe through Today and tap Save on stories you want to keep.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(32.dp)
                )
            }
        } else {
            ArticleFeedPager(
                articles = articles,
                repository = repository,
                authViewModel = authViewModel,
                onViewAllPerspectives = onViewAllPerspectives,
                onExpertClick = onExpertClick,
                onOpenSource = onOpenSource
            )
        }
    }
}
