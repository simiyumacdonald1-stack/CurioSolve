package com.curiosolve.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.curiosolve.app.data.GoogleAuthHelper
import com.curiosolve.app.ui.screens.CuriosityScreen
import com.curiosolve.app.ui.screens.MarketplaceScreen
import com.curiosolve.app.ui.screens.PostProblemScreen
import com.curiosolve.app.ui.screens.ProblemDetailScreen
import com.curiosolve.app.ui.screens.ProfileScreen
import kotlinx.coroutines.launch

private sealed class NavRoute(val route: String, val label: String, val icon: ImageVector) {
    data object Market : NavRoute("market", "Market", Icons.Rounded.Storefront)
    data object Curious : NavRoute("curious", "Curious", Icons.Rounded.AutoAwesome)
    data object Post : NavRoute("post", "Post", Icons.Rounded.AddCircle)
    data object Profile : NavRoute("profile", "Profile", Icons.Rounded.Person)
}

private const val ROUTE_PROBLEM_DETAIL = "problem/{problemId}"

@Composable
fun CurioSolveRoot(viewModel: CurioSolveViewModel) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val filteredProblems by viewModel.filteredProblems.collectAsStateWithLifecycle()
    val allProblems by viewModel.problems.collectAsStateWithLifecycle()
    val marketFilter by viewModel.marketFilter.collectAsStateWithLifecycle()
    val solutionsByProblem by viewModel.solutionsByProblem.collectAsStateWithLifecycle()
    val filteredCuriosities by viewModel.filteredCuriosities.collectAsStateWithLifecycle()
    val allCuriosities by viewModel.curiosities.collectAsStateWithLifecycle()
    val curiosityCategory by viewModel.curiosityCategoryFilter.collectAsStateWithLifecycle()
    val draft by viewModel.draft.collectAsStateWithLifecycle()
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val purchases by viewModel.purchases.collectAsStateWithLifecycle()
    val bookmarkedProblemIds by viewModel.bookmarkedProblemIds.collectAsStateWithLifecycle()
    val bookmarkedCuriosityIds by viewModel.bookmarkedCuriosityIds.collectAsStateWithLifecycle()
    val upvotedProblemIds by viewModel.upvotedProblemIds.collectAsStateWithLifecycle()
    val sparkedCuriosityIds by viewModel.sparkedCuriosityIds.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val tabs = listOf(NavRoute.Market, NavRoute.Curious, NavRoute.Post, NavRoute.Profile)
    val showBottomBar = tabs.any { it.route == currentRoute }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { outerPadding ->
        NavHost(
            navController = navController,
            startDestination = NavRoute.Market.route,
            modifier = Modifier.padding(outerPadding)
        ) {
            composable(NavRoute.Market.route) {
                MarketplaceScreen(
                    problems = filteredProblems,
                    filter = marketFilter,
                    backendMode = viewModel.backendMode,
                    upvotedIds = upvotedProblemIds,
                    bookmarkedIds = bookmarkedProblemIds,
                    onQueryChange = viewModel::updateSearchQuery,
                    onCategorySelected = viewModel::selectMarketCategory,
                    onPriceFilterSelected = viewModel::selectPriceFilter,
                    onSortSelected = viewModel::selectSort,
                    onProblemClick = { id -> navController.navigate("problem/$id") },
                    onToggleUpvote = viewModel::toggleProblemUpvote,
                    onToggleBookmark = viewModel::toggleProblemBookmark,
                    onNewProblemClick = {
                        navController.navigate(NavRoute.Post.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(NavRoute.Curious.route) {
                CuriosityScreen(
                    curiosities = filteredCuriosities,
                    selectedCategory = curiosityCategory,
                    sparkedIds = sparkedCuriosityIds,
                    bookmarkedIds = bookmarkedCuriosityIds,
                    isBusy = isBusy,
                    onCategorySelected = viewModel::selectCuriosityCategory,
                    onSpark = viewModel::toggleCuriositySpark,
                    onBookmark = viewModel::toggleCuriosityBookmark,
                    onTurnIntoProblem = { card ->
                        viewModel.prefillDraftFromCuriosity(card)
                        navController.navigate(NavRoute.Post.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                        }
                    },
                    onOpenRelatedProblem = { problemId ->
                        navController.navigate("problem/$problemId")
                    },
                    onPostCuriosity = viewModel::postCuriosity
                )
            }

            composable(NavRoute.Post.route) {
                PostProblemScreen(
                    draft = draft,
                    isBusy = isBusy,
                    isSignedIn = currentUser != null,
                    onUpdateDraft = viewModel::updateDraft,
                    onPublish = {
                        viewModel.publishDraft { createdId ->
                            navController.navigate("problem/$createdId")
                        }
                    },
                    onGoToProfile = {
                        navController.navigate(NavRoute.Profile.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(NavRoute.Profile.route) {
                ProfileScreen(
                    user = currentUser,
                    backendMode = viewModel.backendMode,
                    allProblems = allProblems,
                    allCuriosities = allCuriosities,
                    purchases = purchases,
                    bookmarkedProblemIds = bookmarkedProblemIds,
                    bookmarkedCuriosityIds = bookmarkedCuriosityIds,
                    isBusy = isBusy,
                    onGoogleSignInClick = {
                        scope.launch {
                            GoogleAuthHelper.requestGoogleIdToken(context)
                                .onSuccess { token -> viewModel.signInWithGoogleToken(token) }
                                .onFailure { err ->
                                    viewModel.showMessage(err.message ?: "Google Sign-In canceled.")
                                }
                        }
                    },
                    onDemoSignInClick = viewModel::signInDemo,
                    onSignOutClick = viewModel::signOut,
                    onProblemClick = { id -> navController.navigate("problem/$id") }
                )
            }

            composable(
                route = ROUTE_PROBLEM_DETAIL,
                arguments = listOf(navArgument("problemId") { type = NavType.StringType })
            ) { entry ->
                val problemId = entry.arguments?.getString("problemId").orEmpty()
                val problem = allProblems.firstOrNull { it.id == problemId }
                val solutions = solutionsByProblem[problemId].orEmpty()

                ProblemDetailScreen(
                    problem = problem,
                    solutions = solutions,
                    purchases = purchases,
                    currentUser = currentUser,
                    isUpvoted = problemId in upvotedProblemIds,
                    isBookmarked = problemId in bookmarkedProblemIds,
                    isBusy = isBusy,
                    onBack = { navController.popBackStack() },
                    onLoadSolutions = viewModel::loadSolutions,
                    onToggleUpvote = viewModel::toggleProblemUpvote,
                    onToggleBookmark = viewModel::toggleProblemBookmark,
                    onPurchaseSolution = viewModel::purchaseSolution,
                    onAcceptSolution = viewModel::acceptSolution,
                    onSubmitSolution = viewModel::submitSolution
                )
            }
        }
    }
}
