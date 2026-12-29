package dgo.exercise

import dgo.exercise.recommendations.RecommendationEngine
import dgo.exercise.utils.LanguagePreference
import dgo.exercise.utils.TimeBudget
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class RecommendationEngineTest {

    private val engine = RecommendationEngine()

    @Test
    fun `twelve minute budget picks one longer clip and two quick clips`() {
        val result = engine.recommend(
            catalogue = catalogue,
            budget = TimeBudget.TWELVE
        )

        // A (Nepali, tactics, 11m left) as long + C (4m left) & E (3m left) as quick
        assertEquals(listOf("A", "C", "E"), result.map { it.clip.id })
        assertTrue(result.all { it.minutesLeft in 1..12 })
        assertEquals(result.size, result.map { it.clip.story }.distinct().size)
        assertTrue(result.first().reason.isNotBlank())
    }

    @Test
    fun `four minute budget picks up to three quick clips using remaining minutes`() {
        val result = engine.recommend(
            catalogue = catalogue,
            budget = TimeBudget.FOUR
        )

        // C (17m total, 13m watched -> 4m left) must fit the 4-minute budget
        assertEquals(listOf("C", "E", "F"), result.map { it.clip.id })
        assertTrue(result.all { it.minutesLeft in 1..4 })
    }

    @Test
    fun `excludes plusOnly, spoiler, finished, and over-budget clips by default`() {
        val result = engine.recommend(
            catalogue = catalogue,
            budget = TimeBudget.TWELVE
        )
        val ids = result.map { it.clip.id }

        assertFalse("Over-budget clip G (13m) should be excluded", "G" in ids)
        assertFalse("Plus-only clip H should be excluded", "H" in ids)
        assertFalse("Spoiler clip I should be excluded", "I" in ids)
        assertFalse("Finished clip J (0m left) should be excluded", "J" in ids)
    }

    @Test
    fun `includes plusOnly clip when user is premium`() {
        val result = engine.recommend(
            catalogue = catalogue,
            budget = TimeBudget.FOUR,
            isPremium = true
        )

        // H (Nepali, tactics) ranks ahead of C (Nepali, watched)
        assertEquals(listOf("H", "C", "E"), result.map { it.clip.id })
    }

    @Test
    fun `includes spoiler clip when includeSpoiler is true`() {
        val result = engine.recommend(
            catalogue = catalogue,
            budget = TimeBudget.FOUR,
            includeSpoiler = true
        )

        assertEquals(listOf("C", "I", "E"), result.map { it.clip.id })
    }

    @Test
    fun `respects English language preference`() {
        val result = engine.recommend(
            languagePreference = LanguagePreference.ENGLISH,
            catalogue = catalogue,
            budget = TimeBudget.FOUR
        )

        assertEquals(listOf("B", "M", "N"), result.map { it.clip.id })
        assertTrue(result.all { it.clip.language == "en" })
    }

    @Test
    fun `prioritizes matching interest above watched status within preferred language`() {
        val result = engine.recommend(
            catalogue = catalogue,
            budget = TimeBudget.FOUR,
            interest = "fans"
        )

        // E (Nepali, topic = fans) moves ahead of C (Nepali, watched > 0, topic = profile)
        assertEquals(listOf("E", "C", "F"), result.map { it.clip.id })
    }

    @Test
    fun `deduplicates clips sharing the same story across long and short picks`() {
        val duplicateStoryCatalogue = listOf(
            Clip("1", "Long press", "press", "ne", "tactics", 10, 0, 90, 1),
            Clip("2", "Short press", "press", "ne", "tactics", 3, 0, 95, 2),
            Clip("3", "Crowd A", "crowd", "ne", "fans", 3, 0, 80, 3),
            Clip("4", "Crowd B", "crowd", "ne", "fans", 2, 0, 70, 4),
            Clip("5", "Weather", "weather", "ne", "conditions", 2, 0, 60, 5)
        )

        val result = engine.recommend(
            catalogue = duplicateStoryCatalogue,
            budget = TimeBudget.TWELVE
        )

        // Long picks "1" (press), so "2" (press) is skipped; "4" (crowd) is deduped behind "3"
        assertEquals(listOf("1", "3", "5"), result.map { it.clip.id })
        assertEquals(result.size, result.map { it.clip.story }.distinct().size)
    }

    @Test
    fun `shuffled catalogue produces the exact same recommendations`() {
        val expected = engine.recommend(catalogue = catalogue, budget = TimeBudget.TWELVE)
            .map { it.clip.id }
        val shuffled = engine.recommend(
            catalogue = catalogue.shuffled(Random(42)),
            budget = TimeBudget.TWELVE
        ).map { it.clip.id }

        assertEquals(expected, shuffled)
    }

    @Test
    fun `returns empty list for empty catalogue or when all clips are filtered out`() {
        assertTrue(engine.recommend(catalogue = emptyList(), budget = TimeBudget.TWELVE).isEmpty())

        val allFiltered = listOf(
            Clip("X", "Plus", "s1", "ne", "tactics", 3, 0, 90, 1, plusOnly = true),
            Clip("Y", "Spoiler", "s2", "ne", "news", 2, 0, 90, 2, spoiler = true),
            Clip("Z", "Finished", "s3", "ne", "tactics", 4, 4, 90, 3)
        )
        assertTrue(engine.recommend(catalogue = allFiltered, budget = TimeBudget.FOUR).isEmpty())
    }
}