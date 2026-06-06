package com.ashish.briefly.ui.screens.explore

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.ashish.briefly.data.model.Article
import com.ashish.briefly.data.model.FeedCategory
import com.ashish.briefly.data.model.NewsSource
import com.ashish.briefly.data.repository.BrieflyRepository
import com.ashish.briefly.ui.auth.AuthViewModel
import com.ashish.briefly.ui.components.SectionHeader
import com.ashish.briefly.ui.screens.expert.ExpertListItem
import com.ashish.briefly.ui.theme.BorderGray
import com.ashish.briefly.ui.theme.Coral
import com.ashish.briefly.ui.theme.DeepNavy
import com.ashish.briefly.ui.theme.LightGray
import com.ashish.briefly.ui.theme.TextSecondary
import com.ashish.briefly.ui.theme.TextTertiary
import com.ashish.briefly.ui.theme.White
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExploreScreen(
    repository: BrieflyRepository,
    authViewModel: AuthViewModel,
    onOpenFeed: (List<Article>, Int) -> Unit,
    onExpertClick: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var isSearching by remember { mutableStateOf(false) }
    var searchArticles by remember { mutableStateOf<List<Article>>(emptyList()) }
    var searchExperts by remember { mutableStateOf(emptyList<com.ashish.briefly.data.model.Expert>()) }
    val scope = rememberCoroutineScope()

    val trendingTopics = remember { repository.getTrendingTopics() }
    val newsSources = remember { repository.getNewsSources() }
    val categories = remember {
        listOf(
            FeedCategory.BUSINESS,
            FeedCategory.TECH,
            FeedCategory.WORLD,
            FeedCategory.INDIA,
            FeedCategory.POLICY
        )
    }

    LaunchedEffect(query) {
        if (query.length >= 2) {
            isSearching = true
            val result = repository.search(query)
            searchArticles = result.articles
            searchExperts = result.experts
            isSearching = false
        } else {
            searchArticles = emptyList()
            searchExperts = emptyList()
        }
    }

    fun openCategoryFeed(category: FeedCategory) {
        scope.launch {
            val articles = repository.getArticlesForCategory(category)
            if (articles.isNotEmpty()) onOpenFeed(articles, 0)
        }
    }

    fun openSourceFeed(sourceName: String) {
        scope.launch {
            val articles = repository.getArticlesForSource(sourceName)
            if (articles.isNotEmpty()) onOpenFeed(articles, 0)
        }
    }

    fun openTopicFeed(topic: String) {
        scope.launch {
            val articles = repository.search(topic).articles
            if (articles.isNotEmpty()) onOpenFeed(articles, 0)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Explore", fontWeight = FontWeight.Bold, color = DeepNavy) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = White)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color.White)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = {
                    Text("Search articles, experts, topics...", color = TextTertiary)
                },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = "Search", tint = TextTertiary)
                },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Coral,
                    unfocusedBorderColor = BorderGray
                ),
                singleLine = true
            )

            when {
                query.length >= 2 && isSearching -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Coral)
                    }
                }
                query.length >= 2 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        if (searchArticles.isNotEmpty()) {
                            item { SectionHeader(title = "News") }
                            items(searchArticles, key = { it.articleId }) { article ->
                                SearchArticleItem(
                                    headline = article.headline,
                                    category = article.category,
                                    source = article.sourceName,
                                    onClick = {
                                        onOpenFeed(searchArticles, searchArticles.indexOf(article))
                                    }
                                )
                            }
                        }
                        if (searchExperts.isNotEmpty()) {
                            item { SectionHeader(title = "Experts") }
                            items(searchExperts, key = { it.expertId }) { expert ->
                                ExpertListItem(
                                    expert = expert,
                                    isFollowed = repository.isExpertFollowed(expert.expertId),
                                    onExpertClick = { onExpertClick(expert.expertId) },
                                    onFollowClick = {
                                        authViewModel.requireAuth(com.ashish.briefly.domain.auth.AuthAction.FOLLOW_EXPERT) {
                                            scope.launch { repository.toggleFollowExpert(expert.expertId) }
                                        }
                                    }
                                )
                            }
                        }
                        if (searchArticles.isEmpty() && searchExperts.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(32.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "No results for \"$query\"",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        item {
                            SectionHeader(title = "Categories")
                            Spacer(modifier = Modifier.height(12.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                categories.forEach { category ->
                                    Text(
                                        text = category.displayName,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = DeepNavy,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(20.dp))
                                            .background(LightGray)
                                            .clickable { openCategoryFeed(category) }
                                            .padding(horizontal = 16.dp, vertical = 10.dp)
                                    )
                                }
                            }
                        }

                        item {
                            SectionHeader(title = "Trending Topics")
                            Spacer(modifier = Modifier.height(12.dp))
                            trendingTopics.chunked(2).forEach { row ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    row.forEach { topic ->
                                        Text(
                                            text = topic,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = DeepNavy,
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(LightGray.copy(alpha = 0.7f))
                                                .clickable { openTopicFeed(topic) }
                                                .padding(16.dp)
                                        )
                                    }
                                    if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                            }
                        }

                        item {
                            SectionHeader(title = "Sources")
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                        items(newsSources, key = { it.name }) { source ->
                            SourceListItem(
                                source = source,
                                onClick = { openSourceFeed(source.name) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SourceListItem(
    source: NewsSource,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(LightGray.copy(alpha = 0.4f))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (source.logoUrl != null) {
            AsyncImage(
                model = source.logoUrl,
                contentDescription = source.name,
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(6.dp)),
                contentScale = ContentScale.Fit
            )
            Spacer(modifier = Modifier.width(12.dp))
        }
        Text(
            text = source.name,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = DeepNavy
        )
    }
}

@Composable
private fun SearchArticleItem(
    headline: String,
    category: String,
    source: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(LightGray.copy(alpha = 0.4f))
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Text(
            text = category.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = Coral,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = headline,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = DeepNavy,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = source,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
    }
}
