package com.softserveacademy.digitclassifier.ui

import android.graphics.Bitmap
import android.graphics.Paint
import android.graphics.Path
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.util.fastForEach
import androidx.core.graphics.createBitmap
import androidx.lifecycle.ViewModel
import com.softserveacademy.digitclassifier.DigitClassifier
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class DrawingState(
    val currentPath: PathData? = null,
    val paths: List<PathData> = emptyList(),
    val predictedDigit: String? = null
)

data class PathData(
    val id: String,
    val color: Color = Color.White,
    val path: List<Offset>
)

sealed interface DrawingAction {
    data class OnNewPathStart(val offset: Offset): DrawingAction
    data class OnDraw(val offset: Offset): DrawingAction
    data object OnPathEnd: DrawingAction
    data object OnClearCanvas: DrawingAction
}

class DrawingViewModel(
    private val digitClassifier: DigitClassifier
) : ViewModel() {
    private val _state = MutableStateFlow(DrawingState())
    val state: StateFlow<DrawingState> = _state.asStateFlow()

    suspend fun onAction(action: DrawingAction, width: Int = 0, height: Int = 0) {
        when (action) {
            DrawingAction.OnClearCanvas -> onClearCanvasClick()
            is DrawingAction.OnDraw -> onDraw(action.offset)
            is DrawingAction.OnNewPathStart -> onNewPathStart(action.offset)
            DrawingAction.OnPathEnd -> onPathEnd(width, height)
        }
    }

    private suspend fun onPathEnd(width: Int, height: Int) {
        val currentPathData = state.value.currentPath ?: return
        val newPaths = state.value.paths + currentPathData

        _state.update { it.copy(
            currentPath = null,
            paths = newPaths
        ) }

        // We need to convert the paths, to a BitMap
        val bitmap = convertPathsToBitmap(newPaths, width, height)

        try {
            val classifiedDigit = digitClassifier.classifyAsync(bitmap)

            _state.update { it.copy(
                predictedDigit = classifiedDigit
            ) }

        } catch (e: Exception) {
            _state.update { it.copy(
                predictedDigit = null
            ) }
        }
    }


    private fun onDraw(offset: Offset) {
        val currentPathData = state.value.currentPath ?: return

        _state.update {
            it.copy(
                currentPath = currentPathData.copy(
                    path = currentPathData.path + offset
                )
            )
        }
    }

    private fun onNewPathStart(offset: Offset) {
        _state.update { it.copy(
            currentPath = PathData(
                id = System.currentTimeMillis().toString(),
                color = Color.White,
                path = listOf(offset)
            ),
            predictedDigit = null
        ) }
    }

    private fun onClearCanvasClick() {
        _state.update { it.copy(
            currentPath = null,
            paths = emptyList(),
            predictedDigit = null
        ) }
    }

    fun convertPathsToBitmap(paths: List<PathData>, width: Int, height: Int): Bitmap {
        val modelInputWidth = DigitClassifier.INPUT_WIDTH
        val modelInputHeight = DigitClassifier.INPUT_HEIGHT

        val bitmap = createBitmap(modelInputWidth, modelInputHeight)

        val canvas = android.graphics.Canvas(bitmap)
        canvas.drawColor(Color.Black.toArgb())

        val scaleX = modelInputWidth / width.toFloat()
        val scaleY = modelInputHeight / height.toFloat()

        val scaledStrokeWith = 2.5f

        val paint = Paint().apply {
            color = Color.White.toArgb()
            style = Paint.Style.STROKE
            strokeWidth = scaledStrokeWith
            isAntiAlias = true
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }

        paths.fastForEach { pathData ->
            if (pathData.path.size > 1) {
                val nativePath = Path().apply {
                    moveTo(pathData.path.first().x * scaleX, pathData.path.first().y * scaleY)

                    for (i in 1 until pathData.path.size) {
                        lineTo(pathData.path[i].x * scaleX, pathData.path[i].y * scaleY)
                    }
                }

                canvas.drawPath(nativePath, paint)
            }
        }

        return bitmap
    }

}