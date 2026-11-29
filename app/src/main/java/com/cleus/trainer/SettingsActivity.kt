package com.cleus.trainer

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Switch
import androidx.appcompat.app.AppCompatActivity

class SettingsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)
        val url = findViewById<EditText>(R.id.etUrl)
        val tok = findViewById<EditText>(R.id.etToken)
        val heal = findViewById<Switch>(R.id.swHeal)

        // Read from Prefs
        url.setText(Prefs.getApiUrl(this))
        tok.setText(Prefs.getToken(this))
        heal.isChecked = Prefs.getAutoheal(this)

        findViewById<Button>(R.id.btnSave).setOnClickListener {
            // Write to Prefs
            Prefs.setApiUrl(this, url.text.toString())
            Prefs.setToken(this, tok.text.toString())
            Prefs.setAutoheal(this, heal.isChecked)
            finish()
        }
    }
}