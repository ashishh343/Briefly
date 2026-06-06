package com.ashish.briefly.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.ashish.briefly.data.model.Perspective
import com.ashish.briefly.ui.theme.BorderGray
import com.ashish.briefly.ui.theme.Coral
import com.ashish.briefly.ui.theme.DeepNavy
import com.ashish.briefly.ui.theme.LightGray
import com.ashish.briefly.ui.theme.Mint
import com.ashish.briefly.ui.theme.TextSecondary
import com.ashish.briefly.ui.theme.TextTertiary
import com.ashish.briefly.util.formatRelativeTime

@Composable
fun ArticleCard(
    article: Article,
    isSaved: Boolean,
    onArticleClick: () -> Unit,
    onSaveClick: () -> Unit,
    onShareClick: () -> Unit,
    modifier: Modifier = Modifier,
    topPerspective: Perspective? = null
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onArticleClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CategoryChip(text = article.category)
                        Text(
                            text = " • ${formatRelativeTime(article.publishTime)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = article.headline,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = DeepNavy,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = article.summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                AsyncImage(
                    model = article.heroImage,
                    contentDescription = article.headline,
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(LightGray),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = article.sourceName,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = " • ${article.readingTimeMinutes} min read",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextTertiary
                )
            }

            if (topPerspective != null) {
                Spacer(modifier = Modifier.height(16.dp))
                PerspectivePreviewCard(perspective = topPerspective)
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(
                        text = "${article.perspectiveCount} Expert Perspectives",
                        style = MaterialTheme.typography.labelSmall,
                        color = Coral,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Row {
                    IconButton(onClick = onSaveClick, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Save",
                            tint = if (isSaved) Coral else TextTertiary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = onShareClick, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share",
                            tint = TextTertiary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PerspectivePreviewCard(
    perspective: Perspective,
    modifier: Modifier = Modifier,
    onViewAll: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(LightGray.copy(alpha = 0.5f))
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Top Perspective",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = DeepNavy
            )
            VerificationBadge(level = perspective.verificationLevel)
        }
        Spacer(modifier = Modifier.height(8.dp))
        ExpertRow(
            photoUrl = perspective.expertPhotoUrl,
            name = perspective.expertName,
            designation = perspective.designation,
            organization = perspective.organization,
            verificationLevel = perspective.verificationLevel
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = perspective.perspectiveText,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
        if (onViewAll != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onViewAll),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "View all perspectives ›",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextTertiary
                )
            }
        }
    }
}

@Composable
fun PerspectiveCard(
    perspective: Perspective,
    modifier: Modifier = Modifier,
    onExpertClick: () -> Unit = {},
    isSaved: Boolean = false,
    onSaveClick: () -> Unit = {}
) {
    BrieflyCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            PerspectiveTypeBadge(type = perspective.type)
            if (perspective.isFeatured) {
                Text(
                    text = "Featured",
                    style = MaterialTheme.typography.labelSmall,
                    color = Mint,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onExpertClick)
        ) {
            ExpertRow(
                photoUrl = perspective.expertPhotoUrl,
                name = perspective.expertName,
                designation = perspective.designation,
                organization = perspective.organization,
                verificationLevel = perspective.verificationLevel
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = perspective.perspectiveText,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = formatRelativeTime(perspective.timestamp),
                style = MaterialTheme.typography.labelSmall,
                color = TextTertiary
            )
            IconButton(onClick = onSaveClick, modifier = Modifier.size(32.dp)) {
                Icon(
                    imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                    contentDescription = "Save perspective",
                    tint = if (isSaved) Coral else TextTertiary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
