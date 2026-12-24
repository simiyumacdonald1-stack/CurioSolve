package com.curiosolve.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.curiosolve.app.data.CurioSolveRepository
import com.curiosolve.app.model.CuriosityCard
import com.curiosolve.app.model.DataBackendMode
import com.curiosolve.app.model.Difficulty
import com.curiosolve.app.model.Formatters
import com.curiosolve.app.model.MarketFilter
import com.curiosolve.app.model.MarketSort
import com.curiosolve.app.model.PostProblemDraft
import com.curiosolve.app.model.PriceFilter
import com.curiosolve.app.model.Problem
import com.curiosolve.app.model.ProblemCategory
import com.curiosolve.app.model.ProblemFiltering
import com.curiosolve.app.model.ProblemStatus
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CurioSolveViewModel(
    private val repository: CurioSolveRepository
) : ViewModel() {

    val backendMode: DataBackendMode = repository.backendMode
    val currentUser = repository.currentUser
    val problems = repository.problems
    val solutionsByProblem = repository.solutionsByProblem
    val curiosities = repository.curiosities
    val purchases = repository.purchases
    val bookmarkedProblemIds = repository.bookmarkedProblemIds
    val bookmarkedCuriosityIds = repository.bookmarkedCuriosityIds
    val sparkedCuriosityIds = repository.sparkedCuriosityIds
    val upvotedProblemIds = repository.upvotedProblemIds

    private val _marketFilter = MutableStateFlow(MarketFilter())
    val marketFilter: StateFlow<MarketFilter> = _marketFilter.asStateFlow()

    val filteredProblems: StateFlow<List<Problem>> = combine(problems, _marketFilter) { list, filter ->
        ProblemFiltering.apply(list, filter)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), repository.problems.value)

    private val _curiosityCategoryFilter = MutableStateFlow<ProblemCategory?>(null)
    val curiosityCategoryFilter: StateFlow<ProblemCategory?> = _curiosityCategoryFilter.asStateFlow()

    val filteredCuriosities: StateFlow<List<CuriosityCard>> =
        combine(curiosities, _curiosityCategoryFilter) { list, cat ->
            if (cat == null) list else list.filter { it.categoryEnum == cat }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), repository.curiosities.value)

    private val _draft = MutableStateFlow(PostProblemDraft())
    val draft: StateFlow<PostProblemDraft> = _draft.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    fun updateSearchQuery(query: String) {
        _marketFilter.value = _marketFilter.value.copy(query = query)
    }

    fun selectMarketCategory(category: ProblemCategory?) {
        _marketFilter.value = _marketFilter.value.copy(category = category)
    }

    fun selectMarketStatus(status: ProblemStatus?) {
        _marketFilter.value = _marketFilter.value.copy(status = status)
    }

    fun selectPriceFilter(priceFilter: PriceFilter) {
        _marketFilter.value = _marketFilter.value.copy(priceFilter = priceFilter)
    }

    fun selectSort(sort: MarketSort) {
        _marketFilter.value = _marketFilter.value.copy(sort = sort)
    }

    fun selectCuriosityCategory(category: ProblemCategory?) {
        _curiosityCategoryFilter.value = category
    }

    fun updateDraft(transform: (PostProblemDraft) -> PostProblemDraft) {
        _draft.value = transform(_draft.value)
    }

    fun prefillDraftFromCuriosity(card: CuriosityCard) {
        _draft.value = PostProblemDraft(
            title = card.prompt.take(90),
            description = "Inspired by a curiosity spark:\n${card.summary}\n\nWhat practical solution or model can solve this?",
            category = card.categoryEnum,
            difficulty = Difficulty.MEDIUM,
            tagsInput = card.categoryEnum.label.lowercase()
        )
    }

    fun loadSolutions(problemId: String) {
        viewModelScope.launch {
            repository.loadSolutions(problemId).onFailure {
                _messages.tryEmit(it.message ?: "Could not load solutions.")
            }
        }
    }

    fun publishDraft(onSuccess: (String) -> Unit) {
        val current = _draft.value
        val priceCents = Formatters.parsePriceToCents(current.priceInput)
        if (priceCents == null) {
            _messages.tryEmit("Enter a valid price (e.g. 0 or 12.50).")
            return
        }
        val tags = Formatters.parseTags(current.tagsInput)

        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.postProblem(
                title = current.title,
                description = current.description,
                category = current.category,
                difficulty = current.difficulty,
                priceCents = priceCents,
                tags = tags,
                initialSolutionPreview = if (current.includeSolution) current.solutionPreview else null,
                initialSolutionContent = if (current.includeSolution) current.solutionContent else null
            )
            _isBusy.value = false
            result.onSuccess { created ->
                _draft.value = PostProblemDraft()
                _messages.tryEmit("Problem published to the marketplace!")
                onSuccess(created.id)
            }.onFailure { err ->
                _messages.tryEmit(err.message ?: "Failed to publish problem.")
            }
        }
    }

    fun submitSolution(
        problemId: String,
        previewText: String,
        contentText: String,
        priceInput: String,
        onSuccess: () -> Unit
    ) {
        val priceCents = Formatters.parsePriceToCents(priceInput)
        if (priceCents == null) {
            _messages.tryEmit("Enter a valid solution price (0 for Free).")
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.submitSolution(
                problemId = problemId,
                previewText = previewText,
                contentText = contentText,
                priceCents = priceCents
            )
            _isBusy.value = false
            result.onSuccess {
                _messages.tryEmit(
                    if (priceCents > 0) "Solution listed for sale!" else "Free solution posted!"
                )
                onSuccess()
            }.onFailure {
                _messages.tryEmit(it.message ?: "Could not submit solution.")
            }
        }
    }

    fun purchaseSolution(problemId: String, solutionId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.purchaseSolution(problemId, solutionId)
            _isBusy.value = false
            result.onSuccess { purchase ->
                val label = if (purchase.amountCents > 0) {
                    "Unlocked for ${Formatters.formatPrice(purchase.amountCents, purchase.currency)}!"
                } else {
                    "Free solution unlocked!"
                }
                _messages.tryEmit(label)
            }.onFailure {
                _messages.tryEmit(it.message ?: "Purchase failed.")
            }
        }
    }

    fun acceptSolution(problemId: String, solutionId: String) {
        viewModelScope.launch {
            repository.acceptSolution(problemId, solutionId)
                .onSuccess { _messages.tryEmit("Marked as solved!") }
                .onFailure { _messages.tryEmit(it.message ?: "Could not mark solution as accepted.") }
        }
    }

    fun toggleProblemUpvote(problemId: String) {
        viewModelScope.launch {
            repository.toggleProblemCuriosityVote(problemId)
                .onFailure { _messages.tryEmit(it.message ?: "Sign in required to upvote.") }
        }
    }

    fun toggleProblemBookmark(problemId: String) {
        viewModelScope.launch {
            val wasSaved = problemId in bookmarkedProblemIds.value
            repository.toggleProblemBookmark(problemId)
                .onSuccess {
                    _messages.tryEmit(if (wasSaved) "Removed from saved." else "Saved to bookmarks.")
                }
                .onFailure { _messages.tryEmit(it.message ?: "Sign in required to bookmark.") }
        }
    }

    fun postCuriosity(
        prompt: String,
        summary: String,
        category: ProblemCategory,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.postCuriosity(prompt, summary, category)
            _isBusy.value = false
            result.onSuccess {
                _messages.tryEmit("Curiosity spark shared!")
                onSuccess()
            }.onFailure {
                _messages.tryEmit(it.message ?: "Could not share curiosity.")
            }
        }
    }

    fun toggleCuriositySpark(curiosityId: String) {
        viewModelScope.launch {
            repository.toggleCuriositySpark(curiosityId)
                .onFailure { _messages.tryEmit(it.message ?: "Sign in required to spark.") }
        }
    }

    fun toggleCuriosityBookmark(curiosityId: String) {
        viewModelScope.launch {
            val wasSaved = curiosityId in bookmarkedCuriosityIds.value
            repository.toggleCuriosityBookmark(curiosityId)
                .onSuccess {
                    _messages.tryEmit(if (wasSaved) "Removed curiosity bookmark." else "Curiosity saved!")
                }
                .onFailure { _messages.tryEmit(it.message ?: "Sign in required to save.") }
        }
    }

    fun signInWithGoogleToken(idToken: String) {
        viewModelScope.launch {
            _isBusy.value = true
            repository.signInWithGoogleIdToken(idToken)
                .onSuccess { _messages.tryEmit("Signed in as ${it.displayName}!") }
                .onFailure { _messages.tryEmit(it.message ?: "Google Sign-In failed.") }
            _isBusy.value = false
        }
    }

    fun signInDemo() {
        viewModelScope.launch {
            repository.signInDemo()
                .onSuccess { _messages.tryEmit("Signed in to Demo Profile.") }
                .onFailure { _messages.tryEmit(it.message ?: "Demo sign-in unavailable.") }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            repository.signOut()
            _messages.tryEmit("Signed out.")
        }
    }

    fun showMessage(text: String) {
        _messages.tryEmit(text)
    }

    class Factory(private val repository: CurioSolveRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CurioSolveViewModel(repository) as T
        }
    }
}
