# Connecting CurioSolve to Google Firebase (Cloud Firestore + Google Sign-In)

CurioSolve works immediately in **Local Demo Mode** so you can explore every screen without credentials. Follow these steps to switch to live **Google Cloud Firestore** storage and **Google Sign-In**:

## 1. Create a Firebase Project
1. Go to the [Firebase Console](https://console.firebase.google.com/).
2. Click **Add project** and name it (e.g., `curiosolve-app`).
3. Register an **Android app** with package name:
   ```text
   com.curiosolve.app
   ```
4. Add your debug SHA-1 fingerprint so Google Sign-In works:
   ```bash
   keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android -keypass android
   ```
5. Download `google-services.json` and place it at:
   ```text
   app/google-services.json
   ```
   `app/build.gradle.kts` automatically detects this file and enables the `com.google.gms.google-services` plugin on the next build.

## 2. Enable Google Sign-In
1. In Firebase Console, open **Authentication → Sign-in method**.
2. Enable **Google** and choose a project support email.
3. Expand **Web SDK configuration** and copy the **Web client ID**.
4. Add it to `gradle.properties` (do not commit secrets if private):
   ```properties
   GOOGLE_WEB_CLIENT_ID=1234567890-abcdef.apps.googleusercontent.com
   ```

## 3. Enable Cloud Firestore & Deploy Rules
1. Open **Build → Firestore Database → Create database**.
2. Start in production mode (or test mode during quick prototyping).
3. Copy the rules from `firestore.rules` into the **Rules** tab and publish them (or deploy with Firebase CLI):
   ```bash
   firebase deploy --only firestore:rules,firestore:indexes
   ```

## 4. Firestore Collections Created Automatically
| Collection | Purpose |
| --- | --- |
| `users/{uid}` | Profile, earnings, posted/sold stats |
| `users/{uid}/bookmarks/{itemId}` | Saved problems & curiosities |
| `users/{uid}/reactions/{itemId}` | Upvotes and curiosity sparks |
| `problems/{problemId}` | Marketplace problems & bounties |
| `problems/{problemId}/solutions/{solutionId}` | Free or paid solutions |
| `purchases/{buyerId}_{solutionId}` | Unlock receipts (prevents duplicate purchases) |
| `curiosities/{curiosityId}` | Curiosity feed cards & sparks |

> **Important production note on payments:** The in-app unlock button records a purchase in Firestore to demonstrate the buy/unlock flow. Before accepting real money in production, connect **Google Play Billing** or **Stripe / M-Pesa** and validate receipts plus paid solution content access inside a backend **Cloud Function** so private `contentText` is never exposed to unverified clients.
