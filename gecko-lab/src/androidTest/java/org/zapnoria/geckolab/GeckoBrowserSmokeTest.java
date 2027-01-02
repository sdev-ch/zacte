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
 private void capture(ActivityScenario<GeckoBrowserActivity> s,String name){
  androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().waitForIdleSync();
  android.graphics.Bitmap bitmap=androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().getUiAutomation().takeScreenshot();
  assertNotNull("Native screenshot",bitmap);
  s.onActivity(a->{try{java.io.File dir=new java.io.File(a.getExternalFilesDir(null),"ux");dir.mkdirs();try(java.io.FileOutputStream stream=new java.io.FileOutputStream(new java.io.File(dir,name+".png"))){assertTrue(bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG,100,stream));}}catch(Exception e){throw new AssertionError(e);}});bitmap.recycle();
 }
 private void waitForRefreshPage(ActivityScenario<GeckoBrowserActivity> s,int expected){
  AtomicBoolean done=new AtomicBoolean();long end=SystemClock.elapsedRealtime()+12000;
  while(!done.get()&&SystemClock.elapsedRealtime()<end){s.onActivity(a->done.set(a.refreshFixtureReady()&&a.refreshFixtureRequests()>=expected));SystemClock.sleep(100);}
  assertTrue("Controlled scroll page loaded",done.get());SystemClock.sleep(400);
 }
 private void pull(ActivityScenario<GeckoBrowserActivity> s){
  final float[] xy=new float[3];
  AtomicBoolean focused=new AtomicBoolean();long deadline=SystemClock.elapsedRealtime()+10000;
  while(!focused.get()&&SystemClock.elapsedRealtime()<deadline){s.onActivity(a->{android.view.View v=a.getWindow().getDecorView().findViewWithTag("gecko_browser_view");focused.set(a.hasWindowFocus()&&v!=null&&v.isShown()&&v.hasWindowFocus()&&v.getWidth()>0&&v.getHeight()>0);});if(!focused.get())SystemClock.sleep(100);}
  assertTrue("Browser window owns touch focus before gesture",focused.get());
  s.onActivity(a->{android.view.View v=a.getWindow().getDecorView().findViewWithTag("gecko_browser_view");int[] p=new int[2];v.getLocationOnScreen(p);xy[0]=p[0]+v.getWidth()/2f;xy[1]=p[1]+v.getHeight()*.24f;xy[2]=Math.min(v.getHeight()*.40f,160*a.getResources().getDisplayMetrics().density);});
  android.app.Instrumentation inst=androidx.test.platform.app.InstrumentationRegistry.getInstrumentation();long down=SystemClock.uptimeMillis();
  android.view.MotionEvent event=android.view.MotionEvent.obtain(down,down,android.view.MotionEvent.ACTION_DOWN,xy[0],xy[1],0);event.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);inst.sendPointerSync(event);event.recycle();SystemClock.sleep(250);
  for(int i=1;i<=8;i++){event=android.view.MotionEvent.obtain(down,SystemClock.uptimeMillis(),android.view.MotionEvent.ACTION_MOVE,xy[0],xy[1]+xy[2]*i/8,0);event.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);inst.sendPointerSync(event);event.recycle();SystemClock.sleep(45);}
  event=android.view.MotionEvent.obtain(down,SystemClock.uptimeMillis(),android.view.MotionEvent.ACTION_UP,xy[0],xy[1]+xy[2],0);event.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);inst.sendPointerSync(event);event.recycle();
 }
 @Test public void savedScreensSurviveNewStoreAndForget(){
  android.content.Context ctx=androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().getTargetContext();
  BrowserReceivers store=new BrowserReceivers(ctx);
  assertTrue("Clean emulator pairing state",store.all().isEmpty());
  org.zapnoria.remote.PairingCode tv=org.zapnoria.remote.PairingCode.parse(org.zapnoria.remote.PairingCode.encode("192.168.1.31","11111111111111111111111111111111"));
  org.zapnoria.remote.PairingCode pc=org.zapnoria.remote.PairingCode.parse(org.zapnoria.remote.PairingCode.encode("192.168.1.32","22222222222222222222222222222222"));
  try{
   assertTrue(store.remember(tv));assertTrue(store.remember(pc));
   BrowserReceivers fresh=new BrowserReceivers(ctx);assertEquals(2,fresh.all().size());assertEquals(pc.secret,fresh.all().get(0).code.secret);
   fresh.rename(fresh.all().get(0).slot,"PC");assertEquals("PC",new BrowserReceivers(ctx).all().get(0).name);
   org.zapnoria.remote.PairingCode moved=org.zapnoria.remote.PairingCode.parse(org.zapnoria.remote.PairingCode.encode("192.168.1.45",tv.secret));
   assertTrue(fresh.remember(moved));assertEquals(2,fresh.all().size());assertEquals(moved.address,fresh.all().get(0).code.address);
   fresh.forget(fresh.all().get(0).slot);assertEquals(1,new BrowserReceivers(ctx).all().size());assertEquals(pc.secret,new BrowserReceivers(ctx).all().get(0).code.secret);
  }finally{for(BrowserReceivers.Screen screen:store.all())store.forget(screen.slot);}
 }
 @Test public void realBrowserLaunchAndPlayback(){
  AtomicBoolean ready=new AtomicBoolean(),pass=new AtomicBoolean();
  StringBuilder timings=new StringBuilder("scenario\tfirst_media_response_ms\tfirst_playback_proof_ms\tfirst_exact_match_ms\n");
  try(ActivityScenario<GeckoBrowserActivity> s=ActivityScenario.launch(GeckoBrowserActivity.class)){
   long end=SystemClock.elapsedRealtime()+45000;
   while(!ready.get()&&SystemClock.elapsedRealtime()<end){s.onActivity(a->ready.set(a.testReady()));SystemClock.sleep(250);}
   assertTrue("Browser initializes",ready.get());
   s.onActivity(a->assertTrue("Native Zacte home is visible",a.homeVisible()));
   end=SystemClock.elapsedRealtime()+20000;pass.set(false);
   while(!pass.get()&&SystemClock.elapsedRealtime()<end){s.onActivity(a->pass.set(a.advancedNetworkReady()));SystemClock.sleep(200);}
   assertTrue("Precompiled engine must load inside Gecko",pass.get());
   s.onActivity(a->a.chooseAdvancedNetwork(true));end=SystemClock.elapsedRealtime()+5000;pass.set(false);
   while(!pass.get()&&SystemClock.elapsedRealtime()<end){s.onActivity(a->pass.set(a.advancedNetworkActive()));SystemClock.sleep(100);}
   assertTrue("Native choice must activate the Gecko network filter",pass.get());
   pass.set(false);
   s.onActivity(a->{android.util.Log.i("ZacteBrowserSmoke",a.insetEvidence());assertTrue("Controls must remain outside Android system bars: "+a.insetEvidence(),a.controlsInSafeArea());});
   s.onActivity(a->{a.chooseProtection(false,false);assertFalse(a.protectionTracking());assertFalse(a.protectionCosmetic());a.chooseProtection(true,true);assertTrue(a.protectionTracking());assertTrue(a.protectionCosmetic());a.applyDns(BrowserNetworkPolicy.of("system","",false));assertEquals("system",a.dnsKind());});
   s.onActivity(a->a.chooseAppearance(0,false));capture(s,"home-dark");s.onActivity(a->{assertTrue("Dark system bars",a.systemBarAppearanceMatches());assertTrue("All navigation targets visible",a.controlsInSafeArea());});
   s.onActivity(a->a.chooseAppearance(4,false));capture(s,"home-light");s.onActivity(a->{assertTrue("Light system bars",a.systemBarAppearanceMatches());assertTrue("All navigation targets visible",a.controlsInSafeArea());});
   java.util.concurrent.atomic.AtomicReference<android.app.AlertDialog> about=new java.util.concurrent.atomic.AtomicReference<>();s.onActivity(a->about.set(a.showAbout()));SystemClock.sleep(750);capture(s,"about-light");s.onActivity(a->about.get().dismiss());
   s.onActivity(a->about.set(a.showMenu()));capture(s,"menu-light");s.onActivity(a->about.get().dismiss());
   s.onActivity(a->{
    for(String bad:new String[]{"http://example.test/a","https://example.test/a#x","https://u:p@example.test/a","file:///a","https://example.test/a https://example.test/b"})assertNull(SharedMediaInput.address(bad));
    assertEquals("https://example.test/a?token=fixture",SharedMediaInput.address("https://example.test/a?token=fixture"));
    assertFalse(BrowserCast.validSource("https://example.test/a?token=fixture"));
    android.content.Intent share=new android.content.Intent(android.content.Intent.ACTION_SEND).setType("text/plain").putExtra(android.content.Intent.EXTRA_TEXT,"https://example.test/radio");
    a.onNewIntent(share);assertTrue(a.sharedLinkVisible("https://example.test/radio"));assertTrue(a.homeVisible());
   });capture(s,"shared-media");s.onActivity(a->a.closeSharedLink());
   s.onActivity(a->{a.chooseSearchEngine(0);assertEquals(0,a.currentSearchEngine());about.set(a.searchMenu());});capture(s,"search-engines");s.onActivity(a->{about.get().dismiss();a.chooseSearchEngine(1);});
   s.onActivity(a->a.startRefreshFixture(false));waitForRefreshPage(s,1);
   pull(s);waitForRefreshPage(s,2);s.onActivity(a->assertEquals("Exactly one reload",2,a.refreshFixtureRequests()));
   s.onActivity(a->a.currentTabSession().getPanZoomController().scrollToBottom());SystemClock.sleep(1200);
   pull(s);SystemClock.sleep(1200);s.onActivity(a->assertEquals("No reload while scrolling content",2,a.refreshFixtureRequests()));
   s.onActivity(a->a.startRefreshFixture(true));waitForRefreshPage(s,1);pull(s);SystemClock.sleep(1200);
   s.onActivity(a->assertEquals("No reload when page consumes touch",1,a.refreshFixtureRequests()));
   android.util.Log.i("ZacteBrowserSmoke","PASS: real pull refresh at top, no reload from scrollable content or touch veto");
   s.onActivity(a->{a.chooseAppearance(4,true);assertEquals(4,a.appearancePalette());assertTrue(a.lightChrome());a.chooseAppearance(2,false);assertEquals(0,a.appearancePalette());assertFalse(a.diagnosticsVisible());a.chooseAppearance(6,false);assertEquals(6,a.appearancePalette());assertTrue(a.lightChrome());a.chooseAppearance(0,true);assertTrue(a.diagnosticsVisible());a.startFixture();assertFalse(a.homeVisible());});end=SystemClock.elapsedRealtime()+45000;
   while(!pass.get()&&SystemClock.elapsedRealtime()<end){s.onActivity(a->pass.set(a.fixturePassed()));SystemClock.sleep(250);}
   java.util.concurrent.atomic.AtomicReference<String> evidence=new java.util.concurrent.atomic.AtomicReference<>("unavailable");
   s.onActivity(a->evidence.set(a.fixtureEvidence()));android.util.Log.i("ZacteBrowserSmoke",evidence.get());
   assertTrue("Browser must play and correlate the actual fixture: "+evidence.get(),pass.get());
   s.onActivity(a->{String row=a.fixtureTiming("redirected_mp4");timings.append(row).append("\n");assertTrue("Timing budget: "+row,a.fixtureTimingPassed(true));assertTrue(a.mediaStatusCurrent());});capture(s,"media-confirmed");
   java.util.concurrent.atomic.AtomicReference<org.mozilla.geckoview.GeckoSession> rotationSession=new java.util.concurrent.atomic.AtomicReference<>();
   java.util.concurrent.atomic.AtomicReference<String> rotationPage=new java.util.concurrent.atomic.AtomicReference<>();
   s.onActivity(a->{rotationSession.set(a.currentTabSession());rotationPage.set(a.currentTabPage());a.setRequestedOrientation(android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);});
   long rotationEnd=SystemClock.elapsedRealtime()+10000;java.util.concurrent.atomic.AtomicBoolean rotated=new java.util.concurrent.atomic.AtomicBoolean();
   while(!rotated.get()&&SystemClock.elapsedRealtime()<rotationEnd){s.onActivity(a->rotated.set(a.getResources().getConfiguration().orientation==android.content.res.Configuration.ORIENTATION_LANDSCAPE));SystemClock.sleep(200);}
   assertTrue("Landscape configuration reached",rotated.get());
   s.onActivity(a->{assertSame(rotationSession.get(),a.currentTabSession());assertEquals(rotationPage.get(),a.currentTabPage());assertFalse(a.homeVisible());});
   capture(s,"rotation-landscape");
   s.onActivity(a->a.setRequestedOrientation(android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT));
   rotated.set(false);rotationEnd=SystemClock.elapsedRealtime()+10000;
   while(!rotated.get()&&SystemClock.elapsedRealtime()<rotationEnd){s.onActivity(a->rotated.set(a.getResources().getConfiguration().orientation==android.content.res.Configuration.ORIENTATION_PORTRAIT));SystemClock.sleep(200);}
   assertTrue("Portrait configuration reached",rotated.get());
   s.onActivity(a->{assertSame(rotationSession.get(),a.currentTabSession());assertEquals(rotationPage.get(),a.currentTabPage());assertFalse(a.homeVisible());a.setRequestedOrientation(android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);});
   long detectionEnd=SystemClock.elapsedRealtime()+10000;java.util.concurrent.atomic.AtomicBoolean detected=new java.util.concurrent.atomic.AtomicBoolean();
   while(!detected.get()&&SystemClock.elapsedRealtime()<detectionEnd){s.onActivity(a->detected.set(a.detectedSourceCount()>0));SystemClock.sleep(200);}
   assertTrue("Actual playing iframe exposes a session-bound media candidate",detected.get());
   s.onActivity(a->a.openDetectedFixture());end=SystemClock.elapsedRealtime()+20000;pass.set(false);
   while(!pass.get()&&SystemClock.elapsedRealtime()<end){s.onActivity(a->pass.set(a.isolatedFixturePassed()));SystemClock.sleep(250);}
   assertTrue("Independent Media3 playback",pass.get());capture(s,"isolated-player");s.onActivity(a->{org.mozilla.geckoview.GeckoSession original=a.currentTabSession();String url=a.currentTabPage();int count=a.tabCount();a.closeIsolatedFixture();assertSame("Closing healthy Player preserves original tab",original,a.currentTabSession());assertEquals(url,a.currentTabPage());assertEquals(count,a.tabCount());assertFalse(a.failureVisible());});
   for(String mode:new String[]{"hls","dash","ts","audio","hls-generic","dash-generic","hls-mislabeled","dash-mislabeled","flac","opus","vorbis","wav","aac","mkv","flv"}){
    java.util.concurrent.atomic.AtomicInteger manifests=new java.util.concurrent.atomic.AtomicInteger(),payloads=new java.util.concurrent.atomic.AtomicInteger();
    s.onActivity(a->{manifests.set(a.streamManifests());payloads.set(a.streamPayloads());a.openIsolatedStreamFixture(mode);});
    end=SystemClock.elapsedRealtime()+20000;pass.set(false);
    while(!pass.get()&&SystemClock.elapsedRealtime()<end){s.onActivity(a->pass.set(a.isolatedFixturePassed()));SystemClock.sleep(250);}
    assertTrue("Integrated player "+mode,pass.get());
    s.onActivity(a->{assertTrue("Audio track "+mode,a.isolatedFixtureAudio());assertEquals(!java.util.Arrays.asList("audio","flac","opus","vorbis","wav","aac").contains(mode),a.isolatedFixtureVideo());assertTrue("Independent HTTP payload "+mode,a.streamPayloads()>payloads.get());if(mode.startsWith("hls")||mode.startsWith("dash"))assertTrue("Probe AND player requested manifest "+mode,a.streamManifests()>=manifests.get()+2);});
    android.util.Log.i("ZacteBrowserSmoke","PASS: isolated "+mode+" with decoded progression and selected audio track");capture(s,"isolated-"+mode);s.onActivity(a->a.closeIsolatedFixture());
   }
   s.onActivity(a->a.openIsolatedStreamFixture("decoy"));end=SystemClock.elapsedRealtime()+15000;pass.set(false);
   while(!pass.get()&&SystemClock.elapsedRealtime()<end){s.onActivity(a->pass.set(a.isolatedFixtureFailed()));SystemClock.sleep(250);}
   assertTrue("HTML decoy must fail",pass.get());s.onActivity(a->assertFalse(a.isolatedFixturePassed()));capture(s,"isolated-decoy");s.onActivity(a->a.closeIsolatedFixture());
   s.onActivity(a->{org.mozilla.geckoview.GeckoSession first=a.currentTabSession();String url=a.currentTabPage();assertTrue(a.newTab());assertEquals(2,a.tabCount());assertNotSame(first,a.currentTabSession());assertTrue(a.homeVisible());assertEquals(0,a.currentMatched());a.selectTab(0);assertSame(first,a.currentTabSession());assertEquals(url,a.currentTabPage());assertFalse(a.homeVisible());assertEquals(0,a.currentMatched());a.selectTab(1);});
   capture(s,"tabs-home");s.onActivity(a->assertTrue("Tab controls visible",a.controlsInSafeArea()));
   s.onActivity(a->{a.closeCurrentTab();assertEquals(1,a.tabCount());assertFalse(a.homeVisible());assertTrue(a.currentTabPage().startsWith("http://127.0.0.1:"));});
   s.onActivity(a->{a.chooseAppearance(0,true);about.set(a.showTabs());});capture(s,"tabs-dark");
   // Inject a real downward touch gesture on the menu header, not on page content.
   java.util.concurrent.atomic.AtomicReference<int[]> swipe=new java.util.concurrent.atomic.AtomicReference<>();
   s.onActivity(a->{android.view.View header=about.get().getWindow().getDecorView().findViewWithTag("zacte_swipe_header");assertNotNull(header);int[] xy=new int[2];header.getLocationOnScreen(xy);swipe.set(new int[]{xy[0]+header.getWidth()/2,xy[1]+header.getHeight()/2,Math.round(100*a.getResources().getDisplayMetrics().density)});});
   int[] gesture=swipe.get();android.app.Instrumentation input=androidx.test.platform.app.InstrumentationRegistry.getInstrumentation();long down=SystemClock.uptimeMillis();
   for(int step=0;step<=8;step++){int action=step==0?android.view.MotionEvent.ACTION_DOWN:step==8?android.view.MotionEvent.ACTION_UP:android.view.MotionEvent.ACTION_MOVE;android.view.MotionEvent event=android.view.MotionEvent.obtain(down,SystemClock.uptimeMillis(),action,gesture[0],gesture[1]+gesture[2]*step/8f,0);event.setSource(android.view.InputDevice.SOURCE_TOUCHSCREEN);input.sendPointerSync(event);event.recycle();SystemClock.sleep(24);}
   input.waitForIdleSync();s.onActivity(a->assertFalse("Swipe closes mobile tab menu",about.get().isShowing()));
   s.onActivity(a->{about.set(a.showMediaPanel());});capture(s,"media-panel-dark");s.onActivity(a->about.get().dismiss());
   s.onActivity(a->{a.chooseAppearance(4,true);about.set(a.showTabs());});capture(s,"tabs-light");s.onActivity(a->about.get().dismiss());
   s.onActivity(a->{about.set(a.showMediaPanel());});capture(s,"media-panel-light");s.onActivity(a->about.get().dismiss());
   s.onActivity(a->{a.chooseAppearance(0,true);a.simulateInterruptedTab();assertTrue(a.failureVisible());});capture(s,"tab-recovery");
   java.util.concurrent.atomic.AtomicInteger beforeRecovery=new java.util.concurrent.atomic.AtomicInteger();
   s.onActivity(a->{beforeRecovery.set(a.fixturePageRequests());org.mozilla.geckoview.GeckoSession old=a.currentTabSession();a.retryInterruptedTab();assertNotSame(old,a.currentTabSession());assertFalse(a.failureVisible());assertEquals(1,a.tabCount());});
   end=SystemClock.elapsedRealtime()+45000;pass.set(false);
   while(!pass.get()&&SystemClock.elapsedRealtime()<end){s.onActivity(a->pass.set(a.recoveryPageLoaded()&&a.fixturePageRequests()>beforeRecovery.get()&&a.recoveredMediaDetected()));SystemClock.sleep(250);}
   s.onActivity(a->evidence.set(a.fixtureEvidence()));assertTrue("Recovered tab must actually load and decode before subsequent navigation: "+evidence.get(),pass.get());
   // Recovery acceptance requires exact observed fixture media plus a separate native decode.
   // Initial navigation still independently asserts network correlation and timing.
   s.onActivity(a->a.openDetectedFixture());end=SystemClock.elapsedRealtime()+20000;pass.set(false);
   while(!pass.get()&&SystemClock.elapsedRealtime()<end){s.onActivity(a->pass.set(a.isolatedFixturePassed()));SystemClock.sleep(250);}
   assertTrue("Recovered actual media must decode independently",pass.get());
   s.onActivity(a->a.closeIsolatedFixture());
   android.util.Log.i("ZacteBrowserSmoke","PASS: recovered page, exact session media candidate and independent decoded playback");
   s.onActivity(a->a.startLocalOnlyFixture());end=SystemClock.elapsedRealtime()+45000;pass.set(false);
   while(!pass.get()&&SystemClock.elapsedRealtime()<end){s.onActivity(a->pass.set(a.localOnlyFixturePassed()));SystemClock.sleep(250);}
   s.onActivity(a->evidence.set(a.fixtureEvidence()));android.util.Log.i("ZacteBrowserSmoke","local-only "+evidence.get());
   assertTrue("Local video must play without a transferable source, even with a misleading MIME response: "+evidence.get(),pass.get());
   s.onActivity(a->assertTrue("Live status reflects proof",a.mediaStatusCurrent()));capture(s,"media-local-only");
   s.onActivity(a->{String row=a.fixtureTiming("local_only_mp4");timings.append(row).append("\n");assertTrue("Timing budget: "+row,a.fixtureTimingPassed(false));try{java.io.File dir=new java.io.File(a.getExternalFilesDir(null),"ux");dir.mkdirs();try(java.io.FileOutputStream stream=new java.io.FileOutputStream(new java.io.File(dir,"media-timing.tsv"))){stream.write(timings.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));}}catch(Exception e){throw new AssertionError(e);}});
   // A second sample after sustained playback prevents an instant zero-match check
   // from hiding a delayed erroneous match.
   SystemClock.sleep(1800);s.onActivity(a->{assertTrue(a.localOnlyFixturePassed());assertEquals(0,a.currentMatched());assertNull(a.confirmedCastSource());});
   end=SystemClock.elapsedRealtime()+10000;pass.set(false);
   while(!pass.get()&&SystemClock.elapsedRealtime()<end){s.onActivity(a->pass.set(a.temporaryFixtureDetected()));SystemClock.sleep(250);}
   assertTrue("Exact query-bearing source must be detected in the real iframe",pass.get());
   s.onActivity(a->a.openTemporaryDetectedFixture());end=SystemClock.elapsedRealtime()+20000;pass.set(false);
   while(!pass.get()&&SystemClock.elapsedRealtime()<end){s.onActivity(a->pass.set(a.isolatedFixturePassed()));SystemClock.sleep(250);}
   assertTrue("Detected query-bearing source must decode in independent Player",pass.get());
   capture(s,"temporary-detected-player");s.onActivity(a->a.closeIsolatedFixture());
   s.onActivity(a->a.startMseFixture());end=SystemClock.elapsedRealtime()+30000;pass.set(false);
   while(!pass.get()&&SystemClock.elapsedRealtime()<end){s.onActivity(a->pass.set(a.mseFixtureDetected()));SystemClock.sleep(250);}
   assertTrue("Real MSE decoding must expose its same-frame DASH manifest",pass.get());
   capture(s,"mse-detected");s.onActivity(a->a.openMseDetectedFixture());end=SystemClock.elapsedRealtime()+20000;pass.set(false);
   while(!pass.get()&&SystemClock.elapsedRealtime()<end){s.onActivity(a->pass.set(a.isolatedFixturePassed()));SystemClock.sleep(250);}
   assertTrue("Detected DASH manifest must decode independently",pass.get());
   capture(s,"mse-independent-player");s.onActivity(a->{a.closeIsolatedFixture();a.chooseAdvancedNetwork(false);});
   // Inject interruption while the independent Player owns playback. Closing must restore the source tab automatically.
   s.onActivity(a->a.startFixture());end=SystemClock.elapsedRealtime()+45000;pass.set(false);
   while(!pass.get()&&SystemClock.elapsedRealtime()<end){s.onActivity(a->pass.set(a.recoveryPageLoaded()));SystemClock.sleep(250);}assertTrue("Source page loaded before handoff",pass.get());
   s.onActivity(a->{a.openIsolatedFixture();a.simulateInterruptedTab();assertTrue(a.failureVisible());a.closeIsolatedFixture();});
   end=SystemClock.elapsedRealtime()+45000;pass.set(false);while(!pass.get()&&SystemClock.elapsedRealtime()<end){s.onActivity(a->pass.set(a.recoveryPageLoaded()));SystemClock.sleep(250);}assertTrue("Closing Player restores interrupted source automatically",pass.get());capture(s,"player-return-recovered");
   end=SystemClock.elapsedRealtime()+5000;pass.set(false);
   while(!pass.get()&&SystemClock.elapsedRealtime()<end){s.onActivity(a->pass.set(!a.advancedNetworkActive()));SystemClock.sleep(100);}
   assertTrue("User can disable advanced filtering",pass.get());
  }
 }
}
