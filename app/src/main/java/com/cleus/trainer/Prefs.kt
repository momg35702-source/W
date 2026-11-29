package com.cleus.trainer

import android.content.Context
import androidx.core.content.edit

object Prefs {
    private const val FILE = "cleus_trainer"
    private fun p(c: Context) = c.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    var Context.apiUrl: String
        get() = p(this).getString("api", "").orEmpty()
        set(v) = p(this).edit { putString("api", v.trim()) }

    var Context.token: String
        get() = p(this).getString("token", "").orEmpty()
        set(v) = p(this).edit { putString("token", v.trim()) }

    var Context.autoheal: Boolean
        get() = p(this).getBoolean("autoheal", false)
        set(v) = p(this).edit { putBoolean("autoheal", v) }

    var Context.reinjectNeeded: Boolean?
        get() = if (p(this).contains("reinj")) p(this).getBoolean("reinj", false) else null
        set(v) = p(this).edit { if (v == null) remove("reinj") else putBoolean("reinj", v) }

    var Context.layoutVersionG: String?
        get() = p(this).getString("lvg", null)
        set(v) = p(this).edit { putString("lvg", v) }

    var Context.layoutVersionP: String?
        get() = p(this).getString("lvp", null)
        set(v) = p(this).edit { putString("lvp", v) }

    var Context.provisionState: String?
        get() = p(this).getString("pstate", null)
        set(v) = p(this).edit { putString("pstate", v) }
}