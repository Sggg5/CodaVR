package com.coda.spatial.ui.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.coda.spatial.data.CodaCatalog
import com.coda.spatial.model.MusicProvider
import com.coda.spatial.state.CodaStateHolder
import com.coda.spatial.theme.CodaDimens
import com.coda.spatial.theme.CodaPalette
import com.coda.spatial.ui.components.AlbumShelfCard
import com.coda.spatial.ui.components.TrackRow
import com.pico.spatial.ui.design.ButtonChip
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.SearchField
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.ToggleableChip

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExplorePage(state: CodaStateHolder) {
    val results = state.filteredTracks()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = CodaDimens.PagePadding,
            end = CodaDimens.PagePadding,
            top = 24.dp,
            bottom = CodaDimens.MiniPlayerClearance,
        ),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "探索与聚合搜索",
                    style = PicoTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                    color = CodaPalette.TextPrimary,
                )
                Text(
                    text = "跨平台检索歌曲、歌手、专辑与音质标签",
                    style = PicoTheme.typography.bodyMedium,
                    color = CodaPalette.TextSecondary,
                )
            }
        }

        // Native PICO OS 6 SearchField
        item {
            SearchField(
                value = state.searchQuery,
                onValueChange = { state.searchQuery = it },
                onSearch = {},
                placeholder = {
                    Text(
                        text = "搜索歌名、歌手、流派或 Hi-Res / Spatial…",
                        style = PicoTheme.typography.bodyLarge,
                    )
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        // Provider filter chips
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "平台筛选",
                    style = PicoTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = CodaPalette.TextSecondary,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ToggleableChip(
                        label = { Text("全部平台") },
                        isToggleOn = state.selectedProviderFilter == null,
                        onClick = { state.selectedProviderFilter = null },
                    )
                    MusicProvider.entries.forEach { provider ->
                        ToggleableChip(
                            label = { Text(provider.label) },
                            isToggleOn = state.selectedProviderFilter == provider,
                            onClick = {
                                state.selectedProviderFilter =
                                    if (state.selectedProviderFilter == provider) null else provider
                            },
                        )
                    }
                }
            }
        }

        // Hot keywords
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "热门搜索",
                    style = PicoTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = CodaPalette.TextSecondary,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CodaCatalog.hotKeywords.forEach { keyword ->
                        ButtonChip(
                            label = { Text(keyword) },
                            onClick = {
                                state.searchQuery = if (state.searchQuery == keyword) "" else keyword
                            },
                        )
                    }
                }
            }
        }

        // Search Results
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (state.searchQuery.isBlank() && state.selectedProviderFilter == null) {
                        "全部曲目"
                    } else {
                        "搜索结果"
                    },
                    style = PicoTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = CodaPalette.TextPrimary,
                )
                Text(
                    text = "共 ${results.size} 首",
                    style = PicoTheme.typography.bodySmall,
                    color = CodaPalette.TextTertiary,
                )
            }
        }

        if (results.isEmpty()) {
            item {
                Text(
                    text = "没有找到匹配的歌曲，试试其他关键词或切换平台筛选。",
                    style = PicoTheme.typography.bodyLarge,
                    color = CodaPalette.TextSecondary,
                    modifier = Modifier.padding(vertical = 24.dp),
                )
            }
        } else {
            items(results.size) { index ->
                val track = results[index]
                TrackRow(
                    track = track,
                    isActive = state.playback.currentTrack?.id == track.id,
                    isPlaying = state.playback.isPlaying,
                    isLiked = state.isLiked(track.id),
                    isDownloaded = state.isDownloaded(track.id),
                    indexLabel = "%02d".format(index + 1),
                    onPlayClick = { state.playTrack(track, results) },
                    onLikeClick = { state.toggleLike(track.id) },
                    onDownloadClick = { state.toggleDownload(track.id) },
                )
            }
        }

        // Curated Playlists shelf
        item {
            Column(
                modifier = Modifier.padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "分类歌单",
                    style = PicoTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = CodaPalette.TextPrimary,
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    items(CodaCatalog.playlists, key = { it.id }) { playlist ->
                        AlbumShelfCard(
                            title = playlist.title,
                            subtitle = playlist.subtitle,
                            palette = playlist.palette,
                            artStyle = playlist.artStyle,
                            onClick = {
                                val tracks = CodaCatalog.tracksByIds(playlist.trackIds)
                                if (tracks.isNotEmpty()) {
                                    state.playTrack(tracks.first(), tracks)
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}
