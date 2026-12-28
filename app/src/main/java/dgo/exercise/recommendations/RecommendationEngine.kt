package dgo.exercise.recommendations

import dgo.exercise.Clip
import dgo.exercise.utils.LanguagePreference
import dgo.exercise.utils.TimeBudget

class RecommendationEngine {
    fun recommend(
        languagePreference: LanguagePreference = LanguagePreference.NEPALI,
        catalogue: List<Clip>,
        budget: TimeBudget,
        isPremium: Boolean = false,
        includeSpoiler: Boolean = false
): List<Clip> =
    catalogue
        .filter { isPremium || !it.plusOnly }
        .filter { includeSpoiler || !it.spoiler }
        .filter { it.minutes - it.watched in 1..budget.duration }
        .sortedWith(
            compareByDescending<Clip> { it.language == languagePreference.lang }
                .thenByDescending { it.heat }
        )
}