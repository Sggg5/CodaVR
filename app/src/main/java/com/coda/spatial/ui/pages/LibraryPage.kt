package com.coda.spatial.ui.pages

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.coda.spatial.data.CodaCatalog
import com.coda.spatial.model.LibrarySection
import com.coda.spatial.state.CodaStateHolder
import com.coda.spatial.theme.CodaDimens
import com.coda.spatial.theme.CodaPalette
import com.coda.spatial.ui.components.CodaCoverArt
import com.coda.spatial.ui.components.TrackRow
import com.pico.spatial.ui.design.Icon
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.SideNavigation
import com.pico.spatial.ui.design.SideNavigationItem
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.icons.PicoIcons
import com.pico.spatial.ui.design.icons.outlined.Clock
import com.pico.spatial.ui.design.icons.outlined.Download
import com.pico.spatial.ui.design.icons.outlined.List
import com.pico.spatial.ui.design.icons.outlined.PictureDouble
import com.pico.spatial.ui.design.icons.outlined.Stack
import com.pico.spatial.ui.design.icons.outlined.ThumbUp
import com.pico.spatial.ui.foundation.hover.spatialHoverEffect

@Composable
fun LibraryPage(state: CodaStateHolder) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 12.dp),
    ) {
        // Native PICO OS 6 SideNavigation
        SideNavigation(
            modifier = Modifier
                .fillMaxHeight()
                .width(248.dp)
                .padding(bottom = CodaDimens.MiniPlayerClearance),
            header = {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "音乐库",
                        style = PicoTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = CodaPalette.TextPrimary,
                    )
                    Text(
                        text = "资料库 · 报告 · 离线",
                        style = PicoTheme.typography.bodySmall,
                        color = CodaPalette.TextTertiary,
                    )
                }
            },
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LibrarySection.entries.forEach { section ->
                    val icon = when (section) {
                        LibrarySection.LIKED -> PicoIcons.Outlined.ThumbUp
                        LibrarySection.PLAYLISTS -> PicoIcons.Outlined.List
                        LibrarySection.RECENTS -> PicoIcons.Outlined.Clock
                        LibrarySection.REPORT -> PicoIcons.Outlined.Stack
                        LibrarySection.DOWNLOADS -> PicoIcons.Outlined.Download
                    }
                    SideNavigationItem(
                        selected = state.currentLibrarySection == section,
                        leading = {
                            Icon(imageVector = icon, contentDescription = null)
                        },
                        modifier = Modifier
                            .spatialHoverEffect()
                            .clickable { state.currentLibrarySection = section },
                    ) {
                        Text(text = section.label, maxLines = 1)
                    }
                }
            }
        }

        // Content area with smooth Crossfade
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
        ) {
            Crossfade(
                targetState = state.currentLibrarySection,
                label = "library_section",
            ) { section ->
                when (section) {
                    LibrarySection.LIKED -> TrackCollectionContent(
                        title = "我喜欢的音乐",
                        subtitle = "已收藏 ${state.likedIds.size} 首歌曲",
                        tracks = state.likedTracks(),
                        state = state,
                    )
                    LibrarySection.RECENTS -> TrackCollectionContent(
                        title = "最近播放",
                        subtitle = "记录最近聆听的旋律",
                        tracks = state.recentTracks(),
                        state = state,
                    )
                    LibrarySection.DOWNLOADS -> TrackCollectionContent(
                        title = "已下载 / 离线缓存",
                        subtitle = "无插件与离线状态下仍可畅听",
                        tracks = state.downloadedTracks(),
                        state = state,
                    )
                    LibrarySection.PLAYLISTS -> PlaylistsGridContent(state)
                    LibrarySection.REPORT -> ListeningReportContent(state)
                }
            }
        }
    }
}

@Composable
private fun TrackCollectionContent(
    title: String,
    subtitle: String,
    tracks: List<com.coda.spatial.model.Track>,
    state: CodaStateHolder,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = CodaDimens.PagePadding,
            top = 12.dp,
            bottom = CodaDimens.MiniPlayerClearance,
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Column(
                modifier = Modifier.padding(bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = title,
                    style = PicoTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                    color = CodaPalette.TextPrimary,
                )
                Text(
                    text = subtitle,
                    style = PicoTheme.typography.bodyMedium,
                    color = CodaPalette.TextSecondary,
                )
            }
        }

        if (tracks.isEmpty()) {
            item {
                Text(
                    text = "这里暂时还是空的，去推荐或探索页收藏喜欢的歌曲吧。",
                    style = PicoTheme.typography.bodyLarge,
                    color = CodaPalette.TextSecondary,
                    modifier = Modifier.padding(vertical = 32.dp),
                )
            }
        } else {
            items(tracks.size) { index ->
                val track = tracks[index]
                TrackRow(
                    track = track,
                    isActive = state.playback.currentTrack?.id == track.id,
                    isPlaying = state.playback.isPlaying,
                    isLiked = state.isLiked(track.id),
                    isDownloaded = state.isDownloaded(track.id),
                    indexLabel = "%02d".format(index + 1),
                    onPlayClick = { state.playTrack(track, tracks) },
                    onLikeClick = { state.toggleLike(track.id) },
                    onDownloadClick = { state.toggleDownload(track.id) },
                )
            }
        }
    }
}

@Composable
private fun PlaylistsGridContent(state: CodaStateHolder) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 20.dp, end = CodaDimens.PagePadding, top = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "我的歌单",
                    style = PicoTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                    color = CodaPalette.TextPrimary,
                )
                Text(
                    text = "点击歌单立即开始播放",
                    style = PicoTheme.typography.bodyMedium,
                    color = CodaPalette.TextSecondary,
                )
            }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(CodaPalette.SurfaceCardStrong)
                    .spatialHoverEffect()
                    .clickable { state.showCoverFlow = true }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = PicoIcons.Outlined.PictureDouble,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp),
                )
                Text("封面流浏览", style = PicoTheme.typography.labelLarge, color = Color.White)
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(bottom = CodaDimens.MiniPlayerClearance),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            items(CodaCatalog.playlists, key = { it.id }) { playlist ->
                val shape = RoundedCornerShape(20.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    playlist.palette.primary.copy(alpha = 0.72f),
                                    playlist.palette.secondary.copy(alpha = 0.85f),
                                )
                            )
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.16f), shape)
                        .spatialHoverEffect()
                        .clickable {
                            val tracks = CodaCatalog.tracksByIds(playlist.trackIds)
                            if (tracks.isNotEmpty()) state.playTrack(tracks.first(), tracks)
                        }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    CodaCoverArt(
                        palette = playlist.palette,
                        style = playlist.artStyle,
                        titleHint = playlist.title,
                        cornerRadius = 14.dp,
                        modifier = Modifier.size(84.dp),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = playlist.title,
                            style = PicoTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                        )
                        Text(
                            text = playlist.subtitle,
                            style = PicoTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.78f),
                        )
                        Text(
                            text = "${playlist.trackIds.size} 首曲目",
                            style = PicoTheme.typography.labelSmall,
                            color = playlist.palette.accent,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ListeningReportContent(state: CodaStateHolder) {
    val genreStats = listOf(
        Triple("Ambient / 空间氛围", 0.86f, Color(0xFF4CC9F0)),
        Triple("Indie Pop / 独立流行", 0.72f, Color(0xFFEC4949)),
        Triple("J-Pop / 日系治愈", 0.64f, Color(0xFFFF9EC4)),
        Triple("Synthwave / 电子律动", 0.48f, Color(0xFFC084FC)),
        Triple("Lo-Fi / 黑胶爵士", 0.36f, Color(0xFFF4A261)),
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = CodaDimens.PagePadding,
            top = 12.dp,
            bottom = CodaDimens.MiniPlayerClearance,
        ),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "听歌报告",
                    style = PicoTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                    color = CodaPalette.TextPrimary,
                )
                Text(
                    text = "本周空间聆听统计 · 风格偏好与常听曲目",
                    style = PicoTheme.typography.bodyMedium,
                    color = CodaPalette.TextSecondary,
                )
            }
        }

        // Stat cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                ReportStatCard("累计时长", "14.5 h", "本周 +22%", Modifier.weight(1f))
                ReportStatCard("喜欢歌曲", "${state.likedIds.size} 首", "跨 4 个平台", Modifier.weight(1f))
                ReportStatCard("离线缓存", "${state.downloadedIds.size} 首", "Hi-Res / 无损", Modifier.weight(1f))
            }
        }

        // Genre bar chart
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(CodaPalette.SurfaceCard)
                    .border(1.dp, CodaPalette.BorderSubtle, RoundedCornerShape(20.dp))
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = "常听流派分布",
                    style = PicoTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = CodaPalette.TextPrimary,
                )
                genreStats.forEach { (label, ratio, color) ->
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(label, style = PicoTheme.typography.bodyMedium, color = CodaPalette.TextPrimary)
                            Text(
                                "${(ratio * 100).toInt()}%",
                                style = PicoTheme.typography.labelLarge,
                                color = color,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color.White.copy(alpha = 0.12f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(ratio)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(color)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportStatCard(
    label: String,
    value: String,
    hint: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(CodaPalette.SurfaceCard)
            .border(1.dp, CodaPalette.BorderSubtle, RoundedCornerShape(20.dp))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(label, style = PicoTheme.typography.bodySmall, color = CodaPalette.TextSecondary)
        Text(
            value,
            style = PicoTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
            color = CodaPalette.TextPrimary,
        )
        Text(hint, style = PicoTheme.typography.labelSmall, color = CodaPalette.Accent)
    }
}
