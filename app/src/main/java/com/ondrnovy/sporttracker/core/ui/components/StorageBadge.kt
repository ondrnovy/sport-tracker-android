package com.ondrnovy.sporttracker.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ondrnovy.sporttracker.R
import com.ondrnovy.sporttracker.core.ui.theme.storagePalette
import com.ondrnovy.sporttracker.domain.model.StorageType

@Composable
fun StorageType.label(): String = stringResource(
    when (this) {
        StorageType.LOCAL -> R.string.storage_local
        StorageType.REMOTE -> R.string.storage_remote
    },
)

val StorageType.icon: ImageVector
    get() = when (this) {
        StorageType.LOCAL -> Icons.Filled.Smartphone
        StorageType.REMOTE -> Icons.Filled.CloudQueue
    }

/** Small colour-coded pill that names a record's storage location. */
@Composable
fun StorageBadge(
    storageType: StorageType,
    modifier: Modifier = Modifier,
) {
    val palette = storagePalette(storageType)
    Surface(
        modifier = modifier,
        color = palette.container,
        contentColor = palette.accent,
        shape = RoundedCornerShape(percent = 50),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = storageType.icon,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = storageType.label(),
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}
