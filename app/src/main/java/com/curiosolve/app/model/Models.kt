package com.curiosolve.app.model

import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

enum class DataBackendMode(val label: String) {
    FIREBASE("Google Cloud Firestore"),
    LOCAL_DEMO("Local Demo Mode")
}

enum class ProblemCategory(val label: String) {
    TECH("Tech"),
    SCIENCE("Science"),
    MATH("Math"),
    BUSINESS("Business"),
    DESIGN("Design"),
    DAILY_LIFE("Daily Life");

    companion object {
        fun fromName(raw: String?): ProblemCategory =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) || it.label.equals(raw, ignoreCase = true) }
                ?: TECH
    }
}

enum class Difficulty(val label: String) {
    EASY("Easy"),
    MEDIUM("Medium"),
    HARD("Hard");

    companion object {
        fun fromName(raw: String?): Difficulty =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) || it.label.equals(raw, ignoreCase = true) }
                ?: MEDIUM
    }
}

enum class ProblemStatus(val label: String) {
    OPEN("Open"),
    SOLVED("Solved"),
    SOLD("Sold");

    companion object {
        fun fromName(raw: String?): ProblemStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) || it.label.equals(raw, ignoreCase = true) }
                ?: OPEN
    }
}

enum class MarketSort(val label: String) {
    NEWEST("Newest"),
    MOST_CURIOUS("Most Curious"),
    HIGHEST_PRICE("Highest Price"),
    LOWEST_PRICE("Lowest Price")
}

enum class PriceFilter(val label: String) {
    ALL("All Prices"),
    FREE("Free"),
    PAID("Paid")
}

data class UserProfile(
    val uid: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val bio: String = "Curious mind & problem solver.",
    val totalEarnedCents: Long = 0L,
    val totalSpentCents: Long = 0L,
    val postedCount: Int = 0,
    val soldCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

data class Problem(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = ProblemCategory.TECH.name,
    val difficulty: String = Difficulty.MEDIUM.name,
    val priceCents: Long = 0L,
    val currency: String = "USD",
    val status: String = ProblemStatus.OPEN.name,
    val authorId: String = "",
    val authorName: String = "",
    val tags: List<String> = emptyList(),
    val solutionCount: Int = 0,
    val curiosityVotes: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val isFree: Boolean get() = priceCents <= 0L
    val categoryEnum: ProblemCategory get() = ProblemCategory.fromName(category)
    val difficultyEnum: Difficulty get() = Difficulty.fromName(difficulty)
    val statusEnum: ProblemStatus get() = ProblemStatus.fromName(status)
}

data class Solution(
    val id: String = "",
    val problemId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val previewText: String = "",
    val contentText: String = "",
    val priceCents: Long = 0L,
    val currency: String = "USD",
    val accepted: Boolean = false,
    val purchaseCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
) {
    val isFree: Boolean get() = priceCents <= 0L
}

data class Purchase(
    val id: String = "",
    val buyerId: String = "",
    val problemId: String = "",
    val problemTitle: String = "",
    val solutionId: String = "",
    val sellerId: String = "",
    val sellerName: String = "",
    val amountCents: Long = 0L,
    val currency: String = "USD",
    val purchasedAt: Long = System.currentTimeMillis()
)

data class CuriosityCard(
    val id: String = "",
    val prompt: String = "",
    val summary: String = "",
    val category: String = ProblemCategory.SCIENCE.name,
    val authorId: String = "",
    val authorName: String = "",
    val sparks: Int = 0,
    val relatedProblemId: String? = null,
    val createdAt: Long = System.currentTimeMillis()
) {
    val categoryEnum: ProblemCategory get() = ProblemCategory.fromName(category)
}

data class MarketFilter(
    val query: String = "",
    val category: ProblemCategory? = null,
    val status: ProblemStatus? = null,
    val priceFilter: PriceFilter = PriceFilter.ALL,
    val sort: MarketSort = MarketSort.NEWEST
)

data class PostProblemDraft(
    val title: String = "",
    val description: String = "",
    val category: ProblemCategory = ProblemCategory.TECH,
    val difficulty: Difficulty = Difficulty.MEDIUM,
    val priceInput: String = "",
    val tagsInput: String = "",
    val includeSolution: Boolean = false,
    val solutionPreview: String = "",
    val solutionContent: String = ""
)

object Formatters {
    fun formatPrice(priceCents: Long, currencyCode: String = "USD"): String {
        if (priceCents <= 0L) return "Free"
        return try {
            val formatter = NumberFormat.getCurrencyInstance(Locale.US)
            formatter.currency = Currency.getInstance(currencyCode)
            formatter.format(priceCents / 100.0)
        } catch (_: Exception) {
            "$${String.format(Locale.US, "%.2f", priceCents / 100.0)}"
        }
    }

    fun parsePriceToCents(raw: String): Long? {
        val cleaned = raw.trim().replace("$", "").replace(",", "")
        if (cleaned.isEmpty()) return 0L
        val parsed = cleaned.toDoubleOrNull() ?: return null
        if (parsed < 0.0 || parsed > 100_000.0) return null
        return kotlin.math.round(parsed * 100.0).toLong()
    }

    fun parseTags(raw: String): List<String> =
        raw.split(",", "#", "\n")
            .map { it.trim().lowercase(Locale.US) }
            .filter { it.isNotEmpty() }
            .distinct()
            .take(5)

    fun relativeTime(timestampMs: Long, nowMs: Long = System.currentTimeMillis()): String {
        val diffSec = ((nowMs - timestampMs) / 1000L).coerceAtLeast(0L)
        return when {
            diffSec < 60L -> "Just now"
            diffSec < 3600L -> "${diffSec / 60L}m ago"
            diffSec < 86_400L -> "${diffSec / 3600L}h ago"
            diffSec < 604_800L -> "${diffSec / 86_400L}d ago"
            else -> "${diffSec / 604_800L}w ago"
        }
    }
}

object ProblemFiltering {
    fun apply(problems: List<Problem>, filter: MarketFilter): List<Problem> {
        val trimmedQuery = filter.query.trim().lowercase(Locale.US)
        val filtered = problems.filter { problem ->
            val matchesCategory = filter.category == null || problem.categoryEnum == filter.category
            val matchesStatus = filter.status == null || problem.statusEnum == filter.status
            val matchesPrice = when (filter.priceFilter) {
                PriceFilter.ALL -> true
                PriceFilter.FREE -> problem.isFree
                PriceFilter.PAID -> !problem.isFree
            }
            val matchesQuery = trimmedQuery.isEmpty() ||
                problem.title.lowercase(Locale.US).contains(trimmedQuery) ||
                problem.description.lowercase(Locale.US).contains(trimmedQuery) ||
                problem.authorName.lowercase(Locale.US).contains(trimmedQuery) ||
                problem.tags.any { it.lowercase(Locale.US).contains(trimmedQuery) }

            matchesCategory && matchesStatus && matchesPrice && matchesQuery
        }

        return when (filter.sort) {
            MarketSort.NEWEST -> filtered.sortedByDescending { it.createdAt }
            MarketSort.MOST_CURIOUS -> filtered.sortedByDescending { it.curiosityVotes }
            MarketSort.HIGHEST_PRICE -> filtered.sortedByDescending { it.priceCents }
            MarketSort.LOWEST_PRICE -> filtered.sortedBy { it.priceCents }
        }
    }
}
