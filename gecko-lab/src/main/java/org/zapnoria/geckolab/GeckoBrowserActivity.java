/* SPDX-License-Identifier: Apache-2.0 */
package org.zapnoria.geckolab;
import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.Color;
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

/** Single Gecko browser session; the diagnostics are hints, never a cast claim. */
public final class GeckoBrowserActivity extends Activity {
 private GeckoSession session;private GeckoView view;private EditText address;private TextView status;
 private LinearLayout root,toolbar,actions;private ProgressBar bar;private Button back,forward;
 private FixtureServer fixture;private boolean closed,desktop,initialized,canBack,canForward,pinned;
 private String page="about:blank";private int observed,redirects,errors,proofs,matched;private long lastProof;private int contentReady,playerUpdates;private String lastPlayerState="none";private int blockedNavigations,blockedPopups;private long lastLocalPlayback;private int safeTop,safeBottom,safeLeft,safeRight;
 private final Handler ui=new Handler(Looper.getMainLooper());
 private boolean fr;
 private int palette;private boolean showDiagnostics=true,inFullscreen;private TextView brand;private Button go;private final java.util.ArrayList<Button> buttons=new java.util.ArrayList<>();
 private FrameLayout viewport;private ScrollView home;private TextView homeTitle,homeLead,homeKicker,castState;private Button homeOpen,homeCast;
 private final ExecutorService castWorker=Executors.newSingleThreadExecutor();
 private volatile boolean cancelCast;private boolean castBusy;private PairingCode receiver;
 private static final int[] ACCENTS={0xff25d366,0xff8af3a7,0xff81b9ff,0xffe8c17a,0xff087f3e};
 private String tr(String french,String english){return fr?french:english;}
 private int dp(int x){return (int)(x*getResources().getDisplayMetrics().density+.5f);}
 private Button button(String text,String desc,Runnable work){Button v=new Button(this);v.setText(text);v.setAllCaps(false);v.setContentDescription(desc);v.setMinWidth(0);v.setMinimumWidth(0);v.setPadding(dp(8),0,dp(8),0);v.setOnClickListener(w->work.run());buttons.add(v);return v;}
 private void add(LinearLayout row,Button b){row.addView(b,new LinearLayout.LayoutParams(0,dp(48),1));}
 @Override public void onCreate(Bundle state){
  super.onCreate(state);fr="fr".equals(getResources().getConfiguration().getLocales().get(0).getLanguage());
  desktop=getPreferences(MODE_PRIVATE).getBoolean("desktop",false);
  palette=Math.max(0,Math.min(ACCENTS.length-1,getPreferences(MODE_PRIVATE).getInt("palette",0)));showDiagnostics=getPreferences(MODE_PRIVATE).getBoolean("diagnostics",false);
  if(Build.VERSION.SDK_INT>=30)getWindow().setDecorFitsSystemWindows(false);
  root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(0xff101b26);
  toolbar=new LinearLayout(this);toolbar.setGravity(Gravity.CENTER_VERTICAL);toolbar.setPadding(dp(8),dp(6),dp(8),dp(6));
  brand=new TextView(this);brand.setText("Z");brand.setTextSize(23);brand.setTypeface(null,android.graphics.Typeface.BOLD);brand.setGravity(Gravity.CENTER);brand.setContentDescription(tr("Accueil Zacte","Zacte home"));brand.setOnClickListener(v->showHome());toolbar.addView(brand,new LinearLayout.LayoutParams(dp(48),dp(48)));
  address=new EditText(this);address.setSingleLine(true);address.setTextColor(Color.WHITE);address.setHintTextColor(0xffb9c8d2);address.setHint(tr("Adresse HTTPS","HTTPS address"));address.setTextSize(15);address.setPadding(dp(12),0,dp(12),0);address.setSelectAllOnFocus(true);address.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_URI);address.setImeOptions(EditorInfo.IME_ACTION_GO);
  toolbar.addView(address,new LinearLayout.LayoutParams(0,dp(50),1));go=button("→",tr("Ouvrir","Open"),()->open(address.getText().toString()));toolbar.addView(go,new LinearLayout.LayoutParams(dp(54),dp(50)));
  address.setOnEditorActionListener((v,id,event)->{if(id==EditorInfo.IME_ACTION_GO){open(address.getText().toString());return true;}return false;});
  root.addView(toolbar);bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(100);bar.setVisibility(View.GONE);root.addView(bar,new LinearLayout.LayoutParams(-1,dp(3)));
  viewport=new FrameLayout(this);view=new GeckoView(this);view.setTag("gecko_browser_view");viewport.addView(view,new FrameLayout.LayoutParams(-1,-1));root.addView(viewport,new LinearLayout.LayoutParams(-1,0,1));buildHome();
  status=new TextView(this);status.setTextColor(0xffb9e5db);status.setTextSize(12);status.setPadding(dp(12),dp(8),dp(12),dp(8));status.setMaxLines(2);status.setOnClickListener(v->mediaDetails());status.setContentDescription(tr("État des médias et protections","Media and protection status"));root.addView(status);
  actions=new LinearLayout(this);back=button("‹",tr("Retour","Back"),()->{if(canBack)session.goBack();});forward=button("›",tr("Suivant","Forward"),()->{if(canForward)session.goForward();});back.setEnabled(false);forward.setEnabled(false);
  add(actions,back);add(actions,forward);add(actions,button("↻",tr("Actualiser","Reload"),()->{if(initialized){pinned=false;session.reload();}}));add(actions,button(tr("Média","Media"),tr("État du média et diffusion","Media status and casting"),this::mediaDetails));add(actions,button("⋯",tr("Options","Options"),this::menu));actions.setPadding(dp(8),dp(4),dp(8),dp(6));root.addView(actions);setContentView(root);installInsets();applyAppearance();
  try{
   GeckoSessionSettings cfg=new GeckoSessionSettings.Builder().userAgentMode(desktop?GeckoSessionSettings.USER_AGENT_MODE_DESKTOP:GeckoSessionSettings.USER_AGENT_MODE_MOBILE).viewportMode(desktop?GeckoSessionSettings.VIEWPORT_MODE_DESKTOP:GeckoSessionSettings.VIEWPORT_MODE_MOBILE).build();
   session=new GeckoSession(cfg);
   session.setNavigationDelegate(new GeckoSession.NavigationDelegate(){
    @Override public GeckoResult<AllowOrDeny> onLoadRequest(GeckoSession s,LoadRequest req){
     boolean allow=allowed(req.uri)&&(!pinned||sameHost(page,req.uri)||req.hasUserGesture);
     if(!allow)blockedNavigations++;
     return GeckoResult.fromValue(allow?AllowOrDeny.ALLOW:AllowOrDeny.DENY);
    }
    @Override public GeckoResult<GeckoSession> onNewSession(GeckoSession s,String uri){blockedPopups++;return null;}
    @Override public void onLocationChange(GeckoSession s,String url,List<GeckoSession.PermissionDelegate.ContentPermission> perms,Boolean gesture){
     if(url!=null&&allowed(url)){if(!"about:blank".equals(url))home.setVisibility(View.GONE);page=url;if(!address.hasFocus())address.setText(url.equals("about:blank")?"":url);}
    }
    @Override public void onCanGoBack(GeckoSession s,boolean value){canBack=value;back.setEnabled(value);}
    @Override public void onCanGoForward(GeckoSession s,boolean value){canForward=value;forward.setEnabled(value);}
   });
   session.setProgressDelegate(new GeckoSession.ProgressDelegate(){
    @Override public void onProgressChange(GeckoSession s,int progress){bar.setProgress(progress);bar.setVisibility(progress<100?View.VISIBLE:View.GONE);}
   });
   session.setContentDelegate(new GeckoSession.ContentDelegate(){
    @Override public void onFullScreen(GeckoSession s,boolean full){toolbar.setVisibility(full?View.GONE:View.VISIBLE);actions.setVisibility(full?View.GONE:View.VISIBLE);inFullscreen=full;status.setVisibility(full||!showDiagnostics?View.GONE:View.VISIBLE);}
   });
   session.setPermissionDelegate(new GeckoSession.PermissionDelegate(){
    @Override public GeckoResult<Integer> onContentPermissionRequest(GeckoSession s,ContentPermission perm){
     boolean allow=perm.permission==PERMISSION_AUTOPLAY_INAUDIBLE&&(https(perm.uri)||(fixture!=null&&fixture.ownsOrigin(perm.uri)));
     return GeckoResult.fromValue(allow?ContentPermission.VALUE_ALLOW:ContentPermission.VALUE_DENY);
    }
   });
   GeckoRuntime runtime=BrowserRuntime.get(this);session.open(runtime);view.setSession(session);
   runtime.getWebExtensionController().ensureBuiltIn("resource://android/assets/browser-audit/","gecko-browser@zapnoria.org").accept(ext->{
    if(closed)return;
    ext.setMessageDelegate(new WebExtension.MessageDelegate(){
     @Override public GeckoResult<Object> onMessage(String name,Object message,WebExtension.MessageSender sender){
      if(!closed&&"zapnoria_browser".equals(name)&&sender.session==null&&message instanceof JSONObject){JSONObject m=(JSONObject)message;runOnUiThread(()->{if(!closed)record(m);});}return null;
     }
    },"zapnoria_browser");
    // A newly opened session already starts blank. Do not enqueue a blank navigation that can race the first requested page.
    initialized=true;status.setText(tr("GeckoView prêt · saisir une adresse","GeckoView ready · enter an address"));
   },e->{if(!closed)status.setText(tr("Échec de l'analyseur : ","Auditor failed: ")+e.getClass().getSimpleName());});
  }catch(Exception e){status.setText(tr("Échec du moteur : ","Engine failed: ")+e.getClass().getSimpleName());}
  ui.postDelayed(refresh,1000);
 }
 private TextView homeText(String text,int size,boolean bold){
  TextView t=new TextView(this);t.setText(text);t.setTextSize(size);if(bold)t.setTypeface(android.graphics.Typeface.create("sans-serif-medium",android.graphics.Typeface.NORMAL));return t;
 }
 private void buildHome(){
  home=new ScrollView(this);home.setFillViewport(true);home.setTag("zacte_home");
  LinearLayout content=new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);content.setGravity(Gravity.CENTER_VERTICAL);content.setPadding(dp(24),dp(24),dp(24),dp(24));home.addView(content,new ScrollView.LayoutParams(-1,-2));
  ImageView icon=new ImageView(this);icon.setImageResource(R.drawable.zacte_icon);icon.setContentDescription("Zacte");content.addView(icon,new LinearLayout.LayoutParams(dp(72),dp(72)));
  homeKicker=homeText("ZACTE BROWSER",12,true);homeKicker.setLetterSpacing(.16f);homeKicker.setPadding(0,dp(24),0,dp(8));content.addView(homeKicker);
  homeTitle=homeText(tr("À vous de choisir.","Your media.\nYour move."),36,true);content.addView(homeTitle);
  homeLead=homeText(tr("Naviguez. Regardez. Zappez.\nRetrouvez votre temps.","Browse. Watch. Zap.\nTake back your time."),16,false);homeLead.setPadding(0,dp(12),0,dp(24));content.addView(homeLead);
  homeOpen=button(tr("Ouvrir une adresse","Open an address"),tr("Saisir une adresse web","Enter web address"),()->{address.requestFocus();((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).showSoftInput(address,InputMethodManager.SHOW_IMPLICIT);});
  content.addView(homeOpen,new LinearLayout.LayoutParams(-1,dp(54)));
  homeCast=button(tr("Diffuser un lien média","Send a media link"),tr("Diffuser un média direct vers Player","Send direct media to Player"),this::castLinkDialog);
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(54));lp.topMargin=dp(10);content.addView(homeCast,lp);
  castState=homeText("",13,false);castState.setPadding(0,dp(16),0,0);content.addView(castState);
  viewport.addView(home,new FrameLayout.LayoutParams(-1,-1));
 }
 private void showHome(){if(home!=null){home.setVisibility(View.VISIBLE);address.clearFocus();}}
 boolean homeVisible(){return home!=null&&home.getVisibility()==View.VISIBLE;}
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
   &&go.getHeight()>=dp(48)&&back.getHeight()>=dp(48);
 }
 String insetEvidence(){return "safe="+safeLeft+","+safeTop+","+safeRight+","+safeBottom+" root="+root.getWidth()+"x"+root.getHeight()+" toolbar="+toolbar.getTop()+" bottom="+actions.getBottom();}
 private static boolean https(String raw){try{URI u=new URI(raw);return "https".equalsIgnoreCase(u.getScheme())&&u.getHost()!=null&&u.getRawUserInfo()==null;}catch(Exception e){return false;}}
 private boolean allowed(String uri){return "about:blank".equals(uri)||https(uri)||(fixture!=null&&fixture.ownsOrigin(uri));}
 private static boolean sameHost(String a,String b){try{return java.util.Objects.equals(new URI(a).getHost(),new URI(b).getHost());}catch(Exception e){return false;}}
 private void open(String raw){
  if(!initialized)return;String u=raw.trim();if(u.isEmpty())return;
  if(!u.contains("://"))u="https://"+u;
  if(!https(u)){status.setText(tr("Adresse HTTPS invalide","Invalid HTTPS address"));return;}
  pinned=false;reset();home.setVisibility(View.GONE);address.clearFocus();((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(address.getWindowToken(),0);session.loadUri(u);
 }
 void startFixture(){
  if(!initialized)return;
  try{if(fixture!=null)fixture.close();fixture=new FixtureServer(this,"mp4");home.setVisibility(View.GONE);pinned=false;reset();session.loadUri(fixture.url());}
  catch(Exception e){status.setText(tr("Test local indisponible","Local test unavailable"));}
 }
 boolean testReady(){return initialized;}
 boolean fixturePassed(){return fixture!=null&&fixture.mediaCount()>0&&fixture.redirectCount()>0&&fixture.errorCount()>0&&matched>0&&proofs>0;}
 String fixtureEvidence(){return "initialized="+initialized+" observed="+observed+" redirects="+redirects+" errors="+errors+" proofs="+proofs+" matched="+matched+" contentReady="+contentReady+" playerUpdates="+playerUpdates+" lastPlayer="+lastPlayerState+" serverMedia="+(fixture==null?0:fixture.mediaCount())+" serverRedirects="+(fixture==null?0:fixture.redirectCount())+" serverErrors="+(fixture==null?0:fixture.errorCount());}
 private void reset(){observed=redirects=errors=proofs=matched=contentReady=playerUpdates=blockedNavigations=blockedPopups=0;lastProof=lastLocalPlayback=0;lastPlayerState="none";}
 private void record(JSONObject m){
  switch(m.optString("kind")){
   case "navigation":reset();break;
   case "content-ready":contentReady++;break;
   case "player-state":playerUpdates++;lastPlayerState="ready="+m.optInt("ready")+" network="+m.optInt("network")+" paused="+m.optBoolean("paused")+" width="+m.optInt("width")+" error="+m.optInt("error")+" position="+m.optInt("position");break;
   case "response":if(m.optBoolean("media"))observed++;if(m.optBoolean("error"))errors++;break;
   case "redirect":redirects++;break;
   case "failure":errors++;break;
   case "playback":if(m.optBoolean("progress")&&m.optBoolean("decoded")){lastLocalPlayback=SystemClock.elapsedRealtime();proofs++;lastProof=lastLocalPlayback;if(m.optBoolean("sourceMatched"))matched++;}break;
   case "local-playback":if(m.optBoolean("progress")&&m.optBoolean("decoded"))lastLocalPlayback=SystemClock.elapsedRealtime();break;
  }
 }
 private final Runnable refresh=new Runnable(){public void run(){if(closed)return;if(initialized){status.setText(mediaSummary());status.setVisibility(!inFullscreen&&(showDiagnostics||blockedNavigations+blockedPopups>0||localPlaying())?View.VISIBLE:View.GONE);}ui.postDelayed(this,1000);}};
 private boolean localPlaying(){return lastLocalPlayback>0&&SystemClock.elapsedRealtime()-lastLocalPlayback<5000;}
 private String mediaSummary(){return (localPlaying()?tr("Lecture active","Playing"):tr("Lecture non confirmée","Playback unconfirmed"))+" · "+(matched>0?tr("Source corrélée","Source correlated"):tr("Source non confirmée","Source unconfirmed"))+" · "+tr("Blocages ","Blocks ")+(blockedNavigations+blockedPopups);}
 private void mediaDetails(){
  dialogBuilder().setTitle(tr("Médias et protections","Media and protection"))
   .setMessage(mediaSummary()+"\n\n"+tr("Réponses média : ","Media responses: ")+observed+"\n"+tr("Redirections observées : ","Observed redirects: ")+redirects+"\n"+tr("Erreurs réseau : ","Network errors: ")+errors+"\n"+tr("Navigations refusées : ","Denied navigations: ")+blockedNavigations+"\n"+tr("Nouvelles fenêtres refusées : ","Denied new windows: ")+blockedPopups+"\n\n"+tr("Les blocages ne sont pas un compteur de publicités. Le transfert manuel nécessite un lien média compatible choisi par vous.","Blocks are not an ad count. Manual handoff requires a compatible media link chosen by you."))
   .setPositiveButton(tr("Lien média","Media link"),(d,i)->castLinkDialog()).setNegativeButton(tr("Fermer","Close"),null).setNeutralButton(tr("Diffuser l’écran","Cast screen"),(d,i)->castScreen()).show();
 }
 private void castLinkDialog(){
  if(castBusy){Toast.makeText(this,tr("Diffusion en cours","Transfer in progress"),Toast.LENGTH_SHORT).show();return;}
  LinearLayout form=new LinearLayout(this);form.setOrientation(LinearLayout.VERTICAL);form.setPadding(dp(20),dp(10),dp(20),0);
  EditText link=new EditText(this);link.setHint(tr("Lien HTTPS direct du média","Direct HTTPS media link"));link.setSingleLine(true);link.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_URI);form.addView(link);
  EditText pairing=new EditText(this);pairing.setHint(tr("Code complet Player TV / PC","Full TV / PC Player code"));pairing.setSingleLine(true);pairing.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);form.addView(pairing);
  AlertDialog dialog=dialogBuilder().setTitle(tr("Diffuser sur Zacte Player","Send to Zacte Player"))
   .setMessage(tr("Choisissez un lien média direct autorisé. Sur Player, ouvrez Appareils connectés pour obtenir le code. Aucun compte ni cookie n’est transféré.","Choose an authorized direct media link. On Player, open Connected devices for the pairing code. No account or cookies are transferred."))
   .setView(form).setNegativeButton(android.R.string.cancel,null).setPositiveButton(tr("Diffuser","Send"),null).create();
  dialog.setOnShowListener(v->dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(x->{
   String url=link.getText().toString().trim();
   if(!BrowserCast.validSource(url)){link.setError(tr("Lien HTTPS direct sans paramètres privés requis","Direct HTTPS link without private parameters required"));return;}
   PairingCode target;
   try{target=PairingCode.parse(pairing.getText().toString().trim());}catch(Exception e){pairing.setError(tr("Code invalide","Invalid code"));return;}
   dialog.dismiss();startCast(target,url);
  }));dialog.show();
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
 private void startCast(PairingCode target,String url){
  if(castBusy)return;castBusy=true;cancelCast=false;
  TextView result=new TextView(this);result.setPadding(dp(24),dp(12),dp(24),dp(12));result.setText(receiptText("connecting"));
  AlertDialog progress=dialogBuilder().setTitle("Zacte Connect").setView(result).setNegativeButton(tr("Arrêter le suivi","Stop tracking"),(d,i)->cancelCast=true).create();
  progress.setOnCancelListener(d->cancelCast=true);progress.show();
  castWorker.execute(()->{
   String finalState;
   try{finalState=BrowserCast.run(BrowserCast.receiver(target),url,()->cancelCast||Thread.currentThread().isInterrupted(),state->ui.post(()->{if(!closed)result.setText(receiptText(state));}),()->Thread.sleep(900));}
   catch(Exception e){finalState="failed";}
   String state=finalState;ui.post(()->{if(closed)return;castBusy=false;result.setText(receiptText(state));castState.setText(receiptText(state));if(progress.isShowing())progress.getButton(AlertDialog.BUTTON_NEGATIVE).setText(tr("Fermer","Close"));});
  });
 }
 private void castScreen(){try{startActivity(new Intent(Settings.ACTION_CAST_SETTINGS));}catch(Exception e){dialogBuilder().setMessage(tr("Ouvre la diffusion d'écran dans les réglages Android.","Open screen casting in Android settings.")).setPositiveButton(android.R.string.ok,null).show();}}
 private void menu(){
  String[] labels={tr("Profil mobile / ordinateur","Mobile / desktop profile"),tr("Protection de page","Page protection"),tr("Test multimédia local","Local media test"),tr("Personnalisation","Appearance"),tr("À propos","About")};
  dialogBuilder().setTitle("Zacte Browser").setItems(labels,(dialog,i)->{
   if(i==0&&initialized){desktop=!desktop;getPreferences(MODE_PRIVATE).edit().putBoolean("desktop",desktop).apply();session.getSettings().setUserAgentMode(desktop?GeckoSessionSettings.USER_AGENT_MODE_DESKTOP:GeckoSessionSettings.USER_AGENT_MODE_MOBILE);session.getSettings().setViewportMode(desktop?GeckoSessionSettings.VIEWPORT_MODE_DESKTOP:GeckoSessionSettings.VIEWPORT_MODE_MOBILE);pinned=false;reset();session.reload();}
   else if(i==1){pinned=!pinned;Toast.makeText(this,pinned?tr("Protection activée","Protection enabled"):tr("Protection désactivée","Protection disabled"),Toast.LENGTH_SHORT).show();}
   else if(i==2)startFixture();
   else if(i==3)appearanceMenu();
   else if(i==4)dialogBuilder().setTitle("Zacte 0.1.4 · AIO").setMessage(tr("THE END OF ENDLESS.\nTHE RIGHT TO ZAP.\n\nPréversion physique GeckoView. Diagnostic réseau local à l'appareil, navigation HTTPS, diffusion d'écran Android. Le transfert manuel par lien direct est expérimental ; identification automatique et validation physique restent ouvertes.","THE END OF ENDLESS.\nTHE RIGHT TO ZAP.\n\nGeckoView physical preview. On-device network diagnostics, HTTPS browsing, Android screen casting. Manual direct-link handoff is experimental; automatic selection and physical validation remain open.")+"\nhttps://aio.sdev.ch").setPositiveButton(android.R.string.ok,null).show();
  }).show();
 }
 private void applyAppearance(){
  boolean light=palette==4;int accent=ACCENTS[palette],bg=light?0xfff4f9f5:palette==1?0xff000000:0xff0b1712;
  root.setBackgroundColor(bg);toolbar.setBackgroundColor(bg);actions.setBackgroundColor(bg);home.setBackgroundColor(bg);homeTitle.setTextColor(light?0xff14291d:0xfff0fff5);homeLead.setTextColor(light?0xff496456:0xffa6bcaf);homeKicker.setTextColor(accent);castState.setTextColor(accent);
  getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(bg);
  if(Build.VERSION.SDK_INT>=30){WindowInsetsController controller=getWindow().getInsetsController();if(controller!=null){int mask=WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS|WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;controller.setSystemBarsAppearance(light?mask:0,mask);}}else getWindow().getDecorView().setSystemUiVisibility(light?View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR:0);
  address.setTextColor(light?0xff14291d:Color.WHITE);address.setHintTextColor(light?0xff496456:0xffb9c8d2);
  brand.setTextColor(accent);status.setTextColor(accent);bar.setProgressTintList(ColorStateList.valueOf(accent));
  GradientDrawable field=new GradientDrawable();field.setColor(light?0xffffffff:0xff17271f);field.setCornerRadius(dp(16));field.setStroke(dp(1),light?0xffb8d5c2:0xff2c4838);address.setBackgroundTintList(null);address.setBackground(field);
  for(Button button:buttons){GradientDrawable shape=new GradientDrawable();shape.setColor(light?0xffffffff:0xff17271f);shape.setCornerRadius(dp(13));shape.setStroke(dp(1),light?0xffb8d5c2:0xff2c4838);button.setBackground(new android.graphics.drawable.RippleDrawable(ColorStateList.valueOf(light?0x20087f3e:0x3025d366),shape,null));button.setTextColor(new ColorStateList(new int[][]{new int[]{-android.R.attr.state_enabled},new int[]{}},new int[]{0xff77827a,accent}));}
  homeOpen.setBackgroundTintList(ColorStateList.valueOf(0xff25d366));homeOpen.setTextColor(0xff082516);
  status.setVisibility(inFullscreen||!showDiagnostics?View.GONE:View.VISIBLE);
 }
 void chooseAppearance(int value,boolean diagnostics){
  if(value<0||value>=ACCENTS.length)return;palette=value;showDiagnostics=diagnostics;
  getPreferences(MODE_PRIVATE).edit().putInt("palette",value).putBoolean("diagnostics",diagnostics).apply();applyAppearance();
 }
 int appearancePalette(){return palette;}
 boolean diagnosticsVisible(){return showDiagnostics&&status.getVisibility()==View.VISIBLE;}
 private AlertDialog.Builder dialogBuilder(){return palette==4?new AlertDialog.Builder(this,android.R.style.Theme_Material_Light_Dialog_Alert):new AlertDialog.Builder(this);}
 boolean lightChrome(){return palette==4&&address.getCurrentTextColor()==0xff14291d;}
 private void appearanceMenu(){
  String[] names={tr("Vert Zacte · sombre","Zacte green · dark"),tr("OLED noir","OLED black"),tr("Bleu calme","Calm blue"),tr("Ambre","Amber"),tr("Vert Zacte · clair","Zacte green · light")};
  dialogBuilder().setTitle(tr("Personnalisation","Appearance"))
    .setSingleChoiceItems(names,palette,(dialog,i)->{chooseAppearance(i,showDiagnostics);dialog.dismiss();})
    .setNeutralButton(showDiagnostics?tr("Masquer diagnostic","Hide diagnostics"):tr("Afficher diagnostic","Show diagnostics"),(dialog,i)->chooseAppearance(palette,!showDiagnostics))
    .setNegativeButton(android.R.string.cancel,null).show();
 }
 @Override public void onBackPressed(){if(session!=null&&canBack)session.goBack();else super.onBackPressed();}
 @Override protected void onDestroy(){closed=true;cancelCast=true;castWorker.shutdownNow();ui.removeCallbacksAndMessages(null);if(session!=null){view.releaseSession();session.close();session=null;}if(fixture!=null)fixture.close();super.onDestroy();}
}
