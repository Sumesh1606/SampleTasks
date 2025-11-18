package com.example.sampletaskapp.taskactivity

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.view.View
import android.widget.SeekBar
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.sampletaskapp.utils.App
import com.example.sampletaskapp.R
import com.example.sampletaskapp.data.model.TaskRecord
import com.example.sampletaskapp.data.network.ApiClient
import com.example.sampletaskapp.databinding.ActivityTextReadingBinding
import com.example.sampletaskapp.utils.TimeUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

class TextReadingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTextReadingBinding
    private var recorder: MediaRecorder? = null
    private var audioFile: File? = null
    private var startMs: Long = 0

    private var mediaPlayer: MediaPlayer? = null
    private var handler = Handler(Looper.getMainLooper())

    private var progressJob: Job? = null

    private val REQ_RECORD = 201

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityTextReadingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()

        lifecycleScope.launch { loadPassageText() }

        // Hold-to-record
        binding.holderRecord.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    startMs = System.currentTimeMillis()

                    if (!hasPermission()) {
                        ActivityCompat.requestPermissions(
                            this,
                            arrayOf(Manifest.permission.RECORD_AUDIO),
                            REQ_RECORD
                        )
                        return@setOnTouchListener true
                    }

                    binding.tvRecordingStatus.text = "Recording..."
                    startRecording()
                    true
                }

                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    val pressDuration = System.currentTimeMillis() - startMs

                    // If user just tapped (less than 300ms) → NO RECORDING
                    if (pressDuration < 300) {
                        cancelRecOnSingleTap()
                        return@setOnTouchListener true
                    }

                    stopRecording()
                    true
                }

                else -> false
            }
        }

        binding.btnPlay.setOnClickListener {
            audioFile?.let { file ->
                togglePlay(file.absolutePath)
            }
        }

        setupAudioBar()

        binding.btnRecordAgain.setOnClickListener { resetRecording() }

        binding.cbNoBackground.setOnCheckedChangeListener { _, _ -> updateSubmitButton() }
        binding.cbNoMistake.setOnCheckedChangeListener { _, _ -> updateSubmitButton() }
        binding.cbHindi.setOnCheckedChangeListener { _, _ -> updateSubmitButton() }

        binding.btnSubmit.setOnClickListener { submit() }
    }

    private fun setupToolbar() {
        binding.toolbarInclude.tvToolbarTitle.text = "Recording Tasks"

        binding.toolbarInclude.btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding.toolbarInclude.ivMenu.setOnClickListener {
            Toast.makeText(this, "Menu clicked", Toast.LENGTH_SHORT).show()
        }
    }

    private suspend fun loadPassageText() {
        try {
            val response = ApiClient.api.getProducts()
            val product = response.products.random()
            binding.tvDescription.text = product.description

        } catch (e: Exception) {
            binding.tvDescription.text = "Failed to load text"
        }
    }

    private fun hasPermission(): Boolean =
        ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

    private fun startRecording() {
        try {
            audioFile = File(filesDir, "text_${System.currentTimeMillis()}.m4a")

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
            binding.tvError.visibility = View.GONE

        } catch (e: Exception) {
            binding.tvError.text = "Record failed: ${e.message}"
            binding.tvError.visibility = View.VISIBLE
        }
    }

    private fun cancelRecOnSingleTap() {
        recorder?.apply { release() }
        recorder = null

        audioFile?.delete()
        audioFile = null

        binding.tvRecordingStatus.text = "Press and hold mic to record"
        binding.tvError.visibility = View.GONE
    }


    private fun stopRecording() {
        try {
            recorder?.apply { stop(); release() }
            recorder = null

            binding.tvRecordingStatus.text = "Recording Stops"

            val durSec = ((System.currentTimeMillis() - startMs) / 1000).toInt()

            when {
                durSec < 10 -> {
                    binding.tvError.text = "Recording too short (min 10s)"
                    binding.tvError.visibility = View.VISIBLE
                    audioFile?.delete(); audioFile = null
                }

                durSec > 20 -> {
                    binding.tvError.text = "Recording too long (max 20s)"
                    binding.tvError.visibility = View.VISIBLE
                    audioFile?.delete(); audioFile = null
                }

                else -> {
                    binding.recordLayout.visibility = View.GONE
                    binding.submitLayout.visibility = View.VISIBLE
                    binding.tvRecordingStatus.text = "Recorded: ${durSec}s"
                    updateSubmitButton()
                }
            }

        } catch (e: Exception) {
            binding.tvError.text = "Stop failed: ${e.message}"
            binding.tvError.visibility = View.VISIBLE
        }
    }

    private fun resetRecording() {
        recorder?.release()
        recorder = null

        mediaPlayer?.release()
        mediaPlayer = null

        audioFile?.delete()
        audioFile = null

        binding.recordLayout.visibility = View.VISIBLE
        binding.submitLayout.visibility = View.GONE

        binding.tvRecordingStatus.text = "Press and hold mic to record"
        binding.tvError.visibility = View.GONE

        binding.cbNoBackground.isChecked = false
        binding.cbNoMistake.isChecked = false
        binding.cbHindi.isChecked = false

        binding.seekBar.progress = 0
        binding.tvDuration.text = "0:00"

        binding.btnSubmit.isEnabled = false
    }

    private fun updateSubmitButton() {
        binding.btnSubmit.isEnabled =
            audioFile != null &&
                    binding.cbNoBackground.isChecked &&
                    binding.cbNoMistake.isChecked &&
                    binding.cbHindi.isChecked
    }



    private fun setupAudioBar() {
        binding.seekBar.setOnSeekBarChangeListener(object :
            SeekBar.OnSeekBarChangeListener {

            override fun onProgressChanged(
                seekBar: SeekBar?,
                progress: Int,
                fromUser: Boolean
            ) {
                if (fromUser) mediaPlayer?.seekTo(progress)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    private fun togglePlay(path: String) {
        if (mediaPlayer == null) {
            startAudio(path)
        } else {
            if (mediaPlayer!!.isPlaying) pauseAudio()
            else resumeAudio()
        }
    }

    private fun startAudio(path: String) {
        mediaPlayer = MediaPlayer().apply {
            setDataSource(path)
            prepare()
            start()
        }

        binding.btnPlay.setImageResource(R.drawable.ic_pause)

        binding.seekBar.max = mediaPlayer!!.duration
        startSeekBarUpdater()

        mediaPlayer!!.setOnCompletionListener {
            binding.btnPlay.setImageResource(R.drawable.ic_play)
            binding.seekBar.progress = 0
            binding.tvDuration.text = "0:00"
            mediaPlayer = null
        }
    }

    private fun pauseAudio() {
        mediaPlayer?.pause()
        binding.btnPlay.setImageResource(R.drawable.ic_play)
    }

    private fun resumeAudio() {
        mediaPlayer?.start()
        binding.btnPlay.setImageResource(R.drawable.ic_pause)
        startSeekBarUpdater()
    }

    private fun startSeekBarUpdater() {
        progressJob?.cancel()

        progressJob = lifecycleScope.launch {
            while (mediaPlayer != null && mediaPlayer!!.isPlaying) {

                val pos = mediaPlayer!!.currentPosition
                binding.seekBar.progress = pos
                binding.tvDuration.text = formatTime(pos)

                delay(150)
            }
        }
    }

    private fun formatTime(ms: Int): String {
        val totalSec = ms / 1000
        val min = totalSec / 60
        val sec = totalSec % 60
        return String.format("%d:%02d", min, sec)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun submit() {
        val dur = binding.tvRecordingStatus.text
            .toString()
            .substringAfter("Recorded: ")
            .substringBefore("s")
            .toIntOrNull() ?: 0

        val record = TaskRecord(
            id = (application as App).repository.createId(),
            taskType = "text_reading",
            text = binding.tvDescription.text.toString(),
            audioPath = audioFile?.absolutePath,
            durationSec = dur,
            timestamp = TimeUtils.nowIso()
        )

        lifecycleScope.launch {
            (application as App).repository.save(record)
            finish()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        recorder?.release()
        mediaPlayer?.release()
        progressJob?.cancel()
    }
}