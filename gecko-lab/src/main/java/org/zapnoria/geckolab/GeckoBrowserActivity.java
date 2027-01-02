/* SPDX-License-Identifier: Apache-2.0 */
package org.zapnoria.geckolab;
import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.content.res.Configuration;
import android.animation.ValueAnimator;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.provider.Settings;
import android.view.*;
import android.view.inputmethod.*;
import android.widget.*;
import android.text.InputType;
import org.json.JSONObject;
import org.mozilla.geckoview.*;
import java.net.URI;
import java.util.List;
import org.zapnoria.remote.PairingCode;
import java.util.concurrent.*;

/** Bounded Gecko tab sessions. Media evidence is never carried across tab switches. */
public final class GeckoBrowserActivity extends Activity {
 private GeckoSession session;private WebExtension auditor;private GeckoRuntime runtime;private WebExtension.Port networkPort;private boolean networkReady,networkActive;private int networkSerial,adNetworkBlocks;
 private static final int MAX_TABS=8;
 private static final class Tab {final GeckoSession session;String page="about:blank";boolean back,forward,pinned,home=true,desktop,cosmetic=true,failed;String requestedPage,loadingPage;boolean pageLoaded;GeckoSession.SessionState savedState;String savedPage;MediaSession mediaSession;String errorAddress,errorMessage;Tab(GeckoSession s,boolean d){session=s;desktop=d;}}
 private BrowserLibrary library;
 private final java.util.ArrayList<Tab> tabs=new java.util.ArrayList<>();private Tab activeTab;private Button tabButton;private final java.util.Map<Integer,GeckoSession> auditSessions=new java.util.HashMap<>();private GeckoView view;private EditText address;private TextView status;
 private LinearLayout root,toolbar,actions;private ProgressBar bar;private Button back,forward;
 private FixtureServer fixture;private boolean closed,desktop,initialized,canBack,canForward,pinned;
 private String page="about:blank";private int observed,redirects,errors,proofs,matched,unknownMedia;private long localPresenceAt;private String localPresenceKind="none";private long lastProof;private int contentReady,playerUpdates;private String lastPlayerState="none";private int blockedNavigations,blockedPopups;private long lastLocalPlayback,referenceProof,lastMatchedProof,directProof;private long fixtureStarted,firstResponse,firstPlayback,firstMatch;private String directPage;private final PublicMediaInventory publicMedia=new PublicMediaInventory(),probeMedia=new PublicMediaInventory(),detectedMedia=new PublicMediaInventory(60000),manifestMedia=new PublicMediaInventory(60000);private int safeTop,safeBottom,safeLeft,safeRight;
 private final Handler ui=new Handler(Looper.getMainLooper());
 private boolean fr,television;
 private NativeMediaPanel nativePanel;private String pendingShared;private AlertDialog linkDialog;private EditText linkInput;private int searchEngine=1,blockedTrackers,cosmeticHidden;private boolean nativeMediaPlaying;private long lastShieldPulse;private Button shield;private int palette;private boolean showDiagnostics=true,inFullscreen;private ImageButton brand;private Button go;private final java.util.ArrayList<Button> buttons=new java.util.ArrayList<>();
 private FrameLayout viewport;private ScrollView pageFailure;private TextView failureText,failureBrand,failureHelp;private ImageView failureIcon;private Button failureRetry;private String failedAddress;private ScrollView home;private TextView homeTitle,homeLead,homeKicker,castState;private Button homeOpen,homeCast;private Button homeSettings;private final java.util.Map<Button,String> iconButtons=new java.util.LinkedHashMap<>();private TextView homeReference;
 private final ExecutorService castWorker=Executors.newSingleThreadExecutor();
 private volatile boolean cancelCast;private boolean castBusy;private PairingCode receiver;private BrowserReceivers screens;private AlertDialog scanDialog;private com.journeyapps.barcodescanner.BarcodeView scanView;private String scanMedia;private boolean scanPending;private org.zapnoria.remote.ConnectDiscovery screenDiscovery;
 private static int themeIndex(int n){return n==4||n==6?n:0;}
 private org.zapnoria.remote.FormColors form(){return palette==4?org.zapnoria.remote.FormColors.LIGHT:palette==6?org.zapnoria.remote.FormColors.INTERMEDIATE:org.zapnoria.remote.FormColors.DARK;}
 private String tr(String french,String english){return fr?french:english;}
 private int dp(int x){return (int)(x*getResources().getDisplayMetrics().density+.5f);}
 private Button button(String text,String desc,Runnable work){Button v=new Button(this);v.setText(text);v.setAllCaps(false);v.setContentDescription(desc);v.setMinWidth(0);v.setMinimumWidth(0);v.setPadding(dp(8),0,dp(8),0);v.setOnClickListener(w->work.run());v.setFocusable(true);buttons.add(v);return v;}
 private Button iconButton(String icon,String desc,Runnable work){Button v=button("",desc,work);iconButtons.put(v,icon);return v;}
 private boolean lightMode(){return palette==4||palette==6;}
 private void add(LinearLayout row,Button b){row.addView(b,new LinearLayout.LayoutParams(0,dp(48),1));}
 @Override public void onCreate(Bundle state){
  super.onCreate(state);television=BuildConfig.BROWSER_TV;screens=new BrowserReceivers(this);String lang=getPreferences(MODE_PRIVATE).getString("language","system");fr="fr".equals(lang)||("system".equals(lang)&&"fr".equals(getResources().getConfiguration().getLocales().get(0).getLanguage()));
  desktop=getPreferences(MODE_PRIVATE).getBoolean("desktop",false);
  android.content.SharedPreferences prefs=getPreferences(MODE_PRIVATE);searchEngine=SearchRouter.safeIndex(prefs.getInt("searchEngine",1));library=new BrowserLibrary(prefs.getString("favorites",""),prefs.getString("history",""),prefs.getBoolean("historyEnabled",false));
  palette=themeIndex(getPreferences(MODE_PRIVATE).getInt("palette",0));showDiagnostics=getPreferences(MODE_PRIVATE).getBoolean("diagnostics",false);
  if(Build.VERSION.SDK_INT>=30)getWindow().setDecorFitsSystemWindows(false);
  root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(0xff1c1c1e);
  toolbar=new LinearLayout(this);toolbar.setGravity(Gravity.CENTER_VERTICAL);toolbar.setPadding(dp(8),dp(6),dp(8),dp(6));
  brand=new ImageButton(this);brand.setImageResource(R.drawable.zacte_icon);brand.setScaleType(ImageView.ScaleType.FIT_CENTER);brand.setPadding(dp(8),dp(8),dp(8),dp(8));brand.setBackgroundColor(Color.TRANSPARENT);brand.setContentDescription(tr("Accueil Zacte","Zacte home"));brand.setOnClickListener(v->showHome());toolbar.addView(brand,new LinearLayout.LayoutParams(dp(48),dp(48)));
  address=new EditText(this);address.setSingleLine(true);address.setTextColor(Color.WHITE);address.setHintTextColor(0xffc7c7cc);address.setHint(tr("Rechercher avec ","Search with ")+SearchRouter.NAMES[searchEngine]);address.setTextSize(15);address.setPadding(dp(12),0,dp(12),0);address.setSelectAllOnFocus(true);address.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_URI);address.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
  toolbar.addView(address,new LinearLayout.LayoutParams(0,dp(50),1));go=iconButton("arrow",tr("Ouvrir","Go"),()->open(address.getText().toString()));toolbar.addView(go,new LinearLayout.LayoutParams(dp(48),dp(50)));shield=iconButton("shield",tr("Protections du site","Site protections"),this::protectionMenu);toolbar.addView(shield,new LinearLayout.LayoutParams(dp(48),dp(50)));
  address.setOnEditorActionListener((v,id,event)->{if(id==EditorInfo.IME_ACTION_GO||id==EditorInfo.IME_ACTION_SEARCH||(event!=null&&event.getKeyCode()==KeyEvent.KEYCODE_ENTER&&event.getAction()==KeyEvent.ACTION_UP)){open(address.getText().toString());return true;}return false;});
  root.addView(toolbar);bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(100);bar.setVisibility(View.GONE);root.addView(bar,new LinearLayout.LayoutParams(-1,dp(3)));
  viewport=new FrameLayout(this);view=new RefreshGeckoView(this,this::canPullRefresh,this::reloadCurrent);view.setTag("gecko_browser_view");viewport.addView(view,new FrameLayout.LayoutParams(-1,-1));root.addView(viewport,new LinearLayout.LayoutParams(-1,0,1));buildHome();buildFailurePanel();
  status=new TextView(this);status.setTextColor(0xffd1d1d6);status.setTextSize(12);status.setPadding(dp(12),dp(8),dp(12),dp(8));status.setMaxLines(2);status.setOnClickListener(v->mediaDetails());status.setContentDescription(tr("État des médias et protections","Media and protection status"));root.addView(status);
  actions=new LinearLayout(this);actions.setBaselineAligned(false);actions.setGravity(Gravity.CENTER_VERTICAL);back=iconButton("back",tr("Retour","Back"),()->{if(canBack)session.goBack();});forward=iconButton("forward",tr("Suivant","Forward"),()->{if(canForward)session.goForward();});back.setEnabled(false);forward.setEnabled(false);
  add(actions,back);add(actions,forward);add(actions,iconButton("reload",tr("Actualiser","Reload"),this::reloadCurrent));add(actions,iconButton("cast",tr("Médias et diffusion","Media and casting"),this::mediaDetails));tabButton=button("1",tr("Onglets","Tabs"),this::tabsMenu);tabButton.setGravity(Gravity.CENTER);tabButton.setIncludeFontPadding(false);tabButton.setPadding(0,0,0,0);add(actions,tabButton);add(actions,iconButton("menu",tr("Options","Options"),this::menu));actions.setPadding(dp(8),dp(4),dp(8),dp(6));root.addView(actions);setContentView(root);installInsets();applyAppearance();if(television)homeOpen.requestFocus();if(state==null)org.zapnoria.remote.BrandStartup.show(this);
  try{
   runtime=BrowserRuntime.get(this);
   activeTab=createTab();tabs.add(activeTab);session=activeTab.session;view.setSession(session);runtime.getWebExtensionController().setTabActive(session,true);updateTabButton();
   runtime.getWebExtensionController().ensureBuiltIn("resource://android/assets/browser-audit/","gecko-browser@zapnoria.org").accept(ext->{
    if(closed)return;
    auditor=ext;bindAuditor(session);
    ext.setMessageDelegate(new WebExtension.MessageDelegate(){
     @Override public void onConnect(WebExtension.Port port){
      if(closed||port.sender.session!=null||!"zapnoria_browser".equals(port.name)){port.disconnect();return;}
      if(networkPort!=null&&networkPort!=port)networkPort.disconnect();
      networkPort=port;networkReady=false;networkActive=false;
      port.setDelegate(new WebExtension.PortDelegate(){
       @Override public void onPortMessage(Object message,WebExtension.Port source){
        if(closed||source!=networkPort||!(message instanceof JSONObject))return;
        JSONObject m=(JSONObject)message;if(!"network-status".equals(m.optString("kind"))||m.optInt("serial",-1)!=networkSerial)return;
        networkReady=m.optBoolean("ready");networkActive=networkReady&&m.optBoolean("active");
       }
       @Override public void onDisconnect(WebExtension.Port source){if(source==networkPort){networkPort=null;networkReady=networkActive=false;}}
      });sendNetworkConfig();
     }
     @Override public GeckoResult<Object> onMessage(String name,Object message,WebExtension.MessageSender sender){
      if(!closed&&"zapnoria_browser".equals(name)&&sender.session==null&&message instanceof JSONObject){JSONObject m=(JSONObject)message;runOnUiThread(()->{if(!closed&&auditSessions.get(m.optInt("tabId",-1))==session)record(m);});}return null;
     }
    },"zapnoria_browser");
    // A newly opened session already starts blank. Do not enqueue a blank navigation that can race the first requested page.
    initialized=true;status.setText(tr("GeckoView prêt · saisir une adresse","GeckoView ready · enter an address"));offerPendingShare();
   },e->{if(!closed)status.setText(tr("Échec de l'analyseur : ","Auditor failed: ")+e.getClass().getSimpleName());});
  }catch(Exception e){status.setText(tr("Échec du moteur : ","Engine failed: ")+e.getClass().getSimpleName());}
  ui.postDelayed(refresh,1000);if(receiveSharedIntent(getIntent()))setIntent(new Intent(this,GeckoBrowserActivity.class));
 }
 @Override protected void onNewIntent(Intent intent){super.onNewIntent(intent);receiveSharedIntent(intent);}
 boolean receiveSharedIntent(Intent intent){
  if(intent==null||!Intent.ACTION_SEND.equals(intent.getAction())||!"text/plain".equals(intent.getType()))return false;
  String url;try{url=SharedMediaInput.address(intent.getCharSequenceExtra(Intent.EXTRA_TEXT));}catch(RuntimeException e){url=null;}
  if(url==null){Toast.makeText(this,tr("Partagez une adresse HTTPS directe, sans identifiant privé.","Share a direct HTTPS address without private credentials."),Toast.LENGTH_SHORT).show();return false;}
  pendingShared=url;offerPendingShare();return true;
 }
 private void offerPendingShare(){
  if(!initialized||closed||pendingShared==null||linkDialog!=null)return;
  String url=pendingShared;pendingShared=null;
  if(nativePanel!=null){dialogBuilder().setTitle(tr("Ouvrir le lien partagé ?","Open shared link?")).setMessage(tr("La lecture actuelle sera fermée.","Current playback will close.")).setPositiveButton(tr("Continuer","Continue"),(d,i)->{if(nativePanel!=null)nativePanel.close();isolatedLinkDialog(url);}).setNegativeButton(android.R.string.cancel,null).show();}else isolatedLinkDialog(url);
 }
 boolean sharedLinkVisible(String expected){return linkDialog!=null&&linkDialog.isShowing()&&linkInput!=null&&expected.contentEquals(linkInput.getText());}
 void closeSharedLink(){if(linkDialog!=null)linkDialog.dismiss();}

 private Tab createTab(){
  GeckoSessionSettings cfg=new GeckoSessionSettings.Builder().userAgentMode(desktop?GeckoSessionSettings.USER_AGENT_MODE_DESKTOP:GeckoSessionSettings.USER_AGENT_MODE_MOBILE).viewportMode(desktop?GeckoSessionSettings.VIEWPORT_MODE_DESKTOP:GeckoSessionSettings.VIEWPORT_MODE_MOBILE).useTrackingProtection(true).build();
  GeckoSession target=new GeckoSession(cfg);Tab tab=new Tab(target,desktop);
  target.setNavigationDelegate(new GeckoSession.NavigationDelegate(){
   @Override public GeckoResult<AllowOrDeny> onLoadRequest(GeckoSession s,LoadRequest req){
    boolean guard=tab==activeTab?pinned:tab.pinned;String current=tab==activeTab?page:tab.page;
    boolean allow=allowed(req.uri)&&(!guard||sameHost(current,req.uri)||req.hasUserGesture);
    if(!allow&&tab==activeTab){blockedNavigations++;pulseShield();}
    return GeckoResult.fromValue(allow?AllowOrDeny.ALLOW:AllowOrDeny.DENY);
   }
   @Override public GeckoResult<GeckoSession> onNewSession(GeckoSession s,String uri){if(tab==activeTab){blockedPopups++;pulseShield();}return null;}
   @Override public void onLocationChange(GeckoSession s,String url,List<GeckoSession.PermissionDelegate.ContentPermission> perms,Boolean gesture){
    if(url==null||!allowed(url))return;
    tab.page=url;if(!"about:blank".equals(url))tab.home=false;
    if(tab==activeTab){if(!url.equals(page)){publicMedia.clear();probeMedia.clear();detectedMedia.clear();manifestMedia.clear();directProof=0;directPage=null;}if(!"about:blank".equals(url))home.setVisibility(View.GONE);if(library.visit(url))saveLibrary();page=url;if(!address.hasFocus())address.setText(url.equals("about:blank")?"":url);}
   }
   @Override public GeckoResult<String> onLoadError(GeckoSession s,String uri,WebRequestError error){
    if(!closed&&tabs.contains(tab)&&(java.util.Objects.equals(uri,tab.loadingPage)||java.util.Objects.equals(uri,tab.requestedPage)||java.util.Objects.equals(uri,tab.page))){
     tab.errorAddress=uri;tab.errorMessage=loadErrorMessage(error);tab.pageLoaded=false;if(tab==activeTab)showPageFailure(uri,tab.errorMessage);
    }
    // Halt the failed load rather than allowing a branded engine error page.
    return GeckoResult.fromValue(null);
   }
   @Override public void onCanGoBack(GeckoSession s,boolean value){tab.back=value;if(tab==activeTab){canBack=value;back.setEnabled(value);}}
   @Override public void onCanGoForward(GeckoSession s,boolean value){tab.forward=value;if(tab==activeTab){canForward=value;forward.setEnabled(value);}}
  });
  target.setContentBlockingDelegate(new ContentBlocking.Delegate(){@Override public void onContentBlocked(GeckoSession s,ContentBlocking.BlockEvent e){if(tab==activeTab){blockedTrackers++;pulseShield();}}});
  target.setMediaSessionDelegate(new MediaSession.Delegate(){
   @Override public void onActivated(GeckoSession s,MediaSession media){tab.mediaSession=media;}
   @Override public void onDeactivated(GeckoSession s,MediaSession media){if(tab.mediaSession==media)tab.mediaSession=null;}
   @Override public void onPlay(GeckoSession s,MediaSession media){if(tab==activeTab){nativeMediaPlaying=true;updateMediaStatus();}}
   @Override public void onPause(GeckoSession s,MediaSession media){if(tab==activeTab){nativeMediaPlaying=false;updateMediaStatus();}}
  });
  target.setProgressDelegate(new GeckoSession.ProgressDelegate(){
   @Override public void onSessionStateChange(GeckoSession s,GeckoSession.SessionState state){if(!tab.failed&&tab.pageLoaded){tab.savedState=state;tab.savedPage=tab.page;}}
   @Override public void onPageStart(GeckoSession s,String url){if(tab.failed)return;tab.loadingPage=url;tab.pageLoaded=false;tab.errorAddress=null;tab.errorMessage=null;if(tab==activeTab){hidePageFailure();bar.setVisibility(View.VISIBLE);}}
   @Override public void onPageStop(GeckoSession s,boolean success){if(tab.failed)return;tab.pageLoaded=success;if(success){tab.requestedPage=null;tab.errorAddress=null;tab.errorMessage=null;}else if(tab.errorMessage==null){tab.errorAddress=tab.loadingPage;tab.errorMessage=tr("La page ne répond pas. Vérifiez votre connexion, puis réessayez.","The page is not responding. Check your connection and try again.");}if(tab==activeTab){bar.setVisibility(View.GONE);if(!success&&!homeVisible())showPageFailure(tab.errorAddress,tab.errorMessage);}}
   @Override public void onProgressChange(GeckoSession s,int progress){if(tab==activeTab){bar.setProgress(progress);bar.setVisibility(progress<100?View.VISIBLE:View.GONE);}}
  });
  target.setContentDelegate(new GeckoSession.ContentDelegate(){
   @Override public void onCrash(GeckoSession s){contentLost(tab);}
   @Override public void onKill(GeckoSession s){contentLost(tab);}
   @Override public void onFullScreen(GeckoSession s,boolean full){if(tab!=activeTab)return;toolbar.setVisibility(full?View.GONE:View.VISIBLE);actions.setVisibility(full?View.GONE:View.VISIBLE);inFullscreen=full;status.setVisibility(full||!showDiagnostics?View.GONE:View.VISIBLE);}
  });
  target.setPermissionDelegate(new GeckoSession.PermissionDelegate(){
   @Override public GeckoResult<Integer> onContentPermissionRequest(GeckoSession s,ContentPermission perm){
    boolean allow=perm.permission==PERMISSION_AUTOPLAY_INAUDIBLE&&(https(perm.uri)||(fixture!=null&&fixture.ownsOrigin(perm.uri)));
    return GeckoResult.fromValue(allow?ContentPermission.VALUE_ALLOW:ContentPermission.VALUE_DENY);
   }
  });
  if(auditor!=null)bindAuditor(target);target.open(runtime);return tab;
 }
 private void updateTabButton(){if(tabButton!=null){tabButton.setText(Integer.toString(tabs.size()));tabButton.setContentDescription(tr("Onglets ouverts : ","Open tabs: ")+tabs.size());}}
 boolean newTab(){
  if(!initialized||inFullscreen||nativePanel!=null)return false;
  if(tabs.size()>=MAX_TABS){Toast.makeText(this,tr("Limite de huit onglets","Eight-tab limit"),Toast.LENGTH_SHORT).show();return false;}
  try{Tab next=createTab();tabs.add(next);selectTab(tabs.size()-1);return true;}catch(Exception e){Toast.makeText(this,tr("Impossible d’ouvrir un onglet","Could not open tab"),Toast.LENGTH_SHORT).show();return false;}
 }
 void selectTab(int index){
  if(index<0||index>=tabs.size()||inFullscreen||nativePanel!=null)return;Tab next=tabs.get(index);if(next==activeTab)return;
  if(activeTab!=null){activeTab.page=page;activeTab.back=canBack;activeTab.forward=canForward;activeTab.pinned=pinned;activeTab.desktop=desktop;activeTab.home=homeVisible();}
  GeckoSession previous=view.releaseSession();if(previous!=null){runtime.getWebExtensionController().setTabActive(previous,false);previous.setActive(false);}
  activeTab=next;session=next.session;reset();page=next.page;canBack=next.back;canForward=next.forward;pinned=next.pinned;desktop=next.desktop;
  hidePageFailure();view.setSession(session);session.setActive(true);runtime.getWebExtensionController().setTabActive(session,true);
  address.clearFocus();address.setText("about:blank".equals(page)?"":page);home.setVisibility(next.home?View.VISIBLE:View.GONE);back.setEnabled(canBack);forward.setEnabled(canForward);bar.setVisibility(View.GONE);status.setText(mediaSummary());updateTabButton();if(next.failed)showPageFailure(page,tr("L’onglet a été interrompu. Réessayez.","The tab stopped. Try again."));else if(!next.home&&next.errorMessage!=null)showPageFailure(next.errorAddress,next.errorMessage);
 }
 void closeCurrentTab(){
  if(!initialized||inFullscreen||activeTab==null||nativePanel!=null)return;
  Tab old=activeTab;int index=tabs.indexOf(old);
  if(tabs.size()==1){if(!newTab())return;}else selectTab(index==0?1:index-1);
  if(activeTab==old)return;
  auditSessions.entrySet().removeIf(e->e.getValue()==old.session);tabs.remove(old);old.session.close();updateTabButton();
 }
 int tabCount(){return tabs.size();}
 GeckoSession currentTabSession(){return session;}
 String currentTabPage(){return page;}
 int currentMatched(){return matched;}
 private void tabsMenu(){showTabs();}
 AlertDialog showTabs(){
  if(!initialized)return null;LinearLayout body=sheetBody();final AlertDialog[] ref={null};heading(body,tr("Onglets","Tabs"),tabs.size()+" / "+MAX_TABS,()->ref[0].dismiss());
  for(int i=0;i<tabs.size();i++){final int index=i;Tab tab=tabs.get(i);String url=tab==activeTab?page:tab.page;String host;try{host=new URI(url).getHost();}catch(Exception ex){host=null;}
   menuRow(body,"globe",host==null?tr("Nouvel onglet","New tab"):host,tab==activeTab?tr("Onglet actif","Active tab"):null,()->{ref[0].dismiss();selectTab(index);});}
  menuRow(body,"arrow",tr("Nouvel onglet","New tab"),null,()->{ref[0].dismiss();newTab();});
  menuRow(body,"close",tr("Fermer l’onglet actif","Close active tab"),null,()->{ref[0].dismiss();closeCurrentTab();});ref[0]=sheet(body,true);return ref[0];
 }
 private void bindAuditor(GeckoSession target){
  target.getWebExtensionController().setMessageDelegate(auditor,new WebExtension.MessageDelegate(){
   @Override public GeckoResult<Object> onMessage(String name,Object message,WebExtension.MessageSender sender){
    if(closed||sender.session!=target||!"zapnoria_tab".equals(name)||!(message instanceof JSONObject))return null;
    JSONObject m=(JSONObject)message;int id=m.optInt("tabId",-1);
    if("cosmetic-policy".equals(m.optString("kind"))){for(Tab t:tabs)if(t.session==target)return GeckoResult.fromValue((Object)t.cosmetic);return GeckoResult.fromValue((Object)false);}
    if("cosmetic-hidden".equals(m.optString("kind"))){if(target==session){int count=Math.max(0,Math.min(2048,m.optInt("count",0)));if(count>0){cosmeticHidden=Math.min(1000000,cosmeticHidden+count);pulseShield();}}return null;}
    if("manifest-candidate".equals(m.optString("kind"))){
     if(target==session&&activeTab!=null&&!activeTab.failed&&m.optBoolean("progress")){
      String source=m.optString("source","");
      boolean controlled=fixture!=null&&source.equals(fixture.streamUrl("dash"));
      if(controlled||BrowserCast.validTransfer(source))manifestMedia.observeDetected(page,source,SystemClock.elapsedRealtime(),controlled);
     }
     return null;
    }
    if("media-candidate".equals(m.optString("kind"))){
     // The WebExtension message is bound to this actual GeckoSession, not a global tab ID.
     // Local in-memory candidate only; opening Player is always an explicit user action.
     if(target==session&&activeTab!=null&&!activeTab.failed&&m.optBoolean("progress")){
      String source=m.optString("source","");
      boolean controlled=fixture!=null&&fixture.ownsOrigin(source)&&(source.indexOf('?')<0||source.equals(fixture.temporaryMediaUrl()));
      if(controlled||BrowserCast.validTransfer(source)){
       detectedMedia.observeDetected(page,source,SystemClock.elapsedRealtime(),controlled);
       localPresenceAt=SystemClock.elapsedRealtime();localPresenceKind=m.optString("category","video");updateMediaStatus();
      }
     }
     return null;
    }
    if("local-presence".equals(m.optString("kind"))){
     if(target==session&&activeTab!=null&&!activeTab.failed&&m.optBoolean("progress")){String category=m.optString("category");if("audio".equals(category)||"video".equals(category)||"restricted".equals(category)){localPresenceAt=SystemClock.elapsedRealtime();localPresenceKind=category;updateMediaStatus();}}
     return null;
    }
    if("bind".equals(m.optString("kind"))&&id>=0){
     // Bind only from a native-authenticated content-script session.
     auditSessions.entrySet().removeIf(e->e.getValue()==target&&e.getKey()!=id);
     GeckoSession existing=auditSessions.get(id);
     if(existing==null||existing==target)auditSessions.put(id,target);
    }
    return null;
   }
  },"zapnoria_tab");
 }
 private TextView homeText(String text,int size,boolean bold){
  TextView t=new TextView(this);t.setText(text);t.setTextSize(size);if(bold)t.setTypeface(android.graphics.Typeface.create("sans-serif-medium",android.graphics.Typeface.NORMAL));return t;
 }
 private void buildHome(){
  home=new ScrollView(this);home.setFillViewport(true);home.setTag("zacte_home");
  LinearLayout content=new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);content.setGravity(Gravity.TOP);content.setPadding(dp(24),dp(36),dp(24),dp(24));home.addView(content,new ScrollView.LayoutParams(-1,-2));
  LinearLayout identity=new LinearLayout(this);identity.setGravity(Gravity.CENTER_VERTICAL);
  ImageView logo=new ImageView(this);logo.setImageResource(R.drawable.zacte_icon);logo.setContentDescription("Zacte");identity.addView(logo,new LinearLayout.LayoutParams(dp(48),dp(48)));
  homeKicker=homeText("Zacte",30,true);homeKicker.setPadding(dp(12),0,0,0);identity.addView(homeKicker);content.addView(identity);
  homeTitle=homeText(tr("Votre Web, à votre rythme.","Your web, at your pace."),24,true);homeTitle.setPadding(0,dp(22),0,dp(6));content.addView(homeTitle);
  homeLead=homeText(tr("Rechercher, naviguer ou retrouver vos médias.","Search, browse or return to your media."),14,false);homeLead.setPadding(0,0,0,dp(20));content.addView(homeLead);
  homeOpen=button(tr("Rechercher sur le Web","Search the web"),tr("Saisir une recherche ou adresse","Enter a search or address"),()->{address.requestFocus();((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).showSoftInput(address,InputMethodManager.SHOW_IMPLICIT);});
  content.addView(homeOpen,new LinearLayout.LayoutParams(-1,dp(52)));
  LinearLayout shortcuts=new LinearLayout(this);shortcuts.setPadding(0,dp(16),0,dp(12));shortcuts.setGravity(Gravity.CENTER_VERTICAL);
  Button sample=button(tr("Lecteur","Player"),tr("Ouvrir un média dans Zacte","Open media in Zacte"),this::isolatedLinkDialog);
  homeCast=button(tr("Diffuser","Cast"),tr("Diffuser un lien média choisi","Send a chosen media link"),this::castLinkDialog);
  Button prefs=button(tr("Réglages","Settings"),tr("Réglages du navigateur","Browser settings"),this::menu);homeSettings=prefs;
  homeOpen.setId(View.generateViewId());sample.setId(View.generateViewId());homeCast.setId(View.generateViewId());prefs.setId(View.generateViewId());
  homeOpen.setNextFocusDownId(sample.getId());sample.setNextFocusUpId(homeOpen.getId());sample.setNextFocusRightId(homeCast.getId());homeCast.setNextFocusLeftId(sample.getId());homeCast.setNextFocusRightId(prefs.getId());homeCast.setNextFocusUpId(homeOpen.getId());prefs.setNextFocusLeftId(homeCast.getId());prefs.setNextFocusUpId(homeOpen.getId());
  for(Button v:new Button[]{sample,homeCast,prefs}){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(52),1);lp.setMargins(dp(3),0,dp(3),0);shortcuts.addView(v,lp);}
  content.addView(shortcuts);
  LinearLayout libraryRow=new LinearLayout(this);libraryRow.setGravity(Gravity.CENTER_VERTICAL);
  Button favorites=button(tr("Favoris","Favorites"),tr("Vos favoris locaux","Your local favorites"),()->libraryDialog(false));
  Button history=button(tr("Historique","History"),tr("Votre historique local","Your local history"),()->libraryDialog(true));
  for(Button v:new Button[]{favorites,history}){LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(48),1);lp.setMargins(dp(3),0,dp(3),0);libraryRow.addView(v,lp);}content.addView(libraryRow);
  homeReference=homeText(tr("THE RIGHT TO ZAP.   ·   AIO","THE RIGHT TO ZAP.   ·   AIO"),11,false);homeReference.setPadding(0,dp(20),0,dp(12));homeReference.setOnClickListener(v->showAbout());homeReference.setContentDescription(tr("À propos de Zacte et AIO","About Zacte and AIO"));homeReference.setMinHeight(dp(48));content.addView(homeReference);
  castState=homeText("",13,false);content.addView(castState);
  viewport.addView(home,new FrameLayout.LayoutParams(-1,-1));
 }
 private void showHome(){hidePageFailure();if(home!=null){home.setVisibility(View.VISIBLE);address.clearFocus();if(activeTab!=null)activeTab.home=true;if(television&&homeOpen!=null)homeOpen.requestFocus();}}
 boolean homeVisible(){return home!=null&&home.getVisibility()==View.VISIBLE;}
 boolean televisionMode(){return television;}
 boolean tvHomeSearchFocused(){return homeOpen!=null&&homeOpen.hasFocus();}
 boolean tvHomeSettingsFocused(){return homeSettings!=null&&homeSettings.hasFocus();}
 void tvTestReturnHome(){showHome();}
 private void buildFailurePanel(){
  pageFailure=new ScrollView(this);pageFailure.setFillViewport(true);
  LinearLayout content=new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);content.setGravity(Gravity.CENTER);content.setPadding(dp(28),dp(24),dp(28),dp(24));pageFailure.addView(content,new ScrollView.LayoutParams(-1,-2));
  ImageView logo=new ImageView(this);logo.setImageResource(R.drawable.zacte_icon);logo.setContentDescription("Zacte");content.addView(logo,new LinearLayout.LayoutParams(dp(48),dp(48)));
  failureBrand=homeText("Zacte Browser",16,true);failureBrand.setGravity(Gravity.CENTER);failureBrand.setPadding(0,dp(8),0,dp(16));content.addView(failureBrand);
  failureIcon=new ImageView(this);failureIcon.setImageDrawable(new ChromeIcon("reload",green(),dp(40)));failureIcon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);content.addView(failureIcon,new LinearLayout.LayoutParams(dp(44),dp(44)));
  failureText=homeText("",22,true);failureText.setGravity(Gravity.CENTER);failureText.setPadding(0,dp(12),0,dp(8));content.addView(failureText,new LinearLayout.LayoutParams(-1,-2));
  failureHelp=homeText("",14,false);failureHelp.setGravity(Gravity.CENTER);failureHelp.setPadding(0,0,0,dp(20));content.addView(failureHelp,new LinearLayout.LayoutParams(-1,-2));
  failureRetry=button(tr("Recharger la page","Reload page"),tr("Recharger la page","Reload page"),this::reloadCurrent);content.addView(failureRetry,new LinearLayout.LayoutParams(-2,dp(48)));
  Button start=button(tr("Retour à l’accueil","Back to home"),tr("Retour à l’accueil","Back to home"),this::showHome);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,dp(48));lp.topMargin=dp(8);content.addView(start,lp);
  viewport.addView(pageFailure,new FrameLayout.LayoutParams(-1,-1));pageFailure.setVisibility(View.GONE);
 }
 private String loadErrorMessage(WebRequestError e){
  if(e.category==WebRequestError.ERROR_CATEGORY_SECURITY||e.category==WebRequestError.ERROR_CATEGORY_SAFEBROWSING)return tr("Cette connexion n’est pas sûre. Zacte Browser a arrêté le chargement pour vous protéger.","This connection is not safe. Zacte Browser stopped loading to protect you.");
  if(e.code==WebRequestError.ERROR_UNKNOWN_HOST)return tr("Site introuvable. Vérifiez l’adresse ou votre connexion.","Site not found. Check the address or your connection.");
  if(e.category==WebRequestError.ERROR_CATEGORY_NETWORK||e.category==WebRequestError.ERROR_CATEGORY_PROXY)return tr("Connexion impossible. Vérifiez votre réseau et réessayez.","Unable to connect. Check your network and try again.");
  return tr("Impossible d’afficher cette page. Réessayez ou revenez à l’accueil.","Unable to display this page. Try again or return home.");
 }
 private void hidePageFailure(){if(pageFailure!=null)pageFailure.setVisibility(View.GONE);failedAddress=null;}
 private void showPageFailure(String url,String message){
  if(closed||pageFailure==null)return;failedAddress=url!=null&&allowed(url)?url:page;boolean interrupted=activeTab!=null&&activeTab.failed;failureText.setText(interrupted?tr("Votre onglet a été interrompu","Your tab was interrupted"):message);failureHelp.setText(interrupted?tr("Votre adresse est conservée. Vous pouvez restaurer la page sans fermer vos autres onglets.","Your address is kept. You can restore the page without closing your other tabs."):tr("Vous pouvez réessayer ou revenir à l’accueil. Vos autres onglets restent ouverts.","You can retry or return home. Your other tabs remain open."));failureRetry.setText(interrupted?tr("Restaurer la page","Restore page"):tr("Recharger la page","Reload page"));bar.setVisibility(View.GONE);pageFailure.setVisibility(View.VISIBLE);pageFailure.bringToFront();if(television)failureRetry.requestFocus();
 }
 private void contentLost(Tab tab){
  if(closed||!tabs.contains(tab))return;tab.failed=true;tab.mediaSession=null;
  if(tab==activeTab){reset();inFullscreen=false;toolbar.setVisibility(View.VISIBLE);actions.setVisibility(View.VISIBLE);showPageFailure(page,tr("L’onglet a été interrompu. Réessayez.","The tab stopped. Try again."));}
 }
 private void recoverTab(String retry){recoverTab(retry,false);}
 private void recoverTab(String retry,boolean fromPlayer){
  Tab old=activeTab;int index=tabs.indexOf(old);if(index<0)return;
  Tab replacement;
  try{replacement=createTab();replacement.cosmetic=old.cosmetic;replacement.desktop=old.desktop;
   replacement.session.getSettings().setUserAgentMode(old.desktop?GeckoSessionSettings.USER_AGENT_MODE_DESKTOP:GeckoSessionSettings.USER_AGENT_MODE_MOBILE);
   replacement.session.getSettings().setViewportMode(old.desktop?GeckoSessionSettings.VIEWPORT_MODE_DESKTOP:GeckoSessionSettings.VIEWPORT_MODE_MOBILE);
  }catch(RuntimeException ex){showPageFailure(retry,tr("Moteur indisponible","Engine unavailable"));return;}
  // Retire the old session before activating the replacement. Late callbacks
  // from the retired tab cannot affect the new one.
  try{
   view.releaseSession();auditSessions.entrySet().removeIf(e->e.getValue()==old.session);
   tabs.set(index,replacement);activeTab=replacement;session=replacement.session;
   if(old.session.isOpen()){try{runtime.getWebExtensionController().setTabActive(old.session,false);old.session.setActive(false);}catch(RuntimeException ignored){}try{old.session.close();}catch(RuntimeException ignored){}}
   reset();page="about:blank";canBack=canForward=pinned=false;desktop=replacement.desktop;back.setEnabled(false);forward.setEnabled(false);
   view.setSession(session);session.setActive(true);runtime.getWebExtensionController().setTabActive(session,true);updateTabButton();
   hidePageFailure();if(allowed(retry)&&!"about:blank".equals(retry)){home.setVisibility(View.GONE);address.clearFocus();address.setText(retry);if(fromPlayer&&old.savedState!=null&&retry.equals(old.savedPage)){replacement.requestedPage=retry;replacement.session.restoreState(old.savedState);}else navigate(retry);}else showHome();
  }catch(RuntimeException ex){replacement.failed=true;showPageFailure(retry,tr("Moteur indisponible","Engine unavailable"));}
 }
 private void navigate(String url){if(activeTab==null||session==null)return;activeTab.requestedPage=url;activeTab.pageLoaded=false;session.loadUri(url);}
 boolean recoveryPageLoaded(){return activeTab!=null&&activeTab.pageLoaded&&!failureVisible()&&fixture!=null&&page.equals(fixture.url());}
 int fixturePageRequests(){return fixture==null?0:fixture.pageRequests.get();}
 private boolean canPullRefresh(){return initialized&&!closed&&activeTab!=null&&!activeTab.failed&&!homeVisible()&&!failureVisible()&&!inFullscreen&&nativePanel==null&&!localPlaying()&&!localPresenceFresh()&&!nativeMediaPlaying&&bar.getVisibility()!=View.VISIBLE;}
 private void cancelPullRefresh(){if(view instanceof RefreshGeckoView)((RefreshGeckoView)view).cancelRefresh();}
 private void reloadCurrent(){
  if(!initialized||activeTab==null)return;String retry=failedAddress!=null?failedAddress:page;boolean failed=activeTab.failed||!session.isOpen();
  if(failed){recoverTab(retry);return;}boolean retryError=failedAddress!=null;hidePageFailure();pinned=false;reset();if(allowed(retry)&&!"about:blank".equals(retry)){home.setVisibility(View.GONE);if(retryError)navigate(retry);else{activeTab.requestedPage=retry;activeTab.pageLoaded=false;session.reload();}}else showHome();
 }
 boolean failureVisible(){return pageFailure!=null&&pageFailure.getVisibility()==View.VISIBLE;}
 void simulateInterruptedTab(){contentLost(activeTab);}
 void retryInterruptedTab(){reloadCurrent();}
 private void installInsets(){
  if(Build.VERSION.SDK_INT<30){root.setFitsSystemWindows(true);return;}
  root.setOnApplyWindowInsetsListener((v,insets)->{
   android.graphics.Insets safe=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout()|WindowInsets.Type.ime());
   safeTop=safe.top;safeBottom=safe.bottom;safeLeft=safe.left;safeRight=safe.right;
   v.setPadding(safeLeft,safeTop,safeRight,safeBottom);return WindowInsets.CONSUMED;
  });root.requestApplyInsets();
 }
 boolean controlsInSafeArea(){
  if(!root.isLaidOut()||!toolbar.isLaidOut()||!actions.isLaidOut())return false;
  return toolbar.getTop()>=root.getPaddingTop()&&actions.getBottom()<=root.getHeight()-root.getPaddingBottom()
   &&toolbar.getLeft()>=root.getPaddingLeft()&&actions.getRight()<=root.getWidth()-root.getPaddingRight()
   &&go.getHeight()>=dp(48)&&allActionsVisible();
 }
 private boolean allActionsVisible(){
  for(int i=0;i<actions.getChildCount();i++){View child=actions.getChildAt(i);Rect visible=new Rect();if(child.getHeight()<dp(48)||child.getWidth()<dp(48)||!child.getGlobalVisibleRect(visible)||visible.width()!=child.getWidth()||visible.height()!=child.getHeight())return false;}
  return true;
 }
 String insetEvidence(){return "safe="+safeLeft+","+safeTop+","+safeRight+","+safeBottom+" root="+root.getWidth()+"x"+root.getHeight()+" toolbar="+toolbar.getTop()+" bottom="+actions.getBottom();}
 private static boolean https(String raw){try{URI u=new URI(raw);return "https".equalsIgnoreCase(u.getScheme())&&u.getHost()!=null&&u.getRawUserInfo()==null;}catch(Exception e){return false;}}
 private boolean allowed(String uri){return "about:blank".equals(uri)||https(uri)||(fixture!=null&&fixture.ownsOrigin(uri));}
 private static boolean sameHost(String a,String b){try{return java.util.Objects.equals(new URI(a).getHost(),new URI(b).getHost());}catch(Exception e){return false;}}
 private void open(String raw){
  if(!initialized)return;String u=SearchRouter.resolve(raw,searchEngine);if(u==null){Toast.makeText(this,tr("Adresse ou recherche invalide","Invalid address or search"),Toast.LENGTH_SHORT).show();return;}
  if(activeTab.failed||!session.isOpen()){recoverTab(u);return;}hidePageFailure();pinned=false;reset();home.setVisibility(View.GONE);address.clearFocus();((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(address.getWindowToken(),0);navigate(u);
 }
 void startFixture(){
  if(!initialized)return;
  try{if(fixture!=null)fixture.close();fixture=new FixtureServer(this,"mp4");home.setVisibility(View.GONE);pinned=false;reset();fixtureStarted=SystemClock.elapsedRealtime();navigate(fixture.url());}
  catch(Exception e){status.setText(tr("Test local indisponible","Local test unavailable"));}
 }
 void startRefreshFixture(boolean veto){
  try{if(fixture!=null)fixture.close();fixture=new FixtureServer(this,"mp4");home.setVisibility(View.GONE);pinned=false;reset();navigate(fixture.url()+(veto?"refresh-veto":"refresh"));}
  catch(java.io.IOException e){throw new IllegalStateException(e);}
 }
 int refreshFixtureRequests(){return fixture==null?0:fixture.refreshRequests.get();}
 boolean refreshFixtureReady(){return fixture!=null&&page.startsWith(fixture.url()+"refresh")&&fixture.refreshRequests.get()>0&&canPullRefresh();}
 boolean testReady(){return initialized;}
 void startMseFixture(){
  if(!initialized)return;
  try{if(fixture!=null)fixture.close();fixture=new FixtureServer(this,"mp4");home.setVisibility(View.GONE);pinned=false;reset();navigate(fixture.mseUrl());}catch(java.io.IOException e){throw new IllegalStateException(e);}
 }
 boolean mseFixtureDetected(){return fixture!=null&&page.equals(fixture.mseUrl())&&manifestMedia.sources(page,SystemClock.elapsedRealtime()).contains(fixture.streamUrl("dash"))&&fixture.manifests.get()>0&&fixture.payloads.get()>0;}
 void openMseDetectedFixture(){if(mseFixtureDetected())openIsolated(fixture.streamUrl("dash"),true);}
 void startLocalOnlyFixture(){
  try{if(fixture!=null)fixture.close();fixture=new FixtureServer(this,"mp4");home.setVisibility(View.GONE);pinned=false;reset();fixtureStarted=SystemClock.elapsedRealtime();navigate(fixture.localOnlyUrl());}catch(java.io.IOException e){throw new IllegalStateException(e);}
 }
 boolean localOnlyFixturePassed(){return fixture!=null&&fixture.mediaCount()>0&&page.equals(fixture.localOnlyUrl())&&observed>0&&localPlaying()&&matched==0&&!ownedReferenceReady()&&!directAddressReady();}
 boolean fixturePassed(){return fixture!=null&&fixture.mediaCount()>0&&fixture.redirectCount()>0&&fixture.errorCount()>0&&matched>0&&proofs>0;}
 private long fixtureDelay(long event){return fixtureStarted>0&&event>=fixtureStarted?event-fixtureStarted:-1;}
 String fixtureTiming(String scenario){return scenario+"\t"+fixtureDelay(firstResponse)+"\t"+fixtureDelay(firstPlayback)+"\t"+fixtureDelay(firstMatch);}
 boolean fixtureTimingPassed(boolean exact){
  long playback=fixtureDelay(firstPlayback),match=fixtureDelay(firstMatch);
  return playback>=0&&playback<=30000&&(exact?match>=playback&&match<=30000:match==-1);
 }
 String fixtureEvidence(){return "initialized="+initialized+" pageLoaded="+(activeTab!=null&&activeTab.pageLoaded)+" failureVisible="+failureVisible()+" sessionOpen="+(session!=null&&session.isOpen())+" topRequests="+(fixture==null?0:fixture.pageRequests.get())+" observed="+observed+" redirects="+redirects+" errors="+errors+" proofs="+proofs+" matched="+matched+" detected="+detectedSourceCount()+" contentReady="+contentReady+" playerUpdates="+playerUpdates+" lastPlayer="+lastPlayerState+" serverMedia="+(fixture==null?0:fixture.mediaCount())+" serverRedirects="+(fixture==null?0:fixture.redirectCount())+" serverErrors="+(fixture==null?0:fixture.errorCount());}
 private void reset(){cancelPullRefresh();blockedTrackers=cosmeticHidden=adNetworkBlocks=0;nativeMediaPlaying=false;publicMedia.clear();probeMedia.clear();detectedMedia.clear();manifestMedia.clear();formatCounts.clear();unknownMedia=0;localPresenceAt=0;localPresenceKind="none";observed=redirects=errors=proofs=matched=contentReady=playerUpdates=blockedNavigations=blockedPopups=0;lastProof=lastLocalPlayback=referenceProof=lastMatchedProof=directProof=0;directPage=null;firstResponse=firstPlayback=firstMatch=0;lastPlayerState="none";updateShield();}
 private final java.util.LinkedHashMap<String,Integer> formatCounts=new java.util.LinkedHashMap<>();
 private static boolean knownFormat(String f){return java.util.Arrays.asList("video","audio","hls","dash","smooth","ogg","transport","flv","fragment").contains(f);}
 private String formatSummary(){
  StringBuilder b=new StringBuilder();
  for(java.util.Map.Entry<String,Integer> e:formatCounts.entrySet()){
   if(b.length()>0)b.append(" · ");
   String label=e.getKey();if(label.equals("video"))label=tr("Vidéo","Video");else if(label.equals("audio"))label="Audio";else if(label.equals("transport"))label="MPEG-TS";else if(label.equals("fragment"))label=tr("Fragments","Fragments");else label=label.toUpperCase(java.util.Locale.ROOT);
   b.append(label).append(" ").append(e.getValue());
  }
  return b.length()==0?tr("Aucun format observé","No format observed"):b.toString();
 }
 private void record(JSONObject m){
  switch(m.optString("kind")){
   case "network-blocked":{int count=Math.max(0,Math.min(10000,m.optInt("count",0)));if(count>0){adNetworkBlocks=Math.min(1000000,adNetworkBlocks+count);pulseShield();}break;}
   case "navigation":reset();break;
   case "source-revoked":publicMedia.clear();probeMedia.clear();directProof=referenceProof=lastMatchedProof=0;directPage=null;break;
   case "content-ready":contentReady++;break;
   case "player-state":playerUpdates++;lastPlayerState="ready="+m.optInt("ready")+" network="+m.optInt("network")+" paused="+m.optBoolean("paused")+" width="+m.optInt("width")+" error="+m.optInt("error")+" position="+m.optInt("position");break;
   case "response":if(m.optBoolean("unknownMedia"))unknownMedia=Math.min(1000000,unknownMedia+1);if(m.optBoolean("media")){observed++;String format=m.optString("format");if(knownFormat(format))formatCounts.put(format,Math.min(1000000,formatCounts.getOrDefault(format,0)+1));if(firstResponse==0)firstResponse=SystemClock.elapsedRealtime();}if(m.optBoolean("error"))errors++;break;
   case "redirect":redirects++;break;
   case "failure":errors++;break;
   case "playback":if(m.optBoolean("progress")&&m.optBoolean("decoded")){lastLocalPlayback=SystemClock.elapsedRealtime();if(firstPlayback==0)firstPlayback=lastLocalPlayback;proofs++;lastProof=lastLocalPlayback;if(m.optBoolean("sourceMatched")){publicMedia.observe(page,m.optString("publicPage",""),m.optString("publicSource",""),m.optString("format",""),lastLocalPlayback);probeMedia.observeProbe(page,m.optString("probePage",""),m.optString("probeSource",""),m.optString("format",""),lastLocalPlayback);matched++;lastMatchedProof=lastLocalPlayback;if(firstMatch==0)firstMatch=lastLocalPlayback;if(m.optBoolean("reference"))referenceProof=lastLocalPlayback;if(m.optBoolean("directDocument")){String visible=m.optString("visibleDocument","");if(BrowserMediaSelection.direct(page,visible,lastLocalPlayback,SystemClock.elapsedRealtime())!=null){directProof=lastLocalPlayback;directPage=visible;}}}}break;
   case "local-playback":if(m.optBoolean("progress")&&m.optBoolean("decoded")){lastLocalPlayback=SystemClock.elapsedRealtime();if(firstPlayback==0)firstPlayback=lastLocalPlayback;}break;
  }
  if("playback".equals(m.optString("kind"))||"local-playback".equals(m.optString("kind"))||"navigation".equals(m.optString("kind")))updateMediaStatus();
 }
 private void updateMediaStatus(){
  String summary=mediaSummary();if(!summary.contentEquals(status.getText()))status.setText(summary);
  int visibility=!inFullscreen&&(showDiagnostics||blockedNavigations+blockedPopups+blockedTrackers+cosmeticHidden+adNetworkBlocks>0||localPlaying()||localPresenceFresh()||nativeMediaPlaying)?View.VISIBLE:View.GONE;
  if(status.getVisibility()!=visibility)status.setVisibility(visibility);
 }
 boolean mediaStatusCurrent(){return mediaSummary().contentEquals(status.getText());}
 private final Runnable refresh=new Runnable(){public void run(){if(closed)return;if(initialized)updateMediaStatus();ui.postDelayed(this,1000);}};
 private boolean directAddressReady(){return BrowserMediaSelection.direct(page,directPage,directProof,SystemClock.elapsedRealtime())!=null;}
 private boolean ownedReferenceReady(){return BrowserMediaSelection.reference(page,referenceProof,SystemClock.elapsedRealtime())!=null;}
 private java.util.List<String> confirmedCastSources(){
  long now=SystemClock.elapsedRealtime();java.util.LinkedHashSet<String> candidates=new java.util.LinkedHashSet<>(publicMedia.sources(page,now));
  String direct=BrowserMediaSelection.select(page,directPage,directProof,referenceProof,now);if(direct!=null)candidates.add(direct);
  return new java.util.ArrayList<>(candidates);
 }
 String confirmedCastSource(){java.util.List<String> list=confirmedCastSources();return list.size()==1?list.get(0):null;}
 private boolean localPresenceFresh(){return localPresenceAt>0&&SystemClock.elapsedRealtime()-localPresenceAt<5000;}
 private boolean localPlaying(){return (lastLocalPlayback>0&&SystemClock.elapsedRealtime()-lastLocalPlayback<5000)||(localPresenceFresh()&&!"restricted".equals(localPresenceKind));}
 private String mediaSummary(){return (localPlaying()?tr("Lecture active","Playing"):localPresenceFresh()&&"restricted".equals(localPresenceKind)?tr("Lecture dans la session","Playback in session"):nativeMediaPlaying?tr("Lecteur signalé par Gecko","Player reported by Gecko"):tr("Lecture non confirmée","Playback unconfirmed"))+" · "+(lastMatchedProof>0&&SystemClock.elapsedRealtime()-lastMatchedProof<5000?tr("Source corrélée","Source correlated"):tr("Source non confirmée","Source unconfirmed"))+" · "+tr("Blocages ","Blocks ")+(blockedNavigations+blockedPopups+blockedTrackers+cosmeticHidden+adNetworkBlocks);}
 private void mediaDetails(){showMediaPanel();}
 AlertDialog showMediaPanel(){
  LinearLayout body=sheetBody();final AlertDialog[] ref={null};heading(body,tr("Médias et diffusion","Media and casting"),null,()->ref[0].dismiss());
  final Tab probeOwner=activeTab;
  LinearLayout detectedRows=new LinearLayout(this);detectedRows.setOrientation(LinearLayout.VERTICAL);body.addView(detectedRows);
  java.util.concurrent.atomic.AtomicReference<java.util.List<String>> displayed=new java.util.concurrent.atomic.AtomicReference<>(java.util.Collections.emptyList());
  Runnable refreshDetected=()->{
   long now=SystemClock.elapsedRealtime();java.util.LinkedHashSet<String> merged=new java.util.LinkedHashSet<>(detectedMedia.sources(page,now));merged.addAll(probeMedia.sources(page,now));merged.addAll(manifestMedia.sources(page,now));merged.addAll(confirmedCastSources());
   java.util.List<String> next=new java.util.ArrayList<>(merged);if(next.equals(displayed.get()))return;displayed.set(next);detectedRows.removeAllViews();
   for(String source:next){
    String label;try{label=new URI(source).getHost();}catch(Exception ex){label="HTTPS";}
    menuRow(detectedRows,"film",label,manifestMedia.sources(page,now).contains(source)?tr("Flux adaptatif observé · à vérifier","Adaptive stream observed · verify"):tr("Média détecté · choisir une action","Media detected · choose action"),()->{
     ref[0].dismiss();long at=SystemClock.elapsedRealtime();
     if(!castBusy&&activeTab==probeOwner&&candidateCurrent(source))candidateChoice(source,probeOwner);
     else Toast.makeText(this,tr("Source expirée ou occupée","Source expired or busy"),Toast.LENGTH_SHORT).show();
    });
   }
  };refreshDetected.run();
  menuRow(body,"film",tr("Ouvrir un lien média","Open media link"),tr("Lecteur intégré","Built-in player"),()->{ref[0].dismiss();isolatedLinkDialog();});
  menuRow(body,"cast",tr("Diffuser l’écran entier","Cast entire screen"),tr("Option distincte · diffusion Android","Separate option · Android casting"),()->{ref[0].dismiss();castScreen();});
  body.addView(styled(tr("Diagnostic de cet onglet","Tab diagnostics"),16,true,ink()));
  TextView metrics=styled("",13,false,mutedInk());metrics.setPadding(dp(8),dp(8),dp(8),dp(8));body.addView(metrics);
  final Tab owner=activeTab;Runnable live=new Runnable(){public void run(){if(closed||ref[0]==null||!ref[0].isShowing()||owner!=activeTab)return;refreshDetected.run();metrics.setText((localPlaying()||localPresenceFresh()||nativeMediaPlaying?tr("Lecture détectée","Playback detected"):tr("Lecture non confirmée","Playback unconfirmed"))+"\n"+tr("Sources indépendantes confirmées : ","Confirmed independent sources: ")+confirmedCastSources().size()+"\n"+tr("Médias à vérifier : ","Media candidates to verify: ")+Math.max(0,displayed.get().size()-confirmedCastSources().size())+"\n"+tr("Réponses média : ","Media responses: ")+observed+" · "+formatSummary()+"\n"+tr("Réponses binaires à identifier : ","Unclassified binary media responses: ")+unknownMedia+"\n"+tr("Erreurs réseau : ","Network errors: ")+errors+" · "+tr("Redirections : ","Redirects: ")+redirects);ui.postDelayed(this,1000);}};
  ref[0]=sheet(body,true);ref[0].setOnDismissListener(d->ui.removeCallbacks(live));live.run();return ref[0];
 }
 private boolean candidateCurrent(String source){
  long now=SystemClock.elapsedRealtime();
  return detectedMedia.sources(page,now).contains(source)||probeMedia.sources(page,now).contains(source)||manifestMedia.sources(page,now).contains(source)||confirmedCastSources().contains(source);
 }
 private void candidateChoice(String source,Tab owner){
  LinearLayout body=sheetBody();final AlertDialog[] ref={null};
  heading(body,tr("Média détecté","Media detected"),tr("La lecture indépendante reste à confirmer","Independent playback not yet confirmed"),()->ref[0].dismiss());
  menuRow(body,"film",tr("Lire le média seul","Play media only"),null,()->{ref[0].dismiss();if(activeTab==owner&&candidateCurrent(source))openIsolated(source,fixture!=null&&fixture.ownsOrigin(source));});
  if(BrowserCast.validTransfer(source)){
   menuRow(body,"cast",tr("Diffuser le média seul","Cast media only"),tr("TV / PC · confirmation par Player","TV / PC · Player confirms playback"),()->{ref[0].dismiss();if(activeTab==owner&&candidateCurrent(source))castLinkDialog(source,true);});
   menuRow(body,"link",tr("Copier le lien média","Copy media link"),null,()->{
    ref[0].dismiss();if(activeTab!=owner||!candidateCurrent(source))return;
    android.content.ClipData clip=android.content.ClipData.newPlainText("Zacte media",source);
    if(Build.VERSION.SDK_INT>=33){android.os.PersistableBundle flags=new android.os.PersistableBundle();flags.putBoolean(android.content.ClipDescription.EXTRA_IS_SENSITIVE,true);clip.getDescription().setExtras(flags);}
    ((android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(clip);
    Toast.makeText(this,tr("Lien média copié","Media link copied"),Toast.LENGTH_SHORT).show();
   });
  }
  ref[0]=sheet(body,true);
 }
 private void mediaChoice(String selected){
  LinearLayout body=sheetBody();final AlertDialog[] ref={null};heading(body,tr("Média identifié","Media identified"),tr("Choisissez votre écran","Choose your screen"),()->ref[0].dismiss());
  menuRow(body,"film",tr("Lire dans Zacte","Watch in Zacte"),tr("Sans la page Web","Without the web page"),()->{ref[0].dismiss();if(confirmedCastSources().contains(selected))openIsolated(selected,false);else Toast.makeText(this,tr("Source expirée","Source expired"),Toast.LENGTH_SHORT).show();});
  menuRow(body,"cast",tr("Diffuser sur TV / PC","Cast to TV / PC"),null,()->{ref[0].dismiss();if(!confirmedCastSources().contains(selected))return;if(receiver!=null)quickCastDialog(selected);else castLinkDialog(selected);});
  ref[0]=sheet(body,true);
 }
 private void isolatedLinkDialog(){isolatedLinkDialog(confirmedCastSource());}
 private void isolatedLinkDialog(String initial){
  if(linkDialog!=null)return;
  EditText input=org.zapnoria.remote.FormFields.input(new EditText(this),form());input.setSingleLine(true);input.setSaveEnabled(false);input.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_URI);input.setHint("https://…");if(initial!=null)input.setText(initial);
  LinearLayout form=sheetBody();form.addView(input);
  Spinner format=new Spinner(this);String[] labels={tr("Automatique","Automatic"),"HLS · M3U8","DASH · MPD","MPEG-TS","MP4","WebM","MP3","AAC"};
  String[] mimes={null,"application/x-mpegURL","application/dash+xml","video/mp2t","video/mp4","video/webm","audio/mpeg","audio/aac"};
  ArrayAdapter<String> adapter=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,labels);format.setAdapter(adapter);format.setContentDescription(tr("Format du média","Media format"));form.addView(format,new LinearLayout.LayoutParams(-1,dp(48)));
  AlertDialog dialog=dialogBuilder().setTitle(tr("Lecteur Zacte","Zacte player")).setMessage(tr("Lien média HTTPS, y compris temporaire. Pour une lecture liée à votre compte, ouvrez la page dans Browser.","HTTPS media link, including temporary links. For account-bound playback, open the page in Browser.")).setView(form).setPositiveButton(tr("Lire","Play"),null).setNeutralButton(tr("Ouvrir la page","Open page"),null).setNegativeButton(android.R.string.cancel,null).create();
  linkDialog=dialog;linkInput=input;
  dialog.setOnDismissListener(v->{if(linkDialog==dialog){linkDialog=null;linkInput=null;}if(pendingShared!=null)ui.post(this::offerPendingShare);});
  dialog.setOnShowListener(v->{
   dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(x->{String url=input.getText().toString().trim();if(SharedMediaInput.address(url)==null){input.setError(tr("Lien HTTPS direct requis","Direct HTTPS link required"));return;}String mime=mimes[format.getSelectedItemPosition()];dialog.dismiss();openIsolated(url,false,mime);});
   dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(x->{String url=SharedMediaInput.address(input.getText());if(url==null){input.setError(tr("Adresse HTTPS requise","HTTPS address required"));return;}dialog.dismiss();open(url);});
  });dialog.show();
 }
 private void openIsolated(String url,boolean test){openIsolated(url,test,null);}
 private void openIsolated(String url,boolean test,String mime){
  if(nativePanel!=null||session==null||(!test&&SharedMediaInput.address(url)==null)||(test&&(fixture==null||!fixture.ownsOrigin(url))))return;
  final Tab origin=activeTab;final GeckoSession original=session;final String returnPage=page;
  if(origin==null||origin.failed||!original.isOpen())return;
  final boolean previous=original.getSettings().getSuspendMediaWhenInactive();
  // Keep this exact tab and its browsing state alive while Media3 owns playback.
  // No extra Gecko session is allocated. Suspend page media, not the page itself.
  try{original.setPriorityHint(GeckoSession.PRIORITY_HIGH);if(origin.mediaSession!=null&&origin.mediaSession.isActive())origin.mediaSession.pause();original.getSettings().setSuspendMediaWhenInactive(true);original.setActive(false);}
  catch(RuntimeException e){try{original.getSettings().setSuspendMediaWhenInactive(previous);original.setPriorityHint(GeckoSession.PRIORITY_DEFAULT);original.setActive(true);}catch(RuntimeException ignored){}Toast.makeText(this,tr("Impossible de suspendre la page","Could not suspend page"),Toast.LENGTH_SHORT).show();return;}
  nativePanel=new NativeMediaPanel(this,fr,url,test,mime,()->{
   nativePanel=null;if(closed||!tabs.contains(origin)||activeTab!=origin)return;
   if(origin.failed||!original.isOpen()){
    if(allowed(returnPage)&&!"about:blank".equals(returnPage)){recoverTab(returnPage,true);return;}
    showHome();return;
   }
   try{original.getSettings().setSuspendMediaWhenInactive(previous);original.setActive(true);original.setPriorityHint(GeckoSession.PRIORITY_DEFAULT);}
   catch(RuntimeException e){contentLost(origin);if(allowed(returnPage))recoverTab(returnPage,true);}
  },()->sendVerifiedMedia(url));
  try{nativePanel.show();}catch(Exception e){nativePanel.close();Toast.makeText(this,tr("Lecteur indisponible","Player unavailable"),Toast.LENGTH_SHORT).show();}

 }
 void openIsolatedFixture(){if(fixture!=null)openIsolated(fixture.directMediaUrl(),true);}
 void openIsolatedStreamFixture(String mode){if(fixture!=null)openIsolated(fixture.streamUrl(mode),true,null);}
 boolean isolatedFixtureFailed(){return nativePanel!=null&&nativePanel.failed();}
 boolean isolatedFixtureAudio(){return nativePanel!=null&&nativePanel.audioSelected();}
 boolean isolatedFixtureVideo(){return nativePanel!=null&&nativePanel.videoRendered();}
 int streamManifests(){return fixture==null?0:fixture.manifests.get();}
 int streamPayloads(){return fixture==null?0:fixture.payloads.get();}
 boolean isolatedFixturePassed(){return nativePanel!=null&&nativePanel.confirmed();}
 void closeIsolatedFixture(){if(nativePanel!=null)nativePanel.close();}
 private String screenName(BrowserReceivers.Screen s){return s.name.isEmpty()?tr("Écran ","Screen ")+(s.slot+1):s.name;}
 private void sendVerifiedMedia(String url){if(BrowserCast.validTransfer(url)&&!castBusy)chooseScreen(url);}
 private void quickCastDialog(String selected){if(confirmedCastSources().contains(selected))sendVerifiedMedia(selected);}
 private void chooseScreen(String url){
  List<BrowserReceivers.Screen> list=screens.all();
  if(list.isEmpty()){beginScan(url);return;}
  // One remembered screen: one tap to send. Several: choose the destination.
  if(list.size()==1){startCast(list.get(0).code,url);return;}
  LinearLayout body=sheetBody();final AlertDialog[] ref={null};heading(body,tr("Sur quel écran ?","Choose a screen"),tr("Vos appareils associés","Your paired devices"),()->ref[0].dismiss());
  for(BrowserReceivers.Screen s:list)menuRow(body,"monitor",screenName(s),s==list.get(0)?tr("Dernier écran utilisé","Last used screen"):null,()->{ref[0].dismiss();startCast(s.code,url);});
  menuRow(body,"cast",tr("Ajouter un écran","Add a screen"),tr("Scanner une seule fois","Scan once"),()->{ref[0].dismiss();beginScan(url);});ref[0]=sheet(body,true);
 }
 private void screenSettings(){
  LinearLayout body=sheetBody();final AlertDialog[] ref={null};heading(body,tr("Mes écrans","My screens"),tr("TV et PC associés","Paired TVs and PCs"),()->ref[0].dismiss());
  for(BrowserReceivers.Screen s:screens.all())menuRow(body,"monitor",screenName(s),tr("Renommer ou oublier","Rename or forget"),()->{ref[0].dismiss();screenOptions(s);});
  menuRow(body,"cast",tr("Ajouter un écran","Add a screen"),tr("Scanner le QR de la TV ou du PC","Scan the TV or PC QR"),()->{ref[0].dismiss();beginScan(null);});ref[0]=sheet(body,true);
 }
 private void screenOptions(BrowserReceivers.Screen s){
  EditText name=org.zapnoria.remote.FormFields.input(new EditText(this),form());name.setSingleLine(true);name.setText(screenName(s));name.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(40)});
  dialogBuilder().setTitle(tr("Votre écran","Your screen")).setView(name).setPositiveButton(tr("Enregistrer","Save"),(d,i)->{screens.rename(s.slot,name.getText().toString());screenSettings();}).setNeutralButton(tr("Oublier","Forget"),(d,i)->dialogBuilder().setMessage(tr("Oublier cet écran sur ce téléphone ?","Forget this screen on this phone?")).setPositiveButton(tr("Oublier","Forget"),(x,y)->{screens.forget(s.slot);if(receiver!=null&&receiver.secret.equals(s.code.secret))receiver=null;screenSettings();}).setNegativeButton(android.R.string.cancel,null).show()).setNegativeButton(android.R.string.cancel,null).show();
 }
 private void pairByCodeOnTv(String url){
  EditText code=org.zapnoria.remote.FormFields.input(new EditText(this),form());code.setSingleLine(true);code.setSaveEnabled(false);code.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
  AlertDialog d=dialogBuilder().setTitle(tr("Associer un écran","Pair a screen")).setMessage(tr("Sur l’autre Player, ouvrez Appareils connectés et affichez le code complet. Saisissez-le une seule fois.","On the other Player, open Connected devices and show the full code. Enter it once.")).setView(code).setNegativeButton(android.R.string.cancel,null).setPositiveButton(tr("Associer","Pair"),null).create();d.show();d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{try{PairingCode p=PairingCode.parse(code.getText().toString().trim());d.dismiss();if(url==null)pairOnly(p);else startCast(p,url);}catch(Exception e){code.setError(tr("Code Zacte invalide","Invalid Zacte code"));}});
 }
 private void beginScan(String url){
  if(television&&!getPackageManager().hasSystemFeature(android.content.pm.PackageManager.FEATURE_CAMERA_ANY)){pairByCodeOnTv(url);return;}
  if(scanDialog!=null||scanPending||castBusy)return;
  if(!getPackageManager().hasSystemFeature(android.content.pm.PackageManager.FEATURE_CAMERA_ANY)){Toast.makeText(this,tr("Caméra indisponible","Camera unavailable"),Toast.LENGTH_LONG).show();return;}
  scanMedia=url;scanPending=true;
  if(checkSelfPermission(android.Manifest.permission.CAMERA)!=android.content.pm.PackageManager.PERMISSION_GRANTED){requestPermissions(new String[]{android.Manifest.permission.CAMERA},72);return;}
  showQrScanner();
 }
 @Override public void onRequestPermissionsResult(int request,String[] permissions,int[] results){
  super.onRequestPermissionsResult(request,permissions,results);if(request!=72)return;
  if(results.length>0&&results[0]==android.content.pm.PackageManager.PERMISSION_GRANTED&&scanPending)showQrScanner();else{scanPending=false;scanMedia=null;Toast.makeText(this,tr("Autorisez la caméra pour associer votre écran.","Allow camera access to pair your screen."),Toast.LENGTH_LONG).show();}
 }
 private void showQrScanner(){
  if(closed||!scanPending)return;scanPending=false;
  LinearLayout body=sheetBody();TextView help=styled(tr("Sur votre TV ou PC, ouvrez Zacte Player → Réglages → Appareils connectés → Connecter des appareils. Placez le QR dans le cadre.","On your TV or PC, open Zacte Player → Settings → Connected devices → Connect devices. Place the QR inside the frame."),14,false,ink());body.addView(help);
  com.journeyapps.barcodescanner.BarcodeView camera=new com.journeyapps.barcodescanner.BarcodeView(this);scanView=camera;camera.setDecoderFactory(new com.journeyapps.barcodescanner.DefaultDecoderFactory(java.util.Collections.singleton(com.google.zxing.BarcodeFormat.QR_CODE)));body.addView(camera,new LinearLayout.LayoutParams(-1,dp(210)));
  AlertDialog d=dialogBuilder().setTitle(tr("Associer un écran","Pair a screen")).setView(body).setNegativeButton(android.R.string.cancel,null).create();scanDialog=d;
  d.setOnDismissListener(x->{camera.pause();if(scanDialog==d){scanDialog=null;scanView=null;scanMedia=null;}});
  d.show();if(d.getWindow()!=null)d.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
  camera.decodeContinuous(new com.journeyapps.barcodescanner.BarcodeCallback(){
   @Override public void barcodeResult(com.journeyapps.barcodescanner.BarcodeResult result){
    if(scanDialog!=d||result==null)return;PairingCode target;
    try{target=PairingCode.parse(result.getText());}catch(Exception e){help.setText(tr("Ce QR n’est pas un code Zacte. Scannez celui du Player.","This is not a Zacte QR. Scan the Player code."));return;}
    String media=scanMedia;d.dismiss();if(media==null)pairOnly(target);else startCast(target,media);
   }
   @Override public void possibleResultPoints(java.util.List<com.google.zxing.ResultPoint> points){}
  });try{camera.resume();}catch(RuntimeException e){d.dismiss();Toast.makeText(this,tr("Caméra indisponible","Camera unavailable"),Toast.LENGTH_LONG).show();}
 }
 private void pairOnly(PairingCode target){
  if(castBusy)return;castBusy=true;castWorker.execute(()->{boolean ok=false;try{BrowserCast.receiver(target).pair();ok=true;}catch(Exception ignored){}boolean paired=ok;ui.post(()->{if(closed)return;castBusy=false;if(paired&&screens.remember(target)){receiver=target;screenSettings();}else Toast.makeText(this,tr("Association impossible. Vérifiez le réseau et le nombre d’écrans.","Pairing failed. Check the network and number of screens."),Toast.LENGTH_LONG).show();});});
 }
 private void castLinkDialog(){castLinkDialog(confirmedCastSource());}
 private void castLinkDialog(String chosenSource){castLinkDialog(chosenSource,false);}
 private void castLinkDialog(String chosenSource,boolean localConfirmed){
  if(castBusy)return;
  if(BrowserCast.validTransfer(chosenSource)&&(localConfirmed||confirmedCastSources().contains(chosenSource))){chooseScreen(chosenSource);return;}
  // Manual source entry remains an explicit secondary path, never a pairing field.
  EditText link=org.zapnoria.remote.FormFields.input(new EditText(this),form());link.setSingleLine(true);link.setSaveEnabled(false);link.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_URI);link.setHint(tr("Lien du média","Media link"));
  AlertDialog d=dialogBuilder().setTitle(tr("Diffuser un média","Cast media")).setView(link).setNegativeButton(android.R.string.cancel,null).setPositiveButton(tr("Choisir un écran","Choose a screen"),null).create();d.show();d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{String url=link.getText().toString().trim();if(!BrowserCast.validTransfer(url)){link.setError(tr("Lien média HTTPS requis","HTTPS media link required"));return;}d.dismiss();chooseScreen(url);});
 }
 private String receiptText(String state){switch(state){
  case "connecting":return tr("Connexion au Player…","Connecting to Player…");
  case "sent":case "pending":return tr("Demande envoyée · lecture non confirmée","Request sent · playback unconfirmed");
  case "loading":return tr("Chargement sur le Player…","Player loading…");
  case "frame":return tr("Première image confirmée","First frame confirmed");
  case "playing":return tr("Lecture confirmée sur Player","Playback confirmed on Player");
  case "cancelled":return tr("Suivi arrêté","Tracking stopped");
  case "failed":return tr("Lecture refusée ou impossible","Playback rejected or failed");
  default:return tr("Lecture non confirmée","Playback unconfirmed");
 }}
 private void startCast(PairingCode target,String url){startCast(target,url,true);}
 private void startCast(PairingCode target,String url,boolean rediscover){
  if(castBusy)return;castBusy=true;cancelCast=false;
  TextView result=new TextView(this);result.setPadding(dp(24),dp(12),dp(24),dp(12));result.setText(receiptText("connecting"));
  AlertDialog progress=dialogBuilder().setTitle("Zacte Connect").setView(result).setNegativeButton(tr("Arrêter le suivi","Stop tracking"),(d,i)->cancelCast=true).create();
  progress.setOnCancelListener(d->cancelCast=true);progress.show();
  final boolean remembered=screens.all().stream().anyMatch(s->s.code.secret.equals(target.secret));
  castWorker.execute(()->{
   String finalState;final boolean[] authenticated={false};
   try{BrowserCast.Transport transport=BrowserCast.receiver(target);finalState=BrowserCast.run(new BrowserCast.Transport(){public void pair()throws Exception{transport.pair();authenticated[0]=true;ui.post(()->{if(!closed){receiver=target;if(!screens.remember(target))Toast.makeText(GeckoBrowserActivity.this,tr("Écran non mémorisé","Screen not saved"),Toast.LENGTH_LONG).show();}});}public String status(String id)throws Exception{return transport.status(id);}public void send(String id,String value)throws Exception{transport.send(id,value);}},url,()->cancelCast||Thread.currentThread().isInterrupted(),state->ui.post(()->{if(!closed)result.setText(receiptText(state));}),()->Thread.sleep(900));}
   catch(Exception e){
    if(rediscover&&remembered&&!authenticated[0]&&!cancelCast){ui.post(()->{if(!closed)rediscoverScreen(target,url,progress,result);});return;}
    finalState="failed";
   }
   String state=finalState;ui.post(()->{if(closed)return;castBusy=false;if("playing".equals(state)||"frame".equals(state)){receiver=target;if(nativePanel!=null)nativePanel.pause();}result.setText(receiptText(state));castState.setText(receiptText(state));if(progress.isShowing())progress.getButton(AlertDialog.BUTTON_NEGATIVE).setText(tr("Fermer","Close"));});
  });
 }
 private void rediscoverScreen(PairingCode original,String url,AlertDialog progress,TextView result){
  if(cancelCast||!progress.isShowing()){castBusy=false;return;}
  result.setText(tr("Recherche de votre écran sur le réseau local…","Finding your screen on the local network…"));
  if(screenDiscovery==null)screenDiscovery=new org.zapnoria.remote.ConnectDiscovery(this);
  screenDiscovery.discover(found->{
   if(closed||cancelCast){castBusy=false;return;}
   castWorker.execute(()->{
    PairingCode match=null;java.util.HashSet<java.net.InetAddress> seen=new java.util.HashSet<>();int attempts=0;
    for(org.zapnoria.remote.ConnectDiscovery.Device device:found){
     if(cancelCast||Thread.currentThread().isInterrupted()||attempts>=8)break;
     if(device.address.equals(original.address)||!seen.add(device.address))continue;attempts++;
     try{PairingCode candidate=PairingCode.parse(PairingCode.encode(device.address.getHostAddress(),original.secret));BrowserCast.receiver(candidate).pair();match=candidate;break;}catch(Exception ignored){}
    }
    final PairingCode target=match;
    ui.post(()->{if(closed)return;castBusy=false;if(cancelCast||!progress.isShowing())return;if(target!=null){progress.dismiss();startCast(target,url,false);}else{result.setText(tr("Écran introuvable. Ouvrez Zacte Player et vérifiez que les appareils sont sur le même réseau. Votre association est conservée.","Screen not found. Open Zacte Player and check both devices are on the same network. Your pairing is kept."));progress.getButton(AlertDialog.BUTTON_NEGATIVE).setText(tr("Fermer","Close"));}});
   });
  });
 }
 private void castScreen(){try{startActivity(new Intent(Settings.ACTION_CAST_SETTINGS));}catch(Exception e){dialogBuilder().setMessage(tr("Ouvre la diffusion d'écran dans les réglages Android.","Open screen casting in Android settings.")).setPositiveButton(android.R.string.ok,null).show();}}
 private void saveLibrary(){
  getPreferences(MODE_PRIVATE).edit().putString("favorites",library.encodeFavorites()).putString("history",library.encodeHistory()).putBoolean("historyEnabled",library.historyEnabled()).apply();
 }
 private void toggleFavorite(){
  if(!BrowserLibrary.eligible(page)){Toast.makeText(this,tr("Cette adresse ne peut pas être enregistrée","This address cannot be saved"),Toast.LENGTH_SHORT).show();return;}
  boolean remove=library.favorite(page);if(remove)library.removeFavorite(page);else library.addFavorite(page);saveLibrary();
  Toast.makeText(this,remove?tr("Favori supprimé","Favorite removed"):tr("Favori enregistré","Favorite saved"),Toast.LENGTH_SHORT).show();
 }
 private void libraryDialog(boolean history){
  java.util.List<String> entries=history?library.history():library.favorites();
  AlertDialog.Builder b=dialogBuilder().setTitle(history?tr("Historique","History"):tr("Favoris","Favorites"));
  if(entries.isEmpty())b.setMessage(history&&!library.historyEnabled()?tr("Historique désactivé. Activez-le si vous souhaitez conserver vos visites sur cet appareil.","History is off. Enable it if you want to keep visits on this device."):tr("Aucune adresse enregistrée","No saved addresses"));
  else b.setItems(entries.toArray(new String[0]),(d,i)->{
   String url=entries.get(i);AlertDialog.Builder item=dialogBuilder().setTitle(tr("Adresse enregistrée","Saved address")).setMessage(url).setPositiveButton(tr("Ouvrir","Open"),(x,y)->open(url)).setNegativeButton(tr("Fermer","Close"),null);
   if(!history)item.setNeutralButton(tr("Supprimer","Remove"),(x,y)->{library.removeFavorite(url);saveLibrary();libraryDialog(false);});item.show();
  });
  if(history)b.setNeutralButton(library.historyEnabled()?tr("Désactiver","Turn off"):tr("Activer","Turn on"),(d,i)->{
   if(library.historyEnabled())dialogBuilder().setMessage(tr("Désactiver et effacer l’historique enregistré ?","Turn off and erase saved history?")).setNegativeButton(android.R.string.cancel,null).setPositiveButton(android.R.string.ok,(x,y)->{library.setHistoryEnabled(false);saveLibrary();}).show();
   else{library.setHistoryEnabled(true);saveLibrary();libraryDialog(true);}
  });
  if(!entries.isEmpty())b.setPositiveButton(tr("Tout effacer","Clear all"),(d,i)->dialogBuilder().setMessage(tr("Effacer toutes les adresses de cette liste ?","Clear all addresses in this list?")).setNegativeButton(android.R.string.cancel,null).setPositiveButton(android.R.string.ok,(x,y)->{if(history)library.clearHistory();else library.clearFavorites();saveLibrary();}).show());
  b.setNegativeButton(tr("Fermer","Close"),null).show();
 }
 private int ink(){return form().text;}
 private int mutedInk(){return form().secondaryText;}
 private int green(){return form().text;}
 private GradientDrawable round(int color,int radius){GradientDrawable x=new GradientDrawable();x.setColor(color);x.setCornerRadius(dp(radius));return x;}
 private TextView styled(String text,int size,boolean bold,int color){TextView v=homeText(text,size,bold);v.setTextColor(color);return v;}
 private LinearLayout sheetBody(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);l.setPadding(dp(18),dp(16),dp(18),dp(16));return l;}
 private AlertDialog sheet(LinearLayout body,boolean bottom){
  ScrollView scroll=new ScrollView(this){@Override protected void onMeasure(int w,int h){int cap=Math.min(getResources().getDisplayMetrics().heightPixels*80/100,dp(620));super.onMeasure(w,View.MeasureSpec.makeMeasureSpec(View.MeasureSpec.getMode(h)==View.MeasureSpec.UNSPECIFIED?cap:Math.min(cap,View.MeasureSpec.getSize(h)),View.MeasureSpec.AT_MOST));}};scroll.addView(body);scroll.setVerticalScrollBarEnabled(false);AlertDialog d=dialogBuilder().setView(scroll).create();d.show();Window win=d.getWindow();
  if(win!=null){GradientDrawable surface=round(form().surface,26);surface.setStroke(dp(1),form().controlBorder);win.setBackgroundDrawable(new android.graphics.drawable.InsetDrawable(surface,dp(8)));win.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);win.setDimAmount(lightMode()?.23f:.38f);win.setLayout(Math.min(getResources().getDisplayMetrics().widthPixels,dp(480)),-2);win.setGravity(bottom?Gravity.BOTTOM:Gravity.CENTER);}return d;
 }
 private void heading(LinearLayout body,String title,String subtitle,Runnable close){
  LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);LinearLayout words=new LinearLayout(this);words.setOrientation(LinearLayout.VERTICAL);
  words.addView(styled(title,24,true,ink()));if(subtitle!=null)words.addView(styled(subtitle,13,false,mutedInk()));row.addView(words,new LinearLayout.LayoutParams(0,-2,1));
  if(!television){words.setTag("zacte_swipe_header");words.setOnTouchListener(new View.OnTouchListener(){float x,y;public boolean onTouch(View v,MotionEvent e){switch(e.getActionMasked()){case MotionEvent.ACTION_DOWN:x=e.getRawX();y=e.getRawY();v.getParent().requestDisallowInterceptTouchEvent(true);return true;case MotionEvent.ACTION_UP:v.getParent().requestDisallowInterceptTouchEvent(false);if(e.getRawY()-y>dp(64)&&Math.abs(e.getRawX()-x)<dp(56))close.run();else v.performClick();return true;case MotionEvent.ACTION_CANCEL:v.getParent().requestDisallowInterceptTouchEvent(false);return true;default:return true;}}});}
  ImageButton x=new ImageButton(this);x.setImageDrawable(new ChromeIcon("close",mutedInk(),dp(24)));x.setBackground(focusSurface(round(Color.TRANSPARENT,12)));x.setContentDescription(tr("Fermer","Close"));x.setOnClickListener(v->close.run());row.addView(x,new LinearLayout.LayoutParams(dp(48),dp(48)));body.addView(row);
 }
 private Drawable focusSurface(Drawable normal){
  if(!television)return normal;
  GradientDrawable focused=new GradientDrawable();focused.setColor(form().hover);focused.setCornerRadius(dp(13));focused.setStroke(dp(3),green());
  android.graphics.drawable.StateListDrawable states=new android.graphics.drawable.StateListDrawable();states.addState(new int[]{android.R.attr.state_focused},focused);states.addState(new int[]{},normal);return states;
 }
 private void menuRow(LinearLayout body,String icon,String title,String sub,Runnable action){
  LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(dp(8),dp(8),dp(8),dp(8));row.setMinimumHeight(dp(56));row.setFocusable(true);row.setClickable(true);
  row.setBackground(new android.graphics.drawable.RippleDrawable(ColorStateList.valueOf(0x24aeaeb2),focusSurface(round(Color.TRANSPARENT,14)),null));
  ImageView image=new ImageView(this);image.setImageDrawable(new ChromeIcon(icon,green(),dp(24)));image.setBackground(round(form().secondarySurface,12));image.setPadding(dp(8),dp(8),dp(8),dp(8));row.addView(image,new LinearLayout.LayoutParams(dp(40),dp(40)));
  LinearLayout words=new LinearLayout(this);words.setOrientation(LinearLayout.VERTICAL);words.setPadding(dp(12),0,dp(8),0);words.addView(styled(title,16,true,ink()));if(sub!=null)words.addView(styled(sub,12,false,mutedInk()));row.addView(words,new LinearLayout.LayoutParams(0,-2,1));
  ImageView arrow=new ImageView(this);arrow.setImageDrawable(new ChromeIcon("forward",mutedInk(),dp(18)));row.addView(arrow,new LinearLayout.LayoutParams(dp(24),dp(24)));row.setContentDescription(title+(sub==null?"":" · "+sub));row.setOnClickListener(v->action.run());body.addView(row);
 }
 private void menu(){showMenu();}
 AlertDialog showMenu(){
  LinearLayout body=sheetBody();final AlertDialog[] ref={null};heading(body,"Zacte Browser",null,()->ref[0].dismiss());
  menuRow(body,"film",tr("Médias et diffusion","Media and casting"),tr("Lecteur · TV · PC","Player · TV · PC"),()->{ref[0].dismiss();mediaDetails();});
  menuRow(body,"shield",tr("Protection","Protection"),null,()->{ref[0].dismiss();protectionMenu();});
  menuRow(body,"monitor",tr("Mes écrans","My screens"),tr("Ajouter, renommer, oublier","Add, rename, forget"),()->{ref[0].dismiss();screenSettings();});
  menuRow(body,"star",library.favorite(page)?tr("Retirer des favoris","Remove favorite"):tr("Ajouter aux favoris","Add favorite"),null,()->{ref[0].dismiss();toggleFavorite();});
  menuRow(body,"star",tr("Favoris","Favorites"),null,()->{ref[0].dismiss();libraryDialog(false);});
  menuRow(body,"history",tr("Historique","History"),null,()->{ref[0].dismiss();libraryDialog(true);});
  menuRow(body,"settings",tr("Paramètres","Settings"),null,()->{ref[0].dismiss();settingsSheet();});
  menuRow(body,"info",tr("À propos","About"),"Zacte · AIO",()->{ref[0].dismiss();showAbout();});ref[0]=sheet(body,true);return ref[0];
 }
 private void settingsSheet(){
  LinearLayout body=sheetBody();final AlertDialog[] ref={null};heading(body,tr("Paramètres","Settings"),null,()->ref[0].dismiss());
  menuRow(body,"search",tr("Moteur de recherche","Search engine"),SearchRouter.NAMES[searchEngine],()->{ref[0].dismiss();searchMenu();});
  menuRow(body,"monitor",tr("Version ordinateur","Desktop site"),desktop?tr("Activée","On"):tr("Désactivée","Off"),()->{ref[0].dismiss();if(initialized){desktop=!desktop;getPreferences(MODE_PRIVATE).edit().putBoolean("desktop",desktop).apply();session.getSettings().setUserAgentMode(desktop?GeckoSessionSettings.USER_AGENT_MODE_DESKTOP:GeckoSessionSettings.USER_AGENT_MODE_MOBILE);session.getSettings().setViewportMode(desktop?GeckoSessionSettings.VIEWPORT_MODE_DESKTOP:GeckoSessionSettings.VIEWPORT_MODE_MOBILE);pinned=false;reset();session.reload();}});
  menuRow(body,"palette",tr("Apparence","Appearance"),tr("Clair, sombre, système","Light, dark, system"),()->{ref[0].dismiss();appearanceMenu();});
  menuRow(body,"globe",tr("Langue","Language"),fr?"Français":"English",()->{ref[0].dismiss();languageMenu();});
  menuRow(body,"info",tr("Diagnostic technique","Technical diagnostics"),showDiagnostics?tr("Activé","On"):tr("Désactivé","Off"),()->{ref[0].dismiss();chooseAppearance(palette,!showDiagnostics);});ref[0]=sheet(body,true);
 }
 AlertDialog searchMenu(){return dialogBuilder().setTitle(tr("Moteur de recherche par défaut","Default search engine")).setSingleChoiceItems(SearchRouter.NAMES,searchEngine,(dialog,index)->{chooseSearchEngine(index);dialog.dismiss();}).setNegativeButton(android.R.string.cancel,null).show();}
 void chooseSearchEngine(int index){searchEngine=SearchRouter.safeIndex(index);getPreferences(MODE_PRIVATE).edit().putInt("searchEngine",searchEngine).apply();address.setHint(tr("Rechercher avec ","Search with ")+SearchRouter.NAMES[searchEngine]);}
 int currentSearchEngine(){return searchEngine;}
 private void updateShield(){if(shield!=null)shield.setContentDescription(tr("Protections · pisteurs bloqués : ","Protection · blocked trackers: ")+blockedTrackers+tr(" · fenêtres refusées : "," · denied windows: ")+blockedPopups+tr(" · éléments masqués : "," · elements hidden: ")+cosmeticHidden+tr(" · requêtes filtrées : "," · filtered requests: ")+adNetworkBlocks+tr(" · navigations refusées : "," · denied navigations: ")+blockedNavigations);}
 private void pulseShield(){
  updateShield();if(shield==null)return;lastShieldPulse=SystemClock.elapsedRealtime();
  shield.setCompoundDrawablesWithIntrinsicBounds(null,new ChromeIcon("shield-active",form().blockEvent,dp(24)),null,null);
  ui.removeCallbacks(shieldRest);ui.postDelayed(shieldRest,420);
 }
 private final Runnable shieldRest=()->{if(shield!=null){shield.setCompoundDrawablesWithIntrinsicBounds(null,new ChromeIcon("shield",form().text,dp(24)),null,null);}};

 private void protectionMenu(){
  if(session==null||activeTab==null)return;boolean tracking=session.getSettings().getUseTrackingProtection();LinearLayout body=sheetBody();final AlertDialog[] ref={null};
  heading(body,tr("Protection","Protection"),tr("Activité de cet onglet","Activity in this tab"),()->ref[0].dismiss());
  menuRow(body,"shield",tr("Filtre publicitaire avancé","Advanced ad filter"),networkFilterLabel(),()->{ref[0].dismiss();advancedNetworkMenu();});
  menuRow(body,"shield",tr("Choisir ma protection","Choose my protection"),tr("Publicités, suivi et confort de lecture","Ads, tracking and reading comfort"),()->{ref[0].dismiss();protectionProfiles();});
  BrowserNetworkPolicy dns=BrowserRuntime.policy(this);
  menuRow(body,"globe",tr("Connexion et DNS","Connection and DNS"),dnsLabel(dns.kind),()->{ref[0].dismiss();dnsMenu();});
  for(String text:new String[]{tr("Blocages réseau Gecko : ","Gecko network blocks: ")+blockedTrackers,tr("Publicités bloquées avant chargement : ","Ads blocked before loading: ")+adNetworkBlocks,tr("Fenêtres refusées : ","Denied windows: ")+blockedPopups,tr("Navigations refusées : ","Denied navigations: ")+blockedNavigations,tr("Éléments publicitaires masqués : ","Ad elements hidden: ")+cosmeticHidden}){TextView line=styled(text,14,false,ink());line.setPadding(dp(8),dp(6),dp(8),dp(6));body.addView(line);}
  menuRow(body,"shield",tr("Anti-pistage réseau","Network tracking protection"),tracking?tr("Activé","On"):tr("Désactivé","Off"),()->{ref[0].dismiss();session.getSettings().setUseTrackingProtection(!tracking);if(!"about:blank".equals(page)){reset();session.reload();}});
  menuRow(body,"film",tr("Filtrage visuel","Cosmetic filtering"),activeTab.cosmetic?tr("Activé · emplacements et annonces dynamiques","On · ad slots and dynamic ads"):tr("Désactivé","Off"),()->{ref[0].dismiss();activeTab.cosmetic=!activeTab.cosmetic;if(!"about:blank".equals(page)){reset();session.reload();}});
  menuRow(body,"globe",tr("Limitation des redirections","Redirect limiting"),pinned?tr("Activée","On"):tr("Désactivée","Off"),()->{ref[0].dismiss();pinned=!pinned;});
  ref[0]=sheet(body,true);
 }
 private boolean networkWanted(){return getSharedPreferences("zacte-network",MODE_PRIVATE).getBoolean("advanced-filter",false);}
 private String networkFilterLabel(){return !networkWanted()?tr("Désactivé","Off"):networkActive?tr("Actif","Active"):tr("Demandé · en attente du moteur","Requested · waiting for engine");}
 private void sendNetworkConfig(){
  if(networkPort==null)return;
  try{JSONObject m=new JSONObject();m.put("kind","network-config");m.put("enabled",networkWanted());m.put("serial",++networkSerial);networkPort.postMessage(m);}catch(Exception e){networkReady=networkActive=false;}
 }
 void chooseAdvancedNetwork(boolean enabled){getSharedPreferences("zacte-network",MODE_PRIVATE).edit().putBoolean("advanced-filter",enabled).apply();sendNetworkConfig();}
 boolean advancedNetworkReady(){return networkReady;}
 boolean advancedNetworkActive(){return networkActive;}
 private void advancedNetworkMenu(){
  LinearLayout body=sheetBody();final AlertDialog[] ref={null};
  heading(body,tr("Filtre publicitaire avancé","Advanced ad filter"),tr("Pour tout Zacte Browser","For all Zacte Browser tabs"),()->ref[0].dismiss());
  body.addView(styled(tr("Empêche le téléchargement de nombreuses publicités et de leurs scripts. Certains sites peuvent avoir besoin de ces ressources. Vous pouvez revenir en arrière à tout moment.","Prevents many ads and their scripts from downloading. Some sites may need these resources. You can turn this off at any time."),14,false,ink()));
  menuRow(body,"shield",networkWanted()?tr("Désactiver","Turn off"):tr("Activer","Turn on"),networkFilterLabel(),()->{boolean next=!networkWanted();chooseAdvancedNetwork(next);ref[0].dismiss();Toast.makeText(this,tr("Vérifiez l’état du filtre, puis rechargez les pages ouvertes.","Check the filter status, then reload open pages."),Toast.LENGTH_LONG).show();});
  if(networkWanted()&&networkActive&&!"about:blank".equals(page))menuRow(body,"globe",tr("Recharger avec le filtre","Reload with filter"),tr("Arrête les scripts précédemment chargés","Stops previously loaded scripts"),()->{ref[0].dismiss();reset();session.reload();});
  body.addView(styled(tr("Ce filtre est indépendant du DNS et des réglages par onglet. Il ne rend pas anonyme. Les adresses locales restent accessibles. Les scripts déjà chargés nécessitent un rechargement.","This filter is independent of DNS and tab settings. It does not make you anonymous. Local addresses remain accessible. Reload pages to stop previously loaded scripts."),13,false,mutedInk()));
  ref[0]=sheet(body,true);
 }
 private void protectionProfiles(){
  LinearLayout body=sheetBody();final AlertDialog[] ref={null};
  heading(body,tr("Votre navigation, votre choix","Your browsing, your choice"),tr("Pour cet onglet","For this tab"),()->ref[0].dismiss());
  menuRow(body,"globe",tr("Compatibilité","Compatibility"),tr("Moins de blocages. Les sites peuvent afficher davantage de publicités et vous suivre.","Fewer blocks. Sites may show more ads and track you."),()->{ref[0].dismiss();chooseProtection(false,false);});
  menuRow(body,"shield",tr("Équilibrée","Balanced"),tr("Réduit le suivi publicitaire et masque les emplacements identifiés. Certains sites peuvent demander un ajustement.","Reduces tracking and hides known ad slots. Some sites may need adjustments."),()->{ref[0].dismiss();chooseProtection(true,true);});
  menuRow(body,"settings",tr("Personnalisée","Custom"),tr("Choisissez séparément le filtrage, les redirections et le DNS.","Choose filtering, redirects and DNS separately."),()->{ref[0].dismiss();protectionMenu();});
  TextView note=styled(tr("Ces réglages ne rendent pas anonyme. Le DNS et le filtre avancé se règlent séparément pour tout le navigateur.","These settings do not make you anonymous. DNS and the advanced filter are configured separately for the entire browser."),13,false,mutedInk());body.addView(note);
  ref[0]=sheet(body,true);
 }
 void chooseProtection(boolean tracking,boolean cosmetic){
  if(session==null||activeTab==null)return;
  session.getSettings().setUseTrackingProtection(tracking);activeTab.cosmetic=cosmetic;
  if(!"about:blank".equals(page)){reset();session.reload();}
 }
 boolean protectionTracking(){return session!=null&&session.getSettings().getUseTrackingProtection();}
 boolean protectionCosmetic(){return activeTab!=null&&activeTab.cosmetic;}
 private String dnsLabel(String kind){
  if(BrowserNetworkPolicy.FILTERED.equals(kind))return tr("AdGuard · avec filtrage","AdGuard · filtering");
  if(BrowserNetworkPolicy.UNFILTERED.equals(kind))return tr("AdGuard · sans filtrage","AdGuard · no filtering");
  if(BrowserNetworkPolicy.CUSTOM.equals(kind))return tr("DNS de votre choix","Your DNS provider");
  return tr("DNS du téléphone","Device DNS");
 }
 AlertDialog dnsMenu(){
  LinearLayout body=sheetBody();final AlertDialog[] ref={null};BrowserNetworkPolicy selected=BrowserRuntime.policy(this);
  heading(body,tr("Connexion et confidentialité","Connection and privacy"),tr("Pour tous les onglets Zacte Browser","For all Zacte Browser tabs"),()->ref[0].dismiss());
  TextView current=styled(tr("Actuel : ","Current: ")+dnsLabel(selected.kind),15,true,ink());body.addView(current);
  menuRow(body,"smartphone",dnsLabel("system"),tr("Utilise les réglages du téléphone. Utile sur un Wi-Fi privé ou professionnel.","Uses device settings. Useful on private or workplace Wi-Fi."),()->{ref[0].dismiss();applyDns(BrowserNetworkPolicy.of("system","",false));});
  menuRow(body,"shield",dnsLabel("filtered"),tr("Demande à AdGuard de bloquer des adresses de publicités, de pisteurs et de sites dangereux.","Asks AdGuard to block addresses of ads, trackers and harmful sites."),()->{ref[0].dismiss();dnsOptions("filtered");});
  menuRow(body,"lock",dnsLabel("unfiltered"),tr("Chiffre les demandes d'adresse des sites, sans filtrage publicitaire par ce service.","Encrypts website address lookups, without ad filtering by this service."),()->{ref[0].dismiss();dnsOptions("unfiltered");});
  menuRow(body,"settings",dnsLabel("custom"),tr("Utilisez le fournisseur DNS chiffré que vous préférez.","Use your preferred encrypted DNS provider."),()->{ref[0].dismiss();dnsOptions("custom");});
  body.addView(styled(tr("Le fournisseur choisi reçoit les noms de sites demandés. Ce n'est pas un VPN : votre adresse IP reste visible. Zacte Connect et les autres applications gardent leur réseau habituel.","The chosen provider receives requested site names. This is not a VPN: your IP address stays visible. Zacte Connect and other apps keep their usual network."),13,false,mutedInk()));
  ref[0]=sheet(body,true);return ref[0];
 }
 private void dnsOptions(String kind){
  LinearLayout form=sheetBody();BrowserNetworkPolicy old=BrowserRuntime.policy(this);
  EditText endpoint=org.zapnoria.remote.FormFields.input(new EditText(this),form());endpoint.setSingleLine(true);endpoint.setSaveEnabled(false);endpoint.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_URI);endpoint.setHint("https://…/dns-query");
  if(BrowserNetworkPolicy.CUSTOM.equals(kind)){if(BrowserNetworkPolicy.CUSTOM.equals(old.kind))endpoint.setText(old.uri);form.addView(endpoint);}
  CheckBox fallback=new CheckBox(this);org.zapnoria.remote.FormFields.check(fallback,form());fallback.setText(tr("Utiliser le DNS du téléphone en cas d'échec","Use device DNS if the chosen service fails"));fallback.setChecked(BrowserNetworkPolicy.SYSTEM.equals(old.kind)||old.fallback);form.addView(fallback);
  form.addView(styled(tr("Activé : meilleure compatibilité, mais certaines demandes peuvent échapper au DNS choisi. Désactivé : certains sites peuvent ne plus s'ouvrir. La diffusion Zacte utilise toujours le réseau local habituel.","On: better compatibility, but some lookups may bypass the selected DNS. Off: some sites may stop opening. Zacte casting still uses the usual local network."),14,false,ink()));
  AlertDialog d=dialogBuilder().setTitle(dnsLabel(kind)).setView(form).setNegativeButton(android.R.string.cancel,null).setPositiveButton(tr("Appliquer","Apply"),null).create();d.show();
  d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{try{BrowserNetworkPolicy p=BrowserNetworkPolicy.of(kind,endpoint.getText().toString(),fallback.isChecked());applyDns(p);d.dismiss();}catch(IllegalArgumentException e){endpoint.setError(tr("Adresse HTTPS valide requise","Valid HTTPS address required"));}});
 }
 void applyDns(BrowserNetworkPolicy p){
  BrowserRuntime.choose(this,p);
  Toast.makeText(this,tr("DNS choisi enregistré. Les prochaines connexions utiliseront ce réglage.","DNS choice saved. Future connections use this setting."),Toast.LENGTH_LONG).show();
 }
 String dnsKind(){return BrowserRuntime.policy(this).kind;}
 private void languageMenu(){
  String[] options={tr("Système","System"),"Français","English"};String[] codes={"system","fr","en"};
  String current=getPreferences(MODE_PRIVATE).getString("language","system");int selected=java.util.Arrays.asList(codes).indexOf(current);
  dialogBuilder().setTitle(tr("Langue","Language")).setSingleChoiceItems(options,selected,(d,i)->{
   d.dismiss();if(codes[i].equals(current))return;
   dialogBuilder().setMessage(tr("Appliquer la langue et rouvrir l’accueil ?","Apply language and reopen the home screen?")).setNegativeButton(android.R.string.cancel,null).setPositiveButton(android.R.string.ok,(x,y)->{getPreferences(MODE_PRIVATE).edit().putString("language",codes[i]).apply();recreate();}).show();
  }).setNegativeButton(android.R.string.cancel,null).show();
 }
 AlertDialog showAbout(){
  LinearLayout body=sheetBody();final AlertDialog[] ref={null};heading(body,tr("À propos","About"),"Zacte Browser · 0.1.5",()->ref[0].dismiss());
  LinearLayout brandCard=new LinearLayout(this);brandCard.setOrientation(LinearLayout.VERTICAL);brandCard.setGravity(Gravity.CENTER);brandCard.setPadding(dp(16),dp(20),dp(16),dp(20));brandCard.setBackground(round(lightMode()?0xfff2f2f7:0xff2c2c2e,20));
  ImageView logo=new ImageView(this);logo.setImageResource(R.drawable.zacte_icon);brandCard.addView(logo,new LinearLayout.LayoutParams(dp(58),dp(58)));
  brandCard.addView(styled("Zacte",32,true,ink()));TextView slogan=styled("THE END OF ENDLESS.\nTHE RIGHT TO ZAP.",14,true,green());slogan.setGravity(Gravity.CENTER);brandCard.addView(slogan);body.addView(brandCard);
  TextView description=styled(tr("Zacte Browser est un navigateur indépendant conçu pour reprendre le contrôle de votre temps et de vos médias. La suite Zacte réunit Browser, Player, Remote et Connect pour retrouver vos contenus sur vos écrans.","Zacte Browser is an independent browser built to reclaim your time and media. Zacte brings Browser, Player, Remote and Connect together across your screens."),15,false,ink());description.setPadding(dp(8),dp(14),dp(8),dp(16));body.addView(description);
  body.addView(styled(tr("Technologies et crédits","Technology and credits"),18,true,ink()));
  for(String credit:new String[]{"Mozilla · GeckoView / Gecko","Android Open Source Project · Android SDK","AndroidX · Media3 / ExoPlayer","Java · JavaScript · WebExtensions · SVG","Zacte Connect · TCP / HMAC-SHA256 / AES-GCM","Zacte Player desktop · Electron / Chromium","Web Player · HLS.js / dash.js / mpegts.js","Tests et build · FFmpeg / Gradle / GitHub Actions / Playwright / AndroidX Test"}){
   TextView line=styled(credit,13,false,mutedInk());line.setPadding(dp(8),dp(7),dp(8),dp(7));body.addView(line);
  }
  body.addView(styled("AGPL-3.0-only",16,true,ink()));
  TextView licensing=styled(tr("Code original AIO nouvellement licencié sous AGPLv3. Licences antérieures et licences des composants tiers conservées.","Original AIO code newly licensed under AGPLv3. Earlier grants and third-party licenses remain valid."),13,false,mutedInk());licensing.setPadding(dp(8),dp(7),dp(8),dp(7));body.addView(licensing);
  menuRow(body,"info",tr("Code source, dépendances et licences","Source, dependencies and licenses"),"github.com/sdev-ch/zacte",()->{ref[0].dismiss();open("https://github.com/sdev-ch/zacte/blob/release/0.1.5/LICENSES/README.md");});
  FrameLayout aioCard=new FrameLayout(this);aioCard.setBackground(round(lightMode()?0xfff2f2f7:0xff2c2c2e,20));aioCard.setClipToOutline(true);
  ImageView watermark=new ImageView(this);watermark.setImageResource(R.drawable.aio_signature);watermark.setColorFilter(green());watermark.setAlpha(.11f);FrameLayout.LayoutParams wm=new FrameLayout.LayoutParams(dp(220),dp(144),Gravity.END|Gravity.CENTER_VERTICAL);aioCard.addView(watermark,wm);
  LinearLayout words=new LinearLayout(this);words.setOrientation(LinearLayout.VERTICAL);words.setPadding(dp(18),dp(20),dp(18),dp(20));words.addView(styled("AIO",30,true,ink()));words.addView(styled(tr("Ingénierie humaine · IA · Open source","Human engineering · AI · Open source"),14,false,ink()));words.addView(styled("aio.sdev.ch",14,true,green()));aioCard.addView(words,new FrameLayout.LayoutParams(-1,-2));aioCard.setOnClickListener(v->{ref[0].dismiss();open("https://aio.sdev.ch/");});body.addView(aioCard);
  ref[0]=sheet(body,false);
  if(ValueAnimator.areAnimatorsEnabled()){android.animation.ObjectAnimator anim=android.animation.ObjectAnimator.ofFloat(watermark,"alpha",.08f,.19f);anim.setDuration(2300);anim.setRepeatMode(ValueAnimator.REVERSE);anim.setRepeatCount(ValueAnimator.INFINITE);ref[0].setOnDismissListener(x->anim.cancel());anim.start();}
  return ref[0];
 }
 private void applySystemBars(){
  boolean light=lightMode();int flags=View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
  if(Build.VERSION.SDK_INT>=30){WindowInsetsController controller=getWindow().getInsetsController();if(controller!=null){int mask=WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS|WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;controller.setSystemBarsAppearance(light?mask:0,mask);}}
  else {View decor=getWindow().getDecorView();decor.setSystemUiVisibility((decor.getSystemUiVisibility()&~flags)|(light?flags:0));}
 }
 @Override public void onWindowFocusChanged(boolean focused){super.onWindowFocusChanged(focused);if(focused&&root!=null)applySystemBars();}
 boolean systemBarAppearanceMatches(){if(Build.VERSION.SDK_INT>=30){WindowInsetsController controller=getWindow().getInsetsController();if(controller==null)return false;int mask=WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS|WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;return (controller.getSystemBarsAppearance()&mask)==(lightMode()?mask:0);}return true;}
 private void applyAppearance(){
  boolean light=lightMode();int accent=form().text,bg=form().background;
  root.setBackgroundColor(bg);if(pageFailure!=null){pageFailure.setBackgroundColor(bg);failureText.setTextColor(ink());failureBrand.setTextColor(ink());failureHelp.setTextColor(mutedInk());failureIcon.setImageDrawable(new ChromeIcon("reload",accent,dp(40)));}toolbar.setBackgroundColor(bg);actions.setBackgroundColor(bg);home.setBackgroundColor(bg);homeTitle.setTextColor(form().text);homeLead.setTextColor(form().secondaryText);homeKicker.setTextColor(form().text);homeReference.setTextColor(form().secondaryText);castState.setTextColor(accent);
  getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(bg);
  applySystemBars();
  address.setTextColor(form().text);address.setHintTextColor(form().secondaryText);
  status.setTextColor(accent);bar.setProgressTintList(ColorStateList.valueOf(accent));
  GradientDrawable field=new GradientDrawable();field.setColor(form().surface);field.setCornerRadius(dp(25));address.setBackgroundTintList(null);address.setBackground(focusSurface(field));
  for(Button button:buttons){GradientDrawable shape=new GradientDrawable();shape.setColor(form().surface);shape.setCornerRadius(dp(13));if(!iconButtons.containsKey(button)&&button!=tabButton)shape.setStroke(dp(1),form().controlBorder);else shape.setColor(Color.TRANSPARENT);button.setBackground(new android.graphics.drawable.RippleDrawable(ColorStateList.valueOf((form().text&0x00ffffff)|0x18000000),focusSurface(shape),null));button.setTextColor(new ColorStateList(new int[][]{new int[]{-android.R.attr.state_enabled},new int[]{}},new int[]{0xff8e8e93,accent}));}
  for(java.util.Map.Entry<Button,String> e:iconButtons.entrySet()){Button button=e.getKey();Drawable icon=new ChromeIcon(e.getValue(),"shield".equals(e.getValue())?accent:form().text,dp(24));button.setCompoundDrawablesWithIntrinsicBounds(null,icon,null,null);button.setGravity(Gravity.CENTER);button.setPadding(0,dp(12),0,0);}
  if(tabButton!=null){GradientDrawable counter=new GradientDrawable();counter.setColor(Color.TRANSPARENT);counter.setCornerRadius(dp(8));counter.setStroke(dp(1),form().secondaryText);android.graphics.drawable.InsetDrawable inset=new android.graphics.drawable.InsetDrawable(counter,dp(10),dp(10),dp(10),dp(10));tabButton.setBackground(new android.graphics.drawable.RippleDrawable(ColorStateList.valueOf((form().text&0x00ffffff)|0x18000000),inset,null));tabButton.setTextColor(form().text);tabButton.setTextSize(13);tabButton.setPadding(0,0,0,0);}
  homeOpen.setTextColor(form().text);
  status.setVisibility(inFullscreen||!showDiagnostics?View.GONE:View.VISIBLE);
 }
 void chooseAppearance(int value,boolean diagnostics){
  palette=themeIndex(value);showDiagnostics=diagnostics;
  getPreferences(MODE_PRIVATE).edit().putInt("palette",palette).putBoolean("diagnostics",diagnostics).apply();applyAppearance();
 }
 int appearancePalette(){return palette;}
 boolean diagnosticsVisible(){return showDiagnostics&&status.getVisibility()==View.VISIBLE;}
 private AlertDialog.Builder dialogBuilder(){return new AlertDialog.Builder(this,palette==6?R.style.ZacteDialogIntermediate:lightMode()?R.style.ZacteDialogLight:R.style.ZacteDialogDark);}
 boolean lightChrome(){return lightMode()&&address.getCurrentTextColor()==form().text;}
 private void appearanceMenu(){
  String[] names={tr("Sombre","Dark"),tr("Intermédiaire","Intermediate"),tr("Clair","Light")};int[] values={0,6,4};int selected=palette==0?0:palette==6?1:2;
  dialogBuilder().setTitle(tr("Apparence","Appearance")).setSingleChoiceItems(names,selected,(dialog,i)->{chooseAppearance(values[i],showDiagnostics);dialog.dismiss();}).setNegativeButton(android.R.string.cancel,null).show();
 }
 @Override public void onConfigurationChanged(Configuration config){
  super.onConfigurationChanged(config);
  // Resize the existing GeckoView. Never recreate tabs or reload media on rotation.
  if(root!=null){root.requestApplyInsets();root.requestLayout();}
  if(view!=null)view.requestLayout();
  applyAppearance();
  if(toolbar!=null)toolbar.setVisibility(inFullscreen?View.GONE:View.VISIBLE);
  if(actions!=null)actions.setVisibility(inFullscreen?View.GONE:View.VISIBLE);
  if(status!=null)updateMediaStatus();
 }
 boolean recoveredMediaDetected(){return fixture!=null&&(detectedMedia.sources(page,SystemClock.elapsedRealtime()).contains(fixture.directMediaUrl())||detectedMedia.sources(page,SystemClock.elapsedRealtime()).stream().anyMatch(s->fixture.ownsOrigin(s)&&s.endsWith("/redirect")));}
 boolean temporaryFixtureDetected(){return fixture!=null&&detectedMedia.sources(page,SystemClock.elapsedRealtime()).contains(fixture.temporaryMediaUrl());}
 void openTemporaryDetectedFixture(){if(temporaryFixtureDetected())openIsolated(fixture.temporaryMediaUrl(),true);}
 int detectedSourceCount(){return detectedMedia.sources(page,SystemClock.elapsedRealtime()).size();}
 void openDetectedFixture(){for(String source:detectedMedia.sources(page,SystemClock.elapsedRealtime()))if(fixture!=null&&fixture.ownsOrigin(source)){openIsolated(source,true);return;}}
 @Override public void onBackPressed(){if(homeVisible()&&!"about:blank".equals(page)){home.setVisibility(View.GONE);if(activeTab!=null)activeTab.home=false;}else if(session!=null&&canBack)session.goBack();else super.onBackPressed();}
 @Override protected void onPause(){if(scanView!=null)scanView.pause();super.onPause();}
 @Override protected void onResume(){super.onResume();if(scanView!=null)scanView.resume();}
 @Override protected void onStop(){if(nativePanel!=null)nativePanel.pause();super.onStop();}
 @Override protected void onDestroy(){closed=true;if(screenDiscovery!=null)screenDiscovery.close();if(scanDialog!=null)scanDialog.dismiss();if(networkPort!=null){networkPort.disconnect();networkPort=null;}pendingShared=null;if(linkDialog!=null)linkDialog.dismiss();if(nativePanel!=null)nativePanel.close();auditSessions.clear();receiver=null;cancelCast=true;castWorker.shutdownNow();ui.removeCallbacksAndMessages(null);if(session!=null){view.releaseSession();session=null;}for(Tab tab:tabs)tab.session.close();tabs.clear();activeTab=null;if(fixture!=null)fixture.close();super.onDestroy();}
}
