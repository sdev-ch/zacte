/* SPDX-License-Identifier: Apache-2.0 */
package org.zapnoria.browser;

import java.net.URI;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicLong;

/** Conservative local host filter, no remote lookup and no browsing history. */
final class ShieldPolicy {
 private static final String[] ADS={"doubleclick.net","googlesyndication.com","googleadservices.com","adnxs.com","adform.net","criteo.com","criteo.net","taboola.com","outbrain.com","pubmatic.com","rubiconproject.com","openx.net","smartadserver.com","adservice.google.com","advertising.com","adsrvr.org","bidswitch.net","casalemedia.com","contextweb.com","sharethrough.com"};
 private static final String[] TRACKERS={"google-analytics.com","analytics.google.com","scorecardresearch.com","quantserve.com","hotjar.com","hotjar.io","clarity.ms","mathtag.com"};
 private volatile boolean enabled,ads=true,trackers=true;
 private volatile String page="",pausedHost="";
 private final AtomicLong blocked=new AtomicLong();
 void configure(boolean enabled,boolean ads,boolean trackers){this.ads=ads;this.trackers=trackers;this.enabled=enabled;}
 boolean enabled(){return enabled;}
 boolean ads(){return ads;}
 boolean trackers(){return trackers;}
 long count(){return blocked.get();}
 void resetCount(){blocked.set(0);}
 void page(String url){page=host(url);}
 boolean hasPage(){return !page.isEmpty();}
 boolean paused(){return !page.isEmpty()&&page.equals(pausedHost);}
 void pausePage(boolean value){pausedHost=value?page:"";}
 static String host(String url){try{URI u=new URI(url);String s=u.getScheme(),h=u.getHost();if(s==null||h==null||(!"http".equalsIgnoreCase(s)&&!"https".equalsIgnoreCase(s)))return "";h=h.toLowerCase(Locale.ROOT);return h.endsWith(".")?h.substring(0,h.length()-1):h;}catch(Exception e){return "";}}
 private static boolean belongs(String host,String domain){return host.equals(domain)||host.endsWith("."+domain);}
 boolean block(String url,boolean mainFrame,String method){
  if(!enabled||mainFrame||!"GET".equals(method))return false;
  String top=page,h=host(url);if(top.isEmpty()||h.isEmpty()||top.equals(pausedHost)||top.equals(h))return false;
  if((ads&&matches(h,top,ADS))||(trackers&&matches(h,top,TRACKERS))){blocked.incrementAndGet();return true;}
  return false;
 }
 boolean blockNavigation(String url){
  if(!enabled)return false;
  String top=page,h=host(url);if(top.isEmpty()||h.isEmpty()||top.equals(pausedHost)||top.equals(h))return false;
  if((ads&&matches(h,top,ADS))||(trackers&&matches(h,top,TRACKERS))){blocked.incrementAndGet();return true;}
  return false;
 }
 private static boolean matches(String host,String top,String[] domains){for(String d:domains)if(belongs(host,d)&&!belongs(top,d))return true;return false;}
}
