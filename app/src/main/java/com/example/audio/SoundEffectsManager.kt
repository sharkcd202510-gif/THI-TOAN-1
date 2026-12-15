package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class SoundEffectsManager(context: Context) {

    private val appContext = context.applicationContext
    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var soundPool: SoundPool? = null
    @Volatile
    private var tapSoundId: Int = 0
    @Volatile
    private var correctSoundId: Int = 0
    @Volatile
    private var wrongSoundId: Int = 0
    @Volatile
    private var victorySoundId: Int = 0

    private val isReleased = AtomicBoolean(false)

    init {
        ioScope.launch {
            runCatching {
                if (isReleased.get()) return@runCatching

                val attrs = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()

                val pool = SoundPool.Builder()
                    .setMaxStreams(4)
                    .setAudioAttributes(attrs)
                    .build()

                val cacheDir = File(appContext.cacheDir, "sfx").apply { mkdirs() }

                val tapFile = ensureWavFile(File(cacheDir, "sfx_tap.wav")) {
                    generateChimePcm(listOf(ToneNote(784.0, 0.055, 0.35)))
                }
                val correctFile = ensureWavFile(File(cacheDir, "sfx_correct.wav")) {
                    generateChimePcm(
                        listOf(
                            ToneNote(659.25, 0.09, 0.55),
                            ToneNote(880.0, 0.14, 0.60),
                            ToneNote(1046.5, 0.20, 0.65)
                        )
                    )
                }
                val wrongFile = ensureWavFile(File(cacheDir, "sfx_wrong.wav")) {
                    generateChimePcm(
                        listOf(
                            ToneNote(349.23, 0.14, 0.48),
                            ToneNote(261.63, 0.22, 0.45)
                        )
                    )
                }
                val victoryFile = ensureWavFile(File(cacheDir, "sfx_victory.wav")) {
                    generateChimePcm(
                        listOf(
                            ToneNote(523.25, 0.10, 0.55),
                            ToneNote(659.25, 0.10, 0.55),
                            ToneNote(783.99, 0.10, 0.58),
                            ToneNote(1046.5, 0.30, 0.68)
                        )
                    )
                }

                if (isReleased.get()) {
                    pool.release()
                    return@runCatching
                }

                tapSoundId = pool.load(tapFile.absolutePath, 1)
                correctSoundId = pool.load(correctFile.absolutePath, 1)
                wrongSoundId = pool.load(wrongFile.absolutePath, 1)
                victorySoundId = pool.load(victoryFile.absolutePath, 1)
                soundPool = pool
            }
        }
    }

    fun playTap() {
        val id = tapSoundId
        if (isReleased.get() || id == 0) return
        runCatching { soundPool?.play(id, 0.55f, 0.55f, 1, 0, 1.0f) }
    }

    fun playCorrect() {
        val id = correctSoundId
        if (isReleased.get() || id == 0) return
        runCatching { soundPool?.play(id, 0.85f, 0.85f, 2, 0, 1.0f) }
    }

    fun playWrong() {
        val id = wrongSoundId
        if (isReleased.get() || id == 0) return
        runCatching { soundPool?.play(id, 0.75f, 0.75f, 2, 0, 1.0f) }
    }

    fun playVictory() {
        val id = victorySoundId
        if (isReleased.get() || id == 0) return
        runCatching { soundPool?.play(id, 0.90f, 0.90f, 3, 0, 1.0f) }
    }

    fun release() {
        if (isReleased.compareAndSet(false, true)) {
            ioScope.cancel()
            runCatching { soundPool?.release() }
            soundPool = null
        }
    }

    private data class ToneNote(
        val freqHz: Double,
        val durationSec: Double,
        val volume: Double
    )

    private inline fun ensureWavFile(file: File, pcmBuilder: () -> ShortArray): File {
        if (file.exists() && file.length() > 44L) return file
        return writeWavFile(file, pcmBuilder())
    }

    private fun generateChimePcm(notes: List<ToneNote>, sampleRate: Int = 22050): ShortArray {
        val out = mutableListOf<Short>()
        notes.forEach { note ->
            val count = (note.durationSec * sampleRate).toInt().coerceAtLeast(1)
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val progress = i.toDouble() / count
                val attack = (i.toDouble() / (sampleRate * 0.008)).coerceAtMost(1.0)
                val decay = exp(-4.2 * progress)
                val fundamental = sin(2.0 * PI * note.freqHz * t)
                val overtone = 0.25 * sin(2.0 * PI * note.freqHz * 2.0 * t)
                val sample = (fundamental + overtone) * attack * decay * note.volume
                val clamped = (sample * Short.MAX_VALUE).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                out.add(clamped.toShort())
            }
        }
        return out.toShortArray()
    }

    private fun writeWavFile(file: File, pcm: ShortArray, sampleRate: Int = 22050): File {
        val dataSize = pcm.size * 2
        val header = ByteArrayOutputStream(44).apply {
            write("RIFF".toByteArray())
            writeIntLE(36 + dataSize)
            write("WAVE".toByteArray())
            write("fmt ".toByteArray())
            writeIntLE(16)
            writeShortLE(1)
            writeShortLE(1)
            writeIntLE(sampleRate)
            writeIntLE(sampleRate * 2)
            writeShortLE(2)
            writeShortLE(16)
            write("data".toByteArray())
            writeIntLE(dataSize)
        }.toByteArray()

        FileOutputStream(file).use { fos ->
            fos.write(header)
            val buf = ByteArray(dataSize)
            for (i in pcm.indices) {
                val v = pcm[i].toInt()
                buf[i * 2] = (v and 0xFF).toByte()
                buf[i * 2 + 1] = ((v ushr 8) and 0xFF).toByte()
            }
            fos.write(buf)
        }
        return file
    }

    private fun ByteArrayOutputStream.writeIntLE(value: Int) {
        write(value and 0xFF)
        write((value ushr 8) and 0xFF)
        write((value ushr 16) and 0xFF)
        write((value ushr 24) and 0xFF)
    }

    private fun ByteArrayOutputStream.writeShortLE(value: Int) {
        write(value and 0xFF)
        write((value ushr 8) and 0xFF)
    }
}
