package com.softserveacademy.digitclassifier

import android.content.Context
import android.graphics.Bitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DigitClassifier(
    private val context: Context
) {
    // TODO: Instance Model and Image Processor


    fun classify(bitmap: Bitmap): String {
        // TODO: allocate Tensor and Process data with Model
        return ""
    }

    suspend fun classifyAsync(bitmap: Bitmap): String {
        // TODO: allocate Tensor and Process data with Model
        return withContext(Dispatchers.IO) {
            return@withContext ""
        }
    }

    fun close() {
        // model.close()
    }

    companion object {
        private const val MODEL_NAME = "mnist.tflite"
        const val INPUT_WIDTH = 28
        const val INPUT_HEIGHT = 28
    }
}