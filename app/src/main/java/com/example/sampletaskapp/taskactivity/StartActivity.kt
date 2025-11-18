package com.example.sampletaskapp.taskactivity

import android.content.Intent
import android.os.Bundle
import android.text.Spannable
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.sampletaskapp.R
import com.example.sampletaskapp.databinding.ActivityStartBinding

class StartActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStartBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStartBinding.inflate(layoutInflater)
        setContentView(binding.root)

        startHeading()
        setToolbar()

        binding.btnStartSampleTask.setOnClickListener {
            startActivity(Intent(this, NoiseTestActivity::class.java))
        }
    }

    private fun setToolbar() {
        val tb = binding.toolbarInclude

        tb.tvToolbarTitle.text = "Sample Task"
        tb.btnBack.visibility = View.GONE
        tb.ivMenu.visibility = View.GONE
    }

    private fun startHeading() {
        val fullText = "Lets Start with a\nSample Task\nfor practice!"
        val spannable = SpannableString(fullText)

        val target = "Sample Task"
        val startIndex = fullText.indexOf(target)
        val endIndex = startIndex + target.length

        spannable.setSpan(
            ForegroundColorSpan(ContextCompat.getColor(this, R.color.primaryBlue)),
            startIndex,
            endIndex,
            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        binding.tvHeading.text = spannable
    }
}