/* SPDX-License-Identifier: Apache-2.0 */
package org.zapnoria.tv;

import android.app.Activity;
import android.app.AlertDialog;
import androidx.media3.common.util.UnstableApi;
import android.media.AudioManager;
import android.os.SystemClock;
import android.content.res.Configuration;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.text.TextUtils;
import java.util.ArrayList;
import android.graphics.drawable.Drawable;
import android.content.*;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.*;
import android.webkit.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.media3.common.*;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.ui.PlayerView;
import androidx.webkit.WebViewAssetLoader;
import org.json.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@UnstableApi
public class MainActivity extends Activity {
    private static final String HOST="appassets.androidplatform.net", ENTRY="https://"+HOST+"/assets/index.html";
    private FrameLayout root, overlay, startupLayer;
    private CompanionServer companion;private String trackedCastId;private CompanionServer trackedCastServer;private org.zapnoria.remote.ConnectDiscovery connectDiscovery;
    private int companionEpoch;
    private AlertDialog managedDialog,pairingDialog;private int castProbeSerial;
    private long startupTime;
    private final Runnable startupTimeout=this::finishStartup;
    private WebView web;
    private ExoPlayer player;
    private volatile int audioSignalMode;
    private int pictureSignalMode;
    private boolean picturePipeline;
    private volatile boolean signalSingle=true;
    private final java.util.concurrent.atomic.AtomicLong primaryFrame=new java.util.concurrent.atomic.AtomicLong();
    private final SyncGuard syncGuard=new SyncGuard();
    private final Runnable syncWatch=new Runnable(){public void run(){if(player==null||overlay==null)return;checkEnhancement();handler.postDelayed(this,1000);}};
    private PlayerView playerView;
    private TextView title, status;
    private LinearLayout controls, drawer, zapBanner, commandRow, dockInfo;
    private TextView dockHint; private View radioMotion;
    private ImageButton dockAbout;
    private Button playCommand;
    private TextView zapName,zapState,zapInitials,gestureText;
    private ImageView zapLogo;
    private ProgressBar gestureProgress;
    private LinearLayout gestureHud;
    private ChannelArtwork artwork;
    private boolean navigationSounds;
    private int logoEpoch;
    private final Runnable hideGesture=this::hideGestureHud;
    private final String[] paneErrors=new String[4];
    private final int[] recoveryAttempts=new int[4];
    private final PlaybackHealth[] health={new PlaybackHealth(),new PlaybackHealth(),new PlaybackHealth(),new PlaybackHealth()};
    private final Runnable[] pendingRecovery=new Runnable[4];
    private final Runnable[] stallWatch=new Runnable[4];
    private int gridEpoch;
    private final Runnable hideZap=this::hideZapBanner;
    private FrameLayout videoStage;private LinearLayout radioStage;private int radioArtworkEpoch;
    private ListView channelList;
    private TextView drawerTitle;
    private final ArrayList<Integer> drawerIndices = new ArrayList<>();
    private final ArrayList<ExoPlayer> extraPlayers = new ArrayList<>();
    private final ArrayList<FrameLayout> panes = new ArrayList<>();
    private final ArrayList<TextView> paneLabels = new ArrayList<>();
    private int[] paneChannels = new int[1];
    private int selectedPane = 0;
    private Uri selectedLocalMedia;
    private String pendingExport;
    private final StringBuilder channelDigits=new StringBuilder();
    private final long[] tuneStarted=new long[4];
    private final Runnable commitDigits=this::commitChannelNumber;
    private int[] previousChannels=new int[]{-1};
    private String drawerGroup="",drawerQuery="";
    private void commitChannelNumber(){try{int n=RemoteNavigation.channelNumber(channelDigits.toString(),lineup==null?0:lineup.length());if(n>=0)chooseChannel(n);}finally{channelDigits.setLength(0);}}
    private boolean television;
    private volatile boolean trustedPage;
    private volatile RemoteCatalog remoteCatalog=RemoteCatalog.empty();
    private volatile String remoteCurrent="";
    private DeviceLibrary deviceLibrary;
    private JSONArray lineup;
    private volatile String interfaceLanguage = "en";
    private int themeAccent = org.zapnoria.remote.FormColors.DARK.text;
    private String localized(int id) { android.content.res.Configuration config = new android.content.res.Configuration(getResources().getConfiguration()); config.setLocale(java.util.Locale.forLanguageTag(interfaceLanguage)); return createConfigurationContext(config).getString(id); }
    private int channelIndex;
    private final Handler handler=new Handler(Looper.getMainLooper());
    private final ExecutorService network=Executors.newFixedThreadPool(2);
    private ValueCallback<Uri[]> chooser;
    private final Runnable hideControls=()->{if(drawer!=null&&drawer.getVisibility()==View.VISIBLE)return;if(controls!=null)controls.setVisibility(View.GONE);if(playerView!=null)playerView.requestFocus();};
    @Override public void onCreate(Bundle b){super.onCreate(b);audioSignalMode=0;getPreferences(MODE_PRIVATE).edit().remove("signal_audio").apply();television=BuildConfig.PLAYER_TV;deviceLibrary=new DeviceLibrary(this);pairingStore=new org.zapnoria.remote.PairingStore(this);artwork=new ChannelArtwork();setVolumeControlStream(AudioManager.STREAM_MUSIC);getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);root=new FrameLayout(this);root.setBackgroundColor(org.zapnoria.remote.FormColors.DARK.background);setContentView(root);installInsets();startupTime=SystemClock.elapsedRealtime();
        web=new WebView(this);root.addView(web,new FrameLayout.LayoutParams(-1,-1));showStartup();WebSettings s=web.getSettings();s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);s.setAllowFileAccess(false);s.setAllowContentAccess(true);s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);s.setMediaPlaybackRequiresUserGesture(true);s.setSupportMultipleWindows(false);
        WebViewAssetLoader loader=new WebViewAssetLoader.Builder().addPathHandler("/assets/",new WebViewAssetLoader.AssetsPathHandler(this)).build();
        web.setWebViewClient(new WebViewClient(){
            @Override public WebResourceResponse shouldInterceptRequest(WebView view,WebResourceRequest r){Uri u=r.getUrl();if(HOST.equals(u.getHost())){WebResourceResponse resp=loader.shouldInterceptRequest(u);if(resp!=null)return resp;return new WebResourceResponse("text/plain","UTF-8",new ByteArrayInputStream(new byte[0]));}return super.shouldInterceptRequest(view,r);}
            @Override public boolean shouldOverrideUrlLoading(WebView view,String url){return !ENTRY.equals(url);}
            @Override public boolean shouldOverrideUrlLoading(WebView view,WebResourceRequest req){return !ENTRY.equals(req.getUrl().toString());}
            @Override public void onPageStarted(WebView v,String u,android.graphics.Bitmap icon){trustedPage=ENTRY.equals(u);remoteCatalog=RemoteCatalog.empty();remoteCurrent="";}
            @Override public void onPageFinished(WebView v,String u){if(ENTRY.equals(u)&&overlay==null){web.requestFocus();web.evaluateJavascript("window.zapTVFocus && window.zapTVFocus()",null);}}
        });
        web.setWebChromeClient(new WebChromeClient(){@Override public boolean onShowFileChooser(WebView v,ValueCallback<Uri[]> cb,FileChooserParams p){if(chooser!=null)chooser.onReceiveValue(null);chooser=cb;try{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("*/*");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,43);return true;}catch(ActivityNotFoundException e){chooser=null;cb.onReceiveValue(null);return true;}}});
        web.addJavascriptInterface(new Bridge(),"ZapnoriaNative");web.loadUrl(ENTRY);
    }
    private org.zapnoria.remote.PairingStore pairingStore;
    private void forgetCompanion(){stopCompanion();if(pairingStore!=null)pairingStore.clear();}
    private void restoreCompanion(){if(!television||pairingStore==null)return;String saved=pairingStore.load();if(!org.zapnoria.remote.RemoteProtocol.validSecret(saved))return;InetAddress ip;try{ip=localAddress();}catch(Exception offline){if(companion!=null&&companion.isPaired())stopCompanion();return;}try{if(companion!=null&&companion.isLive()&&companion.address.equals(ip.getHostAddress()))return;stopCompanion();final int epoch=++companionEpoch;companion=new CompanionServer(ip,cmd->handler.post(()->{if(epoch==companionEpoch&&companion!=null&&isLocal())receiveRemote(cmd);}),saved,()->{});advertiseCompanion();companion.setCatalog(offset->trustedPage?remoteCatalog.page(offset,remoteCurrent):"{}");companion.setCastReceiver(value->handler.post(()->{if(epoch==companionEpoch&&isLocal())confirmCast(value);}));companion.setTrackedReceiver((id,value)->handler.post(()->{if(epoch==companionEpoch&&isLocal()&&companion!=null)confirmCast(value,id,companion);}));companion.setLibraryReceiver((cmd,url)->handler.post(()->{if(epoch==companionEpoch&&isLocal())confirmBrowserAdd(cmd,url);}));}catch(Exception ignored){}}
    private final Runnable connectWatch=new Runnable(){public void run(){restoreCompanion();handler.postDelayed(this,5000);}};
    @Override protected void onResume(){super.onResume();handler.removeCallbacks(connectWatch);restoreCompanion();if(television)handler.postDelayed(connectWatch,5000);if(player!=null&&overlay!=null){handler.removeCallbacks(syncWatch);handler.postDelayed(syncWatch,1000);}}
    private void advertiseCompanion(){if(connectDiscovery!=null)connectDiscovery.close();connectDiscovery=new org.zapnoria.remote.ConnectDiscovery(this);connectDiscovery.advertise(television?"Zacte TV":"Zacte Player");}
    private void stopCompanion(){castProbeSerial++;if(connectDiscovery!=null){connectDiscovery.close();connectDiscovery=null;}companionEpoch++;CompanionServer s=companion;companion=null;if(s!=null)s.close();}
    private InetAddress localAddress() throws Exception{
        android.net.ConnectivityManager cm=(android.net.ConnectivityManager)getSystemService(CONNECTIVITY_SERVICE);
        if(cm==null)throw new IOException("No network manager");
        java.util.LinkedHashSet<android.net.Network> networks=new java.util.LinkedHashSet<>();
        android.net.Network preferred=cm.getActiveNetwork();if(preferred!=null)networks.add(preferred);
        java.util.Collections.addAll(networks,cm.getAllNetworks());
        for(android.net.Network n:networks){android.net.NetworkCapabilities caps=cm.getNetworkCapabilities(n);android.net.LinkProperties links=cm.getLinkProperties(n);
            if(caps==null||links==null||caps.hasTransport(android.net.NetworkCapabilities.TRANSPORT_VPN)||!(caps.hasTransport(android.net.NetworkCapabilities.TRANSPORT_WIFI)||caps.hasTransport(android.net.NetworkCapabilities.TRANSPORT_ETHERNET)))continue;
            for(android.net.LinkAddress link:links.getLinkAddresses()){InetAddress ip=link.getAddress();if(ip instanceof Inet4Address&&ip.isSiteLocalAddress()&&!ip.isLoopbackAddress())return ip;}}
        throw new IOException("No private Wi-Fi or Ethernet IPv4");
    }
    private void showCompanion(){
        if(companion!=null&&companion.isPaired()&&companion.isLive()){showManaged(new AlertDialog.Builder(this).setTitle(localized(R.string.remote_title)).setMessage(localized(R.string.remote_connected)).setNegativeButton(localized(R.string.remote_disable),(d,w)->forgetCompanion()).setNeutralButton(localized(R.string.pair_show_code),(d,w)->showPairingDetails(companion)).setPositiveButton(android.R.string.ok,null).create());return;}
        restoreCompanion();if(companion!=null&&companion.isPaired()&&companion.isLive()){showCompanion();return;}if(pairingStore!=null&&org.zapnoria.remote.RemoteProtocol.validSecret(pairingStore.load())){showManaged(new AlertDialog.Builder(this).setTitle(localized(R.string.remote_title)).setMessage(localized(R.string.remote_network)).setNegativeButton(localized(R.string.remote_disable),(d,w)->forgetCompanion()).setPositiveButton(android.R.string.ok,null).create());return;}forgetCompanion();startQrPairing();
    }
    private void startQrPairing(){
        try{final int epoch=++companionEpoch;CompanionServer s=new CompanionServer(localAddress(),cmd->handler.post(()->{if(epoch==companionEpoch&&companion!=null&&isLocal())receiveRemote(cmd);}),null,()->handler.post(()->{if(epoch==companionEpoch&&companion!=null&&companion.isPaired()&&!pairingStore.save(companion.code))Toast.makeText(this,"Pairing could not be saved",Toast.LENGTH_LONG).show();}));companion=s;advertiseCompanion();s.setCatalog(offset->trustedPage?remoteCatalog.page(offset,remoteCurrent):"{}");s.setCastReceiver(value->handler.post(()->{if(epoch==companionEpoch&&isLocal())confirmCast(value);}));s.setTrackedReceiver((id,value)->handler.post(()->{if(epoch==companionEpoch&&isLocal()&&companion!=null)confirmCast(value,id,companion);}));s.setLibraryReceiver((cmd,url)->handler.post(()->{if(epoch==companionEpoch&&isLocal())confirmBrowserAdd(cmd,url);}));
            showPairingDetails(s);
        }catch(Exception e){stopCompanion();Toast.makeText(this,localized(R.string.remote_network),Toast.LENGTH_LONG).show();}
    }
    private void showPairingDetails(CompanionServer s){if(s==null)return;try{
            String payload=org.zapnoria.remote.PairingCode.encode(s.address,s.code);
            com.google.zxing.common.BitMatrix bits=org.zapnoria.remote.PairingQr.matrix(payload);
            int[] pixels=new int[bits.getWidth()*bits.getHeight()];for(int y=0;y<bits.getHeight();y++)for(int x=0;x<bits.getWidth();x++)pixels[y*bits.getWidth()+x]=bits.get(x,y)?Color.BLACK:Color.WHITE;
            android.graphics.Bitmap bitmap=android.graphics.Bitmap.createBitmap(pixels,bits.getWidth(),bits.getHeight(),android.graphics.Bitmap.Config.ARGB_8888);
            LinearLayout content=new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);content.setGravity(Gravity.CENTER);content.setPadding(dp(24),dp(12),dp(24),dp(12));TextView intro=text(localized(R.string.remote_qr_hint),16);intro.setGravity(Gravity.CENTER);content.addView(intro,new LinearLayout.LayoutParams(-1,-2));
            ImageView qr=new ImageView(this);qr.setContentDescription(localized(R.string.remote_qr_label));qr.setImageBitmap(bitmap);qr.setScaleType(ImageView.ScaleType.FIT_CENTER);int size=Math.min(dp(240),Math.round(getResources().getDisplayMetrics().heightPixels*.32f));LinearLayout.LayoutParams qp=new LinearLayout.LayoutParams(size,size);qp.gravity=Gravity.CENTER;qp.setMargins(0,dp(14),0,dp(12));content.addView(qr,qp);
            TextView code=text(payload,12);code.setTextIsSelectable(true);code.setGravity(Gravity.CENTER);code.setTypeface(android.graphics.Typeface.MONOSPACE);code.setVisibility(View.GONE);content.addView(code,new LinearLayout.LayoutParams(-1,-2));
            Button manual=new Button(this);manual.setText(localized(R.string.pair_manual));content.addView(manual,new LinearLayout.LayoutParams(-1,-2));manual.setOnClickListener(v->code.setVisibility(code.getVisibility()==View.VISIBLE?View.GONE:View.VISIBLE));
            TextView countdown=text("",14);countdown.setGravity(Gravity.CENTER);countdown.setTextColor(themeAccent);content.addView(countdown);
            AlertDialog dialog=new AlertDialog.Builder(this).setTitle(localized(R.string.pair_title)).setView(content).setNegativeButton(android.R.string.cancel,null).create();
            pairingDialog=dialog;dialog.setOnDismissListener(d->{if(pairingDialog==dialog)pairingDialog=null;s.link.close();if(companion==s&&!s.isPaired())stopCompanion();});showManaged(dialog);if(dialog.getWindow()!=null)dialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
            handler.post(new Runnable(){public void run(){if(companion!=s||!dialog.isShowing())return;if(s.isPaired()){countdown.setText(localized(R.string.remote_connected));handler.postDelayed(this,250);return;}long seconds=(s.remainingMillis()+999)/1000;if(seconds<=0){dialog.dismiss();Toast.makeText(MainActivity.this,localized(R.string.remote_expired),Toast.LENGTH_LONG).show();return;}countdown.setText(localized(R.string.remote_qr_timer)+" "+seconds+" s");handler.postDelayed(this,250);}});
        }catch(Exception e){stopCompanion();Toast.makeText(this,localized(R.string.remote_network),Toast.LENGTH_LONG).show();}
    }
    private void showManaged(AlertDialog d){managedDialog=d;d.show();android.view.Window window=d.getWindow();if(window!=null){GradientDrawable surface=new GradientDrawable();surface.setColor(org.zapnoria.remote.FormColors.DARK.surface);surface.setCornerRadius(dp(22));surface.setStroke(dp(1),org.zapnoria.remote.FormColors.DARK.controlBorder);window.setBackgroundDrawable(surface);window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);window.setDimAmount(.24f);}}
    private void receiveRemote(String cmd){if(cmd.startsWith("NAV_")||cmd.startsWith("TUNE_")||cmd.equals("LAST")||cmd.equals("LIVE")||cmd.equals("MUTE")){receiveDirectRemote(cmd);return;}int key;switch(cmd){case "UP":key=KeyEvent.KEYCODE_DPAD_UP;break;case "DOWN":key=KeyEvent.KEYCODE_DPAD_DOWN;break;case "LEFT":key=KeyEvent.KEYCODE_DPAD_LEFT;break;case "RIGHT":key=KeyEvent.KEYCODE_DPAD_RIGHT;break;case "OK":key=KeyEvent.KEYCODE_DPAD_CENTER;break;case "BACK":key=KeyEvent.KEYCODE_BACK;break;case "CHANNEL_UP":key=KeyEvent.KEYCODE_CHANNEL_UP;break;case "CHANNEL_DOWN":key=KeyEvent.KEYCODE_CHANNEL_DOWN;break;case "PLAY_PAUSE":key=KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE;break;case "MENU":key=KeyEvent.KEYCODE_MENU;break;case "INFO":key=KeyEvent.KEYCODE_INFO;break;case "SINGLE":key=KeyEvent.KEYCODE_PROG_RED;break;case "DUAL":key=KeyEvent.KEYCODE_PROG_GREEN;break;case "QUAD":key=KeyEvent.KEYCODE_PROG_YELLOW;break;case "VOL_UP":case "VOL_DOWN":if(overlay!=null){AudioManager a=(AudioManager)getSystemService(AUDIO_SERVICE);if(a!=null)a.adjustStreamVolume(AudioManager.STREAM_MUSIC,"VOL_UP".equals(cmd)?AudioManager.ADJUST_RAISE:AudioManager.ADJUST_LOWER,0);showVolumeHud();}return;default:return;}
        long now=SystemClock.uptimeMillis();KeyEvent down=new KeyEvent(now,now,KeyEvent.ACTION_DOWN,key,0),up=new KeyEvent(now,now,KeyEvent.ACTION_UP,key,0);AlertDialog modal=managedDialog;if(modal!=null&&modal.isShowing()){modal.dispatchKeyEvent(down);modal.dispatchKeyEvent(up);return;}if(key==KeyEvent.KEYCODE_BACK&&overlay==null){if(web!=null)web.evaluateJavascript("window.zapBack && window.zapBack()",null);return;}dispatchKeyEvent(down);dispatchKeyEvent(up);
    }
    private void confirmBrowserAdd(String cmd,String url){if(!org.zapnoria.remote.CastLink.permanent(url)||managedDialog!=null&&managedDialog.isShowing())return;showManaged(new AlertDialog.Builder(this).setTitle(localized(R.string.browser_add)).setMessage(Uri.parse(url).getHost()).setNegativeButton(android.R.string.cancel,null).setPositiveButton(android.R.string.ok,(d,w)->{if(overlay!=null)closePlayer();web.evaluateJavascript("window.zapBrowserAdd && window.zapBrowserAdd("+JSONObject.quote(cmd)+","+JSONObject.quote(url)+")",null);}).create());}
    private void confirmCast(String value){confirmCast(value,null,null);}
    private void confirmCast(String value,String id,CompanionServer source){
        // A successful authenticated PING can pair while the QR dialog is still open.
        // Dismiss only that dialog; never override an unrelated user decision.
        if(source!=null&&source==companion&&source.isPaired()&&pairingDialog!=null&&pairingDialog==managedDialog&&pairingDialog.isShowing())pairingDialog.dismiss();
        if(!org.zapnoria.remote.CastLink.valid(value)||managedDialog!=null&&managedDialog.isShowing()){if(source!=null)source.castProgress(id,"failed");return;}
        String host=Uri.parse(value).getHost();final boolean[] accepted={false};
        AlertDialog d=new AlertDialog.Builder(this).setTitle(localized(R.string.cast_title)).setMessage(localized(R.string.cast_confirm)+"\n"+host).setNegativeButton(android.R.string.cancel,(dialog,w)->{if(source!=null)source.castProgress(id,"cancelled");}).setPositiveButton(android.R.string.ok,(dialog,w)->{accepted[0]=true;try{
            prepareAcceptedCast(value,id,source);
        }catch(Exception e){if(source!=null)source.castProgress(id,"failed");}}).create();
        d.setOnDismissListener(dialog->{if(!accepted[0]&&source!=null)source.castProgress(id,"cancelled");});showManaged(d);
    }
    private void prepareAcceptedCast(String value,String id,CompanionServer source){
        String path=Uri.parse(value).getPath();path=path==null?"":path.toLowerCase(java.util.Locale.ROOT);
        String kind=path.endsWith(".m3u8")?"hls":path.endsWith(".mpd")?"dash":"auto";
        if(!"auto".equals(kind)||!value.regionMatches(true,0,"https://",0,8)){playAcceptedCast(value,id,source,kind);return;}
        // Resolve extensionless media only after approval. Use the same bounded
        // MIME/prefix probe as Browser, on a worker, without browser credentials.
        if(source!=null)source.castProgress(id,"loading");
        final int serial=++castProbeSerial;
        AlertDialog loading=new AlertDialog.Builder(this).setTitle(localized(R.string.cast_title)).setMessage(localized(R.string.connecting)).setNegativeButton(android.R.string.cancel,(d,w)->{castProbeSerial++;if(source!=null)source.castProgress(id,"cancelled");}).create();
        loading.setOnCancelListener(d->{castProbeSerial++;if(source!=null)source.castProgress(id,"cancelled");});showManaged(loading);
        network.submit(()->{
            String detected=null;boolean ok=true;
            try{detected=org.zapnoria.geckolab.StreamProbe.detect(value,false);}catch(Exception e){ok=false;}
            final boolean valid=ok;final String resolved="application/x-mpegURL".equals(detected)?"hls":"application/dash+xml".equals(detected)?"dash":"auto";
            handler.post(()->{
                if(serial!=castProbeSerial||isFinishing()||isDestroyed()||!loading.isShowing()||(source!=null&&source!=companion)){if(source!=null)source.castProgress(id,"cancelled");return;}
                loading.dismiss();if(!valid){if(source!=null)source.castProgress(id,"failed");Toast.makeText(this,localized(R.string.invalid_stream),Toast.LENGTH_SHORT).show();return;}
                playAcceptedCast(value,id,source,resolved);
            });
        });
    }
    private void playAcceptedCast(String value,String id,CompanionServer source,String kind){
        try{
            JSONArray rows=new JSONArray();rows.put(new JSONObject().put("name",localized(R.string.cast_title)).put("url",value).put("kind",kind).put("media","movie").put("group","Cast"));
            lineup=rows;selectedLocalMedia=null;channelIndex=0;openPlayer();trackedCastId=id;trackedCastServer=source;reportCast("loading");
        }catch(Exception e){if(source!=null)source.castProgress(id,"failed");}
    }
    private void reportCast(String state){if(trackedCastServer!=null&&trackedCastId!=null)trackedCastServer.castProgress(trackedCastId,state);}
    private void receiveDirectRemote(String cmd){
        if(!isLocal()||(managedDialog!=null&&managedDialog.isShowing()))return;
        if(cmd.equals("LAST")){if(overlay!=null)lastChannel();return;}
        if(cmd.equals("LIVE")){if(overlay!=null)returnLive();return;}
        if(cmd.equals("MUTE")){if(overlay!=null){AudioManager am=(AudioManager)getSystemService(AUDIO_SERVICE);if(am!=null)am.adjustStreamVolume(AudioManager.STREAM_MUSIC,AudioManager.ADJUST_TOGGLE_MUTE,0);showVolumeHud();}return;}
        if(cmd.startsWith("TUNE_")){if(!org.zapnoria.remote.RemoteProtocol.validCommand(cmd))return;String[] parts=cmd.split("_");String id=remoteCatalog.resolve(parts[1],Integer.parseInt(parts[2]));if(id==null)return;
            if(overlay!=null&&lineup!=null){for(int i=0;i<lineup.length();i++){JSONObject row=lineup.optJSONObject(i);if(row!=null&&id.equals(row.optString("id"))){chooseChannel(i);return;}}}
            web.evaluateJavascript("window.zapRemoteTune && window.zapRemoteTune("+JSONObject.quote(id)+")",null);return;
        }
        String page;switch(cmd){case "NAV_TV":page="live";break;case "NAV_RADIO":page="radio";break;case "NAV_MEDIA":page="media";break;case "NAV_GUIDE":page="guide";break;case "NAV_SETTINGS":page="settings";break;case "NAV_FAVORITES":page="favorites";break;default:return;}
        if(overlay!=null)closePlayer();web.evaluateJavascript("window.zapRemoteNav && window.zapRemoteNav("+JSONObject.quote(page)+")",null);
    }
    private void showStartup(){
        startupLayer=new FrameLayout(this);startupLayer.setBackgroundColor(org.zapnoria.remote.FormColors.DARK.background);
        StartupMark mark=new StartupMark(this,themeAccent,motionEnabled());startupLayer.addView(mark,new FrameLayout.LayoutParams(dp(156),dp(156),Gravity.CENTER));
        root.addView(startupLayer,new FrameLayout.LayoutParams(-1,-1));startupLayer.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        handler.postDelayed(startupTimeout,12000);
    }
    private void finishStartup(){handler.removeCallbacks(startupTimeout);if(startupLayer==null)return;FrameLayout layer=startupLayer;startupLayer=null;android.util.Log.d("ZapnoriaPerf","startup_ui_ms="+(SystemClock.elapsedRealtime()-startupTime));if(motionEnabled()&&overlay==null){layer.animate().alpha(0f).setDuration(150).withEndAction(()->{if(root!=null)root.removeView(layer);}).start();}else if(root!=null)root.removeView(layer);}
    private void installInsets(){if(android.os.Build.VERSION.SDK_INT>=30)getWindow().setDecorFitsSystemWindows(false);else getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE|View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN|View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);root.setOnApplyWindowInsetsListener((v,insets)->{int l=0,t=0,r=0,b=0;if(!television&&overlay==null){if(android.os.Build.VERSION.SDK_INT>=30){android.graphics.Insets s=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout()|WindowInsets.Type.ime());l=s.left;t=s.top;r=s.right;b=s.bottom;}else{l=insets.getSystemWindowInsetLeft();t=insets.getSystemWindowInsetTop();r=insets.getSystemWindowInsetRight();b=insets.getSystemWindowInsetBottom();}}v.setPadding(l,t,r,b);return insets;});root.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener(){public void onViewAttachedToWindow(View v){immersive();}public void onViewDetachedFromWindow(View v){}});root.requestApplyInsets();}
    private void immersive(){if(root==null)return;boolean full=television||overlay!=null;if(android.os.Build.VERSION.SDK_INT>=30){WindowInsetsController c=root==null||!root.isAttachedToWindow()?null:root.getWindowInsetsController();if(c!=null){c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);if(full)c.hide(WindowInsets.Type.systemBars());else c.show(WindowInsets.Type.systemBars());c.setSystemBarsAppearance(0,WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS|WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS);}}else{int flags=View.SYSTEM_UI_FLAG_LAYOUT_STABLE|View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN|View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;if(full)flags|=View.SYSTEM_UI_FLAG_FULLSCREEN|View.SYSTEM_UI_FLAG_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;getWindow().getDecorView().setSystemUiVisibility(flags);}if(root!=null){if(full)root.setPadding(0,0,0,0);root.requestApplyInsets();}}
    @Override public void onWindowFocusChanged(boolean focus){super.onWindowFocusChanged(focus);if(focus)immersive();}
    @Override protected void onActivityResult(int req,int res,Intent data){super.onActivityResult(req,res,data);if(req==43&&chooser!=null){chooser.onReceiveValue(res==RESULT_OK&&data!=null&&data.getData()!=null?new Uri[]{data.getData()}:null);chooser=null;}else if(req==45){String dataToSave=pendingExport;pendingExport=null;if(res==RESULT_OK&&data!=null&&data.getData()!=null&&dataToSave!=null){final Uri dest=data.getData();network.submit(()->{try(OutputStream out=getContentResolver().openOutputStream(dest,"w")){if(out==null)throw new IOException();out.write(dataToSave.getBytes(StandardCharsets.UTF_8));runOnUiThread(()->Toast.makeText(this,localized(R.string.export_done),Toast.LENGTH_SHORT).show());}catch(Exception e){runOnUiThread(()->Toast.makeText(this,localized(R.string.share_error),Toast.LENGTH_LONG).show());}});}}else if(req==44&&res==RESULT_OK&&data!=null&&data.getData()!=null){Uri u=data.getData();if(!"content".equals(u.getScheme()))return;try{selectedLocalMedia=u;JSONObject item=new JSONObject();item.put("name",localized(R.string.local_media));item.put("url",u.toString());item.put("group",localized(R.string.local_media));lineup=new JSONArray().put(item);channelIndex=0;openPlayer();}catch(JSONException ignored){}}}
    private boolean isLocal(){return web!=null&&ENTRY.equals(web.getUrl());}
    private static boolean allowed(String url,boolean rtsp){try{Uri u=Uri.parse(url);String scheme=u.getScheme();return u.getHost()!=null&&("https".equalsIgnoreCase(scheme)||"http".equalsIgnoreCase(scheme)||(rtsp&&"rtsp".equalsIgnoreCase(scheme)));}catch(Exception e){return false;}}
    private final class Bridge {
        @JavascriptInterface public void remoteLibrary(String json){if(!television||!trustedPage||json==null||json.length()>5000000)return;try{RemoteCatalog snapshot=RemoteCatalog.parse(json);if(trustedPage)remoteCatalog=snapshot;}catch(JSONException ignored){}}
        @JavascriptInterface public boolean isTelevision(){return television;}
        @JavascriptInterface public void remotePairing(){runOnUiThread(()->{if(isLocal()&&television)showCompanion();});}
        @JavascriptInterface public void setNavigationSounds(boolean enabled){runOnUiThread(()->{if(isLocal())navigationSounds=enabled;});}
        @JavascriptInterface public void uiReady(){runOnUiThread(()->{if(isLocal())finishStartup();});}
        @JavascriptInterface public String loadLibrary(){return trustedPage?deviceLibrary.load():null;}
        @JavascriptInterface public boolean saveLibrary(String payload){return trustedPage&&deviceLibrary.save(payload);}
        @JavascriptInterface public void saveConfigFile(String text,String name){runOnUiThread(()->{if(!isLocal()||text==null||text.length()>22*1024*1024||pendingExport!=null||!("zapnoria-config.json".equals(name)||"zapnoria-vault.json".equals(name)||"zacte-config.json".equals(name)||"zacte-vault.json".equals(name)))return;pendingExport=text;Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.setType("application/json");i.addCategory(Intent.CATEGORY_OPENABLE);i.putExtra(Intent.EXTRA_TITLE,name);try{startActivityForResult(i,45);}catch(ActivityNotFoundException e){pendingExport=null;Toast.makeText(MainActivity.this,localized(R.string.media_picker_error),Toast.LENGTH_LONG).show();}});}
        @JavascriptInterface public void openMedia(){runOnUiThread(()->{if(!isLocal())return;Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("*/*");i.putExtra(Intent.EXTRA_MIME_TYPES,new String[]{"video/*","audio/*"});i.addCategory(Intent.CATEGORY_OPENABLE);try{startActivityForResult(i,44);}catch(ActivityNotFoundException e){Toast.makeText(MainActivity.this,localized(R.string.media_picker_error),Toast.LENGTH_LONG).show();}});}
        @JavascriptInterface public void setLanguage(String language) { runOnUiThread(() -> { if (isLocal()) interfaceLanguage = "fr".equals(language) ? "fr" : "en"; }); }
        @JavascriptInterface public void setTheme(String theme) { runOnUiThread(() -> { if (isLocal()) { themeAccent=org.zapnoria.remote.FormColors.DARK.text; /* Playback stays dark in every library theme. */ } }); }
        @JavascriptInterface public void fetchText(String id,String url){if(!id.matches("[0-9]{1,12}"))return;runOnUiThread(()->{if(!isLocal())return;network.submit(()->{try{send(id,true,readUrl(url));}catch(HttpStatusException e){send(id,false,"HTTP "+e.status);}catch(Exception e){send(id,false,localized(R.string.network_error));}});});}
        @JavascriptInterface public void fetchTextAuth(String id,String url,String auth){if(!id.matches("[0-9]{1,12}")||!auth.matches("Basic [A-Za-z0-9+/=]{1,8192}"))return;runOnUiThread(()->{if(!isLocal())return;network.submit(()->{try{send(id,true,readUrl(url,auth));}catch(HttpStatusException e){send(id,false,"HTTP "+e.status);}catch(Exception e){send(id,false,localized(R.string.auth_error));}});});}
        @JavascriptInterface public void play(String json,int index){runOnUiThread(()->{if(!isLocal()||json.length()>8*1024*1024)return;try{JSONArray arr=new JSONArray(json);if(arr.length()==0||arr.length()>20000||index<0||index>=arr.length())return;selectedLocalMedia=null;lineup=arr;channelIndex=index;openPlayer();}catch(JSONException ignored){}});}
        @JavascriptInterface public void copyText(String text){runOnUiThread(()->{if(isLocal()&&text.length()<15*1024*1024){ClipboardManager cm=(ClipboardManager)getSystemService(CLIPBOARD_SERVICE);cm.setPrimaryClip(ClipData.newPlainText("Zapnoria config",text));}});}
        @JavascriptInterface public void shareText(String text){runOnUiThread(()->{if(!isLocal()||text.length()>500000){Toast.makeText(MainActivity.this,localized(R.string.share_large),Toast.LENGTH_LONG).show();return;}Intent i=new Intent(Intent.ACTION_SEND);i.setType("application/json");i.putExtra(Intent.EXTRA_TEXT,text);try{startActivity(Intent.createChooser(i,localized(R.string.share_config)));}catch(ActivityNotFoundException e){Toast.makeText(MainActivity.this,localized(R.string.share_error),Toast.LENGTH_SHORT).show();}});}
    }
    private void send(String id,boolean ok,String text){runOnUiThread(()->{if(isLocal())web.evaluateJavascript("window.zapNativeResult("+JSONObject.quote(id)+","+ok+","+JSONObject.quote(text)+")",null);});}
    private static final class HttpStatusException extends IOException { final int status; HttpStatusException(int status) { this.status=status; } }
    private static String readUrl(String url)throws Exception{return readUrl(url,"");}
    private static String readUrl(String url,String auth)throws Exception{for(int redirects=0;redirects<6;redirects++){if(!allowed(url,false))throw new IOException();HttpURLConnection c=(HttpURLConnection)new URL(url).openConnection();c.setConnectTimeout(12000);c.setReadTimeout(18000);c.setInstanceFollowRedirects(false);c.setRequestProperty("User-Agent","Zapnoria/0.1.4");if(!auth.isEmpty())c.setRequestProperty("Authorization",auth);try{int code=c.getResponseCode();if(code>=300&&code<400){if(!auth.isEmpty())throw new IOException();String loc=c.getHeaderField("Location");if(loc==null)throw new IOException();String nextUrl=new URL(new URL(url),loc).toExternalForm();if(url.startsWith("https:")&&nextUrl.startsWith("http:"))throw new IOException();url=nextUrl;continue;}if(code<200||code>=300)throw new HttpStatusException(code);try(InputStream in=c.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] buf=new byte[16384];int n;while((n=in.read(buf))!=-1){if(out.size()+n>15*1024*1024)throw new IOException();out.write(buf,0,n);}return new String(out.toByteArray(),StandardCharsets.UTF_8);}}finally{c.disconnect();}}throw new IOException();}
    private TextView text(String s,int sp){TextView t=new TextView(this);t.setText(s);t.setTextColor(Color.WHITE);t.setTextSize(sp);t.setPadding(dp(12),dp(8),dp(12),dp(8));return t;}
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private void hideGestureHud(){if(gestureHud!=null){gestureHud.animate().cancel();gestureHud.setVisibility(View.GONE);}}
    private void showGestureHud(String label,int percent){if(gestureHud==null)return;int value=Math.max(0,Math.min(100,percent));gestureText.setText(label+"  "+value+"%");gestureProgress.setProgress(value);if(gestureHud.getVisibility()!=View.VISIBLE)revealPanel(gestureHud,0,-dp(5));handler.removeCallbacks(hideGesture);handler.postDelayed(hideGesture,1250);}
    private void showVolumeHud(){AudioManager a=(AudioManager)getSystemService(AUDIO_SERVICE);if(a!=null){int max=a.getStreamMaxVolume(AudioManager.STREAM_MUSIC);if(max>0)showGestureHud(localized(R.string.volume_level),Math.round(100f*a.getStreamVolume(AudioManager.STREAM_MUSIC)/max));}}
    private void hideZapBanner(){if(zapBanner!=null)zapBanner.setVisibility(View.GONE);}
    private int drawerWidth(){int w=root.getWidth()>0?root.getWidth():getResources().getDisplayMetrics().widthPixels;return Math.min(dp(television?320:340),Math.max(dp(160),w*(television?32:90)/100));}
    private int overlayWidth(int maxDp,int marginDp){int w=root.getWidth()>0?root.getWidth():getResources().getDisplayMetrics().widthPixels;return Math.max(dp(120),Math.min(dp(maxDp),w-dp(marginDp*2)));}
    private GradientDrawable glass(int top,int bottom,int radius){GradientDrawable d=new GradientDrawable();d.setColor(org.zapnoria.remote.FormColors.DARK.surface);d.setCornerRadius(dp(radius));d.setStroke(dp(1),0x28e5e5ea);return d;}
    private int playerSafeMargin(){int w=root.getWidth()>0?root.getWidth():getResources().getDisplayMetrics().widthPixels;return television?Math.max(16,Math.min(48,Math.round(w/getResources().getDisplayMetrics().density*.04f))):10;}
    private int dockWidth(){return overlayWidth(television?800:460,playerSafeMargin());}
    private void resizePlaybackChrome(){int margin=playerSafeMargin();if(controls!=null&&dockInfo!=null&&commandRow!=null){FrameLayout.LayoutParams p=(FrameLayout.LayoutParams)controls.getLayoutParams();p.width=dockWidth();p.bottomMargin=dp(television?Math.max(14,margin/2):10);controls.setLayoutParams(p);boolean single=false; // Keep metadata above the full command row.controls.setOrientation(single?LinearLayout.HORIZONTAL:LinearLayout.VERTICAL);controls.setGravity(Gravity.CENTER_VERTICAL);dockInfo.setOrientation(single?LinearLayout.VERTICAL:LinearLayout.HORIZONTAL);dockInfo.setGravity(single?Gravity.CENTER_VERTICAL:Gravity.CENTER_VERTICAL);dockInfo.setLayoutParams(new LinearLayout.LayoutParams(single?dp(184):-1,-2));title.setLayoutParams(new LinearLayout.LayoutParams(single?-1:0,-2,single?0:1));status.setLayoutParams(new LinearLayout.LayoutParams(single?-1:-2,-2));status.setMaxWidth(dp(single?184:television?200:115));commandRow.setLayoutParams(new LinearLayout.LayoutParams(single?0:-1,dp(television?56:48),single?1:0));}if(zapBanner!=null){FrameLayout.LayoutParams p=(FrameLayout.LayoutParams)zapBanner.getLayoutParams();p.width=overlayWidth(television?500:360,margin);p.setMargins(dp(margin),0,dp(margin),dp(television?Math.max(14,margin/2):14));zapBanner.setLayoutParams(p);}}
    private StateListDrawable dockFocus(){StateListDrawable d=new StateListDrawable();d.addState(new int[]{android.R.attr.state_pressed},fill(accentSurface(.25f),themeAccent,14));d.addState(new int[]{android.R.attr.state_focused},fill(accentSurface(.13f),themeAccent,14));d.addState(new int[]{},fill(Color.TRANSPARENT,0,14));return d;}
    // Original playback must use the exact standard renderer and audio sink.
    private boolean enhancedPlayer;
    private long enhancedDeadline,enhancedLastFrame,enhancedLastProgress,enhancedSampleAt;
    private int enhancedLastRendered,enhancedLastDropped;
    private ExoPlayer newPlayer(){return newPlayer(false,false);}
    private ExoPlayer newPlayer(boolean secondary){return newPlayer(secondary,false);}
    private ExoPlayer newPlayer(boolean secondary,boolean audioDsp){
        androidx.media3.exoplayer.DefaultLoadControl load=new androidx.media3.exoplayer.DefaultLoadControl.Builder().setBufferDurationsMs(secondary?10000:20000,secondary?25000:50000,1000,secondary?2200:3500).setTargetBufferBytes(secondary?12*1024*1024:40*1024*1024).setPrioritizeTimeOverSizeThresholds(false).build();
        androidx.media3.exoplayer.DefaultRenderersFactory factory;
        if(audioDsp&&!secondary)factory=new androidx.media3.exoplayer.DefaultRenderersFactory(this){@Override protected androidx.media3.exoplayer.audio.AudioSink buildAudioSink(Context context,boolean floatOutput,boolean playbackParams){return new androidx.media3.exoplayer.audio.DefaultAudioSink.Builder(context).setEnableFloatOutput(false).setEnableAudioTrackPlaybackParams(false).setAudioProcessors(new androidx.media3.common.audio.AudioProcessor[]{new SignalAudioProcessor(()->audioSignalMode)}).build();}};
        else factory=new androidx.media3.exoplayer.DefaultRenderersFactory(this);
        ExoPlayer p=new ExoPlayer.Builder(this,factory.setEnableDecoderFallback(true)).setLoadControl(load).build();
        p.setAudioAttributes(new androidx.media3.common.AudioAttributes.Builder().setUsage(C.USAGE_MEDIA).setContentType(C.AUDIO_CONTENT_TYPE_MOVIE).build(),false);return p;
    }
    private void attachPrimaryListener(ExoPlayer p){
        p.addListener(new Player.Listener(){
            @Override public void onIsPlayingChanged(boolean playing){if(currentPlayer(0,p)){if(selectedPane==0)updatePlayGlyph();if(radioMotion!=null)radioMotion.invalidate();if(playing&&p.getCurrentTracks().isTypeSelected(C.TRACK_TYPE_AUDIO)&&!p.getCurrentTracks().isTypeSelected(C.TRACK_TYPE_VIDEO))reportCast("playing");}}
            @Override public void onRenderedFirstFrame(){if(currentPlayer(0,p))recordFirstFrame(0);}
            @Override public void onPlaybackStateChanged(int state){onPaneState(0,p,state);}
            @Override public void onPlayerError(@NonNull PlaybackException e){onPaneError(0,p,e);}
        });
    }
    private boolean enhancementAllowed(boolean picture){
        if(paneChannels.length!=1||player==null||!player.isPlaying())return false;
        android.app.ActivityManager am=(android.app.ActivityManager)getSystemService(ACTIVITY_SERVICE);
        if(am==null)return false;android.app.ActivityManager.MemoryInfo info=new android.app.ActivityManager.MemoryInfo();am.getMemoryInfo(info);
        return !info.lowMemory&&info.availMem>=(picture?256L:96L)*1024*1024&&(!picture||!am.isLowRamDevice()&&Runtime.getRuntime().availableProcessors()>=4);
    }
    private void resetEnhancementWatch(){enhancedDeadline=SystemClock.elapsedRealtime()+12000;enhancedLastFrame=0;enhancedLastProgress=-1;enhancedSampleAt=0;enhancedLastRendered=0;enhancedLastDropped=0;}
    private void checkEnhancement(){
        if(!enhancedPlayer||player==null||!player.getPlayWhenReady())return;
        long now=SystemClock.elapsedRealtime();ExoPlayer p=player;
        if(!enhancementAllowed(pictureSignalMode!=0)&&p.isPlaying()){fallbackOriginal();return;}
        if(p.getPlaybackState()==Player.STATE_BUFFERING){if(now>=enhancedDeadline)fallbackOriginal();return;}
        if(!p.isPlaying())return;
        androidx.media3.exoplayer.DecoderCounters c=p.getVideoDecoderCounters();
        if(c!=null&&p.getVideoSize().width>0){c.ensureUpdated();int rendered=c.renderedOutputBufferCount,dropped=c.droppedBufferCount;
            if(enhancedSampleAt==0){enhancedSampleAt=now;enhancedLastRendered=rendered;enhancedLastDropped=dropped;enhancedLastFrame=now;}
            if(rendered>enhancedLastRendered)enhancedLastFrame=now;
            if(now-enhancedSampleAt>=5000){int good=rendered-enhancedLastRendered,bad=dropped-enhancedLastDropped;if(now-enhancedLastFrame>4500||good+bad>=40&&bad>.2*(good+bad)){fallbackOriginal();return;}enhancedLastRendered=rendered;enhancedLastDropped=dropped;enhancedSampleAt=now;}
        }
        long pos=p.getCurrentPosition();if(pos!=enhancedLastProgress){enhancedLastProgress=pos;enhancedDeadline=now+12000;}else if(now>=enhancedDeadline)fallbackOriginal();
    }
    private void fallbackOriginal(){if(!enhancedPlayer)return;final ExoPlayer affected=player;handler.post(()->{if(enhancedPlayer&&player!=null&&player==affected){replacePrimary(0,0,true);Toast.makeText(this,localized(R.string.signal_fallback),Toast.LENGTH_SHORT).show();}});}
    private void replacePrimary(int audio,int picture,boolean resume){
        if(player==null||playerView==null)return;
        ExoPlayer old=player;MediaItem item=old.getCurrentMediaItem();long position=old.getCurrentPosition();boolean seek=resume&&old.isCurrentMediaItemSeekable()&&!old.isCurrentMediaItemLive();boolean play=old.getPlayWhenReady();
        androidx.media3.common.TrackSelectionParameters tracks=old.getTrackSelectionParameters();cancelRecovery(0);
        player=null;playerView.setPlayer(null);old.release();audioSignalMode=audio;pictureSignalMode=picture;picturePipeline=false;enhancedPlayer=audio!=0||picture!=0;
        try{player=newPlayer(false,audio!=0);if(picture!=0)applySignalPicture(player);}
        catch(RuntimeException failure){if(player!=null)player.release();audioSignalMode=pictureSignalMode=0;picturePipeline=enhancedPlayer=false;player=newPlayer();}
        attachPrimaryListener(player);playerView.setPlayer(player);player.setTrackSelectionParameters(tracks);applyQuality(player,0);selectPane(0);resetEnhancementWatch();
        if(resume&&item!=null){if(seek)player.setMediaItem(item,position);else player.setMediaItem(item);player.prepare();player.setPlayWhenReady(play);watchBuffer(0,player);}
    }
    private GradientDrawable fill(int color,int stroke,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));if(stroke!=0)d.setStroke(dp(2),stroke);return d;}
    private int accentSurface(float amount){int base=org.zapnoria.remote.FormColors.DARK.surface;return Color.rgb(Math.round(Color.red(base)*(1-amount)+Color.red(themeAccent)*amount),Math.round(Color.green(base)*(1-amount)+Color.green(themeAccent)*amount),Math.round(Color.blue(base)*(1-amount)+Color.blue(themeAccent)*amount));}
    private StateListDrawable focusBackground(){StateListDrawable d=new StateListDrawable();d.addState(new int[]{android.R.attr.state_pressed},fill(accentSurface(.30f),themeAccent,9));d.addState(new int[]{android.R.attr.state_focused},fill(accentSurface(.18f),themeAccent,9));d.addState(new int[]{android.R.attr.state_selected},fill(accentSurface(.18f),themeAccent,9));d.addState(new int[]{android.R.attr.state_activated},fill(accentSurface(.18f),themeAccent,9));d.addState(new int[]{},fill(0x401d1d1f,0,9));return d;}
    private Button button(String label,Runnable action){Button b=new Button(this);b.setText(label);b.setTextColor(Color.WHITE);b.setTextSize(television?16:13);b.setAllCaps(false);b.setMinWidth(0);b.setMinimumWidth(0);b.setMinHeight(dp(television?38:44));b.setMinimumHeight(dp(television?38:44));b.setPadding(dp(5),dp(3),dp(5),dp(3));b.setBackground(focusBackground());String glyph=controlGlyph(label);if(glyph!=null){ControlGlyph mark=new ControlGlyph(glyph,Color.WHITE);mark.setBounds(0,0,dp(18),dp(18));b.setContentDescription(label);b.setCompoundDrawables(mark,null,null,null);b.setCompoundDrawablePadding(dp(5));b.setTextSize(television?13:12);b.setMaxLines(1);b.setEllipsize(TextUtils.TruncateAt.END);}b.setFocusable(true);b.setSoundEffectsEnabled(navigationSounds);b.setOnFocusChangeListener((v,f)->{v.animate().cancel();if(motionEnabled())v.animate().scaleX(f?1.035f:1f).scaleY(f?1.035f:1f).setDuration(100).start();else{v.setScaleX(1f);v.setScaleY(1f);}});b.setOnClickListener(v->action.run());return b;}
    private boolean motionEnabled(){return android.os.Build.VERSION.SDK_INT<26||android.animation.ValueAnimator.areAnimatorsEnabled();}
    private void revealPanel(View v,float dx,float dy){v.animate().cancel();v.setVisibility(View.VISIBLE);if(!motionEnabled()){v.setAlpha(1f);v.setTranslationX(0);v.setTranslationY(0);return;}v.setAlpha(.75f);v.setTranslationX(dx);v.setTranslationY(dy);v.animate().alpha(1f).translationX(0).translationY(0).setDuration(190).setInterpolator(new android.view.animation.DecelerateInterpolator()).start();}
    private String controlGlyph(String label){
        if(label.equals(localized(R.string.channels)))return "channels";
        if(label.equals(localized(R.string.previous)))return "previous";
        if(label.equals(localized(R.string.next)))return "next";
        if(label.equals(localized(R.string.play_pause)))return "play";if(label.equals(localized(R.string.view_layout)))return "two";
        if(label.equals(localized(R.string.back)))return "exit";if(label.equals(localized(R.string.about_close)))return "back";
        if(label.equals(localized(R.string.retry)))return "retry";
        if(label.equals(localized(R.string.player_options))||label.equals(localized(R.string.controls)))return "settings";
        if(label.equals(localized(R.string.categories)))return "categories";
        if(label.equals(localized(R.string.find_channel)))return "search";
        if(label.equals(localized(R.string.last_channel)))return "last";
        if(label.equals("2 ×"))return "two";if(label.equals("4 ×"))return "four";if(label.equals("1 ×"))return "one";
        return null;
    }
    private void addControl(LinearLayout row,View b){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(television?56:44),1);p.setMargins(dp(2),dp(2),dp(2),dp(2));row.addView(b,p);}
    private int currentChannel(){return paneChannels.length>selectedPane?paneChannels[selectedPane]:channelIndex;}
    private ExoPlayer activePlayer(){return selectedPane==0?player:extraPlayers.get(selectedPane-1);}
    private void openPlayer(){finishStartup();
        closePlayer();paneChannels=new int[]{channelIndex};previousChannels=new int[]{-1};drawerGroup="";drawerQuery="";selectedPane=0;overlay=new FrameLayout(this);overlay.setBackgroundColor(Color.BLACK);root.addView(overlay,new FrameLayout.LayoutParams(-1,-1));web.setVisibility(View.INVISIBLE);immersive();
        videoStage=new FrameLayout(this);videoStage.addOnLayoutChangeListener((v,l,t,r,b,ol,ot,or,ob)->{if(v==videoStage&&(r-l!=or-ol||b-t!=ob-ot))layoutVideoCells();});overlay.addView(videoStage,new FrameLayout.LayoutParams(-1,-1));signalSingle=true;enhancedPlayer=false;player=newPlayer();handler.removeCallbacks(syncWatch);handler.postDelayed(syncWatch,1000);playerView=new PlayerView(this);playerView.setKeepContentOnPlayerReset(false);playerView.setShutterBackgroundColor(Color.BLACK);playerView.setPlayer(player);playerView.setUseController(false);playerView.setFocusable(true);playerView.setOnClickListener(v->{if(television){selectPane(0);openDrawer();}else{selectPane(0);if(controls.getVisibility()==View.VISIBLE)hideControls.run();else showControls();}});if(!television)attachTouchGestures(playerView);buildGrid(1);
        controls=new LinearLayout(this);controls.setOrientation(LinearLayout.VERTICAL);controls.setPadding(dp(television?12:6),dp(television?10:3),dp(television?12:6),dp(television?8:3));controls.setBackground(glass(0xa01c1c1e,0xd01c1c1e,22));FrameLayout.LayoutParams panel=new FrameLayout.LayoutParams(dockWidth(),-2,Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);panel.bottomMargin=dp(10);overlay.addView(controls,panel);
        LinearLayout info=new LinearLayout(this);dockInfo=info;info.setGravity(Gravity.CENTER_VERTICAL);title=text("",television?20:14);title.setIncludeFontPadding(false);title.setPadding(dp(6),0,dp(4),0);title.setSingleLine(true);title.setEllipsize(TextUtils.TruncateAt.END);status=text(localized(R.string.connecting),television?16:11);status.setTextColor(org.zapnoria.remote.FormColors.DARK.secondaryText);status.setIncludeFontPadding(false);status.setPadding(0,0,dp(6),0);status.setSingleLine(true);status.setMaxWidth(dp(television?240:130));status.setEllipsize(TextUtils.TruncateAt.END);info.addView(title,new LinearLayout.LayoutParams(0,-2,1));info.addView(status,new LinearLayout.LayoutParams(-2,-2));controls.addView(info);
        commandRow=new LinearLayout(this);commandRow.setGravity(Gravity.CENTER_VERTICAL);commandRow.setClipChildren(true);commandRow.setClipToPadding(true);controls.addView(commandRow,new LinearLayout.LayoutParams(-1,dp(television?56:48)));
        if(television){dockHint=text("",16);dockHint.setTextColor(org.zapnoria.remote.FormColors.DARK.secondaryText);dockHint.setGravity(Gravity.CENTER);dockHint.setSingleLine(true);dockHint.setEllipsize(TextUtils.TruncateAt.END);dockHint.setPadding(0,0,0,0);controls.addView(dockHint,new LinearLayout.LayoutParams(-1,dp(24)));}
        Button channelCommand=addDock(localized(R.string.channels),this::openDrawer);
        if(!television)channelCommand.setOnTouchListener(new View.OnTouchListener(){float x,y;boolean cancelled;public boolean onTouch(View v,MotionEvent e){switch(e.getActionMasked()){case MotionEvent.ACTION_DOWN:x=e.getRawX();y=e.getRawY();cancelled=false;return false;case MotionEvent.ACTION_MOVE:if(e.getPointerCount()!=1)cancelled=true;return false;case MotionEvent.ACTION_CANCEL:cancelled=true;return false;case MotionEvent.ACTION_UP:float dy=y-e.getRawY(),dx=e.getRawX()-x;if(!cancelled&&dy>dp(56)&&dy>1.3f*Math.abs(dx)){v.setPressed(false);openDrawer();return true;}return false;default:cancelled=true;return false;}}});
        if(television)addDock(localized(R.string.previous),()->zap(-1));
        playCommand=addDock(localized(R.string.play_pause),()->{ExoPlayer p=activePlayer();if(p.isPlaying())p.pause();else p.play();updatePlayGlyph();showControls();});
        addDock(localized(R.string.next),()->zap(1));
        if(lineup.length()>1&&!isRadioLineup())addDock(localized(R.string.view_layout),this::showViewLayout);
        addDock(localized(R.string.player_options),this::showPlayerOptions);
        addDock(localized(R.string.back),this::closePlayer);
        ImageButton about=new ImageButton(this);dockAbout=about;about.setContentDescription("AIO · "+localized(R.string.about));about.setBackground(dockFocus());about.setStateListAnimator(null);about.setImageAlpha(190);about.setPadding(dp(11),dp(11),dp(11),dp(11));about.setScaleType(ImageView.ScaleType.FIT_CENTER);Drawable mark=getDrawable(R.drawable.aio_signature);if(mark!=null){mark=mark.mutate();mark.setTint(themeAccent);about.setImageDrawable(mark);}about.setOnFocusChangeListener((v,f)->{about.setImageAlpha(f?255:190);if(f)showDockHint(localized(R.string.about));});about.setSoundEffectsEnabled(navigationSounds);about.setOnClickListener(v->showAbout());addDockView(about);about.setLayoutParams(new LinearLayout.LayoutParams(dp(television?56:48),dp(television?56:48)));
        linkDockFocus();
        zapBanner=new LinearLayout(this);zapBanner.setGravity(Gravity.CENTER_VERTICAL);zapBanner.setPadding(dp(10),0,dp(10),0);zapBanner.setBackground(glass(0x801c1c1e,0xc01c1c1e,10));zapName=text("",television?16:14);zapName.setPadding(0,0,dp(7),0);zapName.setSingleLine(true);zapName.setEllipsize(TextUtils.TruncateAt.END);zapState=text("",television?12:11);zapState.setPadding(0,0,0,0);zapState.setSingleLine(true);zapState.setMaxWidth(dp(television?180:110));zapState.setEllipsize(TextUtils.TruncateAt.END);zapState.setTextColor(themeAccent);FrameLayout logoBox=new FrameLayout(this);logoBox.setBackground(fill(0x22d1d1d6,0,7));zapInitials=text("",11);zapInitials.setGravity(Gravity.CENTER);logoBox.addView(zapInitials,new FrameLayout.LayoutParams(-1,-1));zapLogo=new ImageView(this);zapLogo.setScaleType(ImageView.ScaleType.FIT_CENTER);zapLogo.setPadding(dp(2),dp(2),dp(2),dp(2));logoBox.addView(zapLogo,new FrameLayout.LayoutParams(-1,-1));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(40),dp(26));lp.setMarginEnd(dp(8));zapBanner.addView(logoBox,lp);zapBanner.addView(zapName,new LinearLayout.LayoutParams(0,-2,1));zapBanner.addView(zapState,new LinearLayout.LayoutParams(-2,-2));FrameLayout.LayoutParams zp=new FrameLayout.LayoutParams(overlayWidth(television?500:360,10),dp(television?38:34),Gravity.BOTTOM|Gravity.START);zp.setMargins(dp(10),0,dp(10),dp(14));overlay.addView(zapBanner,zp);zapBanner.setVisibility(View.GONE);controls.setVisibility(View.GONE);
        gestureHud=new LinearLayout(this);gestureHud.setOrientation(LinearLayout.VERTICAL);gestureHud.setPadding(dp(14),dp(10),dp(14),dp(10));gestureHud.setBackground(glass(0xa01c1c1e,0xdd1c1c1e,14));gestureText=text("",14);gestureHud.addView(gestureText);gestureProgress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);gestureProgress.setMax(100);gestureProgress.setProgressTintList(android.content.res.ColorStateList.valueOf(themeAccent));gestureProgress.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(0x44ffffff));gestureHud.addView(gestureProgress,new LinearLayout.LayoutParams(-1,dp(8)));FrameLayout.LayoutParams hp=new FrameLayout.LayoutParams(dp(television?240:210),-2,Gravity.TOP|Gravity.CENTER_HORIZONTAL);hp.topMargin=dp(20);overlay.addView(gestureHud,hp);gestureHud.setVisibility(View.GONE);
        attachPrimaryListener(player);
        resizePlaybackChrome();overlay.post(this::resizePlaybackChrome);playerView.requestFocus();selectPane(0);tunePane(0);showZapBanner();showFirstPlaybackHint();
    }
    private void showFirstPlaybackHint(){if(getPreferences(MODE_PRIVATE).getBoolean(television?"hint_tv":"hint_phone",false))return;getPreferences(MODE_PRIVATE).edit().putBoolean(television?"hint_tv":"hint_phone",true).apply();if(overlay==null)return;final FrameLayout host=overlay;TextView hint=text(localized(television?R.string.hint_tv:R.string.hint_phone),television?14:12);hint.setGravity(Gravity.CENTER);hint.setPadding(dp(12),dp(8),dp(12),dp(8));hint.setBackground(glass(0x901c1c1e,0xd01c1c1e,12));FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(overlayWidth(television?640:360,12),-2,Gravity.TOP|Gravity.CENTER_HORIZONTAL);p.topMargin=dp(14);host.addView(hint,p);handler.postDelayed(()->{if(hint.getParent()==host)host.removeView(hint);},4200);}
    private void addDockView(View v){v.setId(View.generateViewId());v.setFocusable(true);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(television?56:48),1);p.setMargins(dp(television?2:0),0,dp(television?2:0),0);commandRow.addView(v,p);}
    private Button addDock(String label,Runnable action){Button b=button(label,action);b.setContentDescription(label);b.setText("");b.setPadding(0,0,0,0);b.setGravity(Gravity.CENTER);b.setMinHeight(0);b.setMinimumHeight(0);b.setMinWidth(0);b.setMinimumWidth(0);b.setTextSize(0);b.setBackground(dockFocus());b.setIncludeFontPadding(false);b.setStateListAnimator(null);b.setCompoundDrawables(null,null,null,null);String glyph=controlGlyph(label);if(glyph!=null){int size=dp(television?28:22);ControlGlyph icon=new ControlGlyph(glyph,Color.WHITE,size);icon.setBounds(0,0,size,size);b.setForegroundGravity(Gravity.CENTER);b.setForeground(icon);}b.setOnFocusChangeListener((v,f)->{v.animate().cancel();v.setScaleX(1f);v.setScaleY(1f);if(f)showDockHint(b.getContentDescription());});b.setSoundEffectsEnabled(navigationSounds);addDockView(b);return b;}
    private void linkDockFocus(){int n=commandRow.getChildCount();for(int i=0;i<n;i++){View v=commandRow.getChildAt(i);v.setNextFocusLeftId(commandRow.getChildAt(Math.max(0,i-1)).getId());v.setNextFocusRightId(commandRow.getChildAt(Math.min(n-1,i+1)).getId());v.setNextFocusUpId(v.getId());v.setNextFocusDownId(v.getId());}}
    private void updatePlayGlyph(){if(playCommand==null||player==null)return;boolean playing=activePlayer().isPlaying();int size=dp(television?28:22);ControlGlyph icon=new ControlGlyph(playing?"pause":"play",Color.WHITE,size);icon.setBounds(0,0,size,size);playCommand.setForegroundGravity(Gravity.CENTER);playCommand.setForeground(icon);playCommand.setContentDescription(localized(playing?R.string.pause_action:R.string.play_action));if(playCommand.hasFocus())showDockHint(playCommand.getContentDescription());}
    private void showDockHint(CharSequence label){if(dockHint!=null)dockHint.setText(label);else if(status!=null)status.setText(label);}
    private void showViewLayout(){handler.removeCallbacks(hideControls);int[] counts=television&&lineup.length()>=4?new int[]{1,2,4}:new int[]{1,2};String[] labels=new String[counts.length];int selected=0;for(int i=0;i<counts.length;i++){labels[i]=localized(counts[i]==1?R.string.single_view:counts[i]==2?R.string.dual_view:R.string.quad_view);if(counts[i]==paneChannels.length)selected=i;}AlertDialog d=new AlertDialog.Builder(this).setTitle(localized(R.string.view_layout)).setSingleChoiceItems(labels,selected,(dlg,i)->{dlg.dismiss();switchGrid(counts[i]);}).setNegativeButton(android.R.string.cancel,null).create();d.setOnDismissListener(x->{if(controls!=null&&controls.getVisibility()==View.VISIBLE)showControls();});showManaged(d);}
    private String channelName(int index){JSONObject c=lineup==null?null:lineup.optJSONObject(index);return c==null?localized(R.string.channel):c.optString("name",localized(R.string.channel));}
    // Keep the primary SurfaceView attached to the same parent throughout MultiView changes.
    // Resizing the cell does not destroy and recreate the decoder's output surface.
    private void buildGrid(int count){
        if(videoStage==null||playerView==null)return;
        while(panes.size()>count){int last=panes.size()-1;FrameLayout cell=panes.remove(last);if(cell.getChildAt(0) instanceof PlayerView)((PlayerView)cell.getChildAt(0)).setPlayer(null);videoStage.removeView(cell);paneLabels.remove(last);}
        for(int i=0;i<count;i++){
            final int slot=i;ExoPlayer target=i==0?player:extraPlayers.get(i-1);
            if(i<panes.size()){
                PlayerView existing=(PlayerView)panes.get(i).getChildAt(0);if(existing.getPlayer()!=target)existing.setPlayer(target);
                paneLabels.get(i).setVisibility(count==1?View.GONE:View.VISIBLE);continue;
            }
            FrameLayout cell=new FrameLayout(this);PlayerView pv=i==0?playerView:new PlayerView(this);pv.setKeepContentOnPlayerReset(false);pv.setShutterBackgroundColor(Color.BLACK);
            if(i>0){pv.setUseController(false);pv.setFocusable(false);pv.setOnClickListener(v->{selectPane(slot);if(television)openDrawer();else showControls();});}
            cell.addView(pv,new FrameLayout.LayoutParams(-1,-1));TextView label=text("",television?16:14);label.setPadding(dp(8),dp(4),dp(8),dp(4));label.setOnClickListener(v->{selectPane(slot);openDrawer();});label.setSingleLine(true);label.setEllipsize(TextUtils.TruncateAt.END);label.setBackgroundColor(0x8a1c1c1e);label.setVisibility(count==1?View.GONE:View.VISIBLE);cell.addView(label,new FrameLayout.LayoutParams(-1,-2,Gravity.TOP));
            panes.add(cell);paneLabels.add(label);videoStage.addView(cell,new FrameLayout.LayoutParams(-1,-1));if(pv.getPlayer()!=target)pv.setPlayer(target);
        }
        layoutVideoCells();selectPane(Math.min(selectedPane,count-1));
    }
    private void layoutVideoCells(){
        if(videoStage==null||panes.isEmpty())return;
        int count=panes.size(),w=videoStage.getWidth(),h=videoStage.getHeight();
        if(w<=0||h<=0){w=root.getWidth();h=root.getHeight();}
        if(w<=0||h<=0)return;
        boolean portrait=!television&&getResources().getConfiguration().orientation==Configuration.ORIENTATION_PORTRAIT;
        int columns=count==1||count==2&&portrait?1:2,rows=(count+columns-1)/columns;
        for(int i=0;i<count;i++){int col=i%columns,row=i/columns,m=count==1?0:dp(2);int x=col*w/columns+m,y=row*h/rows+m,cw=Math.max(1,(col+1)*w/columns-m-x),ch=Math.max(1,(row+1)*h/rows-m-y);
            FrameLayout cell=panes.get(i);FrameLayout.LayoutParams old=(FrameLayout.LayoutParams)cell.getLayoutParams();if(old.width==cw&&old.height==ch&&old.leftMargin==x&&old.topMargin==y&&old.gravity==(Gravity.TOP|Gravity.LEFT))continue;
            FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(cw,ch,Gravity.TOP|Gravity.LEFT);p.leftMargin=x;p.topMargin=y;cell.setLayoutParams(p);
        }
    }
    private void recordFirstFrame(int pane){if(pane==0)reportCast("frame");health[pane].frame(SystemClock.elapsedRealtime());if(tuneStarted[pane]>0){android.util.Log.d("ZapnoriaPerf","first_frame_ms="+(SystemClock.elapsedRealtime()-tuneStarted[pane])+" pane="+pane);tuneStarted[pane]=0;}}
    private void attachTouchGestures(PlayerView view){
        final AudioManager audio=(AudioManager)getSystemService(AUDIO_SERVICE);
        final GestureDetector detector=new GestureDetector(this,new GestureDetector.SimpleOnGestureListener(){
            private float x,y,initialBrightness;private int initialVolume;private boolean moved;private int mode;
            @Override public boolean onDown(MotionEvent e){x=e.getX();y=e.getY();mode=0;moved=false;initialVolume=audio==null?0:audio.getStreamVolume(AudioManager.STREAM_MUSIC);initialBrightness=getWindow().getAttributes().screenBrightness;if(initialBrightness<0)initialBrightness=.5f;return true;}
            @Override public boolean onSingleTapConfirmed(MotionEvent e){if(controls!=null)view.performClick();return true;}
            @Override public boolean onDoubleTap(MotionEvent e){if(player==null)return true;if(activePlayer().isCurrentMediaItemSeekable())seekRelative(e.getX()<view.getWidth()/2f?-10000:10000);else if(lineup!=null&&lineup.length()>1)zap(e.getX()<view.getWidth()/2f?-1:1);return true;}
            @Override public boolean onScroll(MotionEvent first,MotionEvent now,float dx,float dy){if(player==null||first==null||view.getWidth()==0||view.getHeight()==0)return false;float h=now.getX()-x,v=y-now.getY();if(mode==0&&Math.max(Math.abs(h),Math.abs(v))>dp(18)){mode=Math.abs(h)>Math.abs(v)?1:(x<view.getWidth()/2f?2:3);moved=true;}if(mode==2){WindowManager.LayoutParams a=getWindow().getAttributes();a.screenBrightness=Math.max(.04f,Math.min(1f,initialBrightness+v/view.getHeight()));getWindow().setAttributes(a);showGestureHud(localized(R.string.brightness_level),Math.round(a.screenBrightness*100));}else if(mode==3&&audio!=null){int max=audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC);int value=Math.max(0,Math.min(max,initialVolume+Math.round(v/view.getHeight()*max)));audio.setStreamVolume(AudioManager.STREAM_MUSIC,value,0);if(max>0)showGestureHud(localized(R.string.volume_level),Math.round(100f*value/max));}return true;}
            @Override public boolean onFling(MotionEvent first,MotionEvent last,float vx,float vy){if(player==null||first==null||last==null||mode!=1||!moved)return false;float delta=last.getX()-first.getX();if(Math.abs(delta)<dp(55))return false;if(activePlayer().isCurrentMediaItemSeekable())seekRelative(delta>0?15000:-15000);else if(lineup!=null&&lineup.length()>1)zap(delta>0?-1:1);return true;}
        });view.setOnTouchListener((v,event)->{detector.onTouchEvent(event);return true;});
    }
    private void seekRelative(long delta){ExoPlayer p=activePlayer();if(p.isCurrentMediaItemSeekable())p.seekTo(Math.max(0,p.getCurrentPosition()+delta));showControls();}
    private void releaseExtras(){gridEpoch++;for(int i=1;i<4;i++){cancelRecovery(i);recoveryAttempts[i]=0;}java.util.ArrayList<ExoPlayer> retiring=new java.util.ArrayList<>(extraPlayers);extraPlayers.clear();for(FrameLayout cell:panes){if(cell.getChildCount()>0&&cell.getChildAt(0) instanceof PlayerView&&cell.getChildAt(0)!=playerView)((PlayerView)cell.getChildAt(0)).setPlayer(null);}for(ExoPlayer p:retiring)p.release();java.util.Arrays.fill(paneErrors,null);}
    private boolean isRadioLineup(){JSONObject c=lineup==null?null:lineup.optJSONObject(currentChannel());return c!=null&&"radio".equals(c.optString("media"));}
    private void switchGrid(int count){
        if(lineup==null||count>lineup.length()||count==paneChannels.length||(count>1&&isRadioLineup())||(!television&&count>2)||(count!=1&&count!=2&&count!=4))return;int chosen=currentChannel();int oldPrimary=channelIndex;if(count>1&&enhancedPlayer)replacePrimary(0,0,true);releaseExtras();selectedPane=0;paneChannels=new int[count];signalSingle=count==1;previousChannels=new int[count];java.util.Arrays.fill(previousChannels,-1);paneChannels[0]=chosen;channelIndex=chosen;
        for(int i=1;i<count;i++){paneChannels[i]=(chosen+i)%lineup.length();ExoPlayer p=newPlayer(true);p.setTrackSelectionParameters(p.getTrackSelectionParameters().buildUpon().setMaxVideoSize(count==4?640:854,count==4?360:480).setMaxVideoBitrate(count==4?900000:1600000).setForceLowestBitrate(count==4).build());p.setVolume(0f);final int slot=i;p.addListener(new Player.Listener(){@Override public void onRenderedFirstFrame(){if(currentPlayer(slot,p))recordFirstFrame(slot);}@Override public void onPlaybackStateChanged(int state){onPaneState(slot,p,state);}@Override public void onPlayerError(@NonNull PlaybackException e){onPaneError(slot,p,e);}});extraPlayers.add(p);}
        applyQuality(player,0);
        buildGrid(count);selectPane(0);if(oldPrimary!=chosen)tunePane(0);final int epoch=gridEpoch;for(int i=1;i<count;i++){final int slot=i;handler.postDelayed(()->{if(epoch==gridEpoch&&player!=null&&slot<paneChannels.length)tunePane(slot);},220L*i);}updatePaneLabels();hideControls.run();hideZapBanner();
    }
    private void selectPane(int index){if(index<0||index>=paneChannels.length)return;selectedPane=index;JSONObject active=lineup==null?null:lineup.optJSONObject(currentChannel());remoteCurrent=active==null?"":active.optString("id");if(player!=null){player.setVolume(0f);if(index!=0)player.setAudioAttributes(player.getAudioAttributes(),false);}for(int i=0;i<extraPlayers.size();i++){ExoPlayer p=extraPlayers.get(i);p.setVolume(0f);if(index!=i+1)p.setAudioAttributes(p.getAudioAttributes(),false);}if(player!=null){ExoPlayer p=activePlayer();p.setAudioAttributes(p.getAudioAttributes(),true);p.setVolume(1f);}updatePaneLabels();updatePlayGlyph();}
    private void updatePaneLabels(){for(int i=0;i<paneLabels.size();i++){TextView v=paneLabels.get(i);v.setText((i==selectedPane?"●  ":"")+" "+channelName(paneChannels[i])+(paneErrors[i]==null?"":" · "+paneErrors[i]));v.setTextColor(i==selectedPane?themeAccent:Color.WHITE);if(paneChannels.length>1)panes.get(i).setForeground(i==selectedPane?fill(Color.TRANSPARENT,themeAccent,0):null);}if(title!=null){JSONObject c=lineup.optJSONObject(currentChannel());String programme=c==null?"":c.optString("program");title.setText(channelName(currentChannel())+(programme.isEmpty()?"   ·   "+(currentChannel()+1)+" / "+lineup.length():"  ·  "+programme));}}
    private FrameLayout.LayoutParams drawerLayout(){
        if(television){FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(drawerWidth(),-1,Gravity.START);p.setMargins(dp(8),dp(8),dp(8),dp(8));return p;}
        int height=overlay!=null&&overlay.getHeight()>0?overlay.getHeight():getResources().getDisplayMetrics().heightPixels;
        FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(-1,Math.min(height-dp(12),Math.max(dp(180),Math.round(height*.72f))),Gravity.BOTTOM);p.setMargins(dp(8),0,dp(8),dp(8));return p;
    }
    private void openDrawer(){
        if(overlay==null||lineup==null)return;hideZapBanner();handler.removeCallbacks(hideControls);if(controls!=null)controls.setVisibility(View.GONE);if(drawer!=null){revealPanel(drawer,television?-dp(18):0,television?0:dp(24));populateDrawer(drawerGroup);return;}
        drawer=new LinearLayout(this);drawer.setOrientation(LinearLayout.VERTICAL);drawer.setPadding(dp(9),dp(9),dp(9),dp(9));drawer.setBackground(glass(0xb31c1c1e,0xdc1c1c1e,15));FrameLayout.LayoutParams p=drawerLayout();overlay.addView(drawer,p);drawerTitle=text(localized(R.string.channels),television?28:18);drawer.addView(drawerTitle);if(!television){drawerTitle.setGravity(Gravity.CENTER);drawerTitle.setMinHeight(dp(48));drawerTitle.setContentDescription(localized(R.string.about_close));drawerTitle.setOnClickListener(v->closeDrawer());drawerTitle.setOnTouchListener(new View.OnTouchListener(){float down;public boolean onTouch(View v,MotionEvent e){if(e.getActionMasked()==MotionEvent.ACTION_DOWN){down=e.getRawY();return true;}if(e.getActionMasked()==MotionEvent.ACTION_UP){if(e.getRawY()-down>dp(48))closeDrawer();else if(Math.abs(e.getRawY()-down)<dp(12))v.performClick();return true;}return true;}});}LinearLayout bar=new LinearLayout(this);addControl(bar,button(localized(R.string.categories),this::chooseCategory));addControl(bar,button(localized(R.string.controls),()->{closeDrawer();focusControls();}));addControl(bar,button(localized(R.string.about_close),this::closeDrawer));drawer.addView(bar);LinearLayout shortcuts=new LinearLayout(this);addControl(shortcuts,button(localized(R.string.find_channel),this::searchDrawer));addControl(shortcuts,button(localized(R.string.last_channel),this::lastChannel));drawer.addView(shortcuts);channelList=new ListView(this);channelList.setDivider(null);channelList.setItemsCanFocus(false);channelList.setSelector(focusBackground());channelList.setChoiceMode(ListView.CHOICE_MODE_SINGLE);drawer.addView(channelList,new LinearLayout.LayoutParams(-1,0,1));channelList.setOnItemClickListener((parent,v,pos,id)->{if(pos>=0&&pos<drawerIndices.size()){chooseChannel(drawerIndices.get(pos));channelList.setItemChecked(pos,true);channelList.invalidateViews();updatePaneLabels();if(!television){closeDrawer();showZapBanner();}}});populateDrawer(drawerGroup);revealPanel(drawer,television?-dp(18):0,television?0:dp(24));
    }
    private void populateDrawer(String group){drawerGroup=group;drawerIndices.clear();ArrayList<String> names=new ArrayList<>();int selection=0;for(int i=0;i<lineup.length();i++){JSONObject c=lineup.optJSONObject(i);if(c==null||(!group.isEmpty()&&!group.equals(c.optString("group")))||(!drawerQuery.isEmpty()&&!channelName(i).toLowerCase(java.util.Locale.ROOT).contains(drawerQuery)))continue;if(i==currentChannel())selection=drawerIndices.size();drawerIndices.add(i);names.add(String.format(java.util.Locale.ROOT,"%03d   %s",i+1,channelName(i)));}
        channelList.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_list_item_1,names){
            @Override public View getView(int position,View recycled,android.view.ViewGroup parent){
                LinearLayout row;FrameLayout box;TextView initials,label;ImageView image;
                if(recycled instanceof LinearLayout && ((LinearLayout)recycled).getChildCount()==2){
                    row=(LinearLayout)recycled;box=(FrameLayout)row.getChildAt(0);initials=(TextView)box.getChildAt(0);image=(ImageView)box.getChildAt(1);label=(TextView)row.getChildAt(1);
                }else{
                    row=new LinearLayout(MainActivity.this);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(5),0,dp(5),0);row.setMinimumHeight(dp(television?56:48));
                    box=new FrameLayout(MainActivity.this);initials=text("",10);initials.setPadding(0,0,0,0);initials.setGravity(Gravity.CENTER);initials.setTextColor(themeAccent);box.addView(initials,new FrameLayout.LayoutParams(-1,-1));
                    image=new ImageView(MainActivity.this);image.setScaleType(ImageView.ScaleType.FIT_CENTER);box.addView(image,new FrameLayout.LayoutParams(-1,-1));row.addView(box,new LinearLayout.LayoutParams(dp(34),dp(30)));
                    label=text("",television?20:15);label.setMaxLines(1);label.setEllipsize(TextUtils.TruncateAt.END);row.addView(label,new LinearLayout.LayoutParams(0,-2,1));
                }
                int index=drawerIndices.get(position);JSONObject item=lineup.optJSONObject(index);String name=channelName(index);String logo=item==null?"":item.optString("logo");
                initials.setText(name.substring(0,Math.min(2,name.length())).toUpperCase(java.util.Locale.ROOT));initials.setVisibility(View.VISIBLE);image.setImageDrawable(null);
                label.setText(getItem(position));label.setTextColor(index==currentChannel()?themeAccent:Color.WHITE);
                Object token=new Object();image.setTag(token);if(artwork!=null&&!logo.isEmpty())artwork.load(logo,bitmap->{if(bitmap!=null&&image.getTag()==token){image.setImageBitmap(bitmap);initials.setVisibility(View.INVISIBLE);}});
                return row;
            }
        });drawerTitle.setText((paneChannels.length>1?localized(R.string.screen)+" "+(selectedPane+1)+" · ":"")+(group.isEmpty()?localized(R.string.channels)+" · "+names.size():group+" · "+names.size()));channelList.requestFocus();if(!names.isEmpty()){channelList.setSelection(selection);channelList.setItemChecked(selection,true);}}
    private void chooseCategory(){java.util.TreeSet<String> groups=new java.util.TreeSet<>();for(int i=0;i<lineup.length();i++){JSONObject c=lineup.optJSONObject(i);if(c!=null&&!c.optString("group").isEmpty())groups.add(c.optString("group"));}ArrayList<String> options=new ArrayList<>();options.add(localized(R.string.all_channels));options.addAll(groups);showManaged(new AlertDialog.Builder(this).setTitle(localized(R.string.categories)).setItems(options.toArray(new String[0]),(d,i)->populateDrawer(i==0?"":options.get(i))).setNegativeButton(localized(R.string.about_close),null).create());}
    private void searchDrawer(){EditText input=org.zapnoria.remote.FormFields.input(new EditText(this),org.zapnoria.remote.FormColors.DARK);input.setSingleLine(true);input.setText(drawerQuery);input.setHint(localized(R.string.find_channel));showManaged(new AlertDialog.Builder(this).setTitle(localized(R.string.find_channel)).setView(input).setPositiveButton(android.R.string.ok,(d,w)->{drawerQuery=input.getText().toString().trim().toLowerCase(java.util.Locale.ROOT);populateDrawer(drawerGroup);}).setNeutralButton(localized(R.string.all_channels),(d,w)->{drawerQuery="";populateDrawer("");}).setNegativeButton(android.R.string.cancel,null).create());}
    private void chooseChannel(int n){if(lineup==null||n<0||n>=lineup.length()||n==currentChannel())return;previousChannels[selectedPane]=currentChannel();paneChannels[selectedPane]=n;if(selectedPane==0)channelIndex=n;tunePane(selectedPane);if(!drawerOpen())showZapBanner();if(drawerOpen()&&channelList!=null)channelList.invalidateViews();}
    private void lastChannel(){if(previousChannels[selectedPane]>=0){chooseChannel(previousChannels[selectedPane]);if(drawerOpen())populateDrawer(drawerGroup);}}
    private boolean drawerOpen(){return drawer!=null&&drawer.getVisibility()==View.VISIBLE;}
    private void closeDrawer(){if(drawer!=null){drawer.animate().cancel();drawer.setVisibility(View.GONE);}hideControls.run();}
    private void showPlayerOptions(){
        handler.removeCallbacks(hideControls);
        String[] labels={localized(R.string.audio_tracks),localized(R.string.subtitle_tracks),localized(R.string.picture_mode),localized(R.string.playback_speed),localized(R.string.last_channel),localized(R.string.stream_info),localized(R.string.retry),localized(R.string.previous),localized(R.string.back),"−15s","+15s",localized(R.string.quality_profile),localized(R.string.return_live),localized(R.string.signal_picture),localized(R.string.signal_audio),localized(R.string.signal_resync)};
        AlertDialog options=new AlertDialog.Builder(this).setTitle(localized(R.string.player_options)).setItems(labels,(d,w)->{switch(w){case 0:chooseTrack(C.TRACK_TYPE_AUDIO);break;case 1:chooseTrack(C.TRACK_TYPE_TEXT);break;case 2:choosePictureMode();break;case 3:chooseSpeed();break;case 4:lastChannel();break;case 5:showStreamInfo();break;case 6:tune();break;case 7:zap(-1);break;case 8:closePlayer();break;case 9:seekRelative(-15000);break;case 10:seekRelative(15000);break;case 11:chooseQuality();break;case 12:returnLive();break;case 13:chooseSignalPicture();break;case 14:chooseSignalAudio();break;case 15:resyncPlayback(true);break;default:break;}}).setNegativeButton(android.R.string.cancel,null).create();
        options.setOnDismissListener(d->{if(controls!=null&&controls.getVisibility()==View.VISIBLE)showControls();});showManaged(options);
    }
    private void chooseTrack(int type){
        ExoPlayer p=activePlayer();ArrayList<String> names=new ArrayList<>();ArrayList<TrackSelectionOverride> choices=new ArrayList<>();names.add(localized(R.string.automatic));choices.add(null);
        if(type==C.TRACK_TYPE_TEXT){names.add(localized(R.string.off));choices.add(null);}
        for(Tracks.Group g:p.getCurrentTracks().getGroups()){if(g.getType()!=type)continue;for(int i=0;i<g.length;i++){if(!g.isTrackSupported(i))continue;Format f=g.getTrackFormat(i);String label=f.label!=null?f.label:f.language!=null?f.language:localized(R.string.track)+" "+(names.size());if(g.isTrackSelected(i))label="● "+label;names.add(label);choices.add(new TrackSelectionOverride(g.getMediaTrackGroup(),i));}}
        showManaged(new AlertDialog.Builder(this).setTitle(localized(type==C.TRACK_TYPE_AUDIO?R.string.audio_tracks:R.string.subtitle_tracks)).setItems(names.toArray(new String[0]),(d,w)->{TrackSelectionParameters.Builder b=p.getTrackSelectionParameters().buildUpon().clearOverridesOfType(type).setTrackTypeDisabled(type,type==C.TRACK_TYPE_TEXT&&w==1);if(choices.get(w)!=null)b.setOverrideForType(choices.get(w));p.setTrackSelectionParameters(b.build());showControls();}).setNegativeButton(android.R.string.cancel,null).create());
    }
    private PlayerView activeView(){if(selectedPane==0)return playerView;return (PlayerView)panes.get(selectedPane).getChildAt(0);}
    @androidx.media3.common.util.UnstableApi
    private void choosePictureMode(){String[] names={localized(R.string.fit),localized(R.string.fill),localized(R.string.zoom)};int[] modes={androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FIT,androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FILL,androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_ZOOM};showManaged(new AlertDialog.Builder(this).setTitle(localized(R.string.picture_mode)).setItems(names,(d,w)->{activeView().setResizeMode(modes[w]);showControls();}).setNegativeButton(android.R.string.cancel,null).create());}
    private void chooseSpeed(){ExoPlayer p=activePlayer();if(!p.isCurrentMediaItemSeekable()){Toast.makeText(this,localized(R.string.speed_unavailable),Toast.LENGTH_SHORT).show();showControls();return;}float[] speeds={.75f,1f,1.25f,1.5f,2f};String[] names={"0.75×","1×","1.25×","1.5×","2×"};showManaged(new AlertDialog.Builder(this).setTitle(localized(R.string.playback_speed)).setItems(names,(d,w)->{p.setPlaybackSpeed(speeds[w]);showControls();}).setNegativeButton(android.R.string.cancel,null).create());}
    private void chooseSignalAudio(){if(paneChannels.length!=1){Toast.makeText(this,localized(R.string.signal_single),Toast.LENGTH_SHORT).show();return;}String[] choices={localized(R.string.signal_original),localized(R.string.signal_voice),localized(R.string.signal_night)};showManaged(new AlertDialog.Builder(this).setTitle(localized(R.string.signal_audio)).setSingleChoiceItems(choices,audioSignalMode,(d,i)->{d.dismiss();if(i!=0&&!enhancementAllowed(false)){Toast.makeText(this,localized(R.string.signal_resource_guard),Toast.LENGTH_SHORT).show();return;}if(i!=audioSignalMode)replacePrimary(i,pictureSignalMode,true);showControls();}).setNegativeButton(android.R.string.cancel,null).create());}
    private void resyncPlayback(boolean manual){if(player==null)return;ExoPlayer p=manual?activePlayer():player;if(!p.isCurrentMediaItemSeekable()){if(manual)Toast.makeText(this,localized(R.string.live_unavailable),Toast.LENGTH_SHORT).show();return;}long pos=p.getCurrentPosition();p.seekTo(Math.max(0,pos));if(manual)showControls();if(status!=null)status.setText(localized(R.string.signal_resync));android.util.Log.d("ZapnoriaPerf","resync_requested manual="+manual);}
    private void chooseSignalPicture(){if(player==null)return;if(paneChannels.length!=1){Toast.makeText(this,localized(R.string.signal_single),Toast.LENGTH_SHORT).show();return;}String[] choices={localized(R.string.signal_original),localized(R.string.signal_cinema),localized(R.string.signal_dark)};showManaged(new AlertDialog.Builder(this).setTitle(localized(R.string.signal_picture)).setSingleChoiceItems(choices,pictureSignalMode,(d,i)->{d.dismiss();changeSignalPicture(i);showControls();}).setNegativeButton(android.R.string.cancel,null).create());}
    private void applySignalPicture(ExoPlayer p){if(p!=player)return;int mode=paneChannels.length==1?pictureSignalMode:0;if(mode==0&&!picturePipeline)return;java.util.List<Effect> effects=new ArrayList<>();if(mode==1){effects.add(new androidx.media3.effect.Contrast(.10f));effects.add(new androidx.media3.effect.HslAdjustment.Builder().adjustSaturation(5f).build());}else if(mode==2){effects.add(new androidx.media3.effect.Brightness(.045f));effects.add(new androidx.media3.effect.Contrast(-.06f));}p.setVideoEffects(effects);picturePipeline=mode!=0;}
    private void changeSignalPicture(int mode){if(player==null||mode==pictureSignalMode)return;if(mode!=0&&!enhancementAllowed(true)){Toast.makeText(this,localized(R.string.signal_resource_guard),Toast.LENGTH_SHORT).show();return;}replacePrimary(audioSignalMode,mode,true);}
    private int qualityMode(){return Math.max(0,Math.min(2,getPreferences(MODE_PRIVATE).getInt("playback_quality",0)));}
    private void applyQuality(ExoPlayer p,int slot){PlaybackProfile q=PlaybackProfile.of(qualityMode(),paneChannels.length,slot);p.setTrackSelectionParameters(p.getTrackSelectionParameters().buildUpon().setMaxVideoSize(q.width,q.height).setMaxVideoBitrate(q.bitrate).setForceLowestBitrate(q.lowest).build());}
    private void chooseQuality(){String[] names={localized(R.string.automatic),localized(R.string.quality_hd),localized(R.string.quality_saver)};showManaged(new AlertDialog.Builder(this).setTitle(localized(R.string.quality_profile)).setSingleChoiceItems(names,qualityMode(),(d,i)->{getPreferences(MODE_PRIVATE).edit().putInt("playback_quality",i).apply();if(player!=null){applyQuality(player,0);for(int n=0;n<extraPlayers.size();n++)applyQuality(extraPlayers.get(n),n+1);}d.dismiss();showControls();}).setNegativeButton(android.R.string.cancel,null).create());}
    private void returnLive(){if(player==null)return;ExoPlayer p=activePlayer();if(!p.isCurrentMediaItemLive()){Toast.makeText(this,localized(R.string.live_unavailable),Toast.LENGTH_SHORT).show();return;}cancelRecovery(selectedPane);recoveryAttempts[selectedPane]=0;p.seekToDefaultPosition();p.play();showControls();}
    private String durationMetric(long ms){return ms<0?"—":String.format(java.util.Locale.ROOT,"%.1f s",ms/1000.0);}
    private String signalSnapshot(){if(player==null)return "—";ExoPlayer p=activePlayer();PlaybackHealth h=health[selectedPane];VideoSize size=p.getVideoSize();Format fmt=p.getVideoFormat();long offset=p.getCurrentLiveOffset();String state=p.getPlaybackState()==Player.STATE_BUFFERING?localized(R.string.buffering):p.isPlaying()?localized(R.string.ready):p.getPlaybackState()==Player.STATE_ENDED?localized(R.string.ended):"—";
        return channelName(currentChannel())+"\n"+state+" · "+(size.width>0?size.width+" × "+size.height:"—")+"\n\n"+localized(R.string.metric_bitrate)+": "+(fmt!=null&&fmt.bitrate>0?String.format(java.util.Locale.ROOT,"%.2f Mbit/s",fmt.bitrate/1000000.0):"—")+"\n"+localized(R.string.metric_buffer)+": "+durationMetric(Math.max(0,p.getBufferedPosition()-p.getCurrentPosition()))+"\n"+localized(R.string.metric_startup)+": "+durationMetric(h.ready)+"\n"+localized(R.string.metric_first_frame)+": "+durationMetric(h.firstFrame)+"\n"+localized(R.string.metric_stalls)+": "+h.stalls+" · "+durationMetric(h.stallMs(SystemClock.elapsedRealtime()))+"\n"+localized(R.string.metric_retries)+": "+recoveryAttempts[selectedPane]+"/3\n"+localized(R.string.metric_live_offset)+": "+durationMetric(offset==C.TIME_UNSET?-1:Math.max(0,offset))+(paneErrors[selectedPane]==null?"":"\n"+paneErrors[selectedPane]);}
    private void showStreamInfo(){if(player==null)return;handler.removeCallbacks(hideControls);TextView metrics=text(signalSnapshot(),television?16:14);metrics.setPadding(dp(24),dp(16),dp(24),dp(16));metrics.setLineSpacing(dp(3),1f);ScrollView scroll=new ScrollView(this);scroll.addView(metrics);AlertDialog d=new AlertDialog.Builder(this).setTitle(localized(R.string.stream_info)).setView(scroll).setPositiveButton(android.R.string.ok,null).create();
        Runnable refresh=new Runnable(){public void run(){if(!d.isShowing()||player==null)return;metrics.setText(signalSnapshot());handler.postDelayed(this,1000);}};d.setOnDismissListener(x->{handler.removeCallbacks(refresh);showControls();});showManaged(d);handler.post(refresh);}
    private void showAbout(){handler.removeCallbacks(hideControls);AlertDialog credit=org.zapnoria.remote.AboutSurface.create(this,R.drawable.aio_signature,themeAccent,television,"Zacte Player",localized(R.string.about_credits),localized(R.string.about_close));credit.setOnDismissListener(d->showControls());managedDialog=credit;credit.show();}
    private void updateRadioStage(JSONObject c){
        if(radioStage!=null){if(radioStage.getParent() instanceof android.view.ViewGroup)((android.view.ViewGroup)radioStage.getParent()).removeView(radioStage);radioStage=null;}
        radioMotion=null;final int epoch=++radioArtworkEpoch;
        if(c==null||!"radio".equals(c.optString("media"))||panes.isEmpty()||paneChannels.length!=1)return;
        LinearLayout stage=new LinearLayout(this);stage.setOrientation(LinearLayout.VERTICAL);stage.setGravity(Gravity.CENTER);stage.setPadding(dp(24),dp(20),dp(24),dp(60));
        android.graphics.drawable.GradientDrawable bg=new android.graphics.drawable.GradientDrawable();bg.setColor(org.zapnoria.remote.FormColors.DARK.background);stage.setBackground(bg);
        FrameLayout art=new FrameLayout(this);TextView initials=text(c.optString("name").trim().substring(0,Math.min(3,c.optString("name").trim().length())).toUpperCase(java.util.Locale.ROOT),32);initials.setGravity(Gravity.CENTER);initials.setTextColor(themeAccent);art.addView(initials,new FrameLayout.LayoutParams(-1,-1));
        ImageView logo=new ImageView(this);logo.setScaleType(ImageView.ScaleType.FIT_CENTER);art.addView(logo,new FrameLayout.LayoutParams(-1,-1));stage.addView(art,new LinearLayout.LayoutParams(dp(television?124:92),dp(television?124:92)));
        TextView type=text("WEB RADIO",12);type.setGravity(Gravity.CENTER);type.setTextColor(themeAccent);stage.addView(type);
        TextView name=text(c.optString("name"),television?30:24);name.setGravity(Gravity.CENTER);name.setPadding(0,dp(12),0,dp(8));stage.addView(name,new LinearLayout.LayoutParams(-1,-2));
        TextView group=text(c.optString("group"),14);group.setGravity(Gravity.CENTER);stage.addView(group);
        // Decorative playback-state rhythm, not a measured audio waveform.
        radioMotion=new View(this){final android.graphics.Paint ink=new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);@Override protected void onDraw(android.graphics.Canvas canvas){super.onDraw(canvas);boolean moving=player!=null&&player.isPlaying()&&motionEnabled()&&isShown()&&getWindowVisibility()==View.VISIBLE;ink.setColor(org.zapnoria.remote.FormColors.DARK.secondaryText);float center=getHeight()/2f,step=getWidth()/11f;double phase=moving?SystemClock.elapsedRealtime()/360.0:0;for(int i=0;i<9;i++){float height=dp(6)+(moving?(float)(.5+.5*Math.sin(phase+i*.83))*dp(16):dp(2));float x=step*(i+1.5f);canvas.drawRoundRect(x-dp(2),center-height/2,x+dp(2),center+height/2,dp(2),dp(2),ink);}if(moving)postInvalidateDelayed(80);}};radioMotion.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);stage.addView(radioMotion,new LinearLayout.LayoutParams(dp(112),dp(32)));
        stage.setClickable(false);stage.setFocusable(false);panes.get(0).addView(stage,new FrameLayout.LayoutParams(-1,-1));radioStage=stage;
        if(artwork!=null&&!c.optString("logo").isEmpty())artwork.load(c.optString("logo"),bitmap->{if(epoch==radioArtworkEpoch&&radioStage==stage&&bitmap!=null){logo.setImageBitmap(bitmap);initials.setVisibility(View.INVISIBLE);}});
    }
    private void tunePane(int pane){if(player==null||lineup==null)return;cancelRecovery(pane);recoveryAttempts[pane]=0;JSONObject c=lineup.optJSONObject(paneChannels[pane]);if(c==null)return;String u=c.optString("url");if(!allowed(u,true)&&!(selectedLocalMedia!=null&&selectedLocalMedia.toString().equals(u))){if(status!=null)status.setText(localized(R.string.invalid_stream));return;}if(pane==0&&enhancedPlayer)replacePrimary(0,0,false);ExoPlayer p=pane==0?player:extraPlayers.get(pane-1);MediaItem.Builder b=new MediaItem.Builder().setUri(u);String kind=c.optString("kind");if("hls".equals(kind))b.setMimeType(MimeTypes.APPLICATION_M3U8);else if("dash".equals(kind))b.setMimeType(MimeTypes.APPLICATION_MPD);paneErrors[pane]=null;tuneStarted[pane]=SystemClock.elapsedRealtime();health[pane].reset(tuneStarted[pane]);if(pane==0){syncGuard.reset();primaryFrame.set(0);}applyQuality(p,pane);p.setPlaybackSpeed(1f);PlayerView target=(PlayerView)panes.get(pane).getChildAt(0);View shutter=target.findViewById(androidx.media3.ui.R.id.exo_shutter);if(shutter!=null)shutter.setVisibility(View.VISIBLE);p.stop();p.clearMediaItems();p.setMediaItem(b.build());p.prepare();p.play();if(pane==0)updateRadioStage(c);watchBuffer(pane,p);updatePaneLabels();if(pane==selectedPane)remoteCurrent=c.optString("id");if(pane==selectedPane&&!c.optString("id").isEmpty()&&web!=null)web.evaluateJavascript("window.zapNativeTuned && window.zapNativeTuned("+JSONObject.quote(c.optString("id"))+")",null);}
    private boolean currentPlayer(int slot,ExoPlayer p){return p!=null&&player!=null&&slot>=0&&slot<paneChannels.length&&(slot==0?player==p:slot<=extraPlayers.size()&&extraPlayers.get(slot-1)==p);}
    private void cancelRecovery(int slot){if(pendingRecovery[slot]!=null)handler.removeCallbacks(pendingRecovery[slot]);if(stallWatch[slot]!=null)handler.removeCallbacks(stallWatch[slot]);pendingRecovery[slot]=null;stallWatch[slot]=null;}
    private boolean livePane(int slot){if(lineup==null||slot>=paneChannels.length)return false;JSONObject c=lineup.optJSONObject(paneChannels[slot]);if(c==null)return false;String type=c.optString("media");String url=c.optString("url");return selectedLocalMedia==null&&!"movie".equals(type)&&!"series".equals(type)&&(url.startsWith("https://")||url.startsWith("http://")||url.startsWith("rtsp://"));}
    private void watchBuffer(int slot,ExoPlayer p){if(!currentPlayer(slot,p))return;if(stallWatch[slot]!=null)handler.removeCallbacks(stallWatch[slot]);stallWatch[slot]=null;if(!livePane(slot)||!p.getPlayWhenReady()||p.getPlaybackState()!=Player.STATE_BUFFERING||pendingRecovery[slot]!=null||recoveryAttempts[slot]>=3)return;Runnable r=()->{stallWatch[slot]=null;if(currentPlayer(slot,p)&&p.getPlayWhenReady()&&p.getPlaybackState()==Player.STATE_BUFFERING)scheduleRecovery(slot,p,true);};stallWatch[slot]=r;handler.postDelayed(r,20000);}
    private void onPaneState(int slot,ExoPlayer p,int state){if(!currentPlayer(slot,p))return;if(slot==0&&enhancedPlayer&&state==Player.STATE_BUFFERING)enhancedDeadline=SystemClock.elapsedRealtime()+12000;health[slot].state(SystemClock.elapsedRealtime(),state==Player.STATE_READY,state==Player.STATE_BUFFERING,p.getPlayWhenReady());watchBuffer(slot,p);if(state==Player.STATE_READY&&pendingRecovery[slot]==null)paneErrors[slot]=null;else if(state==Player.STATE_BUFFERING&&pendingRecovery[slot]==null)paneErrors[slot]=localized(R.string.buffering);updatePaneLabels();if(slot==selectedPane&&status!=null){String msg=state==Player.STATE_BUFFERING?localized(R.string.buffering):state==Player.STATE_READY?localized(R.string.ready):state==Player.STATE_ENDED?localized(R.string.ended):localized(R.string.connecting);status.setText(msg);if(zapState!=null)zapState.setText(msg);}}
    private void onPaneError(int slot,ExoPlayer p,PlaybackException e){if(!currentPlayer(slot,p))return;if(slot==0&&enhancedPlayer){fallbackOriginal();return;}if(slot==0)reportCast("failed");paneErrors[slot]=e.getErrorCodeName();updatePaneLabels();android.util.Log.w("ZapnoriaPerf","pane="+slot+" error="+e.getErrorCodeName());if(slot==selectedPane&&status!=null)status.setText(localized(R.string.stream_error)+e.getErrorCodeName());if(livePane(slot)&&p.getPlayWhenReady()&&recoveryAttempts[slot]<3&&PlaybackRecovery.retryable(e.errorCode))scheduleRecovery(slot,p,e.errorCode==PlaybackException.ERROR_CODE_BEHIND_LIVE_WINDOW);else if(slot==selectedPane){showControls();handler.removeCallbacks(hideControls);}}
    private void scheduleRecovery(int slot,ExoPlayer p,boolean resetLive){if(!currentPlayer(slot,p)||pendingRecovery[slot]!=null||recoveryAttempts[slot]>=3)return;cancelRecovery(slot);int attempt=++recoveryAttempts[slot];paneErrors[slot]=localized(R.string.reconnecting)+" "+attempt+"/3";updatePaneLabels();if(slot==selectedPane&&status!=null){status.setText(paneErrors[slot]);if(zapState!=null)zapState.setText(paneErrors[slot]);}
        Runnable r=()->{pendingRecovery[slot]=null;if(!currentPlayer(slot,p)||!p.getPlayWhenReady())return;if(p.getPlaybackState()==Player.STATE_READY)return;if(resetLive){p.stop();p.seekToDefaultPosition();}p.prepare();p.play();watchBuffer(slot,p);};pendingRecovery[slot]=r;handler.postDelayed(r,PlaybackRecovery.delayMs(attempt));}
    private void showZapBanner(){if(zapBanner==null||drawerOpen())return;if(controls!=null&&controls.getVisibility()==View.VISIBLE&&controls.hasFocus())return;if(controls!=null)controls.setVisibility(View.GONE);zapName.setText(String.format(java.util.Locale.ROOT,"%03d  %s",currentChannel()+1,channelName(currentChannel())));refreshZapArtwork();zapState.setText((paneChannels.length>1?(selectedPane+1)+" / "+paneChannels.length+" · ":"")+(paneErrors[selectedPane]!=null?paneErrors[selectedPane]:localized(activePlayer().getPlaybackState()==Player.STATE_READY?R.string.ready:R.string.connecting)));revealPanel(zapBanner,0,dp(5));handler.removeCallbacks(hideZap);handler.postDelayed(hideZap,2100);}
    private void refreshZapArtwork(){if(zapLogo==null||lineup==null)return;JSONObject c=lineup.optJSONObject(currentChannel());String name=channelName(currentChannel()).trim();zapInitials.setText(name.substring(0,Math.min(3,name.length())).toUpperCase(java.util.Locale.ROOT));zapInitials.setVisibility(View.VISIBLE);zapLogo.setImageDrawable(null);final int epoch=++logoEpoch;final ImageView target=zapLogo;if(c!=null&&artwork!=null)artwork.load(c.optString("logo"),bitmap->{if(epoch==logoEpoch&&zapLogo==target&&bitmap!=null){target.setImageBitmap(bitmap);zapInitials.setVisibility(View.INVISIBLE);}});}
    private void tune(){tunePane(selectedPane);if(!drawerOpen())showZapBanner();}
    private void zap(int step){if(lineup!=null&&lineup.length()>0)chooseChannel(RemoteNavigation.wrap(currentChannel(),step,lineup.length()));}
    private void showControls(){if(controls==null||drawerOpen())return;updatePlayGlyph();hideZapBanner();if(controls.getVisibility()!=View.VISIBLE)revealPanel(controls,0,dp(12));handler.removeCallbacks(hideControls);handler.postDelayed(hideControls,10000);}
    private void focusControls(){showControls();if(commandRow!=null&&commandRow.getChildCount()>0)commandRow.getChildAt(0).requestFocus();}
    private void closePlayer(){radioArtworkEpoch++;radioStage=null;castProbeSerial++;reportCast("cancelled");trackedCastId=null;trackedCastServer=null;remoteCurrent="";handler.removeCallbacks(syncWatch);syncGuard.reset();primaryFrame.set(0);for(int i=0;i<4;i++){cancelRecovery(i);recoveryAttempts[i]=0;}handler.removeCallbacks(hideControls);handler.removeCallbacks(hideZap);handler.removeCallbacks(hideGesture);logoEpoch++;handler.removeCallbacks(commitDigits);channelDigits.setLength(0);java.util.Arrays.fill(tuneStarted,0L);if(!television){WindowManager.LayoutParams a=getWindow().getAttributes();a.screenBrightness=-1;getWindow().setAttributes(a);}ExoPlayer retiring=player;player=null;if(playerView!=null)playerView.setPlayer(null);releaseExtras();if(retiring!=null)retiring.release();pictureSignalMode=0;audioSignalMode=0;picturePipeline=false;enhancedPlayer=false;if(overlay!=null){root.removeView(overlay);overlay=null;}controls=null;commandRow=null;dockInfo=null;dockHint=null;radioMotion=null;dockAbout=null;playCommand=null;zapBanner=null;zapName=null;zapState=null;zapLogo=null;zapInitials=null;gestureHud=null;gestureText=null;gestureProgress=null;title=null;status=null;playerView=null;videoStage=null;drawer=null;channelList=null;drawerTitle=null;panes.clear();paneLabels.clear();selectedPane=0;if(web!=null){web.setVisibility(View.VISIBLE);web.requestFocus();immersive();web.evaluateJavascript("window.zapTVFocus && window.zapTVFocus()",null);}}
    private boolean playerBack(){if(overlay==null)return false;if(drawerOpen()){closeDrawer();return true;}if(controls!=null&&controls.getVisibility()==View.VISIBLE){hideControls.run();return true;}if(paneChannels.length>1){switchGrid(1);return true;}closePlayer();return true;}
    @Override public boolean dispatchKeyEvent(KeyEvent ev){
        if(overlay!=null&&ev.getAction()==KeyEvent.ACTION_DOWN){int k=ev.getKeyCode();if(k==KeyEvent.KEYCODE_VOLUME_UP||k==KeyEvent.KEYCODE_VOLUME_DOWN||k==KeyEvent.KEYCODE_VOLUME_MUTE){boolean handled=super.dispatchKeyEvent(ev);handler.postDelayed(this::showVolumeHud,80);return handled;}boolean center=k==KeyEvent.KEYCODE_DPAD_CENTER||k==KeyEvent.KEYCODE_ENTER||k==KeyEvent.KEYCODE_NUMPAD_ENTER;
            if(k==KeyEvent.KEYCODE_BACK)return playerBack();
            if(k==KeyEvent.KEYCODE_CHANNEL_UP||k==KeyEvent.KEYCODE_PAGE_UP){if(ev.getRepeatCount()==0)zap(1);return true;}
            if(k==KeyEvent.KEYCODE_CHANNEL_DOWN||k==KeyEvent.KEYCODE_PAGE_DOWN){if(ev.getRepeatCount()==0)zap(-1);return true;}
            if(k==KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE){ExoPlayer p=activePlayer();if(p.isPlaying())p.pause();else p.play();showControls();return true;}
            if(k==KeyEvent.KEYCODE_MEDIA_FAST_FORWARD){seekRelative(15000);return true;}if(k==KeyEvent.KEYCODE_MEDIA_REWIND){seekRelative(-15000);return true;}if(k==KeyEvent.KEYCODE_MEDIA_PLAY){activePlayer().play();return true;}if(k==KeyEvent.KEYCODE_MEDIA_PAUSE){activePlayer().pause();return true;}
            if(k==KeyEvent.KEYCODE_LAST_CHANNEL){lastChannel();return true;}if(k==KeyEvent.KEYCODE_INFO){focusControls();return true;}if(k==KeyEvent.KEYCODE_MEDIA_NEXT){zap(1);return true;}if(k==KeyEvent.KEYCODE_MEDIA_PREVIOUS){zap(-1);return true;}if(k==KeyEvent.KEYCODE_PROG_RED){switchGrid(1);return true;}if(k==KeyEvent.KEYCODE_PROG_GREEN){switchGrid(2);return true;}if(k==KeyEvent.KEYCODE_PROG_YELLOW&&television){switchGrid(4);return true;}if(k==KeyEvent.KEYCODE_PROG_BLUE){focusControls();return true;}if(television&&!drawerOpen()&&k>=KeyEvent.KEYCODE_0&&k<=KeyEvent.KEYCODE_9){if(ev.getRepeatCount()==0){if(channelDigits.length()>=5)channelDigits.setLength(0);channelDigits.append(k-KeyEvent.KEYCODE_0);showControls();if(status!=null)status.setText("# "+channelDigits);handler.removeCallbacks(commitDigits);handler.postDelayed(commitDigits,750);}return true;}if(center&&channelDigits.length()>0){handler.removeCallbacks(commitDigits);commitDigits.run();return true;}if(k==KeyEvent.KEYCODE_MENU||k==KeyEvent.KEYCODE_GUIDE){if(drawerOpen())closeDrawer();else openDrawer();return true;}
            if(drawerOpen()){if(k==KeyEvent.KEYCODE_DPAD_RIGHT&&channelList.hasFocus()){closeDrawer();return true;}if(center&&channelList.hasFocus()){int pos=channelList.getSelectedItemPosition();if(pos>=0&&pos<drawerIndices.size()){chooseChannel(drawerIndices.get(pos));channelList.setItemChecked(pos,true);return true;}}return super.dispatchKeyEvent(ev);}
            if(controls!=null&&controls.getVisibility()==View.VISIBLE&&controls.hasFocus()){handler.removeCallbacks(hideControls);handler.postDelayed(hideControls,15000);return super.dispatchKeyEvent(ev);}
            if(center){if(ev.getRepeatCount()==0)openDrawer();return true;}
            if(paneChannels.length>1&&(k==KeyEvent.KEYCODE_DPAD_LEFT||k==KeyEvent.KEYCODE_DPAD_RIGHT||k==KeyEvent.KEYCODE_DPAD_UP||k==KeyEvent.KEYCODE_DPAD_DOWN)){selectPane(RemoteNavigation.move(selectedPane,paneChannels.length,k==KeyEvent.KEYCODE_DPAD_LEFT?-1:k==KeyEvent.KEYCODE_DPAD_RIGHT?1:0,k==KeyEvent.KEYCODE_DPAD_UP?-1:k==KeyEvent.KEYCODE_DPAD_DOWN?1:0));return true;}
            if(k==KeyEvent.KEYCODE_DPAD_LEFT){openDrawer();return true;}if(k==KeyEvent.KEYCODE_DPAD_RIGHT){focusControls();return true;}
            if(k==KeyEvent.KEYCODE_DPAD_UP){if(ev.getRepeatCount()==0)zap(1);return true;}if(k==KeyEvent.KEYCODE_DPAD_DOWN){if(ev.getRepeatCount()==0)zap(-1);return true;}
        }else if(television&&overlay==null&&web!=null&&ev.getAction()==KeyEvent.ACTION_DOWN){int k=ev.getKeyCode();String direction=k==KeyEvent.KEYCODE_DPAD_LEFT?"ArrowLeft":k==KeyEvent.KEYCODE_DPAD_RIGHT?"ArrowRight":k==KeyEvent.KEYCODE_DPAD_UP?"ArrowUp":k==KeyEvent.KEYCODE_DPAD_DOWN?"ArrowDown":null;if(direction!=null){web.evaluateJavascript("window.zapRemoteKey && window.zapRemoteKey("+JSONObject.quote(direction)+")",r->{if(!"true".equals(r))web.dispatchKeyEvent(ev);});return true;}if(k==KeyEvent.KEYCODE_DPAD_CENTER||k==KeyEvent.KEYCODE_ENTER){web.evaluateJavascript("window.zapRemoteKey && window.zapRemoteKey('Enter')",r->{if(!"true".equals(r))web.dispatchKeyEvent(ev);});return true;}}return super.dispatchKeyEvent(ev);
    }
    @Override public void onBackPressed(){if(playerBack())return;web.evaluateJavascript("window.zapBack && window.zapBack()",r->{if(!"true".equals(r))finish();});}
    @Override protected void onStop(){super.onStop();handler.removeCallbacks(connectWatch);handler.removeCallbacks(syncWatch);stopCompanion();for(int i=0;i<4;i++)cancelRecovery(i);if(player!=null)player.pause();for(ExoPlayer p:extraPlayers)p.pause();}
    @Override public void onConfigurationChanged(@NonNull Configuration configuration){super.onConfigurationChanged(configuration);if(overlay!=null)overlay.post(this::resizePlaybackChrome);if(overlay!=null&&videoStage!=null)videoStage.post(this::layoutVideoCells);if(drawerOpen()&&drawer.getLayoutParams() instanceof FrameLayout.LayoutParams){drawer.setLayoutParams(drawerLayout());}}
    @Override protected void onDestroy(){handler.removeCallbacks(connectWatch);handler.removeCallbacks(startupTimeout);finishStartup();trustedPage=false;stopCompanion();closePlayer();if(artwork!=null)artwork.close();network.shutdownNow();if(web!=null){web.removeJavascriptInterface("ZapnoriaNative");web.destroy();web=null;}super.onDestroy();}
}
