package com.perso.callrecorder

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.media.AudioManager
import android.media.MediaRecorder
import android.os.Build
import android.os.Environment
import android.os.IBinder
import androidx.core.app.NotificationCompat
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class RecordingService : Service() {

    companion object {
        const val ACTION_START = "com.perso.callrecorder.action.START"
        const val ACTION_STOP = "com.perso.callrecorder.action.STOP"
        private const val CHANNEL_ID = "call_recording_channel"
        private const val NOTIF_ID = 42
    }

    private var recorder: MediaRecorder? = null
    private var audioManager: AudioManager? = null
    private var wasSpeakerOn = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> startRecording()
            ACTION_STOP -> stopRecording()
        }
        return START_NOT_STICKY
    }

    private fun startRecording() {
        if (recorder != null) return // déjà en cours

        createNotificationChannel()
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Enregistrement d'appel en cours")
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setOngoing(true)
            .build()
        startForeground(NOTIF_ID, notification)

        // Active le haut-parleur pour mieux capter la voix du correspondant
        audioManager = getSystemService(AUDIO_SERVICE) as AudioManager
        wasSpeakerOn = audioManager?.isSpeakerphoneOn ?: false
        audioManager?.mode = AudioManager.MODE_IN_CALL
        audioManager?.isSpeakerphoneOn = true

        val outFile = outputFile()
        try {
            recorder = MediaRecorder().apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(128000)
                setAudioSamplingRate(44100)
                setOutputFile(outFile.absolutePath)
                prepare()
                start()
            }
        } catch (e: Exception) {
            recorder?.release()
            recorder = null
        }
    }

    private fun stopRecording() {
        try {
            recorder?.stop()
        } catch (_: Exception) {
            // L'appel a pu être trop court pour produire un fichier valide
        } finally {
            recorder?.release()
            recorder = null
        }

        audioManager?.isSpeakerphoneOn = wasSpeakerOn
        audioManager?.mode = AudioManager.MODE_NORMAL

        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun outputFile(): File {
        val dir = getExternalFilesDir(Environment.DIRECTORY_MUSIC) ?: filesDir
        if (!dir.exists()) dir.mkdirs()
        val timestamp = SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.getDefault()).format(Date())
        return File(dir, "appel_$timestamp.m4a")
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Enregistrement d'appels",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }
}
