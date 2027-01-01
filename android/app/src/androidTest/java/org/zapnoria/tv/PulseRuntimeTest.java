/* SPDX-License-Identifier: Apache-2.0 */
package org.zapnoria.tv;
import android.content.Context;
import android.net.Uri;
import android.os.SystemClock;
import android.view.KeyEvent;
import android.view.View;
import android.widget.ListView;
import androidx.media3.common.Player;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.io.File;
import java.io.FileInputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.Assert.*;

@UnstableApi
@RunWith(AndroidJUnit4.class)
public class PulseRuntimeTest {
 static Object field(Object o,String key){try{Field f=o.getClass().getDeclaredField(key);f.setAccessible(true);return f.get(o);}catch(Exception e){throw new AssertionError(e);}}
 static void set(Object o,String key,Object v){try{Field f=o.getClass().getDeclaredField(key);f.setAccessible(true);f.set(o,v);}catch(Exception e){throw new AssertionError(e);}}
 static void call(MainActivity a,String name){try{Method m=MainActivity.class.getDeclaredMethod(name);m.setAccessible(true);m.invoke(a);}catch(Exception e){throw new AssertionError(e);}}
 static void capturePlayback(String name) throws Exception {
    android.app.Instrumentation inst=InstrumentationRegistry.getInstrumentation();
    inst.waitForIdleSync();
    android.graphics.Bitmap bitmap=inst.getUiAutomation().takeScreenshot();
    assertNotNull("In-player screenshot",bitmap);
    try{assertTrue(bitmap.getWidth()>0&&bitmap.getHeight()>0);File file=new File(inst.getTargetContext().getFilesDir(),name+".png");try(java.io.FileOutputStream out=new java.io.FileOutputStream(file)){assertTrue(bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG,100,out));}assertTrue(file.length()>1024);}finally{bitmap.recycle();}
 }
 static void key(MainActivity a,int code){assertTrue(a.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN,code)));}
 @Test public void movieCheckpointBridgeRejectsStaleAndPrivateEvents() throws Exception {
    try(ActivityScenario<MainActivity> sc=ActivityScenario.launch(MainActivity.class)){
      AtomicBoolean ready=new AtomicBoolean(false);
      long deadline=SystemClock.elapsedRealtime()+20000;
      while(SystemClock.elapsedRealtime()<deadline&&!ready.get()){
        sc.onActivity(a->{android.webkit.WebView w=(android.webkit.WebView)field(a,"web");if(w!=null)w.evaluateJavascript("Boolean(document.documentElement.dataset.ready==='true')",v->ready.set("true".equals(v)));});SystemClock.sleep(150);
      }
      assertTrue("Local page ready",ready.get());
      java.util.concurrent.CountDownLatch done=new java.util.concurrent.CountDownLatch(1);
      java.util.concurrent.atomic.AtomicReference<String> result=new java.util.concurrent.atomic.AtomicReference<>();
      String js="(()=>{const id='native-bridge-fixture',url='https://example.invalid/movie.webm',token='0123456789abcdef0123456789abcdef';const prior=cfg.channels,oldPref=prefs.resumeMovies,oldDemo=demoMode,oldDirty=movieMarksDirty,oldMark=movieMarks.get(id),oldRaw=localStorage.getItem(movieMarkKey);try{demoMode=false;prefs.resumeMovies=true;cfg.channels=[...prior.filter(c=>c.id!==id),{id,url,media:'movie',source:'native-bridge-fixture',logo:''}];nativeMovieToken=token;nativeMovieIds=new Map([[id,url]]);movieMarks.delete(id);zapNativeMovieProgress('bad',id,8000,18000,false,true);if(movieMarks.has(id))return false;zapNativeMovieProgress(token,id,8000,18000,false,true);if(movieMarks.get(id)?.at!==8)return false;cfg.channels.find(c=>c.id===id).url='https://example.invalid/changed.webm';zapNativeMovieProgress(token,id,12000,18000,false,true);if(movieMarks.get(id)?.at!==8)return false;cfg.channels.find(c=>c.id===id).url=url;privateSources.add('native-bridge-fixture');zapNativeMovieProgress(token,id,12000,18000,false,true);if(movieMarks.get(id)?.at!==8)return false;privateSources.delete('native-bridge-fixture');zapNativeMovieInvalidated(token,id);if(movieMarks.has(id))return false;zapNativeMovieProgress(token,id,8000,18000,false,true);zapNativeMovieProgress(token,id,18000,18000,true,true);return !movieMarks.has(id);}finally{cfg.channels=prior;prefs.resumeMovies=oldPref;demoMode=oldDemo;privateSources.delete('native-bridge-fixture');invalidateNativeMovieSession();movieMarks.delete(id);if(oldMark)movieMarks.set(id,oldMark);movieMarksDirty=oldDirty;if(oldRaw===null)localStorage.removeItem(movieMarkKey);else localStorage.setItem(movieMarkKey,oldRaw);}})()";
      sc.onActivity(a->{android.webkit.WebView w=(android.webkit.WebView)field(a,"web");w.evaluateJavascript(js,v->{result.set(v);done.countDown();});});
      assertTrue("Checkpoint bridge callback returned",done.await(10,java.util.concurrent.TimeUnit.SECONDS));
      assertEquals("Reject old token, changed source and private source; clear on invalidation/completion","true",result.get());
    }
 }
 @Test public void finiteMovieNativeResumeAndCompletion() throws Exception {
    try(ActivityScenario<MainActivity> sc=ActivityScenario.launch(MainActivity.class)){
      AtomicBoolean pageReady=new AtomicBoolean(false);
      long deadline=SystemClock.elapsedRealtime()+20000;
      while(SystemClock.elapsedRealtime()<deadline&&!pageReady.get()){
        sc.onActivity(a->{android.webkit.WebView w=(android.webkit.WebView)field(a,"web");if(w!=null)w.evaluateJavascript("Boolean(document.documentElement.dataset.ready==='true')",v->pageReady.set("true".equals(v)));});SystemClock.sleep(150);
      }
      assertTrue("Trusted local Player page ready",pageReady.get());
      final JSONObject row=new JSONObject().put("id","native-resume-test").put("name","Finite movie fixture").put("url","asset:///demo/coast-documentary.webm").put("media","movie").put("resumeAllowed",true).put("resumeToken","0123456789abcdef0123456789abcdef").put("resumeMs",6000).put("resumeDurationMs",18000);
      sc.onActivity(a->{set(a,"lineup",new JSONArray().put(row));set(a,"selectedLocalMedia",Uri.parse(row.optString("url")));set(a,"channelIndex",0);call(a,"openPlayer");});
      AtomicBoolean resumed=new AtomicBoolean(false);
      deadline=SystemClock.elapsedRealtime()+25000;
      while(SystemClock.elapsedRealtime()<deadline&&!resumed.get()){
        sc.onActivity(a->{ExoPlayer p=(ExoPlayer)field(a,"player");resumed.set(p!=null&&p.getPlaybackState()==Player.STATE_READY&&p.getCurrentPosition()>=6000&&p.getCurrentPosition()<12000&&p.isCurrentMediaItemSeekable());});SystemClock.sleep(100);
      }
      assertTrue("Native finite seek resumed within requested interval",resumed.get());
      sc.onActivity(a->{ExoPlayer p=(ExoPlayer)field(a,"player");p.seekTo(10000);p.play();});
      AtomicBoolean completed=new AtomicBoolean(false);
      deadline=SystemClock.elapsedRealtime()+25000;
      while(SystemClock.elapsedRealtime()<deadline&&!completed.get()){
        sc.onActivity(a->{ExoPlayer p=(ExoPlayer)field(a,"player");completed.set(p!=null&&p.getPlaybackState()==Player.STATE_ENDED&&row.optLong("resumeMs",-1)==0);});SystemClock.sleep(150);
      }
      assertTrue("Actual native completion clears position",completed.get());
      sc.onActivity(a->call(a,"closePlayer"));
    }
 }
 @Test public void radioPresentationHasStationIdentity() throws Exception {
    try(ActivityScenario<MainActivity> sc=ActivityScenario.launch(MainActivity.class)){
      sc.onActivity(a->{try{
        Uri fixture=Uri.parse("asset:///demo/aurora.webm");
        set(a,"lineup",new JSONArray().put(new JSONObject().put("name","Radio Fixture").put("url",fixture.toString()).put("media","radio").put("group","Local test")));
        set(a,"selectedLocalMedia",fixture);set(a,"channelIndex",0);call(a,"openPlayer");
        android.widget.LinearLayout stage=(android.widget.LinearLayout)field(a,"radioStage");assertNotNull(stage);assertEquals("Radio Fixture",((android.widget.TextView)stage.getChildAt(2)).getText().toString());
        call(a,"closePlayer");assertNull(field(a,"radioStage"));
      }catch(Exception e){throw new AssertionError(e);}});
    }
 }
 @Test public void deviceKeystoreRoundTripAndCiphertext() throws Exception {
    Context ctx=InstrumentationRegistry.getInstrumentation().getTargetContext();
    File f=new File(ctx.getNoBackupFilesDir(),"library.enc");
    // Fresh emulator only; test isolated app data and do not require an IPTV subscription.
    String original=new DeviceLibrary(ctx).load();
    String sample="{\"cfg\":{\"channels\":[],\"sources\":[]},\"probe\":\"ZAP_TEST_PRIVATE_42\"}";
    assertTrue(new DeviceLibrary(ctx).save(sample));
    assertEquals(sample,new DeviceLibrary(ctx).load());
    byte[] bytes=new byte[(int)f.length()];try(FileInputStream in=new FileInputStream(f)){assertEquals(bytes.length,in.read(bytes));}
    assertFalse(new String(bytes,StandardCharsets.ISO_8859_1).contains("ZAP_TEST_PRIVATE_42"));
    if(original!=null&&!original.isEmpty())assertTrue(new DeviceLibrary(ctx).save(original));else assertTrue(f.delete());
 }
 @Test public void launchNativePlaybackAndRemoteDrawer() throws Exception {
    try(ActivityScenario<MainActivity> sc=ActivityScenario.launch(MainActivity.class)){
       AtomicBoolean ready=new AtomicBoolean(false);
       sc.onActivity(a->{
          String mode=InstrumentationRegistry.getArguments().getString("expectedTv");
          if(mode!=null)assertEquals(Boolean.parseBoolean(mode),(boolean)field(a,"television"));assertEquals(BuildConfig.PLAYER_TV,(boolean)field(a,"television"));assertEquals(BuildConfig.PLAYER_TV?"org.zapnoria.tv":"ch.sdev.zacte.player.mobile",a.getPackageName());
          try{
             Uri fixture=Uri.parse("asset:///demo/aurora.webm");JSONArray list=new JSONArray();
             for(int i=0;i<4;i++){JSONObject c=new JSONObject();c.put("name","Fixture "+(i+1));c.put("url",fixture.toString());c.put("group","Tests");list.put(c);}
             set(a,"lineup",list);set(a,"selectedLocalMedia",fixture);set(a,"channelIndex",0);call(a,"openPlayer");
          }catch(Exception e){throw new AssertionError(e);}
       });
       long until=SystemClock.elapsedRealtime()+25000;
       while(SystemClock.elapsedRealtime()<until&&!ready.get()){
          sc.onActivity(a->{ExoPlayer p=(ExoPlayer)field(a,"player");long[] timing=(long[])field(a,"tuneStarted");ready.set(p!=null&&timing[0]==0L&&p.getPlaybackState()!=Player.STATE_IDLE);});SystemClock.sleep(150);
       }
       if(!ready.get())sc.onActivity(a->{ExoPlayer p=(ExoPlayer)field(a,"player");View v=(View)field(a,"playerView");android.util.Log.e("ZacteRuntime","First frame diagnostic: state="+p.getPlaybackState()+" requested="+p.getPlayWhenReady()+" suppression="+p.getPlaybackSuppressionReason()+" error="+p.getPlayerError()+" position="+p.getCurrentPosition()+" size="+v.getWidth()+"x"+v.getHeight()+" focus="+a.hasWindowFocus()+" attached="+v.isAttachedToWindow());});
       assertTrue("Local WebM first frame not rendered",ready.get());
       sc.onActivity(a->call(a,"showControls"));
       InstrumentationRegistry.getInstrumentation().waitForIdleSync();
       sc.onActivity(a->{
          View root=(View)field(a,"root"),dock=(View)field(a,"controls");
          android.widget.ImageButton mark=(android.widget.ImageButton)field(a,"dockAbout");
          assertNotNull(mark);assertTrue(mark.getWidth()>0&&mark.getHeight()>0);
          android.graphics.RectF r=new android.graphics.RectF(mark.getDrawable().getBounds());
          mark.getImageMatrix().mapRect(r);
          assertTrue("AIO aspect ratio "+r.width()/r.height(),Math.abs(r.width()/r.height()-250f/162f)<.13f);
          assertTrue("Discreet AIO artwork",r.width()<=mark.getWidth()*.65f&&r.height()<=mark.getHeight()*.5f);
          assertTrue("Safe dock margins",dock.getLeft()>0&&dock.getRight()<root.getWidth()&&dock.getBottom()<root.getHeight());
          android.widget.LinearLayout row=(android.widget.LinearLayout)field(a,"commandRow");
          boolean tv=(boolean)field(a,"television");float density=a.getResources().getDisplayMetrics().density;
          assertEquals("Form 2.0 command row",Math.round((tv?56:48)*density),row.getHeight());
          assertEquals("Metadata and transport above command row",android.widget.LinearLayout.VERTICAL,((android.widget.LinearLayout)dock).getOrientation());
          for(int i=0;i<row.getChildCount();i++){View command=row.getChildAt(i);assertTrue("Command focusable",command.isFocusable());assertTrue("Command height",command.getHeight()>=Math.round((tv?56:48)*density));assertTrue("Command within dock",command.getLeft()>=0&&command.getRight()<=row.getWidth());assertNotNull("Command accessible name",command.getContentDescription());}
       });
       capturePlayback("zacte-native-playback");
       sc.onActivity(a->{
          View controls=(View)field(a,"controls");controls.setVisibility(View.GONE);((View)field(a,"playerView")).requestFocus();
          key(a,KeyEvent.KEYCODE_CHANNEL_UP);assertEquals(View.VISIBLE,((View)field(a,"zapBanner")).getVisibility());assertEquals(View.GONE,controls.getVisibility());View banner=(View)field(a,"zapBanner");assertTrue(banner.getLayoutParams().height<=Math.round(38*a.getResources().getDisplayMetrics().density));key(a,KeyEvent.KEYCODE_CHANNEL_DOWN);
          // MENU is the explicit drawer action; seekable VOD now uses Left/Right for seeking.
          if(BuildConfig.PLAYER_TV)key(a,KeyEvent.KEYCODE_MENU);else call(a,"openDrawer");assertEquals(View.VISIBLE,((View)field(a,"drawer")).getVisibility());android.widget.FrameLayout.LayoutParams drawerParams=(android.widget.FrameLayout.LayoutParams)((View)field(a,"drawer")).getLayoutParams();if(BuildConfig.PLAYER_TV){assertEquals(-1,drawerParams.height);assertEquals(android.view.Gravity.START,drawerParams.gravity);}else{assertEquals(-1,drawerParams.width);assertEquals(android.view.Gravity.BOTTOM,drawerParams.gravity);}
          ListView list=(ListView)field(a,"channelList");assertEquals(4,list.getCount());
          assertTrue(list.performItemClick(list.getChildAt(0),1,1));assertEquals(1,((int[])field(a,"paneChannels"))[0]);
          if(BuildConfig.PLAYER_TV)key(a,KeyEvent.KEYCODE_BACK);assertEquals(View.GONE,((View)field(a,"drawer")).getVisibility());
          if(!BuildConfig.PLAYER_TV){
            call(a,"openDrawer");View header=(View)field(a,"drawerTitle");
            long now=SystemClock.uptimeMillis();float dy=96*a.getResources().getDisplayMetrics().density;
            android.view.MotionEvent down=android.view.MotionEvent.obtain(now,now,android.view.MotionEvent.ACTION_DOWN,10,10,0);
            android.view.MotionEvent up=android.view.MotionEvent.obtain(now,now+180,android.view.MotionEvent.ACTION_UP,10,10+dy,0);
            try{assertTrue(header.dispatchTouchEvent(down));assertTrue(header.dispatchTouchEvent(up));}finally{down.recycle();up.recycle();}
            assertEquals(View.GONE,((View)field(a,"drawer")).getVisibility());
          }
          key(a,KeyEvent.KEYCODE_LAST_CHANNEL);assertEquals(0,((int[])field(a,"paneChannels"))[0]);
          View primary=(View)field(a,"playerView");android.view.ViewParent stableParent=primary.getParent();key(a,KeyEvent.KEYCODE_PROG_GREEN);assertEquals(2,((int[])field(a,"paneChannels")).length);assertSame(stableParent,primary.getParent());
          key(a,KeyEvent.KEYCODE_DPAD_RIGHT);assertEquals(1,field(a,"selectedPane"));assertEquals(0f,((ExoPlayer)field(a,"player")).getVolume(),0.001f);assertEquals(1f,((ExoPlayer)((java.util.ArrayList<?>)field(a,"extraPlayers")).get(0)).getVolume(),0.001f);
          key(a,KeyEvent.KEYCODE_MENU);assertEquals(View.VISIBLE,((View)field(a,"drawer")).getVisibility());
          key(a,KeyEvent.KEYCODE_BACK);key(a,KeyEvent.KEYCODE_PROG_RED);assertSame(stableParent,primary.getParent());assertEquals(1,((int[])field(a,"paneChannels")).length);assertEquals(1f,((ExoPlayer)field(a,"player")).getVolume(),.001f);
          assertNotNull(field(a,"zapLogo"));assertNotNull(field(a,"zapInitials"));try{Method hud=MainActivity.class.getDeclaredMethod("showGestureHud",String.class,int.class);hud.setAccessible(true);hud.invoke(a,"Volume",65);assertEquals(View.VISIBLE,((View)field(a,"gestureHud")).getVisibility());assertEquals(65,((android.widget.ProgressBar)field(a,"gestureProgress")).getProgress());}catch(Exception e){throw new AssertionError(e);}
          call(a,"closePlayer");assertNull(field(a,"player"));
       });
    }
 }

 @Test public void dualViewRendersBothLocalFixtures() throws Exception {
    try(ActivityScenario<MainActivity> sc=ActivityScenario.launch(MainActivity.class)){
       sc.onActivity(a->{try{
          Uri fixture=Uri.parse("asset:///demo/aurora.webm");JSONArray list=new JSONArray();
          for(int i=0;i<2;i++){JSONObject c=new JSONObject();c.put("name","Dual "+(i+1));c.put("url",fixture.toString());c.put("group","Tests");list.put(c);}
          set(a,"lineup",list);set(a,"selectedLocalMedia",fixture);set(a,"channelIndex",0);call(a,"openPlayer");
       }catch(Exception e){throw new AssertionError(e);}});
       AtomicBoolean first=new AtomicBoolean(false);
       long end=SystemClock.elapsedRealtime()+25000;
       while(SystemClock.elapsedRealtime()<end&&!first.get()){
          sc.onActivity(a->{ExoPlayer p=(ExoPlayer)field(a,"player");first.set(p!=null&&((long[])field(a,"tuneStarted"))[0]==0L&&p.getPlaybackState()==Player.STATE_READY);});SystemClock.sleep(150);
       }
       assertTrue("Primary first frame",first.get());
       sc.onActivity(a->{View primary=(View)field(a,"playerView");android.view.ViewParent parent=primary.getParent();key(a,KeyEvent.KEYCODE_PROG_GREEN);assertSame(parent,primary.getParent());});
       AtomicBoolean both=new AtomicBoolean(false);end=SystemClock.elapsedRealtime()+25000;
       while(SystemClock.elapsedRealtime()<end&&!both.get()){
          sc.onActivity(a->{java.util.ArrayList<?> extras=(java.util.ArrayList<?>)field(a,"extraPlayers");if(extras.size()!=1)return;ExoPlayer p=(ExoPlayer)extras.get(0);long[] times=(long[])field(a,"tuneStarted");both.set(times[0]==0L&&times[1]==0L&&p.getPlaybackState()==Player.STATE_READY&&p.getCurrentPosition()>0);});SystemClock.sleep(150);
       }
       assertTrue("Both local players must decode, not merely exist",both.get());
       capturePlayback("zacte-native-dual");
       sc.onActivity(a->{assertEquals(0f,((ExoPlayer)((java.util.ArrayList<?>)field(a,"extraPlayers")).get(0)).getVolume(),.001f);call(a,"closePlayer");});
    }
 }

 @Test public void coldStartAndInsetsAreSafe() throws Exception {
    try(ActivityScenario<MainActivity> sc=ActivityScenario.launch(MainActivity.class)){
       sc.onActivity(a->{View root=(View)field(a,"root");assertNotNull(root);call(a,"immersive");root.requestApplyInsets();assertNotNull(field(a,"web"));});
       InstrumentationRegistry.getInstrumentation().waitForIdleSync();
       sc.onActivity(a->{View root=(View)field(a,"root");assertTrue(root.isAttachedToWindow());if(android.os.Build.VERSION.SDK_INT>=30&&!(boolean)field(a,"television")){android.view.WindowInsets insets=root.getRootWindowInsets();assertNotNull(insets);android.graphics.Insets bars=insets.getInsets(android.view.WindowInsets.Type.systemBars()|android.view.WindowInsets.Type.displayCutout());assertTrue(root.getPaddingTop()>=bars.top);assertTrue(root.getPaddingBottom()>=bars.bottom);}});
    }
 }

 @Test public void companionAuthenticatedLanAndRevocation() throws Exception {
    java.net.InetAddress ip=null;
    java.util.Enumeration<java.net.NetworkInterface> all=java.net.NetworkInterface.getNetworkInterfaces();
    while(all.hasMoreElements()&&ip==null){java.net.NetworkInterface n=all.nextElement();if(!n.isUp()||n.isLoopback())continue;java.util.Enumeration<java.net.InetAddress> addresses=n.getInetAddresses();while(addresses.hasMoreElements()){java.net.InetAddress a=addresses.nextElement();if(a instanceof java.net.Inet4Address&&a.isSiteLocalAddress()&&!a.isLoopbackAddress()){ip=a;break;}}}
    assertNotNull("Private IPv4 required for LAN test",ip);
    java.util.concurrent.LinkedBlockingQueue<String> commands=new java.util.concurrent.LinkedBlockingQueue<>();
    try(CompanionServer server=new CompanionServer(ip,commands::offer)){
      try(java.net.Socket legacy=new java.net.Socket()){
        try{legacy.connect(new java.net.InetSocketAddress(ip,38742),1500);fail("Retired extension HTTP port is listening");}catch(java.io.IOException expected){}
      }
      assertFalse(server.isPaired());
      org.zapnoria.remote.RemoteClient.send(ip,CompanionServer.PORT,server.code,"PING");
      assertTrue(server.isPaired());
      assertNull(commands.poll(100,java.util.concurrent.TimeUnit.MILLISECONDS));
      try{org.zapnoria.remote.RemoteClient.send(ip,CompanionServer.PORT,org.zapnoria.remote.RemoteProtocol.randomHex(),"OK");fail("Wrong pairing code accepted");}catch(java.io.IOException expected){}
      assertNull(commands.poll(100,java.util.concurrent.TimeUnit.MILLISECONDS));
      org.zapnoria.remote.RemoteClient.send(ip,CompanionServer.PORT,server.code,"RIGHT");
      assertEquals("RIGHT",commands.poll(2,java.util.concurrent.TimeUnit.SECONDS));
      RemoteCatalog catalog=RemoteCatalog.parse("[{\"id\":\"local\",\"name\":\"Test TV\",\"kind\":\"tv\"}]");
      server.setCatalog(offset->catalog.page(offset,"local"));
      org.json.JSONObject result=new org.json.JSONObject(org.zapnoria.remote.RemoteClient.catalog(ip,CompanionServer.PORT,server.code,0));
      assertEquals(catalog.revision,result.getString("revision"));assertEquals("Test TV",result.getJSONArray("rows").getJSONObject(0).getString("name"));assertNull(commands.poll(100,java.util.concurrent.TimeUnit.MILLISECONDS));
      org.zapnoria.remote.RemoteClient.send(ip,CompanionServer.PORT,server.code,"NAV_TV");
      assertEquals("NAV_TV",commands.poll(2,java.util.concurrent.TimeUnit.SECONDS));
      java.util.concurrent.LinkedBlockingQueue<String> casts=new java.util.concurrent.LinkedBlockingQueue<>();
      server.setCastReceiver(casts::offer);String link="https://example.com/fixture.m3u8";
      org.zapnoria.remote.RemoteClient.cast(ip,CompanionServer.PORT,server.code,link);
      assertEquals(link,casts.poll(2,java.util.concurrent.TimeUnit.SECONDS));
      String tracked="https://media.example/manifest?fixture=temporary&expires=123",id=org.zapnoria.remote.RemoteProtocol.randomHex();
      server.setTrackedReceiver((rid,url)->{if(id.equals(rid))casts.offer(url);});
      assertEquals("unknown",org.zapnoria.remote.RemoteClient.castStatus(ip,CompanionServer.PORT,server.code,id));
      org.zapnoria.remote.RemoteClient.castTracked(ip,CompanionServer.PORT,server.code,id,tracked);
      assertEquals(tracked,casts.poll(2,java.util.concurrent.TimeUnit.SECONDS));
      assertEquals("pending",org.zapnoria.remote.RemoteClient.castStatus(ip,CompanionServer.PORT,server.code,id));
      server.castProgress(id,"loading");server.castProgress(id,"frame");server.castProgress(id,"playing");
      assertEquals("playing",org.zapnoria.remote.RemoteClient.castStatus(ip,CompanionServer.PORT,server.code,id));
      java.util.concurrent.LinkedBlockingQueue<String> additions=new java.util.concurrent.LinkedBlockingQueue<>();
      server.setLibraryReceiver((cmd,url)->additions.offer(cmd+" "+url));
      org.zapnoria.remote.RemoteClient.addMedia(ip,CompanionServer.PORT,server.code,"ADD_RADIO","https://example.org/radio.mp3");
      assertEquals("ADD_RADIO https://example.org/radio.mp3",additions.poll(2,java.util.concurrent.TimeUnit.SECONDS));
      try{org.zapnoria.remote.RemoteClient.addMedia(ip,CompanionServer.PORT,server.code,"ADD_TV","https://example.org/live.m3u8?token=x");fail("Temporary link accepted");}catch(java.io.IOException expected){}

      try{org.zapnoria.remote.RemoteClient.cast(ip,CompanionServer.PORT,server.code,"file:///private");fail("Invalid cast accepted");}catch(java.io.IOException expected){}assertNull(casts.poll(100,java.util.concurrent.TimeUnit.MILLISECONDS));
      assertTrue(server.isLive());server.close();assertFalse(server.isLive());
      try{org.zapnoria.remote.RemoteClient.send(ip,CompanionServer.PORT,server.code,"OK");fail("Revoked server accepted command");}catch(java.io.IOException expected){}
    }
 }

 @Test public void remoteCatalogExcludesSourcesAndRejectsStaleSelection() throws Exception {
  org.json.JSONArray source=new org.json.JSONArray();
  for(int i=0;i<45;i++)source.put(new org.json.JSONObject().put("id","private-"+i).put("name","Channel "+i).put("group","News").put("kind","tv").put("url","https://secret.example/user/password"));
  RemoteCatalog c=RemoteCatalog.parse(source.toString());
  org.json.JSONObject first=new org.json.JSONObject(c.page(0,"private-0")),last=new org.json.JSONObject(c.page(40,""));
  assertEquals(40,first.getJSONArray("rows").length());assertTrue(first.getJSONArray("rows").getJSONObject(0).getBoolean("active"));assertEquals(5,last.getJSONArray("rows").length());assertFalse(first.toString().contains("secret.example"));assertFalse(first.toString().contains("private-0"));
  assertEquals("private-0",c.resolve(c.revision,0));assertNull(c.resolve(RemoteCatalog.empty().revision,0));assertNull(c.resolve(c.revision,45));
 }

 // A first-frame-only assertion missed a field regression. Require advancing audio AND video across zaps.
 @Test public void continuousAvHlsAfterZapping() throws Exception {
    try(ActivityScenario<MainActivity> sc=ActivityScenario.launch(MainActivity.class)){
       sc.onActivity(a->{try{
          Uri fixture=Uri.parse("asset:///demo/qa-av/stream.m3u8");JSONArray list=new JSONArray();
          for(int i=0;i<3;i++)list.put(new JSONObject().put("name","AV "+i).put("url",fixture.toString()).put("kind","hls").put("media","tv").put("group","Tests"));
          set(a,"lineup",list);set(a,"selectedLocalMedia",fixture);set(a,"channelIndex",0);call(a,"openPlayer");
       }catch(Exception e){throw new AssertionError(e);}});
       for(int zap=0;zap<3;zap++){
          final int expectedChannel=zap;
          if(zap>0)sc.onActivity(a->{key(a,KeyEvent.KEYCODE_CHANNEL_UP);assertEquals(expectedChannel,((int[])field(a,"paneChannels"))[0]);androidx.media3.ui.PlayerView pv=(androidx.media3.ui.PlayerView)field(a,"playerView");assertEquals(View.VISIBLE,pv.findViewById(androidx.media3.ui.R.id.exo_shutter).getVisibility());});
          long deadline=SystemClock.elapsedRealtime()+25000;AtomicBoolean progressed=new AtomicBoolean(false);
          final long[] basePosition={-1};final int[] baseVideo={-1},baseAudio={-1};
          while(SystemClock.elapsedRealtime()<deadline&&!progressed.get()){
             sc.onActivity(a->{ExoPlayer p=(ExoPlayer)field(a,"player");
                assertFalse("Default route must not instantiate DSP",(boolean)field(a,"enhancedPlayer"));
                androidx.media3.exoplayer.DecoderCounters v=p.getVideoDecoderCounters(),audio=p.getAudioDecoderCounters();
                if(v!=null)v.ensureUpdated();if(audio!=null)audio.ensureUpdated();
                assertEquals(expectedChannel,((int[])field(a,"paneChannels"))[0]);
                if(p.isPlaying()&&v!=null&&audio!=null){
                    long position=p.getCurrentPosition();int vr=v.renderedOutputBufferCount,ar=audio.renderedOutputBufferCount;
                    if(basePosition[0]<0||position<basePosition[0]||vr<baseVideo[0]||ar<baseAudio[0]){basePosition[0]=position;baseVideo[0]=vr;baseAudio[0]=ar;}
                    progressed.set(position-basePosition[0]>=2000&&vr-baseVideo[0]>=45&&ar-baseAudio[0]>=35);
                }
             });SystemClock.sleep(250);
          }
          assertTrue("Continuous AV decode failed after tune "+zap,progressed.get());
       }
       sc.onActivity(a->call(a,"closePlayer"));
    }
 }

 private static String httpBody(java.net.InetAddress ip,String method,String path,String data)throws Exception{
  byte[] body=data.getBytes(java.nio.charset.StandardCharsets.US_ASCII);
  try(java.net.Socket s=new java.net.Socket()){s.connect(new java.net.InetSocketAddress(ip,38742),2000);s.setSoTimeout(3000);
   String header=method+" "+path+" HTTP/1.1\r\nHost: "+ip.getHostAddress()+"\r\nOrigin: chrome-extension://aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa\r\nContent-Length: "+body.length+"\r\nConnection: close\r\n\r\n";
   s.getOutputStream().write(header.getBytes(java.nio.charset.StandardCharsets.US_ASCII));s.getOutputStream().write(body);s.getOutputStream().flush();
   java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream();byte[] buf=new byte[512];for(int n;(n=s.getInputStream().read(buf))!=-1;)out.write(buf,0,n);
   String response=out.toString("US-ASCII");int boundary=response.indexOf("\r\n\r\n");assertTrue(boundary>=0);if(response.startsWith("HTTP/1.1 200 ")){assertTrue(response.substring(0,boundary).contains("Access-Control-Allow-Origin: chrome-extension://aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"));return response.substring(boundary+4);}return null;
  }
 }
}
