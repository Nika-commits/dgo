package dgo.exercise

import dgo.exercise.recommendations.Pick
import dgo.exercise.recommendations.RecommendationEngine
import dgo.exercise.state.PreviewStatus
import dgo.exercise.utils.TimeBudget

fun picks(input: List<Clip>, budget: Int): List<Pick> =
    RecommendationEngine().recommend(
        catalogue = input,
        budget = TimeBudget.entries.first { it.duration == budget }
    )

class PreviewController(private val gate: PreviewGate) {
    private var latestRequest = 0

    fun select(clip: Clip, slow: Boolean, fail: Boolean, report: (PreviewStatus) -> Unit) {
        val request = ++latestRequest
        report(PreviewStatus.Checking(clip))
        gate.request(clip, slow, fail) { result ->
            if (request != latestRequest) return@request
            report(
                result.fold(
                    onSuccess = { PreviewStatus.Ready(it) },
                    onFailure = { PreviewStatus.Failed(clip) }
                )
            )
        }
    }

    fun cancel() {
        latestRequest++
    }
}