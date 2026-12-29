/* SPDX-License-Identifier: GPL-3.0-or-later */
package org.zapnoria.geckolab;
import java.net.*;
final class SearchRouter {
 static final String[] NAMES={"Google","DuckDuckGo","Bing","Brave Search","Qwant","Ecosia","Startpage"};
 static final String[] BASE={"https://www.google.com/search?q=","https://duckduckgo.com/?q=","https://www.bing.com/search?q=","https://search.brave.com/search?q=","https://www.qwant.com/?q=","https://www.ecosia.org/search?q=","https://www.startpage.com/sp/search?query="};
 static int safeIndex(int i){return i>=0&&i<NAMES.length?i:1;}
 static String resolve(String raw,int engine){
  if(raw==null)return null;String s=raw.trim();if(s.isEmpty()||s.length()>4096||s.chars().anyMatch(c->c<32||c==127))return null;
  if(s.matches("(?i)^https://.*"))return https(s)?s:null;
  if(s.matches("(?i)^http://.*"))return null;
  if(s.matches("(?i)^[a-z0-9](?:[a-z0-9-]*[a-z0-9])?(?:\\.[a-z0-9](?:[a-z0-9-]*[a-z0-9])?)+(?::[0-9]{1,5})?(?:[/?#][^\\s]*)?$"))return https("https://"+s)?"https://"+s:null;
  if(s.matches("(?s)^[a-zA-Z][a-zA-Z0-9+.-]*:.*"))return null;
  try{return BASE[safeIndex(engine)]+URLEncoder.encode(s,"UTF-8");}catch(Exception e){return null;}
 }
 static boolean https(String s){try{URI u=new URI(s);return "https".equalsIgnoreCase(u.getScheme())&&u.getHost()!=null&&u.getRawUserInfo()==null&&u.getPort()<=65535;}catch(Exception e){return false;}}
}
