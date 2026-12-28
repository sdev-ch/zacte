/* SPDX-License-Identifier: Apache-2.0 */
package org.zapnoria.browser;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.net.Uri;
import androidx.browser.customtabs.CustomTabsClient;
import androidx.browser.customtabs.CustomTabsIntent;
import androidx.browser.customtabs.CustomTabColorSchemeParams;
import androidx.webkit.WebViewCompat;

/** Explicit handoff of a stable publisher page to the installed browser.
 * No WebView session copying, external traffic observation or hidden launches.
 */
final class BrowserCompatibility {
 private BrowserCompatibility(){}
 static String engineVersion(Activity activity){
  try{PackageInfo p=WebViewCompat.getCurrentWebViewPackage(activity);if(p!=null)return p.packageName+" "+(p.versionName==null?"":p.versionName);}catch(Exception ignored){}
  return "";
 }
 static String publicPage(String url){return MediaPolicy.durablePage(url);}
 static boolean open(Activity activity,String url){
  String page=publicPage(url);if(page==null)return false;
  try{
   String provider=CustomTabsClient.getPackageName(activity,null);
   if(provider!=null&&!activity.getPackageName().equals(provider)){
    CustomTabsIntent tab=new CustomTabsIntent.Builder().setShowTitle(true)
     .setDefaultColorSchemeParams(new CustomTabColorSchemeParams.Builder().setToolbarColor(0xff142b3c).build()).build();
    tab.intent.setPackage(provider);tab.launchUrl(activity,Uri.parse(page));return true;
   }
  }catch(Exception ignored){}
  try{Intent browser=new Intent(Intent.ACTION_VIEW,Uri.parse(page));browser.addCategory(Intent.CATEGORY_BROWSABLE);activity.startActivity(Intent.createChooser(browser,null));return true;}catch(Exception e){return false;}
 }
}
