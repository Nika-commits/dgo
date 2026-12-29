package dgo.exercise.recommendations

import dgo.exercise.Clip
import dgo.exercise.left
import dgo.exercise.utils.LanguagePreference
import dgo.exercise.utils.TimeBudget

data class Pick(
    val clip: Clip,
    val minutesLeft: Int = clip.left,
    val reason: String
)

class RecommendationEngine {
    fun recommend(
        languagePreference: LanguagePreference = LanguagePreference.NEPALI,
        catalogue: List<Clip>,
        budget: TimeBudget,
        interest: String? = "tactics",
        isPremium: Boolean = false,
        includeSpoiler: Boolean = false
    ): List<Pick> {
        val ranked = catalogue
            .filter {
                (isPremium || !it.plusOnly) &&
                    (includeSpoiler || !it.spoiler) &&
                    it.left in 1..budget.duration
            }.sortedWith(
                compareByDescending<Clip> { it.language == languagePreference.lang }
                    .thenByDescending { it.topic == interest }
                    .thenByDescending { it.watched > 0 }
                    .thenByDescending { it.heat }
                    .thenBy { it.id }
            )

        val (quick, longer) = ranked.partition { it.left <= 4 }
        val stories = quick.map { it.story }.toSet()

        val long = longer.maxByOrNull { (stories - it.story).size.coerceAtMost(2) }
        val short = quick
            .filter { it.story != long?.story }
            .distinctBy { it.story }
            .take(if (budget == TimeBudget.TWELVE) 2 else 3)

        return (listOfNotNull(long) + short).map { clip ->
            Pick(
                clip = clip,
                minutesLeft = clip.left,
                reason = reason(clip, languagePreference, interest)
            )
        }
    }

    private fun reason(c: Clip, language: LanguagePreference, interest: String?) = when {
        c.language == language.lang && c.topic == interest ->
            "Nepali ${c.topic} pick • ${c.left} min left"
        c.topic == interest ->
            "Matches your interest in ${c.topic}"
        c.watched > 0 ->
            "Finish what you started (${c.left} min left)"
        c.language == language.lang ->
            "Top pick in Nepali"
        else ->
            "Popular and fits your time"
    }
}