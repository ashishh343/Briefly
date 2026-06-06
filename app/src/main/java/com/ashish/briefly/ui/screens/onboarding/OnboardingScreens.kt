package com.ashish.briefly.ui.screens.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ashish.briefly.data.model.Language
import com.ashish.briefly.ui.components.BrieflyLogo
import com.ashish.briefly.ui.components.BrieflyPrimaryButton
import com.ashish.briefly.ui.components.SelectionCheckmark
import com.ashish.briefly.ui.theme.BorderGray
import com.ashish.briefly.ui.theme.Coral
import com.ashish.briefly.ui.theme.DeepNavy
import com.ashish.briefly.ui.theme.TextSecondary
import com.ashish.briefly.ui.theme.TextTertiary

@Composable
fun LanguageSelectionScreen(
    languages: List<Language>,
    onContinue: (String) -> Unit,
    onLoginClick: () -> Unit = {}
) {
    var selectedLanguage by remember { mutableStateOf("en") }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp)
                .background(Color.White)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                TextButton(
                    onClick = onLoginClick,
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Text("Login", color = TextSecondary)
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BrieflyLogo()
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Select Language",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = DeepNavy
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(languages) { language ->
                    LanguageCard(
                        language = language,
                        isSelected = selectedLanguage == language.code,
                        onClick = { selectedLanguage = language.code }
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "Language not available?",
                style = MaterialTheme.typography.bodyMedium,
                color = TextTertiary,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            )

            BrieflyPrimaryButton(
                text = "Continue Reading",
                onClick = { onContinue(selectedLanguage) },
                modifier = Modifier.padding(bottom = 24.dp)
            )
        }
    }
}

@Composable
private fun LanguageCard(
    language: Language,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) Coral else BorderGray,
                shape = RoundedCornerShape(12.dp)
            )
            .background(Color.White)
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = language.nativeName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = DeepNavy,
                textAlign = TextAlign.Center
            )
            Text(
                text = language.englishName,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
        }
        if (isSelected) {
            SelectionCheckmark(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(22.dp)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InterestSelectionScreen(
    interests: List<String>,
    onContinue: (Set<String>) -> Unit
) {
    var selectedInterests by remember { mutableStateOf(setOf<String>()) }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp)
                .background(Color.White)
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BrieflyLogo()
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "What interests you?",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = DeepNavy,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "We'll personalize your feed based on your interests",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(40.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                interests.forEach { interest ->
                    val isSelected = interest in selectedInterests
                    Text(
                        text = interest,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isSelected) Color.White else DeepNavy,
                        modifier = Modifier
                            .clip(RoundedCornerShape(24.dp))
                            .background(if (isSelected) Coral else Color.White)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) Coral else BorderGray,
                                shape = RoundedCornerShape(24.dp)
                            )
                            .clickable {
                                selectedInterests = if (isSelected) {
                                    selectedInterests - interest
                                } else {
                                    selectedInterests + interest
                                }
                            }
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            BrieflyPrimaryButton(
                text = "Get Started",
                onClick = { onContinue(selectedInterests) },
                enabled = selectedInterests.isNotEmpty(),
                modifier = Modifier.padding(bottom = 24.dp)
            )
        }
    }
}
