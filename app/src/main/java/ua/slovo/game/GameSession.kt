package ua.slovo.game

/** Why a word was turned down. */
enum class Rejection { NOT_IN_WHEEL, NOT_IN_WORD_LIST, ALREADY_FOUND }

/** What happened when the player let go of a swipe. */
sealed interface PlayResult {
    /** A word the game accepts. [onBoard] is true when it also fills squares of the crossword. */
    data class Accepted(val word: String, val onBoard: Boolean) : PlayResult

    /** A word the game turns down, with the reason shown to the player. */
    data class Rejected(val word: String, val reason: Rejection) : PlayResult

    /** Too short to be a word at all. Not worth a complaint. */
    data object TooShort : PlayResult
}

/**
 * The rules of one level.
 *
 * Pure Kotlin on purpose: no Android types, so the whole game can be played and tested on the JVM.
 * The UI holds one session per level and asks it what a swiped word means.
 */
class GameSession(
    val level: Level,
    private val dictionary: Set<String>,
) {
    private val boardWords: Set<String> = level.boardWords.toSet()
    private val found = linkedSetOf<String>()
    private val bonus = linkedSetOf<String>()

    /** Words found that fill the crossword, in the order they were found. */
    val foundWords: List<String> get() = found.toList()

    /** Extra dictionary words the player found that are not on the board. */
    val bonusWordsFound: List<String> get() = bonus.toList()

    val boardWordCount: Int get() = boardWords.size

    val isComplete: Boolean get() = found.containsAll(boardWords)

    /** True when [word] can be spelled from the wheel without using a letter more often than it appears. */
    fun canSpell(word: String): Boolean {
        if (word.isEmpty()) return false
        val available = level.letters.groupingBy { it }.eachCount().toMutableMap()
        for (letter in word.map { it.toString() }) {
            val left = available[letter] ?: return false
            if (left == 0) return false
            available[letter] = left - 1
        }
        return true
    }

    /** Judges a swiped word and remembers it when it counts. */
    fun play(raw: String): PlayResult {
        val word = raw.trim().uppercase()
        if (word.length < MIN_WORD_LENGTH) return PlayResult.TooShort
        if (word in found || word in bonus) return PlayResult.Rejected(word, Rejection.ALREADY_FOUND)
        if (!canSpell(word)) return PlayResult.Rejected(word, Rejection.NOT_IN_WHEEL)
        if (word in boardWords) {
            found += word
            return PlayResult.Accepted(word, onBoard = true)
        }
        if (word in dictionary) {
            bonus += word
            return PlayResult.Accepted(word, onBoard = false)
        }
        return PlayResult.Rejected(word, Rejection.NOT_IN_WORD_LIST)
    }

    companion object {
        const val MIN_WORD_LENGTH = 3
    }
}
