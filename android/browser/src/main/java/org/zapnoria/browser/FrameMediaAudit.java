/* SPDX-License-Identifier: Apache-2.0 */
package org.zapnoria.browser;
import org.json.*;
import java.util.*;

/** Untrusted, bounded frame evidence; no privileged bridge commands or automatic casting. */
final class FrameMediaAudit {
 private static final int LIMIT=24;
 private static final long TTL=8000;
 private static final class Frame {
  long at;int media,playing,progressing,restricted,blob,responseMedia,responseFragments,responseErrors,responseUnknown;
  final ArrayList<JSONObject> rows=new ArrayList<>();
 }
 private final LinkedHashMap<String,Frame> frames=new LinkedHashMap<>();
 private long window;private int messages;
 void reset(){frames.clear();window=0;messages=0;}
 private void prune(long now){Iterator<Frame> it=frames.values().iterator();while(it.hasNext()){Frame f=it.next();if(now<f.at||now-f.at>TTL)it.remove();}}
 void receive(String origin,String raw,long now){
  if(!MediaPolicy.page(origin)||raw==null||raw.length()>10000)return;
  if(now<window||now-window>=1000){window=now;messages=0;}if(++messages>48)return;
  try{
   JSONObject x=new JSONObject(raw);String id=x.optString("id");if(!id.matches("[a-f0-9]{24}"))return;
   prune(now);String key=origin+"|"+id;if(!frames.containsKey(key)&&frames.size()>=LIMIT)return;
   Frame f=new Frame();f.at=now;f.media=bounded(x,"media");f.playing=Math.min(f.media,bounded(x,"playing"));f.restricted=Math.min(f.media,bounded(x,"restricted"));f.blob=Math.min(f.media,bounded(x,"blob"));f.progressing=Math.min(f.playing,bounded(x,"progressing"));f.responseMedia=counter(x,"responseMedia");f.responseFragments=counter(x,"responseFragments");f.responseErrors=counter(x,"responseErrors");f.responseUnknown=counter(x,"responseUnknown");
   JSONArray list=x.optJSONArray("urls");
   if(f.playing>0&&f.restricted==0&&list!=null)for(int i=0;i<Math.min(4,list.length());i++){
    JSONObject row=list.optJSONObject(i);if(row==null)continue;String u=row.optString("url"),kind=row.optString("kind");
    if(!MediaPolicy.permanent(u)||(!"video".equals(kind)&&!"radio".equals(kind)))continue;
    // The page can forge messages. Require a recognized media extension, or
    // corroboration from the native observer before promoting an extensionless URL.
    f.rows.add(new JSONObject().put("url",u).put("kind",kind).put("origin","frame-observed").put("selected",false));
   }
   frames.put(key,f);
  }catch(JSONException ignored){}
 }
 private int counter(JSONObject x,String k){return Math.max(0,Math.min(120,x.optInt(k)));}
 int progressing(long now){prune(now);int n=0;for(Frame f:frames.values())n+=f.progressing;return n;}
 int[] responseStats(long now){prune(now);int[] n=new int[4];for(Frame f:frames.values()){n[0]+=f.responseMedia;n[1]+=f.responseFragments;n[2]+=f.responseErrors;n[3]+=f.responseUnknown;}return n;}
 private int bounded(JSONObject x,String k){return Math.max(0,Math.min(24,x.optInt(k)));}
 int count(long now){prune(now);return frames.size();}
 int media(long now){prune(now);int n=0;for(Frame f:frames.values())n+=f.media;return n;}
 int playing(long now){prune(now);int n=0;for(Frame f:frames.values())n+=f.playing;return n;}
 int restricted(long now){prune(now);int n=0;for(Frame f:frames.values())n+=f.restricted;return n;}
 int blob(long now){prune(now);int n=0;for(Frame f:frames.values())n+=f.blob;return n;}
 List<JSONObject> candidates(long now,List<String> network){prune(now);ArrayList<JSONObject> result=new ArrayList<>();if(restricted(now)>0)return result;for(Frame f:frames.values())for(JSONObject row:f.rows){String u=row.optString("url");if(network.contains(u)&&result.size()<32)result.add(row);}return result;}
}
