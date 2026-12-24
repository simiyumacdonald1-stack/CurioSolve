package com.curiosolve.app.data

import com.curiosolve.app.model.CuriosityCard
import com.curiosolve.app.model.Difficulty
import com.curiosolve.app.model.Problem
import com.curiosolve.app.model.ProblemCategory
import com.curiosolve.app.model.ProblemStatus
import com.curiosolve.app.model.Solution

object DemoSeedData {
    private const val HOUR_MS = 3_600_000L

    fun sampleProblems(now: Long = System.currentTimeMillis()): List<Problem> = listOf(
        Problem(
            id = "prob-1",
            title = "Cut solar microgrid battery loss during cloudy weeks",
            description = "Our rural clinic runs a 48V LiFePO4 solar setup. After 3 cloudy days, inverter standby draw drains 18% overnight. Looking for a practical load-shedding blueprint and wiring diagram that keeps vaccine refrigeration online without doubling battery capacity.",
            category = ProblemCategory.TECH.name,
            difficulty = Difficulty.HARD.name,
            priceCents = 2500L,
            status = ProblemStatus.OPEN.name,
            authorId = "user-amani",
            authorName = "Amani Okafor",
            tags = listOf("solar", "energy", "offgrid", "hardware"),
            solutionCount = 2,
            curiosityVotes = 42,
            createdAt = now - 2 * HOUR_MS,
            updatedAt = now - 2 * HOUR_MS
        ),
        Problem(
            id = "prob-2",
            title = "Pricing playbook for a local bakery subscription box",
            description = "Customers love our weekend sourdough, yet monthly subscriptions churn after week 2. Selling my validated spreadsheet formula and retention schedule—plus open to smarter tier ideas from business minds.",
            category = ProblemCategory.BUSINESS.name,
            difficulty = Difficulty.MEDIUM.name,
            priceCents = 1200L,
            status = ProblemStatus.SOLVED.name,
            authorId = "user-priya",
            authorName = "Priya Nair",
            tags = listOf("pricing", "subscription", "retail"),
            solutionCount = 1,
            curiosityVotes = 29,
            createdAt = now - 6 * HOUR_MS,
            updatedAt = now - 3 * HOUR_MS
        ),
        Problem(
            id = "prob-3",
            title = "Intuitive proof of why prime gaps can be arbitrarily large",
            description = "Helping high-school students visualize prime numbers without heavy university notation. Need a crisp one-page puzzle and visual analogy that makes factorial gaps click immediately.",
            category = ProblemCategory.MATH.name,
            difficulty = Difficulty.EASY.name,
            priceCents = 0L,
            status = ProblemStatus.SOLVED.name,
            authorId = "user-liam",
            authorName = "Liam Chen",
            tags = listOf("primes", "teaching", "puzzle"),
            solutionCount = 1,
            curiosityVotes = 54,
            createdAt = now - 11 * HOUR_MS,
            updatedAt = now - 8 * HOUR_MS
        ),
        Problem(
            id = "prob-4",
            title = "Compact balcony compost bin with zero fruit flies",
            description = "Apartment dwellers need an odor-free 20L composting system that survives humid summers. Share or sell a tested filter + airflow design using locally available materials.",
            category = ProblemCategory.DAILY_LIFE.name,
            difficulty = Difficulty.EASY.name,
            priceCents = 500L,
            status = ProblemStatus.OPEN.name,
            authorId = "user-sofia",
            authorName = "Sofia Mendes",
            tags = listOf("compost", "diy", "sustainability"),
            solutionCount = 1,
            curiosityVotes = 37,
            createdAt = now - 20 * HOUR_MS,
            updatedAt = now - 15 * HOUR_MS
        ),
        Problem(
            id = "prob-5",
            title = "Design a calm onboarding flow for first-time fintech users",
            description = "Many users abandon KYC right after entering their phone number. Looking for a 4-screen UX teardown and copy deck that builds trust and lifts completion above 70%.",
            category = ProblemCategory.DESIGN.name,
            difficulty = Difficulty.MEDIUM.name,
            priceCents = 1800L,
            status = ProblemStatus.OPEN.name,
            authorId = "user-david",
            authorName = "David Mwangi",
            tags = listOf("ux", "fintech", "onboarding"),
            solutionCount = 1,
            curiosityVotes = 24,
            createdAt = now - 30 * HOUR_MS,
            updatedAt = now - 28 * HOUR_MS
        ),
        Problem(
            id = "prob-6",
            title = "Low-cost soil moisture logger lasting 1 year on AA cells",
            description = "I want to monitor 6 raised beds using LoRa or BLE. Need a deep-sleep duty cycle budget and probe corrosion mitigation plan for red clay soils.",
            category = ProblemCategory.SCIENCE.name,
            difficulty = Difficulty.HARD.name,
            priceCents = 1500L,
            status = ProblemStatus.OPEN.name,
            authorId = "user-hanna",
            authorName = "Hanna Lind",
            tags = listOf("iot", "agriculture", "sensors"),
            solutionCount = 0,
            curiosityVotes = 19,
            createdAt = now - 48 * HOUR_MS,
            updatedAt = now - 48 * HOUR_MS
        )
    )

    fun sampleSolutions(now: Long = System.currentTimeMillis()): Map<String, List<Solution>> = mapOf(
        "prob-1" to listOf(
            Solution(
                id = "sol-1a",
                problemId = "prob-1",
                authorId = "user-tariq",
                authorName = "Tariq Hassan",
                previewText = "Use a dedicated DC-DC 48V→12V rail for the vaccine fridge and relay-cut the main AC inverter from 10 PM to 6 AM...",
                contentText = "1. Move the vaccine fridge to a brushless 12V/24V DC compressor fed by a high-efficiency buck converter (94% vs 78% inverter).\n2. Add a programmable voltage-controlled relay (Victron BMV relay or ESP32) that puts the main AC inverter into Search Mode after 10 PM, cutting standby draw from 35W to <3W.\n3. Reserve the top 25% SOC strictly for medical loads with a second contactor on general clinic lighting.\n4. Result: overnight battery drain drops from 18% to 5.4%.",
                priceCents = 1500L,
                accepted = false,
                purchaseCount = 4,
                createdAt = now - 90 * 60_000L
            ),
            Solution(
                id = "sol-1b",
                problemId = "prob-1",
                authorId = "user-grace",
                authorName = "Grace Wanjiku",
                previewText = "Quick check: verify your inverter's idle eco-mode threshold before adding extra relays.",
                contentText = "Most hybrid inverters ship with Eco/Search Mode disabled by default. Enable a 20W wake threshold and test whether your fridge compressor starts reliably. You can reclaim ~400Wh per night immediately at zero hardware cost.",
                priceCents = 0L,
                accepted = false,
                purchaseCount = 11,
                createdAt = now - 45 * 60_000L
            )
        ),
        "prob-2" to listOf(
            Solution(
                id = "sol-2a",
                problemId = "prob-2",
                authorId = "user-priya",
                authorName = "Priya Nair",
                previewText = "Switching from weekly auto-charge to a 'skip-any-week' bi-weekly credit bundle cut churn by 41%...",
                contentText = "Tier structure that worked:\n• Flex Pack (2 loaves/mo, roll over unused credit 45 days): \$19\n• Weekend Ritual (4 loaves/mo + 1 surprise pastry): \$34\n• Family Table (8 loaves/mo + priority holiday bake): \$62\n\nKey retention trigger: send a 1-tap Thursday SMS ('Bake / Swap / Gift a neighbor'). Gifting prevented 28% of cancellations.",
                priceCents = 1200L,
                accepted = true,
                purchaseCount = 9,
                createdAt = now - 4 * HOUR_MS
            )
        ),
        "prob-3" to listOf(
            Solution(
                id = "sol-3a",
                problemId = "prob-3",
                authorId = "user-liam",
                authorName = "Liam Chen",
                previewText = "Build a 'no-primes corridor' of length N using (N+1)! + 2, (N+1)! + 3, ..., (N+1)! + (N+1).",
                contentText = "Ask students to pick ANY gap size N they want—say N = 100.\nCompute M = 101! (the product of all integers from 1 to 101).\nNow inspect M+2, M+3, ..., M+101:\n• M+2 is divisible by 2\n• M+3 is divisible by 3\n• ... M+101 is divisible by 101!\nEvery single number in that 100-number stretch is guaranteed composite. So prime deserts can be as wide as you ever imagine!",
                priceCents = 0L,
                accepted = true,
                purchaseCount = 31,
                createdAt = now - 9 * HOUR_MS
            )
        ),
        "prob-4" to listOf(
            Solution(
                id = "sol-4a",
                problemId = "prob-4",
                authorId = "user-kenji",
                authorName = "Kenji Sato",
                previewText = "Double-bucket vermicompost stack with 2mm coco-coir cap and silicone gasket keeps flies out 100%...",
                contentText = "Materials: two 20L food-grade buckets, stainless 0.5mm mesh, aquarium activated carbon pad, rubber lid gasket.\nDrill 3mm drainage holes in the inner bucket only. Always bury kitchen scraps under a 3cm layer of damp shredded cardboard + coco coir. Cover the top vent with carbon foam taped tightly—flies can't smell the fermenting sugars.",
                priceCents = 500L,
                accepted = false,
                purchaseCount = 6,
                createdAt = now - 16 * HOUR_MS
            )
        ),
        "prob-5" to listOf(
            Solution(
                id = "sol-5a",
                problemId = "prob-5",
                authorId = "user-maya",
                authorName = "Maya Brooks",
                previewText = "Progressive KYC: let users explore their home dashboard with a live demo balance before asking for ID...",
                contentText = "Screen 1: Value preview ('Send & save in 60 seconds' + clear fee table).\nScreen 2: Phone OTP with automatic clipboard paste and visible security lock note.\nScreen 3: Interactive preview wallet before full verification.\nScreen 4: Just-in-time ID capture with plain-language reason ('Required by regulators to unlock transfers >\$50').",
                priceCents = 1000L,
                accepted = false,
                purchaseCount = 3,
                createdAt = now - 25 * HOUR_MS
            )
        )
    )

    fun sampleCuriosities(now: Long = System.currentTimeMillis()): List<CuriosityCard> = listOf(
        CuriosityCard(
            id = "cur-1",
            prompt = "Why do honeybees build hexagonal cells instead of circles?",
            summary = "Hexagons pack the greatest area with the least total wax perimeter—a geometry shortcut called the Honeycomb Conjecture, finally proved in 1999.",
            category = ProblemCategory.MATH.name,
            authorId = "user-liam",
            authorName = "Liam Chen",
            sparks = 118,
            relatedProblemId = "prob-3",
            createdAt = now - 3 * HOUR_MS
        ),
        CuriosityCard(
            id = "cur-2",
            prompt = "Could passive cooling paint replace small AC units in equatorial cities?",
            summary = "Ultra-white barium sulfate coatings reflect up to 98.1% of sunlight and radiate heat directly into deep space through the 8–13 μm atmospheric window.",
            category = ProblemCategory.SCIENCE.name,
            authorId = "user-hanna",
            authorName = "Hanna Lind",
            sparks = 94,
            createdAt = now - 7 * HOUR_MS
        ),
        CuriosityCard(
            id = "cur-3",
            prompt = "What happens if every local business prices its best solution as a micro-asset?",
            summary = "Instead of rebuilding spreadsheets, layouts, and workflows from scratch, small teams can buy battle-tested answers for \$5–\$25 and ship days faster.",
            category = ProblemCategory.BUSINESS.name,
            authorId = "user-priya",
            authorName = "Priya Nair",
            sparks = 76,
            relatedProblemId = "prob-2",
            createdAt = now - 14 * HOUR_MS
        ),
        CuriosityCard(
            id = "cur-4",
            prompt = "Why does a blank screen feel scarier than a flawed first draft?",
            summary = "Our brain evaluates concrete options much faster than infinite possibilities. Showing a rough template cuts decision fatigue by over half.",
            category = ProblemCategory.DESIGN.name,
            authorId = "user-david",
            authorName = "David Mwangi",
            sparks = 63,
            relatedProblemId = "prob-5",
            createdAt = now - 22 * HOUR_MS
        ),
        CuriosityCard(
            id = "cur-5",
            prompt = "How can a single battery bank survive 5 overcast days without doubling size?",
            summary = "Cutting phantom inverter draw and moving DC-native loads off AC often saves more energy than buying an extra solar panel.",
            category = ProblemCategory.TECH.name,
            authorId = "user-amani",
            authorName = "Amani Okafor",
            sparks = 89,
            relatedProblemId = "prob-1",
            createdAt = now - 32 * HOUR_MS
        )
    )
}
