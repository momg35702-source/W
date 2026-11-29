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
        url.setText(apiUrl); tok.setText(token); heal.isChecked = autoheal
        findViewById<Button>(R.id.btnSave).setOnClickListener {
            apiUrl = url.text.toString()
            token = tok.text.toString()
            autoheal = heal.isChecked
            finish()
        }
    }
}
