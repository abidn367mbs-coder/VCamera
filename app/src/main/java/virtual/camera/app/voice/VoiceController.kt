package virtual.camera.app.voice

import android.content.Context
import android.os.Handler
import android.os.Looper
import java.io.File
import java.util.concurrent.Executors

class VoiceController(
    private val context: Context,
    private val apiKey: String,
    private val voiceId: String
) {
    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())
    private val agent = CartesiaVoiceAgent(apiKey, voiceId)
    private val player = VoiceAudioPlayer()

    fun isAudioEnabled(): Boolean {
        val prefs = context.getSharedPreferences("UserRemark", Context.MODE_PRIVATE)
        return prefs.getBoolean("audio_enable", true)
    }

    fun setAudioEnabled(enabled: Boolean) {
        val prefs = context.getSharedPreferences("UserRemark", Context.MODE_PRIVATE)
        prefs.edit().putBoolean("audio_enable", enabled).apply()
    }

    fun speak(text: String, onError: ((String) -> Unit)? = null) {
        if (!isAudioEnabled()) return
        executor.execute {
            val outFile = File(context.cacheDir, "cartesia_voice.mp3")
            val ok = agent.synthesizeToFile(text, outFile)
            mainHandler.post {
                if (ok) {
                    player.playFile(outFile)
                } else {
                    onError?.invoke("Voice synthesis failed")
                }
            }
        }
    }

    fun release() {
        player.stop()
        executor.shutdownNow()
    }
}
