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
  String id=switch(kind){case "back","forward","close","search","settings","shield","shield-active","menu","globe","history","info","link","lock","new-tab","close-tab","screen-mirror","qr-scan","choose-screen","language","diagnostics","dns","favorite-remove","copy"->kind;case "smartphone"->"phone-device";case "palette"->"theme-intermediate";case "reload"->"refresh";case "arrow"->"forward";case "cast"->"send-media";case "film"->"media-detect";case "star"->"favorite";case "monitor"->"tv-device";default->"";};
  if(org.zapnoria.remote.FormGlyph.draw(c,p,id)){c.restore();return;}
  Path x=new Path();
  switch(kind){
   case "back":x.moveTo(15,5);x.lineTo(8,12);x.lineTo(15,19);break;
   case "forward":x.moveTo(9,5);x.lineTo(16,12);x.lineTo(9,19);break;
   case "arrow":x.moveTo(4,12);x.lineTo(19,12);x.moveTo(13,6);x.lineTo(19,12);x.lineTo(13,18);break;
   case "reload":c.drawArc(5,5,19,19,35,290,false,p);x.moveTo(19,4);x.lineTo(19,11);x.lineTo(12,11);break;
   case "cast":x.moveTo(3,9);x.lineTo(3,5);x.lineTo(21,5);x.lineTo(21,18);x.lineTo(13,18);c.drawArc(-4,9,14,27,270,90,false,p);c.drawArc(0,13,6,19,270,90,false,p);break;
   case "close":x.moveTo(6,6);x.lineTo(18,18);x.moveTo(18,6);x.lineTo(6,18);break;
   case "search":c.drawCircle(10,10,6,p);x.moveTo(14.5f,14.5f);x.lineTo(20,20);break;
   case "film":c.drawRoundRect(3,5,21,19,3,3,p);x.moveTo(10,9);x.lineTo(15,12);x.lineTo(10,15);x.close();break;
   case "shield":x.moveTo(12,3);x.lineTo(20,6);x.lineTo(20,12);x.quadTo(20,17,12,21);x.quadTo(4,17,4,12);x.lineTo(4,6);x.close();x.moveTo(8,12);x.lineTo(11,15);x.lineTo(16,10);break;
   case "star":x.moveTo(12,3);x.lineTo(15,9);x.lineTo(22,10);x.lineTo(17,15);x.lineTo(18,21);x.lineTo(12,18);x.lineTo(6,21);x.lineTo(7,15);x.lineTo(2,10);x.lineTo(9,9);x.close();break;
   case "history":c.drawArc(4,4,21,21,220,310,false,p);x.moveTo(3,4);x.lineTo(3,10);x.lineTo(9,10);x.moveTo(12,7);x.lineTo(12,13);x.lineTo(16,15);break;
   case "monitor":c.drawRoundRect(3,4,21,17,2,2,p);x.moveTo(12,17);x.lineTo(12,21);x.moveTo(7,21);x.lineTo(17,21);break;
   case "palette":c.drawCircle(12,12,9,p);c.drawCircle(8,9,1,p);c.drawCircle(13,7,1,p);c.drawCircle(17,11,1,p);c.drawCircle(9,15,1,p);break;
   case "globe":c.drawCircle(12,12,9,p);c.drawOval(8,3,16,21,p);x.moveTo(3,12);x.lineTo(21,12);break;
   case "info":c.drawCircle(12,12,9,p);c.drawCircle(12,7.5f,.6f,p);x.moveTo(12,11);x.lineTo(12,16);break;
   case "settings":c.drawCircle(12,12,3,p);for(int i=0;i<8;i++){double a=Math.PI*i/4;x.moveTo(12+(float)Math.cos(a)*7,12+(float)Math.sin(a)*7);x.lineTo(12+(float)Math.cos(a)*10,12+(float)Math.sin(a)*10);}c.drawCircle(12,12,7,p);break;
   case "menu":p.setStyle(Paint.Style.FILL);for(int i=0;i<3;i++)c.drawCircle(5+7*i,12,1.45f,p);break;
  }c.drawPath(x,p);c.restore();
 }
 public void setAlpha(int alpha){p.setAlpha(alpha);}public void setColorFilter(ColorFilter filter){p.setColorFilter(filter);}public int getOpacity(){return PixelFormat.TRANSLUCENT;}
}
