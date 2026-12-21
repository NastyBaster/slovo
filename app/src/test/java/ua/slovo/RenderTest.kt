package ua.slovo

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import java.io.File
import org.junit.Rule
import org.junit.Test
import ua.slovo.game.Levels
import ua.slovo.ui.GameScreen
import ua.slovo.ui.SlovoTheme

/**
 * Renders the real screen with Paparazzi, so the theme can be looked at without a device.
 *
 * The image is written under `app/build/reports/paparazzi/images/` and is the app's own output,
 * not a mock-up: same composables, same palette, same level file.
 */
class RenderTest {
    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.NEXUS_5,
        theme = "android:Theme.Material.NoActionBar",
    )

    private val level = Levels.parse(File("src/main/assets/levels/level-001.json").readText())
    private val dictionary = File("src/main/assets/words/uk.txt").readLines()
        .map { it.trim() }
        .filter { it.isNotEmpty() && !it.startsWith("#") }
        .toSet()

    @Test
    fun gameScreenWithTwoWordsPlaced() {
        paparazzi.snapshot(name = "game-screen") {
            SlovoTheme {
                GameScreen(
                    level = level,
                    dictionary = dictionary,
                    initialWords = listOf("КАРТА", "ЛІТАК"),
                )
            }
        }
    }
}
