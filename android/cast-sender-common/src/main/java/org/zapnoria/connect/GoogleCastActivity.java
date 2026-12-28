/* SPDX-License-Identifier: Apache-2.0 */
package org.zapnoria.connect;
import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.mediarouter.app.MediaRouteButton;
import com.google.android.gms.cast.MediaInfo;
import com.google.android.gms.cast.MediaLoadRequestData;
import com.google.android.gms.cast.MediaStatus;
import com.google.android.gms.cast.framework.CastButtonFactory;
import com.google.android.gms.cast.framework.CastContext;
import com.google.android.gms.cast.framework.CastSession;
import com.google.android.gms.cast.framework.media.RemoteMediaClient;
import org.zapnoria.remote.CastLink;
import java.net.URI;
import java.util.Locale;

/** Explicit sender for independent media URLs. Never copies WebView credentials. */
public final class GoogleCastActivity extends AppCompatActivity {
 private static final String EXTRA="org.zapnoria.connect.MEDIA";
 private final Handler main=new Handler(Looper.getMainLooper());
 private CastContext cast;
 private TextView status;
 private Button load,playPause,stop;
 private MediaRouteButton route;
 private String pending,sent;
 private boolean resumed,loading,failed;
 private int request;
 private final Runnable tick=new Runnable(){public void run(){if(!resumed)return;refresh();main.postDelayed(this,1000);}};
 public static void open(Activity context,String url){Intent intent=new Intent(context,GoogleCastActivity.class);if(url!=null&&mime(url)!=null)intent.putExtra(EXTRA,url);context.startActivity(intent);}
 public static String mime(String url){
  if(!CastLink.permanent(url))return null;
  try{String p=new URI(url).getPath().toLowerCase(Locale.ROOT);
   if(p.endsWith(".m3u8"))return "application/x-mpegURL";
   if(p.endsWith(".mpd"))return "application/dash+xml";
   if(p.endsWith(".mp4")||p.endsWith(".m4v"))return "video/mp4";
   if(p.endsWith(".webm"))return "video/webm";
   if(p.endsWith(".mp3"))return "audio/mpeg";
   if(p.endsWith(".m4a"))return "audio/mp4";
   if(p.endsWith(".aac"))return "audio/aac";
   if(p.endsWith(".wav"))return "audio/wav";
   if(p.endsWith(".ogg")||p.endsWith(".oga"))return "audio/ogg";
  }catch(Exception ignored){}return null;
 }
 private String tr(String en,String fr){return "fr".equals(getResources().getConfiguration().locale.getLanguage())?fr:en;}
 private int dp(int value){return Math.round(value*getResources().getDisplayMetrics().density);}
 private Button add(LinearLayout panel,String label,Runnable action){Button button=new Button(this);button.setAllCaps(false);button.setText(label);button.setOnClickListener(v->action.run());panel.addView(button,new LinearLayout.LayoutParams(-1,dp(52)));return button;}
 @Override protected void onCreate(Bundle state){
  super.onCreate(state);pending=getIntent().getStringExtra(EXTRA);getIntent().removeExtra(EXTRA);if(mime(pending)==null)pending=null;
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);panel.setPadding(dp(24),dp(24),dp(24),dp(24));setContentView(panel);
  TextView title=new TextView(this);title.setTextSize(24);title.setText("Zapnoria · Google Cast");panel.addView(title);
  TextView intro=new TextView(this);intro.setText(tr("Choose a Chromecast or compatible TV. Then start the selected media. This uses the standard Google receiver.","Choisissez un Chromecast ou une TV compatible, puis lancez le média sélectionné. Ce mode utilise le récepteur standard Google."));intro.setPadding(0,dp(12),0,dp(12));panel.addView(intro);
  route=new MediaRouteButton(this);route.setContentDescription(tr("Choose screen","Choisir un écran"));panel.addView(route,new LinearLayout.LayoutParams(dp(64),dp(64)));
  status=new TextView(this);status.setPadding(0,dp(12),0,dp(12));panel.addView(status);
  load=add(panel,tr("Play selected media","Diffuser le média sélectionné"),this::load);
  playPause=add(panel,tr("Play / pause","Lecture / pause"),()->{RemoteMediaClient c=client();if(c!=null){if(c.isPlaying())c.pause();else c.play();}});
  stop=add(panel,tr("Stop casting","Arrêter la diffusion"),()->{if(cast!=null)cast.getSessionManager().endCurrentSession(true);});
  add(panel,tr("Back","Retour"),this::finish);
  try{cast=CastContext.getSharedInstance(this);CastButtonFactory.setUpMediaRouteButton(this,route);}catch(Exception|LinkageError e){cast=null;route.setEnabled(false);}
  refresh();
 }
 private RemoteMediaClient client(){if(cast==null)return null;try{CastSession session=cast.getSessionManager().getCurrentCastSession();return session!=null&&session.isConnected()?session.getRemoteMediaClient():null;}catch(Exception e){return null;}}
 private void load(){
  RemoteMediaClient c=client();String url=pending,type=mime(url);if(c==null||type==null||loading)return;
  final int id=++request;loading=true;failed=false;sent=url;pending=null;refresh();
  try{MediaInfo info=new MediaInfo.Builder(url).setContentType(type).setStreamType(MediaInfo.STREAM_TYPE_BUFFERED).build();
   c.load(new MediaLoadRequestData.Builder().setMediaInfo(info).setAutoplay(true).build()).setResultCallback(result->{if(id!=request||isFinishing()||isDestroyed())return;loading=false;if(!result.getStatus().isSuccess()){failed=true;pending=url;}refresh();});
  }catch(Exception e){loading=false;failed=true;pending=url;refresh();}
 }
 private void refresh(){
  if(status==null)return;RemoteMediaClient c=client();load.setEnabled(c!=null&&pending!=null&&!loading);playPause.setEnabled(c!=null);stop.setEnabled(c!=null);
  String text;
  if(cast==null)text=tr("Google Cast unavailable on this device.","Google Cast indisponible sur cet appareil.");
  else if(c==null)text=tr("Select a screen on the local network.","Sélectionnez un écran sur le réseau local.");
  else if(failed)text=tr("Receiver rejected the media. Try Zapnoria local Cast.","Le récepteur a refusé le média. Essayez le Cast local Zapnoria.");
  else if(loading)text=tr("Media request sent; waiting for receiver.","Demande envoyée ; attente du récepteur.");
  else{MediaInfo info=c.getMediaInfo();boolean matching=sent!=null&&info!=null&&sent.equals(info.getContentId());
   if(matching&&c.getPlayerState()==MediaStatus.PLAYER_STATE_PLAYING)text=tr("Receiver reports playback.","Lecture signalée par le récepteur.");
   else if(matching&&c.getPlayerState()==MediaStatus.PLAYER_STATE_BUFFERING)text=tr("Receiver buffering.","Mise en mémoire tampon sur le récepteur.");
   else if(matching&&c.getPlayerState()==MediaStatus.PLAYER_STATE_IDLE&&c.getIdleReason()==MediaStatus.IDLE_REASON_ERROR)text=tr("Receiver reports a playback error.","Le récepteur signale une erreur de lecture.");
   else text=pending!=null?tr("Connected. Ready to send media.","Connecté. Prêt à diffuser le média."):tr("Connected. Playback not confirmed.","Connecté. Lecture non confirmée.");
  }status.setText(text);
 }
 @Override protected void onResume(){super.onResume();resumed=true;main.removeCallbacks(tick);main.post(tick);}
 @Override protected void onPause(){resumed=false;main.removeCallbacks(tick);super.onPause();}
 @Override protected void onDestroy(){request++;pending=null;sent=null;main.removeCallbacksAndMessages(null);super.onDestroy();}
}
