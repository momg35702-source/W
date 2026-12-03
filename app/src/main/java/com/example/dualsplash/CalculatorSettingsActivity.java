package com.example.dualsplash;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.*;
public class CalculatorSettingsActivity extends Activity {
    private EditText packageField;
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root=Ui.column(this,"#F3F5FA"); root.setPadding(22,28,22,22);
        root.addView(Ui.text(this,"Floating calculator",27,"#172033"));
        root.addView(Ui.text(this,"Start the floating calculator yourself. Android requires display-over-other-apps permission.",15,"#687386"));
        root.addView(Ui.text(this,"Optional app package label",16,"#172033"));
        packageField=new EditText(this); packageField.setSingleLine(true); packageField.setHint("Example: com.msorg.billsjet");
        packageField.setText(getPreferences(MODE_PRIVATE).getString("target_package",""));
        root.addView(packageField,new LinearLayout.LayoutParams(-1,-2));
        root.addView(Ui.text(this,"The package name is saved as a label only. This demo does not monitor foreground apps or automatically trigger overlays.",13,"#687386"));
        Button permission=Ui.button(this,"Grant overlay permission");
        permission.setOnClickListener(v->{if(Build.VERSION.SDK_INT>=23&&!Settings.canDrawOverlays(this))
            startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName())));
            else Toast.makeText(this,"Overlay permission already granted.",Toast.LENGTH_SHORT).show();});
        root.addView(permission);
        Button start=Ui.button(this,"Start floating calculator");
        start.setOnClickListener(v->{
            getPreferences(MODE_PRIVATE).edit().putString("target_package",packageField.getText().toString().trim()).apply();
            if(Build.VERSION.SDK_INT>=23&&!Settings.canDrawOverlays(this)){Toast.makeText(this,"Grant overlay permission first.",Toast.LENGTH_LONG).show();return;}
            Intent i=new Intent(this,FloatingCalculatorService.class).setAction(FloatingCalculatorService.ACTION_SHOW);
            if(Build.VERSION.SDK_INT>=26)startForegroundService(i);else startService(i);
        }); root.addView(start);
        Button stop=Ui.button(this,"Stop floating calculator"); stop.setOnClickListener(v->stopService(new Intent(this,FloatingCalculatorService.class))); root.addView(stop);
        Button back=Ui.button(this,"Back"); back.setOnClickListener(v->finish()); root.addView(back); setContentView(root);
    }
}
