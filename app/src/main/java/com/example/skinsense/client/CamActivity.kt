package com.example.skinsense.client;

import okhttp3.*
import org.json.JSONObject
import java.io.IOException

import android.content.ClipData
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.example.skinsense.R
import com.google.firebase.FirebaseApp
import kotlinx.coroutines.*
import java.io.ByteArrayOutputStream
import java.util.*

class CamActivity : AppCompatActivity() {
    private var tfliteModelHelper: TFLiteModelHelper? = null
    private val galleryLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                handleActivityResult(result.data)
            } else {
                showToast("Hủy chọn ảnh!")
                finish()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_camera)
        FirebaseApp.initializeApp(this)

        try {
            tfliteModelHelper = TFLiteModelHelper(this)
        } catch (e: Exception) {
            showToast("Lỗi khởi tạo mô hình TFLite: ${e.message}")
            finish()
            return
        }

        openGallery()
    }

    override fun onDestroy() {
        super.onDestroy()
        tfliteModelHelper?.close()
    }

    private fun openGallery() {
        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "image/*"
            putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
            putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("image/jpeg", "image/png"))
        }
        galleryLauncher.launch(intent)
    }

    private fun handleActivityResult(data: Intent?) {
        val clipData = data?.clipData
        if (clipData == null || clipData.itemCount != 7) {
            showToast("Vui lòng chọn đúng 7 ảnh (JPEG hoặc PNG)!")
            finish()
            return
        }

        CoroutineScope(Dispatchers.Main).launch {
            val bitmaps = mutableListOf<Bitmap>()
            try {
                for (i in 0 until clipData.itemCount) {
                    val uri = clipData.getItemAt(i).uri
                    val bitmap = withContext(Dispatchers.IO) { uriToBitmap(uri) }
                    bitmap?.let { bitmaps.add(it) }
                        ?: showToast("Không thể load ảnh: $uri")
                }

                if (bitmaps.isEmpty()) {
                    showToast("Không có ảnh nào được load!")
                    return@launch
                }

                val results = withContext(Dispatchers.IO) {
                    bitmaps.map { bitmap ->
                        tfliteModelHelper?.predict(bitmap)
                            ?: throw IllegalStateException("Mô hình TFLite chưa được khởi tạo")
                    }.toTypedArray()
                }

                showResults(results, clipData, bitmaps)

            } catch (e: Exception) {
                Log.e("CamActivity", "Lỗi xử lý ảnh: ${e.message}", e)
                showToast("Lỗi xử lý ảnh: ${e.message}")
            }
        }
    }

    private fun uriToBitmap(uri: Uri): Bitmap? {
        val mimeType = contentResolver.getType(uri)
        if (mimeType != null && !mimeType.startsWith("image/jpeg") && !mimeType.startsWith("image/png")) {
            showToast("Chỉ hỗ trợ ảnh JPEG hoặc PNG!")
            return null
        }

        try {
            contentResolver.openInputStream(uri)?.use { inputStream ->
                val header = ByteArray(12)
                inputStream.read(header, 0, 12)
                val headerString = String(header, Charsets.UTF_8)
                if (headerString.contains("ftypheic") || headerString.contains("ftypmif1")) {
                    showToast("Không hỗ trợ định dạng HEIC!")
                    return null
                }
            }
        } catch (e: Exception) {
            Log.e("CamActivity", "Lỗi kiểm tra header ảnh: ${e.message}", e)
        }

        return contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it)
        }
    }

    private fun showResults(results: Array<FloatArray>, clipData: ClipData, bitmaps: List<Bitmap>) {
        val labels = listOf(
            "Da khô và bong tróc do nắng",
            "Da không đều màu, có dấu hiệu bất thường",
            "Mảng da dày, thâm sần",
            "Cục nhỏ dưới da, thường lành tính",
            "Nốt ruồi bình thường, không đáng lo. Bạn có thể theo dõi thêm",
            "Dạng ung thư da nghiêm trọng, cần khám ngay",
            "Mạch máu nổi dưới da, không nguy hiểm"
        )

        findViewById<View>(R.id.imagesGroup)?.visibility = View.GONE
        findViewById<View>(R.id.headerC)?.visibility = View.GONE
        findViewById<View>(R.id.footerC)?.visibility = View.GONE

        val resultContainer = findViewById<View>(R.id.resultContainer)
        resultContainer.visibility = View.VISIBLE

        val scrollView = findViewById<ScrollView>(R.id.resultScrollView)
        val resultLayout = findViewById<LinearLayout>(R.id.resultsContainer)
        resultLayout.removeAllViews()

        scrollView.setBackgroundColor(Color.WHITE)
        resultLayout.setBackgroundColor(Color.WHITE)

        val predictions = results.mapIndexed { index, result ->
            val maxIndex = result.indices.maxByOrNull { result[it] } ?: 0
            val label = labels[maxIndex]
            val confidence = result[maxIndex]
            PredictionResult(index, listOf(label to confidence))
        }

        val selectedIndices = listOf(1, 3, 4)
        val selectedUris = selectedIndices.map { clipData.getItemAt(it).uri }
        val selectedResults = selectedIndices.map { results[it] }
        val selectedBitmaps = selectedIndices.map { bitmaps[it] }

        for (i in selectedIndices.indices) {
            val uri = selectedUris[i]

            val imageView = ImageView(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    990
                ).apply { bottomMargin = 8 }
                scaleType = ImageView.ScaleType.CENTER_CROP
            }

            Glide.with(this)
                .load(uri)
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .into(imageView)

            val resultText = TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = 24 }
                textSize = 16f
                setPadding(8, 8, 8, 8)
                setTextColor(Color.BLACK)

                text = buildString {
                    append("Ảnh ${i + 1}:\n")
                    selectedResults[i].forEachIndexed { index, value ->
                        val label = labels.getOrNull(index) ?: "Lớp $index"
                        append(" - $label: %.2f%%\n".format(value * 100))
                    }
                }
            }

            resultLayout.addView(imageView)
            resultLayout.addView(resultText)
        }

        val topIssues = summarizeSkinIssues(predictions)
        val topIssuesTextView = TextView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 24 }
            textSize = 16f
            setPadding(8, 8, 8, 8)
            setTextColor(Color.BLACK)
            text = buildString {
                append("🎯 Top 3 vấn đề nghiêm trọng nhất:\n")
                topIssues.forEachIndexed { index, (label, count) ->
                    append("${index + 1}. $label – xuất hiện ở $count ảnh\n")
                }
            }
        }
        resultLayout.addView(topIssuesTextView)

        // Đẩy ảnh và dữ liệu lên Firestore sau khi phân tích
        uploadImagesAndSaveResults(selectedBitmaps, selectedResults)

        findViewById<ImageView>(R.id.closeResultBtn).setOnClickListener {
            resultContainer.visibility = View.GONE
            findViewById<View>(R.id.imagesGroup)?.visibility = View.VISIBLE
            findViewById<View>(R.id.headerC)?.visibility = View.VISIBLE
            findViewById<View>(R.id.footerC)?.visibility = View.VISIBLE
        }

        findViewById<Button>(R.id.createCycleBtn).setOnClickListener {
            val intent = Intent(this, CycleFormActivity::class.java)
            intent.putExtra("selectedUris", selectedUris.map { it.toString() }.toTypedArray())
            intent.putExtra("selectedResults", selectedResults.toTypedArray())
            startActivity(intent)
        }
    }

    private fun uploadImagesAndSaveResults(bitmaps: List<Bitmap>, results: List<FloatArray>) {
        val db = FirebaseFirestore.getInstance()
        val labels = listOf(
            "Da khô và bong tróc do nắng",
            "Da không đều màu, có dấu hiệu bất thường",
            "Mảng da dày, thâm sần",
            "Cục nhỏ dưới da, thường lành tính",
            "Nốt ruồi bình thường, không đáng lo. Bạn có thể theo dõi thêm",
            "Dạng ung thư da nghiêm trọng, cần khám ngay",
            "Mạch máu nổi dưới da, không nguy hiểm"
        )

        val client = OkHttpClient()

        for (i in bitmaps.indices) {
            val bitmap = bitmaps[i]
            val result = results[i]
            val maxIndex = result.indices.maxByOrNull { result[it] } ?: 0
            val label = labels[maxIndex]
            val confidence = result[maxIndex]

            // Chuyển Bitmap sang base64
            val baos = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, baos)
            val imageBytes = baos.toByteArray()
            val base64Image = android.util.Base64.encodeToString(imageBytes, android.util.Base64.NO_WRAP)

            // Tạo request body form-url-encoded với file base64 và upload preset
            val formBody = FormBody.Builder()
                .add("file", "data:image/jpeg;base64,$base64Image")
                .add("upload_preset", "skinsense1") // upload_preset của bạn trên Cloudinary
                .build()

            val request = Request.Builder()
                .url( "https://api.cloudinary.com/v1_1/dgeoxxcjo/image/upload")
                .post(formBody)
                .build()

            client.newCall(request).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    Log.e("Upload", "Upload ảnh $i thất bại: ${e.message}")
                }

                override fun onResponse(call: Call, response: Response) {
                    if (response.isSuccessful) {
                        response.body?.string()?.let { bodyString ->
                            try {
                                val json = JSONObject(bodyString)
                                val imageUrl = json.getString("secure_url")

                                val doc = hashMapOf(
                                    "imageUrl" to imageUrl,
                                    "prediction" to label,
                                    "confidence" to confidence,
                                    "timestamp" to System.currentTimeMillis()
                                )
                                db.collection("analyzed_images").add(doc)
                                    .addOnSuccessListener {
                                        Log.d("Upload", "Lưu Firestore ảnh $i thành công")
                                    }
                                    .addOnFailureListener { e ->
                                        Log.e("Upload", "Lỗi lưu Firestore ảnh $i: ${e.message}")
                                    }

                            } catch (e: Exception) {
                                Log.e("Upload", "Parse JSON lỗi ảnh $i: ${e.message}")
                            }
                        }
                    } else {
                        Log.e("Upload", "Upload ảnh $i thất bại, code: ${response.code}, message: ${response.message}")
                    }
                }
            })
        }
    }
    data class PredictionResult(val imageIndex: Int, val topClasses: List<Pair<String, Float>>)

    private fun summarizeSkinIssues(predictions: List<PredictionResult>): List<Pair<String, Int>> {
        val issueCount = mutableMapOf<String, Int>()
        for (result in predictions) {
            val topIssue = result.topClasses.maxByOrNull { it.second }?.first
            if (topIssue != null) {
                issueCount[topIssue] = issueCount.getOrDefault(topIssue, 0) + 1
            }
        }
        return issueCount.entries.sortedByDescending { it.value }.take(3).map { it.toPair() }
    }

    private fun showToast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
    }
}
