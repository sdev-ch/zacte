/* SPDX-License-Identifier: GPL-3.0-or-later */
package org.zapnoria.geckolab;
import android.graphics.*;
import android.graphics.drawable.Drawable;
final class ChromeIcon extends Drawable {
 private final String kind;private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);private final int size;private int color;
 ChromeIcon(String kind,int color,int size){this.kind=kind;this.color=color;this.size=size;}
 public int getIntrinsicWidth(){return size;}public int getIntrinsicHeight(){return size;}
 public boolean isStateful(){return true;}
 protected boolean onStateChange(int[] state){invalidateSelf();return true;}
 public void draw(Canvas c){c.save();c.translate(getBounds().left,getBounds().top);c.scale(getBounds().width()/24f,getBounds().height()/24f);
  p.setColor(color);boolean enabled=false;for(int s:getState())if(s==android.R.attr.state_enabled)enabled=true;p.setAlpha(enabled?255:85);p.setStrokeWidth(1.8f);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);p.setStyle(Paint.Style.STROKE);
  Path x=new Path();
  switch(kind){
   case "back":x.moveTo(15,5);x.lineTo(8,12);x.lineTo(15,19);break;
   case "forward":x.moveTo(9,5);x.lineTo(16,12);x.lineTo(9,19);break;
   case "arrow":x.moveTo(4,12);x.lineTo(19,12);x.moveTo(13,6);x.lineTo(19,12);x.lineTo(13,18);break;
   case "reload":c.drawArc(5,5,19,19,35,290,false,p);x.moveTo(19,4);x.lineTo(19,11);x.lineTo(12,11);break;
   case "cast":x.moveTo(3,9);x.lineTo(3,5);x.lineTo(21,5);x.lineTo(21,18);x.lineTo(13,18);c.drawArc(-4,9,14,27,270,90,false,p);c.drawArc(0,13,6,19,270,90,false,p);break;
   case "menu":p.setStyle(Paint.Style.FILL);for(int i=0;i<3;i++)c.drawCircle(5+7*i,12,1.45f,p);break;
  }c.drawPath(x,p);c.restore();
 }
 public void setAlpha(int alpha){p.setAlpha(alpha);}public void setColorFilter(ColorFilter filter){p.setColorFilter(filter);}public int getOpacity(){return PixelFormat.TRANSLUCENT;}
}
