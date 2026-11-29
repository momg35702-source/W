package com.cleus.trainer

object Targets {
    const val GCASH = "com.globe.gcash.android"
    const val PALMPAY = "com.transsnet.palmpay"
    const val RUSTDESK = "com.carriez.flutter_hbb"
    val pinPackages = setOf(GCASH, PALMPAY)
    fun isPin(pkg: String?) = pkg != null && pkg in pinPackages
}
