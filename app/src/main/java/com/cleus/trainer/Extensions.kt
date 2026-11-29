package com.cleus.trainer

import android.content.Context

// Global delegates for seamless access
val Context.apiUrl: String get() = Prefs.getApiUrl(this)
val Context.token: String get() = Prefs.getToken(this)
var Context.autoheal: Boolean
    get() = Prefs.getAutoheal(this)
    set(value) = Prefs.setAutoheal(this, value)

var Context.reinjectNeeded: Boolean?
    get() = Prefs.getReinjectNeeded(this)
    set(value) = Prefs.setReinjectNeeded(this, value)