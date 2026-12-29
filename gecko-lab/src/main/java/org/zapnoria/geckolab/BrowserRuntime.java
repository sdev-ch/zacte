package org.zapnoria.geckolab;
import android.content.Context;
import org.mozilla.geckoview.GeckoRuntime;
import org.mozilla.geckoview.GeckoRuntimeSettings;
import org.mozilla.geckoview.ContentBlocking;
final class BrowserRuntime {
 private static GeckoRuntime runtime;
 static synchronized GeckoRuntime get(Context context){
  if(runtime==null)runtime=GeckoRuntime.create(context.getApplicationContext(),new GeckoRuntimeSettings.Builder().contentBlocking(new ContentBlocking.Settings.Builder().enhancedTrackingProtectionLevel(ContentBlocking.EtpLevel.STRICT).build()).build());
  return runtime;
 }
}
