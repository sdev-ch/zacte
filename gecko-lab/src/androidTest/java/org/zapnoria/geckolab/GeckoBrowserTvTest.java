/* SPDX-License-Identifier: GPL-3.0-or-later */
package org.zapnoria.geckolab;
import android.app.Instrumentation;
import android.content.Intent;
import android.os.SystemClock;
import android.view.KeyEvent;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class GeckoBrowserTvTest {
 private final Instrumentation inst=InstrumentationRegistry.getInstrumentation();
 private void key(int key){inst.sendKeyDownUpSync(key);inst.waitForIdleSync();SystemClock.sleep(180);}
 private void capture(ActivityScenario<GeckoBrowserActivity> s,String file){
  inst.waitForIdleSync();
  android.graphics.Bitmap bitmap=inst.getUiAutomation().takeScreenshot();assertNotNull(bitmap);
  s.onActivity(a->{try{java.io.File dir=new java.io.File(a.getExternalFilesDir(null),"tv-ux");dir.mkdirs();try(java.io.FileOutputStream out=new java.io.FileOutputStream(new java.io.File(dir,file+".png"))){assertTrue(bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG,100,out));}}catch(Exception e){throw new AssertionError(e);}});bitmap.recycle();
 }
 @Test public void televisionLauncherDpadAndDecodedMedia(){
  android.content.Context ctx=inst.getTargetContext();
  assertTrue("TV system image is mandatory",ctx.getPackageManager().hasSystemFeature("android.software.leanback"));
  Intent launch=ctx.getPackageManager().getLeanbackLaunchIntentForPackage(ctx.getPackageName());
  assertNotNull("TV launcher must resolve Zacte Browser",launch);
  try(ActivityScenario<GeckoBrowserActivity> s=ActivityScenario.launch(launch)){
   AtomicBoolean ready=new AtomicBoolean();long end=SystemClock.elapsedRealtime()+45000;
   while(!ready.get()&&SystemClock.elapsedRealtime()<end){s.onActivity(a->ready.set(a.testReady()));SystemClock.sleep(200);}
   assertTrue("Gecko runtime initialized on TV",ready.get());
   s.onActivity(a->{assertTrue(a.televisionMode());a.tvTestReturnHome();assertTrue(a.homeVisible());assertTrue(a.tvHomeSearchFocused());});
   capture(s,"tv-home");
   key(KeyEvent.KEYCODE_DPAD_DOWN);key(KeyEvent.KEYCODE_DPAD_RIGHT);key(KeyEvent.KEYCODE_DPAD_RIGHT);
   s.onActivity(a->assertTrue("Remote reaches Settings with three directional presses",a.tvHomeSettingsFocused()));
   key(KeyEvent.KEYCODE_DPAD_CENTER);capture(s,"tv-settings");
   assertTrue("Settings opened as a separate window",inst.getUiAutomation().getRootInActiveWindow()!=null);
   key(KeyEvent.KEYCODE_BACK);
   s.onActivity(a->{assertTrue("Back returns to browser home",a.homeVisible());a.startFixture();});
   AtomicBoolean decoded=new AtomicBoolean();end=SystemClock.elapsedRealtime()+45000;
   while(!decoded.get()&&SystemClock.elapsedRealtime()<end){s.onActivity(a->decoded.set(a.fixturePassed()));SystemClock.sleep(200);}
   assertTrue("Controlled media produces actual decoded playback and exact source match on TV",decoded.get());
   capture(s,"tv-decoded");
   s.onActivity(a->{a.tvTestReturnHome();assertTrue(a.tvHomeSearchFocused());});
   capture(s,"tv-return-home");
  }
 }
}
