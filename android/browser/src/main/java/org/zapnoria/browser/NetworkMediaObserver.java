/* SPDX-License-Identifier: Apache-2.0 */
package org.zapnoria.browser;
import java.net.URI;
import java.util.*;

/** Bounded, passive request hints, never response interception or credential forwarding. */
final class NetworkMediaObserver {
 static final int LIMIT=32;
 private static final long TTL_MS=30000;
 private final LinkedHashMap<String,Long> candidates=new LinkedHashMap<>();
 private int tsRequests;
 private boolean enabled;
 synchronized void reset(boolean active){candidates.clear();tsRequests=0;enabled=active;}
 synchronized void observe(String url,String method,boolean mainFrame,Map<String,String> headers,long now){
  if(!enabled||mainFrame||!"GET".equals(method)||!MediaPolicy.permanent(url))return;
  if(headers!=null)for(String name:headers.keySet())if("authorization".equalsIgnoreCase(name)||"cookie".equalsIgnoreCase(name)||"proxy-authorization".equalsIgnoreCase(name))return;
  try{
   URI u=new URI(url);String path=u.getPath().toLowerCase(Locale.ROOT);
   // A TS request is ambiguous: it may be a live feed or an HLS segment.
   // Count it, never promote it solely on this signal.
   if(MediaPolicy.transportStream(url)){tsRequests=Math.min(10000,tsRequests+1);return;}
   if(!path.matches(".*\\.(m3u8|mpd|mp4|webm|flv|mp3|aac|m4a|ogg|opus|flac|wav)$"))return;
   if(path.matches(".*(?:/|[-_])(?:init|segment|chunk|fragment|part)[-_0-9.].*"))return;
   prune(now);candidates.remove(url);candidates.put(url,now);
   while(candidates.size()>LIMIT)candidates.remove(candidates.keySet().iterator().next());
  }catch(Exception ignored){}
 }
 private void prune(long now){Iterator<Map.Entry<String,Long>> it=candidates.entrySet().iterator();while(it.hasNext()){long time=it.next().getValue();if(now<time||now-time>TTL_MS)it.remove();}}
 synchronized List<String> snapshot(long now){prune(now);return new ArrayList<>(candidates.keySet());}
 synchronized int tsRequests(){return tsRequests;}
}
