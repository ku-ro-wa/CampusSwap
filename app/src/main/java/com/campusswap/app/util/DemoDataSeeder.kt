package com.campusswap.app.util

import com.campusswap.app.data.model.Item
import com.campusswap.app.data.repository.ItemRepository

private data class SeedItem(
    val title: String,
    val description: String,
    val category: String,
    val price: Double,
    val condition: String,
    val imageUrl: String,
    val postedByName: String,
    val openToSwap: Boolean = false,
    val swapPreferences: String? = null
)

private val SEED_ITEMS = listOf(
    SeedItem(
        title = "Calculus: Early Transcendentals (8th Ed)",
        description = "Barely used, no highlighting. Great for Calc 1/2.",
        category = "Textbooks",
        price = 450.0,
        condition = "Like New",
        imageUrl = "https://picsum.photos/seed/campusswap1/600/400",
        postedByName = "Alex Cruz"
    ),
    SeedItem(
        title = "Mechanical Keyboard (Brown Switches)",
        description = "RGB backlight, barely used, comes with box.",
        category = "Electronics",
        price = 1200.0,
        condition = "Good",
        imageUrl = "https://picsum.photos/seed/campusswap2/600/400",
        postedByName = "Jordan Reyes",
        openToSwap = true,
        swapPreferences = "Would trade for a mouse + headset combo"
    ),
    SeedItem(
        title = "Study Desk Lamp",
        description = "Adjustable arm, warm/cool light modes.",
        category = "Furniture",
        price = 350.0,
        condition = "Good",
        imageUrl = "https://picsum.photos/seed/campusswap3/600/400",
        postedByName = "Alex Cruz"
    ),
    SeedItem(
        title = "Uniqlo Fleece Jacket (Size M)",
        description = "Worn a handful of times, no stains or tears.",
        category = "Clothing",
        price = 500.0,
        condition = "Good",
        imageUrl = "https://picsum.photos/seed/campusswap4/600/400",
        postedByName = "Jordan Reyes",
        openToSwap = true,
        swapPreferences = "Open to other jackets in size M/L"
    ),
    SeedItem(
        title = "Scientific Calculator (Casio fx-991)",
        description = "Works perfectly, includes case.",
        category = "Electronics",
        price = 600.0,
        condition = "Like New",
        imageUrl = "https://picsum.photos/seed/campusswap5/600/400",
        postedByName = "Alex Cruz"
    ),
    SeedItem(
        title = "Organic Chemistry Textbook + Solutions Manual",
        description = "Some pencil notes, otherwise clean.",
        category = "Textbooks",
        price = 700.0,
        condition = "Fair",
        imageUrl = "https://picsum.photos/seed/campusswap6/600/400",
        postedByName = "Jordan Reyes"
    ),
    SeedItem(
        title = "Mini Fridge (Dorm Size)",
        description = "Quiet, energy efficient, moving out sale.",
        category = "Furniture",
        price = 2500.0,
        condition = "Good",
        imageUrl = "https://picsum.photos/seed/campusswap7/600/400",
        postedByName = "Alex Cruz",
        openToSwap = true,
        swapPreferences = "Would consider a microwave + cash top-up"
    ),
    SeedItem(
        title = "Wireless Mouse",
        description = "Logitech, new batteries included.",
        category = "Electronics",
        price = 300.0,
        condition = "Like New",
        imageUrl = "https://picsum.photos/seed/campusswap8/600/400",
        postedByName = "Jordan Reyes"
    ),
    SeedItem(
        title = "Backpack (Water Resistant)",
        description = "Fits a 15in laptop, lots of pockets.",
        category = "Other",
        price = 800.0,
        condition = "Good",
        imageUrl = "https://picsum.photos/seed/campusswap9/600/400",
        postedByName = "Alex Cruz"
    ),
    SeedItem(
        title = "Yoga Mat",
        description = "Used a few times, cleaned, no odor.",
        category = "Other",
        price = 250.0,
        condition = "Good",
        imageUrl = "https://picsum.photos/seed/campusswap10/600/400",
        postedByName = "Jordan Reyes"
    )
)

/** Debug-only demo helper: posts a batch of placeholder listings under [userId] so Browse
 * looks populated. Firestore security rules require postedBy to match the signed-in uid,
 * so every seeded item lands in that account's "My Listings" (postedByName is display-only
 * flavor text, not the real owner). Each item gets a deterministic id (keyed off [userId] and
 * its index) so pressing the seed button again overwrites the same 10 docs instead of piling
 * up duplicates. See [com.campusswap.app.ui.profile.ProfileScreen]. */
suspend fun seedDemoItems(itemRepository: ItemRepository, userId: String) {
    val now = System.currentTimeMillis()
    SEED_ITEMS.forEachIndexed { index, seed ->
        itemRepository.updateItem(
            Item(
                id = "seed_${userId}_$index",
                title = seed.title,
                description = seed.description,
                category = seed.category,
                price = seed.price,
                condition = seed.condition,
                imageUrl = seed.imageUrl,
                postedBy = userId,
                postedByName = seed.postedByName,
                openToSwap = seed.openToSwap,
                swapPreferences = seed.swapPreferences,
                createdAt = now - index * 60_000L,
                updatedAt = now - index * 60_000L
            )
        )
    }
}
