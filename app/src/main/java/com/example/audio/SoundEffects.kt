package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

class SoundEffects {
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
  private val sampleRate = 22050

  fun playEat(combo: Int) {
    val base = (440.0 + (combo.coerceAtMost(8) * 38.0))
    playNotes(
      listOf(
        Note(base, 55, 0.22),
        Note(base * 1.25, 70, 0.20),
      ),
    )
  }

  fun playBonus() {
    playNotes(
      listOf(
        Note(587.33, 55, 0.22),
        Note(739.99, 55, 0.22),
        Note(880.0, 65, 0.24),
        Note(1174.66, 120, 0.20),
      ),
    )
  }

  fun playGameOver() {
    playNotes(
      listOf(
        Note(260.0, 110, 0.24),
        Note(195.0, 120, 0.24),
        Note(130.0, 220, 0.22),
      ),
    )
  }

  fun playNewBest() {
    playNotes(
      listOf(
        Note(523.25, 70, 0.22),
        Note(659.25, 70, 0.22),
        Note(783.99, 70, 0.24),
        Note(1046.50, 180, 0.25),
      ),
    )
  }

  fun release() {
    scope.cancel()
  }

  private data class Note(val frequencyHz: Double, val durationMs: Int, val volume: Double)

  private fun playNotes(notes: List<Note>) {
    scope.launch {
      try {
        val totalSamples = notes.sumOf { (sampleRate * it.durationMs) / 1000 }
        val pcm = ShortArray(totalSamples)
        var offset = 0
        for (note in notes) {
          val count = (sampleRate * note.durationMs) / 1000
          val fadeSamples = (count / 6).coerceAtLeast(1)
          for (i in 0 until count) {
            val env = when {
              i < fadeSamples -> i.toDouble() / fadeSamples
              i > count - fadeSamples -> (count - i).toDouble() / fadeSamples
              else -> 1.0
            }
            val angle = 2.0 * PI * i * note.frequencyHz / sampleRate
            // Blend sine + subtle 2nd harmonic for warm arcade tone
            val wave = 0.78 * sin(angle) + 0.22 * sin(angle * 2.0)
            val sample = (wave * note.volume * env * Short.MAX_VALUE).toInt()
              .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            pcm[offset + i] = sample.toShort()
          }
          offset += count
        }

        val track = AudioTrack.Builder()
          .setAudioAttributes(
            AudioAttributes.Builder()
              .setUsage(AudioAttributes.USAGE_GAME)
              .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
              .build(),
          )
          .setAudioFormat(
            AudioFormat.Builder()
              .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
              .setSampleRate(sampleRate)
              .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
              .build(),
          )
          .setBufferSizeInBytes(pcm.size * 2)
          .setTransferMode(AudioTrack.MODE_STATIC)
          .build()

        track.write(pcm, 0, pcm.size)
        track.play()
        val totalDurationMs = notes.sumOf { it.durationMs }.toLong()
        kotlinx.coroutines.delay(totalDurationMs + 60L)
        track.stop()
        track.release()
      } catch (_: Throwable) {
        // Ignore audio errors on headless or muted devices
      }
    }
  }
}
