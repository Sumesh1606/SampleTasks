package com.example.sampletaskapp.taskactivity

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.sampletaskapp.databinding.ActivityTaskSelectionBinding

class TaskSelectionActivity : AppCompatActivity() {
    private lateinit var binding: ActivityTaskSelectionBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTaskSelectionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setToolbar()
        selectOptions()

    }

    private fun setToolbar() {
        binding.toolbarInclude.tvToolbarTitle.text = "Select Tasks"

        binding.toolbarInclude.btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding.toolbarInclude.ivMenu.setOnClickListener {
            Toast.makeText(this, "Menu not implemented", Toast.LENGTH_SHORT).show()
        }
    }

    private fun selectOptions(){
        binding.btnTextReading.setOnClickListener {
            startActivity(Intent(this, TextReadingActivity::class.java))
        }

        binding.btnImageDesc.setOnClickListener {
            startActivity(Intent(this, ImageDescriptionActivity::class.java))
        }

        binding.btnPhotoCapture.setOnClickListener {
            startActivity(Intent(this, PhotoCaptureActivity::class.java))
        }

        binding.btnHistory.setOnClickListener {
            startActivity(Intent(this, TaskHistoryActivity::class.java))
        }
    }
}