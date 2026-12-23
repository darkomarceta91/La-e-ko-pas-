package com.example.data.words

import com.example.data.model.CustomWordCategory
import com.example.data.model.CustomWordPairItem
import com.example.data.model.Difficulty
import com.example.data.model.WordCategory
import com.example.data.model.WordPair
import kotlin.random.Random

object WordDatabase {
    val builtInPairs: List<WordPair> = builtInWordPairsPart1 + builtInWordPairsPart2 + builtInWordPairsPart3

    val selectableCategories: List<WordCategory> = listOf(
        WordCategory.FOOD_DRINKS,
        WordCategory.ANIMALS,
        WordCategory.SPORTS,
        WordCategory.MOVIES_TV,
        WordCategory.MUSIC,
        WordCategory.TECHNOLOGY,
        WordCategory.JOBS_PROFESSIONS,
        WordCategory.SCHOOL,
        WordCategory.NATURE,
        WordCategory.TRAVEL,
        WordCategory.CITIES_PLACES,
        WordCategory.HOME_EVERYDAY,
        WordCategory.CARS_TRANSPORT,
        WordCategory.FAMOUS_PEOPLE,
        WordCategory.BALKAN,
        WordCategory.MIXED,
        WordCategory.CUSTOM
    )

    fun toWordPairs(
        customCategories: List<CustomWordCategory>,
        customItems: List<CustomWordPairItem>
    ): List<WordPair> {
        val enabledIds = customCategories.filter { it.enabled }.map { it.id }.toSet()
        return customItems
            .filter { enabledIds.contains(it.categoryId) && it.wordA.isNotBlank() && it.wordB.isNotBlank() }
            .map {
                WordPair(
                    id = "custom_${it.id}",
                    category = WordCategory.CUSTOM,
                    difficulty = it.difficulty,
                    civilianEn = it.wordA.trim(),
                    altEn = it.wordB.trim(),
                    civilianSr = it.wordA.trim(),
                    altSr = it.wordB.trim(),
                    isCustom = true,
                    customCategoryId = it.categoryId
                )
            }
    }

    fun selectWordPair(
        category: WordCategory,
        difficulty: Difficulty,
        mixCustomWords: Boolean,
        customCategories: List<CustomWordCategory>,
        customItems: List<CustomWordPairItem>,
        usedWordIds: Set<String>,
        random: Random = Random.Default
    ): WordPair {
        val customPairs = toWordPairs(customCategories, customItems)
        val basePool = when (category) {
            WordCategory.CUSTOM -> customPairs.ifEmpty { builtInPairs }
            WordCategory.MIXED -> {
                if (mixCustomWords) builtInPairs + customPairs else builtInPairs
            }
            else -> {
                val catBuiltIn = builtInPairs.filter { it.category == category }
                if (mixCustomWords) catBuiltIn + customPairs else catBuiltIn
            }
        }

        val difficultyFiltered = if (difficulty == Difficulty.ALL) {
            basePool
        } else {
            basePool.filter { it.difficulty == difficulty }.ifEmpty { basePool }
        }

        val unused = difficultyFiltered.filterNot { usedWordIds.contains(it.id) }
        val pool = unused.ifEmpty { difficultyFiltered.ifEmpty { builtInPairs } }
        return pool[random.nextInt(pool.size)]
    }
}
