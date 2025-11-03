package com.softserveacademy.digitclassifier.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.util.fastForEach

private fun DrawScope.customDrawPath(
    path: List<Offset>,
    color: Color,
    thickness: Float = 10f
) {
    val newPath = Path().apply {
        if (path.isNotEmpty()) {
            moveTo(path.first().x, path.first().y)

            for (i in 1 until path.size) {
                lineTo(path[i].x, path[i].y)
            }
        }
    }

    drawPath(
        path = newPath,
        color = color,
        style = Stroke(
            width = thickness,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
    )
}

@Composable
fun DrawingCanvas(
    paths: List<PathData>,
    currentPath: PathData?,
    onAction: (DrawingAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Canvas(
        modifier = modifier
            .clipToBounds()
            .background(Color.Black)
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        // Wait pointer to come down
                        val down = awaitPointerEvent(PointerEventPass.Main)

                        // A pointer came down, get its ID and initial position
                        val pointerId = down.changes.first().id
                        val startOffset  = down.changes.first().position

                        onAction(DrawingAction.OnNewPathStart(startOffset))

                        // Wait for drag events
                        while(true) {
                            val event = awaitPointerEvent(PointerEventPass.Main)
                            val dragChange = event.changes.find { it.id == pointerId }

                            if ( dragChange == null || !dragChange.pressed) {
                                // The pointer was lifted or the gesture was cancelled
                                onAction(DrawingAction.OnPathEnd)
                                break
                            }

                            // The pointer is being dragged, send the new position
                            onAction(DrawingAction.OnDraw(dragChange.position))
                        }

                    }
                }
            }
    ) {
        paths.fastForEach { pathData ->
            customDrawPath(
                path = pathData.path,
                color = pathData.color,
            )
        }

        currentPath?.let { pathData ->
            customDrawPath(
                path = pathData.path,
                color = pathData.color,
            )
        }
    }
}