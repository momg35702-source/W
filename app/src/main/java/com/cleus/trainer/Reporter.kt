package com.cleus.trainer

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object Reporter {

    suspend fun report(ctx: Context, fields: Map<String, String>): Boolean =
        withContext(Dispatchers.IO) {
            val base = ctx.apiUrl
            if (base.isBlank()) return@withContext false
            try {
                val body = fields.entries.joinToString("&") {
                    url(it.key) + "=" + url(it.value)
                }
                val conn = URL(base.trimEnd('/') + "/report").openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.doOutput = true
                conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
                if (ctx.token.isNotBlank()) conn.setRequestProperty("Authorization", "Bearer ${ctx.token}")
                OutputStreamWriter(conn.outputStream, "UTF-8").use { it.write(body) }
                conn.responseCode in 200..299
            } catch (_: Exception) { false }
        }

    private fun url(s: String): String = URLEncoder.encode(s, "UTF-8")
}
