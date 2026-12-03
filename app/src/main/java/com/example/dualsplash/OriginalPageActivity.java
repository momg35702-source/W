package com.example.dualsplash;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class OriginalPageActivity extends Activity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = Ui.column(this, "#F3F5FA");
        root.setPadding(24, 32, 24, 24);
        root.addView(Ui.text(this, "Original app page", 27, "#172033"));
        root.addView(Ui.text(this, "This is a second page in the main application flow.", 15, "#687386"));
        Button calculator = Ui.button(this, "Launch calculator");
        calculator.setOnClickListener(v -> startActivity(new Intent(this, CalculatorSplashActivity.class)));
        root.addView(calculator);
        Button back = Ui.button(this, "Back to home");
        back.setOnClickListener(v -> finish());
        root.addView(back);
        setContentView(root);
    }
}
