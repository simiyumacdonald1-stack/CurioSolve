package com.curiosolve.app

import com.curiosolve.app.data.LocalDemoRepository
import com.curiosolve.app.model.Difficulty
import com.curiosolve.app.model.Formatters
import com.curiosolve.app.model.MarketFilter
import com.curiosolve.app.model.MarketSort
import com.curiosolve.app.model.PriceFilter
import com.curiosolve.app.model.ProblemCategory
import com.curiosolve.app.model.ProblemFiltering
import com.curiosolve.app.model.ProblemStatus
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CurioSolveLogicTest {

    @Test
    fun formatters_parseAndFormatPricesCorrectly() {
        assertEquals("Free", Formatters.formatPrice(0L))
        assertEquals("$12.50", Formatters.formatPrice(1250L))
        assertEquals(0L, Formatters.parsePriceToCents(""))
        assertEquals(1999L, Formatters.parsePriceToCents("$19.99"))
        assertNull(Formatters.parsePriceToCents("-5"))
        assertNull(Formatters.parsePriceToCents("abc"))
    }

    @Test
    fun formatters_parseTagsDeduplicatesAndLimits() {
        val tags = Formatters.parseTags("#Solar, battery, solar, IOT, design, extra1, extra2")
        assertEquals(listOf("solar", "battery", "iot", "design", "extra1"), tags)
    }

    @Test
    fun filtering_filtersByCategoryPriceAndSearch() = runTest {
        val repo = LocalDemoRepository(store = null, autoSignInDefault = true)
        val all = repo.problems.value

        val freeOnly = ProblemFiltering.apply(all, MarketFilter(priceFilter = PriceFilter.FREE))
        assertTrue(freeOnly.isNotEmpty())
        assertTrue(freeOnly.all { it.isFree })

        val techSorted = ProblemFiltering.apply(
            all,
            MarketFilter(category = ProblemCategory.TECH, sort = MarketSort.HIGHEST_PRICE)
        )
        assertTrue(techSorted.all { it.categoryEnum == ProblemCategory.TECH })

        val searchHits = ProblemFiltering.apply(all, MarketFilter(query = "sourdough"))
        assertEquals(1, searchHits.size)
        assertEquals("prob-2", searchHits.first().id)
    }

    @Test
    fun repository_postProblemWithSolutionAndPurchaseFlow() = runTest {
        val repo = LocalDemoRepository(store = null, autoSignInDefault = true)

        val posted = repo.postProblem(
            title = "Water tank level monitor under $15",
            description = "Build a low-power ultrasonic water tank alarm using off-the-shelf modules.",
            category = ProblemCategory.TECH,
            difficulty = Difficulty.MEDIUM,
            priceCents = 900L,
            tags = listOf("water", "diy"),
            initialSolutionPreview = "Use JSN-SR04T with deep sleep ESP8266...",
            initialSolutionContent = "Wire Trig/Echo through a voltage divider and sample once every 15 minutes."
        ).getOrThrow()

        assertEquals(1, posted.solutionCount)
        assertEquals(1, repo.currentUser.value?.postedCount)

        val solutions = repo.loadSolutions(posted.id).getOrThrow()
        assertEquals(1, solutions.size)

        val purchase = repo.purchaseSolution(posted.id, solutions.first().id).getOrThrow()
        assertEquals(900L, purchase.amountCents)
        assertEquals(ProblemStatus.SOLD, repo.problems.value.first { it.id == posted.id }.statusEnum)

        // Accepting solution marks problem solved
        repo.acceptSolution(posted.id, solutions.first().id).getOrThrow()
        assertEquals(ProblemStatus.SOLVED, repo.problems.value.first { it.id == posted.id }.statusEnum)
        assertTrue(repo.solutionsByProblem.value[posted.id]!!.first().accepted)
    }

    @Test
    fun repository_curiositySparkAndBookmarkToggle() = runTest {
        val repo = LocalDemoRepository(store = null, autoSignInDefault = true)

        val card = repo.postCuriosity(
            prompt = "Why do clouds stay flat on the bottom?",
            summary = "Rising moist air hits the lifting condensation level at roughly the same altitude.",
            category = ProblemCategory.SCIENCE
        ).getOrThrow()

        assertNotNull(card.id)
        assertTrue(card.id in repo.sparkedCuriosityIds.value)
        assertEquals(1, repo.curiosities.value.first { it.id == card.id }.sparks)

        // Toggle spark off
        repo.toggleCuriositySpark(card.id).getOrThrow()
        assertFalse(card.id in repo.sparkedCuriosityIds.value)
        assertEquals(0, repo.curiosities.value.first { it.id == card.id }.sparks)

        // Toggle bookmark on
        repo.toggleCuriosityBookmark(card.id).getOrThrow()
        assertTrue(card.id in repo.bookmarkedCuriosityIds.value)
    }

    @Test
    fun repository_requiresSignInToPost() = runTest {
        val repo = LocalDemoRepository(store = null, autoSignInDefault = false)
        val result = repo.postProblem(
            title = "Signed out test",
            description = "This should fail because nobody is signed in yet.",
            category = ProblemCategory.BUSINESS,
            difficulty = Difficulty.EASY,
            priceCents = 0L,
            tags = emptyList()
        )
        assertTrue(result.isFailure)
    }
}
