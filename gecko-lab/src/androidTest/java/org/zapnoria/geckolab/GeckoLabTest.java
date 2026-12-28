package org.zapnoria.geckolab;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;
import android.os.SystemClock;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

@RunWith(AndroidJUnit4.class)
public class GeckoLabTest {
 @Test public void decodedCrossOriginExtensionlessVideoAndResponseEvidence(){runGecko("webm");}
 @Test public void geckoDecodesExtensionlessMp4WithAudio(){runGecko("mp4");}
 private static android.content.Intent fixtureIntent(Class<?> activity,String format){return new android.content.Intent(androidx.test.core.app.ApplicationProvider.getApplicationContext(),activity).putExtra("fixture",format);}
 @Test public void geckoDesktopProfileIsCoherentDuringPlayback(){runGecko("webm","desktop");}
 private void runGecko(String format){runGecko(format,"mobile");}
 private void runGecko(String format,String profile){
  AtomicBoolean pass=new AtomicBoolean(),failed=new AtomicBoolean();
  AtomicReference<String> evidence=new AtomicReference<>("");
  try(ActivityScenario<LabActivity> scenario=ActivityScenario.launch(fixtureIntent(LabActivity.class,format).putExtra("profile",profile))){
   long deadline=SystemClock.elapsedRealtime()+45000;
   while(SystemClock.elapsedRealtime()<deadline&&!pass.get()&&!failed.get()){
    scenario.onActivity(a->{
     failed.set(a.failed);
     evidence.set(a.result());
     pass.set(a.ready&&a.decoded&&a.progress&&a.correlated&&a.mediaResponses>0&&a.redirects>0&&a.httpErrors>0&&a.serverConfirmed()&&a.decodeMs>=0&&a.agentCoherent()&&a.desktopProfile=="desktop".equals(profile));
    });SystemClock.sleep(250);
   }
   android.util.Log.i("GeckoLabTest",evidence.get());
   assertTrue("GeckoView must decode and observe real response evidence: "+evidence.get(),pass.get());
  }
 }

 @Test public void referenceWebViewDecodesIdenticalFixture(){runWebView("webm");}
 @Test public void webViewDecodesIdenticalMp4WithAudio(){runWebView("mp4");}
 private void runWebView(String format){
  AtomicBoolean pass=new AtomicBoolean(),failed=new AtomicBoolean();
  AtomicReference<String> evidence=new AtomicReference<>("");
  try(ActivityScenario<WebViewLabActivity> scenario=ActivityScenario.launch(fixtureIntent(WebViewLabActivity.class,format))){
   long deadline=SystemClock.elapsedRealtime()+45000;
   while(SystemClock.elapsedRealtime()<deadline&&!pass.get()&&!failed.get()){
    scenario.onActivity(a->{failed.set(a.failed);evidence.set(a.result());pass.set(a.decoded&&a.decodeMs>=0&&a.serverConfirmed());});SystemClock.sleep(250);
   }
   android.util.Log.i("GeckoLabTest",evidence.get());
   assertTrue("Reference WebView must decode identical fixture: "+evidence.get(),pass.get());
  }
 }
}
