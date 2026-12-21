package ua.slovo.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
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
import ua.slovo.game.Swipe

/** How the feedback line should read. */
private enum class Tone { NEUTRAL, GOOD, BAD }

/**
 * One level, played.
 *
 * The screen owns a [GameSession] and nothing else: the board, the wheel and the message are all
 * drawn from what the session says has been found, so the rules stay in one place. Every colour
 * comes from [Palette], which `ContrastTest` measures.
 *
 * @param aboutText licence and attribution, shown from the corner of the header.
 * @param onNextLevel what to do when the level is finished, or null on the last level.
 * @param initialWords words to have already found, for previews and renders. Empty in the app.
 * @param initialSelection letters to have already picked, for previews and renders.
 */
@Composable
fun GameScreen(
    level: Level,
    dictionary: Set<String>,
    modifier: Modifier = Modifier,
    aboutText: String = "",
    onNextLevel: (() -> Unit)? = null,
    initialWords: List<String> = emptyList(),
    initialSelection: List<Int> = emptyList(),
) {
    val session = remember(level, dictionary) {
        GameSession(level, dictionary).also { session -> initialWords.forEach { session.play(it) } }
    }
    val board = remember(level) { Board.from(level) }
    var found by remember(level) { mutableStateOf(session.foundWords) }
    var bonus by remember(level) { mutableStateOf(session.bonusWordsFound) }
    var message by remember(level) { mutableStateOf("Проведи пальцем по літерах") }
    var tone by remember(level) { mutableStateOf(Tone.NEUTRAL) }
    var finished by remember(level) { mutableStateOf(session.isComplete) }
    val selection = remember(level) {
        mutableStateListOf<Int>().also { it.addAll(initialSelection) }
    }
    var showAbout by remember { mutableStateOf(false) }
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
                tone = Tone.GOOD
                finished = session.isComplete
            }

            is PlayResult.Rejected -> {
                message = when (result.reason) {
                    Rejection.ALREADY_FOUND -> "«${result.word}» уже знайдено"
                    Rejection.NOT_IN_WHEEL -> "«${result.word}» не з цих літер"
                    Rejection.NOT_IN_WORD_LIST -> "«${result.word}» немає в словнику"
                }
                tone = Tone.BAD
                scope.launch {
                    shake.animateTo(10f, tween(60))
                    shake.animateTo(-10f, tween(60))
                    shake.animateTo(0f, tween(60))
                }
            }

            PlayResult.TooShort -> {
                message = "Найкоротше слово — ${GameSession.MIN_WORD_LENGTH} літери"
                tone = Tone.BAD
            }
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color(Palette.Background)),
    ) {
        // The header, the line showing the word being spelled, the feedback line and the padding
        // take a fixed amount. The board keeps a floor under its cells, and the wheel takes what
        // is left, up to the width of the screen: on a tall phone that is the full width, on a
        // short one the board keeps its letters readable and the wheel gives way.
        val chrome = 54.dp + 36.dp + 46.dp + 24.dp
        val boardFloor = (level.rows * 27).dp
        val wheelSize = (maxHeight - chrome - boardFloor)
            .coerceAtLeast(140.dp)
            .coerceAtMost(maxWidth - 32.dp)

        Column(
            modifier = Modifier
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
                onAbout = { showAbout = true },
            )
            BoardView(
                level = level,
                board = board,
                found = found,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 6.dp),
            )
            Text(
                text = selection.joinToString("") { level.letters[it] },
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color(Palette.Accent),
                textAlign = TextAlign.Center,
                modifier = Modifier.height(36.dp),
            )
            LetterWheel(
                letters = level.letters,
                selection = selection,
                shake = shake.value,
                onSelect = { index ->
                    selection.clear()
                    selection.add(index)
                },
                onExtend = { index ->
                    val path = Swipe.extend(selection.toList(), index)
                    if (path != selection.toList()) {
                        selection.clear()
                        selection.addAll(path)
                    }
                },
                onRelease = { submit() },
                modifier = Modifier.size(wheelSize),
            )
            if (finished && onNextLevel != null) {
                Button(
                    onClick = onNextLevel,
                    modifier = Modifier
                        .padding(top = 10.dp)
                        .height(44.dp),
                ) {
                    Text(text = "Далі", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                Text(
                    text = message,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(
                        when (tone) {
                            Tone.GOOD -> Palette.Accent
                            Tone.BAD -> Palette.Warning
                            Tone.NEUTRAL -> Palette.Muted
                        },
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                )
            }
        }

        if (showAbout) {
            AlertDialog(
                onDismissRequest = { showAbout = false },
                confirmButton = {
                    TextButton(onClick = { showAbout = false }) {
                        Text(text = "Гаразд")
                    }
                },
                title = { Text(text = "Про гру") },
                text = {
                    Text(
                        text = aboutText,
                        fontSize = 13.sp,
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                    )
                },
            )
        }
    }
}

@Composable
private fun Header(
    title: String,
    found: Int,
    total: Int,
    bonus: Int,
    finished: Boolean,
    onAbout: () -> Unit,
) {
    Box(modifier = Modifier.fillMaxWidth()) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = title,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color(Palette.OnBackground),
            )
            Text(
                text = if (finished) "Рівень пройдено" else "$found з $total слів · бонусних: $bonus",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color(Palette.Accent),
            )
        }
        Text(
            text = "ⓘ",
            fontSize = 18.sp,
            color = Color(Palette.Muted),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .clickable(onClick = onAbout)
                .padding(8.dp),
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
                                            color = Color(
                                                if (shown) Palette.CellPlaced else Palette.CellEmpty,
                                            ),
                                            shape = RoundedCornerShape(7.dp),
                                        )
                                        .border(
                                            width = if (shown) 0.dp else 1.dp,
                                            color = Color(Palette.CellEmptyBorder),
                                            shape = RoundedCornerShape(7.dp),
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (shown) {
                                        Text(
                                            text = letter,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(Palette.OnCellPlaced),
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
 *
 * A line is drawn through the letters already picked, and on to the finger, so the path being
 * traced is visible. It disappears with the word: on submit, on cancel, and when the finger lifts.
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
        val key = diameter / 4.0f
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
        var finger by remember { mutableStateOf<Offset?>(null) }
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
                        onDragStart = { position ->
                            finger = position
                            letterAt(position)?.let(onSelect)
                        },
                        onDrag = { change, _ ->
                            finger = change.position
                            letterAt(change.position)?.let(onExtend)
                        },
                        onDragEnd = {
                            finger = null
                            onRelease()
                        },
                        onDragCancel = {
                            finger = null
                            onRelease()
                        },
                    )
                },
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                if (selection.isEmpty()) return@Canvas
                val points = selection.map { index ->
                    Offset(centers[index].x.dp.toPx(), centers[index].y.dp.toPx())
                }
                val stroke = 9.dp.toPx()
                val trail = Color(Palette.Trail)
                for (index in 0 until points.size - 1) {
                    drawLine(
                        color = trail,
                        start = points[index],
                        end = points[index + 1],
                        strokeWidth = stroke,
                        cap = StrokeCap.Round,
                    )
                }
                finger?.let { position ->
                    drawLine(
                        color = trail,
                        start = points.last(),
                        end = position,
                        strokeWidth = stroke,
                        cap = StrokeCap.Round,
                    )
                }
            }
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
                            color = Color(if (chosen) Palette.SelectedKey else Palette.Key),
                            shape = CircleShape,
                        )
                        .border(
                            width = 2.dp,
                            color = Color(
                                if (chosen) Palette.SelectedKey else Palette.KeyBorder,
                            ),
                            shape = CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = letters[index],
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(if (chosen) Palette.OnSelectedKey else Palette.OnKey),
                    )
                }
            }
        }
    }
}
