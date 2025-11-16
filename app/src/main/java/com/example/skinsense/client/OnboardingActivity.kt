package com.example.skinsense.client;


import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.skinsense.R

class OnboardingActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Bước đầu tiên: hiển thị onboarding
        showOnboarding()
    }

    private fun showOnboarding() {
        setContentView(R.layout.activity_onboarding)

        // Tìm nút "Tôi đã hiểu" trong layout onboarding
        val understandButton = findViewById<Button>(R.id.startButton)
        understandButton.setOnClickListener {
            // Khi bấm vào nút, chuyển sang màn hình notice
            showNotice()
        }
    }

    private fun showNotice() {
        setContentView(R.layout.activity_notice)

        // Nếu bạn có nút tiếp tục trong activity_notice.xml, gán sự kiện ở đây
        val nextButton = findViewById<Button?>(R.id.understandButton) // Có thể null nếu chưa tạo
        nextButton.setOnClickListener {
            showCamera()
        }
    }
    private fun showCamera() {
        setContentView(R.layout.activity_camera)

        // (Tuỳ chọn) Xử lý nút trong layout camera nếu cần
        // val backButton = findViewById<Button>(R.id.backButton)
        // backButton.setOnClickListener { showNotice() }
    }
}
