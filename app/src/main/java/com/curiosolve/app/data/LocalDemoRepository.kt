package com.curiosolve.app.data

import android.content.Context
import com.curiosolve.app.model.CuriosityCard
import com.curiosolve.app.model.DataBackendMode
import com.curiosolve.app.model.Difficulty
import com.curiosolve.app.model.Problem
import com.curiosolve.app.model.ProblemCategory
import com.curiosolve.app.model.ProblemStatus
import com.curiosolve.app.model.Purchase
import com.curiosolve.app.model.Solution
import com.curiosolve.app.model.UserProfile
import com.google.gson.Gson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

interface LocalSnapshotStore {
    fun load(): LocalSnapshot?
    fun save(snapshot: LocalSnapshot)
}

data class LocalSnapshot(
    val user: UserProfile? = null,
    val problems: List<Problem> = emptyList(),
    val solutionsByProblem: Map<String, List<Solution>> = emptyMap(),
    val curiosities: List<CuriosityCard> = emptyList(),
    val purchases: List<Purchase> = emptyList(),
    val bookmarkedProblemIds: Set<String> = emptySet(),
    val bookmarkedCuriosityIds: Set<String> = emptySet(),
    val sparkedCuriosityIds: Set<String> = emptySet(),
    val upvotedProblemIds: Set<String> = emptySet()
)

class SharedPrefsSnapshotStore(context: Context) : LocalSnapshotStore {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()

    override fun load(): LocalSnapshot? {
        val raw = prefs.getString(KEY_SNAPSHOT, null) ?: return null
        return runCatching { gson.fromJson(raw, LocalSnapshot::class.java) }.getOrNull()
    }

    override fun save(snapshot: LocalSnapshot) {
        prefs.edit().putString(KEY_SNAPSHOT, gson.toJson(snapshot)).apply()
    }

    private companion object {
        const val PREFS_NAME = "curiosolve_local_demo"
        const val KEY_SNAPSHOT = "snapshot_v1"
    }
}

class LocalDemoRepository(
    private val store: LocalSnapshotStore? = null,
    autoSignInDefault: Boolean = true
) : CurioSolveRepository {

    override val backendMode: DataBackendMode = DataBackendMode.LOCAL_DEMO

    private val restored = store?.load()

    private val defaultUser = UserProfile(
        uid = "demo-user-1",
        displayName = "Alex Rivera",
        email = "alex.rivera@example.com",
        bio = "Setting real problems, sharing sharp solutions, staying curious."
    )

    private val _currentUser = MutableStateFlow(
        when {
            restored != null -> restored.user
            autoSignInDefault -> defaultUser
            else -> null
        }
    )
    override val currentUser: StateFlow<UserProfile?> = _currentUser.asStateFlow()

    private val _problems = MutableStateFlow(
        restored?.problems?.takeIf { it.isNotEmpty() } ?: DemoSeedData.sampleProblems()
    )
    override val problems: StateFlow<List<Problem>> = _problems.asStateFlow()

    private val _solutionsByProblem = MutableStateFlow(
        restored?.solutionsByProblem?.takeIf { it.isNotEmpty() } ?: DemoSeedData.sampleSolutions()
    )
    override val solutionsByProblem: StateFlow<Map<String, List<Solution>>> = _solutionsByProblem.asStateFlow()

    private val _curiosities = MutableStateFlow(
        restored?.curiosities?.takeIf { it.isNotEmpty() } ?: DemoSeedData.sampleCuriosities()
    )
    override val curiosities: StateFlow<List<CuriosityCard>> = _curiosities.asStateFlow()

    private val _purchases = MutableStateFlow(restored?.purchases ?: emptyList())
    override val purchases: StateFlow<List<Purchase>> = _purchases.asStateFlow()

    private val _bookmarkedProblemIds = MutableStateFlow(restored?.bookmarkedProblemIds ?: emptySet())
    override val bookmarkedProblemIds: StateFlow<Set<String>> = _bookmarkedProblemIds.asStateFlow()

    private val _bookmarkedCuriosityIds = MutableStateFlow(restored?.bookmarkedCuriosityIds ?: emptySet())
    override val bookmarkedCuriosityIds: StateFlow<Set<String>> = _bookmarkedCuriosityIds.asStateFlow()

    private val _sparkedCuriosityIds = MutableStateFlow(restored?.sparkedCuriosityIds ?: emptySet())
    override val sparkedCuriosityIds: StateFlow<Set<String>> = _sparkedCuriosityIds.asStateFlow()

    private val _upvotedProblemIds = MutableStateFlow(restored?.upvotedProblemIds ?: emptySet())
    override val upvotedProblemIds: StateFlow<Set<String>> = _upvotedProblemIds.asStateFlow()

    private fun persist() {
        store?.save(
            LocalSnapshot(
                user = _currentUser.value,
                problems = _problems.value,
                solutionsByProblem = _solutionsByProblem.value,
                curiosities = _curiosities.value,
                purchases = _purchases.value,
                bookmarkedProblemIds = _bookmarkedProblemIds.value,
                bookmarkedCuriosityIds = _bookmarkedCuriosityIds.value,
                sparkedCuriosityIds = _sparkedCuriosityIds.value,
                upvotedProblemIds = _upvotedProblemIds.value
            )
        )
    }

    override suspend fun signInWithGoogleIdToken(idToken: String): Result<UserProfile> {
        return signInDemo()
    }

    override suspend fun signInDemo(displayName: String, email: String): Result<UserProfile> {
        val profile = UserProfile(
            uid = "demo-user-1",
            displayName = displayName.trim().ifEmpty { "Alex Rivera" },
            email = email.trim().ifEmpty { "alex.rivera@example.com" },
            bio = "Setting real problems, sharing sharp solutions, staying curious."
        )
        _currentUser.value = profile
        persist()
        return Result.success(profile)
    }

    override suspend fun signOut() {
        _currentUser.value = null
        persist()
    }

    override suspend fun postProblem(
        title: String,
        description: String,
        category: ProblemCategory,
        difficulty: Difficulty,
        priceCents: Long,
        tags: List<String>,
        initialSolutionPreview: String?,
        initialSolutionContent: String?
    ): Result<Problem> {
        val user = _currentUser.value
            ?: return Result.failure(IllegalStateException("Please sign in to post a problem."))
        val cleanTitle = title.trim()
        val cleanDesc = description.trim()
        if (cleanTitle.length < 4) {
            return Result.failure(IllegalArgumentException("Title must be at least 4 characters."))
        }
        if (cleanDesc.length < 10) {
            return Result.failure(IllegalArgumentException("Description must be at least 10 characters."))
        }
        if (priceCents < 0L) {
            return Result.failure(IllegalArgumentException("Price cannot be negative."))
        }

        val now = System.currentTimeMillis()
        val problemId = "prob-${UUID.randomUUID().toString().take(8)}"
        val hasInitialSolution = !initialSolutionContent.isNullOrBlank()

        val problem = Problem(
            id = problemId,
            title = cleanTitle,
            description = cleanDesc,
            category = category.name,
            difficulty = difficulty.name,
            priceCents = priceCents,
            status = ProblemStatus.OPEN.name,
            authorId = user.uid,
            authorName = user.displayName,
            tags = tags,
            solutionCount = if (hasInitialSolution) 1 else 0,
            curiosityVotes = 1,
            createdAt = now,
            updatedAt = now
        )

        _problems.value = listOf(problem) + _problems.value
        _upvotedProblemIds.value = _upvotedProblemIds.value + problemId

        if (hasInitialSolution) {
            val content = initialSolutionContent!!.trim()
            val preview = initialSolutionPreview?.trim()?.ifEmpty { null }
                ?: content.take(120).let { if (content.length > 120) "$it..." else it }
            val solution = Solution(
                id = "sol-${UUID.randomUUID().toString().take(8)}",
                problemId = problemId,
                authorId = user.uid,
                authorName = user.displayName,
                previewText = preview,
                contentText = content,
                priceCents = priceCents,
                accepted = false,
                purchaseCount = 0,
                createdAt = now
            )
            _solutionsByProblem.value = _solutionsByProblem.value + (problemId to listOf(solution))
        }

        _currentUser.value = user.copy(postedCount = user.postedCount + 1)
        persist()
        return Result.success(problem)
    }

    override suspend fun loadSolutions(problemId: String): Result<List<Solution>> {
        return Result.success(_solutionsByProblem.value[problemId].orEmpty())
    }

    override suspend fun submitSolution(
        problemId: String,
        previewText: String,
        contentText: String,
        priceCents: Long
    ): Result<Solution> {
        val user = _currentUser.value
            ?: return Result.failure(IllegalStateException("Please sign in to submit a solution."))
        val problem = _problems.value.firstOrNull { it.id == problemId }
            ?: return Result.failure(IllegalArgumentException("Problem not found."))
        val cleanContent = contentText.trim()
        if (cleanContent.length < 8) {
            return Result.failure(IllegalArgumentException("Solution details must be at least 8 characters."))
        }
        val cleanPreview = previewText.trim().ifEmpty {
            cleanContent.take(120).let { if (cleanContent.length > 120) "$it..." else it }
        }

        val now = System.currentTimeMillis()
        val solution = Solution(
            id = "sol-${UUID.randomUUID().toString().take(8)}",
            problemId = problemId,
            authorId = user.uid,
            authorName = user.displayName,
            previewText = cleanPreview,
            contentText = cleanContent,
            priceCents = priceCents.coerceAtLeast(0L),
            accepted = false,
            purchaseCount = 0,
            createdAt = now
        )

        val currentList = _solutionsByProblem.value[problemId].orEmpty()
        _solutionsByProblem.value = _solutionsByProblem.value + (problemId to (listOf(solution) + currentList))
        _problems.value = _problems.value.map {
            if (it.id == problemId) it.copy(solutionCount = it.solutionCount + 1, updatedAt = now) else it
        }
        persist()
        return Result.success(solution)
    }

    override suspend fun purchaseSolution(problemId: String, solutionId: String): Result<Purchase> {
        val user = _currentUser.value
            ?: return Result.failure(IllegalStateException("Please sign in to unlock or buy a solution."))
        val problem = _problems.value.firstOrNull { it.id == problemId }
            ?: return Result.failure(IllegalArgumentException("Problem not found."))
        val solutions = _solutionsByProblem.value[problemId].orEmpty()
        val solution = solutions.firstOrNull { it.id == solutionId }
            ?: return Result.failure(IllegalArgumentException("Solution not found."))

        val existing = _purchases.value.firstOrNull { it.buyerId == user.uid && it.solutionId == solutionId }
        if (existing != null) {
            return Result.success(existing)
        }

        val purchase = Purchase(
            id = "${user.uid}_$solutionId",
            buyerId = user.uid,
            problemId = problemId,
            problemTitle = problem.title,
            solutionId = solutionId,
            sellerId = solution.authorId,
            sellerName = solution.authorName,
            amountCents = solution.priceCents,
            currency = solution.currency,
            purchasedAt = System.currentTimeMillis()
        )

        _purchases.value = listOf(purchase) + _purchases.value
        _solutionsByProblem.value = _solutionsByProblem.value + (
            problemId to solutions.map {
                if (it.id == solutionId) it.copy(purchaseCount = it.purchaseCount + 1) else it
            }
        )
        _currentUser.value = user.copy(
            totalSpentCents = user.totalSpentCents + solution.priceCents,
            totalEarnedCents = if (solution.authorId == user.uid) user.totalEarnedCents + solution.priceCents else user.totalEarnedCents,
            soldCount = if (solution.authorId == user.uid) user.soldCount + 1 else user.soldCount
        )
        if (!solution.isFree && problem.authorId == solution.authorId) {
            _problems.value = _problems.value.map {
                if (it.id == problemId && it.statusEnum == ProblemStatus.OPEN) {
                    it.copy(status = ProblemStatus.SOLD.name, updatedAt = System.currentTimeMillis())
                } else it
            }
        }
        persist()
        return Result.success(purchase)
    }

    override suspend fun acceptSolution(problemId: String, solutionId: String): Result<Unit> {
        val user = _currentUser.value
            ?: return Result.failure(IllegalStateException("Please sign in first."))
        val problem = _problems.value.firstOrNull { it.id == problemId }
            ?: return Result.failure(IllegalArgumentException("Problem not found."))
        if (problem.authorId != user.uid) {
            return Result.failure(SecurityException("Only the problem author can accept a solution."))
        }
        val solutions = _solutionsByProblem.value[problemId].orEmpty()
        _solutionsByProblem.value = _solutionsByProblem.value + (
            problemId to solutions.map { it.copy(accepted = it.id == solutionId) }
        )
        _problems.value = _problems.value.map {
            if (it.id == problemId) it.copy(status = ProblemStatus.SOLVED.name, updatedAt = System.currentTimeMillis()) else it
        }
        persist()
        return Result.success(Unit)
    }

    override suspend fun toggleProblemCuriosityVote(problemId: String): Result<Unit> {
        val alreadyVoted = problemId in _upvotedProblemIds.value
        _upvotedProblemIds.value = if (alreadyVoted) {
            _upvotedProblemIds.value - problemId
        } else {
            _upvotedProblemIds.value + problemId
        }
        _problems.value = _problems.value.map {
            if (it.id == problemId) {
                val delta = if (alreadyVoted) -1 else 1
                it.copy(curiosityVotes = (it.curiosityVotes + delta).coerceAtLeast(0))
            } else it
        }
        persist()
        return Result.success(Unit)
    }

    override suspend fun toggleProblemBookmark(problemId: String): Result<Unit> {
        _bookmarkedProblemIds.value = if (problemId in _bookmarkedProblemIds.value) {
            _bookmarkedProblemIds.value - problemId
        } else {
            _bookmarkedProblemIds.value + problemId
        }
        persist()
        return Result.success(Unit)
    }

    override suspend fun postCuriosity(
        prompt: String,
        summary: String,
        category: ProblemCategory
    ): Result<CuriosityCard> {
        val user = _currentUser.value
            ?: return Result.failure(IllegalStateException("Please sign in to share a curiosity."))
        val cleanPrompt = prompt.trim()
        val cleanSummary = summary.trim()
        if (cleanPrompt.length < 6) {
            return Result.failure(IllegalArgumentException("Please write a slightly longer question or idea."))
        }
        if (cleanSummary.length < 6) {
            return Result.failure(IllegalArgumentException("Add a short explanation or thought to spark discussion."))
        }

        val card = CuriosityCard(
            id = "cur-${UUID.randomUUID().toString().take(8)}",
            prompt = cleanPrompt,
            summary = cleanSummary,
            category = category.name,
            authorId = user.uid,
            authorName = user.displayName,
            sparks = 1,
            createdAt = System.currentTimeMillis()
        )
        _curiosities.value = listOf(card) + _curiosities.value
        _sparkedCuriosityIds.value = _sparkedCuriosityIds.value + card.id
        persist()
        return Result.success(card)
    }

    override suspend fun toggleCuriositySpark(curiosityId: String): Result<Unit> {
        val sparked = curiosityId in _sparkedCuriosityIds.value
        _sparkedCuriosityIds.value = if (sparked) {
            _sparkedCuriosityIds.value - curiosityId
        } else {
            _sparkedCuriosityIds.value + curiosityId
        }
        _curiosities.value = _curiosities.value.map {
            if (it.id == curiosityId) {
                val delta = if (sparked) -1 else 1
                it.copy(sparks = (it.sparks + delta).coerceAtLeast(0))
            } else it
        }
        persist()
        return Result.success(Unit)
    }

    override suspend fun toggleCuriosityBookmark(curiosityId: String): Result<Unit> {
        _bookmarkedCuriosityIds.value = if (curiosityId in _bookmarkedCuriosityIds.value) {
            _bookmarkedCuriosityIds.value - curiosityId
        } else {
            _bookmarkedCuriosityIds.value + curiosityId
        }
        persist()
        return Result.success(Unit)
    }
}
