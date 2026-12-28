/* SPDX-License-Identifier: Apache-2.0 */
package org.zapnoria.geckolab;
import android.app.Activity;
import android.os.Bundle;
import android.os.SystemClock;
import androidx.media3.common.*;
import androidx.media3.datasource.DefaultHttpDataSource;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory;
import androidx.media3.ui.PlayerView;
import java.net.HttpURLConnection;
import java.net.URL;

/** Test-only native playback of local fixtures, after explicit MIME classification. */
@androidx.annotation.OptIn(markerClass=androidx.media3.common.util.UnstableApi.class)
public final class NativeStreamLabActivity extends Activity {
 private FixtureServer fixture;private ExoPlayer player;private PlayerView view;
 private volatile boolean closed;
 boolean firstFrame,failed,prepared;String mode,mime="",error="",signature="";int probeManifests,probePayloads;long started,firstFrameMs=-1;
 @Override public void onCreate(Bundle state){
  super.onCreate(state);
  mode=getIntent().getStringExtra("mode");
  if(mode==null||!mode.matches("hls|dash|ts|audio|decoy")){failed=true;error="invalid fixture";return;}
  view=new PlayerView(this);setContentView(view);
  try{
   fixture=new FixtureServer(this);
   String url=fixture.streamUrl(mode);
   // Read actual response MIME from our controlled test server, not a guessed suffix.
   new Thread(()->{
    HttpURLConnection c=null;
    try{
     c=(HttpURLConnection)new URL(url).openConnection();c.setConnectTimeout(5000);c.setReadTimeout(5000);c.setInstanceFollowRedirects(false);
     if(c.getResponseCode()!=200)throw new Exception("fixture HTTP error");
     String detected=StreamFormat.fromMime(c.getContentType());
     if(detected==null)throw new Exception("unrecognized fixture MIME");
     byte[] prefix=new byte[4096];int length=0;
     try(java.io.InputStream in=c.getInputStream()){while(length<prefix.length){int n=in.read(prefix,length,prefix.length-length);if(n<0)break;if(n==0)break;length+=n;}}
     String actual=PayloadEvidence.detect(java.util.Arrays.copyOf(prefix,length));
     int manifestsAtProbe=fixture.manifests.get(),payloadsAtProbe=fixture.payloads.get();
     runOnUiThread(()->{if(closed)return;signature=actual==null?"unknown":actual;
      if(!detected.equals(actual)){failed=true;error="MIME_SIGNATURE_MISMATCH";return;}
      probeManifests=manifestsAtProbe;probePayloads=payloadsAtProbe;start(url,detected);
     });
    }catch(Exception e){runOnUiThread(()->{if(!closed){failed=true;error=e.getClass().getSimpleName();}});}
    finally{if(c!=null)c.disconnect();}
   },"fixture-mime").start();
  }catch(Exception e){failed=true;error=e.getClass().getSimpleName();}
 }
 private void start(String url,String detected){
  try{
   mime=detected;started=SystemClock.elapsedRealtime();
   DefaultHttpDataSource.Factory http=new DefaultHttpDataSource.Factory().setAllowCrossProtocolRedirects(false).setConnectTimeoutMs(5000).setReadTimeoutMs(5000);
   player=new ExoPlayer.Builder(this).setMediaSourceFactory(new DefaultMediaSourceFactory(http)).build();
   view.setPlayer(player);
   player.addListener(new Player.Listener(){
    @Override public void onRenderedFirstFrame(){firstFrame=true;if(firstFrameMs<0)firstFrameMs=SystemClock.elapsedRealtime()-started;}
    @Override public void onPlayerError(PlaybackException e){failed=true;error=e.getErrorCodeName();}
    @Override public void onPlaybackStateChanged(int state){if(state==Player.STATE_READY)prepared=true;}
   });
   player.setVolume(0f);
   player.setMediaItem(new MediaItem.Builder().setUri(url).setMimeType(mime).build());
   player.prepare();player.play();
  }catch(Exception e){failed=true;error=e.getClass().getSimpleName();}
 }
 long position(){return player==null?0:player.getCurrentPosition();}
 boolean audioSelected(){return player!=null&&player.getCurrentTracks().isTypeSelected(C.TRACK_TYPE_AUDIO);}
 boolean passed(){
  return !failed&&prepared&&player!=null&&player.isPlaying()&&position()>3000&&audioSelected()&&("audio".equals(mode)||firstFrame)
   &&fixture.payloads.get()>probePayloads&&(!("hls".equals(mode)||"dash".equals(mode))||fixture.manifests.get()>probeManifests);
 }
 String result(){return "engine=Media3 format="+mode+" mime="+mime+" signature="+signature+" prepared="+prepared+" firstFrame="+firstFrame+" firstFrameMs="+firstFrameMs+" positionMs="+position()+" audioSelected="+audioSelected()+" manifests="+(fixture==null?0:fixture.manifests.get())+" payloads="+(fixture==null?0:fixture.payloads.get())+" error="+error;}
 @Override protected void onDestroy(){closed=true;if(player!=null){view.setPlayer(null);player.release();player=null;}if(fixture!=null)fixture.close();super.onDestroy();}
}
