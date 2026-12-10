package com.example.stash.data

/**
 * Keyword rules. Caption and url are lowercased, split into words and each
 * category scores one point per matching word. The highest score wins.
 * No match, or a tie, returns "other".
 */
private val RULES: List<Pair<String, Set<String>>> = listOf(
    Categories.RECIPES to setOf(
        "recipe", "recipes", "food", "cook", "cooking", "bake", "baking", "dish",
        "ingredients", "meal", "prep", "pasta", "cake", "bread", "sauce", "coffee",
        "breakfast", "dinner", "lunch", "snack", "kitchen", "vegan", "dessert"
    ),
    Categories.FITNESS to setOf(
        "workout", "workouts", "gym", "fitness", "training", "protein", "squat",
        "deadlift", "run", "running", "yoga", "abs", "cardio", "mobility", "stretch",
        "health", "muscle", "dumbbell", "lifting", "recovery"
    ),
    Categories.TRAVEL to setOf(
        "travel", "trip", "vacation", "hotel", "flight", "beach", "island", "city",
        "itinerary", "wanderlust", "hike", "hiking", "roadtrip", "adventure",
        "abroad", "paris", "tokyo", "bali", "iceland", "hostel"
    ),
    Categories.FASHION to setOf(
        "outfit", "outfits", "fashion", "style", "ootd", "wear", "dress", "sneakers",
        "shoes", "makeup", "skincare", "beauty", "hair", "jewelry", "look", "looks",
        "wardrobe", "thrift", "collection"
    ),
    Categories.TECH to setOf(
        "code", "coding", "dev", "developer", "programming", "tech", "startup", "app",
        "android", "ios", "phone", "gadget", "laptop", "python", "javascript",
        "software", "hardware", "automation", "saas", "ai", "keyboard", "setup"
    ),
    Categories.MEMES to setOf(
        "meme", "memes", "funny", "lol", "lmao", "joke", "jokes", "humor",
        "shitpost", "relatable", "cursed", "vibe", "vibes"
    ),
    Categories.IDEAS to setOf(
        "idea", "ideas", "inspo", "inspiration", "design", "interior", "home", "diy",
        "art", "craft", "tips", "hack", "hacks", "list", "guide", "garden", "plant",
        "plants", "wallpaper", "tattoo", "gift", "gifts", "project"
    )
)

private val WORD_SPLIT = Regex("[^a-z0-9]+")

fun categorize(caption: String, url: String): String {
    val words = WORD_SPLIT.split((caption + " " + url).lowercase())
        .filter { it.isNotEmpty() }
        .toSet()

    var best = Categories.OTHER
    var bestScore = 0

    for ((category, keywords) in RULES) {
        val score = keywords.count { it in words }
        // Strictly greater, so a tie stays "other" instead of guessing.
        if (score > bestScore) {
            bestScore = score
            best = category
        }
    }
    return best
}
