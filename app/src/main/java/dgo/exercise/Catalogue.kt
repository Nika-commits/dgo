package dgo.exercise

// Fictional metadata. The six-second video slates only stand in for the full programmes.
// A spotlight is a set of alternatives: each pick gets the entire time budget.
data class Clip(
    val id: String,
    val title: String,
    val story: String,
    val language: String,
    val topic: String,
    val minutes: Int,
    val watched: Int,
    val heat: Int,
    val video: Int,
    val plusOnly: Boolean = false,
    val spoiler: Boolean = false
)

val Clip.left get() = minutes - watched

// heat = popularity on a scale of 0 to 100. ne = Nepali, en = English.
val catalogue = listOf(
    Clip("A", "Breaking the high press", "press", "ne", "tactics", 11, 0, 74, R.raw.clip_a),
    Clip("B", "Pressing in four minutes", "press", "en", "tactics", 4, 0, 88, R.raw.clip_b),
    Clip("C", "The keeper at the back", "keeper", "ne", "profile", 17, 13, 47, R.raw.clip_c),
    Clip("D", "How the rivalry started", "derby", "en", "history", 8, 0, 83, R.raw.clip_d),
    Clip("E", "A chant from the east stand", "crowd", "ne", "fans", 3, 0, 51, R.raw.clip_e),
    Clip("F", "Rain at the stadium", "weather", "ne", "conditions", 2, 0, 26, R.raw.clip_f),
    Clip("G", "The long road to the final", "journey", "ne", "history", 13, 0, 94, R.raw.clip_g),
    Clip("H", "Inside the dressing room", "team", "ne", "tactics", 3, 0, 98, R.raw.clip_h, plusOnly = true),
    Clip("I", "Last night in the league", "recap", "ne", "news", 2, 0, 100, R.raw.clip_i, spoiler = true),
    Clip("J", "Three set pieces to watch", "corners", "ne", "tactics", 4, 4, 93, R.raw.clip_j),
    Clip("K", "A conversation with the coach", "coach", "ne", "profile", 9, 3, 59, R.raw.clip_k),
    Clip("L", "Two clubs and one city", "derby", "ne", "history", 12, 0, 64, R.raw.clip_l),
    Clip("M", "Why the fullbacks overlap", "width", "en", "tactics", 2, 0, 80, R.raw.clip_m),
    Clip("N", "The terrace in full voice", "crowd", "en", "fans", 4, 0, 79, R.raw.clip_n),
)