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
 @Test public void decodedCrossOriginExtensionlessVideoAndResponseEvidence(){
  AtomicBoolean pass=new AtomicBoolean(),failed=new AtomicBoolean();
  AtomicReference<String> evidence=new AtomicReference<>("");
  try(ActivityScenario<LabActivity> scenario=ActivityScenario.launch(LabActivity.class)){
   long deadline=SystemClock.elapsedRealtime()+45000;
   while(SystemClock.elapsedRealtime()<deadline&&!pass.get()&&!failed.get()){
    scenario.onActivity(a->{
     failed.set(a.failed);
     evidence.set("ready="+a.ready+" decoded="+a.decoded+" progressing="+a.progress+" media="+a.mediaResponses+" redirect="+a.redirects+" httpErrors="+a.httpErrors+" range="+a.rangeResponses+" failed="+a.failed);
     pass.set(a.ready&&a.decoded&&a.progress&&a.mediaResponses>0&&a.redirects>0&&a.httpErrors>0);
    });SystemClock.sleep(250);
   }
   android.util.Log.i("GeckoLabTest",evidence.get());
   assertTrue("GeckoView must decode and observe real response evidence: "+evidence.get(),pass.get());
  }
 }
}
