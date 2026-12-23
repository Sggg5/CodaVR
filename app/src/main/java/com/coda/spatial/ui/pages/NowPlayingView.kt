package com.coda.spatial.ui.pages

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode as AnimRepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.coda.spatial.model.LyricLine
import com.coda.spatial.model.NowPlayingTab
import com.coda.spatial.model.RepeatMode
import com.coda.spatial.model.Track
import com.coda.spatial.state.CodaStateHolder
import com.coda.spatial.theme.CodaPalette
import com.coda.spatial.theme.formatDuration
import com.coda.spatial.ui.components.CodaCoverArt
import com.coda.spatial.ui.components.ProviderPill
import com.coda.spatial.ui.components.QualityBadge
import com.coda.spatial.ui.components.SoundWaveIndicator
import com.coda.spatial.ui.components.SpatialCoverStage
import com.pico.spatial.ui.design.Icon
import com.pico.spatial.ui.design.IconButton
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.SegmentControl
import com.pico.spatial.ui.design.SegmentItem
import com.pico.spatial.ui.design.Slider
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.icons.PicoIcons
import com.pico.spatial.ui.design.icons.filled.Audio
import com.pico.spatial.ui.design.icons.filled.VolumeLoud
import com.pico.spatial.ui.design.icons.outlined.ArrowDown
import com.pico.spatial.ui.design.icons.outlined.ArrowEllipse
import com.pico.spatial.ui.design.icons.outlined.PlayerNext
import com.pico.spatial.ui.design.icons.outlined.PlayerPause
import com.pico.spatial.ui.design.icons.outlined.PlayerPlay
import com.pico.spatial.ui.design.icons.outlined.PlayerPrevious
import com.pico.spatial.ui.design.icons.outlined.ThumbUp
import com.pico.spatial.ui.foundation.hover.spatialHoverEffect

/**
 * Coda's signature immersive Now Playing stage adapted for PICO OS 6 SpatialUI.
 * Features a fluid artwork-derived animated ambient backdrop, breathing album cover,
 * karaoke-style word-by-word synced lyrics (with translation & romaji), queue, and comments.
 */
@Composable
fun NowPlayingView(
    state: CodaStateHolder,
    onClose: () -> Unit,
) {
    val track = state.playback.currentTrack ?: return
    val playback = state.playback
    val isLiked = state.isLiked(track.id)

    val bgPrimary by animateColorAsState(track.palette.primary, tween(900), label = "bgPrimary")
    val bgSecondary by animateColorAsState(track.palette.secondary, tween(900), label = "bgSecondary")
    val bgGlow by animateColorAsState(track.palette.glow, tween(900), label = "bgGlow")
    val bgAccent by animateColorAsState(track.palette.accent, tween(900), label = "bgAccent")

    val fluidTransition = rememberInfiniteTransition(label = "fluid_bg")
    val driftX by fluidTransition.animateFloat(
        initialValue = 0.22f, targetValue = 0.78f,
        animationSpec = infiniteRepeatable(tween(14_000, easing = FastOutSlowInEasing), AnimRepeatMode.Reverse),
        label = "driftX",
    )
    val driftY by fluidTransition.animateFloat(
        initialValue = 0.20f, targetValue = 0.72f,
        animationSpec = infiniteRepeatable(tween(18_000, easing = FastOutSlowInEasing), AnimRepeatMode.Reverse),
        label = "driftY",
    )

    val coverScale by animateFloatAsState(
        targetValue = if (playback.isPlaying) 1.0f else 0.93f,
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "coverScale",
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // Fluid animated artwork-tinted ambient backdrop
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(bgPrimary, bgSecondary),
                    start = Offset.Zero,
                    end = Offset(size.width, size.height),
                )
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(bgGlow.copy(alpha = 0.52f), Color.Transparent),
                    center = Offset(size.width * driftX, size.height * driftY),
                    radius = size.maxDimension * 0.56f,
                ),
                radius = size.maxDimension * 0.56f,
                center = Offset(size.width * driftX, size.height * driftY),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(bgAccent.copy(alpha = 0.26f), Color.Transparent),
                    center = Offset(size.width * (1f - driftX), size.height * (0.9f - driftY * 0.6f)),
                    radius = size.maxDimension * 0.44f,
                ),
                radius = size.maxDimension * 0.44f,
                center = Offset(size.width * (1f - driftX), size.height * (0.9f - driftY * 0.6f)),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 36.dp, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White.copy(alpha = 0.14f))
                        .spatialHoverEffect()
                        .clickable(onClick = onClose)
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = PicoIcons.Outlined.ArrowDown,
                        contentDescription = "收起正在播放",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                    Text("返回", style = PicoTheme.typography.labelLarge, color = Color.White)
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ProviderPill(track.provider)
                    QualityBadge(playback.selectedQuality)
                    if (playback.autoMixEnabled) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color.White.copy(alpha = 0.14f))
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = PicoIcons.Filled.Audio,
                                contentDescription = null,
                                tint = track.palette.accent,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                "AutoMix",
                                style = PicoTheme.typography.labelSmall,
                                color = Color.White,
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(
                                if (playback.useSpatial3DCoverStage) CodaPalette.Accent.copy(alpha = 0.34f)
                                else Color.White.copy(alpha = 0.14f)
                            )
                            .spatialHoverEffect()
                            .clickable { state.toggleSpatial3DCoverStage() }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = if (playback.useSpatial3DCoverStage) "3D 舞台" else "2D 封面",
                            style = PicoTheme.typography.labelMedium,
                            color = Color.White,
                        )
                    }

                    IconButton(onClick = { state.toggleLike(track.id) }) {
                        Icon(
                            imageVector = PicoIcons.Outlined.ThumbUp,
                            contentDescription = "喜欢",
                            tint = if (isLiked) CodaPalette.Accent else Color.White.copy(alpha = 0.85f),
                        )
                    }
                }
            }

            // Main split stage: Cover & Controls (left) | Lyrics / Queue / Comments (right)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(44.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Left column: Spatial 3D Cover Stage or Classic 2D Cover + Controls
                Column(
                    modifier = Modifier
                        .weight(0.46f)
                        .fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    if (playback.useSpatial3DCoverStage) {
                        SpatialCoverStage(
                            track = track,
                            isPlaying = playback.isPlaying,
                            modifier = Modifier
                                .fillMaxWidth(0.92f)
                                .height(292.dp),
                        )
                    } else {
                        CodaCoverArt(
                            palette = track.palette,
                            style = track.artStyle,
                            titleHint = track.title,
                            showVinylBadge = true,
                            cornerRadius = 28.dp,
                            modifier = Modifier
                                .fillMaxWidth(0.76f)
                                .aspectRatio(1f)
                                .graphicsLayer {
                                    scaleX = coverScale
                                    scaleY = coverScale
                                }
                                .shadow(28.dp, RoundedCornerShape(28.dp), ambientColor = bgGlow),
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = playback.activeSourceLabel,
                        style = PicoTheme.typography.labelSmall,
                        color = track.palette.accent.copy(alpha = 0.90f),
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth(0.86f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = track.title,
                            style = PicoTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${track.artist} · ${track.album} (${track.year})",
                            style = PicoTheme.typography.bodyLarge,
                            color = Color.White.copy(alpha = 0.74f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Seek Slider
                    val durationFloat = playback.durationMs.coerceAtLeast(1L).toFloat()
                    val progressFraction = (playback.positionMs.toFloat() / durationFloat).coerceIn(0f, 1f)
                    Column(modifier = Modifier.fillMaxWidth(0.88f)) {
                        Slider(
                            value = progressFraction,
                            onValueChange = { fraction ->
                                state.seekTo((fraction * durationFloat).toLong())
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                formatDuration(playback.positionMs),
                                style = PicoTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.72f),
                            )
                            Text(
                                formatDuration(playback.durationMs),
                                style = PicoTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.72f),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Transport controls
                    Row(
                        modifier = Modifier.fillMaxWidth(0.86f),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    if (playback.shuffleEnabled) CodaPalette.Accent.copy(alpha = 0.35f)
                                    else Color.Transparent
                                )
                                .spatialHoverEffect()
                                .clickable { state.toggleShuffle() }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = "随机",
                                style = PicoTheme.typography.labelMedium,
                                color = if (playback.shuffleEnabled) Color.White else Color.White.copy(alpha = 0.65f),
                            )
                        }

                        IconButton(onClick = { state.playPrevious() }) {
                            Icon(
                                imageVector = PicoIcons.Outlined.PlayerPrevious,
                                contentDescription = "上一首",
                                tint = Color.White,
                                modifier = Modifier.size(30.dp),
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .spatialHoverEffect()
                                .clickable { state.togglePlayPause() },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (playback.isPlaying) {
                                    PicoIcons.Outlined.PlayerPause
                                } else {
                                    PicoIcons.Outlined.PlayerPlay
                                },
                                contentDescription = if (playback.isPlaying) "暂停" else "播放",
                                tint = track.palette.secondary,
                                modifier = Modifier.size(32.dp),
                            )
                        }

                        IconButton(onClick = { state.playNext() }) {
                            Icon(
                                imageVector = PicoIcons.Outlined.PlayerNext,
                                contentDescription = "下一首",
                                tint = Color.White,
                                modifier = Modifier.size(30.dp),
                            )
                        }

                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(
                                    if (playback.repeatMode != RepeatMode.OFF) Color.White.copy(alpha = 0.16f)
                                    else Color.Transparent
                                )
                                .spatialHoverEffect()
                                .clickable { state.cycleRepeatMode() }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Icon(
                                imageVector = PicoIcons.Outlined.ArrowEllipse,
                                contentDescription = null,
                                tint = if (playback.repeatMode != RepeatMode.OFF) Color.White else Color.White.copy(alpha = 0.65f),
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = when (playback.repeatMode) {
                                    RepeatMode.OFF -> "顺序"
                                    RepeatMode.ALL -> "循环"
                                    RepeatMode.ONE -> "单曲"
                                },
                                style = PicoTheme.typography.labelMedium,
                                color = if (playback.repeatMode != RepeatMode.OFF) Color.White else Color.White.copy(alpha = 0.65f),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Volume Slider
                    Row(
                        modifier = Modifier.fillMaxWidth(0.76f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = PicoIcons.Filled.VolumeLoud,
                            contentDescription = "音量",
                            tint = Color.White.copy(alpha = 0.72f),
                            modifier = Modifier.size(18.dp),
                        )
                        Slider(
                            value = playback.volume,
                            onValueChange = { state.setVolume(it) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                // Right column: SegmentControl + Lyrics / Queue / Comments
                Column(
                    modifier = Modifier
                        .weight(0.54f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    SegmentControl(modifier = Modifier.fillMaxWidth()) {
                        NowPlayingTab.entries.forEach { tab ->
                            SegmentItem(
                                selected = state.nowPlayingTab == tab,
                                onClick = { state.nowPlayingTab = tab },
                                title = { Text(tab.label) },
                            )
                        }
                    }

                    Crossfade(
                        targetState = state.nowPlayingTab,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        label = "now_playing_panel",
                    ) { tab ->
                        when (tab) {
                            NowPlayingTab.LYRICS -> SyncedLyricsPanel(
                                track = track,
                                positionMs = playback.positionMs,
                                wordByWord = playback.showWordByWordLyrics,
                                showTranslation = playback.showTranslation,
                                showRomaji = playback.showRomaji,
                                onSeek = { state.seekTo(it) },
                            )
                            NowPlayingTab.QUEUE -> QueuePanel(state)
                            NowPlayingTab.COMMENTS -> CommentsPanel(track, state)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SyncedLyricsPanel(
    track: Track,
    positionMs: Long,
    wordByWord: Boolean,
    showTranslation: Boolean,
    showRomaji: Boolean,
    onSeek: (Long) -> Unit,
) {
    val lines = track.lyrics
    val activeIndex = lines.indexOfFirst { positionMs in it.startMs..it.endMs }
        .let { if (it >= 0) it else lines.indexOfLast { line -> positionMs >= line.startMs }.coerceAtLeast(0) }

    val listState = rememberLazyListState()
    LaunchedEffect(activeIndex) {
        if (lines.isNotEmpty() && activeIndex >= 0) {
            listState.animateScrollToItem((activeIndex - 1).coerceAtLeast(0))
        }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        itemsIndexed(lines) { index, line ->
            val isCurrent = index == activeIndex
            LyricLineItem(
                line = line,
                isCurrent = isCurrent,
                isPast = index < activeIndex,
                positionMs = positionMs,
                accentColor = track.palette.accent,
                wordByWord = wordByWord,
                showTranslation = showTranslation,
                showRomaji = showRomaji,
                onClick = { onSeek(line.startMs) },
            )
        }
    }
}

@Composable
private fun LyricLineItem(
    line: LyricLine,
    isCurrent: Boolean,
    isPast: Boolean,
    positionMs: Long,
    accentColor: Color,
    wordByWord: Boolean,
    showTranslation: Boolean,
    showRomaji: Boolean,
    onClick: () -> Unit,
) {
    val scale by animateFloatAsState(if (isCurrent) 1.0f else 0.94f, tween(280), label = "lyricScale")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = when {
                    isCurrent -> 1f
                    isPast -> 0.44f
                    else -> 0.58f
                }
            }
            .clip(RoundedCornerShape(14.dp))
            .spatialHoverEffect()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (showRomaji && !line.romaji.isNullOrBlank()) {
            Text(
                text = line.romaji,
                style = PicoTheme.typography.bodySmall.copy(letterSpacing = 0.3.sp),
                color = if (isCurrent) accentColor.copy(alpha = 0.95f) else Color.White.copy(alpha = 0.65f),
            )
        }

        if (isCurrent && wordByWord && line.words.isNotEmpty()) {
            val annotated = buildAnnotatedString {
                line.words.forEach { word ->
                    val lit = positionMs >= word.startMs
                    withStyle(
                        SpanStyle(
                            color = if (lit) Color.White else Color.White.copy(alpha = 0.45f),
                            fontWeight = FontWeight.Bold,
                        )
                    ) {
                        append(word.text)
                    }
                }
            }
            Text(
                text = annotated,
                style = PicoTheme.typography.headlineMedium.copy(
                    fontSize = 27.sp,
                    lineHeight = 36.sp,
                ),
            )
        } else {
            Text(
                text = line.text,
                style = PicoTheme.typography.headlineMedium.copy(
                    fontSize = if (isCurrent) 27.sp else 22.sp,
                    lineHeight = 34.sp,
                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                ),
                color = Color.White,
            )
        }

        if (showTranslation && !line.translation.isNullOrBlank()) {
            Text(
                text = line.translation,
                style = PicoTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = if (isCurrent) 0.82f else 0.56f),
            )
        }
    }
}

@Composable
private fun QueuePanel(state: CodaStateHolder) {
    val queue = state.playback.queue
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        itemsIndexed(queue, key = { _, t -> t.id }) { index, track ->
            val isActive = state.playback.currentTrack?.id == track.id
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isActive) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.05f))
                    .spatialHoverEffect()
                    .clickable { state.playTrack(track, queue) }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(modifier = Modifier.width(24.dp), contentAlignment = Alignment.Center) {
                    if (isActive && state.playback.isPlaying) {
                        SoundWaveIndicator(color = track.palette.accent)
                    } else {
                        Text(
                            "%02d".format(index + 1),
                            style = PicoTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.6f),
                        )
                    }
                }
                CodaCoverArt(
                    palette = track.palette,
                    style = track.artStyle,
                    cornerRadius = 10.dp,
                    modifier = Modifier.size(44.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        track.title,
                        style = PicoTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = if (isActive) Color.White else Color.White.copy(alpha = 0.9f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        track.artist,
                        style = PicoTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.65f),
                        maxLines = 1,
                    )
                }
                Text(
                    formatDuration(track.durationMs),
                    style = PicoTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.55f),
                )
            }
        }
    }
}

@Composable
private fun CommentsPanel(track: Track, state: CodaStateHolder) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (track.comments.isEmpty()) {
            item {
                Text(
                    "暂无评论，戴上头显安静享受这首歌吧。",
                    style = PicoTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.68f),
                    modifier = Modifier.padding(16.dp),
                )
            }
        } else {
            items(track.comments, key = { it.id }) { comment ->
                val isLiked = state.likedCommentIds.contains(comment.id)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                        .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                comment.author,
                                style = PicoTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                            )
                            ProviderPill(comment.provider)
                        }
                        Text(
                            comment.timeLabel,
                            style = PicoTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.55f),
                        )
                    }
                    Text(
                        comment.content,
                        style = PicoTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.90f),
                    )
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .spatialHoverEffect()
                            .clickable { state.toggleCommentLike(comment.id) }
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = PicoIcons.Outlined.ThumbUp,
                            contentDescription = "点赞",
                            tint = if (isLiked) CodaPalette.Accent else Color.White.copy(alpha = 0.65f),
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            "${comment.likes + if (isLiked) 1 else 0}",
                            style = PicoTheme.typography.labelSmall,
                            color = if (isLiked) CodaPalette.Accent else Color.White.copy(alpha = 0.72f),
                        )
                    }
                }
            }
        }
    }
}
