# CurioSolve (Android)

**Set problems, sell solutions, stay curious.**

CurioSolve is a native Android app built with **Kotlin**, **Jetpack Compose**, **Material 3**, and **Google Firebase (Cloud Firestore + Google Sign-In)**.

## Features
- **Marketplace** — Browse, search, filter (category, price, sort), upvote, and bookmark problems and bounties.
- **Problem Details & Solutions** — Read full problems, preview paid solutions, unlock/buy answers, submit free or paid solutions, and accept winning answers.
- **Curiosity Feed** — Explore sparks and open questions, upvote ("Spark") ideas, bookmark them, share your own *Wonder*, or turn any curiosity straight into a marketplace problem with one tap.
- **Set a Problem / Sell a Solution** — Publish new challenges or toggle **"Sell a ready-made solution?"** to attach a public teaser and locked full answer.
- **Profile & Google Data Sync** — Shows live connection status (**Cloud Sync** vs **Demo Mode**), stats (`Posted`, `Sold`, `Earned`, `Saved`), and tabs for **My Posts**, **Bought**, and **Saved**.

## Project Structure
```text
CurioSolve/
├── app/src/main/java/com/curiosolve/app/
│   ├── CurioSolveApp.kt            # Selects Firestore or LocalDemoRepository automatically
│   ├── MainActivity.kt
│   ├── model/Models.kt             # Domain models, formatters, filtering logic
│   ├── data/
│   │   ├── CurioSolveRepository.kt
│   │   ├── DemoSeedData.kt
│   │   ├── LocalDemoRepository.kt  # Out-of-the-box local persistence (Gson + SharedPreferences)
│   │   ├── FirestoreCurioSolveRepository.kt # Live Google Cloud Firestore + Auth
│   │   └── GoogleAuthHelper.kt     # AndroidX Credential Manager Google Sign-In
│   └── ui/
│       ├── theme/Theme.kt
│       ├── components/CommonComponents.kt
│       ├── CurioSolveViewModel.kt
│       ├── CurioSolveRoot.kt
│       └── screens/
│           ├── MarketplaceScreen.kt
│           ├── ProblemDetailScreen.kt
│           ├── CuriosityScreen.kt
│           ├── PostProblemScreen.kt
│           └── ProfileScreen.kt
├── app/src/test/.../CurioSolveLogicTest.kt
├── firestore.rules
├── firestore.indexes.json
└── FIREBASE_SETUP.md
```

## Build & Test
```bash
gradle testDebugUnitTest assembleDebug
```
The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

To connect live Google Cloud Firestore and Google Sign-In, follow [FIREBASE_SETUP.md](FIREBASE_SETUP.md).
