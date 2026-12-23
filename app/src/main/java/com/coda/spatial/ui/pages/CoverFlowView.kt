package com.coda.spatial.ui.pages

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.coda.spatial.data.CodaCatalog
import com.coda.spatial.state.CodaStateHolder
import com.coda.spatial.theme.CodaPalette
import com.coda.spatial.ui.components.CodaCoverArt
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.Icon
import com.pico.spatial.ui.design.IconButton
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.icons.PicoIcons
import com.pico.spatial.ui.design.icons.outlined.ArrowDown
import com.pico.spatial.ui.design.icons.outlined.ArrowLeft
import com.pico.spatial.ui.design.icons.outlined.ArrowRight
import com.pico.spatial.ui.design.icons.outlined.PlayerPlay
import com.pico.spatial.ui.foundation.hover.spatialHoverEffect
import kotlin.math.abs

/**
 * Spatial 3D Cover Flow carousel inspired by Coda's signature Cover Flow mode,
 * tuned for PICO OS 6 SpatialUI perspective depth and effortless gaze/controller browsing.
 */
@Composable
fun CoverFlowView(
    state: CodaStateHolder,
    onClose: () -> Unit,
) {
    val albums = CodaCatalog.albums
    var centerIndex by remember {
        val currentTitle = state.playback.currentTrack?.album
        val start = albums.indexOfFirst { it.title == currentTitle }.coerceAtLeast(0)
        mutableIntStateOf(start)
    }

    val focusedAlbum = albums[centerIndex]
    val bgTop by animateColorAsState(focusedAlbum.palette.primary.copy(alpha = 0.85f), tween(600), label = "cfTop")
    val bgBottom by animateColorAsState(focusedAlbum.palette.secondary.copy(alpha = 0.96f), tween(600), label = "cfBot")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(bgTop, bgBottom, Color(0xFF090B10)))),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 36.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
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
                        contentDescription = "退出封面流",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                    Text("退出封面流", style = PicoTheme.typography.labelLarge, color = Color.White)
                }

                Text(
                    text = "COVER FLOW · 空间封面流",
                    style = PicoTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White.copy(alpha = 0.80f),
                )

                Text(
                    text = "${centerIndex + 1} / ${albums.size}",
                    style = PicoTheme.typography.labelLarge,
                    color = Color.White.copy(alpha = 0.72f),
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // 3D Perspective Cover Carousel
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp),
                contentAlignment = Alignment.Center,
            ) {
                albums.forEachIndexed { idx, album ->
                    val diff = idx - centerIndex
                    if (abs(diff) <= 3) {
                        val isCenter = diff == 0
                        val targetOffsetX = when {
                            diff == 0 -> 0f
                            diff > 0 -> 195f + (diff - 1) * 110f
                            else -> -195f + (diff + 1) * 110f
                        }
                        val targetRotY = when {
                            diff == 0 -> 0f
                            diff > 0 -> -42f
                            else -> 42f
                        }
                        val targetScale = (1f - abs(diff) * 0.16f).coerceAtLeast(0.55f)
                        val targetAlpha = (1f - abs(diff) * 0.24f).coerceAtLeast(0.28f)

                        val animOffsetX by animateFloatAsState(
                            targetOffsetX,
                            spring(stiffness = Spring.StiffnessLow),
                            label = "ox_$idx",
                        )
                        val animRotY by animateFloatAsState(
                            targetRotY,
                            spring(stiffness = Spring.StiffnessLow),
                            label = "ry_$idx",
                        )
                        val animScale by animateFloatAsState(
                            targetScale,
                            spring(stiffness = Spring.StiffnessLow),
                            label = "sc_$idx",
                        )

                        Column(
                            modifier = Modifier
                                .offset(x = animOffsetX.dp)
                                .zIndex(10f - abs(diff))
                                .graphicsLayer {
                                    rotationY = animRotY
                                    scaleX = animScale
                                    scaleY = animScale
                                    alpha = targetAlpha
                                    cameraDistance = 14f * density
                                }
                                .clickable {
                                    if (isCenter) {
                                        val tracks = CodaCatalog.tracksByIds(album.trackIds)
                                        if (tracks.isNotEmpty()) {
                                            state.playTrack(tracks.first(), state.tracks.toList(), openNowPlaying = true)
                                        }
                                    } else {
                                        centerIndex = idx
                                    }
                                },
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            CodaCoverArt(
                                palette = album.palette,
                                style = album.artStyle,
                                titleHint = album.title,
                                showVinylBadge = isCenter,
                                cornerRadius = 24.dp,
                                modifier = Modifier
                                    .size(260.dp)
                                    .shadow(
                                        elevation = if (isCenter) 28.dp else 10.dp,
                                        shape = RoundedCornerShape(24.dp),
                                        ambientColor = album.palette.glow,
                                    ),
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            // Soft floor reflection
                            Box(
                                modifier = Modifier
                                    .width(248.dp)
                                    .height(34.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                album.palette.primary.copy(alpha = if (isCenter) 0.34f else 0.14f),
                                                Color.Transparent,
                                            )
                                        )
                                    )
                            )
                        }
                    }
                }
            }

            // Focused Album Info & Navigation Controls
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = focusedAlbum.title,
                    style = PicoTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                )
                Text(
                    text = "${focusedAlbum.artist} · ${focusedAlbum.year} · ${focusedAlbum.genre}",
                    style = PicoTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.78f),
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f))
                        .spatialHoverEffect()
                        .clickable {
                            centerIndex = if (centerIndex > 0) centerIndex - 1 else albums.lastIndex
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = PicoIcons.Outlined.ArrowLeft,
                        contentDescription = "上一张",
                        tint = Color.White,
                    )
                }

                Button(
                    onClick = {
                        val tracks = CodaCatalog.tracksByIds(focusedAlbum.trackIds)
                        if (tracks.isNotEmpty()) {
                            state.playTrack(tracks.first(), state.tracks.toList(), openNowPlaying = true)
                        }
                    },
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 8.dp),
                    ) {
                        Icon(
                            imageVector = PicoIcons.Outlined.PlayerPlay,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Text("立即播放专辑")
                    }
                }

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f))
                        .spatialHoverEffect()
                        .clickable {
                            centerIndex = (centerIndex + 1) % albums.size
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = PicoIcons.Outlined.ArrowRight,
                        contentDescription = "下一张",
                        tint = Color.White,
                    )
                }
            }

            Spacer(modifier = Modifier.weight(0.5f))
        }
    }
}
