package dgo.exercise.state

import dgo.exercise.Clip
import dgo.exercise.utils.TimeBudget

data class HomeUiState(
    val budget: TimeBudget = TimeBudget.TWELVE,
    val recommendations : List<Clip> = emptyList()
)