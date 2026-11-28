package com.pocketdev.voicecall_reminder.util

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.util.Log
import java.io.File

class AudioRecordingHelper(private val context: Context) {

    companion object {
        private const val TAG = "AudioRecordingHelper"
    }

    private var recorder: MediaRecorder? = null
    private var player: MediaPlayer? = null
    var isRecording: Boolean = false
        private set
    var isPlaying: Boolean = false
        private set

    fun getVoiceNotesDir(): File {
        val dir = File(context.filesDir, "voice_memos")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun generateVoiceNoteFile(): File {
        return File(getVoiceNotesDir(), "memo_${System.currentTimeMillis()}.m4a")
    }

    fun startRecording(targetFile: File): Boolean {
        if (isRecording) return false
        stopPlayback()

        return try {
            recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(128000)
                setAudioSamplingRate(44100)
                setOutputFile(targetFile.absolutePath)
                prepare()
                start()
            }
            isRecording = true
            Log.d(TAG, "Started recording to ${targetFile.absolutePath}")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start recording", e)
            recorder?.release()
            recorder = null
            isRecording = false
            false
        }
    }

    fun stopRecording(): String? {
        if (!isRecording) return null
        return try {
            recorder?.apply {
                stop()
                release()
            }
            recorder = null
            isRecording = false
            Log.d(TAG, "Stopped recording successfully")
            "SUCCESS"
        } catch (e: Exception) {
            Log.e(TAG, "Error stopping recording", e)
            recorder?.release()
            recorder = null
            isRecording = false
            null
        }
    }

    fun startPlayback(filePath: String, onCompleted: () -> Unit): Boolean {
        stopPlayback()
        val file = File(filePath)
        if (!file.exists()) return false

        return try {
            player = MediaPlayer().apply {
                setDataSource(file.absolutePath)
                setOnCompletionListener {
                    this@AudioRecordingHelper.isPlaying = false
                    onCompleted()
                }
                prepare()
                start()
            }
            isPlaying = true
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to play audio memo", e)
            player?.release()
            player = null
            isPlaying = false
            false
        }
    }

    fun stopPlayback() {
        if (isPlaying || player != null) {
            try {
                if (player?.isPlaying == true) {
                    player?.stop()
                }
                player?.release()
            } catch (e: Exception) {
                Log.e(TAG, "Error stopping playback", e)
            } finally {
                player = null
                isPlaying = false
            }
        }
    }

    fun cleanup() {
        if (isRecording) {
            try {
                recorder?.release()
            } catch (_: Exception) {}
            recorder = null
            isRecording = false
        }
        stopPlayback()
    }
}
