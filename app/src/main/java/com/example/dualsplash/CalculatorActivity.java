package com.example.dualsplash;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.math.BigDecimal;
import java.math.MathContext;

public class CalculatorActivity extends Activity {
    private TextView display;
    private String current = "0";
    private double stored = 0;
    private String operator = "";
    private boolean startNew = true;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = Ui.column(this, "#101827");
        root.setPadding(18, 22, 18, 18);

        TextView heading = Ui.text(this, "Calculator", 22, "#FFFFFF");
        root.addView(heading);

        display = Ui.text(this, "0", 42, "#FFFFFF");
        display.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        display.setMinHeight(150);
        display.setPadding(8, 12, 8, 12);
        root.addView(display, new LinearLayout.LayoutParams(-1, 0, 1));

        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(4);
        grid.setRowCount(5);
        String[] keys = {"AC", "⌫", "%", "÷", "7", "8", "9", "×",
                         "4", "5", "6", "−", "1", "2", "3", "+",
                         "±", "0", ".", "="};
        for (String key : keys) {
            Button b = new Button(this);
            b.setText(key);
            b.setTextSize(20);
            b.setAllCaps(false);
            b.setTextColor(Color.WHITE);
            b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                    isOperator(key) || key.equals("=") ? Color.rgb(66,99,235) :
                    (key.equals("AC") || key.equals("⌫") || key.equals("%") || key.equals("±")
                            ? Color.rgb(55,68,91) : Color.rgb(31,43,63))));
            GridLayout.LayoutParams p = new GridLayout.LayoutParams();
            p.width = 0;
            p.height = getResources().getDisplayMetrics().heightPixels / 12;
            p.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            p.setMargins(4, 4, 4, 4);
            grid.addView(b, p);
            b.setOnClickListener(v -> press(key));
        }
        root.addView(grid);
        Button back = Ui.button(this, "Back to app");
        back.setOnClickListener(v -> finish());
        root.addView(back);
        setContentView(root);
    }

    private boolean isOperator(String k) {
        return k.equals("÷") || k.equals("×") || k.equals("−") || k.equals("+");
    }

    private void press(String key) {
        if (key.matches("[0-9]")) {
            if (startNew || current.equals("0")) current = key;
            else current += key;
            startNew = false;
        } else if (key.equals(".")) {
            if (startNew) { current = "0."; startNew = false; }
            else if (!current.contains(".")) current += ".";
        } else if (key.equals("AC")) {
            current = "0"; stored = 0; operator = ""; startNew = true;
        } else if (key.equals("⌫")) {
            if (!startNew && current.length() > 1) current = current.substring(0, current.length()-1);
            else current = "0";
        } else if (key.equals("±")) {
            if (!current.equals("0")) current = current.startsWith("-") ? current.substring(1) : "-" + current;
        } else if (key.equals("%")) {
            current = format(Double.parseDouble(current) / 100.0);
        } else if (isOperator(key)) {
            stored = Double.parseDouble(current);
            operator = key;
            startNew = true;
        } else if (key.equals("=") && !operator.isEmpty()) {
            double rhs = Double.parseDouble(current);
            double result;
            switch (operator) {
                case "+": result = stored + rhs; break;
                case "−": result = stored - rhs; break;
                case "×": result = stored * rhs; break;
                case "÷":
                    if (rhs == 0) { current = "Cannot divide by zero"; operator = ""; display.setText(current); return; }
                    result = stored / rhs; break;
                default: return;
            }
            current = format(result);
            operator = "";
            startNew = true;
        }
        display.setText(current);
    }

    private String format(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) return "Error";
        return BigDecimal.valueOf(value).round(new MathContext(12)).stripTrailingZeros().toPlainString();
    }
}
