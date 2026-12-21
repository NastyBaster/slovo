package ua.slovo.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SlovoColors = darkColorScheme(
    primary = Color(Palette.Accent),
    onPrimary = Color(Palette.Background),
    secondary = Color(Palette.CellPlaced),
    onSecondary = Color(Palette.OnCellPlaced),
    background = Color(Palette.Background),
    onBackground = Color(Palette.OnBackground),
    surface = Color(Palette.Key),
    onSurface = Color(Palette.OnKey),
)

@Composable
fun SlovoTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = SlovoColors, content = content)
}
