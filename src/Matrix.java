package local.sidepress;
import android.content.Context;
import android.graphics.*;
import android.view.View;

// Five columns per glyph, seven rows. Each bit lights one dot.
final class Matrix extends View {
 private static final int[][] letters={
  {15,16,16,14,1,1,30},{31,4,4,4,4,4,31},{30,17,17,17,17,17,30},
  {31,16,16,30,16,16,31},{30,17,17,30,16,16,16},{30,17,17,30,20,18,17}};
 private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
 private final int[] title={0,1,2,3,4,5,3,0,0};
 Matrix(Context c,int color){super(c);paint.setColor(color);setContentDescription("Sidepress");setAccessibilityHeading(true);}
 protected void onDraw(Canvas canvas){
  float step=Math.min(getWidth()/53f,getHeight()/7f);
  float y0=(getHeight()-6*step)/2;
  for(int i=0;i<title.length;i++)for(int y=0;y<7;y++)for(int x=0;x<5;x++)
   if((letters[title[i]][y]&(16>>x))!=0)canvas.drawCircle((i*6+x+.5f)*step,y0+y*step,step*.39f,paint);
 }
}
