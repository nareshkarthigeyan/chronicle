package dev.naresh.chronicle.utils

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import java.io.File
import java.io.IOException

class AudioUtils(private val context: Context) {
    private var recorder: MediaRecorder? = null
    var player: MediaPlayer? = null
        private set
    
    fun startRecording(fileName: String): String? {
        val file = File(context.cacheDir, "$fileName.3gp")
        recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            MediaRecorder()
        }
        
        return try {
            recorder?.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP)
                setOutputFile(file.absolutePath)
                setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
                prepare()
                start()
            }
            file.absolutePath
        } catch (e: IOException) {
            null
        }
    }
    
    fun stopRecording() {
        recorder?.apply {
            stop()
            release()
        }
        recorder = null
    }

    fun getMaxAmplitude(): Int {
        return try {
            recorder?.maxAmplitude ?: 0
        } catch (e: Exception) {
            0
        }
    }
    
    fun startPlaying(filePath: String, onCompletion: () -> Unit) {
        if (player != null) {
            stopPlaying()
        }
        player = MediaPlayer().apply {
            try {
                setDataSource(filePath)
                prepare()
                start()
                setOnCompletionListener {
                    onCompletion()
                }
            } catch (e: IOException) {
                // handle error
            }
        }
    }
    
    fun stopPlaying() {
        player?.release()
        player = null
    }

    fun getDuration(filePath: String): Int {
        val tempPlayer = MediaPlayer()
        return try {
            tempPlayer.setDataSource(filePath)
            tempPlayer.prepare()
            val dur = tempPlayer.duration
            tempPlayer.release()
            dur
        } catch (e: Exception) {
            tempPlayer.release()
            0
        }
    }
}
