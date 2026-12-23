package com.coda.spatial.model

import androidx.compose.ui.graphics.Color

enum class MusicProvider(val label: String, val badgeColor: Color) {
    NETEASE("网易云", Color(0xFFEC4949)),
    QQ("QQ音乐", Color(0xFF31C27C)),
    KUGOU("酷狗", Color(0xFF2CA2F9)),
    QISHUI("汽水", Color(0xFF9B5DE5)),
    LOCAL("本地", Color(0xFF6B7280)),
}

enum class AudioQuality(val label: String, val shortLabel: String, val bitrate: String) {
    STANDARD("标准音质", "标准", "128 kbps"),
    HIGH("极高音质", "HQ", "320 kbps"),
    LOSSLESS("无损 FLAC", "SQ", "16-bit / 44.1 kHz"),
    HI_RES("Hi-Res 母带", "HR", "24-bit / 96 kHz"),
    SPATIAL("空间音频", "SPATIAL", "Dolby Atmos"),
}

enum class RepeatMode(val label: String) {
    OFF("不循环"),
    ALL("列表循环"),
    ONE("单曲循环"),
}

enum class MainTab(val route: String, val label: String) {
    DISCOVER("discover", "推荐"),
    EXPLORE("explore", "探索"),
    LIBRARY("library", "音乐库"),
    SETTINGS("settings", "设置"),
}

enum class LibrarySection(val label: String) {
    LIKED("我喜欢的音乐"),
    PLAYLISTS("歌单"),
    RECENTS("最近播放"),
    REPORT("听歌报告"),
    DOWNLOADS("已下载"),
}

enum class NowPlayingTab(val label: String) {
    LYRICS("歌词"),
    QUEUE("待播清单"),
    COMMENTS("评论"),
}

data class ArtworkPaletteColors(
    val primary: Color,
    val secondary: Color,
    val accent: Color,
    val glow: Color,
)

data class LyricWord(
    val text: String,
    val startMs: Long,
    val endMs: Long,
)

data class LyricLine(
    val startMs: Long,
    val endMs: Long,
    val text: String,
    val translation: String? = null,
    val romaji: String? = null,
    val words: List<LyricWord> = emptyList(),
)

data class SongComment(
    val id: String,
    val author: String,
    val content: String,
    val likes: Int,
    val timeLabel: String,
    val provider: MusicProvider,
    val isLiked: Boolean = false,
)

data class SynthRecipe(
    val bpm: Int,
    val chords: List<List<Double>>,
    val waveformMix: Float = 0.35f,
    val shimmer: Float = 0.25f,
)

data class Track(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val year: Int,
    val provider: MusicProvider,
    val quality: AudioQuality,
    val palette: ArtworkPaletteColors,
    val artStyle: Int,
    val genre: String,
    val isLiked: Boolean = false,
    val isDownloaded: Boolean = false,
    val lyrics: List<LyricLine> = emptyList(),
    val comments: List<SongComment> = emptyList(),
    val synth: SynthRecipe,
    val streamUrl: String? = null,
)

data class Album(
    val id: String,
    val title: String,
    val artist: String,
    val year: Int,
    val genre: String,
    val palette: ArtworkPaletteColors,
    val artStyle: Int,
    val trackIds: List<String>,
)

data class Playlist(
    val id: String,
    val title: String,
    val subtitle: String,
    val trackIds: List<String>,
    val palette: ArtworkPaletteColors,
    val artStyle: Int,
)

data class ListeningMode(
    val id: String,
    val title: String,
    val subtitle: String,
    val palette: ArtworkPaletteColors,
    val trackIds: List<String>,
)

data class PluginItem(
    val id: String,
    val name: String,
    val version: String,
    val author: String,
    val description: String,
    val enabled: Boolean,
    val supportedProviders: List<MusicProvider>,
)

data class PlaybackUiState(
    val currentTrack: Track? = null,
    val queue: List<Track> = emptyList(),
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 180_000L,
    val volume: Float = 0.72f,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.ALL,
    val autoMixEnabled: Boolean = true,
    val crossfadeSeconds: Float = 4f,
    val selectedQuality: AudioQuality = AudioQuality.HI_RES,
    val showWordByWordLyrics: Boolean = true,
    val showTranslation: Boolean = true,
    val showRomaji: Boolean = true,
    val useSpatial3DCoverStage: Boolean = true,
    val activeSourceLabel: String = "内置合成引擎",
)
