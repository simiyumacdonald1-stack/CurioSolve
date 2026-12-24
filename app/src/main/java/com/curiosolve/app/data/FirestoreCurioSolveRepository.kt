package com.curiosolve.app.data

import com.curiosolve.app.model.CuriosityCard
import com.curiosolve.app.model.DataBackendMode
import com.curiosolve.app.model.Difficulty
import com.curiosolve.app.model.Problem
import com.curiosolve.app.model.ProblemCategory
import com.curiosolve.app.model.ProblemStatus
import com.curiosolve.app.model.Purchase
import com.curiosolve.app.model.Solution
import com.curiosolve.app.model.UserProfile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

/**
 * Production Google Cloud Firestore + Firebase Auth implementation.
 * Activated automatically when app/google-services.json is configured.
 */
class FirestoreCurioSolveRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) : CurioSolveRepository {

    override val backendMode: DataBackendMode = DataBackendMode.FIREBASE

    private val _currentUser = MutableStateFlow<UserProfile?>(null)
    override val currentUser: StateFlow<UserProfile?> = _currentUser.asStateFlow()

    private val _problems = MutableStateFlow<List<Problem>>(emptyList())
    override val problems: StateFlow<List<Problem>> = _problems.asStateFlow()

    private val _solutionsByProblem = MutableStateFlow<Map<String, List<Solution>>>(emptyMap())
    override val solutionsByProblem: StateFlow<Map<String, List<Solution>>> = _solutionsByProblem.asStateFlow()

    private val _curiosities = MutableStateFlow<List<CuriosityCard>>(emptyList())
    override val curiosities: StateFlow<List<CuriosityCard>> = _curiosities.asStateFlow()

    private val _purchases = MutableStateFlow<List<Purchase>>(emptyList())
    override val purchases: StateFlow<List<Purchase>> = _purchases.asStateFlow()

    private val _bookmarkedProblemIds = MutableStateFlow<Set<String>>(emptySet())
    override val bookmarkedProblemIds: StateFlow<Set<String>> = _bookmarkedProblemIds.asStateFlow()

    private val _bookmarkedCuriosityIds = MutableStateFlow<Set<String>>(emptySet())
    override val bookmarkedCuriosityIds: StateFlow<Set<String>> = _bookmarkedCuriosityIds.asStateFlow()

    private val _sparkedCuriosityIds = MutableStateFlow<Set<String>>(emptySet())
    override val sparkedCuriosityIds: StateFlow<Set<String>> = _sparkedCuriosityIds.asStateFlow()

    private val _upvotedProblemIds = MutableStateFlow<Set<String>>(emptySet())
    override val upvotedProblemIds: StateFlow<Set<String>> = _upvotedProblemIds.asStateFlow()

    private val publicListeners = mutableListOf<ListenerRegistration>()
    private val userListeners = mutableListOf<ListenerRegistration>()

    init {
        startPublicListeners()
        auth.currentUser?.let { firebaseUser ->
            attachUserListeners(firebaseUser.uid)
        }
    }

    private fun startPublicListeners() {
        publicListeners += db.collection(COL_PROBLEMS)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(100)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    _problems.value = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(Problem::class.java)?.copy(id = doc.id)
                    }
                }
            }

        publicListeners += db.collection(COL_CURIOSITIES)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(100)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    _curiosities.value = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(CuriosityCard::class.java)?.copy(id = doc.id)
                    }
                }
            }
    }

    private fun clearUserListeners() {
        userListeners.forEach { it.remove() }
        userListeners.clear()
    }

    private fun attachUserListeners(uid: String) {
        clearUserListeners()

        userListeners += db.collection(COL_USERS).document(uid)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null && snapshot.exists()) {
                    _currentUser.value = snapshot.toObject(UserProfile::class.java)?.copy(uid = uid)
                }
            }

        userListeners += db.collection(COL_PURCHASES)
            .whereEqualTo("buyerId", uid)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    _purchases.value = snapshot.documents
                        .mapNotNull { doc -> doc.toObject(Purchase::class.java)?.copy(id = doc.id) }
                        .sortedByDescending { it.purchasedAt }
                }
            }

        userListeners += db.collection(COL_USERS).document(uid).collection(COL_BOOKMARKS)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    val problemIds = mutableSetOf<String>()
                    val curiosityIds = mutableSetOf<String>()
                    for (doc in snapshot.documents) {
                        when (doc.getString("itemType")) {
                            TYPE_PROBLEM -> problemIds += doc.id
                            TYPE_CURIOSITY -> curiosityIds += doc.id
                        }
                    }
                    _bookmarkedProblemIds.value = problemIds
                    _bookmarkedCuriosityIds.value = curiosityIds
                }
            }

        userListeners += db.collection(COL_USERS).document(uid).collection(COL_REACTIONS)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    val upvoted = mutableSetOf<String>()
                    val sparked = mutableSetOf<String>()
                    for (doc in snapshot.documents) {
                        when (doc.getString("itemType")) {
                            TYPE_PROBLEM -> upvoted += doc.id
                            TYPE_CURIOSITY -> sparked += doc.id
                        }
                    }
                    _upvotedProblemIds.value = upvoted
                    _sparkedCuriosityIds.value = sparked
                }
            }
    }

    override suspend fun signInWithGoogleIdToken(idToken: String): Result<UserProfile> = runCatching {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        val result = auth.signInWithCredential(credential).await()
        val fbUser = result.user ?: error("Google sign-in returned no user.")
        val userRef = db.collection(COL_USERS).document(fbUser.uid)
        val existing = userRef.get().await()
        val profile = if (existing.exists()) {
            existing.toObject(UserProfile::class.java)?.copy(
                uid = fbUser.uid,
                displayName = fbUser.displayName ?: existing.getString("displayName").orEmpty(),
                email = fbUser.email ?: existing.getString("email").orEmpty(),
                photoUrl = fbUser.photoUrl?.toString().orEmpty()
            ) ?: UserProfile(uid = fbUser.uid)
        } else {
            UserProfile(
                uid = fbUser.uid,
                displayName = fbUser.displayName ?: "CurioSolve User",
                email = fbUser.email.orEmpty(),
                photoUrl = fbUser.photoUrl?.toString().orEmpty()
            )
        }
        userRef.set(profile).await()
        _currentUser.value = profile
        attachUserListeners(fbUser.uid)
        profile
    }

    override suspend fun signInDemo(displayName: String, email: String): Result<UserProfile> {
        return Result.failure(
            UnsupportedOperationException("Use Google Sign-In when connected to Firebase.")
        )
    }

    override suspend fun signOut() {
        auth.signOut()
        clearUserListeners()
        _currentUser.value = null
        _purchases.value = emptyList()
        _bookmarkedProblemIds.value = emptySet()
        _bookmarkedCuriosityIds.value = emptySet()
        _upvotedProblemIds.value = emptySet()
        _sparkedCuriosityIds.value = emptySet()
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
    ): Result<Problem> = runCatching {
        val user = _currentUser.value ?: error("Please sign in with Google first.")
        val docRef = db.collection(COL_PROBLEMS).document()
        val now = System.currentTimeMillis()
        val hasInitialSolution = !initialSolutionContent.isNullOrBlank()

        val problem = Problem(
            id = docRef.id,
            title = title.trim(),
            description = description.trim(),
            category = category.name,
            difficulty = difficulty.name,
            priceCents = priceCents.coerceAtLeast(0L),
            status = ProblemStatus.OPEN.name,
            authorId = user.uid,
            authorName = user.displayName,
            tags = tags,
            solutionCount = if (hasInitialSolution) 1 else 0,
            curiosityVotes = 1,
            createdAt = now,
            updatedAt = now
        )

        val batch = db.batch()
        batch.set(docRef, problem)
        if (hasInitialSolution) {
            val content = initialSolutionContent!!.trim()
            val preview = initialSolutionPreview?.trim()?.ifEmpty { null }
                ?: content.take(120).let { if (content.length > 120) "$it..." else it }
            val solRef = docRef.collection(COL_SOLUTIONS).document()
            val solution = Solution(
                id = solRef.id,
                problemId = docRef.id,
                authorId = user.uid,
                authorName = user.displayName,
                previewText = preview,
                contentText = content,
                priceCents = priceCents.coerceAtLeast(0L),
                createdAt = now
            )
            batch.set(solRef, solution)
        }
        batch.update(db.collection(COL_USERS).document(user.uid), "postedCount", FieldValue.increment(1))
        batch.commit().await()
        problem
    }

    override suspend fun loadSolutions(problemId: String): Result<List<Solution>> = runCatching {
        val snapshot = db.collection(COL_PROBLEMS)
            .document(problemId)
            .collection(COL_SOLUTIONS)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get()
            .await()

        val list = snapshot.documents.mapNotNull { doc ->
            doc.toObject(Solution::class.java)?.copy(id = doc.id, problemId = problemId)
        }
        _solutionsByProblem.value = _solutionsByProblem.value + (problemId to list)
        list
    }

    override suspend fun submitSolution(
        problemId: String,
        previewText: String,
        contentText: String,
        priceCents: Long
    ): Result<Solution> = runCatching {
        val user = _currentUser.value ?: error("Please sign in with Google first.")
        val problemRef = db.collection(COL_PROBLEMS).document(problemId)
        val solRef = problemRef.collection(COL_SOLUTIONS).document()
        val now = System.currentTimeMillis()
        val cleanContent = contentText.trim()
        val cleanPreview = previewText.trim().ifEmpty {
            cleanContent.take(120).let { if (cleanContent.length > 120) "$it..." else it }
        }

        val solution = Solution(
            id = solRef.id,
            problemId = problemId,
            authorId = user.uid,
            authorName = user.displayName,
            previewText = cleanPreview,
            contentText = cleanContent,
            priceCents = priceCents.coerceAtLeast(0L),
            createdAt = now
        )

        val batch = db.batch()
        batch.set(solRef, solution)
        batch.update(
            problemRef,
            mapOf("solutionCount" to FieldValue.increment(1), "updatedAt" to now)
        )
        batch.commit().await()
        loadSolutions(problemId)
        solution
    }

    override suspend fun purchaseSolution(problemId: String, solutionId: String): Result<Purchase> = runCatching {
        val buyer = _currentUser.value ?: error("Please sign in with Google first.")
        val purchaseId = "${buyer.uid}_$solutionId"
        val purchaseRef = db.collection(COL_PURCHASES).document(purchaseId)
        val problemRef = db.collection(COL_PROBLEMS).document(problemId)
        val solutionRef = problemRef.collection(COL_SOLUTIONS).document(solutionId)

        val purchase = db.runTransaction { tx ->
            val existing = tx.get(purchaseRef)
            if (existing.exists()) {
                return@runTransaction existing.toObject(Purchase::class.java)!!.copy(id = purchaseId)
            }
            val problem = tx.get(problemRef).toObject(Problem::class.java)
                ?: error("Problem not found.")
            val solution = tx.get(solutionRef).toObject(Solution::class.java)
                ?: error("Solution not found.")

            val record = Purchase(
                id = purchaseId,
                buyerId = buyer.uid,
                problemId = problemId,
                problemTitle = problem.title,
                solutionId = solutionId,
                sellerId = solution.authorId,
                sellerName = solution.authorName,
                amountCents = solution.priceCents,
                currency = solution.currency,
                purchasedAt = System.currentTimeMillis()
            )
            tx.set(purchaseRef, record)
            tx.update(solutionRef, "purchaseCount", FieldValue.increment(1))
            tx.update(
                db.collection(COL_USERS).document(buyer.uid),
                "totalSpentCents", FieldValue.increment(solution.priceCents)
            )
            if (solution.authorId.isNotBlank() && solution.authorId != buyer.uid) {
                tx.update(
                    db.collection(COL_USERS).document(solution.authorId),
                    mapOf(
                        "totalEarnedCents" to FieldValue.increment(solution.priceCents),
                        "soldCount" to FieldValue.increment(1)
                    )
                )
            }
            record
        }.await()

        loadSolutions(problemId)
        purchase
    }

    override suspend fun acceptSolution(problemId: String, solutionId: String): Result<Unit> = runCatching {
        val problemRef = db.collection(COL_PROBLEMS).document(problemId)
        val batch = db.batch()
        batch.update(problemRef.collection(COL_SOLUTIONS).document(solutionId), "accepted", true)
        batch.update(
            problemRef,
            mapOf("status" to ProblemStatus.SOLVED.name, "updatedAt" to System.currentTimeMillis())
        )
        batch.commit().await()
        loadSolutions(problemId)
    }

    override suspend fun toggleProblemCuriosityVote(problemId: String): Result<Unit> = runCatching {
        val uid = _currentUser.value?.uid ?: error("Please sign in with Google to upvote.")
        val reactionRef = db.collection(COL_USERS).document(uid).collection(COL_REACTIONS).document(problemId)
        val problemRef = db.collection(COL_PROBLEMS).document(problemId)
        db.runTransaction { tx ->
            val exists = tx.get(reactionRef).exists()
            if (exists) {
                tx.delete(reactionRef)
                tx.update(problemRef, "curiosityVotes", FieldValue.increment(-1))
            } else {
                tx.set(reactionRef, mapOf("itemType" to TYPE_PROBLEM, "createdAt" to System.currentTimeMillis()))
                tx.update(problemRef, "curiosityVotes", FieldValue.increment(1))
            }
        }.await()
    }

    override suspend fun toggleProblemBookmark(problemId: String): Result<Unit> = runCatching {
        val uid = _currentUser.value?.uid ?: error("Please sign in with Google to save bookmarks.")
        val ref = db.collection(COL_USERS).document(uid).collection(COL_BOOKMARKS).document(problemId)
        if (problemId in _bookmarkedProblemIds.value) {
            ref.delete().await()
        } else {
            ref.set(mapOf("itemType" to TYPE_PROBLEM, "savedAt" to System.currentTimeMillis())).await()
        }
    }

    override suspend fun postCuriosity(
        prompt: String,
        summary: String,
        category: ProblemCategory
    ): Result<CuriosityCard> = runCatching {
        val user = _currentUser.value ?: error("Please sign in with Google first.")
        val docRef = db.collection(COL_CURIOSITIES).document()
        val card = CuriosityCard(
            id = docRef.id,
            prompt = prompt.trim(),
            summary = summary.trim(),
            category = category.name,
            authorId = user.uid,
            authorName = user.displayName,
            sparks = 1,
            createdAt = System.currentTimeMillis()
        )
        docRef.set(card).await()
        card
    }

    override suspend fun toggleCuriositySpark(curiosityId: String): Result<Unit> = runCatching {
        val uid = _currentUser.value?.uid ?: error("Please sign in with Google to spark ideas.")
        val reactionRef = db.collection(COL_USERS).document(uid).collection(COL_REACTIONS).document(curiosityId)
        val cardRef = db.collection(COL_CURIOSITIES).document(curiosityId)
        db.runTransaction { tx ->
            val exists = tx.get(reactionRef).exists()
            if (exists) {
                tx.delete(reactionRef)
                tx.update(cardRef, "sparks", FieldValue.increment(-1))
            } else {
                tx.set(reactionRef, mapOf("itemType" to TYPE_CURIOSITY, "createdAt" to System.currentTimeMillis()))
                tx.update(cardRef, "sparks", FieldValue.increment(1))
            }
        }.await()
    }

    override suspend fun toggleCuriosityBookmark(curiosityId: String): Result<Unit> = runCatching {
        val uid = _currentUser.value?.uid ?: error("Please sign in with Google to bookmark curiosities.")
        val ref = db.collection(COL_USERS).document(uid).collection(COL_BOOKMARKS).document(curiosityId)
        if (curiosityId in _bookmarkedCuriosityIds.value) {
            ref.delete().await()
        } else {
            ref.set(mapOf("itemType" to TYPE_CURIOSITY, "savedAt" to System.currentTimeMillis())).await()
        }
    }

    private companion object {
        const val COL_USERS = "users"
        const val COL_PROBLEMS = "problems"
        const val COL_SOLUTIONS = "solutions"
        const val COL_PURCHASES = "purchases"
        const val COL_CURIOSITIES = "curiosities"
        const val COL_BOOKMARKS = "bookmarks"
        const val COL_REACTIONS = "reactions"
        const val TYPE_PROBLEM = "PROBLEM"
        const val TYPE_CURIOSITY = "CURIOSITY"
    }
}
