/* SPDX-License-Identifier: GPL-3.0-or-later */
package org.zapnoria.geckolab;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;

/** Bounded local URL library. No private query strings, fragments or credentials. */
final class BrowserLibrary {
 static final int MAX_FAVORITES=100,MAX_HISTORY=200;
 private final ArrayList<String> favorites,history;
 private boolean historyEnabled;
 BrowserLibrary(String savedFavorites,String savedHistory,boolean enabled){
  favorites=decode(savedFavorites,MAX_FAVORITES);history=decode(savedHistory,MAX_HISTORY);historyEnabled=enabled;
  if(!enabled)history.clear();
 }
 static boolean eligible(String raw){
  if(raw==null||raw.length()>2048||raw.indexOf('\n')>=0||raw.indexOf('\r')>=0)return false;
  try{URI u=new URI(raw);return "https".equalsIgnoreCase(u.getScheme())&&u.getHost()!=null&&u.getRawUserInfo()==null&&u.getRawQuery()==null&&u.getRawFragment()==null;}catch(Exception e){return false;}
 }
 private static ArrayList<String> decode(String raw,int cap){
  ArrayList<String> list=new ArrayList<>();if(raw==null||raw.length()>cap*2049)return list;
  for(String value:raw.split("\n")){if(eligible(value)&&!list.contains(value)){list.add(value);if(list.size()==cap)break;}}
  return list;
 }
 private static void push(ArrayList<String> list,String url,int cap){list.remove(url);list.add(0,url);while(list.size()>cap)list.remove(list.size()-1);}
 boolean favorite(String url){return favorites.contains(url);}
 boolean addFavorite(String url){if(!eligible(url))return false;push(favorites,url,MAX_FAVORITES);return true;}
 void removeFavorite(String url){favorites.remove(url);}
 boolean visit(String url){if(!historyEnabled||!eligible(url))return false;push(history,url,MAX_HISTORY);return true;}
 boolean historyEnabled(){return historyEnabled;}
 void setHistoryEnabled(boolean enabled){historyEnabled=enabled;if(!enabled)history.clear();}
 void clearHistory(){history.clear();}
 void clearFavorites(){favorites.clear();}
 List<String> favorites(){return new ArrayList<>(favorites);}
 List<String> history(){return new ArrayList<>(history);}
 String encodeFavorites(){return String.join("\n",favorites);}
 String encodeHistory(){return String.join("\n",history);}
}
