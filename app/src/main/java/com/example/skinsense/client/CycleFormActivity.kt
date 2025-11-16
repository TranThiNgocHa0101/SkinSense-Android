package com.example.skinsense.client;


import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.util.Log
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.skinsense.R
import java.io.File
import java.io.FileOutputStream

class CycleFormActivity : AppCompatActivity() {
    private var selectedImage: Uri? = null // Chỉ lưu 1 ảnh
    private val labels = listOf(
        "Da khô và bong tróc do nắng",
        "Da không đều màu, có dấu hiệu bất thường",
        "Mảng da dày, thâm sần",
        "Cục nhỏ dưới da, thường lành tính",
        "Nốt ruồi bình thường, không đáng lo. Bạn có thể theo dõi thêm",
        "Dạng ung thư da nghiêm trọng, cần khám ngay",
        "Mạch máu nổi dưới da, không nguy hiểm"
    )

    private val pickImageLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let {
                selectedImage = it // Lưu ảnh duy nhất
                showToast("Đã chọn ảnh: $it")
                updateImageCount()
                // Vô hiệu hóa nút chọn ảnh sau khi đã chọn 1 ảnh
                findViewById<Button>(R.id.uploadImageButton)?.isEnabled = false
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cycle_form)

        // Cập nhật số lượng ảnh ban đầu (0 vì chưa chọn ảnh)
        updateImageCount()

        // Thiết lập Spinner cho độ tuổi
        val ageSpinner = findViewById<Spinner>(R.id.ageSpinner)
        val ageOptions = arrayOf("<18", "18-25", "26-35", "36-50", ">50")
        val ageAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, ageOptions)
        ageAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        ageSpinner.adapter = ageAdapter

        // Thiết lập lựa chọn giới tính
        var selectedGender = ""
        val maleOption = findViewById<LinearLayout>(R.id.maleOption)
        val femaleOption = findViewById<LinearLayout>(R.id.femaleOption)

        maleOption.setOnClickListener {
            selectedGender = "Nam"
            maleOption.isSelected = true
            femaleOption.isSelected = false
        }
        femaleOption.setOnClickListener {
            selectedGender = "Nữ"
            maleOption.isSelected = false
            femaleOption.isSelected = true
        }

        // Nút chọn ảnh
        findViewById<Button>(R.id.uploadImageButton)?.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        // Nút quay lại
        findViewById<ImageView>(R.id.backButton).setOnClickListener {
            finish()
        }

        // Nút xác nhận
        findViewById<Button>(R.id.confirmButton).setOnClickListener {
            val gender = selectedGender
            val age = ageSpinner.selectedItem.toString()
            val location = findViewById<EditText>(R.id.cityInput).text.toString().trim()
            val budget = findViewById<EditText>(R.id.budgetInput).text.toString().trim()

            // Kiểm tra dữ liệu đầu vào
            if (gender.isEmpty()) {
                showToast("Vui lòng chọn giới tính!")
                return@setOnClickListener
            }
            if (location.isEmpty()) {
                showToast("Vui lòng nhập nơi sống!")
                return@setOnClickListener
            }
            if (budget.isEmpty()) {
                showToast("Vui lòng nhập số tiền chi cho skincare!")
                return@setOnClickListener
            }
            if (selectedImage == null) {
                showToast("Vui lòng chọn 1 ảnh!")
                return@setOnClickListener
            }

            // Tạo nội dung LaTeX
            val latexContent = generateLatexContent(
                gender = gender,
                age = age,
                location = location,
                budget = budget,
                imageCount = 1 // Chỉ có 1 ảnh
            )

            // Lưu file LaTeX và gửi đi
            try {
                val file = saveLatexToFile(latexContent)
                shareFile(file)
                showToast("Báo cáo đã được tạo và sẵn sàng gửi cho admin!")
                setResult(RESULT_OK)
                finish()
            } catch (e: Exception) {
                showToast("Lỗi khi tạo báo cáo: ${e.message}")
                Log.e("CycleFormActivity", "Lỗi: ${e.message}", e)
            }
        }
    }

    private fun updateImageCount() {
        val imageCountText = findViewById<TextView>(R.id.imageCountText)
        val count = if (selectedImage != null) 1 else 0
        imageCountText?.text = "Số ảnh đã chọn: $count"
    }

    // Hàm tạo nội dung LaTeX
    private fun generateLatexContent(
        gender: String,
        age: String,
        location: String,
        budget: String,
        imageCount: Int
    ): String {
        val latexContent = StringBuilder()
        latexContent.append(
            """

% Setting up the document class and basic configurations
\documentclass[a4paper,12pt]{article}
\usepackage[utf8]{inputenc}
\usepackage[T1]{fontenc}
\usepackage{geometry}
\geometry{a4paper, margin=1in}
\usepackage{xcolor}
\usepackage{titlesec}

% Configuring section title format
\titleformat{\section}[block]{\Large\bfseries}{\thesection}{1em}{}
\titleformat{\subsection}[block]{\large\bfseries}{\thesubsection}{1em}{}

% Setting up fonts (using Noto Serif for compatibility)
\usepackage{noto}

% Starting the document
\begin{document}

% Adding a title
\begin{center}
    {\LARGE\bfseries Báo cáo Chu trình Chăm sóc Da} \\
    \vspace{0.5cm}
    {\small Ngày gửi: May 20, 2025}
\end{center}

% Section for User Information
\section*{Thông tin Người dùng}
\begin{itemize}
    \item \textbf{Giới tính}: \texttt{$gender}
    \item \textbf{Độ tuổi}: \texttt{$age}
    \item \textbf{Nơi sống}: \texttt{$location}
    \item \textbf{Ngân sách (VND)}: \texttt{$budget}
\end{itemize}

% Section for Image Information
\section*{Thông tin Ảnh}
Số lượng ảnh đã tải lên: \texttt{$imageCount}

% Adding a footer
\vspace{1cm}
\begin{center}
    {\small Báo cáo được tạo bởi ứng dụng DACS3}
\end{center}

\end{document}
        """.trimIndent()
        )

        return latexContent.toString()
    }

    private fun saveLatexToFile(latexContent: String): File {
        val fileName = "cycle_report_${System.currentTimeMillis()}.tex"
        val file = File(getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), fileName)
        FileOutputStream(file).use { fos ->
            fos.write(latexContent.toByteArray(Charsets.UTF_8))
        }
        return file
    }

    private fun shareFile(file: File) {
        try {
            // Tạo URI an toàn bằng FileProvider
            val uri = androidx.core.content.FileProvider.getUriForFile(
                this,
                "com.bt.dacs3.fileprovider", // Phải khớp với authorities trong manifest
                file
            )

            // Tạo intent để chia sẻ
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/x-tex"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Báo cáo Chu trình Chăm sóc Da")
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Đây là báo cáo chu trình chăm sóc da từ ứng dụng DACS3."
                )
                // Cấp quyền cho ứng dụng khác truy cập URI
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(intent, "Gửi báo cáo cho admin"))
        } catch (e: Exception) {
            Log.e("CycleFormActivity", "Lỗi khi chia sẻ file: ${e.message}", e)
            showToast("Lỗi khi chia sẻ báo cáo: ${e.message}")
        }
    }

    private fun uriToBitmap(uri: Uri): Bitmap? {
        return try {
            val inputStream = contentResolver.openInputStream(uri)
            BitmapFactory.decodeStream(inputStream).also { inputStream?.close() }
        } catch (e: Exception) {
            Log.e("CycleFormActivity", "Lỗi khi tải ảnh từ URI $uri: ${e.message}", e)
            showToast("Lỗi tải ảnh: ${e.message}")
            null
        }
    }

    private fun showToast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
    }
}