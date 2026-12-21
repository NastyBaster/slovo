package ua.slovo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import ua.slovo.data.GameAssets
import ua.slovo.ui.GameScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current
            val level = remember { GameAssets.level(context, 1) }
            val dictionary = remember { GameAssets.dictionary(context) }
            SlovoTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    GameScreen(level = level, dictionary = dictionary)
                }
            }
        }
    }
}

private val SlovoColors = lightColorScheme(
    primary = Color(0xFF1B5E9B),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFFF2C230),
    onSecondary = Color(0xFF1F1B16),
    background = Color(0xFFF7F7F5),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1F1B16),
)

@Composable
fun SlovoTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = SlovoColors, content = content)
}
