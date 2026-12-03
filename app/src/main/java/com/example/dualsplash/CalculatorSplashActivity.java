package com.example.dualsplash;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.content.Intent;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

public class CalculatorSplashActivity extends Activity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable openCalculator = () -> {
        startActivity(new Intent(this, CalculatorActivity.class));
        finish();
    };

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = Ui.column(this, "#101827");
        root.setGravity(Gravity.CENTER);
        TextView mark = Ui.text(this, "÷", 64, "#FFFFFF");
        mark.setGravity(Gravity.CENTER);
        TextView title = Ui.text(this, "Calculator", 25, "#FFFFFF");
        title.setGravity(Gravity.CENTER);
        TextView caption = Ui.text(this, "A native page inside this app", 14, "#B8C3D6");
        caption.setGravity(Gravity.CENTER);
        root.addView(mark);
        root.addView(title);
        root.addView(caption);
        setContentView(root);
        handler.postDelayed(openCalculator, 900);
    }

    @Override protected void onDestroy() {
        handler.removeCallbacks(openCalculator);
        super.onDestroy();
    }
}
