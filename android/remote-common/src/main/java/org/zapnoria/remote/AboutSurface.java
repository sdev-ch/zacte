/* SPDX-License-Identifier: Apache-2.0 */
package org.zapnoria.remote;
import android.app.*;
import android.content.*;
import android.graphics.Color;
import android.graphics.drawable.*;
import android.net.Uri;
import android.view.*;
import android.widget.*;

/** Native, bounded credits surface, with original theme-tinted artwork and explicit close. */
public final class AboutSurface {
 private static int dp(Activity a,float n){return Math.round(n*a.getResources().getDisplayMetrics().density);}
 private static GradientDrawable shape(Activity a,int top,int bottom,int radius,int stroke){GradientDrawable d=new GradientDrawable();d.setColor(top);d.setCornerRadius(dp(a,radius));if(stroke!=0)d.setStroke(dp(a,1),stroke);return d;}
 private static TextView text(Activity a,String value,int size,int color){TextView t=new TextView(a);t.setText(value);t.setTextSize(size);t.setTextColor(color);return t;}
 private static Button action(Activity a,String label,FormColors form){Button b=new Button(a);b.setText(label);b.setAllCaps(false);b.setTextSize(14);b.setTextColor(form.text);b.setMinHeight(dp(a,48));b.setMinimumHeight(dp(a,48));StateListDrawable d=new StateListDrawable();d.addState(new int[]{android.R.attr.state_focused},shape(a,form.hover,form.hover,12,form.focus));d.addState(new int[]{android.R.attr.state_pressed},shape(a,form.pressed,form.pressed,12,form.focus));d.addState(new int[]{},shape(a,form.raised,form.raised,12,form.controlBorder));b.setBackground(d);return b;}
 public static AlertDialog create(Activity a,int logo,int accent,boolean tv,String product,String credits,String closeLabel){
  return create(a,logo,FormColors.DARK,tv,product,credits,closeLabel);
 }
 public static AlertDialog create(Activity a,int logo,FormColors form,boolean tv,String product,String credits,String closeLabel){
  final int signatureInk=form.text;
  FrameLayout frame=new FrameLayout(a);frame.setBackground(shape(a,form.surface,form.surface,24,form.controlBorder));frame.setClipToOutline(true);
  ImageView mark=new ImageView(a);mark.setImageResource(logo);mark.setColorFilter(signatureInk);mark.setAlpha(.08f);mark.setScaleType(ImageView.ScaleType.FIT_CENTER);mark.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);FrameLayout.LayoutParams mp=new FrameLayout.LayoutParams(dp(a,tv?430:285),dp(a,tv?280:190),Gravity.TOP|Gravity.END);mp.topMargin=dp(a,18);mp.rightMargin=-dp(a,22);frame.addView(mark,mp);
  LinearLayout layout=new LinearLayout(a);layout.setOrientation(LinearLayout.VERTICAL);layout.setPadding(dp(a,tv?28:20),dp(a,20),dp(a,tv?28:20),dp(a,16));frame.addView(layout,new FrameLayout.LayoutParams(-1,-2));
  LinearLayout head=new LinearLayout(a);head.setGravity(Gravity.CENTER_VERTICAL);ImageView symbol=new ImageView(a);symbol.setImageResource(logo);symbol.setColorFilter(signatureInk);symbol.setContentDescription("AIO");head.addView(symbol,new LinearLayout.LayoutParams(dp(a,40),dp(a,26)));String installedVersion="";try{installedVersion=a.getPackageManager().getPackageInfo(a.getPackageName(),0).versionName;}catch(android.content.pm.PackageManager.NameNotFoundException ignored){}TextView version=text(a,installedVersion+"  ·  OPEN SOURCE",11,signatureInk);version.setGravity(Gravity.END);head.addView(version,new LinearLayout.LayoutParams(0,-2,1));layout.addView(head);
  TextView title=text(a,product,tv?29:25,form.text);title.setTypeface(null,android.graphics.Typeface.BOLD);title.setPadding(0,dp(a,16),0,dp(a,10));layout.addView(title);
  boolean french="Fermer".equals(closeLabel)||"Annuler".equals(closeLabel);
  TextView license=text(a,"AGPL-3.0-only",14,form.text);license.setTypeface(null,android.graphics.Typeface.BOLD);license.setPadding(0,0,0,dp(a,5));layout.addView(license);
  credits=(french?"Code original AIO nouvellement licencié sous AGPLv3. Licences antérieures et licences des composants tiers conservées.":"Original AIO code newly licensed under AGPLv3. Earlier grants and third-party licenses remain valid.")+"\n\n"+credits;
  ScrollView scroll=new ScrollView(a);scroll.setFillViewport(false);TextView body=text(a,credits,tv?16:14,form.secondaryText);body.setLineSpacing(dp(a,3),1.08f);body.setFocusable(false);scroll.addView(body);int available=a.getResources().getDisplayMetrics().heightPixels;int cap=Math.max(dp(a,100),Math.min(dp(a,tv?255:320),available-dp(a,220)));layout.addView(scroll,new LinearLayout.LayoutParams(-1,cap));scroll.setFocusable(true);
  LinearLayout row=new LinearLayout(a);row.setPadding(0,dp(a,12),0,0);Button website=action(a,"aio.sdev.ch",form),close=action(a,closeLabel,form);LinearLayout.LayoutParams wp=new LinearLayout.LayoutParams(0,dp(a,48),1);wp.setMarginEnd(dp(a,8));row.addView(website,wp);Button project=action(a,"Zacte ↗",form);row.addView(project,new LinearLayout.LayoutParams(0,dp(a,48),1));project.setOnClickListener(v->{try{a.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://sdev-ch.github.io/zacte/")));}catch(ActivityNotFoundException ignored){}});row.addView(close,new LinearLayout.LayoutParams(0,dp(a,48),1));layout.addView(row);
  AlertDialog dialog=new AlertDialog.Builder(a).setView(frame).create();close.setOnClickListener(v->dialog.dismiss());website.setOnClickListener(v->{try{a.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://aio.sdev.ch/")));}catch(ActivityNotFoundException ignored){}});
  dialog.setOnShowListener(d->{Window w=dialog.getWindow();if(w!=null){w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));w.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);w.setDimAmount(.24f);w.setLayout(Math.min(dp(a,tv?680:440),a.getResources().getDisplayMetrics().widthPixels-dp(a,28)),-2);}close.requestFocus();if(android.os.Build.VERSION.SDK_INT<26||android.animation.ValueAnimator.areAnimatorsEnabled()){frame.setAlpha(.65f);frame.setTranslationY(dp(a,8));frame.animate().alpha(1).translationY(0).setDuration(210).setInterpolator(new android.view.animation.DecelerateInterpolator()).start();mark.setScaleX(.96f);mark.setScaleY(.96f);mark.animate().scaleX(1).scaleY(1).setDuration(220).start();}});
  return dialog;
 }
}
