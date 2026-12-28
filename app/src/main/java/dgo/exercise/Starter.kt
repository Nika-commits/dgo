package dgo.exercise

// This is placeholder behaviour. You are free to change these interfaces.
@Suppress("UNUSED_PARAMETER")
fun picks(input: List<Clip>, budget: Int): List<Clip> = input.take(3)

class PreviewController(private val gate: PreviewGate) {
    fun select(clip: Clip, slow: Boolean, fail: Boolean, report: (String) -> Unit) {
        report("Checking " + clip.id)
        gate.request(clip, slow, fail) { result ->
            report(result.fold(
                onSuccess = { "Ready for " + it.id + " / " + it.title },
                onFailure = { "Could not load " + clip.id }
            ))
        }
    }
}
