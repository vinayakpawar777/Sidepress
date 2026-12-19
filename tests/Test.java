package local.sidepress;
import java.util.*;
public class Test implements Gestures.Clock {
 int now;
 TreeMap<Integer,Runnable> timers=new TreeMap<>();
 String results="";
 Gestures g=new Gestures(this);
 public void later(Runnable r,int ms){timers.put(now+ms,r);}
 public void fire(int i){results+=i;}
 void tick(int ms){
  now+=ms;
  while(!timers.isEmpty()&&timers.firstKey()<=now)timers.pollFirstEntry().getValue().run();
 }
 void press(int ms){g.edge(true);tick(ms);g.edge(false);}
 void run(){
  press(100);tick(330);
  press(100);tick(150);press(100);tick(900);
  press(800);tick(900);
  g.edge(true);g.cancel();tick(1000);
  press(90);tick(350);press(90);tick(350);
  if(!results.equals("01200"))throw new AssertionError(results);
  Taps t=new Taps(this);
  t.tap(now);tick(400);
  t.tap(now);tick(230);t.tap(now);tick(500);
  t.tap(now);tick(175);t.tap(now);tick(180);t.tap(now);tick(500);
  t.tap(now);t.cancel();tick(500);
  if(!results.equals("01200013"))throw new AssertionError(results);
  t.tap(now,500);tick(440);t.tap(now,500);tick(510);
  t.tap(now,240);tick(250);t.tap(now,240);tick(250);
  t.tap(now,360);tick(230);t.tap(now,360);tick(230);t.tap(now,360);tick(500);
  if(!results.equals("012000131003"))throw new AssertionError(results);
  System.out.println("Gesture tests passed");
 }
 public static void main(String[] args){new Test().run();}
}
