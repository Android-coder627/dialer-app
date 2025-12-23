package com.mytechbro.dialer.recording

import android.content.Context
import android.media.AudioManager
import android.media.MediaRecorder
import android.os.Build
import android.util.Log
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class CallRecorder(private val context: Context) {

    private var recorder: MediaRecorder? = null
    private var isRecording = false
    private var outputFile: File? = null

    private val audioManager =
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    /**
     * Start recording
     * @return true → recording started
     *         false → blocked or failed
     */
    fun start(): Boolean {
        if (isRecording) return true

        try {
            // 📁 Internal directory
            val dir = File(context.filesDir, "CallRecordings")
            if (!dir.exists()) dir.mkdirs()

            val time = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            outputFile = File(dir, "CALL_$time.m4a")

            recorder = MediaRecorder().apply {
                // 🔹 Audio source depending on OS version
                setAudioSource(
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
                        MediaRecorder.AudioSource.VOICE_COMMUNICATION
                    else
                        MediaRecorder.AudioSource.VOICE_CALL
                )

                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioSamplingRate(44100)
                setAudioEncodingBitRate(96000)
                setOutputFile(outputFile!!.absolutePath)

                prepare()
                start()
            }

            isRecording = true
            Log.d("CALL_REC", "Recording STARTED → ${outputFile!!.absolutePath}")
            return true

        } catch (e: Exception) {
            Log.e("CALL_REC", "Recording FAILED", e)
            stop()
            return false
        }
    }

    fun stop() {
        if (!isRecording) return

        try { recorder?.stop() } catch (_: Exception) {}
        try { recorder?.release() } catch (_: Exception) {}

        recorder = null
        isRecording = false
        audioManager.abandonAudioFocus(null)

        Log.d("CALL_REC", "Recording STOPPED → File size = ${outputFile?.length()} bytes")
    }

    fun getRecordedFilePath(): String? = outputFile?.absolutePath

    fun isRecording(): Boolean = isRecording
}
