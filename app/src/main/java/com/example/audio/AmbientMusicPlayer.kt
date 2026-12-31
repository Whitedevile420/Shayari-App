package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

enum class AmbientTrack(
    val id: String,
    val title: String,
    val subtitle: String,
    val moodTag: String
) {
    RAAT_KHAMOSHI(
        id = "RAAT_KHAMOSHI",
        title = "Raat Ki Khamoshi",
        subtitle = "Deep midnight velvet pad",
        moodTag = "Broken Heart"
    ),
    BHEEGI_BAARISH(
        id = "BHEEGI_BAARISH",
        title = "Bheegi Baarish",
        subtitle = "Gentle window rain ambience",
        moodTag = "Sad Mood"
    ),
    ROYAL_BANSURI(
        id = "ROYAL_BANSURI",
        title = "Royal Tanpura",
        subtitle = "Warm classical palace drone",
        moodTag = "Royal Vibe"
    ),
    DARD_PIANO(
        id = "DARD_PIANO",
        title = "Dard Soft Chords",
        subtitle = "Slow minor nocturnal notes",
        moodTag = "Tanhaai"
    )
}

/**
 * 100% offline procedural ambient music synthesizer using AudioTrack.
 * Generates soothing royalty-free nocturnal soundscapes without network or bundled MP3 bloat.
 */
class AmbientMusicPlayer {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var playbackJob: Job? = null

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _currentTrack = MutableStateFlow(AmbientTrack.RAAT_KHAMOSHI)
    val currentTrack: StateFlow<AmbientTrack> = _currentTrack.asStateFlow()

    @Volatile
    private var targetVolume: Float = 0.45f

    private val sampleRate = 22050

    fun setVolume(volume: Float) {
        targetVolume = volume.coerceIn(0f, 1f)
    }

    fun selectTrack(track: AmbientTrack, autoPlay: Boolean = _isPlaying.value) {
        _currentTrack.value = track
        if (autoPlay) {
            stop()
            play()
        }
    }

    fun togglePlayPause() {
        if (_isPlaying.value) {
            stop()
        } else {
            play()
        }
    }

    fun play() {
        if (_isPlaying.value && playbackJob?.isActive == true) return
        _isPlaying.value = true
        val track = _currentTrack.value

        playbackJob = scope.launch {
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(4096)

            val audioTrack = try {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            } catch (_: Throwable) {
                _isPlaying.value = false
                return@launch
            }

            try {
                audioTrack.play()
                val chunkSize = 1024
                val buffer = ShortArray(chunkSize)
                var sampleIndex = 0L
                var smoothGain = 0f

                // Pink-ish rain filter state
                var lp1 = 0.0
                var lp2 = 0.0
                var lp3 = 0.0
                val rng = Random(42)

                // Chord progression for Dard Soft Chords (A minor -> F -> Dm -> E)
                val chords = arrayOf(
                    doubleArrayOf(220.0, 261.63, 329.63),
                    doubleArrayOf(174.61, 220.0, 261.63),
                    doubleArrayOf(146.83, 220.0, 261.63),
                    doubleArrayOf(164.81, 196.0, 246.94)
                )

                while (isActive && _isPlaying.value) {
                    val vol = targetVolume
                    for (i in 0 until chunkSize) {
                        val t = sampleIndex.toDouble() / sampleRate.toDouble()
                        smoothGain += (vol - smoothGain) * 0.0008f

                        val sample = when (track) {
                            AmbientTrack.RAAT_KHAMOSHI -> {
                                val swell = 0.65 + 0.35 * sin(2.0 * PI * 0.09 * t)
                                val base = sin(2.0 * PI * 110.0 * t) * 0.35 +
                                    sin(2.0 * PI * 164.81 * t) * 0.25 +
                                    sin(2.0 * PI * 220.0 * t + sin(2.0 * PI * 0.14 * t) * 0.4) * 0.22 +
                                    sin(2.0 * PI * 261.63 * t) * 0.12 * (0.5 + 0.5 * sin(2.0 * PI * 0.06 * t))
                                base * swell * 0.42
                            }
                            AmbientTrack.BHEEGI_BAARISH -> {
                                val white = rng.nextDouble() * 2.0 - 1.0
                                lp1 = 0.96 * lp1 + 0.04 * white
                                lp2 = 0.88 * lp2 + 0.12 * lp1
                                lp3 = 0.992 * lp3 + 0.008 * white
                                val gust = 0.72 + 0.28 * sin(2.0 * PI * 0.11 * t)
                                val rumble = sin(2.0 * PI * 98.0 * t) * 0.06
                                (lp2 * 1.45 + lp3 * 0.9) * gust * 0.38 + rumble
                            }
                            AmbientTrack.ROYAL_BANSURI -> {
                                // Classical Sa-Pa-Sa drone with gentle breathing overtone
                                val breath = 0.7 + 0.3 * sin(2.0 * PI * 0.12 * t)
                                val sa = 130.81
                                val pa = 196.00
                                val saHigh = 261.63
                                val overtone = sin(2.0 * PI * 329.63 * t) *
                                    (0.5 + 0.5 * sin(2.0 * PI * 0.055 * t)) * 0.15
                                val drone = sin(2.0 * PI * sa * t) * 0.38 +
                                    sin(2.0 * PI * pa * t) * 0.26 +
                                    sin(2.0 * PI * saHigh * t) * 0.18 +
                                    overtone
                                drone * breath * 0.40
                            }
                            AmbientTrack.DARD_PIANO -> {
                                val chordDuration = 4.5
                                val chordIdx = ((t / chordDuration).toInt()) % chords.size
                                val localT = t % chordDuration
                                val env = (1.0 - exp(-localT * 6.0)) * exp(-localT * 0.65)
                                val chord = chords[chordIdx]
                                val noteSum =
                                    sin(2.0 * PI * chord[0] * t) * 0.42 +
                                        sin(2.0 * PI * chord[1] * t) * 0.30 +
                                        sin(2.0 * PI * chord[2] * t) * 0.24 +
                                        sin(2.0 * PI * (chord[0] * 0.5) * t) * 0.16
                                val shimmer = sin(2.0 * PI * chord[2] * 2.0 * t) * 0.06 * exp(-localT * 1.4)
                                (noteSum + shimmer) * env * 0.52
                            }
                        }

                        val scaled = (sample * smoothGain * Short.MAX_VALUE)
                            .toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        buffer[i] = scaled.toShort()
                        sampleIndex++
                    }
                    audioTrack.write(buffer, 0, chunkSize)
                }
            } catch (_: Throwable) {
                // Gracefully stop if audio output unavailable
            } finally {
                try {
                    audioTrack.pause()
                    audioTrack.flush()
                    audioTrack.release()
                } catch (_: Throwable) {
                }
                _isPlaying.value = false
            }
        }
    }

    fun stop() {
        _isPlaying.value = false
        playbackJob?.cancel()
        playbackJob = null
    }
}
