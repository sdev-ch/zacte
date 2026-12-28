/* SPDX-License-Identifier: Apache-2.0 */
package org.zapnoria.browser;
import java.net.URI;
import java.net.URLEncoder;
import java.util.*;
/** Offline suggestions: publisher entry points, not extracted or guessed stream URLs. */
final class AddressSuggestions {
 private static final String[][] SOURCES={
  {"RTS Play suisse radio télévision direct live","https://www.rts.ch/play/tv"},
  {"ARTE direct live documentary documentaire","https://www.arte.tv/fr/direct/"},
  {"France 24 actualités news direct live","https://www.france24.com/fr/direct"},
  {"TV5MONDE plus replay film","https://www.tv5mondeplus.com/"},
  {"YouTube vidéo video","https://www.youtube.com/"},
  {"Vimeo vidéo video","https://vimeo.com/"},
  {"Internet Archive films public domain","https://archive.org/details/movies"},
  {"Radio France radio podcast","https://www.radiofrance.fr/"},
  {"Canal plus mycanal","https://www.canalplus.com/"},
  {"Disney plus","https://www.disneyplus.com/"}
 };
 static List<String> suggest(String input){
  String q=input==null?"":input.trim().toLowerCase(Locale.ROOT);ArrayList<String> out=new ArrayList<>();
  if(q.isEmpty()||q.length()>100||q.contains("?")||q.contains("#")||q.contains("@"))return out;
  String shortQ=q.replaceFirst("^https?://","").replaceFirst("^www\\.","");
  for(String[] row:SOURCES){String url=row[1].toLowerCase(Locale.ROOT).replaceFirst("^https://","").replaceFirst("^www\\.","");if(url.startsWith(shortQ)||row[0].toLowerCase(Locale.ROOT).contains(q)){out.add(row[1]);if(out.size()==6)break;}}
  return out;
 }
 static String resolve(String raw){
  if(raw==null)return null;String q=raw.trim();if(q.isEmpty()||q.length()>8192)return null;
  if(q.matches("(?i)^[a-z][a-z0-9+.-]*:.*")&&!q.matches("(?i)^https://.*"))return null;
  if(MediaPolicy.page(q))return q;
  if(q.matches("^[^\\s]+\\.[^\\s]+$")){String u="https://"+q;return MediaPolicy.page(u)?u:null;}
  if(q.contains("://")||q.contains("@")||q.contains("?")||q.contains("#"))return null;
  try{return "https://www.google.com/search?q="+URLEncoder.encode(q,"UTF-8");}catch(Exception e){return null;}
 }
}
