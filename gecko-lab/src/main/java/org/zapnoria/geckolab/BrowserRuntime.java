/* SPDX-License-Identifier: GPL-3.0-or-later */
package org.zapnoria.geckolab;
import android.content.Context;
import android.content.SharedPreferences;
import org.mozilla.geckoview.GeckoRuntime;
import org.mozilla.geckoview.GeckoRuntimeSettings;
import org.mozilla.geckoview.ContentBlocking;
final class BrowserRuntime {
 private static GeckoRuntime runtime;
 private static SharedPreferences prefs(Context c){return c.getSharedPreferences("zacte-network",Context.MODE_PRIVATE);}
 static BrowserNetworkPolicy policy(Context c){
  SharedPreferences p=prefs(c);
  try{return BrowserNetworkPolicy.of(p.getString("dns-kind","system"),p.getString("dns-uri",""),p.getBoolean("dns-fallback",true));}
  catch(IllegalArgumentException e){return BrowserNetworkPolicy.of("system","",false);}
 }
 static synchronized GeckoRuntime get(Context context){
  if(runtime==null){
   runtime=GeckoRuntime.create(context.getApplicationContext(),new GeckoRuntimeSettings.Builder().contentBlocking(new ContentBlocking.Settings.Builder().enhancedTrackingProtectionLevel(ContentBlocking.EtpLevel.STRICT).build()).build());
   configure(runtime.getSettings(),policy(context));
  }
  return runtime;
 }
 static synchronized void choose(Context context,BrowserNetworkPolicy selected){
  configure(get(context).getSettings(),selected);
  prefs(context).edit().putString("dns-kind",selected.kind).putString("dns-uri",selected.uri).putBoolean("dns-fallback",selected.fallback).apply();
 }
 private static void configure(GeckoRuntimeSettings settings,BrowserNetworkPolicy p){
  if(BrowserNetworkPolicy.SYSTEM.equals(p.kind)){settings.setTrustedRecursiveResolverMode(GeckoRuntimeSettings.TRR_MODE_DISABLED);return;}
  settings.setTrustedRecursiveResolverUri(p.uri);
  settings.setTrustedRecursiveResolverMode(p.fallback?GeckoRuntimeSettings.TRR_MODE_FIRST:GeckoRuntimeSettings.TRR_MODE_ONLY);
 }
}
