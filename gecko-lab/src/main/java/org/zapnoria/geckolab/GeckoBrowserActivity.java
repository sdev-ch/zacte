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

/** Single Gecko browser session; the diagnostics are hints, never a cast claim. */
public final class GeckoBrowserActivity extends Activity {
 private GeckoSession session;private GeckoView view;private EditText address;private TextView status;
 private LinearLayout root,toolbar,actions;private ProgressBar bar;private Button back,forward;
 private FixtureServer fixture;private boolean closed,desktop,initialized,canBack,canForward,pinned;
 private String page="about:blank";private int observed,redirects,errors,proofs,matched;private long lastProof;private int contentReady,playerUpdates;private String lastPlayerState="none";private int blockedNavigations,blockedPopups;private long lastLocalPlayback;private int safeTop,safeBottom,safeLeft,safeRight;
 private final Handler ui=new Handler(Looper.getMainLooper());
 private boolean fr;
 private int palette;private boolean showDiagnostics=true,inFullscreen;private TextView brand;private Button go;private final java.util.ArrayList<Button> buttons=new java.util.ArrayList<>();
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
  brand=new TextView(this);brand.setText("Z");brand.setTextSize(23);brand.setTypeface(null,android.graphics.Typeface.BOLD);brand.setGravity(Gravity.CENTER);brand.setContentDescription("Zacte");toolbar.addView(brand,new LinearLayout.LayoutParams(dp(40),dp(44)));
  address=new EditText(this);address.setSingleLine(true);address.setTextColor(Color.WHITE);address.setHintTextColor(0xffb9c8d2);address.setHint(tr("Adresse HTTPS","HTTPS address"));address.setTextSize(15);address.setPadding(dp(12),0,dp(12),0);address.setSelectAllOnFocus(true);address.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_URI);address.setImeOptions(EditorInfo.IME_ACTION_GO);
  toolbar.addView(address,new LinearLayout.LayoutParams(0,dp(50),1));go=button("→",tr("Ouvrir","Open"),()->open(address.getText().toString()));toolbar.addView(go,new LinearLayout.LayoutParams(dp(54),dp(50)));
  address.setOnEditorActionListener((v,id,event)->{if(id==EditorInfo.IME_ACTION_GO){open(address.getText().toString());return true;}return false;});
  root.addView(toolbar);bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(100);bar.setVisibility(View.GONE);root.addView(bar,new LinearLayout.LayoutParams(-1,dp(3)));
  view=new GeckoView(this);view.setTag("gecko_browser_view");root.addView(view,new LinearLayout.LayoutParams(-1,0,1));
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
     if(url!=null&&allowed(url)){page=url;if(!address.hasFocus())address.setText(url.equals("about:blank")?"":url);}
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
  pinned=false;reset();address.clearFocus();((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(address.getWindowToken(),0);session.loadUri(u);
 }
 void startFixture(){
  if(!initialized)return;
  try{if(fixture!=null)fixture.close();fixture=new FixtureServer(this,"mp4");pinned=false;reset();session.loadUri(fixture.url());}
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
   .setMessage(mediaSummary()+"\n\n"+tr("Réponses média : ","Media responses: ")+observed+"\n"+tr("Redirections observées : ","Observed redirects: ")+redirects+"\n"+tr("Erreurs réseau : ","Network errors: ")+errors+"\n"+tr("Navigations refusées : ","Denied navigations: ")+blockedNavigations+"\n"+tr("Nouvelles fenêtres refusées : ","Denied new windows: ")+blockedPopups+"\n\n"+tr("Les blocages ne sont pas un compteur de publicités. Le transfert direct vers Player n'est pas encore disponible.","Blocks are not an ad count. Direct Player handoff is not yet available."))
   .setPositiveButton(tr("Fermer","Close"),null).setNeutralButton(tr("Diffuser l’écran","Cast screen"),(d,i)->castScreen()).show();
 }
 private void castScreen(){try{startActivity(new Intent(Settings.ACTION_CAST_SETTINGS));}catch(Exception e){dialogBuilder().setMessage(tr("Ouvre la diffusion d'écran dans les réglages Android.","Open screen casting in Android settings.")).setPositiveButton(android.R.string.ok,null).show();}}
 private void menu(){
  String[] labels={tr("Profil mobile / ordinateur","Mobile / desktop profile"),tr("Protection de page","Page protection"),tr("Test multimédia local","Local media test"),tr("Personnalisation","Appearance"),tr("À propos","About")};
  dialogBuilder().setTitle("Zacte Browser").setItems(labels,(dialog,i)->{
   if(i==0&&initialized){desktop=!desktop;getPreferences(MODE_PRIVATE).edit().putBoolean("desktop",desktop).apply();session.getSettings().setUserAgentMode(desktop?GeckoSessionSettings.USER_AGENT_MODE_DESKTOP:GeckoSessionSettings.USER_AGENT_MODE_MOBILE);session.getSettings().setViewportMode(desktop?GeckoSessionSettings.VIEWPORT_MODE_DESKTOP:GeckoSessionSettings.VIEWPORT_MODE_MOBILE);pinned=false;reset();session.reload();}
   else if(i==1){pinned=!pinned;Toast.makeText(this,pinned?tr("Protection activée","Protection enabled"):tr("Protection désactivée","Protection disabled"),Toast.LENGTH_SHORT).show();}
   else if(i==2)startFixture();
   else if(i==3)appearanceMenu();
   else if(i==4)dialogBuilder().setTitle("Zacte 0.1.4 · AIO").setMessage(tr("THE END OF ENDLESS.\nTHE RIGHT TO ZAP.\n\nPréversion physique GeckoView. Diagnostic réseau local à l'appareil, navigation HTTPS, diffusion d'écran Android. Le transfert direct de médias vers les récepteurs existants n'est pas encore intégré.","THE END OF ENDLESS.\nTHE RIGHT TO ZAP.\n\nGeckoView physical preview. On-device network diagnostics, HTTPS browsing, Android screen casting. Direct media handoff to existing receivers is not yet integrated.")+"\nhttps://aio.sdev.ch").setPositiveButton(android.R.string.ok,null).show();
  }).show();
 }
 private void applyAppearance(){
  boolean light=palette==4;int accent=ACCENTS[palette],bg=light?0xfff4f9f5:palette==1?0xff000000:0xff0b1712;
  root.setBackgroundColor(bg);toolbar.setBackgroundColor(bg);actions.setBackgroundColor(bg);
  getWindow().setStatusBarColor(bg);getWindow().setNavigationBarColor(bg);
  if(Build.VERSION.SDK_INT>=30){WindowInsetsController controller=getWindow().getInsetsController();if(controller!=null){int mask=WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS|WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;controller.setSystemBarsAppearance(light?mask:0,mask);}}else getWindow().getDecorView().setSystemUiVisibility(light?View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR:0);
  address.setTextColor(light?0xff14291d:Color.WHITE);address.setHintTextColor(light?0xff496456:0xffb9c8d2);
  brand.setTextColor(accent);status.setTextColor(accent);bar.setProgressTintList(ColorStateList.valueOf(accent));
  GradientDrawable field=new GradientDrawable();field.setColor(light?0xffffffff:0xff17271f);field.setCornerRadius(dp(16));field.setStroke(dp(1),light?0xffb8d5c2:0xff2c4838);address.setBackgroundTintList(null);address.setBackground(field);
  for(Button button:buttons){GradientDrawable shape=new GradientDrawable();shape.setColor(light?0xffffffff:0xff17271f);shape.setCornerRadius(dp(13));shape.setStroke(dp(1),light?0xffb8d5c2:0xff2c4838);button.setBackground(shape);button.setTextColor(new ColorStateList(new int[][]{new int[]{-android.R.attr.state_enabled},new int[]{}},new int[]{0xff77827a,accent}));}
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
 @Override protected void onDestroy(){closed=true;ui.removeCallbacksAndMessages(null);if(session!=null){view.releaseSession();session.close();session=null;}if(fixture!=null)fixture.close();super.onDestroy();}
}
