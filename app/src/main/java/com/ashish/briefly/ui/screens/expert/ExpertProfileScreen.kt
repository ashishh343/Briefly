package com.ashish.briefly.ui.screens.expert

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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PersonRemove
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ashish.briefly.data.model.Expert
import com.ashish.briefly.data.model.Perspective
import androidx.compose.runtime.rememberCoroutineScope
import com.ashish.briefly.data.repository.BrieflyRepository
import com.ashish.briefly.domain.auth.AuthAction
import com.ashish.briefly.domain.result.AppResult
import com.ashish.briefly.ui.auth.AuthViewModel
import kotlinx.coroutines.launch
import com.ashish.briefly.ui.components.ExpertAvatar
import com.ashish.briefly.ui.components.PerspectiveCard
import com.ashish.briefly.ui.components.VerificationBadge
import com.ashish.briefly.ui.theme.Coral
import com.ashish.briefly.ui.theme.DeepNavy
import com.ashish.briefly.ui.theme.LightGray
import com.ashish.briefly.ui.theme.TextSecondary
import com.ashish.briefly.ui.theme.White
import com.ashish.briefly.util.formatCount

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExpertProfileScreen(
    expertId: String,
    repository: BrieflyRepository,
    authViewModel: AuthViewModel,
    onBack: () -> Unit
) {
    var expert by remember { mutableStateOf<Expert?>(null) }
    var perspectives by remember { mutableStateOf<List<Perspective>>(emptyList()) }
    var isFollowed by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(expertId) {
        expert = repository.getExpert(expertId)
        perspectives = com.ashish.briefly.data.MockData.perspectives.filter { it.expertId == expertId }
        isFollowed = repository.isExpertFollowed(expertId)
        isLoading = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Expert Profile", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = White)
            )
        }
    ) { padding ->
        if (isLoading || expert == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Coral)
            }
        } else {
            val currentExpert = expert!!
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(White),
                contentPadding = PaddingValues(20.dp)
            ) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        ExpertAvatar(
                            photoUrl = currentExpert.photoUrl,
                            name = currentExpert.name,
                            size = 96
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = currentExpert.name,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = DeepNavy
                        )
                        Text(
                            text = "${currentExpert.designation} • ${currentExpert.organization}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        VerificationBadge(level = currentExpert.verificationLevel)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = currentExpert.bio,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            StatItem(label = "Followers", value = formatCount(currentExpert.followers))
                            StatItem(label = "Perspectives", value = currentExpert.publishedPerspectives.toString())
                            StatItem(label = "Credibility", value = "${currentExpert.credibilityScore}/10")
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        OutlinedButton(
                            onClick = {
                                authViewModel.requireAuth(AuthAction.FOLLOW_EXPERT) {
                                    scope.launch {
                                        when (val result = repository.toggleFollowExpert(expertId)) {
                                            is AppResult.Success -> isFollowed = result.data
                                            else -> Unit
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = if (isFollowed) Icons.Default.PersonRemove else Icons.Default.PersonAdd,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isFollowed) "Following" else "Follow Expert")
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Text(
                            text = "Expertise Areas",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = DeepNavy,
                            modifier = Modifier.align(Alignment.Start)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            currentExpert.expertiseAreas.forEach { area ->
                                Text(
                                    text = area,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = DeepNavy,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(LightGray)
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                        Text(
                            text = "Recent Perspectives",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = DeepNavy
                        )
                    }
                }

                items(perspectives) { perspective ->
                    PerspectiveCard(
                        perspective = perspective,
                        modifier = Modifier.padding(vertical = 8.dp),
                        isSaved = repository.isPerspectiveSaved(perspective.perspectiveId),
                        onSaveClick = {
                            authViewModel.requireAuth(AuthAction.BOOKMARK) {
                                scope.launch { repository.toggleSavePerspective(perspective.perspectiveId) }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = DeepNavy
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
    }
}

@Composable
fun ExpertListItem(
    expert: Expert,
    isFollowed: Boolean,
    onExpertClick: () -> Unit,
    onFollowClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(LightGray.copy(alpha = 0.4f))
            .clickable(onClick = onExpertClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ExpertAvatar(photoUrl = expert.photoUrl, name = expert.name, size = 48)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = expert.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = DeepNavy
            )
            Text(
                text = "${expert.designation} • ${expert.organization}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            VerificationBadge(level = expert.verificationLevel)
        }
        IconButton(onClick = onFollowClick) {
            Icon(
                imageVector = if (isFollowed) Icons.Default.PersonRemove else Icons.Default.PersonAdd,
                contentDescription = if (isFollowed) "Unfollow" else "Follow",
                tint = if (isFollowed) TextSecondary else Coral
            )
        }
    }
}
