package com.coda.spatial.data

import androidx.compose.ui.graphics.Color
import com.coda.spatial.model.Album
import com.coda.spatial.model.ArtworkPaletteColors
import com.coda.spatial.model.AudioQuality
import com.coda.spatial.model.ListeningMode
import com.coda.spatial.model.LyricLine
import com.coda.spatial.model.LyricWord
import com.coda.spatial.model.MusicProvider
import com.coda.spatial.model.Playlist
import com.coda.spatial.model.PluginItem
import com.coda.spatial.model.SongComment
import com.coda.spatial.model.SynthRecipe
import com.coda.spatial.model.Track

private fun buildTimedLine(
    startMs: Long,
    endMs: Long,
    text: String,
    translation: String? = null,
    romaji: String? = null,
): LyricLine {
    val chars = text.toList()
    val totalDuration = (endMs - startMs).coerceAtLeast(300L)
    val words = if (chars.isEmpty()) {
        emptyList()
    } else {
        val perChar = totalDuration.toDouble() / chars.size
        chars.mapIndexed { idx, ch ->
            LyricWord(
                text = ch.toString(),
                startMs = startMs + (idx * perChar).toLong(),
                endMs = startMs + ((idx + 1) * perChar).toLong(),
            )
        }
    }
    return LyricLine(
        startMs = startMs,
        endMs = endMs,
        text = text,
        translation = translation,
        romaji = romaji,
        words = words,
    )
}

object CodaCatalog {

    private val deepOcean = ArtworkPaletteColors(
        primary = Color(0xFF153B6E),
        secondary = Color(0xFF0A1628),
        accent = Color(0xFF4CC9F0),
        glow = Color(0xFF2B6CB0),
    )

    private val sunsetAmber = ArtworkPaletteColors(
        primary = Color(0xFF9E3A26),
        secondary = Color(0xFF241016),
        accent = Color(0xFFFFB703),
        glow = Color(0xFFE76F51),
    )

    private val mistySakura = ArtworkPaletteColors(
        primary = Color(0xFF7B3E61),
        secondary = Color(0xFF1F1224),
        accent = Color(0xFFFF9EC4),
        glow = Color(0xFFC06C84),
    )

    private val midnightForest = ArtworkPaletteColors(
        primary = Color(0xFF1E4D3B),
        secondary = Color(0xFF0D1D18),
        accent = Color(0xFF6EE7B7),
        glow = Color(0xFF2D6A4F),
    )

    private val neonViolet = ArtworkPaletteColors(
        primary = Color(0xFF4A2574),
        secondary = Color(0xFF140D26),
        accent = Color(0xFFC084FC),
        glow = Color(0xFF7C3AED),
    )

    private val silverNoir = ArtworkPaletteColors(
        primary = Color(0xFF3E4452),
        secondary = Color(0xFF12141A),
        accent = Color(0xFFE5E7EB),
        glow = Color(0xFF64748B),
    )

    private val twilightIndigo = ArtworkPaletteColors(
        primary = Color(0xFF283593),
        secondary = Color(0xFF0D1126),
        accent = Color(0xFF818CF8),
        glow = Color(0xFF4F46E5),
    )

    private val warmTerracotta = ArtworkPaletteColors(
        primary = Color(0xFF8C4A32),
        secondary = Color(0xFF21130F),
        accent = Color(0xFFF4A261),
        glow = Color(0xFFC86D51),
    )

    val tracks: List<Track> = listOf(
        Track(
            id = "t1",
            title = "深海电台",
            artist = "林屿",
            album = "蓝调潮汐",
            durationMs = 192_000L,
            year = 2025,
            provider = MusicProvider.NETEASE,
            quality = AudioQuality.HI_RES,
            palette = deepOcean,
            artStyle = 0,
            genre = "Indie Pop",
            isLiked = true,
            isDownloaded = true,
            lyrics = listOf(
                buildTimedLine(0, 6_000, "信号穿过午夜的海面", "The signal drifts across the midnight sea"),
                buildTimedLine(6_000, 12_500, "我在玻璃窗外听见浪声", "Outside the glass I hear the quiet tide"),
                buildTimedLine(12_500, 19_000, "指针停在凌晨两点半", "Hands are resting at half past two"),
                buildTimedLine(19_000, 26_000, "蓝色的光把房间轻轻染淡", "Blue light softly washes over the room"),
                buildTimedLine(26_000, 33_000, "如果此刻你也戴着耳机", "If you are wearing headphones right now"),
                buildTimedLine(33_000, 40_000, "就把频率调到同一个夜晚", "Tune into the very same night with me"),
                buildTimedLine(40_000, 47_500, "不需要太多言语来解释", "No need for too many words to explain"),
                buildTimedLine(47_500, 55_000, "让和弦在空气里慢慢漂浮", "Let the chords drift slowly in the air"),
                buildTimedLine(55_000, 63_000, "每一颗微小的气泡都在发光", "Every tiny bubble glows with warmth"),
                buildTimedLine(63_000, 72_000, "像是没说出口的温柔晚安", "Like an unspoken gentle goodnight"),
                buildTimedLine(72_000, 192_000, "♪ 尾声 · 潮汐渐远 ♪", "Outro · The tide fades into the horizon"),
            ),
            comments = listOf(
                SongComment("c1", "阿澈", "在空间里戴上头显听这首，感觉整个房间真的沉进了深海。", 1842, "2小时前", MusicProvider.NETEASE),
                SongComment("c2", "Mika", "前奏那个电钢琴音色太温柔了，适合深夜写代码。", 926, "昨天", MusicProvider.QQ),
                SongComment("c3", "周舟", "AutoMix 接下一首几乎无缝，体验太舒服了。", 413, "3天前", MusicProvider.NETEASE),
            ),
            synth = SynthRecipe(
                bpm = 78,
                chords = listOf(
                    listOf(174.61, 220.00, 261.63, 329.63), // Fmaj7
                    listOf(164.81, 196.00, 246.94, 293.66), // Em7
                    listOf(146.83, 174.61, 220.00, 261.63), // Dm7
                    listOf(130.81, 164.81, 196.00, 246.94), // Cmaj7
                ),
                waveformMix = 0.25f,
                shimmer = 0.35f,
            ),
        ),
        Track(
            id = "t2",
            title = "落日飞行",
            artist = "苏南",
            album = "琥珀余晖",
            durationMs = 204_000L,
            year = 2026,
            provider = MusicProvider.QQ,
            quality = AudioQuality.SPATIAL,
            palette = sunsetAmber,
            artStyle = 1,
            genre = "Dream Pop",
            isLiked = true,
            isDownloaded = true,
            lyrics = listOf(
                buildTimedLine(0, 6_500, "云层被晚霞烧成橘红色", "Clouds turn tangerine under the evening glow"),
                buildTimedLine(6_500, 13_000, "我们沿着海岸线一路向西", "We follow the shoreline all the way west"),
                buildTimedLine(13_000, 20_000, "后视镜里的灯火越来越小", "Lights in the mirror grow smaller and small"),
                buildTimedLine(20_000, 27_000, "风把昨天的烦恼吹散在天际", "The wind scatters yesterday across the sky"),
                buildTimedLine(27_000, 34_000, "把音乐开大一点吧", "Turn the music up just a little more"),
                buildTimedLine(34_000, 41_500, "让心跳跟着鼓点一起起伏", "Let our pulse rise and fall with the beat"),
                buildTimedLine(41_500, 49_000, "哪怕夏夜很快就会结束", "Even if the summer night ends too soon"),
                buildTimedLine(49_000, 57_000, "此刻的光芒也足够温暖整季", "This glow is enough to warm the whole season"),
                buildTimedLine(57_000, 204_000, "♪ 间奏 · 余晖漫过海平线 ♪", "Interlude · Sunset fades over the horizon"),
            ),
            comments = listOf(
                SongComment("c4", "柚子茶", "落日配这个暖色调封面取色背景，氛围感拉满了！", 2310, "5小时前", MusicProvider.QQ),
                SongComment("c5", "Ray", "副歌进来那一刻鸡皮疙瘩起来了。", 648, "1天前", MusicProvider.NETEASE),
            ),
            synth = SynthRecipe(
                bpm = 96,
                chords = listOf(
                    listOf(220.00, 261.63, 329.63, 392.00), // Am7
                    listOf(174.61, 220.00, 261.63, 329.63), // Fmaj7
                    listOf(130.81, 164.81, 196.00, 246.94), // Cmaj7
                    listOf(196.00, 246.94, 293.66, 392.00), // G6
                ),
                waveformMix = 0.4f,
                shimmer = 0.28f,
            ),
        ),
        Track(
            id = "t3",
            title = "火花と残響",
            artist = "Haruka",
            album = "夜明けの窓",
            durationMs = 218_000L,
            year = 2025,
            provider = MusicProvider.NETEASE,
            quality = AudioQuality.LOSSLESS,
            palette = mistySakura,
            artStyle = 2,
            genre = "J-Pop",
            isLiked = true,
            isDownloaded = false,
            lyrics = listOf(
                buildTimedLine(
                    0, 6_500,
                    "静かな夜に溶けてゆく声",
                    "声音在寂静的夜晚里渐渐融化",
                    "Shizuka na yoru ni tokete yuku koe",
                ),
                buildTimedLine(
                    6_500, 13_500,
                    "遠い街の灯りが揺れている",
                    "远处城市的灯火正在轻轻摇曳",
                    "Tooi machi no akari ga yurete iru",
                ),
                buildTimedLine(
                    13_500, 21_000,
                    "君がくれた言葉を数えながら",
                    "一边细数着你曾留给我的话语",
                    "Kimi ga kureta kotoba o kazoenagara",
                ),
                buildTimedLine(
                    21_000, 28_500,
                    "桜色の空を仰いでいた",
                    "抬头仰望那片樱花色的天空",
                    "Sakurairo no sora o aoide ita",
                ),
                buildTimedLine(
                    28_500, 36_000,
                    "消えない残響が胸に響いて",
                    "未曾消散的余响在心底回荡",
                    "Kienai zankyou ga mune ni hibiite",
                ),
                buildTimedLine(
                    36_000, 44_000,
                    "また次の朝で会える気がした",
                    "仿佛在下一个清晨还能再次相遇",
                    "Mata tsugi no asa de aeru ki ga shita",
                ),
                buildTimedLine(
                    44_000, 218_000,
                    "♪ インスト · 残響 ♪",
                    "纯音乐 · 余响",
                    "Instrumental · Echoes",
                ),
            ),
            comments = listOf(
                SongComment("c6", "空蝉", "罗马音和中文翻译都对齐得很干净，看着太舒服了。", 1520, "6小时前", MusicProvider.NETEASE),
                SongComment("c7", "Kenji", "夜の散歩にぴったりな一曲。", 780, "2天前", MusicProvider.QISHUI),
            ),
            synth = SynthRecipe(
                bpm = 84,
                chords = listOf(
                    listOf(246.94, 293.66, 369.99, 440.00), // Bm7
                    listOf(196.00, 246.94, 293.66, 369.99), // Gmaj7
                    listOf(146.83, 185.00, 220.00, 277.18), // Dmaj7
                    listOf(220.00, 277.18, 329.63, 415.30), // Amaj7
                ),
                waveformMix = 0.22f,
                shimmer = 0.45f,
            ),
        ),
        Track(
            id = "t4",
            title = "松针雨",
            artist = "陈默",
            album = "无声森林",
            durationMs = 176_000L,
            year = 2024,
            provider = MusicProvider.QISHUI,
            quality = AudioQuality.LOSSLESS,
            palette = midnightForest,
            artStyle = 3,
            genre = "Ambient",
            isLiked = false,
            isDownloaded = true,
            lyrics = listOf(
                buildTimedLine(0, 7_000, "雨滴落在青苔覆盖的屋檐", "Raindrops land on the moss-covered eaves"),
                buildTimedLine(7_000, 14_500, "远山被薄雾轻轻抱住", "Distant hills are wrapped softly in mist"),
                buildTimedLine(14_500, 22_000, "壁炉里的松木发出微弱声响", "Pinewood crackles gently in the hearth"),
                buildTimedLine(22_000, 30_000, "时间好像在这里放慢了脚步", "Time seems to slow its footsteps right here"),
                buildTimedLine(30_000, 38_000, "泡一杯温热的焙茶", "Brew a warm cup of roasted tea"),
                buildTimedLine(38_000, 176_000, "♪ 纯音乐 · 林间细雨 ♪", "Instrumental · Rain through the pines"),
            ),
            comments = listOf(
                SongComment("c8", "栖川", "专注工作的时候单曲循环了一整个下午。", 531, "4天前", MusicProvider.QISHUI),
            ),
            synth = SynthRecipe(
                bpm = 64,
                chords = listOf(
                    listOf(164.81, 196.00, 246.94, 293.66), // Em7
                    listOf(130.81, 164.81, 196.00, 246.94), // Cmaj7
                    listOf(196.00, 246.94, 293.66, 369.99), // Gmaj7
                    listOf(146.83, 185.00, 220.00, 261.63), // D7
                ),
                waveformMix = 0.16f,
                shimmer = 0.30f,
            ),
        ),
        Track(
            id = "t5",
            title = "玻璃霓虹",
            artist = "NOVA",
            album = "都市光谱",
            durationMs = 198_000L,
            year = 2026,
            provider = MusicProvider.KUGOU,
            quality = AudioQuality.SPATIAL,
            palette = neonViolet,
            artStyle = 4,
            genre = "Synthwave",
            isLiked = true,
            isDownloaded = false,
            lyrics = listOf(
                buildTimedLine(0, 5_500, "紫色的倒影洒满潮湿街道", "Violet reflections spill down wet avenues"),
                buildTimedLine(5_500, 11_500, "高架桥上流动着金色尾灯", "Golden taillights stream across the bridge"),
                buildTimedLine(11_500, 17_500, "我们穿过闪烁的玻璃走廊", "We walk through corridors of glowing glass"),
                buildTimedLine(17_500, 23_500, "每一个转角都是新的频率", "Every corner tunes to a brighter frequency"),
                buildTimedLine(23_500, 30_000, "失重感慢慢包围这整座城市", "Weightlessness slowly surrounds this whole city"),
                buildTimedLine(30_000, 198_000, "♪ 电子律动 · 霓虹夜行 ♪", "Synth · Midnight Drive"),
            ),
            comments = listOf(
                SongComment("c9", "Zero", "合成器铺底质感很赞，PICO 空间 UI 下尤其契合。", 1104, "1天前", MusicProvider.KUGOU),
            ),
            synth = SynthRecipe(
                bpm = 108,
                chords = listOf(
                    listOf(146.83, 174.61, 220.00, 261.63), // Dm7
                    listOf(233.08, 293.66, 349.23, 440.00), // Bbmaj7
                    listOf(174.61, 220.00, 261.63, 329.63), // Fmaj7
                    listOf(130.81, 164.81, 196.00, 246.94), // Cmaj7
                ),
                waveformMix = 0.5f,
                shimmer = 0.42f,
            ),
        ),
        Track(
            id = "t6",
            title = "黑白默片",
            artist = "陆沉",
            album = "胶片日记",
            durationMs = 210_000L,
            year = 2023,
            provider = MusicProvider.LOCAL,
            quality = AudioQuality.HI_RES,
            palette = silverNoir,
            artStyle = 5,
            genre = "Lo-Fi",
            isLiked = false,
            isDownloaded = true,
            lyrics = listOf(
                buildTimedLine(0, 7_000, "老式放映机发出轻微的咔哒声", "An old projector clicks softly in the dark"),
                buildTimedLine(7_000, 14_000, "灰白色的光束停在半空中", "A silver beam pauses quietly in mid-air"),
                buildTimedLine(14_000, 21_000, "褪色的记忆重新清晰起来", "Faded memories come back into sharp focus"),
                buildTimedLine(21_000, 28_000, "不需要滤镜也已经足够动人", "No filter needed to feel how vivid it was"),
                buildTimedLine(28_000, 210_000, "♪ 黑胶余音 · 慢放 ♪", "Vinyl Outtakes · Slow Reel"),
            ),
            comments = listOf(
                SongComment("c10", "老白", "离线无插件也能直接播放本地缓存，这点太重要了。", 672, "5天前", MusicProvider.LOCAL),
            ),
            synth = SynthRecipe(
                bpm = 72,
                chords = listOf(
                    listOf(130.81, 155.56, 196.00, 233.08), // Cm7
                    listOf(174.61, 207.65, 261.63, 311.13), // Fm7
                    listOf(155.56, 196.00, 233.08, 293.66), // Ebmaj7
                    listOf(196.00, 246.94, 293.66, 349.23), // G7
                ),
                waveformMix = 0.28f,
                shimmer = 0.18f,
            ),
        ),
        Track(
            id = "t7",
            title = "星轨漫游",
            artist = "Echo Lab",
            album = "轨道 06",
            durationMs = 224_000L,
            year = 2026,
            provider = MusicProvider.QQ,
            quality = AudioQuality.SPATIAL,
            palette = twilightIndigo,
            artStyle = 0,
            genre = "Ambient",
            isLiked = true,
            isDownloaded = true,
            lyrics = listOf(
                buildTimedLine(0, 8_000, "穿越大气层后世界突然安静", "Past the atmosphere the world turns silent"),
                buildTimedLine(8_000, 16_000, "蓝色弧线在舷窗外缓慢转动", "A blue arc slowly curves outside the window"),
                buildTimedLine(16_000, 24_000, "失重的心跳与星光同频闪烁", "A weightless heartbeat pulses with the stars"),
                buildTimedLine(24_000, 224_000, "♪ 空间氛围 · 轨道漂流 ♪", "Spatial Ambient · Orbital Drift"),
            ),
            comments = listOf(
                SongComment("c11", "Astro", "这首非常适合戴着 PICO 看星空环境。", 890, "3小时前", MusicProvider.QQ),
            ),
            synth = SynthRecipe(
                bpm = 68,
                chords = listOf(
                    listOf(146.83, 185.00, 220.00, 277.18), // Dmaj7
                    listOf(164.81, 196.00, 246.94, 293.66), // Em7
                    listOf(185.00, 220.00, 277.18, 329.63), // F#m7
                    listOf(196.00, 246.94, 293.66, 369.99), // Gmaj7
                ),
                waveformMix = 0.2f,
                shimmer = 0.5f,
            ),
        ),
        Track(
            id = "t8",
            title = "午后咖啡馆",
            artist = "夏木",
            album = "陶土色下午",
            durationMs = 186_000L,
            year = 2025,
            provider = MusicProvider.NETEASE,
            quality = AudioQuality.HIGH,
            palette = warmTerracotta,
            artStyle = 1,
            genre = "Lo-Fi",
            isLiked = false,
            isDownloaded = false,
            lyrics = listOf(
                buildTimedLine(0, 6_500, "百叶窗切开三点钟的阳光", "Blinds slice the three o'clock afternoon sun"),
                buildTimedLine(6_500, 13_000, "冰块在杯壁轻轻碰响", "Ice gently chimes against the glass wall"),
                buildTimedLine(13_000, 19_500, "翻过书页时闻到淡淡烘焙香", "Turning a page brings the scent of roasted beans"),
                buildTimedLine(19_500, 186_000, "♪ 懒散爵士 · 午后时光 ♪", "Lazy Jazz · Afternoon Brew"),
            ),
            comments = listOf(
                SongComment("c12", "小满", "暖色调真的好治愈，周末必备。", 412, "1周前", MusicProvider.NETEASE),
            ),
            synth = SynthRecipe(
                bpm = 88,
                chords = listOf(
                    listOf(174.61, 220.00, 261.63, 329.63), // Fmaj7
                    listOf(196.00, 246.94, 293.66, 349.23), // G7
                    listOf(164.81, 196.00, 246.94, 293.66), // Em7
                    listOf(220.00, 261.63, 329.63, 392.00), // Am7
                ),
                waveformMix = 0.3f,
                shimmer = 0.22f,
            ),
        ),
    )

    val albums: List<Album> = listOf(
        Album("a1", "蓝调潮汐", "林屿", 2025, "Indie Pop", deepOcean, 0, listOf("t1")),
        Album("a2", "琥珀余晖", "苏南", 2026, "Dream Pop", sunsetAmber, 1, listOf("t2")),
        Album("a3", "夜明けの窓", "Haruka", 2025, "J-Pop", mistySakura, 2, listOf("t3")),
        Album("a4", "无声森林", "陈默", 2024, "Ambient", midnightForest, 3, listOf("t4")),
        Album("a5", "都市光谱", "NOVA", 2026, "Synthwave", neonViolet, 4, listOf("t5")),
        Album("a6", "胶片日记", "陆沉", 2023, "Lo-Fi", silverNoir, 5, listOf("t6")),
        Album("a7", "轨道 06", "Echo Lab", 2026, "Ambient", twilightIndigo, 0, listOf("t7")),
        Album("a8", "陶土色下午", "夏木", 2025, "Lo-Fi", warmTerracotta, 1, listOf("t8")),
    )

    val playlists: List<Playlist> = listOf(
        Playlist("p1", "空间漫游精选", "适合在 PICO OS 6 沉浸聆听", listOf("t1", "t3", "t5", "t7"), twilightIndigo, 0),
        Playlist("p2", "深夜治愈电台", "温和低频与细腻人声", listOf("t1", "t4", "t6", "t8"), deepOcean, 3),
        Playlist("p3", "落日驾驶歌单", "沿海岸线一路向西", listOf("t2", "t5", "t8"), sunsetAmber, 1),
        Playlist("p4", "日系温柔时刻", "樱花色天空与透明和弦", listOf("t3", "t4", "t1"), mistySakura, 2),
    )

    val listeningModes: List<ListeningMode> = listOf(
        ListeningMode("m1", "深夜模式", "温柔 · 低频 · 助眠", deepOcean, listOf("t1", "t6", "t4")),
        ListeningMode("m2", "专注心流", "无干扰 · 环境音", midnightForest, listOf("t4", "t7", "t6")),
        ListeningMode("m3", "日系治愈", "透明 · 罗马音歌词", mistySakura, listOf("t3", "t1", "t8")),
        ListeningMode("m4", "城市霓虹", "电子 · 空间音频", neonViolet, listOf("t5", "t2", "t7")),
        ListeningMode("m5", "落日微风", "松弛 · 驾车 · 漫步", sunsetAmber, listOf("t2", "t8", "t1")),
    )

    val defaultPlugins: List<PluginItem> = listOf(
        PluginItem(
            id = "pl-local",
            name = "Coda Built-in Synth & Local",
            version = "1.0.0",
            author = "Coda Spatial",
            description = "内置音频合成与本地缓存解码器，无网络也可直接试听体验。",
            enabled = true,
            supportedProviders = listOf(MusicProvider.LOCAL),
        ),
        PluginItem(
            id = "pl-amll",
            name = "AMLL TTML 逐字歌词",
            version = "2.4.1",
            author = "amll-dev",
            description = "支持逐字卡拉 OK、翻译与日语罗马音对齐渲染。",
            enabled = true,
            supportedProviders = listOf(MusicProvider.NETEASE, MusicProvider.QQ, MusicProvider.QISHUI),
        ),
        PluginItem(
            id = "pl-multi",
            name = "聚合音源桥接协议",
            version = "0.9.3",
            author = "Community",
            description = "预留多平台插件接口（网易云 / QQ / 酷狗 / 汽水），可在设置中按需挂载。",
            enabled = false,
            supportedProviders = listOf(MusicProvider.NETEASE, MusicProvider.QQ, MusicProvider.KUGOU, MusicProvider.QISHUI),
        ),
    )

    val hotKeywords: List<String> = listOf(
        "深海电台",
        "空间音频",
        "Haruka",
        "Lo-Fi",
        "落日飞行",
        "Synthwave",
        "Ambient",
        "Hi-Res",
    )

    fun tracksByIds(ids: List<String>): List<Track> =
        ids.mapNotNull { id -> tracks.find { it.id == id } }
}
