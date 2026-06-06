package com.ashish.briefly.ui.components

import android.content.Intent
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.ashish.briefly.ui.theme.White
import com.ashish.briefly.util.formatRelativeTime

@Composable
fun FullScreenArticlePage(
    article: Article,
    perspective: Perspective?,
    isSaved: Boolean,
    isPerspectiveLiked: Boolean,
    onSaveClick: () -> Unit,
    onShareClick: () -> Unit,
    onOpenSourceClick: () -> Unit,
    onLikePerspectiveClick: () -> Unit,
    onViewAllPerspectives: () -> Unit,
    onExpertClick: () -> Unit,
    modifier: Modifier = Modifier,
    isPerspectiveLoading: Boolean = false
) {
    val screenHeight = LocalConfiguration.current.screenHeightDp.dp
    val imageHeight = screenHeight * 0.31f
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(White)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(imageHeight)
        ) {
            AsyncImage(
                model = article.heroImage,
                contentDescription = article.headline,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, White)
                        )
                    )
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
        ) {
            Row(
                modifier = Modifier.padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CategoryChip(text = article.category)
                Text(text = "•", color = Coral, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                Text(
                    text = article.sourceName,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "• ${formatRelativeTime(article.publishTime)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextTertiary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = article.headline,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = DeepNavy,
                lineHeight = 28.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = article.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                lineHeight = 22.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.weight(1f))

            when {
                perspective != null -> CompactPerspectiveSection(
                    perspective = perspective,
                    perspectiveCount = article.perspectiveCount,
                    onExpertClick = onExpertClick,
                    onViewAll = onViewAllPerspectives
                )
                isPerspectiveLoading -> PerspectiveLoadingPlaceholder()
                article.perspectiveCount > 0 -> PerspectiveLoadingPlaceholder()
            }
        }

        HorizontalDivider(color = BorderGray.copy(alpha = 0.5f))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CompactActionIcon(
                icon = {
                    Icon(
                        if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "Save",
                        tint = if (isSaved) Coral else TextTertiary,
                        modifier = Modifier.size(22.dp)
                    )
                },
                onClick = onSaveClick
            )
            CompactActionIcon(
                icon = {
                    Icon(
                        Icons.Default.Share,
                        contentDescription = "Share",
                        tint = TextTertiary,
                        modifier = Modifier.size(22.dp)
                    )
                },
                onClick = {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "${article.headline}\n\n${article.summary}\n\n${article.sourceUrl}")
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Share via"))
                    onShareClick()
                }
            )
            CompactActionIcon(
                icon = {
                    Icon(
                        Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = "Open source",
                        tint = Coral,
                        modifier = Modifier.size(22.dp)
                    )
                },
                onClick = onOpenSourceClick
            )
            CompactActionIcon(
                icon = {
                    Icon(
                        if (isPerspectiveLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Like perspective",
                        tint = if (isPerspectiveLiked) Coral else TextTertiary,
                        modifier = Modifier.size(22.dp)
                    )
                },
                onClick = onLikePerspectiveClick,
                enabled = perspective != null
            )
        }
    }
}

@Composable
private fun CompactPerspectiveSection(
    perspective: Perspective,
    perspectiveCount: Int,
    onExpertClick: () -> Unit,
    onViewAll: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(LightGray.copy(alpha = 0.35f))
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
            Text(
                text = "Verified Expert",
                style = MaterialTheme.typography.labelSmall,
                color = Mint,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onExpertClick),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ExpertAvatar(
                photoUrl = perspective.expertPhotoUrl,
                name = perspective.expertName,
                size = 32
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = perspective.expertName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = DeepNavy,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.Verified,
                        contentDescription = "Verified",
                        tint = Color(0xFF3B82F6),
                        modifier = Modifier.size(14.dp)
                    )
                }
                Text(
                    text = "${perspective.designation} | ${perspective.organization}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "\"${perspective.perspectiveText}\"",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            fontStyle = FontStyle.Italic,
            lineHeight = 18.sp,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (perspectiveCount > 1) {
                "View all $perspectiveCount expert perspectives ›"
            } else {
                "View all expert perspectives ›"
            },
            style = MaterialTheme.typography.labelSmall,
            color = Coral,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .clickable(onClick = onViewAll)
                .padding(vertical = 2.dp)
        )
    }
}

@Composable
private fun PerspectiveLoadingPlaceholder() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(LightGray.copy(alpha = 0.35f))
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Top Perspective",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = DeepNavy
            )
            Text(
                text = "Verified Expert",
                style = MaterialTheme.typography.labelSmall,
                color = Mint,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Loading expert insight…",
            style = MaterialTheme.typography.bodySmall,
            color = TextTertiary
        )
    }
}

@Composable
private fun CompactActionIcon(
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
    enabled: Boolean = true
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(36.dp)
    ) {
        icon()
    }
}
