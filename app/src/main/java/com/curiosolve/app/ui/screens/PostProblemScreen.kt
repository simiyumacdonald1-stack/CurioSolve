package com.curiosolve.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.curiosolve.app.model.Difficulty
import com.curiosolve.app.model.PostProblemDraft
import com.curiosolve.app.model.ProblemCategory

@Composable
fun PostProblemScreen(
    draft: PostProblemDraft,
    isBusy: Boolean,
    isSignedIn: Boolean,
    onUpdateDraft: ((PostProblemDraft) -> PostProblemDraft) -> Unit,
    onPublish: () -> Unit,
    onGoToProfile: () -> Unit
) {
    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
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
                    text = "Set a Problem",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Post a challenge for others to solve, or attach your solution to sell.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (!isSignedIn) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Sign in to publish problems to Google Cloud Firestore.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.weight(1f)
                            )
                            Button(onClick = onGoToProfile) {
                                Text("Sign In")
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = draft.title,
                    onValueChange = { value -> onUpdateDraft { it.copy(title = value) } },
                    label = { Text("Problem Title") },
                    placeholder = { Text("e.g. Reduce cold-chain spoilage for small farms") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = draft.description,
                    onValueChange = { value -> onUpdateDraft { it.copy(description = value) } },
                    label = { Text("Describe the Problem") },
                    placeholder = { Text("Share constraints, goals, and what a great solution includes...") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 4
                )

                Text("Category", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ProblemCategory.entries.forEach { category ->
                        FilterChip(
                            selected = draft.category == category,
                            onClick = { onUpdateDraft { it.copy(category = category) } },
                            label = { Text(category.label) }
                        )
                    }
                }

                Text("Difficulty", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Difficulty.entries.forEach { diff ->
                        FilterChip(
                            selected = draft.difficulty == diff,
                            onClick = { onUpdateDraft { it.copy(difficulty = diff) } },
                            label = { Text(diff.label) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = draft.priceInput,
                        onValueChange = { value -> onUpdateDraft { it.copy(priceInput = value) } },
                        label = { Text("Price / Bounty (USD)") },
                        placeholder = { Text("0 for Free") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = draft.tagsInput,
                        onValueChange = { value -> onUpdateDraft { it.copy(tagsInput = value) } },
                        label = { Text("Tags") },
                        placeholder = { Text("solar, budget") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Sell a ready-made solution?",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "Buyers see the teaser and unlock your full answer at the price above.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = draft.includeSolution,
                                onCheckedChange = { checked ->
                                    onUpdateDraft { it.copy(includeSolution = checked) }
                                }
                            )
                        }

                        if (draft.includeSolution) {
                            OutlinedTextField(
                                value = draft.solutionPreview,
                                onValueChange = { value -> onUpdateDraft { it.copy(solutionPreview = value) } },
                                label = { Text("Solution teaser (public)") },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 2
                            )
                            OutlinedTextField(
                                value = draft.solutionContent,
                                onValueChange = { value -> onUpdateDraft { it.copy(solutionContent = value) } },
                                label = { Text("Full solution (paid unlock if price > 0)") },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 4
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = onPublish,
                    enabled = !isBusy && isSignedIn,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(if (isBusy) "Publishing..." else "Publish to Marketplace")
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
