package ua.slovo.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlinx.coroutines.launch
import ua.slovo.game.Board
import ua.slovo.game.GameSession
import ua.slovo.game.Level
import ua.slovo.game.PlayResult
import ua.slovo.game.Rejection

/**
 * One level, played.
 *
 * The screen owns a [GameSession] and nothing else: the board, the wheel and the message are all
 * drawn from what the session says has been found, so the rules stay in one place.
 */
@Composable
fun GameScreen(level: Level, dictionary: Set<String>, modifier: Modifier = Modifier) {
    val session = remember(level, dictionary) { GameSession(level, dictionary) }
    val board = remember(level) { Board.from(level) }
    var found by remember(level) { mutableStateOf<List<String>>(emptyList()) }
    var bonus by remember(level) { mutableStateOf<List<String>>(emptyList()) }
    var message by remember(level) { mutableStateOf("Проведи пальцем по літерах") }
    var finished by remember(level) { mutableStateOf(false) }
    val selection = remember(level) { mutableStateListOf<Int>() }
    val shake = remember(level) { Animatable(0f) }
    val scope = rememberCoroutineScope()

    fun submit() {
        val word = selection.joinToString("") { level.letters[it] }
        selection.clear()
        if (word.isEmpty()) return
        when (val result = session.play(word)) {
            is PlayResult.Accepted -> {
                found = session.foundWords
                bonus = session.bonusWordsFound
                message = if (result.onBoard) {
                    "${result.word} — є на дошці"
                } else {
                    "${result.word} — бонусне слово"
                }
                finished = session.isComplete
            }

            is PlayResult.Rejected -> {
                message = when (result.reason) {
                    Rejection.ALREADY_FOUND -> "«${result.word}» уже знайдено"
                    Rejection.NOT_IN_WHEEL -> "«${result.word}» не з цих літер"
                    Rejection.NOT_IN_WORD_LIST -> "«${result.word}» немає в словнику"
                }
                scope.launch {
                    shake.animateTo(10f, tween(60))
                    shake.animateTo(-10f, tween(60))
                    shake.animateTo(0f, tween(60))
                }
            }

            PlayResult.TooShort -> message = "Найкоротше слово — ${GameSession.MIN_WORD_LENGTH} літери"
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Header(
            title = level.title,
            found = found.size,
            total = session.boardWordCount,
            bonus = bonus.size,
            finished = finished,
        )
        BoardView(
            level = level,
            board = board,
            found = found,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 8.dp),
        )
        Text(
            text = selection.joinToString("") { level.letters[it] },
            fontSize = 24.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
            modifier = Modifier.height(32.dp),
        )
        LetterWheel(
            letters = level.letters,
            selection = selection,
            shake = shake.value,
            onSelect = { index ->
                selection.clear()
                selection.add(index)
            },
            onExtend = { index -> if (selection.lastOrNull() != index) selection.add(index) },
            onRelease = { submit() },
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .padding(top = 8.dp),
        )
        Text(
            text = message,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
        )
    }
}

@Composable
private fun Header(title: String, found: Int, total: Int, bonus: Int, finished: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Text(text = title, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(
            text = if (finished) "Рівень пройдено" else "$found з $total слів · бонусних: $bonus",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}

@Composable
private fun BoardView(level: Level, board: Board, found: List<String>, modifier: Modifier = Modifier) {
    val revealed = remember(level, found) {
        val squares = HashSet<Pair<Int, Int>>()
        for (placed in level.words) {
            if (placed.word in found) squares.addAll(board.squaresOf(placed))
        }
        squares
    }
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val cell = minOf(maxWidth / level.columns, maxHeight / level.rows)
        Column {
            for (row in 0 until level.rows) {
                Row {
                    for (column in 0 until level.columns) {
                        val letter = board.letterAt(row, column)
                        val shown = (row to column) in revealed
                        Box(modifier = Modifier.size(cell).padding(2.dp)) {
                            if (letter != null) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            color = if (shown) {
                                                MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)
                                            } else {
                                                MaterialTheme.colorScheme.surface
                                            },
                                            shape = RoundedCornerShape(6.dp),
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                                            shape = RoundedCornerShape(6.dp),
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (shown) {
                                        Text(
                                            text = letter,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * The wheel of letters. Drag across the letters to spell a word; lifting the finger submits it.
 * The whole gesture is local: the wheel reports which letter index the finger is over, and the
 * screen decides what the word means.
 */
@Composable
private fun LetterWheel(
    letters: List<String>,
    selection: List<Int>,
    shake: Float,
    onSelect: (Int) -> Unit,
    onExtend: (Int) -> Unit,
    onRelease: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val diameter = minOf(maxWidth, maxHeight)
        val key = diameter / 4.2f
        val radius = diameter / 2 - key / 2
        val centers = remember(diameter, letters.size) {
            List(letters.size) { index ->
                val angle = (-90.0 + 360.0 / letters.size * index) * PI / 180.0
                Offset(
                    (diameter.value / 2 + radius.value * cos(angle)).toFloat(),
                    (diameter.value / 2 + radius.value * sin(angle)).toFloat(),
                )
            }
        }
        Box(
            modifier = Modifier
                .size(diameter)
                .offset(x = shake.dp)
                .pointerInput(letters) {
                    val keyPx = key.toPx()
                    val halfWidth = size.width / 2f
                    val halfHeight = size.height / 2f
                    val radiusPx = minOf(halfWidth, halfHeight) - keyPx / 2f
                    fun letterAt(position: Offset): Int? {
                        var best: Int? = null
                        var bestDistance = Float.MAX_VALUE
                        for (index in letters.indices) {
                            val angle = (-90.0 + 360.0 / letters.size * index) * PI / 180.0
                            val dx = position.x - (halfWidth + radiusPx * cos(angle).toFloat())
                            val dy = position.y - (halfHeight + radiusPx * sin(angle).toFloat())
                            val distance = hypot(dx, dy)
                            if (distance < bestDistance) {
                                bestDistance = distance
                                best = index
                            }
                        }
                        return if (bestDistance <= keyPx) best else null
                    }
                    detectDragGestures(
                        onDragStart = { position -> letterAt(position)?.let(onSelect) },
                        onDrag = { change, _ -> letterAt(change.position)?.let(onExtend) },
                        onDragEnd = { onRelease() },
                        onDragCancel = { onRelease() },
                    )
                },
        ) {
            for (index in letters.indices) {
                val center = centers[index]
                val chosen = index in selection
                Box(
                    modifier = Modifier
                        .offset(
                            x = (center.x - key.value / 2).dp,
                            y = (center.y - key.value / 2).dp,
                        )
                        .size(key)
                        .background(
                            color = if (chosen) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            shape = CircleShape,
                        )
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                            shape = CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = letters[index],
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (chosen) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                    )
                }
            }
        }
    }
}
