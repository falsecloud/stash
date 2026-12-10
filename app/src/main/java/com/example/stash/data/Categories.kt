package com.example.stash.data

/** Category keys are stored in the database. Labels are only for the UI. */
object Categories {
    const val RECIPES = "recipes"
    const val FITNESS = "fitness"
    const val TRAVEL = "travel"
    const val FASHION = "fashion"
    const val TECH = "tech"
    const val MEMES = "memes"
    const val IDEAS = "ideas"
    const val OTHER = "other"

    val ALL = listOf(RECIPES, FITNESS, TRAVEL, FASHION, TECH, MEMES, IDEAS, OTHER)

    fun label(key: String): String = when (key) {
        RECIPES -> "Recipes"
        FITNESS -> "Fitness"
        TRAVEL -> "Travel"
        FASHION -> "Fashion"
        TECH -> "Tech"
        MEMES -> "Memes"
        IDEAS -> "Ideas"
        else -> "Other"
    }
}
