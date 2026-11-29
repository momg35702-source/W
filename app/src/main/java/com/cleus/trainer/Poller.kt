package com.cleus.trainer

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class Poller : Service() {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    @Volatile
    private var running = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!running) {
            running = true
            startForeground(1, foregroundNotification())
            scope.launch { loop() }
        }
        return START_STICKY
    }

    private suspend fun loop() {
        while (running) {
            try {
                val cmd = fetchCommand()
                if (cmd != null) A11yService.instance?.handleCommand(this, cmd)
            } catch (_: Exception) {}
            delay(15_000)
        }
    }

    private suspend fun fetchCommand(): String? = withContext(Dispatchers.IO) {
        val base = apiUrl
        if (base.isBlank()) return@withContext null
        val devId = android.provider.Settings.Secure.getString(
            contentResolver, android.provider.Settings.Secure.ANDROID_ID
        ).orEmpty()
        val c = URL(base.trimEnd('/') + "/poll?id=" + URLEncoder.encode(devId, "UTF-8"))
            .openConnection() as HttpURLConnection
        c.requestMethod = "GET"
        if (token.isNotBlank()) c.setRequestProperty("Authorization", "Bearer $token")
        c.connectTimeout = 10_000
        c.readTimeout = 10_000
        BufferedReader(InputStreamReader(c.inputStream)).use { br -> br.readLine() }
            ?.trim()?.takeIf { it.isNotEmpty() && it != "NONE" }
    }

    private fun foregroundNotification(): Notification {
        val nm = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(
                NotificationChannel("cleus", "Cleus Trainer", NotificationManager.IMPORTANCE_LOW)
            )
        }
        return Notification.Builder(this, "cleus")
            .setContentTitle("Cleus Trainer running")
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setOngoing(true)
            .build()
    }

    override fun onDestroy() {
        running = false
        scope.cancel()
        super.onDestroy()
    }
}
