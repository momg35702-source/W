package com.cleus.trainer

import android.content.Context

val Context.apiUrl: String get() = Prefs.getApiUrl(this)
val Context.token: String get() = Prefs.getToken(this)
val Context.autoheal: Boolean get() = Prefs.getAutoheal(this)
val Context.reinjectNeeded: Boolean? get() = Prefs.getReinjectNeeded(this)