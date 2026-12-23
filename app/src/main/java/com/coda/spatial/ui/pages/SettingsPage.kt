package com.coda.spatial.ui.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.coda.spatial.model.AudioQuality
import com.coda.spatial.state.CodaStateHolder
import com.coda.spatial.theme.CodaDimens
import com.coda.spatial.theme.CodaPalette
import com.coda.spatial.ui.components.ProviderPill
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.SegmentControl
import com.pico.spatial.ui.design.SegmentItem
import com.pico.spatial.ui.design.Slider
import com.pico.spatial.ui.design.Switch
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.TextField

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsPage(state: CodaStateHolder) {
    val playback = state.playback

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
                    text = "设置与插件",
                    style = PicoTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                    color = CodaPalette.TextPrimary,
                )
                Text(
                    text = "播放体验、3D 舞台、AMLL TTML 歌词与自定义 JS 音源运行时",
                    style = PicoTheme.typography.bodyMedium,
                    color = CodaPalette.TextSecondary,
                )
            }
        }

        // Playback, 3D Stage & AutoMix section
        item {
            SettingsCard(title = "播放与 3D 空间舞台") {
                SettingToggleRow(
                    title = "3D 空间化封面舞台",
                    subtitle = "在正在播放页使用 SpatialView 渲染立体专辑盒与旋转黑胶唱片",
                    checked = playback.useSpatial3DCoverStage,
                    onCheckedChange = { state.toggleSpatial3DCoverStage() },
                )

                SettingToggleRow(
                    title = "AutoMix 智能衔接",
                    subtitle = "分析节拍与小节，让前后两首歌自然过渡",
                    checked = playback.autoMixEnabled,
                    onCheckedChange = { state.toggleAutoMix() },
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            "交叉淡化时长",
                            style = PicoTheme.typography.titleSmall,
                            color = CodaPalette.TextPrimary,
                        )
                        Text(
                            "${playback.crossfadeSeconds.toInt()} 秒",
                            style = PicoTheme.typography.labelLarge,
                            color = CodaPalette.Accent,
                        )
                    }
                    Slider(
                        value = playback.crossfadeSeconds / 12f,
                        onValueChange = { state.setCrossfadeSeconds(it * 12f) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "默认音质偏好",
                        style = PicoTheme.typography.titleSmall,
                        color = CodaPalette.TextPrimary,
                    )
                    SegmentControl(modifier = Modifier.fillMaxWidth()) {
                        listOf(
                            AudioQuality.HIGH,
                            AudioQuality.LOSSLESS,
                            AudioQuality.HI_RES,
                            AudioQuality.SPATIAL,
                        ).forEach { quality ->
                            SegmentItem(
                                selected = playback.selectedQuality == quality,
                                onClick = { state.setSelectedQuality(quality) },
                                title = { Text(quality.shortLabel) },
                            )
                        }
                    }
                    Text(
                        "当前：${playback.selectedQuality.label} (${playback.selectedQuality.bitrate}) · 引擎：${playback.activeSourceLabel}",
                        style = PicoTheme.typography.bodySmall,
                        color = CodaPalette.TextTertiary,
                    )
                }
            }
        }

        // Custom JS Audio Source Runtime + Online Stream Playback
        item {
            SettingsCard(title = "自定义 JS 插件运行时 & 在线音频流") {
                Text(
                    text = "基于隔离 WebView JS 引擎运行自定义音源脚本（兼容 window.resolveAudioUrl(track) 协议），解析出 HTTP/HTTPS 音频流后由 MediaPlayer 直接播放；失败时自动无缝回退到内置离线合成。",
                    style = PicoTheme.typography.bodySmall,
                    color = CodaPalette.TextSecondary,
                )

                TextField(
                    value = state.jsPluginScript,
                    onValueChange = { state.jsPluginScript = it },
                    modifier = Modifier.fillMaxWidth(),
                )

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(onClick = { state.loadJsPluginScript() }) {
                        Text("加载 JS 脚本")
                    }
                    Button(onClick = { state.testResolveCurrentTrackWithJs() }) {
                        Text("解析当前曲目")
                    }
                }

                Text(
                    text = "运行时状态：${state.pluginRuntimeStatus}",
                    style = PicoTheme.typography.bodySmall,
                    color = CodaPalette.Accent,
                )

                Text(
                    text = "或直接输入 HTTP/HTTPS 音频流地址试播（MP3 / M4A / FLAC / AAC）：",
                    style = PicoTheme.typography.bodySmall,
                    color = CodaPalette.TextSecondary,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextField(
                        value = state.customStreamUrlInput,
                        onValueChange = { state.customStreamUrlInput = it },
                        placeholder = { Text("https://example.com/audio.mp3") },
                        modifier = Modifier.weight(1f),
                    )
                    Button(onClick = { state.playCustomStreamUrl() }) {
                        Text("播放流")
                    }
                }
            }
        }

        // AMLL TTML Lyrics Parser
        item {
            SettingsCard(title = "AMLL TTML 歌词解析器") {
                SettingToggleRow(
                    title = "逐字卡拉 OK 高亮",
                    subtitle = "解析 <span begin/end> 逐字时间轴实现平滑点亮",
                    checked = playback.showWordByWordLyrics,
                    onCheckedChange = { state.toggleWordByWordLyrics() },
                )
                SettingToggleRow(
                    title = "显示翻译",
                    subtitle = "自动解析 ttm:role=\"x-translation\"",
                    checked = playback.showTranslation,
                    onCheckedChange = { state.toggleTranslation() },
                )
                SettingToggleRow(
                    title = "显示罗马音 / 注音",
                    subtitle = "自动解析 ttm:role=\"x-roman\"",
                    checked = playback.showRomaji,
                    onCheckedChange = { state.toggleRomaji() },
                )

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(onClick = {
                        state.applySampleAmllTtmlToCurrentTrack()
                        state.showNowPlaying = true
                    }) {
                        Text("注入示例 AMLL TTML 并预览")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextField(
                        value = state.ttmlUrlInput,
                        onValueChange = { state.ttmlUrlInput = it },
                        placeholder = { Text("https://.../song.ttml") },
                        modifier = Modifier.weight(1f),
                    )
                    Button(onClick = { state.fetchTtmlFromUrl() }) {
                        Text("拉取 TTML")
                    }
                }

                Text(
                    text = state.ttmlStatusMessage,
                    style = PicoTheme.typography.bodySmall,
                    color = CodaPalette.Accent,
                )
            }
        }

        // PluginSDK registry list
        item {
            Text(
                text = "已注册插件模块",
                style = PicoTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                color = CodaPalette.TextPrimary,
            )
        }

        items(state.plugins, key = { it.id }) { plugin ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(CodaPalette.SurfaceCard)
                    .border(1.dp, CodaPalette.BorderSubtle, RoundedCornerShape(20.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = "${plugin.name}  v${plugin.version}",
                            style = PicoTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = CodaPalette.TextPrimary,
                        )
                        Text(
                            text = "作者：${plugin.author}",
                            style = PicoTheme.typography.bodySmall,
                            color = CodaPalette.TextTertiary,
                        )
                    }
                    Switch(
                        checked = plugin.enabled,
                        onCheckedChange = { state.togglePlugin(plugin.id) },
                    )
                }

                Text(
                    text = plugin.description,
                    style = PicoTheme.typography.bodyMedium,
                    color = CodaPalette.TextSecondary,
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    plugin.supportedProviders.forEach { provider ->
                        ProviderPill(provider)
                    }
                }
            }
        }

        // About card
        item {
            SettingsCard(title = "关于 PicoCoda") {
                Text(
                    text = "PicoCoda 是基于 Wow-CaiCai/Coda 设计理念构建的 PICO OS 6 原生 SpatialUI 音乐客户端。",
                    style = PicoTheme.typography.bodyMedium,
                    color = CodaPalette.TextSecondary,
                )
                Text(
                    text = "能力：PICO Spatial SDK 6.3.4 · Planar WindowContainer (Material.Regular) · 外部 TabBar · SpatialView 3D 封面舞台 · 空间 3D 封面流 · AMLL TTML 逐字歌词解析器 · WebView JS 插件运行时 · MediaPlayer + AudioTrack 双模播放引擎",
                    style = PicoTheme.typography.bodySmall,
                    color = CodaPalette.TextTertiary,
                )
            }
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(CodaPalette.SurfaceCard)
            .border(1.dp, CodaPalette.BorderSubtle, RoundedCornerShape(20.dp))
            .padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Text(
            text = title,
            style = PicoTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
            color = CodaPalette.TextPrimary,
        )
        content()
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = PicoTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
                color = CodaPalette.TextPrimary,
            )
            Text(
                text = subtitle,
                style = PicoTheme.typography.bodySmall,
                color = CodaPalette.TextSecondary,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}
