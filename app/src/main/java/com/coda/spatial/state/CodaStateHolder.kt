package com.coda.spatial.state

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.coda.spatial.audio.CodaPlaybackEngine
import com.coda.spatial.data.CodaCatalog
import com.coda.spatial.lyrics.TtmlLyricParser
import com.coda.spatial.model.AudioQuality
import com.coda.spatial.model.LibrarySection
import com.coda.spatial.model.MainTab
import com.coda.spatial.model.MusicProvider
import com.coda.spatial.model.NowPlayingTab
import com.coda.spatial.model.PlaybackUiState
import com.coda.spatial.model.PluginItem
import com.coda.spatial.model.RepeatMode
import com.coda.spatial.model.Track
import com.coda.spatial.plugin.CustomSourceRuntime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Central state holder for PicoCoda. Coordinates navigation, library favorites,
 * plugin toggles, Cover Flow overlay, immersive Now Playing presentation,
 * AMLL TTML lyric parsing, custom JS plugin runtime, and hybrid HTTP/Synth playback.
 */
class CodaStateHolder(context: Context? = null) {
    private val engine = CodaPlaybackEngine()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val jsRuntime: CustomSourceRuntime? = context?.let { CustomSourceRuntime(it) }

    var currentTab by mutableStateOf(MainTab.DISCOVER)
    var currentLibrarySection by mutableStateOf(LibrarySection.LIKED)
    var nowPlayingTab by mutableStateOf(NowPlayingTab.LYRICS)
    var showNowPlaying by mutableStateOf(false)
    var showCoverFlow by mutableStateOf(false)

    var searchQuery by mutableStateOf("")
    var selectedProviderFilter by mutableStateOf<MusicProvider?>(null)

    var jsPluginScript by mutableStateOf(CustomSourceRuntime.DEFAULT_DEMO_JS_PLUGIN)
    var pluginRuntimeStatus by mutableStateOf("未加载自定义 JS 脚本")
    var customStreamUrlInput by mutableStateOf("")
    var ttmlUrlInput by mutableStateOf("")
    var ttmlStatusMessage by mutableStateOf("内置 TTML XML 解析器已就绪")

    val tracks = mutableStateListOf<Track>().apply { addAll(CodaCatalog.tracks) }
    val likedIds = mutableStateListOf<String>().apply {
        addAll(CodaCatalog.tracks.filter { it.isLiked }.map { it.id })
    }
    val downloadedIds = mutableStateListOf<String>().apply {
        addAll(CodaCatalog.tracks.filter { it.isDownloaded }.map { it.id })
    }
    val recentIds = mutableStateListOf<String>().apply {
        addAll(listOf("t1", "t2", "t3", "t5"))
    }
    val plugins = mutableStateListOf<PluginItem>().apply {
        addAll(CodaCatalog.defaultPlugins)
    }
    val likedCommentIds = mutableStateListOf<String>()

    var playback by mutableStateOf(
        PlaybackUiState(
            currentTrack = CodaCatalog.tracks.first(),
            queue = CodaCatalog.tracks,
            isPlaying = false,
            positionMs = 14_500L,
            durationMs = CodaCatalog.tracks.first().durationMs,
        )
    )
        private set

    init {
        engine.onTick = { posMs ->
            playback = playback.copy(positionMs = posMs)
        }
        engine.onTrackEnded = {
            handleTrackEnded()
        }
        engine.onDurationChanged = { dur ->
            playback = playback.copy(durationMs = dur)
        }
        engine.onSourceStatusChanged = { label ->
            playback = playback.copy(activeSourceLabel = label)
        }
    }

    fun playTrack(track: Track, newQueue: List<Track>? = null, openNowPlaying: Boolean = false) {
        val queueToUse = newQueue ?: playback.queue.ifEmpty { tracks.toList() }
        playback = playback.copy(
            currentTrack = track,
            queue = queueToUse,
            isPlaying = true,
            positionMs = 0L,
            durationMs = track.durationMs,
        )
        addRecent(track.id)
        engine.setVolume(playback.volume)
        engine.start(track.synth, 0L, track.durationMs, streamUrl = track.streamUrl)
        if (openNowPlaying) {
            showNowPlaying = true
            showCoverFlow = false
        }
    }

    fun togglePlayPause() {
        val track = playback.currentTrack ?: return
        if (playback.isPlaying) {
            engine.pause()
            playback = playback.copy(isPlaying = false)
        } else {
            playback = playback.copy(isPlaying = true)
            engine.setVolume(playback.volume)
            engine.start(track.synth, playback.positionMs, track.durationMs, streamUrl = track.streamUrl)
        }
    }

    fun seekTo(positionMs: Long) {
        val clamped = positionMs.coerceIn(0L, playback.durationMs)
        playback = playback.copy(positionMs = clamped)
        engine.seekTo(clamped)
    }

    fun setVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        playback = playback.copy(volume = clamped)
        engine.setVolume(clamped)
    }

    fun playNext() {
        val q = playback.queue.ifEmpty { tracks.toList() }
        if (q.isEmpty()) return
        val currentIdx = q.indexOfFirst { it.id == playback.currentTrack?.id }
        val nextTrack = if (playback.shuffleEnabled && q.size > 1) {
            q.filter { it.id != playback.currentTrack?.id }.random()
        } else {
            q[(currentIdx + 1) % q.size]
        }
        playTrack(nextTrack, q)
    }

    fun playPrevious() {
        val q = playback.queue.ifEmpty { tracks.toList() }
        if (q.isEmpty()) return
        if (playback.positionMs > 5_000L) {
            seekTo(0L)
            return
        }
        val currentIdx = q.indexOfFirst { it.id == playback.currentTrack?.id }
        val prevIdx = if (currentIdx <= 0) q.lastIndex else currentIdx - 1
        playTrack(q[prevIdx], q)
    }

    private fun handleTrackEnded() {
        when (playback.repeatMode) {
            RepeatMode.ONE -> playback.currentTrack?.let { playTrack(it) }
            RepeatMode.ALL -> playNext()
            RepeatMode.OFF -> {
                val q = playback.queue
                val idx = q.indexOfFirst { it.id == playback.currentTrack?.id }
                if (idx in 0 until q.lastIndex) {
                    playTrack(q[idx + 1], q)
                } else {
                    engine.pause()
                    playback = playback.copy(isPlaying = false, positionMs = 0L)
                }
            }
        }
    }

    fun toggleShuffle() {
        playback = playback.copy(shuffleEnabled = !playback.shuffleEnabled)
    }

    fun cycleRepeatMode() {
        val next = when (playback.repeatMode) {
            RepeatMode.OFF -> RepeatMode.ALL
            RepeatMode.ALL -> RepeatMode.ONE
            RepeatMode.ONE -> RepeatMode.OFF
        }
        playback = playback.copy(repeatMode = next)
    }

    fun toggleAutoMix() {
        playback = playback.copy(autoMixEnabled = !playback.autoMixEnabled)
    }

    fun setCrossfadeSeconds(seconds: Float) {
        playback = playback.copy(crossfadeSeconds = seconds.coerceIn(0f, 12f))
    }

    fun setSelectedQuality(quality: AudioQuality) {
        playback = playback.copy(selectedQuality = quality)
    }

    fun toggleWordByWordLyrics() {
        playback = playback.copy(showWordByWordLyrics = !playback.showWordByWordLyrics)
    }

    fun toggleTranslation() {
        playback = playback.copy(showTranslation = !playback.showTranslation)
    }

    fun toggleRomaji() {
        playback = playback.copy(showRomaji = !playback.showRomaji)
    }

    fun toggleSpatial3DCoverStage() {
        playback = playback.copy(useSpatial3DCoverStage = !playback.useSpatial3DCoverStage)
    }

    fun loadJsPluginScript() {
        val rt = jsRuntime ?: run {
            pluginRuntimeStatus = "当前环境无 WebView JS 运行时"
            return
        }
        pluginRuntimeStatus = "正在加载 JS 插件…"
        scope.launch {
            rt.loadScript(jsPluginScript).fold(
                onSuccess = { msg -> pluginRuntimeStatus = "已加载：$msg" },
                onFailure = { err -> pluginRuntimeStatus = "加载失败：${err.message}" },
            )
        }
    }

    fun testResolveCurrentTrackWithJs() {
        val rt = jsRuntime ?: run {
            pluginRuntimeStatus = "当前环境无 WebView JS 运行时"
            return
        }
        val track = playback.currentTrack ?: return
        pluginRuntimeStatus = "正在调用 resolveAudioUrl(${track.title})…"
        scope.launch {
            rt.resolveStream(
                trackId = track.id,
                title = track.title,
                artist = track.artist,
                provider = track.provider,
                quality = playback.selectedQuality.shortLabel,
            ).fold(
                onSuccess = { res ->
                    pluginRuntimeStatus = "解析成功 [${res.sourceName}]: ${res.url}"
                    customStreamUrlInput = res.url
                },
                onFailure = { err ->
                    pluginRuntimeStatus = "解析失败：${err.message}"
                },
            )
        }
    }

    fun playCustomStreamUrl() {
        val url = customStreamUrlInput.trim()
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            pluginRuntimeStatus = "请输入有效的 http:// 或 https:// 音频流地址"
            return
        }
        val base = playback.currentTrack ?: tracks.first()
        val streamTrack = base.copy(
            id = "stream_${url.hashCode()}",
            title = "在线音频流",
            artist = url.substringAfter("://").substringBefore('/'),
            album = "自定义 HTTP 流",
            streamUrl = url,
        )
        pluginRuntimeStatus = "正在尝试播放：$url"
        playTrack(streamTrack, playback.queue, openNowPlaying = true)
    }

    fun applySampleAmllTtmlToCurrentTrack() {
        val current = playback.currentTrack ?: return
        val parsed = TtmlLyricParser.parse(TtmlLyricParser.SAMPLE_AMLL_TTML)
        if (parsed.lines.isEmpty()) {
            ttmlStatusMessage = "示例 TTML 解析为空"
            return
        }
        val updated = current.copy(lyrics = parsed.lines)
        replaceTrackInLists(updated)
        ttmlStatusMessage = "已注入 ${parsed.lines.size} 行 AMLL TTML 逐字歌词到《${current.title}》"
        seekTo(0L)
    }

    fun fetchTtmlFromUrl() {
        val url = ttmlUrlInput.trim()
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            ttmlStatusMessage = "请输入有效的 TTML URL (http/https)"
            return
        }
        val current = playback.currentTrack ?: return
        ttmlStatusMessage = "正在拉取并解析 TTML…"
        scope.launch {
            TtmlLyricParser.fetchAndParse(url).fold(
                onSuccess = { parsed ->
                    val updated = current.copy(lyrics = parsed.lines)
                    replaceTrackInLists(updated)
                    ttmlStatusMessage = "成功加载 ${parsed.lines.size} 行 TTML 歌词到《${current.title}》"
                },
                onFailure = { err ->
                    ttmlStatusMessage = "TTML 加载失败：${err.message}"
                },
            )
        }
    }

    private fun replaceTrackInLists(updated: Track) {
        val idx = tracks.indexOfFirst { it.id == updated.id }
        if (idx >= 0) tracks[idx] = updated
        val newQueue = playback.queue.map { if (it.id == updated.id) updated else it }
        playback = playback.copy(
            currentTrack = if (playback.currentTrack?.id == updated.id) updated else playback.currentTrack,
            queue = newQueue,
        )
    }

    fun isLiked(trackId: String): Boolean = likedIds.contains(trackId)

    fun toggleLike(trackId: String) {
        if (likedIds.contains(trackId)) likedIds.remove(trackId) else likedIds.add(0, trackId)
    }

    fun isDownloaded(trackId: String): Boolean = downloadedIds.contains(trackId)

    fun toggleDownload(trackId: String) {
        if (downloadedIds.contains(trackId)) downloadedIds.remove(trackId) else downloadedIds.add(0, trackId)
    }

    fun toggleCommentLike(commentId: String) {
        if (likedCommentIds.contains(commentId)) {
            likedCommentIds.remove(commentId)
        } else {
            likedCommentIds.add(commentId)
        }
    }

    fun togglePlugin(pluginId: String) {
        val idx = plugins.indexOfFirst { it.id == pluginId }
        if (idx >= 0) {
            plugins[idx] = plugins[idx].copy(enabled = !plugins[idx].enabled)
        }
    }

    private fun addRecent(trackId: String) {
        recentIds.remove(trackId)
        recentIds.add(0, trackId)
        if (recentIds.size > 20) {
            recentIds.removeAt(recentIds.lastIndex)
        }
    }

    fun likedTracks(): List<Track> = tracks.filter { likedIds.contains(it.id) }
    fun downloadedTracks(): List<Track> = tracks.filter { downloadedIds.contains(it.id) }
    fun recentTracks(): List<Track> = recentIds.mapNotNull { id -> tracks.find { it.id == id } }

    fun filteredTracks(): List<Track> {
        val q = searchQuery.trim().lowercase()
        val provider = selectedProviderFilter
        return tracks.filter { track ->
            val matchProvider = provider == null || track.provider == provider
            val matchQuery = q.isEmpty() ||
                track.title.lowercase().contains(q) ||
                track.artist.lowercase().contains(q) ||
                track.album.lowercase().contains(q) ||
                track.genre.lowercase().contains(q) ||
                track.quality.shortLabel.lowercase().contains(q)
            matchProvider && matchQuery
        }
    }

    fun dispose() {
        engine.stop()
        jsRuntime?.destroy()
    }
}
