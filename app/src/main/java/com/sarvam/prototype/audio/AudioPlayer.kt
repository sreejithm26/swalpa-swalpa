package com.sarvam.prototype.audio

import android.content.Context
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.util.Base64
import java.io.File

/**
 * Plays base64-encoded WAV clips returned by Sarvam Bulbul TTS.
 */
class AudioPlayer(private val context: Context) {

    private var clip: File? = null
    private var player: MediaPlayer? = null

    fun playBase64Wav(
        base64Audio: String,
        playbackSpeed: Float = 1.0f,
        onStart: () -> Unit = {},
        onComplete: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        stop()
        try {
            val audioBytes = Base64.decode(base64Audio, Base64.DEFAULT)
            val tempFile = File.createTempFile("bulbul_", ".wav", context.cacheDir)
            clip = tempFile
            tempFile.writeBytes(audioBytes)

            val mediaPlayer = MediaPlayer().apply {
                setDataSource(tempFile.absolutePath)
                prepare()
                if (playbackSpeed != 1.0f) {
                    playbackParams = PlaybackParams().setSpeed(playbackSpeed.coerceIn(0.5f, 2.0f))
                }
                setOnCompletionListener {
                    tempFile.delete()
                    stop()
                    onComplete()
                }
                setOnErrorListener { _, what, extra ->
                    tempFile.delete()
                    stop()
                    onError("Playback error ($what/$extra)")
                    true
                }
                start()
            }
            player = mediaPlayer
            onStart()
        } catch (t: Throwable) {
            stop()
            onError(t.message ?: "Unable to play audio")
        }
    }

    fun stop() {
        player?.let { mp ->
            runCatching {
                if (mp.isPlaying) mp.stop()
                mp.release()
            }
        }
        player = null
        clip?.delete()
        clip = null
    }
}
