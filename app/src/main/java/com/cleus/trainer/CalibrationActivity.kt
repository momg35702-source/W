package com.cleus.trainer

import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class CalibrationActivity : AppCompatActivity() {
    private var hits = 0
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_calibration)
        val b = findViewById<Button>(R.id.btnProbe)
        b.setOnClickListener { hits++; if (hits >= 3) { reinjectNeeded = true; finish() } }
    }
}
