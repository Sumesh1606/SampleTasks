package com.example.sampletaskapp.taskactivity

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.sampletaskapp.taskactivity.TaskSelectionActivity
import com.example.sampletaskapp.databinding.ActivityNoiseTestBinding
import java.util.Timer
import kotlin.concurrent.fixedRateTimer
import kotlin.random.Random

class NoiseTestActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNoiseTestBinding
    private var timerRef: Timer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNoiseTestBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupClicks()
    }

    private fun setupToolbar() {
        binding.toolbarInclude.tvToolbarTitle.text = "Sample Task"

        binding.toolbarInclude.btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }


        binding.toolbarInclude.ivMenu.setOnClickListener {
            Toast.makeText(this, "Menu Clicked", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupClicks() {
        binding.btnStartTest.setOnClickListener {
            startSensorsSimulation()
        }

        binding.btnContinue.setOnClickListener {
            startActivity(Intent(this, TaskSelectionActivity::class.java))
        }
    }

    private fun startSensorsSimulation() {
        binding.tvResult.visibility = View.GONE
        binding.btnContinue.visibility = View.GONE
        binding.tvDb.text = "0"

        val samples = mutableListOf<Int>()

        timerRef?.cancel()

        timerRef = fixedRateTimer(initialDelay = 0, period = 150) {
            runOnUiThread {
                val value = Random.Default.nextInt(0, 60)
                binding.tvDb.text = value.toString()
                samples.add(value)
            }

            if (samples.size >= 12) {
                cancel()
                runOnUiThread {
                    val avg = samples.sum() / samples.size
                    binding.tvResult.visibility = View.VISIBLE

                    if (avg < 40) {
                        binding.tvResult.text = "Good to proceed"
                        binding.btnContinue.visibility = View.VISIBLE
                        binding.btnStartTest.visibility = View.GONE
                    } else {
                        binding.tvResult.text = "Please move to a quieter place"
                        binding.btnContinue.visibility = View.GONE
                        binding.btnStartTest.visibility = View.VISIBLE
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        timerRef?.cancel()
    }
}