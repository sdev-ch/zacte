/* SPDX-License-Identifier: Apache-2.0 */
package org.zapnoria.browser;
import java.net.URI;
import java.util.*;

/** Bounded, passive request hints, never response interception or credential forwarding. */
final class NetworkMediaObserver {
 static final int LIMIT=32;
 private static final long TTL_MS=30000;
 private final LinkedHashMap<String,Long> candidates=new LinkedHashMap<>(),recentRequests=new LinkedHashMap<>(),rejected=new LinkedHashMap<>();
 private int tsRequests,sessionHints,totalRequests,mediaRequests,extensionless,errors;
 private boolean enabled;
 synchronized void reset(boolean active){candidates.clear();recentRequests.clear();rejected.clear();tsRequests=0;sessionHints=0;totalRequests=0;mediaRequests=0;extensionless=0;errors=0;enabled=active;}
 synchronized void observe(String url,String method,boolean mainFrame,Map<String,String> headers,long now){
  if(!enabled||mainFrame||!"GET".equals(method)||!MediaPolicy.web(url))return;
  try{
   URI u=new URI(url);String path=u.getPath().toLowerCase(Locale.ROOT);
   totalRequests=Math.min(100000,totalRequests+1);
   boolean explicitMedia=false;
   if(headers!=null)for(Map.Entry<String,String> h:headers.entrySet()){
    if("sec-fetch-dest".equalsIgnoreCase(h.getKey())&&("video".equalsIgnoreCase(h.getValue())||"audio".equalsIgnoreCase(h.getValue())))explicitMedia=true;
   }
   boolean recognized=MediaPolicy.media(url);
   boolean media=recognized||explicitMedia;
   if(media){mediaRequests=Math.min(100000,mediaRequests+1);if(!recognized)extensionless=Math.min(100000,extensionless+1);}
   boolean session=u.getRawQuery()!=null;
   if(headers!=null)for(String name:headers.keySet())if("authorization".equalsIgnoreCase(name)||"cookie".equalsIgnoreCase(name)||"proxy-authorization".equalsIgnoreCase(name))session=true;
   // Authentication evidence is not evidence of DRM or a failed entitlement.
   // Count only: never retain or copy the session URL or header values.
   if(session){if(media)sessionHints=Math.min(10000,sessionHints+1);invalidate(url,now);return;}
   // Bounded in-memory corroboration for an actually playing frame source,
   // including extensionless media not identifiable from request headers alone.
   prune(now);recentRequests.remove(url);recentRequests.put(url,now);
   while(recentRequests.size()>128)recentRequests.remove(recentRequests.keySet().iterator().next());
   if(!media||rejected.containsKey(url))return;
   // Explicit media Accept is a hint, not proof of continuous playback.
   boolean ts=MediaPolicy.transportStream(url),explicitTs=false;
   if(ts){tsRequests=Math.min(10000,tsRequests+1);if(headers!=null)for(Map.Entry<String,String> h:headers.entrySet())if("accept".equalsIgnoreCase(h.getKey())&&h.getValue()!=null&&h.getValue().toLowerCase(Locale.ROOT).contains("video/mp2t"))explicitTs=true;}
   if(path.matches(".*(?:/|[-_])(?:init|segment|chunk|fragment|part)[-_0-9.].*"))return;
   if(ts&&!explicitTs)return;
   if(!ts&&!explicitMedia&&!path.matches(".*\\.(m3u8|mpd|mp4|webm|flv|mp3|aac|m4a|ogg|opus|flac|wav)$"))return;
   prune(now);candidates.remove(url);candidates.put(url,now);
   while(candidates.size()>LIMIT)candidates.remove(candidates.keySet().iterator().next());
  }catch(Exception ignored){}
 }
 private void prune(long now){pruneMap(candidates,now);pruneMap(recentRequests,now);pruneMap(rejected,now);}
 private void pruneMap(Map<String,Long> map,long now){Iterator<Map.Entry<String,Long>> it=map.entrySet().iterator();while(it.hasNext()){long time=it.next().getValue();if(now<time||now-time>TTL_MS)it.remove();}}
 synchronized List<String> evidence(long now){prune(now);ArrayList<String> result=new ArrayList<>(recentRequests.keySet());result.removeAll(rejected.keySet());return result;}
 synchronized List<String> snapshot(long now){prune(now);return new ArrayList<>(candidates.keySet());}
 private void invalidate(String url,long now){recentRequests.remove(url);candidates.remove(url);if(MediaPolicy.permanent(url)){rejected.remove(url);rejected.put(url,now);while(rejected.size()>128)rejected.remove(rejected.keySet().iterator().next());}}
 synchronized boolean rejected(String url,long now){prune(now);return rejected.containsKey(url);}
 synchronized void reject(String url){reject(url,android.os.SystemClock.elapsedRealtime());}
 synchronized void reject(String url,long now){boolean found=recentRequests.containsKey(url)||candidates.containsKey(url);invalidate(url,now);if(found)errors=Math.min(100000,errors+1);}
 synchronized int totalRequests(){return totalRequests;}
 synchronized int mediaRequests(){return mediaRequests;}
 synchronized int extensionless(){return extensionless;}
 synchronized int errors(){return errors;}
 synchronized int tsRequests(){return tsRequests;}
 synchronized int sessionHints(){return sessionHints;}
}
