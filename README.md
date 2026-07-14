# CampusSwap

Campus-scoped secondhand item swap board. See [campus-swap-app-plan.md](campus-swap-app-plan.md) for the full project plan.

## What's here so far

- Hand-written Gradle project (Kotlin DSL + version catalog in `gradle/libs.versions.toml`) — no Android Studio wizard was used, so open it via **Open an existing project** rather than **New Project**.
- Package: `com.campusswap.app`, minSdk 26 / targetSdk 34.
- Data layer only, per the plan's architecture:
  - `data/model` — `Item`, `User`, `InterestEntry`
  - `data/local` — Room (`ItemEntity`, `ItemDao`, `CampusSwapDatabase`) as the offline cache
  - `data/remote` — `FirestoreItemDataSource`, `FirebaseAuthDataSource`
  - `data/repository` — `ItemRepository` (Room is the read source of truth; a background job mirrors Firestore's real-time listener into Room), `AuthRepository`
  - `di/AppContainer` — manual DI, built off `CampusSwapApp`
- `MainActivity` is a throwaway placeholder (shows a live count of synced items) just to prove the data layer compiles and wires together end to end. Auth/Browse/Detail/Post/Profile screens and the nav graph are the next phase, per the plan's Day 3-7 split.

## First-time setup

### 1. Open the project
Open this folder (`CampusSwap/`) in Android Studio via **File → Open**. It will prompt to sync Gradle — accept the suggested Gradle version if asked, since no wrapper jar is checked in yet (Android Studio generates it on first sync).

### 2. Create the Firebase project (you have to do this in the browser — I can't create it for you)
1. Go to the [Firebase console](https://console.firebase.google.com/) and click **Add project**. Name it something like `campusswap` (or `campusswap-dev` if you want separate dev/prod projects later).
2. Once created, click **Add app → Android**.
3. For the package name, enter exactly: `com.campusswap.app`
4. Nickname can be anything (e.g. "CampusSwap Android"). Debug signing certificate SHA-1 is optional at this stage — only needed later for Google Sign-In, which is a stretch goal per the plan.
5. Download the generated **`google-services.json`**.
6. Place it at `app/google-services.json` in this project (same folder as `app/build.gradle.kts`). This file is already in `.gitignore` since it contains project-specific keys — if you're on a 2-person team, share it directly (Slack/Drive) rather than committing it, or remove it from `.gitignore` if you'd rather just commit it (common for client-side Firebase config, your call).

### 3. Enable Auth + Firestore in the console
1. **Build → Authentication → Get started → Sign-in method → Email/Password → Enable.**
2. **Build → Firestore Database → Create database.** Start in **test mode** for development (locks down automatically after 30 days — you'll want to write real security rules before submitting/publishing; not done yet in this scaffold).

### 4. Sync and run
Back in Android Studio, sync Gradle again (it'll pick up `google-services.json` now) and run on an emulator or device. You should see "CampusSwap" and "Active listings synced from Firestore: 0" — that confirms Auth/Firestore/Room are all wired correctly.

## Next steps
Follow the plan's Week 1 timeline: Auth screen + ViewModel, then Browse/Item Detail, then Post/Edit Item, wiring each screen's ViewModel to `AppContainer`'s repositories.
