package app.relaxingclock.tv;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;

public class ClockActivity extends Activity {
    private static final String COMPONENT="app.relaxingclock.tv/.ClockDreamService";
    private static final String[] STYLES={"Classic","Focused","Analog","Metropolis","Galaxy","Pixel"};
    private SharedPreferences prefs;
    private ClockSurface clock;
    private TextView controls;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private AlertDialog dialog;
    private boolean preview;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs=getSharedPreferences("clock",MODE_PRIVATE);
        preview=getIntent().getBooleanExtra("preview",false);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN|View.SYSTEM_UI_FLAG_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY|View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN|View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        FrameLayout root=new FrameLayout(this);
        clock=new ClockSurface(this); root.addView(clock,new FrameLayout.LayoutParams(-1,-1));
        controls=new TextView(this);
        controls.setText(preview?"Screensaver preview  ·  Press any button to exit":"RELAXING CLOCK TV   ·   OK: Options   ·   ◀ ▶: Clock style");
        controls.setTextColor(Color.rgb(195,208,220));controls.setTextSize(13);controls.setGravity(Gravity.CENTER);
        controls.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));controls.setPadding(dp(22),dp(12),dp(22),dp(12));
        GradientDrawable bg=new GradientDrawable();bg.setColor(0xDD18212B);bg.setCornerRadius(dp(24));bg.setStroke(dp(1),0xFF354553);controls.setBackground(bg);
        controls.setOnClickListener(v->showOptions());
        FrameLayout.LayoutParams cp=new FrameLayout.LayoutParams(-2,-2,Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);cp.bottomMargin=dp(26);root.addView(controls,cp);
        setContentView(root);
        handler.postDelayed(()->controls.animate().alpha(0).setDuration(800).start(),9000);
    }
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private String current(){String v=Settings.Secure.getString(getContentResolver(),"screensaver_components");return v==null?"":v;}
    private boolean isDefault(){return current().contains("app.relaxingclock.tv/");}
    private void message(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
    private void showOptions() {
        if(preview){finish();return;}
        if(dialog!=null && dialog.isShowing())return;
        String active=isDefault()?"This app is your default screensaver":"Your current screensaver is unchanged";
        String[] items={"Make default screensaver"+(isDefault()?"  ✓":""),"Preview screensaver","Clock style: "+STYLES[prefs.getInt("style",0)],"Time format: "+(prefs.getBoolean("twelve",false)?"12-hour":"24-hour"),"Accent colour","Pitch black background: "+(prefs.getBoolean("pitchBlack",false)?"On":"Off"),"Restore previous screensaver","Reload website","Use offline clock","About"};
        dialog=new AlertDialog.Builder(this).setTitle("Relaxing Clock TV").setItems(items,(d,which)->{
            switch(which){
                case 0: makeDefault();break;
                case 1: startActivity(new Intent(this,ClockActivity.class).putExtra("preview",true));break;
                case 2: stylePicker();break;
                case 3: prefs.edit().putBoolean("twelve",!prefs.getBoolean("twelve",false)).apply();clock.settingsChanged();break;
                case 4: accentPicker();break;
                case 5: prefs.edit().putBoolean("pitchBlack",!prefs.getBoolean("pitchBlack",false)).apply();clock.settingsChanged();break;
                case 6: restoreDefault();break;
                case 7: clock.loadWebsite();break;
                case 8: clock.useOffline();break;
                case 9: new AlertDialog.Builder(this).setTitle("Relaxing Clock TV 1.0").setMessage("Clock visuals from relaxingclock-com.netlify.app, created by mijorus. This independent TV app is not affiliated with that website.\n\nUse Left/Right to change style. Press OK for options. In screensaver mode, any remote button exits.\n\nOnline styles use the website. An offline digital/analog clock appears if it cannot load. Visuals only; music is not loaded. Gentle movement helps reduce static display wear.\n\n"+active).setPositiveButton("Close",null).show();break;
            }
        }).setNegativeButton("Back to clock",null).create();
        dialog.show();
    }
    private void stylePicker(){
        new AlertDialog.Builder(this).setTitle("Clock style").setSingleChoiceItems(STYLES,prefs.getInt("style",0),(d,n)->{prefs.edit().putInt("style",n).apply();clock.settingsChanged();d.dismiss();}).setNegativeButton("Cancel",null).show();
    }
    private void accentPicker(){
        new AlertDialog.Builder(this).setTitle("Accent colour").setSingleChoiceItems(new String[]{"Sky blue","Mint","Amber","Lavender","White"},prefs.getInt("accent",0),(d,n)->{prefs.edit().putInt("accent",n).apply();clock.settingsChanged();d.dismiss();}).setNegativeButton("Cancel",null).show();
    }
    private boolean permission(){
        if(checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS)==PackageManager.PERMISSION_GRANTED)return true;
        new AlertDialog.Builder(this).setTitle("Enable one-tap screensaver selection").setMessage("This Google TV hides its screensaver picker. For this button to work, a computer must run this setup command once:\n\nadb shell pm grant app.relaxingclock.tv android.permission.WRITE_SECURE_SETTINGS\n\nYou can also try the system screensaver settings.").setPositiveButton("System settings",(d,w)->{try{startActivity(new Intent(Settings.ACTION_DREAM_SETTINGS));}catch(ActivityNotFoundException e){message("This TV has no screensaver picker.");}}).setNegativeButton("Close",null).show();
        return false;
    }
    private void makeDefault(){
        if(!permission())return;
        String before=current();
        try{
            if(!isDefault())prefs.edit().putString("previous",before).apply();
            boolean selected=Settings.Secure.putString(getContentResolver(),"screensaver_components",COMPONENT);
            boolean enabled=Settings.Secure.putInt(getContentResolver(),"screensaver_enabled",1);
            message(selected&&enabled&&isDefault()?"Relaxing Clock is now your default screensaver":"Could not change the screensaver. Try system settings.");
        }catch(SecurityException e){message("Screensaver permission is unavailable. Run the setup command again.");}
    }
    private void restoreDefault(){
        if(!permission())return;
        if(!isDefault()){message("Your previous screensaver is already selected.");return;}
        if(!prefs.contains("previous")){message("No previous screensaver has been saved.");return;}
        String previous=prefs.getString("previous","");
        try{boolean ok=Settings.Secure.putString(getContentResolver(),"screensaver_components",previous.isEmpty()?null:previous);message(ok?"Previous screensaver restored":"Could not restore the previous screensaver");}catch(SecurityException e){message("Screensaver permission is unavailable.");}
    }
    @Override public boolean dispatchKeyEvent(KeyEvent e){
        int k=e.getKeyCode();
        if(preview && e.getAction()==KeyEvent.ACTION_DOWN){finish();return true;}
        if(e.getAction()==KeyEvent.ACTION_DOWN && (dialog==null||!dialog.isShowing())){
            if(k==KeyEvent.KEYCODE_DPAD_CENTER||k==KeyEvent.KEYCODE_ENTER||k==KeyEvent.KEYCODE_MENU){showOptions();return true;}
            if(k==KeyEvent.KEYCODE_DPAD_LEFT||k==KeyEvent.KEYCODE_DPAD_RIGHT){int n=Math.floorMod(prefs.getInt("style",0)+(k==KeyEvent.KEYCODE_DPAD_RIGHT?1:-1),STYLES.length);prefs.edit().putInt("style",n).apply();clock.settingsChanged();message(STYLES[n]);return true;}
        }
        return super.dispatchKeyEvent(e);
    }
    @Override protected void onResume(){super.onResume();if(clock!=null)clock.resume();}
    @Override protected void onPause(){if(clock!=null)clock.pause();super.onPause();}
    @Override protected void onDestroy(){handler.removeCallbacksAndMessages(null);if(clock!=null)clock.close();super.onDestroy();}
}
