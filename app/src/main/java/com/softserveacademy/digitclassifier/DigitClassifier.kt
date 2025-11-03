package com.softserveacademy.digitclassifier

import android.content.Context
import android.graphics.Bitmap
import com.softserveacademy.digitclassifier.ml.Mnist
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.tensorflow.lite.DataType
import org.tensorflow.lite.support.common.ops.NormalizeOp
import org.tensorflow.lite.support.image.ImageProcessor
import org.tensorflow.lite.support.image.TensorImage
import org.tensorflow.lite.support.image.ops.ResizeOp
import org.tensorflow.lite.support.image.ops.TransformToGrayscaleOp

class DigitClassifier(
    private val context: Context
) {
    private var model: Mnist = Mnist.newInstance(context)
    private var inputImageProcessor: ImageProcessor = ImageProcessor.Builder()
        .add(ResizeOp(INPUT_HEIGHT, INPUT_WIDTH, ResizeOp.ResizeMethod.BILINEAR))
        .add(TransformToGrayscaleOp())
        .add(NormalizeOp(0.0f, 255.0f))
        .build()

    fun classify(bitmap: Bitmap): String {
        val tensorImage = TensorImage(DataType.FLOAT32)
        tensorImage.load(bitmap)
        val processedImage = inputImageProcessor.process(tensorImage)

        val outputs = model.process(processedImage.tensorBuffer)
        val outputFeature0 = outputs.outputFeature0AsTensorBuffer

        val probabilities = outputFeature0.floatArray
        val maxProbability = probabilities.maxOrNull()
        if (maxProbability == null) {
            return ""
        }
        val predictedDigit = probabilities.indexOfFirst(maxProbability::equals)
        return predictedDigit.toString()
    }

    suspend fun classifyAsync(bitmap: Bitmap): String {
        return withContext(Dispatchers.IO) {
            val tensorImage = TensorImage(DataType.FLOAT32)
            tensorImage.load(bitmap)
            val processedImage = inputImageProcessor.process(tensorImage)

            val outputs = model.process(processedImage.tensorBuffer)
            val outputFeature0 = outputs.outputFeature0AsTensorBuffer

            val probabilities = outputFeature0.floatArray
            val maxProbability = probabilities.maxOrNull() ?: return@withContext ""
            val predictedDigit = probabilities.indexOfFirst(maxProbability::equals)
            return@withContext predictedDigit.toString()
        }
    }

    fun close() {
        model.close()
    }

    companion object {
        private const val MODEL_NAME = "mnist.tflite"
        const val INPUT_WIDTH = 28
        const val INPUT_HEIGHT = 28
    }
}