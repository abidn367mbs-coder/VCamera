package virtual.camera.app.voice

import java.io.File
import java.net.HttpURLConnection
import java.net.URL

class CartesiaVoiceAgent(
    private val apiKey: String,
    private val voiceId: String
) {
    fun synthesizeToFile(text: String, outputFile: File, modelId: String = "sonic-english"): Boolean {
        if (apiKey.isBlank() || voiceId.isBlank() || text.isBlank()) return false
        val url = URL("https://api.cartesia.ai/tts/bytes")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            setRequestProperty("X-API-Key", apiKey)
            setRequestProperty("Cartesia-Version", "2024-06-10")
            setRequestProperty("Content-Type", "application/json")
            doOutput = true
        }
        val payload = """
            {
              "model_id": "$modelId",
              "transcript": "${escapeJson(text)}",
              "voice": {
                "mode": "id",
                "id": "$voiceId"
              },
              "output_format": {
                "container": "mp3",
                "bit_rate": 128000,
                "sample_rate": 44100
              }
            }
        """.trimIndent()

        conn.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
        val code = conn.responseCode
        if (code !in 200..299) {
            conn.disconnect()
            return false
        }
        conn.inputStream.use { input ->
            outputFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        conn.disconnect()
        return outputFile.exists() && outputFile.length() > 0
    }

    private fun escapeJson(value: String): String =
        value.replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
}
