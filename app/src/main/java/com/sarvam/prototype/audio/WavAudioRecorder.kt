package com.sarvam.prototype.audio

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs

/**
 * Captures 16 kHz mono 16-bit PCM audio and writes a valid RIFF/WAVE file
 * suitable for Sarvam Saaras and Dictate endpoints.
 */
class WavAudioRecorder {

    companion object {
        private const val SAMPLE_RATE = 16000
        private const val CHANNEL_CONFIG = AudioFormat.CHANNEL_IN_MONO
        private const val AUDIO_FORMAT = AudioFormat.ENCODING_PCM_16BIT
    }

    @Volatile
    private var recording = false

    val isRecording: Boolean
        get() = recording

    @SuppressLint("MissingPermission")
    suspend fun recordToFile(
        outputFile: File,
        onAmplitude: (Float) -> Unit = {}
    ): Result<File> = withContext(Dispatchers.IO) {
        val minBufSize = AudioRecord.getMinBufferSize(SAMPLE_RATE, CHANNEL_CONFIG, AUDIO_FORMAT)
        if (minBufSize <= 0) {
            return@withContext Result.failure(IllegalStateException("AudioRecord buffer unavailable"))
        }

        val bufferSize = maxOf(minBufSize * 2, 4096)
        val recorder = AudioRecord(
            MediaRecorder.AudioSource.MIC,
            SAMPLE_RATE,
            CHANNEL_CONFIG,
            AUDIO_FORMAT,
            bufferSize
        )

        if (recorder.state != AudioRecord.STATE_INITIALIZED) {
            recorder.release()
            return@withContext Result.failure(IllegalStateException("Microphone initialization failed"))
        }

        val pcmStream = ByteArrayOutputStream()
        val buffer = ShortArray(bufferSize / 2)

        try {
            recording = true
            recorder.startRecording()

            while (recording && isActive) {
                val readCount = recorder.read(buffer, 0, buffer.size)
                if (readCount > 0) {
                    var peak = 0
                    val byteBuffer = ByteBuffer.allocate(readCount * 2).order(ByteOrder.LITTLE_ENDIAN)
                    for (i in 0 until readCount) {
                        val sample = buffer[i]
                        byteBuffer.putShort(sample)
                        val magnitude = abs(sample.toInt())
                        if (magnitude > peak) peak = magnitude
                    }
                    pcmStream.write(byteBuffer.array())
                    onAmplitude((peak / 32767f).coerceIn(0f, 1f))
                }
            }

            recorder.stop()
        } catch (t: Throwable) {
            return@withContext Result.failure(t)
        } finally {
            recording = false
            runCatching { recorder.release() }
        }

        val pcmBytes = pcmStream.toByteArray()
        if (pcmBytes.isEmpty()) {
            return@withContext Result.failure(IllegalStateException("No audio was captured"))
        }

        outputFile.parentFile?.mkdirs()
        outputFile.writeBytes(wrapWavHeader(pcmBytes))
        Result.success(outputFile)
    }

    fun stop() {
        recording = false
    }

    private fun wrapWavHeader(pcmBytes: ByteArray): ByteArray {
        val totalDataLen = pcmBytes.size + 36
        val byteRate = SAMPLE_RATE * 2
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray(Charsets.US_ASCII))
            putInt(totalDataLen)
            put("WAVE".toByteArray(Charsets.US_ASCII))
            put("fmt ".toByteArray(Charsets.US_ASCII))
            putInt(16) // PCM subchunk size
            putShort(1) // AudioFormat = PCM
            putShort(1) // Mono
            putInt(SAMPLE_RATE)
            putInt(byteRate)
            putShort(2) // BlockAlign
            putShort(16) // BitsPerSample
            put("data".toByteArray(Charsets.US_ASCII))
            putInt(pcmBytes.size)
        }.array()

        return header + pcmBytes
    }
}
