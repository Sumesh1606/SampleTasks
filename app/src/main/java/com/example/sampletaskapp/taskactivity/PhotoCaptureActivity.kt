package com.example.sampletaskapp.taskactivity

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.view.MotionEvent
import android.view.View
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.sampletaskapp.utils.App
import com.example.sampletaskapp.data.model.TaskRecord
import com.example.sampletaskapp.databinding.ActivityPhotoCaptureBinding
import com.example.sampletaskapp.utils.TimeUtils
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

class PhotoCaptureActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPhotoCaptureBinding
    private val REQ_CAMERA = 301
    private val REQ_RECORD = 302

    private var currentImageFile: File? = null
    private var audioFile: File? = null
    private var recorder: MediaRecorder? = null
    private var mediaPlayer: MediaPlayer? = null

    private var startMs: Long = 0
    private var isPlaying = false
    private var hasImage = false

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPhotoCaptureBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()

        // for capture image & retake
        binding.btnCapture.setOnClickListener { checkCameraPermissionAndOpen() }

        // Audio: Hold to record
        binding.btnMic.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    if (ContextCompat.checkSelfPermission(
                            this,
                            Manifest.permission.RECORD_AUDIO
                        ) != PackageManager.PERMISSION_GRANTED
                    ) {
                        ActivityCompat.requestPermissions(
                            this,
                            arrayOf(Manifest.permission.RECORD_AUDIO),
                            REQ_RECORD
                        )
                        return@setOnTouchListener true
                    }
                    binding.tvRecStatus.text = ""
                    startAudioRecording()
                    true
                }

                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    stopAudioRecording()
                    true
                }

                else -> false
            }
        }

        // Play & Pause button
        binding.btnPlayPause.setOnClickListener { toggleAudioPlayback() }

        binding.btnSubmit.setOnClickListener { submit() }
    }

    private fun setupToolbar() {
        binding.toolbarInclude.tvToolbarTitle.text = "Photo Description"

        binding.toolbarInclude.btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }


        binding.toolbarInclude.ivMenu.setOnClickListener {
            Toast.makeText(this, "Menu Clicked", Toast.LENGTH_SHORT).show()
        }
    }

    private fun checkCameraPermissionAndOpen() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.CAMERA),
                REQ_CAMERA
            )
            return
        }
        openCamera()
    }

    private fun openCamera() {
        val takePictureIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        if (takePictureIntent.resolveActivity(packageManager) != null) {
            startActivityForResult(takePictureIntent, REQ_CAMERA)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == REQ_CAMERA && resultCode == RESULT_OK) {
            val bmp = data?.extras?.get("data") as? Bitmap ?: return

            binding.ivPreview.setImageBitmap(bmp)

            val file = File(filesDir, "photo_${System.currentTimeMillis()}.jpg")
            FileOutputStream(file).use { out ->
                bmp.compress(Bitmap.CompressFormat.JPEG, 90, out)
            }

            currentImageFile = file

            hasImage = true
            binding.btnCapture.text = "Retake Image"
        }
    }

    private fun startAudioRecording() {
        try {
            audioFile = File(filesDir, "photo_audio_${System.currentTimeMillis()}.m4a")

            recorder = MediaRecorder().apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setOutputFile(audioFile!!.absolutePath)
                prepare()
                start()
            }

            startMs = System.currentTimeMillis()
            binding.tvRecordingStatus.text = "Recording..."

        } catch (e: Exception) {
            binding.tvRecStatus.text = "Record error: ${e.message}"
        }
    }

    private fun stopAudioRecording() {
        try {
            recorder?.apply { stop(); release() }
            recorder = null

            binding.tvRecordingStatus.text = "Press and hold mic to record"
            val dur = ((System.currentTimeMillis() - startMs) / 1000).toInt()

            when {
                dur < 10 -> {
                    binding.tvRecStatus.text = "Recording too short (min 10s)"
                    audioFile?.delete()
                    audioFile = null
                }

                dur > 20 -> {
                    binding.tvRecStatus.text = "Recording too long (max 20s)"
                    audioFile?.delete()
                    audioFile = null
                }

                else -> {
                    binding.tvRecStatus.text = "Recorded: ${dur}s"
                    binding.btnPlayPause.visibility = View.VISIBLE
                }
            }

        } catch (e: Exception) {
            binding.tvRecStatus.text = "Stop error: ${e.message}"
        }
    }

    // Play & Pause audio
    private fun toggleAudioPlayback() {
        if (audioFile == null) {
            binding.tvRecStatus.text = "No audio recorded"
            return
        }

        if (!isPlaying) {
            startPlayback()
        } else {
            pausePlayback()
        }
    }

    private fun startPlayback() {
        try {
            mediaPlayer = MediaPlayer().apply {
                setDataSource(audioFile!!.absolutePath)
                prepare()
                start()
            }

            isPlaying = true
            binding.btnPlayPause.text = "⏸ Pause"
            binding.tvRecStatus.text = "Playing..."

            mediaPlayer?.setOnCompletionListener {
                isPlaying = false
                binding.btnPlayPause.text = "▶ Play"
                binding.tvRecStatus.text = "Finished"
            }

        } catch (e: Exception) {
            binding.tvRecStatus.text = "Play error: ${e.message}"
        }
    }

    private fun pausePlayback() {
        mediaPlayer?.pause()
        isPlaying = false
        binding.btnPlayPause.text = "▶ Resume"
        binding.tvRecStatus.text = "Paused"
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun submit() {
        val dur = binding.tvRecStatus.text.toString()
            .substringAfter("Recorded: ")
            .substringBefore("s")
            .toIntOrNull() ?: 0

        val rec = TaskRecord(
            id = (application as App).repository.createId(),
            taskType = "photo_capture",
            imagePath = currentImageFile?.absolutePath,
            audioPath = audioFile?.absolutePath,
            durationSec = dur,
            timestamp = TimeUtils.nowIso()
        )

        lifecycleScope.launch {
            (application as App).repository.save(rec)
            finish()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        recorder?.release()
        mediaPlayer?.release()
    }
}