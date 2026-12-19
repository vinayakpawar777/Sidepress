package local.sidepress;
import android.accessibilityservice.AccessibilityService;
import android.view.*;
import android.view.accessibility.AccessibilityEvent;
import android.os.Handler;
public class Keys extends AccessibilityService implements Gestures.Clock {
 static Keys active;
 static void cancelPending(){if(active!=null)active.keys.cancel();}
 static boolean connected;
 static Runnable connectionListener;
 private void connectionChanged(boolean ready){
  connected=ready;
  active=ready?this:null;
  if(connectionListener!=null)connectionListener.run();
 }
 int[] counts=new int[4];
 protected void dump(java.io.FileDescriptor fd,java.io.PrintWriter w,String[] args){
  w.println("Sidepress connected="+connected+" helper="+Actions.bridge(this)+" test="+Input.probing()+" enabled="+Actions.enabled(this));
  w.println("Taps this session: "+counts[0]+" single, "+counts[1]+" double, "+counts[3]+" triple");
 }
 final Handler h=new Handler(android.os.Looper.getMainLooper());
 final Taps keys=new Taps(this);
 public void later(Runnable r,int ms){h.postDelayed(r,ms);}
 public void fire(int n){if(Actions.enabled(this)&&!Actions.bridge(this)){counts[n]++;Actions.run(this,n);}}
 protected void onServiceConnected(){connectionChanged(true);}
 public void onDestroy(){if(active==this)connectionChanged(false);keys.cancel();super.onDestroy();}
 public void onInterrupt(){keys.cancel();}
 public void onAccessibilityEvent(AccessibilityEvent e){}
 protected boolean onKeyEvent(KeyEvent e){
  if(e.getScanCode()!=600||!Actions.enabled(this)||Actions.bridge(this))return false;
  if(!e.isCanceled()&&e.getAction()==KeyEvent.ACTION_DOWN&&e.getRepeatCount()==0)
   keys.tap(e.getEventTime(),Actions.p(this).getInt("gap",360));
  return false;
 }
}
