package org.zapnoria.geckolab;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.util.concurrent.atomic.AtomicBoolean;
import android.os.SystemClock;
import static org.junit.Assert.*;
@RunWith(AndroidJUnit4.class)
public class GeckoBrowserSmokeTest {
 @Test public void realBrowserLaunchAndPlayback(){
  AtomicBoolean ready=new AtomicBoolean(),pass=new AtomicBoolean();
  try(ActivityScenario<GeckoBrowserActivity> s=ActivityScenario.launch(GeckoBrowserActivity.class)){
   long end=SystemClock.elapsedRealtime()+45000;
   while(!ready.get()&&SystemClock.elapsedRealtime()<end){s.onActivity(a->ready.set(a.testReady()));SystemClock.sleep(250);}
   assertTrue("Browser initializes",ready.get());
   s.onActivity(a->assertTrue("Native Zacte home is visible",a.homeVisible()));
   s.onActivity(a->{android.util.Log.i("ZacteBrowserSmoke",a.insetEvidence());assertTrue("Controls must remain outside Android system bars: "+a.insetEvidence(),a.controlsInSafeArea());});
   s.onActivity(a->{a.chooseAppearance(4,true);assertEquals(4,a.appearancePalette());assertTrue(a.lightChrome());a.chooseAppearance(2,false);assertEquals(2,a.appearancePalette());assertFalse(a.diagnosticsVisible());a.chooseAppearance(0,true);assertTrue(a.diagnosticsVisible());a.startFixture();assertFalse(a.homeVisible());});end=SystemClock.elapsedRealtime()+45000;
   while(!pass.get()&&SystemClock.elapsedRealtime()<end){s.onActivity(a->pass.set(a.fixturePassed()));SystemClock.sleep(250);}
   java.util.concurrent.atomic.AtomicReference<String> evidence=new java.util.concurrent.atomic.AtomicReference<>("unavailable");
   s.onActivity(a->evidence.set(a.fixtureEvidence()));android.util.Log.i("ZacteBrowserSmoke",evidence.get());
   assertTrue("Browser must play and correlate the actual fixture: "+evidence.get(),pass.get());
  }
 }
}
