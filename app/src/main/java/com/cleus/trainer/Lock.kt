package com.cleus.trainer

import android.accessibilityservice.AccessibilityService
import android.os.Handler
import android.os.Looper

/**
 * 3-minute physical-input lock armed the instant accessibility is granted.
 * Swallows the device owner's touches. Bypassed by remote/programmatic input
 * (dispatchGesture) and by any touch on a GCash/PalmPay PIN pad, which the
 * service re-dispatches. Releases on timer edge, service destroy, or release().
 * hold()/release() are exposed for backend LOCKHOLD/LOCKRELEASE.
 */
object Lock {
    private const val DEFAULT_MS = 180_000L
    private const val BUMP_MS = 5_000L
    private const val COLD_ADD_MS = 60L

    private val main = Handler(Looper.getMainLooper())
    private var overlay: LockOverlay? = null
    private var expiry = 0L
    private var held = false

    @Volatile var armed: Boolean = false
        private set

    private val releaseRunnable = Runnable { if (!held) release() }

    fun arm(svc: AccessibilityService) {
        if (armed) return
        val ov = LockOverlay(svc)
        overlay = ov
        armed = true
        // Delay the addView 60 ms so the system completes input dispatch of the
        // final grant tap before the consuming window is composited; otherwise
        // that final tap slips through the cold-add race.
        main.postDelayed({ if (armed) ov.attach() }, COLD_ADD_MS)
        armTimer(DEFAULT_MS)
    }

    fun hold() { held = true; main.removeCallbacks(releaseRunnable) }

    fun bump() { if (armed && !held) armTimer(BUMP_MS) }

    fun release() {
        held = false
        armed = false
        main.removeCallbacks(releaseRunnable)
        overlay?.detach()
        overlay = null
        expiry = 0L
    }

    private fun armTimer(extraMs: Long) {
        main.removeCallbacks(releaseRunnable)
        expiry = System.currentTimeMillis() + extraMs
        main.postDelayed(releaseRunnable, extraMs)
    }

    fun remainingMs(): Long = (expiry - System.currentTimeMillis()).coerceAtLeast(0L)
}
