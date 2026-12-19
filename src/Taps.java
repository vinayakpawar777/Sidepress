package local.sidepress;

// The Vivo AI key supplies only ACTION_DOWN to accessibility services.
final class Taps {
 private final Gestures.Clock clock;
 private int count, generation;
 private long last;
 Taps(Gestures.Clock c){clock=c;}
 void cancel(){count=0;generation++;}
 void tap(long time){tap(time,360);}
 void tap(long time,int interval){
  if(count>0&&time-last>interval)finish();
  if(count>0&&time<=last)return;
  last=time;
  if(++count==3){finish();return;}
  int ticket=++generation;
  clock.later(()->{if(ticket==generation)finish();},interval);
 }
 private void finish(){
  int action=count==3?3:count-1;
  cancel();
  clock.fire(action);
 }
}
