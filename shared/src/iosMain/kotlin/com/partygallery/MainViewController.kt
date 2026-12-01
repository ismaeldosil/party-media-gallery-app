package com.partygallery

import androidx.compose.ui.window.ComposeUIViewController
import com.partygallery.ui.PartyGalleryApp
import com.partygallery.ui.theme.PartyGalleryTheme

/**
 * MainViewController for iOS
 *
 * Creates a ComposeUIViewController that hosts the shared Party Gallery app
 * using Compose Multiplatform for iOS.
 */
fun MainViewController() = ComposeUIViewController {
    PartyGalleryTheme(darkTheme = true) {
        PartyGalleryApp()
    }
}
