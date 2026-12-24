package com.curiosolve.app.data

import com.curiosolve.app.model.CuriosityCard
import com.curiosolve.app.model.DataBackendMode
import com.curiosolve.app.model.Difficulty
import com.curiosolve.app.model.Problem
import com.curiosolve.app.model.ProblemCategory
import com.curiosolve.app.model.Purchase
import com.curiosolve.app.model.Solution
import com.curiosolve.app.model.UserProfile
import kotlinx.coroutines.flow.StateFlow

interface CurioSolveRepository {
    val backendMode: DataBackendMode
    val currentUser: StateFlow<UserProfile?>
    val problems: StateFlow<List<Problem>>
    val solutionsByProblem: StateFlow<Map<String, List<Solution>>>
    val curiosities: StateFlow<List<CuriosityCard>>
    val purchases: StateFlow<List<Purchase>>
    val bookmarkedProblemIds: StateFlow<Set<String>>
    val bookmarkedCuriosityIds: StateFlow<Set<String>>
    val sparkedCuriosityIds: StateFlow<Set<String>>
    val upvotedProblemIds: StateFlow<Set<String>>

    suspend fun signInWithGoogleIdToken(idToken: String): Result<UserProfile>
    suspend fun signInDemo(displayName: String = "Alex Rivera", email: String = "alex.rivera@example.com"): Result<UserProfile>
    suspend fun signOut()

    suspend fun postProblem(
        title: String,
        description: String,
        category: ProblemCategory,
        difficulty: Difficulty,
        priceCents: Long,
        tags: List<String>,
        initialSolutionPreview: String? = null,
        initialSolutionContent: String? = null
    ): Result<Problem>

    suspend fun loadSolutions(problemId: String): Result<List<Solution>>

    suspend fun submitSolution(
        problemId: String,
        previewText: String,
        contentText: String,
        priceCents: Long
    ): Result<Solution>

    suspend fun purchaseSolution(problemId: String, solutionId: String): Result<Purchase>

    suspend fun acceptSolution(problemId: String, solutionId: String): Result<Unit>

    suspend fun toggleProblemCuriosityVote(problemId: String): Result<Unit>

    suspend fun toggleProblemBookmark(problemId: String): Result<Unit>

    suspend fun postCuriosity(
        prompt: String,
        summary: String,
        category: ProblemCategory
    ): Result<CuriosityCard>

    suspend fun toggleCuriositySpark(curiosityId: String): Result<Unit>

    suspend fun toggleCuriosityBookmark(curiosityId: String): Result<Unit>
}
