package com.hivemind.spellingbee.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.sin

/**
 * Lightweight synthesizer for pleasant game sound effects (correct chime, gentle miss boop, fanfare)
 * using Android's AudioTrack so no external audio assets are required.
 */
object SoundEffects {
    private const val SAMPLE_RATE = 22050

    fun playCorrect() {
        playSequence(
            listOf(
                523.25 to 95,   // C5
                659.25 to 95,   // E5
                783.99 to 110,  // G5
                1046.50 to 210  // C6
            )
        )
    }

    fun playWrong() {
        playSequence(
            listOf(
                280.0 to 130,
                215.0 to 220
            )
        )
    }

    fun playFanfare() {
        playSequence(
            listOf(
                523.25 to 90,
                659.25 to 90,
                783.99 to 110,
                1046.50 to 150,
                783.99 to 100,
                1046.50 to 260
            )
        )
    }

    private fun playSequence(notes: List<Pair<Double, Int>>) {
        thread(isDaemon = true) {
            try {
                val totalSamples = notes.sumOf { (SAMPLE_RATE * it.second) / 1000 }
                val buffer = ShortArray(totalSamples)
                var offset = 0

                for ((freq, durationMs) in notes) {
                    val count = (SAMPLE_RATE * durationMs) / 1000
                    for (i in 0 until count) {
                        val t = i.toDouble() / SAMPLE_RATE
                        // Smooth attack & exponential release envelope
                        val attack = (i.toDouble() / (SAMPLE_RATE * 0.012)).coerceAtMost(1.0)
                        val release = (1.0 - (i.toDouble() / count)).coerceAtLeast(0.0)
                        val envelope = attack * release
                        val wave = sin(2.0 * PI * freq * t) * 0.75 + sin(4.0 * PI * freq * t) * 0.15
                        buffer[offset + i] = (wave * envelope * Short.MAX_VALUE * 0.28).toInt().toShort()
                    }
                    offset += count
                }

                val byteSize = buffer.size * 2
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(byteSize)
                    .build()

                track.write(buffer, 0, buffer.size)
                track.play()
                val totalMs = notes.sumOf { it.second }.toLong()
                Thread.sleep(totalMs + 80L)
                track.stop()
                track.release()
            } catch (_: Exception) {
                // Ignore audio errors on headless/muted devices
            }
        }
    }
}
