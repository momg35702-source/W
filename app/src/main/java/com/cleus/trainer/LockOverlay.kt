package com.cleus.trainer

import android.accessibilityservice.AccessibilityService
import android.graphics.PixelFormat
import android.os.Build
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager

/**
 * Full-screen consuming overlay that swallows the device owner's touch.
 * Injected taps (dispatchGesture) bypass it because they enter the input
 * pipeline above the window layer. Created and removed by Lock.
 */
internal class LockOverlay(private val svc: AccessibilityService) {
    private var wm: WindowManager? = null
    private var view: View? = null

    fun attach() {
        if (Build.VERSION.SDK_INT < 22 || view != null) return
        wm = svc.getSystemService(WindowManager::class.java) ?: return
        val v = View(svc)
        v.setBackgroundColor(0x00000000)
        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.LEFT }

        v.setOnTouchListener { _, ev ->
            if (ev.action == MotionEvent.ACTION_UP) {
                // Bypass rules handled by the service: PIN pads still get the tap.
                svc.handleOverlayTap(ev.x, ev.y)
            }
            true // consume: user finger captured while armed
        }
        wm?.addView(v, lp)
        view = v
    }

    fun detach() {
        view?.let { wm?.removeView(it) }
        view = null
    }
}
