package com.coda.spatial.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import com.coda.spatial.model.ArtworkPaletteColors
import com.coda.spatial.model.Track
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.ModelComponent
import com.pico.spatial.core.ecs.TransformComponent
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.ecs.resource.TextureResource
import com.pico.spatial.core.ecs.resource.UnlitMaterial
import com.pico.spatial.core.math.Color4
import com.pico.spatial.core.math.EulerAngles
import com.pico.spatial.core.math.Vector3
import com.pico.spatial.ui.foundation.content.SpatialView
import kotlin.math.sin

/**
 * True PICO Spatial SDK 6.3 3D Cover Stage inside a SpatialView.
 * Renders:
 * - A floating 3D rounded album slab textured with the track's live procedural artwork Bitmap
 * - A spinning 3D vinyl record disc peeking out behind the sleeve while playing
 * - Gentle breathing elevation & yaw oscillation for authentic PICO OS 6 spatial depth
 */
@Composable
fun SpatialCoverStage(
    track: Track,
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "spatial_3d_stage")
    val spinDeg by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "vinyl_spin",
    )
    val swayPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2.0).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "stage_sway",
    )

    var coverEntity by remember { mutableStateOf<Entity?>(null) }
    var vinylEntity by remember { mutableStateOf<Entity?>(null) }
    var labelEntity by remember { mutableStateOf<Entity?>(null) }
    var activeTrackId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(track.id) {
        activeTrackId = track.id
    }

    Box(modifier = modifier) {
        SpatialView(
            modifier = Modifier.fillMaxSize(),
            initial = { content, _ ->
                val root = Entity()
                val coverMesh = MeshResource.createBox(
                    size = Vector3(0.24f, 0.24f, 0.016f),
                    cornerRadius = 0.018f,
                )
                val coverMat = UnlitMaterial.create()
                val bitmap = renderCoverBitmap(track.palette, track.artStyle, track.title)
                coverMat.setBaseColorTexture(TextureResource.create(bitmap))

                val cEntity = Entity()
                cEntity.components.set(ModelComponent(coverMesh, coverMat))
                cEntity.components.set(TransformComponent())
                cEntity.components[TransformComponent::class.java]?.setPosition(Vector3(-0.03f, 0f, 0f))

                // 3D Vinyl disc peeking from the right side
                val discMesh = MeshResource.createCylinder(height = 0.006f, radius = 0.112f)
                val discMat = UnlitMaterial.create()
                discMat.setBaseColor(Color4(0.08f, 0.09f, 0.12f, 1.0f))

                val vEntity = Entity()
                vEntity.components.set(ModelComponent(discMesh, discMat))
                vEntity.components.set(TransformComponent())
                vEntity.components[TransformComponent::class.java]?.apply {
                    setPosition(Vector3(0.068f, 0f, -0.014f))
                    setEulerAngles(EulerAngles(90f, 0f, 0f))
                }

                // Vinyl center colored label
                val centerMesh = MeshResource.createCylinder(height = 0.008f, radius = 0.038f)
                val centerMat = UnlitMaterial.create()
                centerMat.setBaseColor(
                    Color4(
                        track.palette.accent.red,
                        track.palette.accent.green,
                        track.palette.accent.blue,
                        1.0f,
                    )
                )
                val lEntity = Entity()
                lEntity.components.set(ModelComponent(centerMesh, centerMat))
                lEntity.components.set(TransformComponent())
                lEntity.components[TransformComponent::class.java]?.apply {
                    setPosition(Vector3(0.068f, 0f, -0.013f))
                    setEulerAngles(EulerAngles(90f, 0f, 0f))
                }

                root.addChild(cEntity)
                root.addChild(vEntity)
                root.addChild(lEntity)
                content.addEntity(root)

                coverEntity = cEntity
                vinylEntity = vEntity
                labelEntity = lEntity
                activeTrackId = track.id
            },
            update = { _, _ ->
                val bobY = if (isPlaying) sin(swayPhase) * 0.009f else 0f
                val yaw = sin(swayPhase) * if (isPlaying) 14f else 6f
                val discSlideX = if (isPlaying) 0.086f else 0.038f

                coverEntity?.let { entity ->
                    entity.components[TransformComponent::class.java]?.apply {
                        setPosition(Vector3(-0.025f, bobY, 0.01f))
                        setEulerAngles(EulerAngles(4f, yaw, 0f))
                    }
                    if (activeTrackId == track.id) {
                        val model = entity.components[ModelComponent::class.java]
                        val mat = model?.materials?.firstOrNull() as? UnlitMaterial
                        if (mat != null) {
                            val bmp = renderCoverBitmap(track.palette, track.artStyle, track.title)
                            mat.setBaseColorTexture(TextureResource.create(bmp))
                        }
                    }
                }

                vinylEntity?.components?.get(TransformComponent::class.java)?.apply {
                    setPosition(Vector3(discSlideX, bobY, -0.014f))
                    setEulerAngles(EulerAngles(90f, yaw, if (isPlaying) spinDeg else 0f))
                }

                labelEntity?.let { entity ->
                    entity.components[TransformComponent::class.java]?.apply {
                        setPosition(Vector3(discSlideX, bobY, -0.013f))
                        setEulerAngles(EulerAngles(90f, yaw, if (isPlaying) spinDeg else 0f))
                    }
                    val model = entity.components[ModelComponent::class.java]
                    val mat = model?.materials?.firstOrNull() as? UnlitMaterial
                    mat?.setBaseColor(
                        Color4(
                            track.palette.accent.red,
                            track.palette.accent.green,
                            track.palette.accent.blue,
                            1.0f,
                        )
                    )
                }
            },
        )
    }
}

private fun renderCoverBitmap(
    palette: ArtworkPaletteColors,
    style: Int,
    titleHint: String,
): Bitmap {
    val size = 512
    val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bmp)

    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = LinearGradient(
            0f, 0f, size.toFloat(), size.toFloat(),
            palette.primary.toArgb(),
            palette.secondary.toArgb(),
            Shader.TileMode.CLAMP,
        )
    }
    canvas.drawRect(0f, 0f, size.toFloat(), size.toFloat(), bgPaint)

    val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        val cx = if (style % 2 == 0) size * 0.72f else size * 0.5f
        val cy = if (style % 2 == 0) size * 0.28f else size * 0.56f
        shader = RadialGradient(
            cx, cy, size * 0.55f,
            palette.accent.copy(alpha = 0.72f).toArgb(),
            0x00000000,
            Shader.TileMode.CLAMP,
        )
    }
    canvas.drawCircle(
        if (style % 2 == 0) size * 0.72f else size * 0.5f,
        if (style % 2 == 0) size * 0.28f else size * 0.56f,
        size * 0.55f,
        glowPaint,
    )

    val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.style = Paint.Style.STROKE
        strokeWidth = 10f
        color = 0x38FFFFFF
    }
    canvas.drawCircle(size * 0.5f, size * 0.5f, size * 0.28f, ringPaint)

    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xF0FFFFFF.toInt()
        textSize = 112f
        isFakeBoldText = true
    }
    canvas.drawText(titleHint.take(1), 46f, size - 54f, textPaint)
    return bmp
}
