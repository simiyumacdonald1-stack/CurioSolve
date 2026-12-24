package com.curiosolve.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.curiosolve.app.model.CuriosityCard
import com.curiosolve.app.model.ProblemCategory
import com.curiosolve.app.ui.components.CuriosityItemCard
import com.curiosolve.app.ui.components.EmptyStateView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CuriosityScreen(
    curiosities: List<CuriosityCard>,
    selectedCategory: ProblemCategory?,
    sparkedIds: Set<String>,
    bookmarkedIds: Set<String>,
    isBusy: Boolean,
    onCategorySelected: (ProblemCategory?) -> Unit,
    onSpark: (String) -> Unit,
    onBookmark: (String) -> Unit,
    onTurnIntoProblem: (CuriosityCard) -> Unit,
    onOpenRelatedProblem: (String) -> Unit,
    onPostCuriosity: (prompt: String, summary: String, category: ProblemCategory, onDone: () -> Unit) -> Unit
) {
    var showComposer by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showComposer = true },
                icon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null) },
                text = { Text("Wonder") },
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Text(
                    text = "Stay Curious",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Explore sparks, ask bold questions, turn ideas into problems.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { onCategorySelected(null) },
                        label = { Text("All Topics") }
                    )
                    ProblemCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = {
                                onCategorySelected(if (selectedCategory == cat) null else cat)
                            },
                            label = { Text(cat.label) }
                        )
                    }
                }
            }

            if (curiosities.isEmpty()) {
                EmptyStateView(
                    title = "No sparks in this topic yet",
                    subtitle = "Tap Wonder to share the first curious question!",
                    modifier = Modifier.weight(1f)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(curiosities, key = { it.id }) { card ->
                        CuriosityItemCard(
                            card = card,
                            isSparked = card.id in sparkedIds,
                            isBookmarked = card.id in bookmarkedIds,
                            onSpark = { onSpark(card.id) },
                            onBookmark = { onBookmark(card.id) },
                            onTurnIntoProblem = { onTurnIntoProblem(card) },
                            onOpenRelatedProblem = onOpenRelatedProblem
                        )
                    }
                }
            }
        }
    }

    if (showComposer) {
        var prompt by remember { mutableStateOf("") }
        var summary by remember { mutableStateOf("") }
        var category by remember { mutableStateOf(ProblemCategory.SCIENCE) }

        ModalBottomSheet(onDismissRequest = { showComposer = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Share a Curiosity Spark", style = MaterialTheme.typography.titleLarge)

                OutlinedTextField(
                    value = prompt,
                    onValueChange = { prompt = it },
                    label = { Text("What are you curious about?") },
                    placeholder = { Text("e.g. Why do cities stay hotter at night?") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )

                OutlinedTextField(
                    value = summary,
                    onValueChange = { summary = it },
                    label = { Text("Insight or thought to explore") },
                    placeholder = { Text("Add a quick fact, clue, or hypothesis...") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ProblemCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat.label) }
                        )
                    }
                }

                Button(
                    onClick = {
                        onPostCuriosity(prompt, summary, category) {
                            showComposer = false
                        }
                    },
                    enabled = !isBusy && prompt.trim().length >= 6 && summary.trim().length >= 6,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(if (isBusy) "Sharing..." else "Post Spark")
                }
            }
        }
    }
}
