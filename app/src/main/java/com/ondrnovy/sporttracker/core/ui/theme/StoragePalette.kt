package com.ondrnovy.sporttracker.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.ondrnovy.sporttracker.domain.model.StorageType

/** Accent + container colours used to colour-code a record by its [StorageType]. */
data class StoragePalette(
    val accent: Color,
    val container: Color,
)

@Composable
fun storagePalette(storageType: StorageType): StoragePalette {
    val dark = isSystemInDarkTheme()
    return when (storageType) {
        StorageType.LOCAL -> if (dark) {
            StoragePalette(LocalAccentDark, LocalContainerDark)
        } else {
            StoragePalette(LocalAccentLight, LocalContainerLight)
        }

        StorageType.REMOTE -> if (dark) {
            StoragePalette(RemoteAccentDark, RemoteContainerDark)
        } else {
            StoragePalette(RemoteAccentLight, RemoteContainerLight)
        }
    }
}
