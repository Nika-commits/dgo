package dgo.exercise.state


import dgo.exercise.Clip

sealed interface PreviewStatus {
    data object Idle : PreviewStatus
    data class Checking(val clip: Clip) : PreviewStatus
    data class Ready(val clip: Clip) : PreviewStatus
    data class Failed(val clip: Clip) : PreviewStatus
}