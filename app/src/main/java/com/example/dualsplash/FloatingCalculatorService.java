package com.example.dualsplash;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.math.BigDecimal;
import java.math.MathContext;

public class FloatingCalculatorService extends Service {
    public static final String ACTION_SHOW="com.example.dualsplash.action.SHOW_FLOATING_CALCULATOR";
    private static final String CHANNEL="floating_calculator";
    private WindowManager wm; private View panel; private TextView display;
    private String current="0",operator=""; private double stored=0; private boolean newNumber=true;
    @Override public void onCreate(){
        super.onCreate();
        if(Build.VERSION.SDK_INT>=26){NotificationChannel c=new NotificationChannel(CHANNEL,"Floating calculator",NotificationManager.IMPORTANCE_LOW);((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(c);}
        Notification.Builder b=Build.VERSION.SDK_INT>=26?new Notification.Builder(this,CHANNEL):new Notification.Builder(this);
        startForeground(42,b.setContentTitle("Floating calculator active").setContentText("Tap X on the calculator to close it.").setSmallIcon(android.R.drawable.ic_dialog_info).setOngoing(true).build());
        wm=(WindowManager)getSystemService(WINDOW_SERVICE);
    }
    @Override public int onStartCommand(Intent i,int flags,int id){if(i!=null&&ACTION_SHOW.equals(i.getAction()))showPanel();return START_NOT_STICKY;}
    private void showPanel(){
        if(panel!=null)return;
        LinearLayout box=new LinearLayout(this);box.setOrientation(1);box.setPadding(9,8,9,9);box.setBackgroundColor(Color.rgb(24,34,52));
        LinearLayout head=new LinearLayout(this);head.setGravity(Gravity.CENTER_VERTICAL);
        TextView label=new TextView(this);label.setText("Floating calculator — drag here");label.setTextColor(Color.WHITE);head.addView(label,new LinearLayout.LayoutParams(0,-2,1));
        Button close=new Button(this);close.setText("X");close.setAllCaps(false);head.addView(close,new LinearLayout.LayoutParams(48,44));box.addView(head);
        display=new TextView(this);display.setText("0");display.setTextColor(Color.WHITE);display.setTextSize(27);display.setGravity(Gravity.RIGHT|Gravity.CENTER_VERTICAL);display.setPadding(8,8,8,8);box.addView(display,new LinearLayout.LayoutParams(-1,60));
        String[][] rows={{"7","8","9","÷"},{"4","5","6","×"},{"1","2","3","−"},{"AC","0","=","+"}};
        for(String[] row:rows){LinearLayout line=new LinearLayout(this);for(String key:row){
            Button b=new Button(this);b.setText(key);b.setAllCaps(false);b.setTextColor(Color.WHITE);b.setTextSize(16);
            b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(isOp(key)||key.equals("=")?Color.rgb(66,99,235):Color.rgb(48,62,84)));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,47,1);lp.setMargins(2,2,2,2);line.addView(b,lp);b.setOnClickListener(v->press(key));
        }box.addView(line);}
        int type=Build.VERSION.SDK_INT>=26?WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY:WindowManager.LayoutParams.TYPE_PHONE;
        WindowManager.LayoutParams p=new WindowManager.LayoutParams((int)(300*getResources().getDisplayMetrics().density),-2,type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT);
        p.gravity=Gravity.TOP|Gravity.END;p.x=16;p.y=110;
        head.setOnTouchListener(new View.OnTouchListener(){int sx,sy;float tx,ty;public boolean onTouch(View v,MotionEvent e){
            if(e.getAction()==MotionEvent.ACTION_DOWN){sx=p.x;sy=p.y;tx=e.getRawX();ty=e.getRawY();return true;}
            if(e.getAction()==MotionEvent.ACTION_MOVE){p.x=sx-(int)(e.getRawX()-tx);p.y=sy+(int)(e.getRawY()-ty);wm.updateViewLayout(panel,p);return true;}return true;}});
        close.setOnClickListener(v->stopSelf());panel=box;try{wm.addView(panel,p);}catch(RuntimeException e){panel=null;stopSelf();}
    }
    private boolean isOp(String s){return s.equals("+")||s.equals("−")||s.equals("×")||s.equals("÷");}
    private void press(String k){
        if(k.matches("[0-9]")){if(newNumber||current.equals("0"))current=k;else current+=k;newNumber=false;}
        else if(k.equals("AC")){current="0";stored=0;operator="";newNumber=true;}
        else if(isOp(k)){try{stored=Double.parseDouble(current);}catch(Exception e){stored=0;}operator=k;newNumber=true;}
        else if(k.equals("=")&&!operator.isEmpty()){
            double rhs;try{rhs=Double.parseDouble(current);}catch(Exception e){rhs=0;}double r;
            switch(operator){case "+":r=stored+rhs;break;case "−":r=stored-rhs;break;case "×":r=stored*rhs;break;
            case "÷":if(rhs==0){current="Error";operator="";display.setText(current);return;}r=stored/rhs;break;default:return;}
            current=fmt(r);operator="";newNumber=true;
        }display.setText(current);
    }
    private String fmt(double n){if(Double.isNaN(n)||Double.isInfinite(n))return "Error";return BigDecimal.valueOf(n).round(new MathContext(10)).stripTrailingZeros().toPlainString();}
    @Override public void onDestroy(){if(panel!=null&&wm!=null){try{wm.removeView(panel);}catch(Exception ignored){}panel=null;}super.onDestroy();}
    @Override public IBinder onBind(Intent i){return null;}
}
