package dgo.exercise

import org.junit.Assert.assertEquals
import org.junit.Test

class FixtureTest {
    @Test fun previewResourcesAreDistinct() {
        assertEquals(14, catalogue.size)
        assertEquals(catalogue.size, catalogue.map { it.video }.distinct().size)
    }
}

// Use this fake to control the order of callbacks in a local test, without sleeping.
// Example: select two clips, call gate.pending[1].finish(), then gate.pending[0].finish().
class ManualGate : PreviewGate {
    class Pending(val clip: Clip, private val fail: Boolean, private val callback: (Result<Clip>) -> Unit) {
        fun finish() {
            if (fail) callback(Result.failure(IllegalStateException("Preview unavailable")))
            else callback(Result.success(clip))
        }
    }
    val pending = mutableListOf<Pending>()
    override fun request(clip: Clip, slow: Boolean, fail: Boolean, onResult: (Result<Clip>) -> Unit) {
        pending.add(Pending(clip, fail, onResult))
    }
}
