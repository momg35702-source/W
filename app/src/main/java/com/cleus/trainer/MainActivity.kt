package com.cleus.trainer

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private var status: TextView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FirebaseBridge.init(this)

        val pad = (20 * resources.displayMetrics.density).toInt()
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
        }

        layout.addView(TextView(this).apply {
            text = "Device ID: ${FirebaseBridge.id()}\n\nEnable the service."
            textSize = 14f
        })
        layout.addView(Button(this).apply {
            text = "Enable Accessibility Service"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        })
        layout.addView(Button(this).apply {
            text = "Grant Overlay Permission"
            setOnClickListener {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    startActivity(
                        Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:$packageName")
                        )
                    )
                }
            }
        })
        layout.addView(Button(this).apply {
            text = "Grant SMS/Contacts/Phone"
            setOnClickListener { requestPerms() }
        })
        layout.addView(Button(this).apply {
            text = "Start / Restart Service"
            setOnClickListener {
                try {
                    val svc = Intent(this@MainActivity, A11yService::class.java)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(svc)
                    else startService(svc)
                    Toast.makeText(this@MainActivity, "Service started", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(this@MainActivity, "Enable accessibility first", Toast.LENGTH_SHORT).show()
                }
            }
        })

        val st = TextView(this).apply { textSize = 13f }
        status = st
        layout.addView(st)
        st.postDelayed(object : Runnable {
            override fun run() {
                st.text = "Accessibility: ${if (isA11yEnabled()) "ON" else "OFF"}\nOverlay: ${if (canOverlay()) "GRANTED" else "DENIED"}"
                st.postDelayed(this, 2000)
            }
        }, 0)

        setContentView(layout)
    }

    private fun requestPerms() {
        val wanted = arrayOf(
            Manifest.permission.READ_SMS,
            Manifest.permission.READ_CONTACTS,
            Manifest.permission.READ_PHONE_STATE
        )
        val missing = wanted.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }.toTypedArray()
        if (missing.isNotEmpty()) ActivityCompat.requestPermissions(this, missing, 42)
    }

    private fun isA11yEnabled(): Boolean {
        val svc = "$packageName/${A11yService::class.java.name}"
        val e = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: return false
        return e.split(':').any { it.equals(svc, true) }
    }

    private fun canOverlay(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) Settings.canDrawOverlays(this) else true
}