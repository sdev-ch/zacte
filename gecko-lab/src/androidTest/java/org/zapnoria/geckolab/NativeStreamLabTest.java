package org.zapnoria.geckolab;
import android.content.Intent;
import android.os.SystemClock;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.Assert.*;
@RunWith(AndroidJUnit4.class)
public class NativeStreamLabTest {
 @Test public void nativeHlsWithoutExtension(){run("hls");}
 @Test public void nativeDashWithoutExtension(){run("dash");}
 @Test public void nativePacedTsWithoutContentLength(){run("ts");}
 @Test public void nativeAudioWithoutExtension(){run("audio");}
 @Test public void rejectsHtmlWithVideoMime(){
  AtomicBoolean rejected=new AtomicBoolean();
  Intent intent=new Intent(ApplicationProvider.getApplicationContext(),NativeStreamLabActivity.class).putExtra("mode","decoy");
  try(ActivityScenario<NativeStreamLabActivity> scenario=ActivityScenario.launch(intent)){
   long end=SystemClock.elapsedRealtime()+10000;
   while(SystemClock.elapsedRealtime()<end&&!rejected.get()){
    scenario.onActivity(a->rejected.set(a.failed&&"MIME_SIGNATURE_MISMATCH".equals(a.error)&&!a.prepared&&!a.firstFrame&&a.position()==0));SystemClock.sleep(200);
   }
   assertTrue("HTML with video MIME must not start a native player",rejected.get());
  }
 }
 @Test public void mimeClassificationRejectsNonMedia(){
  assertEquals("application/x-mpegURL",StreamFormat.fromMime("Application/Vnd.Apple.Mpegurl; charset=utf-8"));
  assertEquals("application/dash+xml",StreamFormat.fromMime("application/dash+xml"));
  assertEquals("video/mp2t",StreamFormat.fromMime("video/mp2t"));
  assertNull(StreamFormat.fromMime("text/html"));assertNull(StreamFormat.fromMime("application/json"));assertNull(StreamFormat.fromMime(null));
 }
 private void run(String mode){
  AtomicBoolean pass=new AtomicBoolean(),failure=new AtomicBoolean();
  AtomicReference<String> evidence=new AtomicReference<>("");
  Intent intent=new Intent(ApplicationProvider.getApplicationContext(),NativeStreamLabActivity.class).putExtra("mode",mode);
  try(ActivityScenario<NativeStreamLabActivity> scenario=ActivityScenario.launch(intent)){
   long end=SystemClock.elapsedRealtime()+45000;
   while(SystemClock.elapsedRealtime()<end&&!pass.get()&&!failure.get()){
    scenario.onActivity(a->{pass.set(a.passed());failure.set(a.failed);evidence.set(a.result());});SystemClock.sleep(250);
   }
   android.util.Log.i("GeckoLabTest",evidence.get());
   assertTrue("Native HTTP stream must actually play: "+evidence.get(),pass.get());
  }
 }
}
