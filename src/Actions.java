package local.sidepress;
import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.hardware.camera2.*;
import android.media.AudioManager;
import android.net.Uri;
import android.os.*;
import android.provider.*;
import android.telecom.TelecomManager;
import android.telephony.TelephonyManager;
import android.widget.Toast;
import static android.Manifest.permission.*;

final class Actions {
 static final String[] labels={"Single tap","Double tap","Long press","Triple tap"};
 static final String[] names={"Unassigned","Camera","Flashlight","WhatsApp","Open another app","Call a number","Silent","Vibrate","Ring","End active call","Cycle sound modes","Open dialer","Play / pause","Next track","Previous track","Screenshot","Notifications","Quick settings","Lock screen","Volume up","Volume down"};
 static final int[] media={android.view.KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE,android.view.KeyEvent.KEYCODE_MEDIA_NEXT,android.view.KeyEvent.KEYCODE_MEDIA_PREVIOUS};
 static final int[] system={android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_TAKE_SCREENSHOT,
  android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_NOTIFICATIONS,
  android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_QUICK_SETTINGS,
  android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_LOCK_SCREEN};
 static void feedback(Context c,int n){
  if(!p(c).getBoolean("feedback",false))return;
  long[] pattern=n==3?new long[]{0,18,55,18,55,18}:n==1?new long[]{0,18,55,18}:new long[]{0,n==2?55:18};
  try{c.getSystemService(Vibrator.class).vibrate(VibrationEffect.createWaveform(pattern,-1));}catch(RuntimeException ignored){}
 }
 static SharedPreferences p(Context c){return c.getSharedPreferences("side",0);}
 static int boot(Context c){return Settings.Global.getInt(c.getContentResolver(),"boot_count",0);}
 static boolean bridge(Context c){return p(c).getBoolean("usb",false)&&p(c).getInt("boot",-1)==boot(c);}
 static boolean has(Context c,String x){return c.checkSelfPermission(x)==0;}
 static String label(Context c,String a){
  if(a.startsWith("tel:"))return "Call "+a.substring(4);
  if(a.startsWith("app:")){
   PackageManager pm=c.getPackageManager();
   try{return pm.getApplicationLabel(pm.getApplicationInfo(a.substring(4),0)).toString();}
   catch(Exception e){return "App unavailable";}
  }
  return names[Integer.parseInt(a)];
 }
 static void note(Context c,String message){Toast.makeText(c,message,Toast.LENGTH_SHORT).show();}
 static String flashId;
 static boolean lit;
 static void watchFlash(Context c) throws Exception {
  if(flashId!=null)return;
  CameraManager m=c.getSystemService(CameraManager.class);
  for(String id:m.getCameraIdList()){
   CameraCharacteristics info=m.getCameraCharacteristics(id);
   if(Boolean.TRUE.equals(info.get(CameraCharacteristics.FLASH_INFO_AVAILABLE))&&Integer.valueOf(1).equals(info.get(CameraCharacteristics.LENS_FACING))){
    m.registerTorchCallback(new CameraManager.TorchCallback(){
     public void onTorchModeChanged(String camera,boolean on){if(camera.equals(flashId))lit=on;}
     public void onTorchModeUnavailable(String camera){if(camera.equals(flashId))lit=false;}
    },new Handler(Looper.getMainLooper()));
    flashId=id;return;
   }
  }
  throw new Exception("No rear flash");
 }
 static void launch(Context c,Intent i){
  if(i==null)throw new ActivityNotFoundException();
  c.startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
 }
 static boolean enabled(Context c){return p(c).getBoolean("enabled",true);}
 static void run(Context c,int n){
  if(!enabled(c))return;
  SharedPreferences s=p(c);
  String a=s.getString("key"+n,"0");
  boolean override=c.getSystemService(KeyguardManager.class).isKeyguardLocked()&&s.contains("locked"+n);
  if(override)a=s.getString("locked"+n,a);
  boolean test=Input.probing()||s.getBoolean("test",false);
  boolean quiet=override&&a.equals("0");
  if(!quiet||test)feedback(c,n);
  s.edit().putInt("recent",n).putString("last",labels[n]+(test?" · Test":"")).putLong("time",System.currentTimeMillis()).apply();
  if(test){note(c,labels[n]+" detected");return;}
  try{
   TelecomManager phone=c.getSystemService(TelecomManager.class);
   if((s.getBoolean("hang",false)&&n==0)||a.equals("9")){
    if(!has(c,READ_PHONE_STATE)||!has(c,ANSWER_PHONE_CALLS)){note(c,"Allow Phone access in Sidepress");return;}
    if(c.getSystemService(TelephonyManager.class).getCallState()==TelephonyManager.CALL_STATE_OFFHOOK){
     if(!phone.endCall())note(c,"Android couldn't end this call");
     return;
    }
    if(a.equals("9")){note(c,"No active mobile call");return;}
    if(phone.isInCall())return;
   }
   if(a.startsWith("tel:")){
    if(c.getSystemService(KeyguardManager.class).isKeyguardLocked()){note(c,"Unlock to call");return;}
    if(!has(c,CALL_PHONE)||phone.isInCall()){note(c,"Check Phone permission or current call");return;}
    phone.placeCall(Uri.parse(a),new Bundle());return;
   }
   if(a.startsWith("app:")){launch(c,c.getPackageManager().getLaunchIntentForPackage(a.substring(4)));return;}
   int k=Integer.parseInt(a);
   switch(k){
    case 0: if(!quiet)note(c,labels[n]+" detected");break;
    case 1: launch(c,new Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA));break;
    case 2:
     if(!has(c,CAMERA)){note(c,"Allow Camera access in Sidepress");return;}
     watchFlash(c);
     c.getSystemService(CameraManager.class).setTorchMode(flashId,!lit);break;
    case 3: launch(c,c.getPackageManager().getLaunchIntentForPackage("com.whatsapp"));break;
    case 6:case 7:case 8:case 10:
     AudioManager audio=c.getSystemService(AudioManager.class);
     int mode=k==10?(audio.getRingerMode()+1)%3:k-6;
     audio.setRingerMode(mode);note(c,names[audio.getRingerMode()+6]);break;
    case 11: launch(c,new Intent(Intent.ACTION_DIAL,Uri.parse("tel:")));break;
    case 12:case 13:case 14:
     AudioManager player=c.getSystemService(AudioManager.class);
     long now=SystemClock.uptimeMillis();
     for(int edge=0;edge<=1;edge++) player.dispatchMediaKeyEvent(new android.view.KeyEvent(now,now,edge,media[k-12],0));
     break;
    case 15:case 16:case 17:case 18:
     if(Keys.active==null||!Keys.active.performGlobalAction(system[k-15]))
      note(c,"System action unavailable. Check Sidepress accessibility.");
     break;
    case 19:case 20:
     c.getSystemService(AudioManager.class).adjustStreamVolume(AudioManager.STREAM_MUSIC,k==19?1:-1,AudioManager.FLAG_SHOW_UI);
     break;
   }
  }catch(ActivityNotFoundException e){note(c,"App unavailable");}
  catch(SecurityException e){note(c,"Check permissions and Do Not Disturb access in Sidepress");}
  catch(Exception e){note(c,"Action unavailable · "+e.getClass().getSimpleName());}
 }
}
