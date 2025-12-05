package com.example.sleepstage

import android.content.Context
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.channels.FileChannel
import kotlin.math.roundToInt
import kotlin.math.sqrt

class SleepStageClassifier(context: Context) {
    private var interpreter: Interpreter

    companion object {
        private const val MODEL_NAME = "sleep_stage_model_int8.tflite"
        private const val INPUT_SIZE = 3000
        private const val OUTPUT_CLASSES = 5

        private const val INPUT_SCALE = 0.06708371f
        private const val INPUT_ZERO_POINT = -6
        private const val OUTPUT_SCALE = 0.00390625f
        private const val OUTPUT_ZERO_POINT = -128

        val CLASS_NAMES = arrayOf("W", "N1", "N2", "N3", "REM")
    }

    init {
        interpreter = Interpreter(loadModelFile(context))
    }

    @Throws(IOException::class)
    private fun loadModelFile(context: Context): ByteBuffer {
        val fileDescriptor = context.assets.openFd(MODEL_NAME)
        val inputStream = FileInputStream(fileDescriptor.fileDescriptor)
        val fileChannel = inputStream.channel
        val startOffset = fileDescriptor.startOffset
        val declaredLength = fileDescriptor.declaredLength
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength)
    }

    private fun preprocessAndQuantize(data: FloatArray): ByteBuffer {
        val mean = data.average().toFloat()
        val std = sqrt(data.map { (it - mean) * (it - mean) }.average().toFloat())
        val normalized = data.map { (it - mean) / std }
        val quantized = normalized.map {
            val scaled = (it / INPUT_SCALE + INPUT_ZERO_POINT).roundToInt()
            scaled.coerceIn(-128, 127).toByte()
        }

        val inputBuffer = ByteBuffer.allocateDirect(INPUT_SIZE).order(ByteOrder.nativeOrder())
        quantized.forEach { inputBuffer.put(it) }
        inputBuffer.rewind()
        return inputBuffer
    }

    private fun dequantize(outputBuffer: ByteBuffer): FloatArray {
        val rawOutput = ByteArray(OUTPUT_CLASSES)
        outputBuffer.get(rawOutput)
        return rawOutput.map { (it.toInt() - OUTPUT_ZERO_POINT) * OUTPUT_SCALE }.toFloatArray()
    }

    private fun predictEpoch(epochData: FloatArray): Int {
        val inputBuffer = preprocessAndQuantize(epochData)
        val outputBuffer = ByteBuffer.allocateDirect(OUTPUT_CLASSES).order(ByteOrder.nativeOrder())
        outputBuffer.rewind()

        interpreter.run(inputBuffer, outputBuffer)
        outputBuffer.rewind()

        val probabilities = dequantize(outputBuffer)
        return probabilities.indices.maxByOrNull { probabilities[it] } ?: -1
    }

    fun classifyFromCsvLines(lines: List<String>): List<String> {
        if (lines.isEmpty()) return emptyList()

        val header = lines.first()
        val hasLabel = header.lowercase().contains("label")

        val predictions = mutableListOf<String>()

        for (line in lines.drop(1)) {
            if (line.isBlank()) continue
            val values = line.split(",").mapNotNull { it.trim().toFloatOrNull() }.toFloatArray()
            val features = if (hasLabel) values.dropLast(1).toFloatArray() else values
            if (features.size != INPUT_SIZE) continue
            val predictedClass = predictEpoch(features)
            predictions.add(CLASS_NAMES.getOrElse(predictedClass) { "Unknown" })
        }

        return predictions
    }

    fun summarizeSleepStages(predictedStages: List<String>): List<String> {
        val summary = mutableListOf<String>()
        val intervalSize = 30 // 15 minutes = 30 epochs of 30 seconds
        val totalIntervals = predictedStages.size / intervalSize

        for (i in 0 until totalIntervals) {
            val intervalStages = predictedStages.subList(i * intervalSize, (i + 1) * intervalSize)
            val stageCounts = intervalStages.groupingBy { it }.eachCount()
            val dominantStage = stageCounts.maxByOrNull { it.value }?.key ?: "Unknown"
            summary.add("Interval ${i + 1}: $dominantStage")
        }

        return summary
    }

    fun calculateStageDurations(predictedStages: List<String>): Map<String, Int> {
        val stageCounts = predictedStages.groupingBy { it }.eachCount()
        val stageDurations = mutableMapOf<String, Int>()
        for ((stage, count) in stageCounts) {
            stageDurations[stage] = count * 30 // duration in seconds
        }
        return stageDurations
    }
}
