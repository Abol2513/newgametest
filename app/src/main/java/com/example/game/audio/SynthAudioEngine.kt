package com.example.game.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.game.model.AudioSettings
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

enum class SoundEffect {
    SLASH,
    RING,
    JUMP,
    DASH,
    ENEMY_HIT,
    ENEMY_EXPLODE,
    PLAYER_HIT,
    POWER_UP,
    BOSS_WARNING,
    VICTORY,
}

class SynthAudioEngine {
    private val sampleRate = 22050
    private val sfxExecutor = Executors.newSingleThreadExecutor()
    private val settingsRef = AtomicReference(AudioSettings())
    private val isReleased = AtomicBoolean(false)
    private val isBgmRunning = AtomicBoolean(false)
    private var bgmThread: Thread? = null

    private val clipCache: Map<SoundEffect, ShortArray> by lazy {
        mapOf(
            SoundEffect.SLASH to generateSweep(0.11f, 920f, 220f, saw = true),
            SoundEffect.RING to generateToneSequence(floatArrayOf(987.77f, 1318.51f), 0.055f),
            SoundEffect.JUMP to generateSweep(0.12f, 260f, 640f, saw = false),
            SoundEffect.DASH to generateNoiseBurst(0.10f, 520f),
            SoundEffect.ENEMY_HIT to generateSweep(0.08f, 320f, 110f, saw = true),
            SoundEffect.ENEMY_EXPLODE to generateNoiseBurst(0.24f, 140f),
            SoundEffect.PLAYER_HIT to generateSweep(0.18f, 190f, 75f, saw = true),
            SoundEffect.POWER_UP to generateToneSequence(floatArrayOf(523.25f, 659.25f, 783.99f, 1046.50f), 0.06f),
            SoundEffect.BOSS_WARNING to generateToneSequence(floatArrayOf(185f, 140f, 185f, 140f), 0.14f),
            SoundEffect.VICTORY to generateToneSequence(floatArrayOf(523.25f, 659.25f, 783.99f, 1046.50f, 1318.51f), 0.09f),
        )
    }

    fun updateSettings(settings: AudioSettings) {
        settingsRef.set(settings)
        if (settings.isMuted || !settings.bgmEnabled || settings.masterVolume <= 0.01f || settings.bgmVolume <= 0.01f) {
            stopBgm()
        }
    }

    fun playSfx(effect: SoundEffect) {
        if (isReleased.get()) return
        val cfg = settingsRef.get()
        if (cfg.isMuted || !cfg.sfxEnabled) return
        val volume = (cfg.masterVolume * cfg.sfxVolume).coerceIn(0f, 1f)
        if (volume <= 0.01f) return

        sfxExecutor.execute {
            if (isReleased.get()) return@execute
            try {
                val samples = clipCache[effect] ?: return@execute
                playBufferOnce(samples, volume)
            } catch (_: Throwable) {
                // Safe fallback for headless/test environments without audio hardware
            }
        }
    }

    fun startBgmIfEnabled() {
        val cfg = settingsRef.get()
        if (isReleased.get() || cfg.isMuted || !cfg.bgmEnabled) return
        if (isBgmRunning.compareAndSet(false, true)) {
            bgmThread = Thread {
                var track: AudioTrack? = null
                try {
                    val minBuf = AudioTrack.getMinBufferSize(
                        sampleRate,
                        AudioFormat.CHANNEL_OUT_MONO,
                        AudioFormat.ENCODING_PCM_16BIT,
                    ).coerceAtLeast(2048)

                    track = AudioTrack.Builder()
                        .setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_GAME)
                                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                                .build(),
                        )
                        .setAudioFormat(
                            AudioFormat.Builder()
                                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                .setSampleRate(sampleRate)
                                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                .build(),
                        )
                        .setBufferSizeInBytes(minBuf)
                        .setTransferMode(AudioTrack.MODE_STREAM)
                        .build()

                    track.play()
                    val bassNotes = floatArrayOf(110f, 110f, 130.81f, 146.83f, 110f, 164.81f, 146.83f, 130.81f)
                    val arpNotes = floatArrayOf(440f, 523.25f, 659.25f, 523.25f, 587.33f, 659.25f, 783.99f, 659.25f)
                    val stepSamples = (sampleRate * 0.22f).toInt()
                    val buf = ShortArray(stepSamples)
                    var step = 0
                    while (isBgmRunning.get() && !isReleased.get()) {
                        val s = settingsRef.get()
                        if (s.isMuted || !s.bgmEnabled) {
                            Thread.sleep(60)
                            continue
                        }
                        val vol = (s.masterVolume * s.bgmVolume * 0.28f).coerceIn(0f, 0.5f)
                        val bassF = bassNotes[step % bassNotes.size]
                        val arpF = arpNotes[(step * 2) % arpNotes.size]
                        for (i in 0 until stepSamples) {
                            val t = i.toFloat() / sampleRate
                            val env = exp(-t * 6.5f)
                            val bass = sin(2.0 * PI * bassF * t).toFloat() * 0.65f
                            val arp = sin(2.0 * PI * arpF * t).toFloat() * 0.35f * env
                            val mixed = ((bass + arp) * vol * Short.MAX_VALUE).toInt()
                                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                            buf[i] = mixed.toShort()
                        }
                        track.write(buf, 0, buf.size)
                        step++
                    }
                } catch (_: Throwable) {
                    // Ignore in non-audio environments
                } finally {
                    try {
                        track?.stop()
                        track?.release()
                    } catch (_: Throwable) {
                    }
                    isBgmRunning.set(false)
                }
            }.apply {
                isDaemon = true
                name = "CyberSynthBGM"
                start()
            }
        }
    }

    fun stopBgm() {
        isBgmRunning.set(false)
        bgmThread = null
    }

    fun release() {
        isReleased.set(true)
        stopBgm()
        sfxExecutor.shutdownNow()
    }

    private fun playBufferOnce(samples: ShortArray, volume: Float) {
        val byteCount = samples.size * 2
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
            .setBufferSizeInBytes(byteCount.coerceAtLeast(1024))
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        val scaled = ShortArray(samples.size) { i ->
            (samples[i] * volume).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        track.write(scaled, 0, scaled.size)
        track.setNotificationMarkerPosition(scaled.size)
        track.setPlaybackPositionUpdateListener(object : AudioTrack.OnPlaybackPositionUpdateListener {
            override fun onMarkerReached(t: AudioTrack?) {
                try {
                    t?.release()
                } catch (_: Throwable) {
                }
            }

            override fun onPeriodicNotification(t: AudioTrack?) {}
        })
        track.play()
    }

    private fun generateSweep(durationSec: Float, startHz: Float, endHz: Float, saw: Boolean): ShortArray {
        val count = (sampleRate * durationSec).toInt().coerceAtLeast(1)
        var phase = 0.0
        return ShortArray(count) { i ->
            val progress = i.toFloat() / count
            val freq = startHz + (endHz - startHz) * progress
            phase += 2.0 * PI * freq / sampleRate
            val wave = if (saw) {
                ((phase / PI) % 2.0 - 1.0).toFloat()
            } else {
                sin(phase).toFloat()
            }
            val env = (1f - progress) * (1f - progress)
            (wave * env * 0.55f * Short.MAX_VALUE).toInt().toShort()
        }
    }

    private fun generateToneSequence(freqs: FloatArray, noteDurationSec: Float): ShortArray {
        val noteLen = (sampleRate * noteDurationSec).toInt().coerceAtLeast(1)
        val total = noteLen * freqs.size
        return ShortArray(total) { idx ->
            val noteIdx = (idx / noteLen).coerceAtMost(freqs.lastIndex)
            val localIdx = idx % noteLen
            val t = localIdx.toFloat() / sampleRate
            val env = exp(-t * 14f)
            val wave = sin(2.0 * PI * freqs[noteIdx] * t).toFloat()
            (wave * env * 0.55f * Short.MAX_VALUE).toInt().toShort()
        }
    }

    private fun generateNoiseBurst(durationSec: Float, centerHz: Float): ShortArray {
        val count = (sampleRate * durationSec).toInt().coerceAtLeast(1)
        var seed = 1337
        return ShortArray(count) { i ->
            seed = (seed * 1103515245 + 12345) and 0x7fffffff
            val noise = (seed / 1073741824.0f) - 1.0f
            val progress = i.toFloat() / count
            val mod = sin(2.0 * PI * centerHz * (i.toFloat() / sampleRate)).toFloat()
            val env = (1f - progress)
            ((noise * 0.6f + mod * 0.4f) * env * 0.5f * Short.MAX_VALUE).toInt().toShort()
        }
    }
}
