# CodaVR

好的音乐，没有「围墙」—— 基于 [Wow-CaiCai/Coda](https://github.com/Wow-CaiCai/Coda) 产品理念与视觉语言构建的 **PICO OS 6 原生 SpatialUI** 音乐客户端。

## 特性亮点

- **PICO OS 6 原生 SpatialUI**
  - Planar `DefaultWindowContainer`（`1280×760 dp`，`materialbackground=1`，`worldscaletype=1` 动态距离缩放）
  - 外部空间 `TabBar`（`followViewpoints = setOf(ViewPoint.Front, ViewPoint.Left)`），随视角锚定在主窗口外侧，进入沉浸播放页或封面流时自动隐藏
  - 定制 `PicoTheme` 暖红强调色（`#EC4949`）与全局 `spatialHoverEffect()` 悬停反馈
- **完整页面架构**
  - **推荐（Discover）**：Flowing Mix / AutoMix 主推卡、横向听歌模式卡片、精选专辑货架与每日推荐列表
  - **探索（Explore）**：原生 `SearchField`、多平台 `ToggleableChip` 筛选（网易云 / QQ音乐 / 酷狗 / 汽水 / 本地）、热门搜索 `ButtonChip` 与分类歌单
  - **音乐库（Library）**：原生 `SideNavigation` + `Crossfade`，包含「我喜欢的音乐」「歌单」「最近播放」「听歌报告」「已下载」
  - **沉浸式正在播放（Now Playing）**：封面取色动态流光背景、`SegmentControl` 切换逐字歌词 / 待播清单 / 歌曲评论
  - **空间 3D 封面流（Cover Flow）**：3D 透视旋转（`rotationY` + `cameraDistance`）与倒影光晕
- **三大进阶能力**
  - **3D 空间化封面舞台**：基于 PICO Spatial SDK 6.3 `SpatialView` + Core ECS 渲染立体专辑盒（动态封面纹理）与播放时滑出旋转的 3D 黑胶唱片，支持 2D / 3D 一键切换
  - **AMLL TTML 逐字歌词解析器**：支持 `<p begin end>` / `<span begin end>` 逐字时间轴、`ttm:role="x-translation"` 翻译与 `ttm:role="x-roman"` 罗马音，支持示例注入与远程 URL 拉取
  - **自定义 JS 音源插件运行时 & 双模播放引擎**：隔离 `WebView` JS 引擎执行自定义脚本（`window.resolveAudioUrl(track)`）；支持 `MediaPlayer` 播放在线 HTTP/HTTPS 音频流（MP3 / M4A / FLAC / AAC），离线或加载失败时无缝回退至内置 `AudioTrack` 和弦合成试听引擎

## 技术栈

- **Kotlin** + **Jetpack Compose (PICO SpatialUI)**
- **PICO Spatial SDK `6.3.4`**（BOM：`com.pico.spatial:bom:6.3.4`）
- **Android API 35** (`arm64-v8a`)
- **Gradle 8.13** / **AGP 8.13.2**

## 编译与安装

```powershell
# 编译 Debug APK
.\gradlew.bat :app:assembleDebug

# 安装到已连接的 PICO 设备
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

> 建议在已安装 PICO Spatial SDK 6.3 环境的机器上构建。

## 致谢

- 灵感与设计理念参考自 [Wow-CaiCai/Coda](https://github.com/Wow-CaiCai/Coda)。
- 逐字歌词格式兼容 [amll-dev/amll-ttml-db](https://github.com/amll-dev/amll-ttml-db) 的 TTML 规范。
