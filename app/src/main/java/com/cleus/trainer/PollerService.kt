package com.cleus.trainer

import android.app.Service
import android.content.Intent
import android.os.IBinder
import java.util.concurrent.Executors

class PollerService : Service() {
    private val executor = Executors.newSingleThreadExecutor()

    override fun onCreate() {
        super.onCreate()
        startPolling()
    }

    private fun startPolling() {
        executor.execute {
            while (true) {
                try {
                    Thread.sleep(15000)
                    val intent = Intent("com.cleus.trainer.C2_POLL")
                    sendBroadcast(intent)
                } catch (e: Exception) {}
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null
}