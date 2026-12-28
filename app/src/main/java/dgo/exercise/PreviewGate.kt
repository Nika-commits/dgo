package dgo.exercise

import android.os.Handler
import android.os.Looper

// Simulates a third-party SDK. Preserve the delays and the fact that the SDK
// delivers every callback, even after the user has chosen something else.
fun interface PreviewGate {
    fun request(clip: Clip, slow: Boolean, fail: Boolean, onResult: (Result<Clip>) -> Unit)
}

class LocalGate : PreviewGate {
    private val main = Handler(Looper.getMainLooper())

    override fun request(clip: Clip, slow: Boolean, fail: Boolean, onResult: (Result<Clip>) -> Unit) {
        main.postDelayed({
            if (fail) onResult(Result.failure(IllegalStateException("Preview unavailable")))
            else onResult(Result.success(clip))
        }, if (slow) 3000L else 150L)
    }
}
