# CampusSwap — Project Plan

A campus-scoped secondhand textbook/item swap board. Users post items they want to sell or trade, browse what others have posted, and mark items as "interested" — no in-app chat required, keeping scope tight for a 2-week build.

---

## 1. Core Concept

- Students post items (mostly textbooks, but can generalize to any secondhand item — calculators, lab equipment, dorm stuff).
- Other students browse a feed, filter/search, and view item details.
- Instead of building full messaging (expensive in dev time), users tap **"I'm interested"** — the poster gets a notification/list of interested users and can coordinate off-app (or you can stretch-goal a simple contact reveal).
- Posters manage their own listings (edit, mark as sold, delete).

This gives you real multi-user data (justifies Firestore), a offline-friendly cache (justifies Room), and a natural per-user account model (justifies Firebase Auth) — without needing real-time chat, payments, or geolocation.

---

## 2. Screens (satisfies "3+ screens with navigation")

| Screen | Purpose |
|---|---|
| **Auth screen** | Sign in / sign up (Firebase Auth — email/password, optionally Google sign-in) |
| **Browse/Feed screen** | List of active listings, search bar, category filter chips |
| **Item Detail screen** | Full item info, photos, "I'm interested" button, seller info |
| **Post/Edit Item screen** | Form to create or edit a listing |
| **My Listings / Profile screen** | User's own posts + items they've marked interested in, sign-out |

Navigation: bottom nav bar (Browse / My Listings / Profile) + a floating action button on Browse for "Post Item," using Jetpack Navigation Compose with a nested graph for Auth vs. Main.

---

## 3. Architecture (MVVM)

```
com.yourteam.campusswap/
├── data/
│   ├── local/          # Room: entities, DAOs, database
│   ├── remote/         # Firestore data source, Firebase Auth wrapper
│   ├── repository/     # Single source of truth combining local + remote
│   └── model/          # Data classes (Item, User, InterestEntry)
├── ui/
│   ├── auth/            # AuthScreen + AuthViewModel
│   ├── browse/           # BrowseScreen + BrowseViewModel
│   ├── itemdetail/       # ItemDetailScreen + ItemDetailViewModel
│   ├── postitem/         # PostItemScreen + PostItemViewModel
│   ├── profile/          # ProfileScreen + ProfileViewModel
│   └── components/       # Shared composables (ItemCard, LoadingIndicator, etc.)
├── navigation/           # NavGraph, Screen routes
└── di/                   # Manual DI or Hilt module setup
```

**Repository pattern**: ViewModels never touch Firestore/Room directly — they call a repository (e.g. `ItemRepository`) that decides when to read from Room cache vs. fetch fresh from Firestore and write back to Room. This is the cleanest way to legitimately use *both* persistence layers without it feeling bolted-on.

**Suggested stack:**
- Jetpack Compose + Material 3
- Navigation Compose
- ViewModel + StateFlow/UiState pattern (expose a single `UiState` data class per screen)
- Hilt for DI (optional if time is tight — manual DI is fine for a 2-week class project)
- Coroutines for async work
- Coil for image loading (listing photos)

---

## 4. Data Model

**Firestore (source of truth for listings, since they're shared across users):**

```
users/{userId}
  - name, email, createdAt

items/{itemId}
  - id, title, description, category, price, condition
  - imageUrl, postedBy (userId), postedByName
  - status: "active" | "sold"
  - createdAt, updatedAt

items/{itemId}/interests/{userId}
  - userId, userName, timestamp
```

**Room (local cache for offline browsing + fast reload):**

```kotlin
@Entity
data class ItemEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val category: String,
    val price: Double,
    val condition: String,
    val imageUrl: String?,
    val postedBy: String,
    val postedByName: String,
    val status: String,
    val createdAt: Long,
    val lastSynced: Long
)
```

Cache strategy: on Browse screen load, show Room data immediately (fast, offline-friendly), then fetch fresh from Firestore in the background and update Room + UI when it arrives.

---

## 5. Feature Scope — What to Build vs. Skip

**Build (core requirements):**
- Email/password auth via Firebase Auth
- Post/edit/delete own listings
- Browse feed with category filter + search
- Item detail with "I'm interested" toggle
- My Listings screen showing owned posts + interested items
- Offline read access via Room cache

**Probably skip (time constraints):**
- In-app chat/messaging
- Payments
- Push notifications (Firebase Cloud Messaging is a nice stretch goal, not core)
- Image upload to Firebase Storage is *optional* — alternative is to let users paste an image URL instead of uploading, or ship without images and add a category icon/placeholder instead. Firebase Storage setup + upload UI can eat a surprising amount of time.
- Geolocation/maps

---

## 6. Two-Week Timeline (2 people)

**Week 1 — Foundation**
- Day 1–2: Firebase project setup (Auth + Firestore), repo setup, Compose + Navigation skeleton, agree on data models
- Day 3–4: Person A builds Auth flow (screens + ViewModel + repository); Person B builds Room schema + DAOs + local repository layer
- Day 5–7: Person A builds Browse/Feed screen + Item Detail screen (UI + ViewModel); Person B builds Post/Edit Item screen + Firestore write logic

**Week 2 — Integration, polish, submission prep**
- Day 8–9: Wire Room ↔ Firestore sync in the repository layer together (this is the trickiest part — pair on it)
- Day 10–11: My Listings/Profile screen, "I'm interested" feature, empty/loading/error states
- Day 12: Material 3 polish pass — consistent spacing, dynamic color/theme, empty states, app icon
- Day 13: Bug fixes, edge cases (no internet, empty feed, sign-out flow), test on a second device
- Day 14: Buffer day + Play Store prep (see below) if publishing

---

## 7. If You're Publishing to Google Play

1. **Google Play Console developer account** — one-time registration fee, can take a bit to process; register early.
2. **Privacy policy** — required because you're collecting user data via Firebase Auth/Firestore. A simple hosted page (even a GitHub Pages markdown page) works.
3. **App signing** — set up a release keystore and configure signing in `build.gradle`.
4. **Store listing assets** — app icon, feature graphic, at least 2 screenshots, short + full description.
5. **Content rating questionnaire** and **Data safety form** (Google requires you to disclose what data you collect — email, user content, etc.).
6. **Internal testing track first** — upload there, test with your own accounts, then promote to production/closed testing depending on class requirements.
7. Review turnaround can take a few days, so don't leave this for the last night.

---

## 8. Stretch Goals (only if ahead of schedule)

- Image upload via Firebase Storage instead of URL paste
- Push notification when someone marks your item as interested (FCM)
- Simple in-app "reveal contact info" button instead of full chat
- Dark theme / dynamic color (Material You)
