/* SPDX-License-Identifier: Apache-2.0 */
package org.zapnoria.geckolab;

import android.app.Activity;
import android.os.Bundle;
import android.widget.*;
import org.json.JSONObject;
import org.mozilla.geckoview.*;

public final class LabActivity extends Activity {
 private static GeckoRuntime runtime;
 private GeckoSession session;
 private GeckoView view;
 private FixtureServer fixture;
 private TextView status;
 private boolean closed;boolean desktopProfile;int jsAgentSamples,jsAgentMismatch;
 int mediaResponses,rangeResponses,redirects,httpErrors,failures;
 boolean decoded,progress,correlated,ready,failed;long started,decodeMs=-1;
 int contentReady,playerUpdates,nativePlay,nativePause,autoplayAllowed,permissionDenied;private String playerState="none";

 @Override public void onCreate(Bundle state){
  super.onCreate(state);
  LinearLayout root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);
  status=new TextView(this);status.setText("GeckoView 162 | starting controlled test");status.setTextSize(16);status.setPadding(16,16,16,16);root.addView(status);
  view=new GeckoView(this);root.addView(view,new LinearLayout.LayoutParams(-1,0,1));setContentView(root);
  try{
   fixture=new FixtureServer(this,getIntent().getStringExtra("fixture"));
   if(runtime==null)runtime=GeckoRuntime.create(getApplicationContext());
   desktopProfile="desktop".equals(getIntent().getStringExtra("profile"));
   GeckoSessionSettings settings=new GeckoSessionSettings.Builder()
    .userAgentMode(desktopProfile?GeckoSessionSettings.USER_AGENT_MODE_DESKTOP:GeckoSessionSettings.USER_AGENT_MODE_MOBILE)
    .viewportMode(desktopProfile?GeckoSessionSettings.VIEWPORT_MODE_DESKTOP:GeckoSessionSettings.VIEWPORT_MODE_MOBILE).build();
   session=new GeckoSession(settings);session.setContentDelegate(new GeckoSession.ContentDelegate(){});
   session.setPermissionDelegate(new GeckoSession.PermissionDelegate(){
    @Override public GeckoResult<Integer> onContentPermissionRequest(GeckoSession s,ContentPermission perm){
     boolean allow=!closed&&fixture!=null&&fixture.ownsOrigin(perm.uri)&&perm.permission==PERMISSION_AUTOPLAY_INAUDIBLE;
     if(allow)autoplayAllowed++;else permissionDenied++;
     android.util.Log.i("GeckoLabTest","contentPermission type="+perm.permission+" allow="+allow);
     return GeckoResult.fromValue(allow?ContentPermission.VALUE_ALLOW:ContentPermission.VALUE_DENY);
    }
   });
   session.setMediaSessionDelegate(new MediaSession.Delegate(){
    @Override public void onPlay(GeckoSession s,MediaSession media){if(!closed){nativePlay++;refresh();}}
    @Override public void onPause(GeckoSession s,MediaSession media){if(!closed){nativePause++;refresh();}}
   });
   session.open(runtime);view.setSession(session);
   runtime.getWebExtensionController().ensureBuiltIn("resource://android/assets/audit/","gecko-lab@zapnoria.org").accept(extension->{
    if(closed)return;
    extension.setMessageDelegate(new WebExtension.MessageDelegate(){
     @Override public GeckoResult<Object> onMessage(String nativeApp,Object message,WebExtension.MessageSender sender){
      if(!closed&&"zapnoria_lab".equals(nativeApp)&&sender.session==null&&message instanceof JSONObject){
       JSONObject value=(JSONObject)message;runOnUiThread(()->{if(!closed)record(value);});
      }return null;
     }
    },"zapnoria_lab");
    ready=true;started=android.os.SystemClock.elapsedRealtime();session.loadUri(fixture.url());refresh();
   },error->{if(!closed){failed=true;status.setText("Extension initialization failed: "+error.getClass().getSimpleName());}});
  }catch(Exception e){failed=true;status.setText("Initialization failed: "+e.getClass().getSimpleName());}
 }
 private void record(JSONObject msg){
  switch(msg.optString("kind")){
   case "response":if(msg.optBoolean("media"))mediaResponses++;if(msg.optBoolean("range"))rangeResponses++;if(msg.optBoolean("error"))httpErrors++;break;
   case "redirect":redirects++;break;
   case "failure":failures++;break;
   case "content-ready":contentReady++;jsAgentSamples++;if(fixture==null||!fixture.matchesAgent(msg.optString("agent")))jsAgentMismatch++;break;
   case "player-state":playerUpdates++;playerState="ready="+msg.optInt("ready")+" network="+msg.optInt("network")+" paused="+msg.optBoolean("paused")+" muted="+msg.optBoolean("muted")+" width="+msg.optInt("width")+" error="+msg.optInt("error")+" position10="+msg.optInt("position")+" restricted="+msg.optBoolean("restricted");break;
   case "playback":decoded|=msg.optBoolean("decoded");progress|=msg.optBoolean("progress");correlated|=msg.optBoolean("correlated");if(decoded&&progress&&decodeMs<0)decodeMs=android.os.SystemClock.elapsedRealtime()-started;break;
  }refresh();
 }
 boolean agentCoherent(){return fixture!=null&&fixture.stableAgent()&&jsAgentSamples>=2&&jsAgentMismatch==0;}
 boolean serverConfirmed(){return fixture!=null&&fixture.mediaCount()>0&&fixture.redirectCount()>0&&fixture.errorCount()>0;}
 String result(){return "format="+(fixture==null?"unknown":fixture.format())+" engine=GeckoView profile="+(desktopProfile?"desktop":"mobile")+" coherentAgent="+agentCoherent()+" httpAgentSamples="+(fixture==null?0:fixture.agentSamples())+" jsAgentSamples="+jsAgentSamples+" jsAgentMismatch="+jsAgentMismatch+" ready="+ready+" decoded="+decoded+" progressing="+progress+" correlated="+correlated+" decodeMs="+decodeMs+" media="+mediaResponses+" redirect="+redirects+" httpErrors="+httpErrors+" range="+rangeResponses+" failed="+failed+" contentReady="+contentReady+" playerUpdates="+playerUpdates+" nativePlay="+nativePlay+" nativePause="+nativePause+" autoplayAllowed="+autoplayAllowed+" permissionDenied="+permissionDenied+" playerState=["+playerState+"] serverMedia="+(fixture==null?0:fixture.mediaCount())+" serverRedirects="+(fixture==null?0:fixture.redirectCount())+" serverErrors="+(fixture==null?0:fixture.errorCount());}
 private void refresh(){status.setText("GeckoView 162 | local fixture\nMedia responses: "+mediaResponses+" | range: "+rangeResponses+"\nRedirects: "+redirects+" | HTTP errors: "+httpErrors+" | failures: "+failures+"\nDecoded: "+decoded+" | progressing: "+progress+" | same-frame evidence: "+correlated+"\nContent scripts: "+contentReady+" | native play: "+nativePlay+"\n"+playerState);}
 @Override protected void onDestroy(){closed=true;if(session!=null){view.releaseSession();session.close();session=null;}if(fixture!=null)fixture.close();super.onDestroy();}
}
