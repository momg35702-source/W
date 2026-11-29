package com.cleus.trainer

import android.accessibilityservice.AccessibilityService
import android.graphics.PixelFormat
import android.os.Build
import android.view.Gravity
import android.view.View
import android.view.WindowManager

class OverlayWindow(private val svc: AccessibilityService) {
    private var wm: WindowManager? = null
    private var view: View? = null
    private var lp: WindowManager.LayoutParams? = null

    fun attach() {
        if (Build.VERSION.SDK_INT < 22 || view != null) return
        wm = svc.getSystemService(WindowManager::class.java) ?: return
        val v = View(svc)
        v.setBackgroundColor(0x00000000)
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.LEFT }
        v.setOnTouchListener { _, ev -> onTouch(ev) }
        wm?.addView(v, params)
        view = v; lp = params
    }

    fun setTouchable(on: Boolean) {
        val p = lp ?: return
        p.flags = if (on) WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                  else WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
        view?.let { wm?.updateViewLayout(it, p) }
    }

    fun detach() {
        view?.let { wm?.removeView(it) }
        view = null
    }

    private fun onTouch(ev: android.view.MotionEvent): Boolean {
        if (ev.action == android.view.MotionEvent.ACTION_UP) {
            svc.handleOverlayTap(ev.x, ev.y)
        }
        return false
    }

    fun viewWidth() = view?.width ?: 0
    fun viewHeight() = view?.height ?: 0
}
