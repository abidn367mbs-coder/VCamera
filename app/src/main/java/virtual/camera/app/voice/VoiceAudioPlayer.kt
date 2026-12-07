package virtual.camera.app.voice

import android.media.MediaPlayer
import java.io.File

class VoiceAudioPlayer {
    private var mediaPlayer: MediaPlayer? = null

    fun playFile(audioFile: File, onCompletion: (() -> Unit)? = null): Boolean {
        if (!audioFile.exists() || audioFile.length() == 0L) return false
        stop()
        return try {
            mediaPlayer = MediaPlayer().apply {
                setDataSource(audioFile.absolutePath)
                setOnCompletionListener {
                    stop()
                    onCompletion?.invoke()
                }
                prepare()
                start()
            }
            true
        } catch (_: Exception) {
            stop()
            false
        }
    }

    fun stop() {
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
    }
}
