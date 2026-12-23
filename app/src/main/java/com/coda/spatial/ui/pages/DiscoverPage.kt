package com.coda.spatial.ui.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import com.coda.spatial.state.CodaStateHolder
import com.coda.spatial.theme.CodaDimens
import com.coda.spatial.theme.CodaPalette
import com.coda.spatial.ui.components.AlbumShelfCard
import com.coda.spatial.ui.components.CodaCoverArt
import com.coda.spatial.ui.components.ListeningModeCard
import com.coda.spatial.ui.components.QualityBadge
import com.coda.spatial.ui.components.TrackRow
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.Icon
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.icons.PicoIcons
import com.pico.spatial.ui.design.icons.filled.Audio
import com.pico.spatial.ui.design.icons.outlined.PictureDouble
import com.pico.spatial.ui.design.icons.outlined.PlayerPlay
import com.pico.spatial.ui.foundation.hover.spatialHoverEffect

@Composable
fun DiscoverPage(state: CodaStateHolder) {
    val featured = state.playback.currentTrack ?: state.tracks.first()
    val dailyTracks = state.tracks.take(6)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = CodaDimens.PagePadding,
            end = CodaDimens.PagePadding,
            top = 24.dp,
            bottom = CodaDimens.MiniPlayerClearance,
        ),
        verticalArrangement = Arrangement.spacedBy(CodaDimens.SectionSpacing),
    ) {
        // Header row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "推荐",
                        style = PicoTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                        color = CodaPalette.TextPrimary,
                    )
                    Text(
                        text = "好的音乐，没有「围墙」 · PICO OS 6 空间版",
                        style = PicoTheme.typography.bodyMedium,
                        color = CodaPalette.TextSecondary,
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { state.showCoverFlow = true },
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = PicoIcons.Outlined.PictureDouble,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Text("空间封面流")
                        }
                    }
                }
            }
        }

        // Hero Flowing Mix card
        item {
            val shape = RoundedCornerShape(24.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(196.dp)
                    .clip(shape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                featured.palette.primary.copy(alpha = 0.92f),
                                featured.palette.secondary.copy(alpha = 0.95f),
                            )
                        )
                    )
                    .border(1.dp, featured.palette.accent.copy(alpha = 0.35f), shape)
                    .spatialHoverEffect()
                    .clickable { state.playTrack(featured, state.tracks.toList(), openNowPlaying = true) }
                    .padding(24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                CodaCoverArt(
                    palette = featured.palette,
                    style = featured.artStyle,
                    titleHint = featured.title,
                    showVinylBadge = true,
                    cornerRadius = 20.dp,
                    modifier = Modifier.size(148.dp),
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color.White.copy(alpha = 0.16f))
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = PicoIcons.Filled.Audio,
                                contentDescription = null,
                                tint = featured.palette.accent,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = "FLOWING MIX · AutoMix",
                                style = PicoTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White,
                            )
                        }
                        QualityBadge(featured.quality)
                    }

                    Text(
                        text = featured.title,
                        style = PicoTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                    )

                    Text(
                        text = "${featured.artist} · ${featured.album} · 每首歌都有自己的颜色",
                        style = PicoTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.80f),
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = { state.playTrack(featured, state.tracks.toList(), openNowPlaying = true) },
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = PicoIcons.Outlined.PlayerPlay,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text("沉浸播放")
                            }
                        }
                        Button(
                            onClick = { state.showNowPlaying = true },
                        ) {
                            Text("打开逐字歌词")
                        }
                    }
                }
            }
        }

        // Listening Modes shelf
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "听歌模式",
                    style = PicoTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = CodaPalette.TextPrimary,
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    items(CodaCatalog.listeningModes, key = { it.id }) { mode ->
                        ListeningModeCard(
                            mode = mode,
                            onClick = {
                                val modeTracks = CodaCatalog.tracksByIds(mode.trackIds)
                                if (modeTracks.isNotEmpty()) {
                                    state.playTrack(modeTracks.first(), modeTracks, openNowPlaying = false)
                                }
                            },
                        )
                    }
                }
            }
        }

        // Featured Albums horizontal shelf
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "精选专辑",
                        style = PicoTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = CodaPalette.TextPrimary,
                    )
                    Text(
                        text = "共 ${CodaCatalog.albums.size} 张",
                        style = PicoTheme.typography.bodySmall,
                        color = CodaPalette.TextTertiary,
                    )
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    items(CodaCatalog.albums, key = { it.id }) { album ->
                        AlbumShelfCard(
                            title = album.title,
                            subtitle = "${album.artist} · ${album.year}",
                            palette = album.palette,
                            artStyle = album.artStyle,
                            onClick = {
                                val albumTracks = CodaCatalog.tracksByIds(album.trackIds)
                                if (albumTracks.isNotEmpty()) {
                                    state.playTrack(albumTracks.first(), state.tracks.toList())
                                }
                            },
                        )
                    }
                }
            }
        }

        // Daily Picks list
        item {
            Text(
                text = "每日推荐",
                style = PicoTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                color = CodaPalette.TextPrimary,
            )
        }

        items(dailyTracks.size) { index ->
            val track = dailyTracks[index]
            TrackRow(
                track = track,
                isActive = state.playback.currentTrack?.id == track.id,
                isPlaying = state.playback.isPlaying,
                isLiked = state.isLiked(track.id),
                isDownloaded = state.isDownloaded(track.id),
                indexLabel = "%02d".format(index + 1),
                onPlayClick = { state.playTrack(track, state.tracks.toList()) },
                onLikeClick = { state.toggleLike(track.id) },
                onDownloadClick = { state.toggleDownload(track.id) },
            )
        }
    }
}
