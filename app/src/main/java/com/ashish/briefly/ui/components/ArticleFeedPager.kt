package com.ashish.briefly.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.ashish.briefly.data.model.Article
import com.ashish.briefly.data.model.Perspective
import com.ashish.briefly.data.repository.BrieflyRepository
import com.ashish.briefly.domain.auth.AuthAction
import com.ashish.briefly.domain.result.AppResult
import com.ashish.briefly.ui.auth.AuthViewModel
import com.ashish.briefly.ui.theme.Coral
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ArticleFeedPager(
    articles: List<Article>,
    repository: BrieflyRepository,
    authViewModel: AuthViewModel,
    onViewAllPerspectives: (String) -> Unit,
    onExpertClick: (String) -> Unit,
    onOpenSource: (String, String) -> Unit,
    modifier: Modifier = Modifier,
    initialPage: Int = 0,
    onNearEnd: (() -> Unit)? = null,
    isLoading: Boolean = false
) {
    if (isLoading && articles.isEmpty()) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Coral)
        }
        return
    }

    if (articles.isEmpty()) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            androidx.compose.material3.Text(
                text = "No articles to show",
                color = com.ashish.briefly.ui.theme.TextSecondary
            )
        }
        return
    }

    val pagerState = rememberPagerState(
        initialPage = initialPage.coerceIn(0, (articles.size - 1).coerceAtLeast(0)),
        pageCount = { articles.size }
    )
    val scope = rememberCoroutineScope()
    val perspectives = remember { mutableStateMapOf<String, Perspective?>() }
    val perspectiveLoading = remember { mutableStateMapOf<String, Boolean>() }
    val loadedPerspectiveIds = remember { mutableSetOf<String>() }
    val savedStates = remember { mutableStateMapOf<String, Boolean>() }
    val likedStates = remember { mutableStateMapOf<String, Boolean>() }

    suspend fun loadPerspective(articleId: String) {
        if (articleId in loadedPerspectiveIds) return
        perspectiveLoading[articleId] = true
        val list = repository.getPerspectives(articleId)
        perspectives[articleId] = list.firstOrNull { it.isFeatured } ?: list.firstOrNull()
        perspectiveLoading[articleId] = false
        loadedPerspectiveIds.add(articleId)
    }

    LaunchedEffect(articles.map { it.articleId }) {
        articles.forEach { article ->
            loadPerspective(article.articleId)
            savedStates[article.articleId] = repository.isArticleSaved(article.articleId)
        }
    }

    LaunchedEffect(pagerState, articles.size) {
        snapshotFlow { pagerState.currentPage }.collect { page ->
            if (onNearEnd != null && page >= articles.size - 3) {
                onNearEnd()
            }
            val article = articles.getOrNull(page) ?: return@collect
            loadPerspective(article.articleId)
        }
    }

    VerticalPager(
        state = pagerState,
        modifier = modifier.fillMaxSize(),
        beyondViewportPageCount = 2
    ) { page ->
        val article = articles[page]
        val perspective = perspectives[article.articleId]
        val isPerspectiveLoading = perspectiveLoading[article.articleId] == true
        val isSaved = savedStates[article.articleId] ?: repository.isArticleSaved(article.articleId)
        val perspectiveKey = perspective?.perspectiveId
        val isLiked = perspectiveKey?.let { likedStates[it] ?: repository.isPerspectiveLiked(it) } ?: false

        FullScreenArticlePage(
            article = article,
            perspective = perspective,
            isSaved = isSaved,
            isPerspectiveLiked = isLiked,
            isPerspectiveLoading = isPerspectiveLoading,
            onSaveClick = {
                authViewModel.requireAuth(AuthAction.BOOKMARK) {
                    scope.launch {
                        when (val result = repository.toggleSaveArticle(article.articleId)) {
                            is AppResult.Success -> savedStates[article.articleId] = result.data
                            else -> Unit
                        }
                    }
                }
            },
            onShareClick = { },
            onOpenSourceClick = { onOpenSource(article.sourceUrl, article.sourceName) },
            onLikePerspectiveClick = {
                perspectiveKey?.let { id ->
                    authViewModel.requireAuth(AuthAction.BOOKMARK) {
                        scope.launch {
                            when (val result = repository.toggleLikePerspective(id)) {
                                is AppResult.Success -> likedStates[id] = result.data
                                else -> Unit
                            }
                        }
                    }
                }
            },
            onViewAllPerspectives = { onViewAllPerspectives(article.articleId) },
            onExpertClick = { perspective?.let { onExpertClick(it.expertId) } }
        )
    }
}
