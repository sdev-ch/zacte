/* SPDX-License-Identifier: Apache-2.0 */
package org.zapnoria.geckolab;
import android.app.Activity;
import android.os.*;
import android.webkit.*;
import java.net.URI;
import java.util.concurrent.atomic.AtomicInteger;

/** Identical local fixture, independent comparison. Never presented as production Browser. */
public final class WebViewLabActivity extends Activity {
 private FixtureServer fixture;private WebView view;private final Handler handler=new Handler(Looper.getMainLooper());
 private boolean closed;boolean decoded,failed;long started,decodeMs=-1;
 final AtomicInteger requests=new AtomicInteger(),httpErrors=new AtomicInteger();
 private boolean local(String url){try{URI u=new URI(url);return "http".equals(u.getScheme())&&"127.0.0.1".equals(u.getHost());}catch(Exception e){return false;}}
 private final Runnable poll=new Runnable(){public void run(){if(closed||view==null||decoded||failed)return;view.evaluateJavascript("window.labDecoded === true",value->{if(!closed&&"true".equals(value)){decoded=true;decodeMs=SystemClock.elapsedRealtime()-started;}});handler.postDelayed(this,250);}};
 @Override public void onCreate(Bundle saved){
  super.onCreate(saved);
  try{
   fixture=new FixtureServer(this,getIntent().getStringExtra("fixture"));view=new WebView(this);setContentView(view);
   WebSettings settings=view.getSettings();settings.setJavaScriptEnabled(true);settings.setMediaPlaybackRequiresUserGesture(false);settings.setAllowFileAccess(false);settings.setAllowContentAccess(false);
   view.setWebViewClient(new WebViewClient(){
    @Override public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){return !local(r.getUrl().toString());}
    @Override public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest r){if(!local(r.getUrl().toString()))return new WebResourceResponse("text/plain","UTF-8",new java.io.ByteArrayInputStream(new byte[0]));requests.incrementAndGet();return null;}
    @Override public void onReceivedHttpError(WebView v,WebResourceRequest r,WebResourceResponse response){httpErrors.incrementAndGet();}
   });
   started=SystemClock.elapsedRealtime();view.loadUrl(fixture.url());handler.post(poll);
  }catch(Exception e){failed=true;}
 }
 String result(){return "format="+(fixture==null?"unknown":fixture.format())+" engine=WebView decoded="+decoded+" decodeMs="+decodeMs+" requests="+requests.get()+" httpErrors="+httpErrors.get()+" serverMedia="+(fixture==null?0:fixture.mediaCount())+" serverRedirects="+(fixture==null?0:fixture.redirectCount())+" serverErrors="+(fixture==null?0:fixture.errorCount());}
 boolean serverConfirmed(){return fixture!=null&&fixture.mediaCount()>0&&fixture.redirectCount()>0&&fixture.errorCount()>0;}
 @Override protected void onDestroy(){closed=true;handler.removeCallbacksAndMessages(null);if(view!=null){view.stopLoading();view.destroy();view=null;}if(fixture!=null)fixture.close();super.onDestroy();}
}
