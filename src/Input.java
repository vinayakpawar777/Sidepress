package local.sidepress;
import android.content.*;
public class Input extends BroadcastReceiver {
 private static long until;
 static boolean probing(){return android.os.SystemClock.elapsedRealtime()<until;}
 public void onReceive(Context c,Intent i){
  int n=i.getIntExtra("gesture",-5);
  if(n==-2){
   until=android.os.SystemClock.elapsedRealtime()+180000;
   Actions.p(c).edit().putBoolean("usb",false).apply();
   return;
  }
  if(n==-3){until=0;return;}
  if(n==-1)Actions.p(c).edit().putInt("boot",Actions.boot(c)).putBoolean("usb",true).apply();
  else if(n>=0&&n<3&&Actions.bridge(c))Actions.run(c,n);
 }
}
