package com.perso.callrecorder

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private val basePermissions = arrayOf(
        Manifest.permission.RECORD_AUDIO,
        Manifest.permission.READ_PHONE_STATE,
        Manifest.permission.MODIFY_AUDIO_SETTINGS
    )

    private lateinit var tvStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvStatus = findViewById(R.id.tvStatus)

        findViewById<Button>(R.id.btnGrantPermissions).setOnClickListener {
            requestNeededPermissions()
        }

        findViewById<Button>(R.id.btnOpenFolder).setOnClickListener {
            openRecordingsFolder()
        }

        updateStatus()
        requestNeededPermissions()
    }

    override fun onResume() {
        super.onResume()
        updateStatus()
    }

    private fun missingPermissions(): List<String> {
        val all = basePermissions.toMutableList()
        if (Build.VERSION.SDK_INT >= 33) {
            all.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        return all.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
    }

    private fun requestNeededPermissions() {
        val missing = missingPermissions()
        if (missing.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, missing.toTypedArray(), 100)
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        updateStatus()
    }

    private fun updateStatus() {
        tvStatus.text = if (missingPermissions().isEmpty()) {
            "Autorisations accordées. L'enregistrement démarre automatiquement à chaque appel."
        } else {
            "Autorisations manquantes : appuyez sur le bouton ci-dessous."
        }
    }

    private fun openRecordingsFolder() {
        val dir = getExternalFilesDir(Environment.DIRECTORY_MUSIC)
        Toast.makeText(
            this,
            "Enregistrements stockés dans : ${dir?.absolutePath}",
            Toast.LENGTH_LONG
        ).show()
    }
}
