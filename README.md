# CampusSwap

A campus-scoped secondhand item swap board for students to post, browse, and trade items
(textbooks, electronics, dorm stuff, etc.) with people on their own campus. See
[campus-swap-app-plan.md](campus-swap-app-plan.md) for the original project plan — the app has
since grown past that plan's scope (per-listing chat and swap offers were both "stretch goals"
that made it in).

## Status: V1.0

Feature-complete MVP. Every screen in the nav graph is wired to real Firestore/Storage data —
nothing left in the app is a placeholder.

## Features

- **Auth** — email/password sign-up and sign-in (Firebase Auth).
- **Browse** — real-time list of active listings, text search, and category filter chips.
- **Item Detail** — full-size photo (tap to view fullscreen), "I'm interested" with a visible
  interest list, swap offers (propose one of your own items and/or a cash top-up), mark as
  sold, edit/delete your own listings.
- **Post / Edit Item** — title/description/price/category/condition form, photo picker with
  on-device compression before upload, "open to swap" toggle with trade preferences.
- **My Listings** — everything you've posted, with status (Active/Sold/Traded).
- **Profile** — editable name/major/avatar, sign out.
- **Chat** — one conversation thread per (item, buyer) pair, started from "Message Seller" on
  an item; conversation list shows the other participant and last message.
- **Currency** — prices are in Philippine Pesos (₱).

## Tech stack

- Kotlin + Jetpack Compose (Material 3), Navigation Compose for the nav graph (Auth ⇄ Main,
  with Item Detail/Post/Chat as full-screen destinations over the bottom-nav Main graph).
- **Firebase**: Auth (email/password), Firestore (items/users/conversations + subcollections,
  real-time listeners), Storage (item photos + profile avatars).
- **Room** as an offline-friendly read cache — the UI reads from Room; a background job mirrors
  Firestore's real-time listener into Room, so `ItemRepository` is the single source of truth
  writes go through.
- Manual DI (`di/AppContainer`, no Hilt), Coil for async image loading.

## Architecture

- `data/model` — plain Kotlin data classes (`Item`, `User`, `InterestEntry`, `SwapOffer`,
  `Conversation`, `ChatMessage`).
- `data/local` — Room (`ItemEntity`, `ItemDao`, `CampusSwapDatabase`).
- `data/remote` — one data source per Firebase surface (`FirestoreItemDataSource`,
  `FirestoreUserDataSource`, `FirestoreChatDataSource`, `FirebaseAuthDataSource`,
  `StorageDataSource`). Callers never see Firestore/Storage types directly.
- `data/repository` — `ItemRepository`, `UserRepository`, `ChatRepository`, `AuthRepository`.
- `di/AppContainer` — hands out repositories to every screen's ViewModel.
- `navigation` — `Screen` (routes), `CampusSwapNavGraph` (Auth vs Main), `MainScaffold`
  (bottom-nav tabs: Browse / My Listings / Profile).
- `ui/<feature>` — one package per screen, each with `Screen` + `ViewModel` + `UiState`.

## Security

`firestore.rules` at the repo root holds the real production security rules — the project no
longer runs on Firestore's default test-mode rules (those auto-expire 30 days after project
creation and deny everything after). Rules enforce, per collection:

- `items` — anyone signed in can read; only the poster (`postedBy == request.auth.uid`) can
  update/delete their own listing, and can't reassign it to someone else's uid.
- `items/{id}/interests`, `items/{id}/offers` — readable by any signed-in user (shown to every
  viewer, not just the owner); writes are scoped to the acting user (an interest entry can only
  be written by the user it's keyed on; only the item's owner can accept/decline an offer).
- `users` — self-only read/write.
- `conversations` and their `messages` — readable/writable only by participants
  (`request.auth.uid in participantIds`); a message's `senderId` must match the caller, so one
  participant can't spoof messages as the other.

**This file has to be pasted into Firebase Console → Firestore Database → Rules and published
by hand** — there's no Firebase CLI project (`firebase.json`) wired up in this repo yet, so
edits here don't deploy themselves.

## First-time setup

### 1. Open the project
Open this folder (`CampusSwap/`) in Android Studio via **File → Open**. It will prompt to sync
Gradle — accept the suggested Gradle version if asked, since no wrapper jar is checked in yet
(Android Studio generates it on first sync).

### 2. Create the Firebase project (you have to do this in the browser)
1. Go to the [Firebase console](https://console.firebase.google.com/) and click **Add project**.
2. Once created, click **Add app → Android**. Package name must be exactly: `com.campusswap.app`
3. Download the generated **`google-services.json`** and place it at `app/google-services.json`
   (same folder as `app/build.gradle.kts`). It's gitignored since it contains project-specific
   keys — share it directly with teammates rather than committing it.

### 3. Enable Auth + Firestore + Storage in the console
1. **Build → Authentication → Get started → Sign-in method → Email/Password → Enable.**
2. **Build → Firestore Database → Create database.**
3. **Build → Storage → Get started** (used for item photos and profile avatars).
4. Paste the contents of this repo's `firestore.rules` into **Firestore Database → Rules** and
   click **Publish** — don't leave it on the default test-mode rules.

### 4. Sync and run
Back in Android Studio, sync Gradle again (it'll pick up `google-services.json` now) and run on
an emulator or device.

## Known limitations / ideas for V2

- No push notifications (new interest/offer/message requires reopening the app to see).
- Email/password only — no Google Sign-In yet (mentioned as a stretch goal in the original plan).
- No pagination on Browse — every active item loads in one listener.
- "Seed Demo Data" on the Profile screen (debug builds only) posts 10 placeholder listings under
  the signed-in account, for populating Browse without manual data entry.
- No Firebase CLI project set up — rules and any future Cloud Functions are deployed by hand via
  the console.
