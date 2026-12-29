/* SPDX-License-Identifier: Apache-2.0 */
package org.zapnoria.browser;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.*;
import androidx.media3.common.*;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.datasource.DefaultHttpDataSource;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory;
import androidx.media3.ui.PlayerView;

/** Explicit independent HTTPS media preview. No WebView credentials or protected session replay. */
@UnstableApi
public final class DirectPreviewActivity extends Activity {
 private static final String EXTRA="org.zapnoria.browser.PREVIEW";
 private final Handler main=new Handler(Looper.getMainLooper());
 private ExoPlayer player;private PlayerView surface;private TextView status;
 private String url;private boolean frame,failed;private long resumePosition;private boolean resumePlay=true;
 private final Runnable timeout=()->{if(player!=null&&!frame&&!failed&&!audioPlaying())status.setText(R.string.preview_unconfirmed);};
 static void open(Activity owner,String url){
  if(!MediaPolicy.permanent(url)||!MediaPolicy.media(url))return;
  Intent i=new Intent(owner,DirectPreviewActivity.class).putExtra(EXTRA,url);owner.startActivity(i);
 }
 private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 @Override protected void onCreate(Bundle state){
  super.onCreate(state);url=getIntent().getStringExtra(EXTRA);getIntent().removeExtra(EXTRA);
  if(!MediaPolicy.permanent(url)||!MediaPolicy.media(url)){finish();return;}
  getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);panel.setBackgroundColor(0xff0b1725);panel.setPadding(dp(12),dp(12),dp(12),dp(12));
  TextView title=new TextView(this);title.setText(R.string.preview_title);title.setTextColor(0xff72f5d9);title.setTextSize(20);panel.addView(title);
  status=new TextView(this);status.setTextColor(Color.WHITE);status.setTextSize(14);status.setPadding(0,dp(10),0,dp(10));panel.addView(status);
  surface=new PlayerView(this);surface.setUseController(true);panel.addView(surface,new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,0,1));
  Button close=new Button(this);close.setAllCaps(false);close.setText(R.string.preview_close);close.setMinHeight(dp(48));close.setOnClickListener(v->finish());panel.addView(close,new LinearLayout.LayoutParams(-1,dp(52)));
  setContentView(panel);
 }
 private boolean audioPlaying(){return player!=null&&player.isPlaying()&&player.getCurrentTracks().isTypeSelected(C.TRACK_TYPE_AUDIO)&&!player.getCurrentTracks().isTypeSelected(C.TRACK_TYPE_VIDEO);}
 @Override protected void onStart(){super.onStart();if(url==null||surface==null||player!=null)return;
  frame=false;failed=false;status.setText(R.string.preview_loading);
  try{
   DefaultHttpDataSource.Factory http=new DefaultHttpDataSource.Factory().setAllowCrossProtocolRedirects(false).setConnectTimeoutMs(8000).setReadTimeoutMs(12000);
   player=new ExoPlayer.Builder(this).setMediaSourceFactory(new DefaultMediaSourceFactory(http)).build();surface.setPlayer(player);
   player.addListener(new Player.Listener(){
    @Override public void onRenderedFirstFrame(){if(player!=null&&!failed){frame=true;status.setText(R.string.preview_frame);main.removeCallbacks(timeout);}}
    @Override public void onIsPlayingChanged(boolean playing){if(player!=null&&!failed&&!frame&&audioPlaying()){status.setText(R.string.preview_audio);main.removeCallbacks(timeout);}}
    @Override public void onPlayerError(PlaybackException error){failed=true;main.removeCallbacks(timeout);status.setText(getString(R.string.preview_error,error.getErrorCodeName()));}
   });
   player.setMediaItem(MediaItem.fromUri(url));if(resumePosition>0)player.seekTo(resumePosition);player.prepare();player.setPlayWhenReady(resumePlay);main.postDelayed(timeout,30000);
  }catch(Exception e){failed=true;status.setText(R.string.preview_unconfirmed);release();}
 }
 private void release(){main.removeCallbacks(timeout);if(player!=null){surface.setPlayer(null);player.release();player=null;}}
 @Override protected void onStop(){if(player!=null&&!failed){resumePosition=player.isCurrentMediaItemLive()?0:Math.max(0,player.getCurrentPosition());resumePlay=player.getPlayWhenReady();}release();super.onStop();}
 @Override protected void onDestroy(){release();url=null;super.onDestroy();}
}
