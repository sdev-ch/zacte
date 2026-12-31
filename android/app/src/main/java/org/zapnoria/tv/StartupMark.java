/* SPDX-License-Identifier: Apache-2.0 */
package org.zapnoria.tv;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.SystemClock;
import android.view.View;
import androidx.core.graphics.PathParser;
/** Same canonical two-hook geometry as branding/icons.json; finite, interruptible motion. */
final class StartupMark extends View {
 private static final long DURATION=720;
 private final Path upper=PathParser.createPathFromPathData("M32,33 L82,33 Q99,33,99,48 Q99,55,91,61 L61,82");
 private final Path lower=PathParser.createPathFromPathData("M96,95 L46,95 Q29,95,29,80 Q29,73,37,67 L67,46");
 private final Paint ink=new Paint(Paint.ANTI_ALIAS_FLAG);
 private final boolean motion;
 private final long started=SystemClock.uptimeMillis();
 StartupMark(Context context,int color,boolean motion){super(context);this.motion=motion;setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
 @Override protected void onDraw(Canvas c){super.onDraw(c);float size=Math.min(getWidth(),getHeight());if(size<=0)return;float t=motion?Math.min(1f,(SystemClock.uptimeMillis()-started)/(float)DURATION):1f;float left=1f-t;float remaining=left*left*left;c.save();c.translate((getWidth()-size)/2f,(getHeight()-size)/2f);c.scale(size/128f,size/128f);ink.setStyle(Paint.Style.FILL);ink.setColor(Color.WHITE);c.drawRoundRect(3,3,125,125,25,25,ink);hook(c,upper,1,remaining);hook(c,lower,-1,remaining);c.restore();if(t<1f&&isShown()&&getWindowVisibility()==VISIBLE)postInvalidateOnAnimation();}
 private void hook(Canvas c,Path p,int sign,float r){c.save();c.translate(sign*11*r,-sign*17*r);c.rotate(-sign*23*r,64,64);c.scale(1-.22f*r,1-.06f*r,64,64);ink.setStyle(Paint.Style.STROKE);ink.setStrokeWidth(13);ink.setStrokeCap(Paint.Cap.ROUND);ink.setStrokeJoin(Paint.Join.ROUND);if(r>0){c.save();c.translate(3*r,5*r);ink.setColor(Color.rgb(142,142,147));ink.setAlpha(Math.round(166*r));c.drawPath(p,ink);c.restore();}ink.setColor(Color.BLACK);ink.setAlpha(Math.round(255*(1-.75f*r)));c.drawPath(p,ink);c.restore();}
}
