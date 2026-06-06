package com.ashish.briefly.ui.screens.today

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ashish.briefly.data.model.Article
import com.ashish.briefly.data.model.FeedCategory
import com.ashish.briefly.data.repository.BrieflyRepository
import com.ashish.briefly.ui.auth.AuthViewModel
import com.ashish.briefly.ui.components.ArticleFeedPager
import com.ashish.briefly.ui.theme.Coral
import com.ashish.briefly.ui.theme.DeepNavy
import com.ashish.briefly.ui.theme.LightGray
import com.ashish.briefly.ui.theme.TextSecondary
import com.ashish.briefly.ui.theme.White
import kotlinx.coroutines.launch

private val feedCategories = listOf(
    FeedCategory.FOR_YOU,
    FeedCategory.TOP,
    FeedCategory.BUSINESS,
    FeedCategory.TECH,
    FeedCategory.WORLD,
    FeedCategory.POLITICS,
    FeedCategory.SPORTS,
    FeedCategory.FINANCE,
    FeedCategory.SCIENCE
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(
    repository: BrieflyRepository,
    authViewModel: AuthViewModel,
    onViewAllPerspectives: (String) -> Unit,
    onExpertClick: (String) -> Unit,
    onOpenSource: (String, String) -> Unit
) {
    var selectedCategory by remember { mutableStateOf(FeedCategory.FOR_YOU) }
    var showCategorySheet by remember { mutableStateOf(false) }
    val articles = remember { mutableStateListOf<Article>() }
    var isLoading by remember { mutableStateOf(true) }
    var currentPage by remember { mutableIntStateOf(0) }
    var hasMore by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    fun loadFeed(reset: Boolean = false) {
        scope.launch {
            if (reset) {
                isLoading = true
                currentPage = 0
            }
            val response = repository.getFeed(selectedCategory, if (reset) 0 else currentPage)
            if (reset) articles.clear()
            articles.addAll(response.articles)
            hasMore = response.hasMore
            currentPage = response.nextPage
            isLoading = false
        }
    }

    LaunchedEffect(selectedCategory) {
        loadFeed(reset = true)
    }

    Box(modifier = Modifier.fillMaxSize().background(White)) {
        ArticleFeedPager(
            articles = articles,
            repository = repository,
            authViewModel = authViewModel,
            isLoading = isLoading,
            onNearEnd = { if (hasMore && !isLoading) loadFeed(reset = false) },
            onViewAllPerspectives = onViewAllPerspectives,
            onExpertClick = onExpertClick,
            onOpenSource = onOpenSource
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .background(White.copy(alpha = 0.92f))
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Briefly",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = DeepNavy
            )
            Spacer(modifier = Modifier.weight(1f))
            CategoryFilterButton(
                selectedCategory = selectedCategory,
                onClick = { showCategorySheet = true }
            )
        }
    }

    if (showCategorySheet) {
        ModalBottomSheet(
            onDismissRequest = { showCategorySheet = false },
            sheetState = sheetState,
            containerColor = White
        ) {
            CategoryBottomSheetContent(
                selected = selectedCategory,
                onSelected = { category ->
                    selectedCategory = category
                    showCategorySheet = false
                }
            )
        }
    }
}

@Composable
private fun CategoryFilterButton(
    selectedCategory: FeedCategory,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(LightGray.copy(alpha = 0.6f))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = selectedCategory.displayName,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = DeepNavy
        )
        Spacer(modifier = Modifier.width(2.dp))
        Icon(
            imageVector = Icons.Default.KeyboardArrowDown,
            contentDescription = "Categories",
            tint = TextSecondary,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun CategoryBottomSheetContent(
    selected: FeedCategory,
    onSelected: (FeedCategory) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 32.dp)
    ) {
        Text(
            text = "Categories",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = DeepNavy,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        LazyColumn {
            items(feedCategories) { category ->
                val isSelected = category == selected
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelected(category) }
                        .background(if (isSelected) Coral.copy(alpha = 0.08f) else White)
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = category.displayName,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) Coral else DeepNavy
                    )
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Coral,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
