package com.ws.echooverlay;
import android.app.Activity;import android.content.*;import android.net.Uri;import android.os.Build;import android.os.Bundle;import android.provider.Settings;import android.view.Gravity;import android.widget.*;
public class MainActivity extends Activity{
 SharedPreferences pref;
 void apply(){stopService(new Intent(this,OverlayService.class));startService(new Intent(this,OverlayService.class));}
 SeekBar slider(LinearLayout l,String label,int min,int max,String key,int def,String unit){
  final TextView t=new TextView(this);t.setTextSize(18);l.addView(t);
  SeekBar s=new SeekBar(this);s.setMax(max-min);s.setProgress(pref.getInt(key,def)-min);l.addView(s);
  Runnable upd=new Runnable(){public void run(){t.setText(label+": "+(s.getProgress()+min)+unit);}};upd.run();
  s.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
   public void onProgressChanged(SeekBar sb,int p,boolean u){upd.run();pref.edit().putInt(key,p+min).apply();}
   public void onStartTrackingTouch(SeekBar sb){}
   public void onStopTrackingTouch(SeekBar sb){apply();}});
  return s;}
 protected void onCreate(Bundle b){super.onCreate(b);pref=getSharedPreferences("o",0);
  ScrollView sv=new ScrollView(this);LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);l.setPadding(36,28,36,28);sv.addView(l);
  TextView t=new TextView(this);t.setText("Echo Overlay\nPuntito flotante con menú de apps.\nNo sustituye el inicio de Amazon.");t.setTextSize(21);t.setGravity(Gravity.CENTER);l.addView(t);
  TextView st=new TextView(this);st.setText("Overlay permitido: "+(Build.VERSION.SDK_INT<23||Settings.canDrawOverlays(this)));st.setGravity(Gravity.CENTER);l.addView(st);
  Button s=new Button(this);s.setText("Activar puntito");s.setOnClickListener(v->{if(Build.VERSION.SDK_INT>=23&&!Settings.canDrawOverlays(this)){try{startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName())));}catch(Exception e){Toast.makeText(this,"Concede overlay por ADB",Toast.LENGTH_LONG).show();}}else apply();});l.addView(s);
  Button x=new Button(this);x.setText("Ocultar puntito");x.setOnClickListener(v->stopService(new Intent(this,OverlayService.class)));l.addView(x);
  TextView h=new TextView(this);h.setText("\nPersonalizar puntito");h.setTextSize(22);l.addView(h);
  slider(l,"Tamaño",24,96,"size",32," px");
  slider(l,"Transparencia en reposo",0,100,"restAlpha",15,"% visible");
  slider(l,"Desvanecer tras",1,15,"fadeSec",3," s");
  TextView ct=new TextView(this);ct.setText("Color:");ct.setTextSize(18);l.addView(ct);
  LinearLayout row=new LinearLayout(this);row.setOrientation(LinearLayout.HORIZONTAL);l.addView(row);
  final String[][] colors={{"Cian","#00E5FF"},{"Verde","#00E676"},{"Ámbar","#FFB300"},{"Rosa","#FF4081"},{"Blanco","#FFFFFF"},{"Violeta","#B388FF"}};
  for(final String[] c:colors){Button cb=new Button(this);cb.setText(c[0]);cb.setAllCaps(false);
   cb.setOnClickListener(v->{pref.edit().putInt("color",android.graphics.Color.parseColor(c[1])).apply();Toast.makeText(this,"Color: "+c[0],Toast.LENGTH_SHORT).show();apply();});
   row.addView(cb,new LinearLayout.LayoutParams(0,-2,1));}
  Button r=new Button(this);r.setText("Restablecer ajustes");r.setOnClickListener(v->{pref.edit().putInt("size",32).putInt("restAlpha",15).putInt("fadeSec",3).putInt("color",0xFF00E5FF).apply();recreate();});l.addView(r);
  setContentView(sv);
  startService(new Intent(this,OverlayService.class));
 }
}
