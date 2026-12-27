package com.ws.echooverlay;
import android.app.*;import android.content.*;import android.content.pm.*;import android.graphics.*;import android.graphics.drawable.GradientDrawable;import android.os.*;import android.provider.Settings;import android.view.*;import android.widget.*;
import java.util.*;
public class OverlayService extends Service{
 WindowManager wm;View dot,menu;Handler handler=new Handler(Looper.getMainLooper());Runnable fade;WindowManager.LayoutParams dp,mp;SharedPreferences pref;BroadcastReceiver pkgRx;
 static final String[][] FAV={{"Downloader","com.esaba.downloader"},{"Silk","com.amazon.cloud9"},{"Spotify","com.spotify.music"},{"YouTube","com.amazon.alexa.youtube.app"},{"Ajustes","com.amazon.device.settings"},{"Alexa inicio","com.amazon.paladin"}};
 public IBinder onBind(Intent i){return null;}
 public void onCreate(){super.onCreate();pref=getSharedPreferences("o",0);wm=(WindowManager)getSystemService(WINDOW_SERVICE);
  Notification n=new Notification.Builder(this).setContentTitle("Echo Overlay").setContentText("Puntito activo").setSmallIcon(android.R.drawable.btn_star_big_on).build();
  try{startForeground(7,n);}catch(Exception e){}
  pkgRx=new BroadcastReceiver(){public void onReceive(Context c,Intent i){if(menu!=null){closeMenu();toggleMenu();}}};
  IntentFilter f=new IntentFilter();f.addAction(Intent.ACTION_PACKAGE_ADDED);f.addAction(Intent.ACTION_PACKAGE_REMOVED);f.addAction(Intent.ACTION_PACKAGE_REPLACED);f.addDataScheme("package");
  try{registerReceiver(pkgRx,f);}catch(Exception e){}
  showDot();}
 int type(){return Build.VERSION.SDK_INT>=26?2038:WindowManager.LayoutParams.TYPE_PHONE;}
 void showDot(){if(dot!=null)return;
  int size=pref.getInt("size",32);int color=pref.getInt("color",0xFF00E5FF);
  TextView d=new TextView(this);d.setText("●");d.setTextColor(color);d.setTextSize(Math.max(6,size/3));d.setGravity(Gravity.CENTER);
  GradientDrawable g=new GradientDrawable();g.setShape(GradientDrawable.OVAL);g.setColor(0xCC10222E);g.setStroke(2,color);d.setBackground(g);
  dp=new WindowManager.LayoutParams(size,size,type(),WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT);
  dp.gravity=Gravity.TOP|Gravity.LEFT;dp.x=pref.getInt("x",820);dp.y=pref.getInt("y",190); if(dp.x>960-size)dp.x=960-size-20; if(dp.y>480-size)dp.y=480-size-20; if(dp.x<0)dp.x=20; if(dp.y<0)dp.y=20;
  d.setOnTouchListener(new View.OnTouchListener(){int sx,sy;float tx,ty;long down;
   public boolean onTouch(View v,MotionEvent e){
    if(e.getAction()==MotionEvent.ACTION_DOWN){wake();sx=dp.x;sy=dp.y;tx=e.getRawX();ty=e.getRawY();down=System.currentTimeMillis();return true;}
    if(e.getAction()==MotionEvent.ACTION_MOVE){wake();dp.x=sx+(int)(e.getRawX()-tx);dp.y=sy+(int)(e.getRawY()-ty);try{wm.updateViewLayout(dot,dp);}catch(Exception ex){}return true;}
    if(e.getAction()==MotionEvent.ACTION_UP){wake();pref.edit().putInt("x",dp.x).putInt("y",dp.y).apply();
     if(Math.abs(e.getRawX()-tx)<12&&Math.abs(e.getRawY()-ty)<12&&System.currentTimeMillis()-down<500)toggleMenu();return true;}
    return false;}});
  dot=d;try{wm.addView(dot,dp);}catch(Exception e){android.util.Log.e("EchoOverlay","addView TYPE_PHONE failed",e);dp.type=WindowManager.LayoutParams.TYPE_SYSTEM_ALERT;try{wm.addView(dot,dp);}catch(Exception e2){android.util.Log.e("EchoOverlay","addView TYPE_SYSTEM_ALERT failed",e2);Toast.makeText(this,"Overlay denegado: "+e2.getMessage(),Toast.LENGTH_LONG).show();}}scheduleFade();}
 void wake(){if(dot!=null)dot.animate().cancel();if(dot!=null)dot.setAlpha(1f);scheduleFade();}
 void scheduleFade(){if(fade!=null)handler.removeCallbacks(fade);fade=new Runnable(){public void run(){if(dot!=null&&menu==null)dot.animate().alpha(pref.getInt("restAlpha",15)/100f).setDuration(600).start();}};handler.postDelayed(fade,pref.getInt("fadeSec",3)*1000L);}
 List<String[]> favorites(){List<String[]> out=new ArrayList<String[]>();String saved=pref.getString("favs",null);
  if(saved==null){for(String[] f:FAV)out.add(f);return out;}
  for(String e:saved.split("\n")){String[] a=e.split("\t",2);if(a.length==2)out.add(a);}return out;}
 void saveFavs(List<String[]> favs){StringBuilder b=new StringBuilder();for(String[] f:favs){if(b.length()>0)b.append("\n");b.append(f[0]).append("\t").append(f[1]);}pref.edit().putString("favs",b.toString()).apply();}
 void toggleFav(String label,String pkg){List<String[]> favs=favorites();boolean found=false;
  for(int i=favs.size()-1;i>=0;i--)if(favs.get(i)[1].equals(pkg)){favs.remove(i);found=true;}
  if(!found)favs.add(new String[]{label,pkg});
  saveFavs(favs);Toast.makeText(this,(found?"Quitado de favoritos: ":"Añadido a favoritos: ")+label,Toast.LENGTH_SHORT).show();
  closeMenu();toggleMenu();}
 void toggleMenu(){wake();if(menu!=null){closeMenu();return;}
  LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);l.setPadding(24,20,24,20);
  GradientDrawable g=new GradientDrawable();g.setCornerRadius(36);g.setColor(0xEE10222E);g.setStroke(3,pref.getInt("color",0xFF00E5FF));l.setBackground(g);
  TextView h=new TextView(this);h.setText("Apps · ↑↓ reorganiza · mantén pulsada para ★");h.setTextColor(Color.WHITE);h.setTextSize(24);l.addView(h);
  ScrollView sv=new ScrollView(this);LinearLayout list=new LinearLayout(this);list.setOrientation(LinearLayout.VERTICAL);sv.addView(list);
  List<String[]> favs=favorites();
  for(int i=0;i<favs.size();i++)addRow(list,"★ "+favs.get(i)[0],favs.get(i)[1],favs.get(i)[0],true,i,favs.size());
  TextView all=new TextView(this);all.setText("Todas las apps");all.setTextColor(0xFF9BEAFF);all.setTextSize(18);all.setPadding(0,16,0,8);list.addView(all);
  List<String[]> apps=orderedApps();
  for(int i=0;i<apps.size();i++)addRow(list,apps.get(i)[0],apps.get(i)[1],apps.get(i)[0],false,i,apps.size());
  Button c=new Button(this);c.setText("Cerrar menú");c.setOnClickListener(v->closeMenu());list.addView(c);
  l.addView(sv,new LinearLayout.LayoutParams(560,760));
  mp=new WindowManager.LayoutParams(620,880,type(),WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT);
  mp.gravity=Gravity.CENTER;menu=l;try{wm.addView(menu,mp);}catch(Exception e){menu=null;}}
 List<String[]> orderedApps(){
  Intent q=new Intent(Intent.ACTION_MAIN);q.addCategory(Intent.CATEGORY_LAUNCHER);
  List<ResolveInfo> ris=getPackageManager().queryIntentActivities(q,0);
  List<String[]> out=new ArrayList<String[]>();Set<String> seen=new HashSet<String>();
  for(ResolveInfo r:ris){String p=r.activityInfo.packageName;if(p.equals(getPackageName())||!seen.add(p))continue;out.add(new String[]{r.loadLabel(getPackageManager()).toString(),p});}
  final List<String> order=Arrays.asList(pref.getString("appOrder","").split("\n"));
  Collections.sort(out,new Comparator<String[]>(){public int compare(String[] a,String[] b){
   int ia=order.indexOf(a[1]),ib=order.indexOf(b[1]);
   if(ia>=0&&ib>=0)return ia-ib; if(ia>=0)return -1; if(ib>=0)return 1;
   return a[0].compareToIgnoreCase(b[0]);}});
  return out;}
 void saveAppOrder(List<String[]> apps){StringBuilder b=new StringBuilder();for(String[] a:apps){if(b.length()>0)b.append("\n");b.append(a[1]);}pref.edit().putString("appOrder",b.toString()).apply();}
 void moveItem(boolean fav,int idx,int dir){
  if(fav){List<String[]> l=favorites();int j=idx+dir;if(j<0||j>=l.size())return;Collections.swap(l,idx,j);saveFavs(l);}
  else{List<String[]> l=orderedApps();int j=idx+dir;if(j<0||j>=l.size())return;Collections.swap(l,idx,j);saveAppOrder(l);}
  closeMenu();toggleMenu();}
 void addRow(LinearLayout list,String label,final String pkg,final String raw,final boolean fav,final int idx,int total){
  LinearLayout row=new LinearLayout(this);row.setOrientation(LinearLayout.HORIZONTAL);
  Button b=new Button(this);b.setText(label);b.setTextSize(19);b.setAllCaps(false);
  b.setOnClickListener(v->{closeMenu();launch(pkg,raw);});
  b.setOnLongClickListener(v->{toggleFav(raw,pkg);return true;});
  row.addView(b,new LinearLayout.LayoutParams(0,92,1f));
  Button up=new Button(this);up.setText("↑");up.setTextSize(20);up.setEnabled(idx>0);
  up.setOnClickListener(v->moveItem(fav,idx,-1));
  row.addView(up,new LinearLayout.LayoutParams(76,92));
  Button dn=new Button(this);dn.setText("↓");dn.setTextSize(20);dn.setEnabled(idx<total-1);
  dn.setOnClickListener(v->moveItem(fav,idx,1));
  row.addView(dn,new LinearLayout.LayoutParams(76,92));
  list.addView(row,new LinearLayout.LayoutParams(-1,92));}
 boolean tryStart(Intent i){if(i==null)return false;i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP);try{startActivity(i);return true;}catch(Exception e){android.util.Log.w("EchoOverlay","launch fail "+i,e);return false;}}
 boolean openWeb(String url){
  // Silk explicit activity first (verified main activity), with data
  Intent a=new Intent(Intent.ACTION_VIEW,android.net.Uri.parse(url));
  a.setComponent(new ComponentName("com.amazon.cloud9","com.amazon.cloud9.browsing.BrowserActivity"));
  if(tryStart(a))return true;
  Intent b=new Intent(Intent.ACTION_VIEW,android.net.Uri.parse(url));b.addCategory(Intent.CATEGORY_BROWSABLE);b.setPackage("com.amazon.cloud9");
  if(tryStart(b))return true;
  Intent c=new Intent(Intent.ACTION_VIEW,android.net.Uri.parse(url));c.addCategory(Intent.CATEGORY_BROWSABLE);
  return tryStart(c);}
 void launch(String pkg,String label){
  android.util.Log.i("EchoOverlay","launch "+pkg);
  if(pkg.equals("com.amazon.paladin")||label.contains("Alexa")){
   if(tryStart(new Intent().setComponent(new ComponentName("com.amazon.paladin","com.amazon.paladin.app.MMLauncherActivity"))))return;
   Intent h=new Intent(Intent.ACTION_MAIN);h.addCategory(Intent.CATEGORY_HOME);if(tryStart(h))return;}
  if(pkg.equals("com.amazon.device.settings")||pkg.equals("com.android.settings")||label.equals("Ajustes")){
   if(tryStart(new Intent().setComponent(new ComponentName("com.android.settings","com.android.settings.Settings"))))return;
   if(tryStart(new Intent(Settings.ACTION_SETTINGS).setPackage("com.android.settings")))return;
   if(tryStart(new Intent(Settings.ACTION_SETTINGS)))return;}
  if(pkg.equals("com.spotify.music")||pkg.equals("com.spotify.lite")||label.equals("Spotify")){
   // Real device: com.spotify.music NOT installed, only com.amazon.spotify.mediabrowserservice (no UI).
   if(tryStart(getPackageManager().getLaunchIntentForPackage("com.spotify.music")))return;
   if(tryStart(getPackageManager().getLaunchIntentForPackage("com.spotify.lite")))return;
   Toast.makeText(this,"Spotify web en Silk: inicia sesion ahi",Toast.LENGTH_LONG).show();
   if(openWeb("https://open.spotify.com"))return;}
  if(pkg.equals("com.amazon.alexa.youtube.app")||label.equals("YouTube")){
   Intent y=new Intent(Intent.ACTION_VIEW,android.net.Uri.parse("https://www.youtube.com"));y.setPackage(pkg);y.addCategory(Intent.CATEGORY_BROWSABLE);
   if(tryStart(y))return;
   if(tryStart(getPackageManager().getLaunchIntentForPackage(pkg)))return;
   if(openWeb("https://www.youtube.com"))return;}
  if(tryStart(getPackageManager().getLaunchIntentForPackage(pkg)))return;
  String[] cats={Intent.CATEGORY_LAUNCHER,Intent.CATEGORY_DEFAULT,Intent.CATEGORY_HOME};
  for(String c:cats){Intent q=new Intent(Intent.ACTION_MAIN);q.addCategory(c);q.setPackage(pkg);
   for(ResolveInfo r:getPackageManager().queryIntentActivities(q,0)){Intent i=new Intent(Intent.ACTION_MAIN);i.addCategory(c);i.setComponent(new ComponentName(r.activityInfo.packageName,r.activityInfo.name));if(tryStart(i))return;}}
  try{PackageInfo pi=getPackageManager().getPackageInfo(pkg,PackageManager.GET_ACTIVITIES);
   if(pi.activities!=null)for(ActivityInfo a:pi.activities){if(!a.exported)continue;Intent i=new Intent();i.setComponent(new ComponentName(pkg,a.name));if(tryStart(i))return;}}catch(Exception e){}
  Toast.makeText(this,label+": sin pantalla en este Echo",Toast.LENGTH_SHORT).show();}
 void closeMenu(){if(menu!=null){try{wm.removeView(menu);}catch(Exception e){}menu=null;}scheduleFade();}
 public void onDestroy(){if(pkgRx!=null){try{unregisterReceiver(pkgRx);}catch(Exception e){}pkgRx=null;}if(fade!=null)handler.removeCallbacks(fade);closeMenu();if(dot!=null){try{wm.removeView(dot);}catch(Exception e){}dot=null;}super.onDestroy();}
 public int onStartCommand(Intent i,int f,int id){showDot();return START_STICKY;}
}
