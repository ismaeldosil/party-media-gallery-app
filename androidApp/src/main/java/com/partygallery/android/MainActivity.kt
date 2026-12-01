package com.partygallery.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.partygallery.ui.PartyGalleryApp
import com.partygallery.ui.theme.PartyGalleryTheme

/**
 * Android entry point
 *
 * Hosts the shared Party Gallery app, the same root used on desktop and iOS.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PartyGalleryTheme(darkTheme = true) {
                PartyGalleryApp()
            }
        }
    }
}
