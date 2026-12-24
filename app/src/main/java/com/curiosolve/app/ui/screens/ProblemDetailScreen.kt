package com.curiosolve.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Sell
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.curiosolve.app.model.Formatters
import com.curiosolve.app.model.Problem
import com.curiosolve.app.model.Purchase
import com.curiosolve.app.model.Solution
import com.curiosolve.app.model.UserProfile
import com.curiosolve.app.ui.components.EmptyStateView
import com.curiosolve.app.ui.components.MiniChip
import com.curiosolve.app.ui.components.PricePill
import com.curiosolve.app.ui.components.StatusPill
import com.curiosolve.app.ui.theme.AmberCuriosity
import com.curiosolve.app.ui.theme.EmeraldSolved

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProblemDetailScreen(
    problem: Problem?,
    solutions: List<Solution>,
    purchases: List<Purchase>,
    currentUser: UserProfile?,
    isUpvoted: Boolean,
    isBookmarked: Boolean,
    isBusy: Boolean,
    onBack: () -> Unit,
    onLoadSolutions: (String) -> Unit,
    onToggleUpvote: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onPurchaseSolution: (String, String) -> Unit,
    onAcceptSolution: (String, String) -> Unit,
    onSubmitSolution: (problemId: String, preview: String, content: String, priceInput: String, onDone: () -> Unit) -> Unit
) {
    var showSubmitSheet by remember { mutableStateOf(false) }

    LaunchedEffect(problem?.id) {
        problem?.id?.let(onLoadSolutions)
    }

    if (problem == null) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Problem Details") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                        }
                    }
                )
            }
        ) { padding ->
            EmptyStateView(
                title = "Problem not found",
                subtitle = "It may have been removed or moved.",
                modifier = Modifier.padding(padding)
            )
        }
        return
    }

    val purchasedSolutionIds = remember(purchases, currentUser) {
        purchases.filter { it.buyerId == currentUser?.uid }.map { it.solutionId }.toSet()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Problem", maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { onToggleUpvote(problem.id) }) {
                        Icon(
                            imageVector = if (isUpvoted) Icons.Rounded.Lightbulb else Icons.Outlined.Lightbulb,
                            contentDescription = "Curious upvote",
                            tint = if (isUpvoted) AmberCuriosity else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { onToggleBookmark(problem.id) }) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Problem Price / Bounty",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = Formatters.formatPrice(problem.priceCents, problem.currency),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Button(
                        onClick = { showSubmitSheet = true },
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Sell, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Sell / Post Solution")
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusPill(problem.statusEnum)
                            MiniChip(problem.categoryEnum.label)
                            MiniChip(problem.difficultyEnum.label)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = problem.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Set by ${problem.authorName} · ${Formatters.relativeTime(problem.createdAt)} · ${problem.curiosityVotes} curious votes",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = problem.description,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        if (problem.tags.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(14.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                problem.tags.forEach { tag ->
                                    MiniChip("#$tag", MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f))
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Solutions & Offers (${solutions.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (solutions.isEmpty()) {
                item {
                    EmptyStateView(
                        title = "No solutions yet",
                        subtitle = "Be the first curious mind to solve this problem or sell a guide."
                    )
                }
            } else {
                items(solutions, key = { it.id }) { solution ->
                    val isAuthor = currentUser?.uid == solution.authorId
                    val isUnlocked = solution.isFree || isAuthor || solution.id in purchasedSolutionIds
                    val canAccept = currentUser?.uid == problem.authorId && !solution.accepted

                    SolutionCard(
                        solution = solution,
                        isUnlocked = isUnlocked,
                        canAccept = canAccept,
                        isBusy = isBusy,
                        onUnlock = { onPurchaseSolution(problem.id, solution.id) },
                        onAccept = { onAcceptSolution(problem.id, solution.id) }
                    )
                }
            }
        }
    }

    if (showSubmitSheet) {
        SubmitSolutionSheet(
            isBusy = isBusy,
            onDismiss = { showSubmitSheet = false },
            onSubmit = { preview, content, price ->
                onSubmitSolution(problem.id, preview, content, price) {
                    showSubmitSheet = false
                }
            }
        )
    }
}

@Composable
private fun SolutionCard(
    solution: Solution,
    isUnlocked: Boolean,
    canAccept: Boolean,
    isBusy: Boolean,
    onUnlock: () -> Unit,
    onAccept: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (solution.accepted) 1.5.dp else 1.dp,
            color = if (solution.accepted) EmeraldSolved else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = solution.authorName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (solution.accepted) {
                            Icon(
                                Icons.Rounded.CheckCircle,
                                contentDescription = "Accepted",
                                tint = EmeraldSolved,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Text(
                        text = "${Formatters.relativeTime(solution.createdAt)} · ${solution.purchaseCount} unlocks",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                PricePill(solution.priceCents, solution.currency)
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (isUnlocked) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        Icons.Rounded.LockOpen,
                        contentDescription = null,
                        tint = EmeraldSolved,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Full solution unlocked",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = solution.contentText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            } else {
                Text(
                    text = solution.previewText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Full answer hidden until unlocked (${Formatters.formatPrice(solution.priceCents, solution.currency)}).",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (!isUnlocked || canAccept) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!isUnlocked) {
                        Button(
                            onClick = onUnlock,
                            enabled = !isBusy,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Buy & Unlock · ${Formatters.formatPrice(solution.priceCents, solution.currency)}")
                        }
                    }
                    if (canAccept) {
                        OutlinedButton(
                            onClick = onAccept,
                            enabled = !isBusy,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Accept Answer")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SubmitSolutionSheet(
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (preview: String, content: String, priceInput: String) -> Unit
) {
    var preview by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("0") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Sell or Share a Solution",
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = "Set price to 0 for a free community answer, or charge for your full guide.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = preview,
                onValueChange = { preview = it },
                label = { Text("Public teaser / preview") },
                placeholder = { Text("Summarize your approach in 1–2 lines...") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )

            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text("Full solution (locked if paid)") },
                placeholder = { Text("Write the complete steps, formula, or playbook...") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 4
            )

            OutlinedTextField(
                value = price,
                onValueChange = { price = it },
                label = { Text("Price (USD, 0 = Free)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = { onSubmit(preview, content, price) },
                enabled = !isBusy && content.trim().length >= 8,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(if (isBusy) "Publishing..." else "Publish Solution")
            }
        }
    }
}
