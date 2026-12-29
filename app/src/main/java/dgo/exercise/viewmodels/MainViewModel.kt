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
import dgo.exercise.recommendations.RecommendationEngine
import dgo.exercise.state.HomeUiState
import dgo.exercise.utils.TimeBudget
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MainViewModel(
    private val recommendationEngine: RecommendationEngine = RecommendationEngine(),
    gate: PreviewGate = LocalGate()
): ViewModel() {
    private val controller = PreviewController(gate)
    private val _uiState = MutableStateFlow(HomeUiState(
        recommendations = recommendationsFor(TimeBudget.TWELVE)
    ))
    val uiState = _uiState.asStateFlow()


    fun setBudget(budget: TimeBudget) {
        _uiState.update {
            it.copy(budget = budget, recommendations = recommendationsFor(budget))
        }
    }

    fun setSlow(value: Boolean) = _uiState.update { it.copy(slowNext = value) }

    fun select(clip: Clip) {
        val current = _uiState.value
        controller.select(clip, current.slowNext, current.failNext) { message ->
            _uiState.update { it.copy(status = message) }
        }
        _uiState.update { it.copy(slowNext = false, failNext = false) }
    }

    private fun recommendationsFor(budget: TimeBudget) =
        recommendationEngine.recommend(catalogue = catalogue, budget = budget)
}