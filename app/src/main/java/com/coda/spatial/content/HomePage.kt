package com.coda.spatial.content

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.coda.spatial.model.MainTab
import com.coda.spatial.model.NowPlayingTab
import com.coda.spatial.state.CodaStateHolder
import com.coda.spatial.ui.components.FloatingMiniPlayer
import com.coda.spatial.ui.pages.CoverFlowView
import com.coda.spatial.ui.pages.DiscoverPage
import com.coda.spatial.ui.pages.ExplorePage
import com.coda.spatial.ui.pages.LibraryPage
import com.coda.spatial.ui.pages.NowPlayingView
import com.coda.spatial.ui.pages.SettingsPage
import com.pico.spatial.ui.design.Icon
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.icons.PicoIcons
import com.pico.spatial.ui.design.icons.filled.Settings
import com.pico.spatial.ui.design.icons.outlined.Home
import com.pico.spatial.ui.design.icons.outlined.Search
import com.pico.spatial.ui.design.icons.outlined.Stack
import com.pico.spatial.ui.design.windows.TabBar
import com.pico.spatial.ui.platform.ViewPoint

/**
 * Root PICO OS 6 SpatialUI shell for PicoCoda.
 * - Uses native external `TabBar` anchored via `followViewpoints` outside the main window.
 * - Keeps Coda's signature floating mini player bar anchored at the bottom.
 * - Smoothly transitions into the immersive Now Playing stage or 3D Cover Flow carousel.
 */
@Composable
fun HomePage(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val state = remember { CodaStateHolder(context) }

    DisposableEffect(Unit) {
        onDispose { state.dispose() }
    }

    val isOverlayOpen = state.showNowPlaying || state.showCoverFlow

    Box(modifier = modifier.fillMaxSize()) {
        // Main tabbed content
        Crossfade(
            targetState = state.currentTab,
            modifier = Modifier.fillMaxSize(),
            label = "main_tab",
        ) { tab ->
            when (tab) {
                MainTab.DISCOVER -> DiscoverPage(state)
                MainTab.EXPLORE -> ExplorePage(state)
                MainTab.LIBRARY -> LibraryPage(state)
                MainTab.SETTINGS -> SettingsPage(state)
            }
        }

        // Signature Coda Floating Mini Player
        val currentTrack = state.playback.currentTrack
        if (currentTrack != null && !isOverlayOpen) {
            FloatingMiniPlayer(
                track = currentTrack,
                isPlaying = state.playback.isPlaying,
                positionMs = state.playback.positionMs,
                durationMs = state.playback.durationMs,
                isLiked = state.isLiked(currentTrack.id),
                onExpand = { state.showNowPlaying = true },
                onPlayPause = { state.togglePlayPause() },
                onPrevious = { state.playPrevious() },
                onNext = { state.playNext() },
                onToggleLike = { state.toggleLike(currentTrack.id) },
                onOpenQueue = {
                    state.nowPlayingTab = NowPlayingTab.QUEUE
                    state.showNowPlaying = true
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 24.dp, vertical = 16.dp),
            )
        }

        // 3D Spatial Cover Flow overlay
        AnimatedVisibility(
            visible = state.showCoverFlow,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            CoverFlowView(
                state = state,
                onClose = { state.showCoverFlow = false },
            )
        }

        // Immersive Now Playing stage
        AnimatedVisibility(
            visible = state.showNowPlaying,
            enter = slideInVertically(initialOffsetY = { it / 5 }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it / 5 }) + fadeOut(),
        ) {
            NowPlayingView(
                state = state,
                onClose = { state.showNowPlaying = false },
            )
        }

        // PICO OS 6 External Spatial TabBar (auto-hides during immersive views)
        if (!isOverlayOpen) {
            CodaSpatialTabBar(
                currentTab = state.currentTab,
                onSelectTab = { state.currentTab = it },
            )
        }
    }
}

@Composable
private fun CodaSpatialTabBar(
    currentTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
) {
    TabBar(
        followViewpoints = setOf(ViewPoint.Front, ViewPoint.Left),
    ) {
        MainTab.entries.forEach { tab ->
            val icon = when (tab) {
                MainTab.DISCOVER -> PicoIcons.Outlined.Home
                MainTab.EXPLORE -> PicoIcons.Outlined.Search
                MainTab.LIBRARY -> PicoIcons.Outlined.Stack
                MainTab.SETTINGS -> PicoIcons.Filled.Settings
            }
            item(
                selected = currentTab == tab,
                onClick = { onSelectTab(tab) },
                mainContent = {
                    Icon(
                        imageVector = icon,
                        contentDescription = tab.label,
                    )
                },
                supportContent = {
                    Text(text = tab.label)
                },
            )
        }
    }
}
