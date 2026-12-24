package com.curiosolve.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.curiosolve.app.model.CuriosityCard
import com.curiosolve.app.model.DataBackendMode
import com.curiosolve.app.model.Formatters
import com.curiosolve.app.model.Problem
import com.curiosolve.app.model.Purchase
import com.curiosolve.app.model.UserProfile
import com.curiosolve.app.ui.components.EmptyStateView
import com.curiosolve.app.ui.components.PricePill
import com.curiosolve.app.ui.components.StatusPill

@Composable
fun ProfileScreen(
    user: UserProfile?,
    backendMode: DataBackendMode,
    allProblems: List<Problem>,
    allCuriosities: List<CuriosityCard>,
    purchases: List<Purchase>,
    bookmarkedProblemIds: Set<String>,
    bookmarkedCuriosityIds: Set<String>,
    isBusy: Boolean,
    onGoogleSignInClick: () -> Unit,
    onDemoSignInClick: () -> Unit,
    onSignOutClick: () -> Unit,
    onProblemClick: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val myProblems = remember(allProblems, user) {
        allProblems.filter { it.authorId == user?.uid }
    }
    val savedProblems = remember(allProblems, bookmarkedProblemIds) {
        allProblems.filter { it.id in bookmarkedProblemIds }
    }
    val savedCuriosities = remember(allCuriosities, bookmarkedCuriosityIds) {
        allCuriosities.filter { it.id in bookmarkedCuriosityIds }
    }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Profile & Google Data",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                BackendStatusBanner(backendMode)
            }

            item {
                if (user == null) {
                    SignedOutCard(
                        backendMode = backendMode,
                        isBusy = isBusy,
                        onGoogleSignInClick = onGoogleSignInClick,
                        onDemoSignInClick = onDemoSignInClick
                    )
                } else {
                    SignedInHeaderCard(
                        user = user,
                        savedCount = savedProblems.size + savedCuriosities.size,
                        onSignOutClick = onSignOutClick
                    )
                }
            }

            if (user != null) {
                item {
                    TabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.clip(RoundedCornerShape(14.dp))
                    ) {
                        Tab(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            text = { Text("My Posts (${myProblems.size})") }
                        )
                        Tab(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            text = { Text("Bought (${purchases.size})") }
                        )
                        Tab(
                            selected = selectedTab == 2,
                            onClick = { selectedTab = 2 },
                            text = { Text("Saved (${savedProblems.size + savedCuriosities.size})") }
                        )
                    }
                }

                when (selectedTab) {
                    0 -> if (myProblems.isEmpty()) {
                        item {
                            EmptyStateView(
                                title = "No problems set yet",
                                subtitle = "Use the Post tab to share your first problem or solution."
                            )
                        }
                    } else {
                        items(myProblems, key = { it.id }) { problem ->
                            CompactProblemRow(problem = problem, onClick = { onProblemClick(problem.id) })
                        }
                    }

                    1 -> if (purchases.isEmpty()) {
                        item {
                            EmptyStateView(
                                title = "No unlocked solutions yet",
                                subtitle = "Solutions you unlock in the marketplace will appear here."
                            )
                        }
                    } else {
                        items(purchases, key = { it.id }) { purchase ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onProblemClick(purchase.problemId) },
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = purchase.problemTitle,
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Text(
                                            text = "Sold by ${purchase.sellerName} · ${Formatters.relativeTime(purchase.purchasedAt)}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    PricePill(purchase.amountCents, purchase.currency)
                                }
                            }
                        }
                    }

                    2 -> {
                        if (savedProblems.isEmpty() && savedCuriosities.isEmpty()) {
                            item {
                                EmptyStateView(
                                    title = "Nothing saved yet",
                                    subtitle = "Bookmark interesting problems or curiosity sparks to revisit later."
                                )
                            }
                        } else {
                            items(savedProblems, key = { "p-${it.id}" }) { problem ->
                                CompactProblemRow(problem = problem, onClick = { onProblemClick(problem.id) })
                            }
                            items(savedCuriosities, key = { "c-${it.id}" }) { card ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text(
                                            text = "Curiosity · ${card.categoryEnum.label}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(card.prompt, style = MaterialTheme.typography.titleMedium)
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = card.summary,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BackendStatusBanner(mode: DataBackendMode) {
    val isFirebase = mode == DataBackendMode.FIREBASE
    Surface(
        color = if (isFirebase) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.secondaryContainer,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = if (isFirebase) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
                contentDescription = null,
                tint = if (isFirebase) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSecondaryContainer
            )
            Column {
                Text(
                    text = if (isFirebase) "Connected to Google Cloud Firestore" else "Running in Local Demo Mode",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isFirebase) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSecondaryContainer
                )
                Text(
                    text = if (isFirebase) {
                        "Your problems, solutions, bookmarks, and purchases sync live with Google."
                    } else {
                        "Drop app/google-services.json into the project to switch to live Firebase Cloud Firestore & Google Sign-In."
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isFirebase) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
    }
}

@Composable
private fun SignedOutCard(
    backendMode: DataBackendMode,
    isBusy: Boolean,
    onGoogleSignInClick: () -> Unit,
    onDemoSignInClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                Icons.Rounded.AccountCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(64.dp)
            )
            Text("Sign in to CurioSolve", style = MaterialTheme.typography.titleLarge)
            Text(
                text = "Save bookmarks, set problems, sell solutions, and sync your data with Google.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (backendMode == DataBackendMode.FIREBASE) {
                Button(
                    onClick = onGoogleSignInClick,
                    enabled = !isBusy,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Login, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Continue with Google")
                }
            } else {
                Button(
                    onClick = onDemoSignInClick,
                    enabled = !isBusy,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Login, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Enter Demo Profile")
                }
            }
        }
    }
}

@Composable
private fun SignedInHeaderCard(
    user: UserProfile,
    savedCount: Int,
    onSignOutClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = user.displayName.firstOrNull()?.uppercase() ?: "C",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(user.displayName, style = MaterialTheme.typography.titleLarge)
                        Text(
                            user.email,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                OutlinedButton(onClick = onSignOutClick, shape = RoundedCornerShape(12.dp)) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Out")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatBlock("Posted", user.postedCount.toString())
                StatBlock("Sold", user.soldCount.toString())
                StatBlock("Earned", Formatters.formatPrice(user.totalEarnedCents).let { if (it == "Free") "$0" else it })
                StatBlock("Saved", savedCount.toString())
            }
        }
    }
}

@Composable
private fun StatBlock(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun CompactProblemRow(problem: Problem, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                StatusPill(problem.statusEnum)
                Text(problem.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "${problem.solutionCount} solutions · ${problem.curiosityVotes} curious votes",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            PricePill(problem.priceCents, problem.currency)
        }
    }
}
