package com.Hottdog.wristdo.ui.theme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColors = darkColorScheme(
    background = Background, surface = Card,
    onBackground = PrimaryText, onSurface = PrimaryText,
    primary = AccentDone, secondary = AccentImportant,
    error = AppleRed
)

@Composable
fun WristDoTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = DarkColors, content = content)
}
