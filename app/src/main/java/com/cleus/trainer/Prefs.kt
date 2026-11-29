package com.cleus.trainer

import android.content.Context
import androidx.core.content.edit

object Prefs {
    private const val FILE = "cleus_trainer"
    private fun p(c: Context) = c.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun getApiUrl(c: Context): String = p(c).getString("api", "").orEmpty()
    fun setApiUrl(c: Context, v: String) = p(c).edit { putString("api", v.trim()) }
    fun getToken(c: Context): String = p(c).getString("token", "").orEmpty()
    fun setToken(c: Context, v: String) = p(c).edit { putString("token", v.trim()) }
    fun getAutoheal(c: Context): Boolean = p(c).getBoolean("autoheal", false)
    fun setAutoheal(c: Context, v: Boolean) = p(c).edit { putBoolean("autoheal", v) }
    fun getReinjectNeeded(c: Context): Boolean? =
        if (p(c).contains("reinj")) p(c).getBoolean("reinj", false) else null
    fun setReinjectNeeded(c: Context, v: Boolean?) =
        p(c).edit { if (v == null) remove("reinj") else putBoolean("reinj", v) }
    fun getLayoutVersionG(c: Context): String? = p(c).getString("lvg", null)
    fun setLayoutVersionG(c: Context, v: String?) = p(c).edit { putString("lvg", v) }
    fun getLayoutVersionP(c: Context): String? = p(c).getString("lvp", null)
    fun setLayoutVersionP(c: Context, v: String?) = p(c).edit { putString("lvp", v) }
    fun getProvisionState(c: Context): String? = p(c).getString("pstate", null)
    fun setProvisionState(c: Context, v: String?) = p(c).edit { putString("pstate", v) }
}