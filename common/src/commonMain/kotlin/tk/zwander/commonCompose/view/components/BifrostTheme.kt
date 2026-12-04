package tk.zwander.commonCompose.view.components

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import dev.zwander.compose.DynamicMaterialTheme
import tk.zwander.common.util.BifrostSettings
import tk.zwander.commonCompose.view.LocalUseTransparencyEffects

@Composable
fun BifrostTheme(block: @Composable () -> Unit) {
    val useTransparency by BifrostSettings.useTransparencyEffects.collectAsState(false)

    DynamicMaterialTheme {
        val isDark = isSystemInDarkTheme()
        val baseColors = MaterialTheme.colorScheme
        val dragonColors = baseColors.copy(
            primary = if (isDark) Color(0xFFFF896C) else Color(0xFFB3261E),
            onPrimary = if (isDark) Color(0xFF3B0900) else Color.White,
            primaryContainer = if (isDark) Color(0xFF7A1E0F) else Color(0xFFFFDAD2),
            onPrimaryContainer = if (isDark) Color(0xFFFFDAD2) else Color(0xFF410900),
            secondary = if (isDark) Color(0xFFFFBD67) else Color(0xFF805500),
            onSecondary = if (isDark) Color(0xFF422B00) else Color.White,
            secondaryContainer = if (isDark) Color(0xFF604000) else Color(0xFFFFDEA6),
            onSecondaryContainer = if (isDark) Color(0xFFFFDEA6) else Color(0xFF281900),
        )

        MaterialTheme(colorScheme = dragonColors) {
            CompositionLocalProvider(
                LocalUseTransparencyEffects provides useTransparency,
            ) {
                block()
            }
        }
    }
}
