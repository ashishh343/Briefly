package com.ashish.briefly.ui.screens.perspectives

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ashish.briefly.data.model.Perspective
import com.ashish.briefly.data.repository.BrieflyRepository
import com.ashish.briefly.domain.auth.AuthAction
import com.ashish.briefly.ui.auth.AuthViewModel
import com.ashish.briefly.ui.components.PerspectiveCard
import com.ashish.briefly.ui.theme.Coral
import com.ashish.briefly.ui.theme.White
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllPerspectivesScreen(
    articleId: String,
    repository: BrieflyRepository,
    authViewModel: AuthViewModel,
    onBack: () -> Unit,
    onExpertClick: (String) -> Unit
) {
    var perspectives by remember { mutableStateOf<List<Perspective>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(articleId) {
        perspectives = repository.getPerspectives(articleId)
        isLoading = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Expert Perspectives", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = White)
            )
        }
    ) { padding ->
        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Coral)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(perspectives) { perspective ->
                    PerspectiveCard(
                        perspective = perspective,
                        onExpertClick = { onExpertClick(perspective.expertId) },
                        isSaved = repository.isPerspectiveSaved(perspective.perspectiveId),
                        onSaveClick = {
                            authViewModel.requireAuth(AuthAction.BOOKMARK) {
                                scope.launch {
                                    repository.toggleSavePerspective(perspective.perspectiveId)
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}
