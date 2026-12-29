/* SPDX-License-Identifier: GPL-3.0-or-later */
package org.zapnoria.geckolab;
import android.app.*;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.view.*;
import android.widget.*;
import androidx.media3.common.*;
import androidx.media3.datasource.DefaultHttpDataSource;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory;
import androidx.media3.ui.PlayerView;

/** Independent media playback; not an embedded web page. No browser credentials. */
@androidx.annotation.OptIn(markerClass=androidx.media3.common.util.UnstableApi.class)
final class NativeMediaPanel {
 private final Activity activity;private final boolean fr,test;private final String url,mime;private final Runnable closed,cast;
 private Thread probeThread;private boolean paused;private Dialog dialog;private ExoPlayer player;private PlayerView view;private TextView status;private Button send;private ImageButton headerCast;
 private final Handler ui=new Handler(Looper.getMainLooper());private boolean frame,failed,confirmed,released;private long position,at,advanced,lastAdvance;
 NativeMediaPanel(Activity activity,boolean fr,String url,boolean test,String mime,Runnable closed,Runnable cast){this.activity=activity;this.fr=fr;this.url=url;this.mime=mime;this.test=test;this.closed=closed;this.cast=cast;}
 private int dp(int v){return Math.round(v*activity.getResources().getDisplayMetrics().density);}
 private String tr(String a,String b){return fr?a:b;}
 private Button control(String label,Runnable action){Button b=new Button(activity);b.setAllCaps(false);b.setText(label);b.setTextColor(Color.WHITE);b.setMinHeight(dp(48));GradientDrawable bg=new GradientDrawable();bg.setColor(0xff20352a);bg.setCornerRadius(dp(16));b.setBackground(bg);b.setOnClickListener(v->action.run());return b;}
 void show(){
  dialog=new Dialog(activity,android.R.style.Theme_Material_NoActionBar);LinearLayout root=new LinearLayout(activity);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(0xff0b100d);root.setPadding(dp(12),dp(8),dp(12),dp(12));
  LinearLayout header=new LinearLayout(activity);header.setGravity(Gravity.CENTER_VERTICAL);
  ImageView brand=new ImageView(activity);brand.setImageResource(R.drawable.zacte_icon);header.addView(brand,new LinearLayout.LayoutParams(dp(40),dp(40)));
  TextView name=new TextView(activity);name.setText("Zacte Player");name.setTextSize(20);name.setTextColor(Color.WHITE);name.setPadding(dp(12),0,0,0);header.addView(name,new LinearLayout.LayoutParams(0,-2,1));
  headerCast=new ImageButton(activity);headerCast.setImageDrawable(new ChromeIcon("cast",0xffe2f0e6,dp(24)));headerCast.setContentDescription(tr("Diffuser ce média sur TV ou PC","Cast this media to TV or PC"));headerCast.setBackgroundColor(Color.TRANSPARENT);headerCast.setEnabled(false);headerCast.setAlpha(.45f);headerCast.setOnClickListener(v->sendMedia());header.addView(headerCast,new LinearLayout.LayoutParams(dp(48),dp(48)));
  ImageButton close=new ImageButton(activity);close.setImageDrawable(new ChromeIcon("close",0xffe2f0e6,dp(24)));close.setContentDescription(tr("Fermer le lecteur et revenir à la page","Close player and return to page"));close.setBackgroundColor(Color.TRANSPARENT);close.setOnClickListener(v->close());header.addView(close,new LinearLayout.LayoutParams(dp(48),dp(48)));root.addView(header);
  view=new PlayerView(activity);view.setKeepScreenOn(true);view.setControllerShowTimeoutMs(3500);view.setControllerHideOnTouch(true);view.setShowBuffering(PlayerView.SHOW_BUFFERING_WHEN_PLAYING);root.addView(view,new LinearLayout.LayoutParams(-1,0,1));
  status=new TextView(activity);status.setTextColor(0xffb4c8ba);status.setTextSize(13);status.setPadding(dp(4),dp(12),dp(4),dp(12));status.setText(tr("Chargement du média…","Loading media…"));root.addView(status);
  send=control(tr("Diffuser sur TV / PC","Cast to TV / PC"),this::sendMedia);setCastEnabled(false);root.addView(send,new LinearLayout.LayoutParams(-1,dp(48)));
  dialog.setContentView(root);dialog.setOnDismissListener(v->release());dialog.show();Window win=dialog.getWindow();
  if(win!=null){win.setLayout(-1,-1);win.clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);win.setStatusBarColor(0xff0b100d);win.setNavigationBarColor(0xff0b100d);if(Build.VERSION.SDK_INT>=30){win.setDecorFitsSystemWindows(true);WindowInsetsController bars=win.getInsetsController();if(bars!=null)bars.setSystemBarsAppearance(0,WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS|WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS);}}
  if(mime!=null){startPlayer(mime);return;}
  status.setText(tr("Identification du flux…","Identifying stream…"));
  probeThread=new Thread(()->{
   try{String detected=StreamProbe.detect(url,test);ui.post(()->{if(!released){try{startPlayer(detected);}catch(RuntimeException e){fail("Player");}}});}
   catch(java.io.IOException e){ui.post(()->{if(!released)fail(tr("Source inaccessible ou non multimédia","Unavailable or non-media source"));});}
  },"zacte-media-probe");probeThread.start();
 }
 private void setCastEnabled(boolean enabled){if(send!=null)send.setEnabled(enabled);if(headerCast!=null){headerCast.setEnabled(enabled);headerCast.setAlpha(enabled?1f:.45f);}}
 private void sendMedia(){if(confirmed()&&!test&&BrowserCast.validTransfer(url)){cast.run();}}
 private void fail(String message){failed=true;confirmed=false;setCastEnabled(false);status.setText(tr("Lecture impossible · ","Playback failed · ")+message);}
 private void startPlayer(String detected){
  status.setText(tr("Chargement du média…","Loading media…"));
  DefaultHttpDataSource.Factory http=new DefaultHttpDataSource.Factory().setAllowCrossProtocolRedirects(false).setConnectTimeoutMs(8000).setReadTimeoutMs(8000);
  player=new ExoPlayer.Builder(activity).setMediaSourceFactory(new DefaultMediaSourceFactory(http)).build();view.setPlayer(player);
  player.addListener(new Player.Listener(){
   @Override public void onRenderedFirstFrame(){frame=true;}
   @Override public void onPlayerError(PlaybackException e){failed=true;confirmed=false;setCastEnabled(false);status.setText(tr("Ce média ne peut pas être lu. Vérifiez la connexion ou choisissez un autre média.","This media cannot be played. Check the connection or choose another media."));}
   @Override public void onPositionDiscontinuity(Player.PositionInfo old,Player.PositionInfo next,int reason){resetProof();}
   @Override public void onIsPlayingChanged(boolean playing){resetProof();}
  });
  if(test)player.setVolume(0f);
  MediaItem.Builder item=new MediaItem.Builder().setUri(url);if(detected!=null)item.setMimeType(detected);MediaItem media=item.build();
  if(StreamProbe.adaptive(detected))player.setMediaItem(media);
  else player.setMediaSource(new androidx.media3.exoplayer.source.ProgressiveMediaSource.Factory(http).createMediaSource(media));
  player.prepare();if(!paused)player.play();ui.postDelayed(sample,250);
 }
 private void resetProof(){advanced=0;at=0;lastAdvance=0;confirmed=false;if(send!=null)setCastEnabled(false);}
 private final Runnable sample=new Runnable(){public void run(){
  if(released||player==null)return;
  long now=SystemClock.elapsedRealtime(),pos=player.getCurrentPosition(),delta=pos-position,elapsed=now-at;
  if(!failed&&player.isPlaying()&&at>0&&elapsed>0&&elapsed<1500&&delta>=0&&delta<=elapsed*2+150){
   if(lastAdvance>0&&now-lastAdvance>750)advanced=0;
   if(delta>0)lastAdvance=now;
   if(lastAdvance>0&&now-lastAdvance<=750)advanced+=delta;else{advanced=0;confirmed=false;setCastEnabled(false);}
  }else{advanced=0;confirmed=false;setCastEnabled(false);}
  position=pos;at=now;
  boolean hasVideo=player.getCurrentTracks().isTypeSelected(C.TRACK_TYPE_VIDEO),hasAudio=player.getCurrentTracks().isTypeSelected(C.TRACK_TYPE_AUDIO);
  if(!failed&&advanced>=750&&(hasVideo?frame:hasAudio)){confirmed=true;status.setText(tr("Lecture confirmée · ","Playback confirmed · ")+(hasVideo?tr("Vidéo","Video"):"Audio"));setCastEnabled(!test&&BrowserCast.validTransfer(url));}
  ui.postDelayed(this,250);
 }};
 boolean confirmed(){return confirmed&&!failed&&player!=null&&player.isPlaying();}
 boolean failed(){return failed;}
 boolean audioSelected(){return player!=null&&player.getCurrentTracks().isTypeSelected(C.TRACK_TYPE_AUDIO);}
 boolean videoRendered(){return frame&&player!=null&&player.getCurrentTracks().isTypeSelected(C.TRACK_TYPE_VIDEO);}
 void pause(){paused=true;if(player!=null)player.pause();}
 void close(){if(dialog!=null&&dialog.isShowing())dialog.dismiss();else release();}
 private void release(){if(released)return;released=true;if(probeThread!=null)probeThread.interrupt();ui.removeCallbacksAndMessages(null);if(player!=null){view.setPlayer(null);player.release();player=null;}closed.run();}
}
