package com.ganada.hangeul.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke as DrawStroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.ganada.hangeul.ink.Stroke
import com.ganada.hangeul.ui.theme.Ink
import com.ganada.hangeul.ui.theme.Line

/** Trazos capturados en el lienzo, listos para enviarse al reconocedor. */
class DrawingState {
    internal val strokes: SnapshotStateList<SnapshotStateList<Triple<Float, Float, Long>>> = mutableStateListOf()
    var size: IntSize = IntSize.Zero
        internal set

    val isEmpty: Boolean get() = strokes.isEmpty()
    fun snapshot(): List<Stroke> = strokes.map { it.toList() }
    fun clear() = strokes.clear()
    fun undo() { if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex) }
}

@Composable
fun rememberDrawingState() = remember { DrawingState() }

/**
 * Lienzo en blanco para escribir a mano. A propósito no tiene letra guía,
 * cuadrícula ni trazos punteados: el alumno escribe de memoria.
 */
@Composable
fun DrawingPad(state: DrawingState, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Box(
        modifier
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White)
            .border(2.dp, Line, RoundedCornerShape(24.dp))
            .onSizeChanged { state.size = it }
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown()
                    val stroke = mutableStateListOf(Triple(down.position.x, down.position.y, System.currentTimeMillis()))
                    state.strokes.add(stroke)
                    down.consume()
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) break
                        if (change.positionChange() != Offset.Zero) {
                            stroke.add(Triple(change.position.x, change.position.y, System.currentTimeMillis()))
                            change.consume()
                        }
                    }
                }
            },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val width = size.minDimension / 28f
            for (s in state.strokes) {
                if (s.isEmpty()) continue
                if (s.size == 1) {
                    drawCircle(Ink, width / 2, Offset(s[0].first, s[0].second))
                    continue
                }
                val path = Path().apply {
                    moveTo(s[0].first, s[0].second)
                    for (i in 1 until s.size) lineTo(s[i].first, s[i].second)
                }
                drawPath(path, Ink, style = DrawStroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
        }
    }
}
