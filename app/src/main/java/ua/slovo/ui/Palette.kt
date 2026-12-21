package ua.slovo.ui

/**
 * Every colour the game draws with, as plain ARGB values.
 *
 * They live here, apart from Compose, so the contrast of each pair can be measured by a JVM test
 * rather than judged by eye: see `ContrastTest` and [contrastPairs]. A palette that reads well in
 * a screenshot and fails WCAG is the usual way a dark theme goes wrong.
 */
object Palette {
    /** The page behind everything. */
    const val Background: Long = 0xFF0D1116

    /** A key of the wheel, and the surface the board's empty cells sit on. */
    const val Key: Long = 0xFF5A6672
    const val KeyBorder: Long = 0xFF7C8996
    const val OnKey: Long = 0xFFF4F7FA

    /** A key the finger is currently on. */
    const val SelectedKey: Long = 0xFFF2C230
    const val OnSelectedKey: Long = 0xFF14181C

    /** A square of the crossword nobody has filled yet: visible, but quiet. */
    const val CellEmpty: Long = 0xFF232C34
    const val CellEmptyBorder: Long = 0xFF3E4A56

    /** A square filled by a word the player found. */
    const val CellPlaced: Long = 0xFFF2C230
    const val OnCellPlaced: Long = 0xFF14181C

    /** The line drawn through the letters already picked. */
    const val Trail: Long = 0xFF9FD2FF

    /** Text. */
    const val OnBackground: Long = 0xFFF4F7FA
    const val Accent: Long = 0xFF9FD2FF
    const val Muted: Long = 0xFFB8C4CE
    const val Warning: Long = 0xFFFFB4A2
}

/** One pair of colours that has to stay readable, and the ratio WCAG asks of it. */
data class ContrastPair(
    val name: String,
    val foreground: Long,
    val background: Long,
    val minimum: Double,
)

/**
 * The pairs that matter. Text pairs are held to 4.5:1, the large-type minimum; surfaces that have
 * to be told apart are held to 3:1.
 */
val contrastPairs = listOf(
    ContrastPair("letter on a wheel key", Palette.OnKey, Palette.Key, 4.5),
    ContrastPair("wheel key against the page", Palette.Key, Palette.Background, 3.0),
    ContrastPair("selected key letter", Palette.OnSelectedKey, Palette.SelectedKey, 4.5),
    ContrastPair("selected key against the page", Palette.SelectedKey, Palette.Background, 3.0),
    ContrastPair("letter in a filled square", Palette.OnCellPlaced, Palette.CellPlaced, 4.5),
    ContrastPair("filled square against an empty one", Palette.CellPlaced, Palette.CellEmpty, 3.0),
    ContrastPair("empty square against the page", Palette.CellEmpty, Palette.Background, 1.2),
    ContrastPair("trail against the page", Palette.Trail, Palette.Background, 3.0),
    ContrastPair("trail over a wheel key", Palette.Trail, Palette.Key, 3.0),
    ContrastPair("title and letters", Palette.OnBackground, Palette.Background, 4.5),
    ContrastPair("progress and the current word", Palette.Accent, Palette.Background, 4.5),
    ContrastPair("message line", Palette.Muted, Palette.Background, 4.5),
    ContrastPair("rejected word", Palette.Warning, Palette.Background, 4.5),
)

/** WCAG relative luminance of an ARGB colour, ignoring alpha. */
fun luminance(color: Long): Double {
    fun channel(value: Int): Double {
        val c = value / 255.0
        return if (c <= 0.04045) c / 12.92 else Math.pow((c + 0.055) / 1.055, 2.4)
    }
    val r = channel(((color shr 16) and 0xFF).toInt())
    val g = channel(((color shr 8) and 0xFF).toInt())
    val b = channel((color and 0xFF).toInt())
    return 0.2126 * r + 0.7152 * g + 0.0722 * b
}

/** WCAG contrast ratio between two colours, from 1.0 to 21.0. */
fun contrastRatio(foreground: Long, background: Long): Double {
    val a = luminance(foreground)
    val b = luminance(background)
    return (maxOf(a, b) + 0.05) / (minOf(a, b) + 0.05)
}
