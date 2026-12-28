package dgo.exercise.viewmodels

import androidx.lifecycle.ViewModel
import dgo.exercise.catalogue
import dgo.exercise.recommendations.RecommendationEngine
import dgo.exercise.state.HomeUiState
import dgo.exercise.utils.TimeBudget
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MainViewModel(
    private val recommendationEngine: RecommendationEngine = RecommendationEngine()
): ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState = _uiState.asStateFlow()

    fun updateRecommendations(budget: TimeBudget){
        val recommendations = recommendationEngine.recommend(
            catalogue = catalogue,
            budget = budget
        )

        _uiState.update {
            it.copy(
                budget = budget,
                recommendations = recommendations
            )
        }
    }
}