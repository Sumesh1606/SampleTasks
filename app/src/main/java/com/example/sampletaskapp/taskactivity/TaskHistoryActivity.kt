package com.example.sampletaskapp.taskactivity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.sampletaskapp.utils.App
import com.example.sampletaskapp.adapter.HistoryAdapter
import com.example.sampletaskapp.databinding.ActivityTaskHistoryBinding

class TaskHistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTaskHistoryBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTaskHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        loadHistory()
    }

    private fun setupToolbar() {
        binding.toolbarInclude.tvToolbarTitle.text = "Task History"

        binding.toolbarInclude.btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun loadHistory() {
        val repo = (application as App).repository
        val list = repo.getAll()

        binding.tvTotalTasks.text = list.size.toString()

        val totalSec = list.sumOf { it.durationSec }
        binding.tvTotalDuration.text = "${totalSec / 60}m ${totalSec % 60}s"


        binding.rvTasks.layoutManager = LinearLayoutManager(this)
        binding.rvTasks.adapter = HistoryAdapter(list)
    }
}