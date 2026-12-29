/* SPDX-License-Identifier: GPL-3.0-or-later */
package org.zapnoria.geckolab;
import java.net.URI;
import java.util.*;
/** Small in-memory list of confirmed eligible sources for the current document. */
final class PublicMediaInventory {
 private static final int MAX=8;
 private final long ttl;
 PublicMediaInventory(){this(5000);}
 PublicMediaInventory(long ttl){this.ttl=ttl;}
 private final LinkedHashMap<String,Long> entries=new LinkedHashMap<>();
 private String page;
 void clear(){entries.clear();page=null;}
 // A probe candidate is not an independently confirmed or cast-ready source.
 static boolean probeEligible(String current,String document,String url,String format){
  if(current==null||!current.equals(document)||!BrowserCast.validSource(current)||!BrowserCast.validSource(url))return false;
  try{
   URI a=new URI(current),b=new URI(url);
   int ap=a.getPort()==-1?443:a.getPort(),bp=b.getPort()==-1?443:b.getPort();
   return !(a.getHost().equalsIgnoreCase(b.getHost())&&ap==bp)&&Arrays.asList("video","audio","hls","dash","smooth","ogg","transport","flv").contains(format);
  }catch(Exception e){return false;}
 }
 static boolean eligible(String current,String document,String url,String format){
  if(current==null||!current.equals(document)||!BrowserCast.validSource(current)||!BrowserCast.validSource(url))return false;
  try{
   URI a=new URI(current),b=new URI(url);
   int ap=a.getPort()==-1?443:a.getPort(),bp=b.getPort()==-1?443:b.getPort();
   if(a.getHost().equalsIgnoreCase(b.getHost())&&ap==bp)return false;
   String path=b.getPath().toLowerCase(Locale.ROOT);
   if("video".equals(format))return path.matches(".*\\.(mp4|webm|ogv)$");
   if("audio".equals(format))return path.matches(".*\\.(mp3|aac|m4a|wav|oga|opus|flac)$");
   return ("hls".equals(format)&&path.endsWith(".m3u8"))||("dash".equals(format)&&path.endsWith(".mpd"));
  }catch(Exception e){return false;}
 }
 void observe(String current,String document,String url,String format,long now){
  if(!eligible(current,document,url,format)||now<=0)return;
  store(current,url,now);
 }
 void observeProbe(String current,String document,String url,String format,long now){
  if(!probeEligible(current,document,url,format)||now<=0)return;
  store(current,url,now);
 }
 // Playback observed by the session's content script, independent of cache/CORS policy.
 // This is a candidate, not proof that a separate decoder or receiver can open the link.
 void observeDetected(String current,String url,long now,boolean controlledFixture){
  if(current==null||"about:blank".equals(current)||now<=0||(!controlledFixture&&!BrowserCast.validTransfer(url)))return;
  store(current,url,now);
 }
 private void store(String current,String url,long now){
  if(!Objects.equals(page,current)){clear();page=current;}
  prune(now);entries.remove(url);entries.put(url,now);
  while(entries.size()>MAX)entries.remove(entries.keySet().iterator().next());
 }
 private void prune(long now){entries.entrySet().removeIf(e->e.getValue()<=0||now<e.getValue()||now-e.getValue()>=ttl);}
 List<String> sources(String current,long now){
  if(!Objects.equals(page,current))return Collections.emptyList();
  prune(now);return new ArrayList<>(entries.keySet());
 }
}
