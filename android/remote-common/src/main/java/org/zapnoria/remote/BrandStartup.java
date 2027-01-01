/* SPDX-License-Identifier: Apache-2.0 */
package org.zapnoria.remote;

import android.app.Activity;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.Typeface;
import android.os.Build;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import androidx.core.graphics.PathParser;

/** Native equivalent of the approved Web Player two-stroke arrival. No network or sound. */
public class BrandStartup extends View {
 public static final long HOLD_MS=740, EXIT_MS=180;
 private static final long HOOK_MS=620, LOWER_DELAY_MS=55, WORD_DELAY_MS=150, WORD_MS=480;
 private static final String UPPER="M32,33 L82,33 Q99,33,99,48 Q99,55,91,61 L61,82";
 private static final String LOWER="M96,95 L46,95 Q29,95,29,80 Q29,73,37,67 L67,46";
 private final Path upper=PathParser.createPathFromPathData(UPPER);
 private final Path lower=PathParser.createPathFromPathData(LOWER);
 private final PathMeasure upperMeasure=new PathMeasure(upper,false),lowerMeasure=new PathMeasure(lower,false);
 private final Path segment=new Path();
 private final Paint ink=new Paint(Paint.ANTI_ALIAS_FLAG);
 private final PathInterpolator ease=new PathInterpolator(.2f,.72f,.2f,1f);
 private final PathInterpolator wordEase=new PathInterpolator(.25f,.1f,.25f,1f);
 private final boolean motion,autoDismiss;
 private long firstFrame=-1;
 private final Runnable finish=this::fadeAndRemove;
 private void fadeAndRemove(){
  if(getParent() instanceof ViewGroup){
   if(!motion){remove();return;}
   animate().alpha(0f).setDuration(EXIT_MS).withEndAction(this::remove).start();
  }
 }
 public BrandStartup(Context context,boolean motion){this(context,motion,false);}
 private BrandStartup(Context context,boolean motion,boolean autoDismiss){
  super(context);this.motion=motion;this.autoDismiss=autoDismiss;
  setBackgroundColor(Color.BLACK);setClickable(false);setFocusable(false);
  setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
 }
 public static boolean motionEnabled(){return Build.VERSION.SDK_INT<26||ValueAnimator.areAnimatorsEnabled();}
 /** Already-ready native shells: show a finite, noninteractive overlay on a cold launch only. */
 public static void show(Activity activity){
  if(!motionEnabled()||Intent.ACTION_SEND.equals(activity.getIntent().getAction()))return;
  BrandStartup mark=new BrandStartup(activity,true,true);
  activity.addContentView(mark,new FrameLayout.LayoutParams(-1,-1));
 }
 public long remainingMillis(){
  return !motion?0:firstFrame<0?HOLD_MS:Math.max(0,HOLD_MS-(SystemClock.uptimeMillis()-firstFrame));
 }
 private void remove(){if(getParent() instanceof ViewGroup)((ViewGroup)getParent()).removeView(this);}
 @Override protected void onDetachedFromWindow(){removeCallbacks(finish);animate().cancel();super.onDetachedFromWindow();}
 private float dp(float n){return n*getResources().getDisplayMetrics().density;}
 private float progress(long age,long delay,long duration,PathInterpolator curve){
  if(!motion)return 1f;
  return curve.getInterpolation(Math.max(0f,Math.min(1f,(age-delay)/(float)duration)));
 }
 @Override protected void onDraw(Canvas canvas){
  super.onDraw(canvas);
  if(getWidth()<=0||getHeight()<=0)return;
  long now=SystemClock.uptimeMillis();
  if(firstFrame<0){firstFrame=now;if(autoDismiss)postDelayed(finish,HOLD_MS);}
  long age=now-firstFrame;
  float size=Math.min(dp(144),Math.min(getWidth()*.8f,getHeight()*.65f));
  float wordSize=Math.min(28*getResources().getDisplayMetrics().scaledDensity,getHeight()*.16f);
  ink.setTypeface(Build.VERSION.SDK_INT>=28?Typeface.create(Typeface.DEFAULT,600,false):Typeface.create("sans-serif-medium",Typeface.NORMAL));
  ink.setTextSize(wordSize);Paint.FontMetrics fm=ink.getFontMetrics();
  float wordHeight=fm.descent-fm.ascent;
  float box=size+dp(8),top=(getHeight()-box-dp(8)-wordHeight)/2f;
  canvas.save();canvas.translate((getWidth()-size)/2f,top+dp(4));canvas.scale(size/128f,size/128f);
  hook(canvas,upperMeasure,1,progress(age,0,HOOK_MS,ease));
  hook(canvas,lowerMeasure,-1,progress(age,LOWER_DELAY_MS,HOOK_MS,ease));
  canvas.restore();
  float w=progress(age,WORD_DELAY_MS,WORD_MS,wordEase);
  ink.setStyle(Paint.Style.FILL);ink.setColor(Color.WHITE);ink.setAlpha(Math.round(255*w));ink.setTextAlign(Paint.Align.CENTER);
  canvas.drawText("Zacte",getWidth()/2f,top+box+dp(8)-fm.ascent+dp(5)*(1-w),ink);
  ink.setAlpha(255);
  if(motion&&age<HOOK_MS+LOWER_DELAY_MS&&isShown()&&getWindowVisibility()==VISIBLE)postInvalidateOnAnimation();
 }
 private void hook(Canvas canvas,PathMeasure measure,int sign,float p){
  if(p<=0)return;
  canvas.save();float r=1-p;canvas.translate(sign*11*r,-sign*9*r);canvas.rotate(-sign*12*r,64,64);
  segment.reset();measure.getSegment(0,measure.getLength()*p,segment,true);
  ink.setStyle(Paint.Style.STROKE);ink.setStrokeWidth(10);ink.setStrokeCap(Paint.Cap.ROUND);ink.setStrokeJoin(Paint.Join.ROUND);
  ink.setColor(Color.WHITE);ink.setAlpha(255);canvas.drawPath(segment,ink);canvas.restore();
 }
}
