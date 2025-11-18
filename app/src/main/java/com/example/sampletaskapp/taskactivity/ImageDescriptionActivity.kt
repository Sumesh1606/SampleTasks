package com.example.sampletaskapp.taskactivity

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.sampletaskapp.utils.App
import com.example.sampletaskapp.R
import com.example.sampletaskapp.data.model.Product
import com.example.sampletaskapp.data.model.ProductResponse
import com.example.sampletaskapp.data.model.TaskRecord
import com.example.sampletaskapp.data.network.ApiClient
import com.example.sampletaskapp.databinding.ActivityImageDescriptionBinding
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ImageDescriptionActivity : AppCompatActivity() {

    private lateinit var binding: ActivityImageDescriptionBinding
    private var recorder: MediaRecorder? = null
    private var player: MediaPlayer? = null
    private var audioFilePath: String? = null
    private var durationSeconds: Int = 0
    private var currentImageUrl: String? = null
    private var startTime: Long = 0L
    private var isPlaying = false
    private var pressStartTime: Long = 0

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) startRecording()
            else Toast.makeText(this, "Microphone permission denied", Toast.LENGTH_SHORT).show()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityImageDescriptionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupUI()
        fetchRandomProductImage()
    }

    private fun setupToolbar() {
        binding.toolbarInclude.tvToolbarTitle.text = "Image Description"

        binding.toolbarInclude.btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding.toolbarInclude.ivMenu.setOnClickListener {
            Toast.makeText(this, "Menu clicked", Toast.LENGTH_SHORT).show()
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun setupUI() {
        binding.btnMic.setOnTouchListener { _, event ->
            when (event.action) {

                MotionEvent.ACTION_DOWN -> {
                    pressStartTime = SystemClock.elapsedRealtime()
                    checkPermissionAndRecord()
                }

                MotionEvent.ACTION_UP -> {
                    val pressDuration = SystemClock.elapsedRealtime() - pressStartTime

                    if (pressDuration < 300) {
                        cancelRecOnSingleTap()
                        return@setOnTouchListener true
                    }

                    stopRecording()
                }
            }
            true
        }


        binding.btnPlay.setOnClickListener {
            playRecording()
        }

        binding.btnSubmit.setOnClickListener {
            submitTask()
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun checkPermissionAndRecord() {
        when {
            ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) ==
                    PackageManager.PERMISSION_GRANTED -> startRecording()
            else -> requestPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun startRecording() {
        val file = File(filesDir, "image_desc_${System.currentTimeMillis()}.mp3")
        audioFilePath = file.absolutePath

        recorder = MediaRecorder().apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setOutputFile(file)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            prepare()
            start()
        }

        startTime = SystemClock.elapsedRealtime()
        binding.tvRecordingStatus.text = "Recording..."
        binding.tvRecordingStatus.visibility = View.VISIBLE
    }

    private fun cancelRecOnSingleTap() {
        recorder?.apply { release() }
        recorder = null

        audioFilePath?.let { File(it).delete() }
        audioFilePath = null

        binding.tvRecordingStatus.text = "Press and hold mic to record"
        binding.layoutPlayback.visibility = View.GONE
    }


    private fun stopRecording() {
        try {
            recorder?.apply {
                stop()
                release()
            }
            recorder = null

            durationSeconds = ((SystemClock.elapsedRealtime() - startTime) / 1000).toInt()
            binding.tvRecordingStatus.text = "Recording saved: ${durationSeconds}s"
            binding.layoutPlayback.visibility = View.VISIBLE
            binding.tvDuration.text = "Duration: $durationSeconds s"

            if (durationSeconds in 10..20) {
                binding.btnSubmit.isEnabled = true
            } else {
                binding.btnSubmit.isEnabled = false
                Toast.makeText(
                    this,
                    "Recording should be between 10 and 20 seconds",
                    Toast.LENGTH_SHORT
                ).show()
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun playRecording() {
        if (audioFilePath == null) return

        if (!isPlaying) {
            if (player == null) {
                player = MediaPlayer().apply {
                    setDataSource(audioFilePath)
                    prepare()
                }
            }
            player?.start()
            binding.btnPlay.text = "⏸ Pause"
            isPlaying = true

            player?.setOnCompletionListener {
                binding.btnPlay.text = "▶ Play"
                isPlaying = false
                player?.release()
                player = null
            }
        } else {
            player?.pause()
            binding.btnPlay.text = "▶ Play"
            isPlaying = false
        }
    }


    private fun fetchRandomProductImage() {
        lifecycleScope.launch {
            try {
                val response: ProductResponse = ApiClient.api.getProducts()
                if (response.products.isNotEmpty()) {
                    val randomProduct: Product = response.products.random()
                    val imageUrl = randomProduct.thumbnail
                    currentImageUrl = imageUrl
                    Glide.with(this@ImageDescriptionActivity)
                        .load(imageUrl)
                        .placeholder(R.drawable.ic_launcher_foreground)
                        .error(R.drawable.ic_launcher_foreground)
                        .into(binding.ivTaskImage)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(
                    this@ImageDescriptionActivity,
                    "Failed to load image",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun submitTask() {
        if (audioFilePath == null || currentImageUrl == null) {
            Toast.makeText(this, "Record audio first", Toast.LENGTH_SHORT).show()
            return
        }

        val timestamp = SimpleDateFormat(
            "yyyy-MM-dd'T'HH:mm:ss",
            Locale.getDefault()
        ).format(Date())

        val record = TaskRecord(
            id = (application as App).repository.createId(),
            taskType = "image_description",
            imageUrl = currentImageUrl,
            audioPath = audioFilePath,
            durationSec = durationSeconds,
            timestamp = timestamp
        )

        lifecycleScope.launch {
            (application as App).repository.save(record)
            Toast.makeText(this@ImageDescriptionActivity, "Task saved!", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        recorder?.release()
        player?.release()
    }
}