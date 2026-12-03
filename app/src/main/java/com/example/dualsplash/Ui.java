package com.example.dualsplash;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

final class Ui {
    static LinearLayout column(Activity a, String color) {
        LinearLayout l = new LinearLayout(a);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setBackgroundColor(Color.parseColor(color));
        return l;
    }
    static TextView text(Activity a, String value, int size, String color) {
        TextView t = new TextView(a);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(Color.parseColor(color));
        t.setTypeface(Typeface.DEFAULT, Typeface.NORMAL);
        t.setPadding(0, 8, 0, 8);
        return t;
    }
    static Button button(Activity a, String value) {
        Button b = new Button(a);
        b.setText(value);
        b.setAllCaps(false);
        b.setTextSize(16);
        b.setTextColor(Color.WHITE);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(66,99,235)));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, 10, 0, 4);
        b.setLayoutParams(p);
        return b;
    }
    static TextView space(Activity a, int height) {
        TextView v = new TextView(a);
        v.setHeight(height);
        return v;
    }
    private Ui() {}
}
