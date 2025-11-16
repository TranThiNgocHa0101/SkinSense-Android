package com.example.skinsense.client;


import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.util.Log
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel

class TFLiteModelHelper(context: Context) {
    private var interpreter: Interpreter

    init {
        val model = try {
            loadModelFile(context, "resnet18_dermamnist.tflite")
        } catch (e: Exception) {
            Log.e("TFLiteModel", "Lỗi khi tải file mô hình: ${e.message}")
            throw RuntimeException("Không thể tải file mô hình TFLite: ${e.message}", e)
        }

        try {
            interpreter = Interpreter(model)
            val inputShape = interpreter.getInputTensor(0).shape()
            Log.d("TFLiteModel", "Model input shape: ${inputShape.contentToString()}")
        } catch (e: Exception) {
            Log.e("TFLiteModel", "Lỗi khi khởi tạo Interpreter: ${e.message}")
            throw RuntimeException("Không thể khởi tạo mô hình TFLite: ${e.message}", e)
        }
    }

    private fun loadModelFile(context: Context, modelName: String): MappedByteBuffer {
        return try {
            val fileDescriptor = context.assets.openFd(modelName)
            val inputStream = FileInputStream(fileDescriptor.fileDescriptor)
            val fileChannel = inputStream.channel
            fileChannel.map(FileChannel.MapMode.READ_ONLY, fileDescriptor.startOffset, fileDescriptor.declaredLength).also {
                inputStream.close()
            }
        } catch (e: Exception) {
            Log.e("TFLiteModel", "Lỗi khi đọc file $modelName: ${e.message}")
            throw e
        }
    }

    private fun preprocessImage(bitmap: Bitmap): ByteBuffer {
        val resizedBitmap = Bitmap.createScaledBitmap(bitmap, 28, 28, true)
        val inputBuffer = ByteBuffer.allocateDirect(1 * 28 * 28 * 3 * 4).apply {
            order(ByteOrder.nativeOrder())
        }

        for (y in 0 until 28) {
            for (x in 0 until 28) {
                val pixel = resizedBitmap.getPixel(x, y)
                inputBuffer.putFloat(Color.red(pixel) / 255.0f)
                inputBuffer.putFloat(Color.green(pixel) / 255.0f)
                inputBuffer.putFloat(Color.blue(pixel) / 255.0f)
            }
        }
        inputBuffer.rewind()
        return inputBuffer
    }

    fun predict(bitmap: Bitmap): FloatArray {
        val input = preprocessImage(bitmap)
        val output = Array(1) { FloatArray(7) }
        try {
            interpreter.run(input, output)
        } catch (e: Exception) {
            Log.e("TFLiteModel", "Lỗi khi chạy mô hình: ${e.message}")
            throw e
        }
        return output[0]
    }

    fun close() {
        interpreter.close()
    }
}