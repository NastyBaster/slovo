package ua.slovo.game

/**
 * The crossword board, built from the words a level places on it.
 *
 * The board is derived, never stored: two words that share a square must agree about the letter
 * there, and a level that breaks that rule fails loudly the first time it is opened.
 */
class Board private constructor(
    val rows: Int,
    val columns: Int,
    private val letters: Map<Int, String>,
) {
    fun letterAt(row: Int, column: Int): String? = letters[row * columns + column]

    /** Every square a word covers, as row/column pairs. */
    fun squaresOf(placed: PlacedWord): List<Pair<Int, Int>> =
        placed.word.indices.map { index ->
            val row = placed.row + if (placed.direction == Direction.DOWN) index else 0
            val column = placed.column + if (placed.direction == Direction.ACROSS) index else 0
            row to column
        }

    companion object {
        fun from(level: Level): Board {
            val letters = HashMap<Int, String>()
            for (placed in level.words) {
                for ((index, letter) in placed.word.withIndex()) {
                    val row = placed.row + if (placed.direction == Direction.DOWN) index else 0
                    val column = placed.column + if (placed.direction == Direction.ACROSS) index else 0
                    require(row in 0 until level.rows && column in 0 until level.columns) {
                        "${placed.word} runs off the board at $row,$column"
                    }
                    val key = row * level.columns + column
                    val existing = letters[key]
                    require(existing == null || existing == letter.toString()) {
                        "two words disagree about $row,$column: $existing and $letter"
                    }
                    letters[key] = letter.toString()
                }
            }
            return Board(level.rows, level.columns, letters)
        }
    }
}
