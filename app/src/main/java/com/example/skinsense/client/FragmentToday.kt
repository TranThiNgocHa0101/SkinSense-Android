package com.example.skinsense.client;


import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.fragment.app.Fragment
import com.example.skinsense.R

class FragmentToday : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Gắn layout fragment_today.xml vào Fragment
        val view = inflater.inflate(R.layout.fragment_today, container, false)

        // Tìm LinearLayout có id là btnAnalysisAI trong XML
        val btnAnalysisAI = view.findViewById<LinearLayout>(R.id.btnAnalysisAI)

        // Gán sự kiện click để chuyển sang OnboardingActivity
        btnAnalysisAI.setOnClickListener {
            val intent = Intent(requireContext(), OnboardingActivity::class.java)
            startActivity(intent)
        }

        return view
    }
}
