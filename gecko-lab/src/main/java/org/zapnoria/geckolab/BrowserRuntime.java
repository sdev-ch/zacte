package org.zapnoria.geckolab;
import android.content.Context;
import org.mozilla.geckoview.GeckoRuntime;
final class BrowserRuntime {
 private static GeckoRuntime runtime;
 static synchronized GeckoRuntime get(Context context){
  if(runtime==null)runtime=GeckoRuntime.create(context.getApplicationContext());
  return runtime;
 }
}
