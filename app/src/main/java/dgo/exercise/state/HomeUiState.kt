package dgo.exercise.state

import dgo.exercise.Clip
import dgo.exercise.utils.TimeBudget

data class HomeUiState(
    val budget: TimeBudget = TimeBudget.TWELVE,
    val recommendations: List<Clip> = emptyList(),
    val status: String = "Choose a preview",
    val slowNext: Boolean = false,
    val failNext: Boolean = false
)