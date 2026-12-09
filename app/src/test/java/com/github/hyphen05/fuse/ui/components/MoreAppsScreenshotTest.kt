package com.github.hyphen05.fuse.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import com.github.hyphen05.fuse.ui.theme.MyApplicationTheme
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The More apps row and its page, drawn on the JVM in light and dark. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class MoreAppsScreenshotTest {
    @get:Rule val compose = createComposeRule()

    private fun shoot(name: String, dark: Boolean, content: @androidx.compose.runtime.Composable () -> Unit) {
        compose.setContent { MyApplicationTheme(darkTheme = dark, dynamicColor = false) { Surface { content() } } }
        compose.onRoot().captureRoboImage("src/test/screenshots/$name.png")
    }

    @Test fun pageLight() = shoot("more-apps-page-light", dark = false) { MoreAppsPage(onClose = {}) }

    @Test fun pageDark() = shoot("more-apps-page-dark", dark = true) { MoreAppsPage(onClose = {}) }

    @Test fun rowDark() = shoot("more-apps-row-dark", dark = true) {
        Box(Modifier.padding(16.dp)) { MoreAppsRow(onOpen = {}) }
    }
}
