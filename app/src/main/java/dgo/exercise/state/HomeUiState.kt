package dgo.exercise.state

import dgo.exercise.Clip
import dgo.exercise.recommendations.Pick
import dgo.exercise.utils.TimeBudget

data class HomeUiState(
    val budget: TimeBudget = TimeBudget.TWELVE,
    val recommendations: List<Pick> = emptyList(),
    val status: PreviewStatus = PreviewStatus.Idle,
    val slowNext: Boolean = false,
    val failNext: Boolean = false
)