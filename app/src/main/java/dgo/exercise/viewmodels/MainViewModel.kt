package dgo.exercise.viewmodels

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import dgo.exercise.Clip
import dgo.exercise.LocalGate
import dgo.exercise.PreviewController
import dgo.exercise.PreviewGate
import dgo.exercise.catalogue
import dgo.exercise.picks
import dgo.exercise.recommendations.RecommendationEngine
import dgo.exercise.state.HomeUiState
import dgo.exercise.state.PreviewStatus
import dgo.exercise.utils.TimeBudget
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MainViewModel(
    gate: PreviewGate = LocalGate()
): ViewModel() {
    private val controller = PreviewController(gate)
    private val _uiState = MutableStateFlow(HomeUiState(
        recommendations = recommendationsFor(TimeBudget.TWELVE)
    ))
    val uiState = _uiState.asStateFlow()

fun setBudget(budget: TimeBudget) {
    val newRecommendations = recommendationsFor(budget)
    val visibleIds = newRecommendations.mapTo(mutableSetOf()) { it.clip.id }

    val activeClipId = when (val s = _uiState.value.status) {
        is PreviewStatus.Checking -> s.clip.id
        is PreviewStatus.Ready -> s.clip.id
        is PreviewStatus.Failed -> s.clip.id
        PreviewStatus.Idle -> null
    }

    val shouldStopPreview = activeClipId != null && activeClipId !in visibleIds
    if (shouldStopPreview) {
        controller.cancel()
    }

    _uiState.update {
        it.copy(
            budget = budget,
            recommendations = newRecommendations,
            status = if (shouldStopPreview) PreviewStatus.Idle else it.status
        )
    }
}

    fun setSlow(value: Boolean) = _uiState.update { it.copy(slowNext = value) }

    fun setFail(value: Boolean) {
        _uiState.update { it.copy(failNext = value) }
    }

    fun select(clip: Clip) {
        val current = _uiState.value
        controller.select(clip, current.slowNext, current.failNext) { status ->
            _uiState.update { it.copy(status = status) }
        }
        _uiState.update { it.copy(slowNext = false, failNext = false) }
    }
    private fun recommendationsFor(budget: TimeBudget) =
        picks(catalogue, budget.duration)
}