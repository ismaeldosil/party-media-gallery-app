package com.partygallery.desktop

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.partygallery.ui.PartyGalleryApp
import com.partygallery.ui.theme.PartyGalleryTheme

/**
 * Desktop entry point
 *
 * Opens a phone-sized window that hosts the shared Party Gallery app.
 */
fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Party Gallery",
        state = rememberWindowState(width = 420.dp, height = 850.dp),
    ) {
        PartyGalleryTheme(darkTheme = true) {
            PartyGalleryApp()
        }
    }
}
