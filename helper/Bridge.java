package local.sidepress;
import java.io.*;
import java.util.concurrent.*;
public class Bridge implements Gestures.Clock {
 final ScheduledExecutorService timer=Executors.newSingleThreadScheduledExecutor();
 final ExecutorService sender=Executors.newSingleThreadExecutor();
 public void later(Runnable task,int ms){timer.schedule(task,ms,TimeUnit.MILLISECONDS);}
 public void fire(int g){
  sender.execute(()->{
   try {
    Process p=new ProcessBuilder("/system/bin/am","broadcast","--user","0","--allow-background-activity-starts","--receiver-foreground","-n","local.sidepress/.Input","--ei","gesture",String.valueOf(g)).redirectOutput(new File("/dev/null")).redirectError(ProcessBuilder.Redirect.INHERIT).start();
    p.waitFor();
   }catch(Exception ex){ex.printStackTrace();}
  });
 }
 public static void main(String[] args)throws Exception{
  Bridge b=new Bridge();
  if(args[0].equals("test")){
   Gestures demo=new Gestures(new Bridge(){
    public void fire(int n){System.out.println("Test gesture "+n);}
   });
   boolean down=true;
   for(int duration:new int[]{100,450,100,100,100,450,800,100}){
    edge(demo,"EV_KEY 0258 "+(down?"DOWN":"UP"));down=!down;
    Thread.sleep(duration);
   }
   System.exit(0);
  }
  Gestures keys=new Gestures(b);
  Process p=new ProcessBuilder("/system/bin/getevent","-l",args[0]).start();
  BufferedReader in=new BufferedReader(new InputStreamReader(p.getInputStream()));
  b.fire(-1);
  String line;
  while((line=in.readLine())!=null)edge(keys,line);
  System.exit(1);
 }
 static void edge(Gestures keys,String line){
   if(!line.contains("EV_KEY")||!line.contains("0258"))return;
   if(line.contains("DOWN"))keys.edge(true);
   if(line.contains("UP"))keys.edge(false);
 }
}
