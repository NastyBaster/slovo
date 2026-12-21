package ua.slovo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import ua.slovo.data.GameAssets
import ua.slovo.data.Progress
import ua.slovo.ui.GameScreen
import ua.slovo.ui.SlovoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current
            val index = remember { GameAssets.index(context) }
            val dictionary = remember { GameAssets.dictionary(context) }
            val about = remember { GameAssets.about(context) }
            var levelId by remember { mutableStateOf(Progress.level(context)) }

            SlovoTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    // A level change is a fade, not a jump: the old board goes, the new one
                    // arrives. Crossfade owns the timing, so nothing here has to animate by hand.
                    Crossfade(
                        targetState = levelId,
                        animationSpec = tween(durationMillis = 280),
                        label = "level",
                    ) { id ->
                        val level = remember(id) { GameAssets.level(context, id) }
                        GameScreen(
                            level = level,
                            dictionary = dictionary,
                            aboutText = about,
                            onNextLevel = if (index.any { it.id == id + 1 }) {
                                {
                                    val next = id + 1
                                    Progress.setLevel(context, next)
                                    levelId = next
                                }
                            } else {
                                null
                            },
                        )
                    }
                }
            }
        }
    }
}
