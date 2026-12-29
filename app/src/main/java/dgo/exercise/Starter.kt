package dgo.exercise

import dgo.exercise.recommendations.RecommendationEngine
import dgo.exercise.utils.TimeBudget

// This is placeholder behaviour. You are free to change these interfaces.
@Suppress("UNUSED_PARAMETER")
fun picks(input: List<Clip>, budget: TimeBudget): List<Clip> = RecommendationEngine()
    .recommend(
        catalogue = input,
        budget = budget
    )

class PreviewController(private val gate: PreviewGate) {
    fun select(clip: Clip, slow: Boolean, fail: Boolean, report: (String) -> Unit) {
        report("Checking " + clip.id)
        gate.request(clip, slow, fail) { result ->
            report(result.fold(
                onSuccess = { "Ready for " + it.id + " / " + it.title },
                onFailure = { "Could not load " + clip.id }
            ))
        }
    }
}