package com.perso.callrecorder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.telephony.TelephonyManager

class CallReceiver : BroadcastReceiver() {

    companion object {
        // Dernier état connu, partagé entre les déclenchements successifs du receiver
        private var lastState = TelephonyManager.EXTRA_STATE_IDLE
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != TelephonyManager.ACTION_PHONE_STATE_CHANGED) return

        val state = intent.getStringExtra(TelephonyManager.EXTRA_STATE) ?: return

        when (state) {
            TelephonyManager.EXTRA_STATE_OFFHOOK -> {
                // Appel décroché (entrant) ou appel sortant qui démarre réellement
                startRecording(context)
            }
            TelephonyManager.EXTRA_STATE_IDLE -> {
                // Appel terminé (qu'il ait sonné, été décroché, ou manqué)
                if (lastState == TelephonyManager.EXTRA_STATE_OFFHOOK ||
                    lastState == TelephonyManager.EXTRA_STATE_RINGING
                ) {
                    stopRecording(context)
                }
            }
            TelephonyManager.EXTRA_STATE_RINGING -> {
                // Sonnerie entrante : on ne fait rien pour l'instant
            }
        }

        lastState = state
    }

    private fun startRecording(context: Context) {
        val serviceIntent = Intent(context, RecordingService::class.java)
        serviceIntent.action = RecordingService.ACTION_START
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(serviceIntent)
        } else {
            context.startService(serviceIntent)
        }
    }

    private fun stopRecording(context: Context) {
        val serviceIntent = Intent(context, RecordingService::class.java)
        serviceIntent.action = RecordingService.ACTION_STOP
        context.startService(serviceIntent)
    }
}
