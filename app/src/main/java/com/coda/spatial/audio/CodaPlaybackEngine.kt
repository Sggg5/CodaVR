package com.coda.spatial.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import com.coda.spatial.model.SynthRecipe
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

/**
 * Dual-mode playback engine for PicoCoda:
 * 1) Real HTTP/HTTPS audio stream playback via Android MediaPlayer when `streamUrl` is provided
 *    (e.g., from the custom JS plugin runtime or user-entered stream URL).
 * 2) Seamless fallback to the built-in real-time AudioTrack polyphonic chord synthesizer so every
 *    track is immediately playable offline on PICO hardware or emulator.
 */
class CodaPlaybackEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var playbackJob: Job? = null
    private var streamPollJob: Job? = null
    private var audioTrack: AudioTrack? = null
    private var mediaPlayer: MediaPlayer? = null
    private var isStreamingMode = false

    @Volatile
    private var isPlaying = false

    @Volatile
    private var volume = 0.72f

    @Volatile
    private var currentRecipe: SynthRecipe? = null

    @Volatile
    private var positionMs: Long = 0L

    @Volatile
    private var durationMs: Long = 180_000L

    var onTick: ((positionMs: Long) -> Unit)? = null
    var onTrackEnded: (() -> Unit)? = null
    var onDurationChanged: ((durationMs: Long) -> Unit)? = null
    var onSourceStatusChanged: ((label: String) -> Unit)? = null

    fun start(
        recipe: SynthRecipe,
        startPosMs: Long,
        totalDurationMs: Long,
        streamUrl: String? = null,
    ) {
        stop()
        currentRecipe = recipe
        positionMs = startPosMs.coerceIn(0L, totalDurationMs)
        durationMs = totalDurationMs
        isPlaying = true

        if (!streamUrl.isNullOrBlank() && (streamUrl.startsWith("http://") || streamUrl.startsWith("https://"))) {
            startHttpStream(streamUrl, recipe, startPosMs, totalDurationMs)
        } else {
            onSourceStatusChanged?.invoke("内置合成引擎")
            startOfflineSynth(recipe)
        }
    }

    private fun startHttpStream(
        url: String,
        fallbackRecipe: SynthRecipe,
        startPosMs: Long,
        fallbackDurationMs: Long,
    ) {
        isStreamingMode = true
        onSourceStatusChanged?.invoke("在线流缓冲中…")
        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(url)
                setVolume(volume, volume)
                setOnPreparedListener { player ->
                    if (!isPlaying || mediaPlayer !== player) return@setOnPreparedListener
                    val dur = player.duration.toLong().takeIf { it > 0L } ?: fallbackDurationMs
                    durationMs = dur
                    onDurationChanged?.invoke(dur)
                    if (startPosMs > 0L) {
                        player.seekTo(startPosMs.toInt().coerceAtMost(dur.toInt()))
                    }
                    player.start()
                    onSourceStatusChanged?.invoke("在线音频流")
                    startStreamTicker(player)
                }
                setOnCompletionListener {
                    this@CodaPlaybackEngine.isPlaying = false
                    streamPollJob?.cancel()
                    onTrackEnded?.invoke()
                }
                setOnErrorListener { _, _, _ ->
                    isStreamingMode = false
                    releaseMediaPlayer()
                    if (isPlaying) {
                        onSourceStatusChanged?.invoke("流加载失败 · 已切回内置合成")
                        startOfflineSynth(fallbackRecipe)
                    }
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        } catch (_: Throwable) {
            isStreamingMode = false
            releaseMediaPlayer()
            onSourceStatusChanged?.invoke("流不可用 · 已切回内置合成")
            startOfflineSynth(fallbackRecipe)
        }
    }

    private fun startStreamTicker(player: MediaPlayer) {
        streamPollJob?.cancel()
        streamPollJob = scope.launch {
            while (isActive && isPlaying && mediaPlayer === player) {
                try {
                    val pos = player.currentPosition.toLong().coerceAtLeast(0L)
                    positionMs = pos
                    onTick?.invoke(pos)
                } catch (_: Throwable) {
                    break
                }
                delay(60L)
            }
        }
    }

    private fun startOfflineSynth(recipe: SynthRecipe) {
        isStreamingMode = false
        currentRecipe = recipe

        playbackJob = scope.launch {
            val sampleRate = 22_050
            val chunkSamples = 512
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            ).coerceAtLeast(chunkSamples * 4)

            val track = try {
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
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
                    .also { it.play() }
            } catch (_: Throwable) {
                null
            }
            audioTrack = track

            val pcm = ShortArray(chunkSamples)
            var lastTickSent = -1L

            try {
                while (isActive && isPlaying) {
                    val activeRecipe = currentRecipe ?: break
                    val chordBeatMs = (60_000.0 / activeRecipe.bpm.coerceAtLeast(40) * 4.0)
                    val chords = activeRecipe.chords
                    val vol = volume.coerceIn(0f, 1f) * 0.22f

                    for (i in 0 until chunkSamples) {
                        val tSec = positionMs / 1000.0 + i.toDouble() / sampleRate
                        val tMs = tSec * 1000.0
                        val chordIdx = ((tMs / chordBeatMs).toInt().coerceAtLeast(0)) % chords.size
                        val chordPos = (tMs % chordBeatMs) / chordBeatMs

                        val attack = (chordPos / 0.06).coerceIn(0.0, 1.0)
                        val decay = (1.0 - (chordPos - 0.06).coerceAtLeast(0.0) * 0.48).coerceIn(0.35, 1.0)
                        val release = ((1.0 - chordPos) / 0.08).coerceIn(0.0, 1.0)
                        val env = attack * decay * release

                        val chord = chords[chordIdx]
                        var sample = 0.0
                        for (n in chord.indices) {
                            val freq = chord[n]
                            val phase = 2.0 * PI * freq * tSec
                            val tone = sin(phase) +
                                activeRecipe.waveformMix * 0.35 * sin(2.0 * phase) +
                                activeRecipe.shimmer * 0.12 * sin(3.0 * phase + 0.4)
                            sample += tone / chord.size
                        }

                        val rootFreq = chord.first() * 0.5
                        val bassEnv = (1.0 - (chordPos * 2.0 % 1.0) * 0.55).coerceIn(0.25, 1.0)
                        sample += 0.32 * bassEnv * sin(2.0 * PI * rootFreq * tSec)

                        val lfo = 0.88 + 0.12 * sin(2.0 * PI * 1.4 * tSec)
                        val finalVal = (sample * env * lfo * vol * Short.MAX_VALUE)
                            .toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        pcm[i] = finalVal.toShort()
                    }

                    if (track != null) {
                        track.write(pcm, 0, chunkSamples)
                    } else {
                        delay((chunkSamples * 1000L) / sampleRate)
                    }

                    positionMs += (chunkSamples * 1000L) / sampleRate
                    if (positionMs - lastTickSent >= 50L) {
                        lastTickSent = positionMs
                        onTick?.invoke(positionMs)
                    }

                    if (positionMs >= durationMs) {
                        isPlaying = false
                        onTrackEnded?.invoke()
                        break
                    }
                }
            } finally {
                try {
                    track?.pause()
                    track?.flush()
                    track?.release()
                } catch (_: Throwable) {
                }
                if (audioTrack === track) {
                    audioTrack = null
                }
            }
        }
    }

    fun pause() {
        isPlaying = false
        playbackJob?.cancel()
        playbackJob = null
        streamPollJob?.cancel()
        streamPollJob = null
        try {
            if (isStreamingMode) mediaPlayer?.pause()
        } catch (_: Throwable) {
        }
    }

    fun seekTo(newPosMs: Long) {
        positionMs = newPosMs.coerceIn(0L, durationMs)
        if (isStreamingMode) {
            try {
                mediaPlayer?.seekTo(positionMs.toInt())
            } catch (_: Throwable) {
            }
        }
        onTick?.invoke(positionMs)
    }

    fun setVolume(newVolume: Float) {
        volume = newVolume.coerceIn(0f, 1f)
        try {
            mediaPlayer?.setVolume(volume, volume)
        } catch (_: Throwable) {
        }
    }

    fun stop() {
        isPlaying = false
        playbackJob?.cancel()
        playbackJob = null
        streamPollJob?.cancel()
        streamPollJob = null
        releaseMediaPlayer()
        try {
            audioTrack?.pause()
            audioTrack?.flush()
            audioTrack?.release()
        } catch (_: Throwable) {
        }
        audioTrack = null
    }

    private fun releaseMediaPlayer() {
        try {
            mediaPlayer?.stop()
        } catch (_: Throwable) {
        }
        try {
            mediaPlayer?.reset()
            mediaPlayer?.release()
        } catch (_: Throwable) {
        }
        mediaPlayer = null
    }
}
