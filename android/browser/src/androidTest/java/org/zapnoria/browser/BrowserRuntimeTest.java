package org.zapnoria.browser;
import android.os.SystemClock;
import android.view.View;
import android.webkit.WebView;
import android.widget.Button;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.Test;
import org.junit.runner.RunWith;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.Assert.*;
@RunWith(AndroidJUnit4.class) public class BrowserRuntimeTest {
 @Test public void nativeWebViewDiscoversMediaWithoutPlaying() throws Exception {
  try(ActivityScenario<BrowserActivity> scenario=ActivityScenario.launch(BrowserActivity.class)){
   scenario.onActivity(a->{WebView web=a.findViewById(android.R.id.content).findViewWithTag("browser_web");assertNotNull(web);assertFalse(web.getSettings().getAllowFileAccess());assertFalse(web.getSettings().getAllowContentAccess());assertTrue(web.getSettings().getMediaPlaybackRequiresUserGesture());web.loadDataWithBaseURL("https://example.test/","<!doctype html><title>Test media</title><a href='https://example.test/live.m3u8'>TV</a><a href='https://example.test/radio.mp3'>Radio</a><a href='https://user:pass@example.test/private.mp4'>Rejected</a>","text/html","UTF-8","https://example.test/");});
   AtomicBoolean found=new AtomicBoolean(false);java.util.concurrent.atomic.AtomicReference<String> evidence=new java.util.concurrent.atomic.AtomicReference<>("none");long deadline=SystemClock.elapsedRealtime()+20000;
   while(SystemClock.elapsedRealtime()<deadline&&!found.get()){scenario.onActivity(a->{Button b=a.findViewById(android.R.id.content).findViewWithTag("media_scan");WebView w=a.findViewById(android.R.id.content).findViewWithTag("browser_web");evidence.set("url="+w.getUrl()+" button="+(b==null?"missing":b.getText()));found.set(b!=null&&a.getString(R.string.found,2).contentEquals(b.getText()));});SystemClock.sleep(250);}
   assertTrue("Native WebView must discover two authorized-format fixture URLs: "+evidence.get(),found.get());
  }
 }

 // Synthetic selected-source properties exercise the real WebView/UI, not provider decoding.
 @Test public void quickCastOnlyForUnambiguousSelectedVideo() throws Exception {
  try(ActivityScenario<BrowserActivity> scenario=ActivityScenario.launch(BrowserActivity.class)){
   for(int n=1;n<=2;n++){
    final int count=n;
    scenario.onActivity(a->{WebView web=a.findViewById(android.R.id.content).findViewWithTag("browser_web");String html="<!doctype html><video id='v'></video><script>Object.defineProperty(document.getElementById('v'),'currentSrc',{value:'https://example.test/film.mp4'});";
     if(count==2)html+="const w=document.createElement('video');document.body.appendChild(w);Object.defineProperty(w,'currentSrc',{value:'https://example.test/other.mp4'});";
     html+="</script>";web.loadDataWithBaseURL("https://example.test/test"+count,html,"text/html","UTF-8","https://example.test/test"+count);});
    AtomicBoolean found=new AtomicBoolean(false);java.util.concurrent.atomic.AtomicReference<String> evidence=new java.util.concurrent.atomic.AtomicReference<>("none");long deadline=SystemClock.elapsedRealtime()+20000;
    while(SystemClock.elapsedRealtime()<deadline&&!found.get()){scenario.onActivity(a->{Button b=a.findViewById(android.R.id.content).findViewWithTag("media_scan");View quick=a.findViewById(android.R.id.content).findViewWithTag("quick_cast");WebView w=a.findViewById(android.R.id.content).findViewWithTag("browser_web");evidence.set("url="+w.getUrl()+" button="+(b==null?"missing":b.getText()));found.set(b!=null&&quick!=null&&a.getString(R.string.found,count).contentEquals(b.getText())&&quick.getVisibility()==(count==1?View.VISIBLE:View.GONE));});SystemClock.sleep(250);}
    assertTrue("Quick Cast must be available only for exactly one selected video: "+evidence.get(),found.get());
   }
  }
 }

 // Actual moving audiovisual data, not a fabricated currentSrc.
 @Test public void delayedEmbeddedPlayerDecodesAndExposesActualSource() throws Exception {
  final String page="https://fixture.example.test/watch",media="https://fixture.example.test/movie.mp4";
  final byte[] movie;
  try(java.io.InputStream in=androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().getContext().getAssets().open("browser-qa.mp4")){
   java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream();byte[] buf=new byte[8192];for(int n;(n=in.read(buf))!=-1;)out.write(buf,0,n);movie=out.toByteArray();
  }
  assertTrue("Generated MP4 fixture missing",movie.length>10000);
  final String html="<!doctype html><meta name='viewport' content='width=device-width'><title>Reference streaming page</title><div id='host'>Loading player...</div><script>setTimeout(()=>{const host=document.getElementById('host');const f=document.createElement('iframe');f.id='frame';f.style='width:100%;height:230px';host.replaceChildren(f);f.srcdoc='<video id=\"movie\" muted playsinline loop controls width=\"320\" height=\"180\" src=\"/movie.mp4\"></video><script>document.getElementById(\"movie\").play().catch(()=>{});<\\/script>';},1800);</script>";
  try(ActivityScenario<BrowserActivity> scenario=ActivityScenario.launch(BrowserActivity.class)){
   scenario.onActivity(a->{WebView web=a.findViewById(android.R.id.content).findViewWithTag("browser_web");
    // Intercept only deterministic test URLs; the actual WebView decoder and discovery code remain in use.
    web.getSettings().setMediaPlaybackRequiresUserGesture(false);
    web.setWebViewClient(new android.webkit.WebViewClient(){
     @Override public android.webkit.WebResourceResponse shouldInterceptRequest(WebView view,android.webkit.WebResourceRequest r){
      String u=r.getUrl().toString();
      if(u.equals(page))return new android.webkit.WebResourceResponse("text/html","UTF-8",new java.io.ByteArrayInputStream(html.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
      if(!u.equals(media))return new android.webkit.WebResourceResponse("text/plain","UTF-8",404,"Not Found",java.util.Collections.emptyMap(),new java.io.ByteArrayInputStream(new byte[0]));
      String range=r.getRequestHeaders().get("Range");if(range==null)range=r.getRequestHeaders().get("range");int start=0,end=movie.length-1;
      java.util.Map<String,String> headers=new java.util.HashMap<>();headers.put("Accept-Ranges","bytes");
      if(range!=null&&range.matches("bytes=[0-9]+-[0-9]*")){String[] p=range.substring(6).split("-",-1);try{start=Integer.parseInt(p[0]);if(!p[1].isEmpty())end=Math.min(end,Integer.parseInt(p[1]));}catch(NumberFormatException e){start=movie.length;}}
      if(start<0||start>end||start>=movie.length)return new android.webkit.WebResourceResponse("text/plain","UTF-8",416,"Range Not Satisfiable",headers,new java.io.ByteArrayInputStream(new byte[0]));
      boolean partial=range!=null&&range.matches("bytes=[0-9]+-[0-9]*");if(partial)headers.put("Content-Range","bytes "+start+"-"+end+"/"+movie.length);headers.put("Content-Length",String.valueOf(end-start+1));
      return new android.webkit.WebResourceResponse("video/mp4",null,partial?206:200,partial?"Partial Content":"OK",headers,new java.io.ByteArrayInputStream(movie,start,end-start+1));
     }
    });web.loadUrl(page);
   });
   java.util.concurrent.atomic.AtomicReference<String> evidence=new java.util.concurrent.atomic.AtomicReference<>("none");
   AtomicBoolean decoded=new AtomicBoolean(false),detected=new AtomicBoolean(false);
   long deadline=SystemClock.elapsedRealtime()+35000;
   while(SystemClock.elapsedRealtime()<deadline&&!(decoded.get()&&detected.get())){
    scenario.onActivity(a->{WebView web=a.findViewById(android.R.id.content).findViewWithTag("browser_web");
     web.evaluateJavascript("(()=>{const v=document.getElementById('frame')?.contentDocument?.getElementById('movie');return v?[v.currentSrc,v.currentTime,v.videoWidth,v.readyState,v.paused,v.error?.code||0]:null})()",raw->{evidence.set(raw);try{org.json.JSONArray x=new org.json.JSONArray(raw);decoded.set(media.equals(x.getString(0))&&x.getDouble(1)>0.7&&x.getInt(2)>0&&x.getInt(3)>=2&&!x.getBoolean(4));}catch(Exception ignored){}});
     View quick=a.findViewById(android.R.id.content).findViewWithTag("quick_cast");Button count=a.findViewById(android.R.id.content).findViewWithTag("media_scan");try{java.lang.reflect.Field f=BrowserActivity.class.getDeclaredField("quickUrl");f.setAccessible(true);detected.set(quick!=null&&quick.getVisibility()==View.VISIBLE&&count!=null&&media.equals(f.get(a)));}catch(Exception e){throw new AssertionError(e);}
    });SystemClock.sleep(350);
   }
   assertTrue("Real decoded video must advance: "+evidence.get(),decoded.get());
   assertTrue("Browser must identify the selected source of the delayed embedded player: "+evidence.get(),detected.get());
  }
 }

 @Test public void shieldFiltersSubresourcesAndPreservesAllowedScripts() throws Exception {
  final ShieldPolicy policy=new ShieldPolicy();policy.configure(true,true,true);policy.page("https://fixture.example.test/watch");
  try(ActivityScenario<BrowserActivity> scenario=ActivityScenario.launch(BrowserActivity.class)){
   scenario.onActivity(a->{WebView web=a.findViewById(android.R.id.content).findViewWithTag("browser_web");
    web.setWebViewClient(new ShieldWebClient(policy){
     @Override public android.webkit.WebResourceResponse shouldInterceptRequest(WebView v,android.webkit.WebResourceRequest r){
      android.webkit.WebResourceResponse blocked=super.shouldInterceptRequest(v,r);if(blocked!=null)return blocked;
      String host=r.getUrl().getHost(),code="fixture.example.test".equals(host)?"window.allowed=true;":"window.trackerRan=true;";
      return new android.webkit.WebResourceResponse("application/javascript","UTF-8",200,"OK",java.util.Collections.singletonMap("Cache-Control","no-store"),new java.io.ByteArrayInputStream(code.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
     }
    });
    web.loadDataWithBaseURL("https://fixture.example.test/watch","<!doctype html><script src='https://fixture.example.test/player.js'></script><script src='https://ads.doubleclick.net/test.js'></script><script>window.finished=true;</script>","text/html","UTF-8","https://fixture.example.test/watch");
   });
   AtomicBoolean finished=new AtomicBoolean(false);java.util.concurrent.atomic.AtomicReference<String> evidence=new java.util.concurrent.atomic.AtomicReference<>("none");
   long deadline=SystemClock.elapsedRealtime()+15000;
   while(SystemClock.elapsedRealtime()<deadline&&!finished.get()){
    scenario.onActivity(a->{WebView web=a.findViewById(android.R.id.content).findViewWithTag("browser_web");web.evaluateJavascript("[!!window.finished,!!window.allowed,!!window.trackerRan]",raw->{evidence.set(raw);finished.set("[true,true,false]".equals(raw));});});SystemClock.sleep(250);
   }
   assertTrue("Allowed player resource must execute and blocked script must not: "+evidence.get(),finished.get());assertTrue(policy.count()>=1);
   policy.pausePage(true);
   scenario.onActivity(a->{WebView web=a.findViewById(android.R.id.content).findViewWithTag("browser_web");web.loadDataWithBaseURL("https://fixture.example.test/watch","<!doctype html><script src='https://ads.doubleclick.net/test.js?paused=1'></script><script>window.finished=true;</script>","text/html","UTF-8","https://fixture.example.test/watch");});
   AtomicBoolean bypass=new AtomicBoolean(false);deadline=SystemClock.elapsedRealtime()+15000;
   while(SystemClock.elapsedRealtime()<deadline&&!bypass.get()){scenario.onActivity(a->{WebView web=a.findViewById(android.R.id.content).findViewWithTag("browser_web");web.evaluateJavascript("!!window.finished&&!!window.trackerRan",raw->bypass.set("true".equals(raw)));});SystemClock.sleep(250);}
   assertTrue("Site pause must restore the fixture resource",bypass.get());
  }
 }

 @Test public void actualWebViewUsesBrowserOnlyProxy() throws Exception {
  assertTrue("Emulator WebView must support proxy override",ShieldNetwork.supported());
  java.util.concurrent.CountDownLatch seen=new java.util.concurrent.CountDownLatch(1),applied=new java.util.concurrent.CountDownLatch(1),cleared=new java.util.concurrent.CountDownLatch(1);
  try(ShieldTunnel tunnel=new ShieldTunnel(host->{if("shield-fixture.example.invalid".equals(host))seen.countDown();return java.util.Collections.singletonList(java.net.InetAddress.getByName("0.0.0.0"));});
      ActivityScenario<BrowserActivity> scenario=ActivityScenario.launch(BrowserActivity.class)){
   try{
    scenario.onActivity(a->androidx.webkit.ProxyController.getInstance().setProxyOverride(new androidx.webkit.ProxyConfig.Builder().addProxyRule("http://127.0.0.1:"+tunnel.port()).removeImplicitRules().build(),a::runOnUiThread,applied::countDown));
    assertTrue("Proxy override applied",applied.await(10,java.util.concurrent.TimeUnit.SECONDS));
    scenario.onActivity(a->{WebView web=a.findViewById(android.R.id.content).findViewWithTag("browser_web");web.loadUrl("https://shield-fixture.example.invalid/watch");});
    assertTrue("Actual WebView HTTPS request must reach the local resolver",seen.await(15,java.util.concurrent.TimeUnit.SECONDS));
    assertTrue(tunnel.queries()>0);
   }finally{
    scenario.onActivity(a->androidx.webkit.ProxyController.getInstance().clearProxyOverride(a::runOnUiThread,cleared::countDown));
    assertTrue("Proxy override cleared",cleared.await(10,java.util.concurrent.TimeUnit.SECONDS));
   }
  }
 }

 @Test public void compactTabsUseOneActiveWebView() throws Exception {
  try(ActivityScenario<BrowserActivity> scenario=ActivityScenario.launch(BrowserActivity.class)){
   scenario.onActivity(a->{
    android.view.ViewGroup content=a.findViewById(android.R.id.content),viewport=content.findViewWithTag("browser_viewport");
    Button tabs=content.findViewWithTag("tabs_button");assertEquals("1",tabs.getText().toString());assertEquals(1,viewport.getChildCount());
    try{
     java.lang.reflect.Method add=BrowserActivity.class.getDeclaredMethod("newTab",String.class),activate=BrowserActivity.class.getDeclaredMethod("activateTab",int.class),close=BrowserActivity.class.getDeclaredMethod("closeTab");
     add.setAccessible(true);activate.setAccessible(true);close.setAccessible(true);
     add.invoke(a,(Object)null);assertEquals("2",tabs.getText().toString());assertEquals(1,viewport.getChildCount());
     activate.invoke(a,0);assertEquals(1,viewport.getChildCount());close.invoke(a);assertEquals("1",tabs.getText().toString());assertEquals(1,viewport.getChildCount());
    }catch(Exception e){throw new AssertionError(e);}
   });
   androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().waitForIdleSync();
   scenario.onActivity(a->{android.view.ViewGroup content=a.findViewById(android.R.id.content);View top=content.findViewWithTag("browser_top"),bottom=content.findViewWithTag("browser_bottom"),viewport=content.findViewWithTag("browser_viewport");assertTrue(top.getHeight()>0&&bottom.getHeight()>0);assertTrue("Content must dominate chrome",viewport.getHeight()>top.getHeight()+bottom.getHeight());});
  }
 }

 @Test public void browserOnlyMediaDoesNotExposeQuickCast() throws Exception {
  try(ActivityScenario<BrowserActivity> scenario=ActivityScenario.launch(BrowserActivity.class)){
   scenario.onActivity(a->{WebView w=a.findViewById(android.R.id.content).findViewWithTag("browser_web");w.loadDataWithBaseURL("https://fixture.example.test/watch","<!doctype html><title>Browser-only video</title><video id='v'></video><script>Object.defineProperty(document.getElementById('v'),'currentSrc',{value:'blob:https://fixture.example.test/video'});</script>","text/html","UTF-8","https://fixture.example.test/watch");});
   AtomicBoolean found=new AtomicBoolean(false);long deadline=SystemClock.elapsedRealtime()+20000;
   while(SystemClock.elapsedRealtime()<deadline&&!found.get()){
    scenario.onActivity(a->{try{java.lang.reflect.Field f=BrowserActivity.class.getDeclaredField("candidates");f.setAccessible(true);java.util.List<?> rows=(java.util.List<?>)f.get(a);View quick=a.findViewById(android.R.id.content).findViewWithTag("quick_cast");found.set(rows.size()==1&&"browser-page".equals(((org.json.JSONObject)rows.get(0)).optString("origin"))&&quick.getVisibility()==View.GONE&&a.getString(R.string.no_direct_short).contentEquals(((Button)a.findViewById(android.R.id.content).findViewWithTag("media_scan")).getText()));}catch(Exception e){throw new AssertionError(e);}});SystemClock.sleep(250);
   }
   assertTrue("Browser-only video must be detected without enabling direct Cast",found.get());
  }
 }

 // Cross-origin media fixture: retain the actual production request observer,
 // and supply a local MP4 response instead of relying on a third-party server.
 @Test public void crossOriginPlayerTrafficIsObservedAndDecoded() throws Exception {crossOriginFixture("movie.mp4",false);}
 @Test public void crossOriginExtensionlessMediaIsObservedAndDecoded() throws Exception {crossOriginFixture("resource",true);}
 private void crossOriginFixture(String filename,boolean requireAuditor) throws Exception {
  org.junit.Assume.assumeTrue(android.os.Build.VERSION.SDK_INT>=26);
  final String page="https://publisher.example.test/watch",frame="https://cdn.example.test/player",movieUrl="https://cdn.example.test/"+filename;
  final byte[] movie;
  try(java.io.InputStream in=androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().getContext().getAssets().open("browser-qa.mp4")){
   java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream();byte[] buf=new byte[8192];for(int n;(n=in.read(buf))!=-1;)out.write(buf,0,n);movie=out.toByteArray();
  }
  final String outer="<!doctype html><title>Cross-origin QA</title><script>window.progress=0;addEventListener('message',e=>{if(e.origin==='https://cdn.example.test'&&typeof e.data==='number')window.progress=e.data;});</script><iframe allow='autoplay' allowfullscreen src='"+frame+"'></iframe>";
  final String inner="<!doctype html><video muted autoplay playsinline loop controls src='"+movieUrl+"'></video><script>const v=document.querySelector('video');v.addEventListener('timeupdate',()=>{if(v.videoWidth>0)parent.postMessage(v.currentTime,'https://publisher.example.test');});v.play().catch(()=>{});</script>";
  try(ActivityScenario<BrowserActivity> scenario=ActivityScenario.launch(BrowserActivity.class)){
   scenario.onActivity(a->{WebView w=a.findViewById(android.R.id.content).findViewWithTag("browser_web");android.webkit.WebViewClient original=w.getWebViewClient();w.getSettings().setMediaPlaybackRequiresUserGesture(false);
    w.setWebViewClient(new android.webkit.WebViewClient(){
     @Override public boolean shouldOverrideUrlLoading(WebView v,android.webkit.WebResourceRequest request){return original.shouldOverrideUrlLoading(v,request);}
     @Override public void onPageStarted(WebView v,String u,android.graphics.Bitmap f){original.onPageStarted(v,u,f);}
     @Override public void onPageFinished(WebView v,String u){original.onPageFinished(v,u);}
     @Override public android.webkit.WebResourceResponse shouldInterceptRequest(WebView v,android.webkit.WebResourceRequest request){
      android.webkit.WebResourceResponse blocked=original.shouldInterceptRequest(v,request);if(blocked!=null)return blocked;
      String u=request.getUrl().toString();
      if(page.equals(u)||frame.equals(u))return new android.webkit.WebResourceResponse("text/html","UTF-8",new java.io.ByteArrayInputStream((page.equals(u)?outer:inner).getBytes(java.nio.charset.StandardCharsets.UTF_8)));
      if(!movieUrl.equals(u))return new android.webkit.WebResourceResponse("text/plain","UTF-8",404,"Not Found",java.util.Collections.emptyMap(),new java.io.ByteArrayInputStream(new byte[0]));
      String range=request.getRequestHeaders().get("Range");if(range==null)range=request.getRequestHeaders().get("range");int start=0,end=movie.length-1;
      boolean partial=range!=null&&range.matches("bytes=[0-9]+-[0-9]*");
      if(partial){String[] parts=range.substring(6).split("-",-1);try{start=Integer.parseInt(parts[0]);if(!parts[1].isEmpty())end=Math.min(end,Integer.parseInt(parts[1]));}catch(NumberFormatException e){start=movie.length;}}
      java.util.Map<String,String> headers=new java.util.HashMap<>();headers.put("Accept-Ranges","bytes");
      if(start<0||start>end||start>=movie.length)return new android.webkit.WebResourceResponse("text/plain","UTF-8",416,"Range Not Satisfiable",headers,new java.io.ByteArrayInputStream(new byte[0]));
      if(partial)headers.put("Content-Range","bytes "+start+"-"+end+"/"+movie.length);headers.put("Content-Length",String.valueOf(end-start+1));
      return new android.webkit.WebResourceResponse("video/mp4",null,partial?206:200,partial?"Partial Content":"OK",headers,new java.io.ByteArrayInputStream(movie,start,end-start+1));
     }
    });w.loadUrl(page);
   });
   AtomicBoolean seen=new AtomicBoolean(false),decoded=new AtomicBoolean(false),audited=new AtomicBoolean(false);
   boolean frameSupported=androidx.webkit.WebViewFeature.isFeatureSupported(androidx.webkit.WebViewFeature.WEB_MESSAGE_LISTENER)&&androidx.webkit.WebViewFeature.isFeatureSupported(androidx.webkit.WebViewFeature.DOCUMENT_START_SCRIPT);
   if(requireAuditor)assertTrue("Extensionless playback fixture requires document-start WebView auditing",frameSupported);
   long deadline=SystemClock.elapsedRealtime()+35000;
   while(SystemClock.elapsedRealtime()<deadline&&!(seen.get()&&decoded.get()&&(!frameSupported||audited.get()))){
    scenario.onActivity(a->{WebView w=a.findViewById(android.R.id.content).findViewWithTag("browser_web");
     w.evaluateJavascript("window.progress>0.6",raw->{if("true".equals(raw))decoded.set(true);});
     try{java.lang.reflect.Field field=BrowserActivity.class.getDeclaredField("candidates");field.setAccessible(true);for(Object item:(java.util.List<?>)field.get(a)){org.json.JSONObject row=(org.json.JSONObject)item;if(movieUrl.equals(row.optString("url"))&&("network-observed".equals(row.optString("origin"))||"frame-observed".equals(row.optString("origin"))))seen.set(true);}java.lang.reflect.Field auditField=BrowserActivity.class.getDeclaredField("frameAudit");auditField.setAccessible(true);FrameMediaAudit audit=(FrameMediaAudit)auditField.get(a);audited.set(audit!=null&&audit.playing(SystemClock.elapsedRealtime())>0);}catch(Exception e){throw new AssertionError(e);}
    });SystemClock.sleep(300);
   }
   assertTrue("Cross-origin controlled video must actually decode",decoded.get());assertTrue("Production request observation must expose the cross-origin public media candidate",seen.get());if(frameSupported)assertTrue("Document-start auditor must observe actual frame playback",audited.get());
   // Unknown advertising host is deliberately absent from Shield domain lists.
   scenario.onActivity(a->{WebView w=a.findViewById(android.R.id.content).findViewWithTag("browser_web");w.evaluateJavascript("location.assign(\'https://unwanted.example.test/offer\')",null);});
   AtomicBoolean guarded=new AtomicBoolean(false);long guardDeadline=SystemClock.elapsedRealtime()+5000;
   while(SystemClock.elapsedRealtime()<guardDeadline&&!guarded.get()){scenario.onActivity(a->{try{WebView w=a.findViewById(android.R.id.content).findViewWithTag("browser_web");java.lang.reflect.Field field=BrowserActivity.class.getDeclaredField("navigationGuard");field.setAccessible(true);PlaybackNavigationGuard g=(PlaybackNavigationGuard)field.get(a);guarded.set(page.equals(w.getUrl())&&g.redirects()>0);}catch(Exception e){throw new AssertionError(e);}});SystemClock.sleep(150);}
   assertTrue("Unsolicited cross-host redirect must not replace the playing page",guarded.get());
  }
 }

 @Test public void frameEvidenceCannotCreateUncorroboratedOrProtectedCastCandidates() throws Exception {
  FrameMediaAudit audit=new FrameMediaAudit();String id="123456789012345678901234",url="https://fixture.example.test/movie.mp4";
  org.json.JSONArray urls=new org.json.JSONArray().put(new org.json.JSONObject().put("url",url).put("kind","video")).put(new org.json.JSONObject().put("url",url+"?session=demo").put("kind","video"));
  org.json.JSONObject report=new org.json.JSONObject().put("id",id).put("media",1).put("playing",1).put("restricted",0).put("blob",0).put("urls",urls);
  audit.receive("https://fixture.example.test",report.toString(),100);
  assertEquals(1,audit.playing(101));assertTrue(audit.candidates(101,java.util.Collections.emptyList()).isEmpty());
  java.util.List<org.json.JSONObject> rows=audit.candidates(101,java.util.Arrays.asList(url,url+"?session=demo"));assertEquals(1,rows.size());assertEquals(url,rows.get(0).getString("url"));assertFalse(rows.get(0).optBoolean("selected"));
  report.put("restricted",1);audit.receive("https://fixture.example.test",report.toString(),102);assertTrue(audit.candidates(103,java.util.Collections.singletonList(url)).isEmpty());
  assertEquals(0,audit.count(8103));
 }


 @Test public void nativeMedia3DecoderRendersControlledFixture() throws Exception { nativeDecode("browser-qa.mp4"); }
 @Test public void nativeMedia3DecoderRendersTransportStream() throws Exception { nativeDecode("browser-qa.ts"); }
 @Test public void nativeMedia3DecoderHandlesPacedUnknownLengthTs() throws Exception { nativeDecode("browser-qa.ts",true); }
 @Test public void nativeMedia3DecoderRendersHls() throws Exception { nativeDecode("qa-hls/stream.m3u8"); }
 @Test public void nativeMedia3DecoderRendersDash() throws Exception { nativeDecode("qa-dash/stream.mpd"); }
 private static void copyAsset(android.content.res.AssetManager assets,String name,java.io.File target)throws Exception{
  String[] children=assets.list(name);
  if(children!=null&&children.length>0){if(!target.isDirectory()&&!target.mkdirs())throw new java.io.IOException("fixture directory");for(String child:children)copyAsset(assets,name+"/"+child,new java.io.File(target,child));return;}
  try(java.io.InputStream in=assets.open(name);java.io.OutputStream out=new java.io.FileOutputStream(target)){byte[] buf=new byte[8192];for(int n;(n=in.read(buf))!=-1;)out.write(buf,0,n);}
 }
 private static void deleteFixture(java.io.File file){java.io.File[] children=file.listFiles();if(children!=null)for(java.io.File child:children)deleteFixture(child);file.delete();}
 @androidx.annotation.OptIn(markerClass=androidx.media3.common.util.UnstableApi.class)
 private void nativeDecode(String asset) throws Exception {nativeDecode(asset,false);}
 @androidx.annotation.OptIn(markerClass=androidx.media3.common.util.UnstableApi.class)
 private void nativeDecode(String asset,boolean paced) throws Exception {
  androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().waitForIdleSync();
  java.io.File root=java.io.File.createTempFile("zap-browser-qa-", ".fixture", androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().getTargetContext().getCacheDir());
  assertTrue(root.delete());assertTrue(root.mkdir());
  try {
   android.content.res.AssetManager assets=androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().getContext().getAssets();
   String top=asset.split("/",2)[0];copyAsset(assets,top,new java.io.File(root,top));java.io.File file=new java.io.File(root,asset);
   AtomicBoolean frame=new AtomicBoolean(false),advanced=new AtomicBoolean(false);
   java.util.concurrent.atomic.AtomicReference<androidx.media3.exoplayer.ExoPlayer> decoder=new java.util.concurrent.atomic.AtomicReference<>();
   java.util.concurrent.atomic.AtomicReference<String> error=new java.util.concurrent.atomic.AtomicReference<>("");
   try(ActivityScenario<BrowserActivity> scenario=ActivityScenario.launch(BrowserActivity.class)){
    try{
     scenario.onActivity(a->{androidx.media3.ui.PlayerView view=new androidx.media3.ui.PlayerView(a);a.addContentView(view,new android.view.ViewGroup.LayoutParams(-1,-1));
      androidx.media3.exoplayer.ExoPlayer player=new androidx.media3.exoplayer.ExoPlayer.Builder(a).build();decoder.set(player);view.setPlayer(player);
      player.addListener(new androidx.media3.common.Player.Listener(){@Override public void onRenderedFirstFrame(){frame.set(true);}@Override public void onPlayerError(androidx.media3.common.PlaybackException e){error.set(e.getErrorCodeName());}});
      androidx.media3.common.MediaItem item=androidx.media3.common.MediaItem.fromUri(android.net.Uri.fromFile(file));
      if(paced)player.setMediaSource(new androidx.media3.exoplayer.source.ProgressiveMediaSource.Factory(()->new PacedFixtureSource(file)).createMediaSource(item));else player.setMediaItem(item);
      player.prepare();player.play();
     });
     long deadline=SystemClock.elapsedRealtime()+(paced?45000:30000);
     while(!(frame.get()&&advanced.get())&&error.get().isEmpty()&&SystemClock.elapsedRealtime()<deadline){
      scenario.onActivity(a->{androidx.media3.exoplayer.ExoPlayer p=decoder.get();if(p!=null&&p.getCurrentPosition()>(paced?3000:1000)&&p.isPlaying())advanced.set(true);});SystemClock.sleep(200);
     }
     assertTrue("Native decoder must render video for "+asset+": "+error.get(),frame.get());
     assertTrue("Playback must advance beyond one second for "+asset+": "+error.get(),advanced.get());
    }finally{scenario.onActivity(a->{androidx.media3.exoplayer.ExoPlayer player=decoder.getAndSet(null);if(player!=null)player.release();});}
   }
  }finally{deleteFixture(root);}
 }

 /** Test-only transport simulator: finite controlled TS, unknown size, bounded read chunks. */
 @androidx.annotation.OptIn(markerClass=androidx.media3.common.util.UnstableApi.class)
 private static final class PacedFixtureSource extends androidx.media3.datasource.BaseDataSource {
  private final java.io.File file;private java.io.RandomAccessFile stream;private android.net.Uri uri;private boolean opened;private long remaining;
  PacedFixtureSource(java.io.File file){super(false);this.file=file;}
  @Override public long open(androidx.media3.datasource.DataSpec spec)throws java.io.IOException{
   transferInitializing(spec);uri=spec.uri;stream=new java.io.RandomAccessFile(file,"r");
   if(spec.position>stream.length())throw new java.io.EOFException("Fixture range");stream.seek(spec.position);
   remaining=spec.length;opened=true;transferStarted(spec);return spec.length;
  }
  @Override public int read(byte[] data,int offset,int length)throws java.io.IOException{
   if(length==0)return 0;if(remaining==0)return androidx.media3.common.C.RESULT_END_OF_INPUT;
   int max=Math.min(length,188*16);if(remaining>0)max=(int)Math.min(max,remaining);
   int n=stream.read(data,offset,max);if(n<0)return androidx.media3.common.C.RESULT_END_OF_INPUT;
   try{Thread.sleep(15);}catch(InterruptedException e){Thread.currentThread().interrupt();throw new java.io.InterruptedIOException("Fixture cancelled");}
   if(remaining>0)remaining-=n;bytesTransferred(n);return n;
  }
  @Override public android.net.Uri getUri(){return uri;}
  @Override public void close()throws java.io.IOException{try{if(stream!=null)stream.close();}finally{stream=null;uri=null;if(opened){opened=false;transferEnded();}}}
 }

 @Test public void rendererRecoveryRecreatesWebViewAndClearsCandidateState() throws Exception {
  org.junit.Assume.assumeTrue(android.os.Build.VERSION.SDK_INT>=26);
  try(ActivityScenario<BrowserActivity> scenario=ActivityScenario.launch(BrowserActivity.class)){
   scenario.onActivity(a->{
    WebView old=a.findViewById(android.R.id.content).findViewWithTag("browser_web");
    assertNotNull(old);
    android.webkit.WebViewClient client=old.getWebViewClient();
    boolean handled=client.onRenderProcessGone(old,new android.webkit.RenderProcessGoneDetail(){
     @Override public boolean didCrash(){return true;}
     @Override public int rendererPriorityAtExit(){return 0;}
    });
    assertTrue(handled);
    WebView replacement=a.findViewById(android.R.id.content).findViewWithTag("browser_web");
    assertNotNull(replacement);assertNotSame(old,replacement);
    Button media=a.findViewById(android.R.id.content).findViewWithTag("media_scan");
    assertEquals(a.getString(R.string.scan),media.getText().toString());
    View quick=a.findViewById(android.R.id.content).findViewWithTag("quick_cast");assertEquals(View.GONE,quick.getVisibility());
   });
  }
 }

 @Test public void lightweightBrowserHandoffDoesNotForwardPrivateQueryOrCredentials(){
  assertEquals("https://publisher.example/watch",BrowserCompatibility.publicPage("https://publisher.example/watch"));
  assertEquals("https://www.youtube.com/watch?v=abcdefghijk",BrowserCompatibility.publicPage("https://www.youtube.com/watch?v=abcdefghijk&session=private"));
  assertNull(BrowserCompatibility.publicPage("https://publisher.example/watch?token=private"));
  assertNull(BrowserCompatibility.publicPage("https://user:secret@publisher.example/watch"));
  assertNull(BrowserCompatibility.publicPage("https://publisher.example/watch#private"));
  assertNull(BrowserCompatibility.publicPage("javascript:alert(1)"));
  try(ActivityScenario<BrowserActivity> scenario=ActivityScenario.launch(BrowserActivity.class)){
   scenario.onActivity(a->{String version=BrowserCompatibility.engineVersion(a);assertNotNull(version);assertFalse("Active WebView provider must be identified",version.isEmpty());});
  }
 }
}
