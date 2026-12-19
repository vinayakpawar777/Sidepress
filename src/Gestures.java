package local.sidepress;
public final class Gestures {
 public interface Clock { void later(Runnable r,int ms); void fire(int gesture); }
 final Clock clock;
 private int generation;
 private boolean held, waiting;
 public Gestures(Clock c){clock=c;}
 public synchronized void cancel(){generation++; held=waiting=false;}
 public synchronized void edge(boolean down){
  if(down==held)return;
  held=down;
  final int ticket=++generation;
  if(down) {
   clock.later(()->expire(ticket,2),600);
  } else if(waiting){
   waiting=false;
   clock.fire(1);
  } else {
   waiting=true;
   clock.later(()->expire(ticket,0),320);
  }
 }
 private synchronized void expire(int ticket,int action){
  if(generation!=ticket)return;
  cancel();
  clock.fire(action);
 }
}
