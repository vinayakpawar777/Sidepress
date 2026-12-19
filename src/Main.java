package local.sidepress;
import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.util.*;
import static android.Manifest.permission.*;

public class Main extends Activity implements SharedPreferences.OnSharedPreferenceChangeListener {
 static final int RED=0xffe94a39;
 int bg,card,ink,muted,badge;
 boolean dark,usb;
 SharedPreferences s;
 LinearLayout body;
 TextView last,source;
 Switch master;
 View[] dots=new View[3];
 View[] buttons=new View[4];
 int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 GradientDrawable shape(int color,int radius){
  GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;
 }
 void press(View v,int color,int radius,Runnable action){
  v.setBackground(new RippleDrawable(ColorStateList.valueOf(0x48888888),shape(color,radius),shape(Color.WHITE,radius)));
  v.setOnClickListener(x->action.run());
 }
 LinearLayout box(LinearLayout parent,boolean horizontal,int pad,int top){
  LinearLayout b=new LinearLayout(this);b.setOrientation(horizontal?0:1);
  if(horizontal)b.setGravity(Gravity.CENTER_VERTICAL);
  b.setPadding(dp(pad),dp(pad),dp(pad),dp(pad));
  if(parent!=null){
   LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(-1,-2);params.topMargin=dp(top);parent.addView(b,params);
  }
  return b;
 }
 void weight(View v){v.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1));}
 TextView text(LinearLayout b,String str,int size,int color,boolean bold){
  TextView t=new TextView(this);t.setText(str);t.setTextSize(size);t.setTextColor(color);
  if(bold)t.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
  t.setIncludeFontPadding(false);b.addView(t);return t;
 }
 TextView mono(LinearLayout b,String str,int color){
  TextView t=text(b,str,12,color,false);t.setTypeface(Typeface.MONOSPACE);t.setLetterSpacing(.055f);return t;
 }
 void section(LinearLayout b,String title){mono(b,title,muted).setPadding(dp(5),dp(22),0,dp(4));}
 ImageView icon(LinearLayout b,int n,int color,int size){
  ImageView im=new ImageView(this);
  im.setImageResource(getResources().getIdentifier("g"+n,"drawable",getPackageName()));im.setColorFilter(color);
  b.addView(im,dp(size),dp(size));return im;
 }
 void actionIcon(LinearLayout b,String a){
  String pkg=a.startsWith("app:")?a.substring(4):a.equals("3")?"com.whatsapp":null;
  if(pkg!=null)try{
   Drawable d=getPackageManager().getApplicationIcon(pkg);ImageView im=new ImageView(this);
   im.setImageDrawable(d);b.addView(im,dp(44),dp(44));return;
  }catch(Exception ignored){}
  int n=pkg!=null?4:a.startsWith("tel:")?5:Integer.parseInt(a);
  ImageView im=icon(b,n,ink,44);im.setPadding(dp(10),dp(10),dp(10),dp(10));im.setBackground(shape(badge,24));
 }
 LinearLayout words(LinearLayout row,int start){
  LinearLayout w=box(row,false,0,0);weight(w);w.setPadding(dp(start),0,dp(8),0);return w;
 }
 Switch control(LinearLayout b,String label,boolean value){
  Switch sw=new Switch(this);sw.setContentDescription(label);sw.setChecked(value);sw.setMinHeight(dp(46));
  int[][] states={{android.R.attr.state_checked},{}};
  sw.setThumbTintList(new ColorStateList(states,new int[]{RED,dark?0xffb0b0b0:0xff737373}));
  sw.setTrackTintList(new ColorStateList(states,new int[]{RED,0x80787878}));
  sw.setSwitchMinWidth(dp(49));b.addView(sw);return sw;
 }
 void option(String title,String sub,String key,Runnable action){
  LinearLayout row=box(body,true,0,5);row.setPadding(dp(18),dp(12),dp(14),dp(12));row.setMinimumHeight(dp(63));
  LinearLayout w=words(row,0);text(w,title,16,ink,true);
  if(!sub.isEmpty())text(w,sub,13,muted,false).setPadding(0,dp(4),0,0);
  if(key==null){icon(row,23,muted,17);press(row,card,19,action);return;}
  Switch sw=control(row,title,s.getBoolean(key,false));press(row,card,19,sw::toggle);
  sw.setOnCheckedChangeListener((v,on)->{
   s.edit().putBoolean(key,on).apply();
   if(on&&key.equals("hang"))permissions(READ_PHONE_STATE,ANSWER_PHONE_CALLS);
   if(on&&key.equals("feedback"))Actions.feedback(this,0);
  });
 }
 protected void onCreate(Bundle state){
  super.onCreate(state);s=Actions.p(this);dark=s.getBoolean("dark",true);
  setTheme(dark?android.R.style.Theme_Material_NoActionBar:android.R.style.Theme_Material_Light_NoActionBar);
  bg=dark?0xff090909:0xffefefed;card=dark?0xff1c1c1c:Color.WHITE;
  ink=dark?0xfff5f5f3:0xff121212;muted=dark?0xffacacac:0xff606060;badge=dark?0xff333333:0xffededeb;
  getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(bg);
  getWindow().getDecorView().setSystemUiVisibility(dark?0:8208);
  ScrollView scroll=new ScrollView(this);scroll.setBackgroundColor(bg);
  body=box(null,false,0,0);body.setPadding(dp(18),dp(14),dp(18),dp(40));scroll.addView(body);
  setContentView(scroll);render();
 }
 protected void onResume(){super.onResume();Keys.connectionListener=this::status;s.registerOnSharedPreferenceChangeListener(this);status();
  if(Actions.has(this,CAMERA))try{Actions.watchFlash(this);}catch(Exception ignored){}
 }
 protected void onPause(){Keys.connectionListener=null;s.unregisterOnSharedPreferenceChangeListener(this);super.onPause();}
 public void onSharedPreferenceChanged(SharedPreferences p,String k){
  if("usb".equals(k))render();else status();
  if("time".equals(k)){
   int n=s.getInt("recent",-1);
   if(n<0||n>=4||buttons[n]==null)return;
   View v=buttons[n];v.setScaleX(.96f);v.setScaleY(.96f);v.animate().scaleX(1).scaleY(1).setDuration(260);
   for(int i=0;i<3;i++){
    View dot=dots[i];dot.animate().cancel();dot.setAlpha(i<=(n==3?2:n==1?1:0)?1f:.2f);
    dot.animate().alpha(.28f).setStartDelay(600).setDuration(350);
   }
  }
 }
 void status(){
  boolean on=Actions.enabled(this);
  source.setText(!on?"Shortcuts paused":Actions.bridge(this)?"USB helper selected":!Keys.connected?"Set up accessibility":s.getBoolean("test",false)?"Test mode":"Shortcuts active");
  long when=s.getLong("time",0);
  last.setText(when==0?"No taps yet":s.getString("last","")+"  "+android.text.format.DateFormat.format("HH:mm:ss",when));
 }
 void render(){
  body.removeAllViews();usb=Actions.bridge(this);
  LinearLayout top=box(body,true,0,0);
  weight(mono(top,"VIVO S1  /  SMART BUTTON",muted));
  ImageView theme=icon(top,22,ink,44);theme.setPadding(dp(11),dp(11),dp(11),dp(11));
  theme.setContentDescription(dark?"Use light theme":"Use dark theme");
  press(theme,card,22,()->{s.edit().putBoolean("dark",!dark).apply();recreate();});
  LinearLayout title=box(body,true,0,9);title.addView(new Matrix(this,ink),new LinearLayout.LayoutParams(0,dp(41),1));
  View period=new View(this);period.setBackground(shape(RED,7));title.addView(period,dp(11),dp(11));
  LinearLayout.LayoutParams end=(LinearLayout.LayoutParams)period.getLayoutParams();end.gravity=Gravity.BOTTOM;end.bottomMargin=dp(1);end.leftMargin=dp(6);
  LinearLayout panel=box(body,false,16,20);panel.setBackground(shape(ink,26));
  LinearLayout head=box(panel,true,0,0);
  source=text(head,"",20,bg,true);weight(source);source.setOnClickListener(v->setup());
  master=control(head,"Enable shortcuts",Actions.enabled(this));
  master.setOnCheckedChangeListener((v,on)->{Keys.cancelPending();s.edit().putBoolean("enabled",on).apply();});
  LinearLayout line=box(panel,true,0,5);
  last=mono(line,"",bg);weight(last);
  for(int i=0;i<3;i++){
   dots[i]=new View(this);dots[i].setBackground(shape(RED,6));dots[i].setAlpha(.28f);
   LinearLayout.LayoutParams dot=new LinearLayout.LayoutParams(dp(10),dp(10));dot.leftMargin=dp(5);line.addView(dots[i],dot);
  }
  section(body,"GESTURES");
  for(int j=0;j<3;j++){
   final int i=j==2&&!usb?3:j;
   String a=s.getString("key"+i,"0");
   LinearLayout row=box(body,true,15,6);buttons[i]=row;press(row,card,23,()->choose(i));
   actionIcon(row,a);LinearLayout w=words(row,14);
   mono(w,Actions.labels[i].toUpperCase(Locale.ROOT),muted);
   text(w,Actions.label(this,a),18,ink,true).setPadding(0,dp(3),0,0);
   icon(row,23,muted,17);
  }
  section(body,"CONTROLS");
  option("Test mode","Try gestures without running actions.","test",null);
  if(!usb)option("Tap interval",s.getInt("gap",360)+" ms between taps",null,this::timing);
  option("Haptic feedback","One short pulse per tap.","feedback",null);
  option("Lock screen shortcuts","Change actions while the lock screen is lit.",null,this::locked);
  option("End call on single tap","Overrides single tap during mobile calls, including while dialing.","hang",null);
  section(body,"SETUP");
  option("Button input",usb?"USB helper":"Accessibility · Holding counts as one tap",null,this::setup);
  option("Sound access","For silent and ring modes",null,()->startActivity(new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)));
  option("Local backup","Save or restore one setup on this phone.",null,this::backup);
  mono(body,"SIDEPRESS   /   1.1",muted).setPadding(dp(5),dp(24),0,0);
  status();
 }
 Dialog sheet(String title,LinearLayout content){
  Dialog dialog=new Dialog(this);dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
  LinearLayout shell=box(null,false,18,0);shell.setBackground(shape(card,28));
  LinearLayout head=box(shell,true,0,0);weight(text(head,title,22,ink,true));
  TextView close=text(head,"Close",15,muted,true);close.setPadding(dp(10),dp(12),dp(10),dp(12));
  press(close,card,22,dialog::dismiss);
  shell.addView(content,-1,-2);dialog.setContentView(shell);
  Window win=dialog.getWindow();win.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));win.setGravity(Gravity.BOTTOM);
  win.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
  win.setLayout(-1,-2);dialog.show();return dialog;
 }
 void locked(){
  LinearLayout b=box(null,false,0,0);Dialog d=sheet("Lock screen",b);
  text(b,"These apply while the lock screen is lit. Call controls still take priority.",14,muted,false);
  for(int n:new int[]{0,1,usb?2:3}){
   String key="locked"+n;
   LinearLayout row=box(b,true,14,8);LinearLayout w=words(row,0);
   mono(w,Actions.labels[n].toUpperCase(Locale.ROOT),muted);
   String locked=s.getString(key,null);
   text(w,locked==null?"Use normal action":locked.equals("0")?"Do nothing":Actions.label(this,locked),17,ink,true);
   icon(row,23,muted,17);
   press(row,badge,20,()->{
    int[] options={-1,0,2,12,13,14,19,20,6,7,8,10};
    String[] names=new String[options.length];
    for(int i=0;i<names.length;i++)names[i]=i==0?"Use normal action":options[i]==0?"Do nothing":Actions.names[options[i]];
    new AlertDialog.Builder(this).setTitle(Actions.labels[n]).setItems(names,(dialog,index)->{
     int k=options[index];d.dismiss();
     s.edit().putString(key,k<0?null:String.valueOf(k)).apply();
     if(k==2&&!Actions.has(this,CAMERA))permissions(CAMERA);else locked();
    }).show();
   });
  }
 }
 void backup(){
  SharedPreferences copy=getSharedPreferences("snapshot",0);
  long stamp=copy.getLong("saved",0);
  String date=stamp==0?"No saved setup yet.":"Saved "+android.text.format.DateFormat.format("dd MMM yyyy, HH:mm",stamp);
  AlertDialog.Builder dialog=new AlertDialog.Builder(this).setTitle("Local backup")
   .setMessage(date+"\n\nIncludes shortcuts, assigned phone numbers, tap timing, feedback, theme and call override. Stored privately in Sidepress and removed on uninstall. Saving replaces the previous copy.")
   .setNegativeButton("Cancel",null)
   .setPositiveButton(stamp==0?"Save":"Replace",(v,i)->{
    copySettings(s,copy.edit().clear()).putLong("saved",System.currentTimeMillis()).apply();
    Actions.note(this,"Setup saved");
   });
  if(stamp!=0)dialog.setNeutralButton("Restore",(v,i)->new AlertDialog.Builder(this)
   .setTitle("Restore saved setup?").setMessage("This replaces current assignments, including direct calls. Shortcuts will be paused so you can review them.")
   .setNegativeButton("Cancel",null).setPositiveButton("Restore",(a,j)->{
    Keys.cancelPending();copySettings(copy,s.edit()).putBoolean("enabled",false).apply();recreate();
   }).show());
  dialog.show();
 }
 SharedPreferences.Editor copySettings(SharedPreferences from,SharedPreferences.Editor out){
  for(int i=0;i<4;i++)for(String prefix:new String[]{"key","locked"}){
   String k=prefix+i;out.putString(k,from.getString(k,null));
  }
  for(String k:new String[]{"hang","feedback","dark"})out.putBoolean(k,from.getBoolean(k,k.equals("dark")));
  return out.putInt("gap",from.getInt("gap",360));
 }
 void timing(){
  LinearLayout b=box(null,false,0,0);
  Dialog d=sheet("Tap interval",b);
  text(b,"A longer interval gives you more time between taps. Single and double taps also take longer to run.",14,muted,false);
  TextView value=text(b,"",28,ink,true);value.setPadding(0,dp(16),0,dp(8));
  SeekBar bar=new SeekBar(this);bar.setMax(18);bar.setMinimumHeight(dp(48));
  bar.setThumbTintList(ColorStateList.valueOf(RED));bar.setProgressTintList(ColorStateList.valueOf(RED));
  bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
   public void onProgressChanged(SeekBar v,int n,boolean user){value.setText((240+n*20)+" ms");}
   public void onStartTrackingTouch(SeekBar v){}
   public void onStopTrackingTouch(SeekBar v){}
  });
  int gap=s.getInt("gap",360);bar.setProgress((gap-240)/20);value.setText(gap+" ms");b.addView(bar,-1,dp(52));
  LinearLayout actions=box(b,true,0,14);
  TextView reset=text(actions,"Reset to 360 ms",15,ink,true);weight(reset);reset.setMinHeight(dp(48));reset.setGravity(Gravity.CENTER_VERTICAL);
  reset.setOnClickListener(v->bar.setProgress(6));
  TextView save=text(actions,"Save",16,bg,true);save.setPadding(dp(30),dp(14),dp(30),dp(14));
  press(save,ink,25,()->{Keys.cancelPending();s.edit().putInt("gap",240+20*bar.getProgress()).apply();d.dismiss();render();});
 }
 void choose(int i){
  LinearLayout b=box(null,false,0,0);Dialog d=sheet(Actions.labels[i],b);
  ScrollView scroll=new ScrollView(this);b.addView(scroll,-1,(int)(getResources().getDisplayMetrics().heightPixels*.65));
  LinearLayout list=box(null,false,0,0);scroll.addView(list);
  String[] sections={"SHORTCUTS","MEDIA","SOUND","PHONE","SYSTEM"};
  int[][] order={{4,2,1,3,0},{12,13,14,19,20},{6,7,8,10},{11,5,9},{15,16,17,18}};
  for(int group=0;group<order.length;group++){
   section(list,sections[group]);
   for(int k:order[group]){
    LinearLayout r=box(list,true,0,3);r.setMinimumHeight(dp(54));r.setPadding(dp(6),0,dp(8),0);
    actionIcon(r,""+k);LinearLayout w=words(r,14);text(w,Actions.names[k],16,ink,false);
    String current=s.getString("key"+i,"0");
    if(current.equals(""+k)||(k==4&&current.startsWith("app:"))||(k==5&&current.startsWith("tel:")))text(r,"●",16,RED,true);
    press(r,card,22,()->{d.dismiss();assign(i,k);});
   }
  }
 }
 void assign(int i,int k){
  if(k==4){apps(i);return;}
  if(k==5){number(i);return;}
  save(i,""+k);
  if(k==1||k==2)permissions(CAMERA);
  if(k==9)permissions(ANSWER_PHONE_CALLS,READ_PHONE_STATE);
  if(k>=15&&k<=18&&!Keys.connected)Actions.note(this,"Enable Sidepress accessibility for system actions");
  if((k==6||k==8||k==10)&&!getSystemService(NotificationManager.class).isNotificationPolicyAccessGranted())
   Actions.note(this,"Open Sound access if the ringer won't change");
 }
 void apps(int i){
  LinearLayout b=box(null,false,0,0);Dialog d=sheet("Choose app",b);
  EditText search=new EditText(this);search.setSingleLine();search.setHint("Search apps");search.setTextColor(ink);search.setHintTextColor(muted);
  search.setBackground(shape(badge,24));search.setPadding(dp(18),dp(12),dp(18),dp(12));b.addView(search,-1,-2);
  TextView empty=text(b,"Loading apps…",15,muted,false);empty.setPadding(0,dp(18),0,0);
  ListView list=new ListView(this);list.setDivider(null);b.addView(list,-1,(int)(getResources().getDisplayMetrics().heightPixels*.55));
  list.setEmptyView(empty);
  PackageManager pm=getPackageManager();
  TreeMap<String,String> items=new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
  ArrayList<String> shown=new ArrayList<>();
  BaseAdapter adapter=new BaseAdapter(){
   public int getCount(){return shown.size();}
   public String getItem(int pos){return shown.get(pos);}
   public long getItemId(int pos){return pos;}
   public View getView(int pos,View old,ViewGroup parent){
    LinearLayout r=box(null,true,8,0);String name=getItem(pos);
    actionIcon(r,"app:"+items.get(name));text(words(r,12),name.split("\n")[0],16,ink,false);return r;
   }
  };
  list.setAdapter(adapter);
  Runnable filter=()->{
   String q=search.getText().toString().toLowerCase(Locale.ROOT).trim();shown.clear();
   for(String title:items.keySet())if(title.toLowerCase(Locale.ROOT).contains(q))shown.add(title);
   adapter.notifyDataSetChanged();
  };
  search.addTextChangedListener(new android.text.TextWatcher(){
   public void beforeTextChanged(CharSequence a,int b,int c,int d){}
   public void onTextChanged(CharSequence a,int b,int c,int d){filter.run();}
   public void afterTextChanged(android.text.Editable a){}
  });
  list.setOnItemClickListener((parent,v,pos,id)->{save(i,"app:"+items.get(shown.get(pos)));d.dismiss();});
  new Thread(()->{
   Map<String,String> found=new HashMap<>();
   for(ResolveInfo r:pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0)){
    String pkg=r.activityInfo.packageName;found.put(r.loadLabel(pm)+"\n"+pkg,pkg);
   }
   runOnUiThread(()->{if(d.isShowing()){items.putAll(found);empty.setText("No matching apps");filter.run();}});
  }).start();
 }
 void setup(){
  new AlertDialog.Builder(this).setTitle("Button input").setMessage("Accessibility uses single, double and triple taps. Leave Sidepress enabled in Accessibility. Tap within your selected interval. A hold counts as a single tap.\n\nFor a true long press instead of triple tap, run Start-Button.ps1 from your PC after each restart. The two shortcuts are saved separately.")
   .setPositiveButton("Accessibility",(d,w)->{s.edit().putBoolean("usb",false).apply();startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));})
   .setNegativeButton("Close",null).show();
 }
 void permissions(String... list){for(String name:list)if(!Actions.has(this,name)){requestPermissions(list,1);break;}}
 void save(int i,String a){s.edit().putString("key"+i,a).apply();render();}
 void number(int i){
  EditText field=new EditText(this);field.setInputType(android.text.InputType.TYPE_CLASS_PHONE);field.setHint("Phone number");
  new AlertDialog.Builder(this).setTitle("Direct mobile call").setView(field).setPositiveButton("Review",(d,w)->{
   String n=field.getText().toString().replaceAll("[ ()-]","");
   if(!n.matches("[+]?([0-9]{7,15})")||getSystemService(android.telephony.TelephonyManager.class).isEmergencyNumber(n)){
    Actions.note(this,"Enter a valid non-emergency phone number");return;}
   new AlertDialog.Builder(this).setTitle("Call "+n+"?").setMessage(Actions.labels[i]+" will call this number immediately when unlocked. No further prompt will appear.").setPositiveButton("Assign",(x,y)->{save(i,"tel:"+n);permissions(CALL_PHONE,READ_PHONE_STATE);}).setNegativeButton("Cancel",null).show();
  }).setNegativeButton("Cancel",null).show();
 }
}
