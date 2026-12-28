package dgo.exercise.utils

import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.TimeMark

enum class TimeBudget(val duration: Int){
    TWELVE(12),
    FOUR(4)
}

enum class LanguagePreference(val lang : String){
    ENGLISH("en"),
    NEPALI("ne")
}