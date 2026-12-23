package com.coda.spatial.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode as AnimRepeatMode
import androidx.compose.animation.core.animateFloat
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.coda.spatial.model.ArtworkPaletteColors
import com.coda.spatial.model.AudioQuality
import com.coda.spatial.model.ListeningMode
import com.coda.spatial.model.MusicProvider
import com.coda.spatial.model.Track
import com.coda.spatial.theme.CodaDimens
import com.coda.spatial.theme.CodaPalette
import com.coda.spatial.theme.formatDuration
import com.pico.spatial.ui.design.Icon
import com.pico.spatial.ui.design.IconButton
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.icons.PicoIcons
import com.pico.spatial.ui.design.icons.filled.Audio
import com.pico.spatial.ui.design.icons.filled.Download
import com.pico.spatial.ui.design.icons.outlined.Download
import com.pico.spatial.ui.design.icons.outlined.List
import com.pico.spatial.ui.design.icons.outlined.PlayerNext
import com.pico.spatial.ui.design.icons.outlined.PlayerPause
import com.pico.spatial.ui.design.icons.outlined.PlayerPlay
import com.pico.spatial.ui.design.icons.outlined.PlayerPrevious
import com.pico.spatial.ui.design.icons.outlined.ThumbUp
import com.pico.spatial.ui.foundation.hover.spatialHoverEffect

/**
 * Crisp procedural album artwork renderer inspired by Coda's palette-driven visual language.
 * Renders rich layered gradients, subtle geometric motifs, and glass specular edges
 * so every cover looks gallery-grade at any spatial scale without external image fetches.
 */
@Composable
fun CodaCoverArt(
    palette: ArtworkPaletteColors,
    style: Int,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = CodaDimens.CoverRadius,
    titleHint: String = "",
    showVinylBadge: Boolean = false,
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(palette.primary, palette.secondary),
                    start = Offset.Zero,
                    end = Offset(600f, 600f),
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.16f), shape)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            when (style % 6) {
                0 -> {
                    // Deep ocean concentric rings + glowing orb
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(palette.accent.copy(alpha = 0.65f), Color.Transparent),
                            center = Offset(w * 0.72f, h * 0.28f),
                            radius = w * 0.62f,
                        ),
                        radius = w * 0.62f,
                        center = Offset(w * 0.72f, h * 0.28f),
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.14f),
                        radius = w * 0.34f,
                        center = Offset(w * 0.34f, h * 0.68f),
                        style = Stroke(width = w * 0.025f),
                    )
                    drawCircle(
                        color = palette.accent.copy(alpha = 0.22f),
                        radius = w * 0.19f,
                        center = Offset(w * 0.34f, h * 0.68f),
                    )
                }
                1 -> {
                    // Sunset horizon spheres
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(palette.accent.copy(alpha = 0.85f), palette.glow.copy(alpha = 0.15f)),
                            center = Offset(w * 0.5f, h * 0.58f),
                            radius = w * 0.36f,
                        ),
                        radius = w * 0.36f,
                        center = Offset(w * 0.5f, h * 0.58f),
                    )
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.Transparent, palette.secondary.copy(alpha = 0.82f)),
                            startY = h * 0.56f,
                            endY = h,
                        )
                    )
                }
                2 -> {
                    // Sakura soft diagonal light beams
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(palette.accent.copy(alpha = 0.60f), Color.Transparent),
                            center = Offset(w * 0.25f, h * 0.22f),
                            radius = w * 0.55f,
                        ),
                        radius = w * 0.55f,
                        center = Offset(w * 0.25f, h * 0.22f),
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(palette.glow.copy(alpha = 0.65f), Color.Transparent),
                            center = Offset(w * 0.8f, h * 0.78f),
                            radius = w * 0.58f,
                        ),
                        radius = w * 0.58f,
                        center = Offset(w * 0.8f, h * 0.78f),
                    )
                    drawLine(
                        color = Color.White.copy(alpha = 0.22f),
                        start = Offset(w * 0.1f, h * 0.88f),
                        end = Offset(w * 0.88f, h * 0.14f),
                        strokeWidth = w * 0.018f,
                    )
                }
                3 -> {
                    // Forest layered arches
                    for (i in 0..3) {
                        val r = w * (0.62f - i * 0.13f)
                        drawCircle(
                            color = palette.accent.copy(alpha = 0.09f + i * 0.06f),
                            radius = r,
                            center = Offset(w * 0.5f, h * 0.92f),
                        )
                    }
                    drawCircle(
                        color = Color.White.copy(alpha = 0.45f),
                        radius = w * 0.08f,
                        center = Offset(w * 0.76f, h * 0.26f),
                    )
                }
                4 -> {
                    // Synthwave neon grid glow
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(palette.accent.copy(alpha = 0.72f), Color.Transparent),
                            center = Offset(w * 0.5f, h * 0.36f),
                            radius = w * 0.52f,
                        ),
                        radius = w * 0.52f,
                        center = Offset(w * 0.5f, h * 0.36f),
                    )
                    val lines = 5
                    for (i in 1..lines) {
                        val y = h * 0.52f + (h * 0.48f) * (i.toFloat() / lines)
                        drawLine(
                            color = palette.accent.copy(alpha = 0.35f),
                            start = Offset(0f, y),
                            end = Offset(w, y),
                            strokeWidth = w * 0.012f,
                        )
                    }
                }
                else -> {
                    // Noir vinyl disc geometry
                    drawCircle(
                        color = Color.White.copy(alpha = 0.08f),
                        radius = w * 0.42f,
                        center = Offset(w * 0.5f, h * 0.5f),
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.14f),
                        radius = w * 0.28f,
                        center = Offset(w * 0.5f, h * 0.5f),
                        style = Stroke(width = w * 0.018f),
                    )
                    drawCircle(
                        color = palette.accent.copy(alpha = 0.72f),
                        radius = w * 0.10f,
                        center = Offset(w * 0.5f, h * 0.5f),
                    )
                }
            }

            // Subtle glass top sheen
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color.White.copy(alpha = 0.16f), Color.Transparent),
                    start = Offset.Zero,
                    end = Offset(w * 0.65f, h * 0.55f),
                )
            )
        }

        if (titleHint.isNotEmpty()) {
            Text(
                text = titleHint.take(1),
                color = Color.White.copy(alpha = 0.88f),
                style = PicoTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                ),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp),
            )
        }

        if (showVinylBadge) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.42f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = PicoIcons.Filled.Audio,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}

@Composable
fun QualityBadge(quality: AudioQuality, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color.White.copy(alpha = 0.14f))
            .border(0.8.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
    ) {
        Text(
            text = quality.shortLabel,
            style = PicoTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = CodaPalette.TextPrimary,
        )
    }
}

@Composable
fun ProviderPill(provider: MusicProvider, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(provider.badgeColor.copy(alpha = 0.18f))
            .padding(horizontal = 8.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(provider.badgeColor)
        )
        Text(
            text = provider.label,
            style = PicoTheme.typography.labelSmall,
            color = CodaPalette.TextPrimary.copy(alpha = 0.92f),
        )
    }
}

@Composable
fun SoundWaveIndicator(color: Color = CodaPalette.Accent, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "wave")
    val p1 by transition.animateFloat(
        initialValue = 0.25f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(520, easing = LinearEasing), AnimRepeatMode.Reverse),
        label = "b1",
    )
    val p2 by transition.animateFloat(
        initialValue = 0.9f, targetValue = 0.2f,
        animationSpec = infiniteRepeatable(tween(640, easing = LinearEasing), AnimRepeatMode.Reverse),
        label = "b2",
    )
    val p3 by transition.animateFloat(
        initialValue = 0.35f, targetValue = 0.95f,
        animationSpec = infiniteRepeatable(tween(460, easing = LinearEasing), AnimRepeatMode.Reverse),
        label = "b3",
    )

    Row(
        modifier = modifier.height(16.dp),
        horizontalArrangement = Arrangement.spacedBy(2.5.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        listOf(p1, p2, p3).forEach { fraction ->
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .fillMaxHeight(fraction)
                    .clip(RoundedCornerShape(2.dp))
                    .background(color)
            )
        }
    }
}

@Composable
fun TrackRow(
    track: Track,
    isActive: Boolean,
    isPlaying: Boolean,
    isLiked: Boolean,
    isDownloaded: Boolean,
    onPlayClick: () -> Unit,
    onLikeClick: () -> Unit,
    onDownloadClick: () -> Unit,
    modifier: Modifier = Modifier,
    indexLabel: String? = null,
) {
    val bgColor = if (isActive) CodaPalette.Accent.copy(alpha = 0.16f) else Color.Transparent
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .spatialHoverEffect()
            .clickable(onClick = onPlayClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (indexLabel != null) {
            Box(modifier = Modifier.width(24.dp), contentAlignment = Alignment.Center) {
                if (isActive && isPlaying) {
                    SoundWaveIndicator(color = CodaPalette.Accent)
                } else {
                    Text(
                        text = indexLabel,
                        style = PicoTheme.typography.bodyMedium,
                        color = if (isActive) CodaPalette.Accent else CodaPalette.TextTertiary,
                    )
                }
            }
        }

        CodaCoverArt(
            palette = track.palette,
            style = track.artStyle,
            cornerRadius = 10.dp,
            modifier = Modifier.size(48.dp),
        )

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = track.title,
                    style = PicoTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = if (isActive) CodaPalette.Accent else CodaPalette.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                QualityBadge(track.quality)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "${track.artist} · ${track.album}",
                    style = PicoTheme.typography.bodySmall,
                    color = CodaPalette.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                ProviderPill(track.provider)
            }
        }

        IconButton(onClick = onLikeClick) {
            Icon(
                imageVector = PicoIcons.Outlined.ThumbUp,
                contentDescription = if (isLiked) "取消喜欢" else "喜欢",
                tint = if (isLiked) CodaPalette.Accent else CodaPalette.TextTertiary,
            )
        }

        IconButton(onClick = onDownloadClick) {
            Icon(
                imageVector = if (isDownloaded) PicoIcons.Filled.Download else PicoIcons.Outlined.Download,
                contentDescription = if (isDownloaded) "已下载" else "下载",
                tint = if (isDownloaded) Color(0xFF4ADE80) else CodaPalette.TextTertiary,
            )
        }

        Text(
            text = formatDuration(track.durationMs),
            style = PicoTheme.typography.bodySmall,
            color = CodaPalette.TextTertiary,
            modifier = Modifier.width(42.dp),
        )
    }
}

@Composable
fun ListeningModeCard(
    mode: ListeningMode,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = modifier
            .width(204.dp)
            .height(92.dp)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(mode.palette.primary, mode.palette.secondary),
                )
            )
            .border(1.dp, mode.palette.accent.copy(alpha = 0.28f), shape)
            .spatialHoverEffect()
            .clickable(onClick = onClick)
            .padding(16.dp),
    ) {
        Column(
            modifier = Modifier.align(Alignment.CenterStart),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = mode.title,
                style = PicoTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                maxLines = 1,
            )
            Text(
                text = mode.subtitle,
                style = PicoTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.78f),
                maxLines = 1,
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(30.dp)
                .clip(CircleShape)
                .background(mode.palette.accent.copy(alpha = 0.28f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = PicoIcons.Outlined.PlayerPlay,
                contentDescription = "播放${mode.title}",
                tint = Color.White,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
fun AlbumShelfCard(
    title: String,
    subtitle: String,
    palette: ArtworkPaletteColors,
    artStyle: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .width(168.dp)
            .clip(RoundedCornerShape(18.dp))
            .spatialHoverEffect()
            .clickable(onClick = onClick)
            .padding(6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        CodaCoverArt(
            palette = palette,
            style = artStyle,
            titleHint = title,
            showVinylBadge = true,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),
        )
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = PicoTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = CodaPalette.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = PicoTheme.typography.bodySmall,
                color = CodaPalette.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Coda's signature floating mini player bar inside the PICO OS 6 main window.
 * Keeps playback one tap away and smoothly expands into the immersive Now Playing stage.
 */
@Composable
fun FloatingMiniPlayer(
    track: Track,
    isPlaying: Boolean,
    positionMs: Long,
    durationMs: Long,
    isLiked: Boolean,
    onExpand: () -> Unit,
    onPlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToggleLike: () -> Unit,
    onOpenQueue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val progress = if (durationMs > 0L) (positionMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f
    val shape = RoundedCornerShape(24.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(CodaDimens.MiniPlayerHeight)
            .shadow(16.dp, shape, ambientColor = track.palette.glow.copy(alpha = 0.35f))
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        track.palette.primary.copy(alpha = 0.72f),
                        Color(0xD9151822),
                        Color(0xD9151822),
                    )
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.18f), shape)
            .spatialHoverEffect()
            .clickable(onClick = onExpand),
    ) {
        // Subtle top progress accent line
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.5.dp)
                .align(Alignment.TopStart)
                .background(Color.White.copy(alpha = 0.12f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .fillMaxHeight()
                    .background(
                        Brush.horizontalGradient(listOf(track.palette.accent, CodaPalette.Accent))
                    )
            )
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            CodaCoverArt(
                palette = track.palette,
                style = track.artStyle,
                cornerRadius = 12.dp,
                modifier = Modifier.size(48.dp),
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = track.title,
                        style = PicoTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    QualityBadge(track.quality)
                }
                Text(
                    text = "${track.artist}  ·  ${formatDuration(positionMs)} / ${formatDuration(durationMs)}",
                    style = PicoTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.72f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            IconButton(onClick = onToggleLike) {
                Icon(
                    imageVector = PicoIcons.Outlined.ThumbUp,
                    contentDescription = "喜欢",
                    tint = if (isLiked) CodaPalette.Accent else Color.White.copy(alpha = 0.75f),
                )
            }

            IconButton(onClick = onPrevious) {
                Icon(
                    imageVector = PicoIcons.Outlined.PlayerPrevious,
                    contentDescription = "上一首",
                    tint = Color.White,
                )
            }

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(CodaPalette.Accent)
                    .spatialHoverEffect()
                    .clickable(onClick = onPlayPause),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isPlaying) PicoIcons.Outlined.PlayerPause else PicoIcons.Outlined.PlayerPlay,
                    contentDescription = if (isPlaying) "暂停" else "播放",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp),
                )
            }

            IconButton(onClick = onNext) {
                Icon(
                    imageVector = PicoIcons.Outlined.PlayerNext,
                    contentDescription = "下一首",
                    tint = Color.White,
                )
            }

            Spacer(modifier = Modifier.width(2.dp))

            IconButton(onClick = onOpenQueue) {
                Icon(
                    imageVector = PicoIcons.Outlined.List,
                    contentDescription = "待播清单",
                    tint = Color.White.copy(alpha = 0.85f),
                )
            }
        }
    }
}
