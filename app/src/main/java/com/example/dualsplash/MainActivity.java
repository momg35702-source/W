package com.example.dualsplash;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        new Handler(Looper.getMainLooper()).postDelayed(this::showHome, 1100);
    }

    private void showHome() {
        LinearLayout root = Ui.column(this, "#F3F5FA");
        root.setPadding(24, 32, 24, 24);
        TextView title = Ui.text(this, "Welcome", 30, "#172033");
        TextView subtitle = Ui.text(this, "Main application home", 16, "#687386");
        root.addView(title);
        root.addView(subtitle);
        root.addView(Ui.space(this, 28));
        root.addView(Ui.text(this, "Choose a page", 19, "#172033"));
        Button original = Ui.button(this, "Open original app page");
        original.setOnClickListener(v -> startActivity(new Intent(this, OriginalPageActivity.class)));
        root.addView(original);
        Button calculator = Ui.button(this, "Open calculator");
        calculator.setOnClickListener(v -> startActivity(new Intent(this, CalculatorSplashActivity.class)));
        root.addView(calculator);
        Button floating = Ui.button(this, "Set up floating calculator");
        floating.setOnClickListener(v -> startActivity(new Intent(this, CalculatorSettingsActivity.class)));
        root.addView(floating);
        TextView note = Ui.text(this,
                "The calculator is part of this same APK. It opens through an explicit Android Intent and has its own splash screen.",
                14, "#687386");
        note.setPadding(0, 24, 0, 0);
        root.addView(note);
        setContentView(root);
    }
}
