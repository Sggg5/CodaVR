package com.coda.spatial

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.coda.spatial.content.HomePage
import com.coda.spatial.theme.CodaPalette
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.foundation.dsl.DefaultWindowContainer
import com.pico.spatial.ui.foundation.dsl.SpatialAppScope

fun mainApp(scope: SpatialAppScope) =
    with(scope) {
        DefaultWindowContainer {
            PicoTheme(
                colorScheme = PicoTheme.colorScheme.copy(
                    fillPrimary = CodaPalette.Accent,
                    labelPrimaryLight = Color.White,
                )
            ) {
                HomePage(
                    modifier = Modifier.windowConstraints(
                        minWidth = 1080.dp,
                        minHeight = 640.dp,
                    )
                )
            }
        }
    }
