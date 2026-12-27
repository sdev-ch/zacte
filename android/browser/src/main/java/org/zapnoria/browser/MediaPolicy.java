package org.zapnoria.browser;
import java.net.URI;
import org.zapnoria.remote.CastLink;
final class MediaPolicy {
 static boolean page(String s){try{if(s==null||s.length()>8192)return false;URI u=new URI(s);return "https".equalsIgnoreCase(u.getScheme())&&u.getHost()!=null&&u.getRawUserInfo()==null;}catch(Exception e){return false;}}
 static boolean web(String s){try{return CastLink.valid(s)&&"https".equalsIgnoreCase(new URI(s).getScheme());}catch(Exception e){return false;}}
 static boolean permanent(String s){try{return web(s)&&new URI(s).getRawQuery()==null;}catch(Exception e){return false;}}
 static boolean media(String s){try{return web(s)&&new URI(s).getPath().toLowerCase(java.util.Locale.ROOT).matches(".*\\.(m3u8|mpd|mp4|webm|m4v|mov|mkv|ogv|ts|m2ts|mts|flv|3gp|3g2|mpg|mpeg|vob|mp3|aac|adts|m4a|wav|oga|ogg|opus|flac|amr)$");}catch(Exception e){return false;}}
 static boolean transportStream(String s){try{return web(s)&&new URI(s).getPath().toLowerCase(java.util.Locale.ROOT).matches(".*\\.(ts|m2ts|mts)$");}catch(Exception e){return false;}}
 // Keep stable page references, never arbitrary query strings or fragments.
 static String durablePage(String raw){
  if(!page(raw))return null;
  try{
   URI u=new URI(raw);String host=u.getHost().toLowerCase(java.util.Locale.ROOT);
   if(host.equals("youtube.com")||host.equals("www.youtube.com")||host.equals("m.youtube.com")){
    if("/watch".equals(u.getPath())){
     String q=u.getRawQuery();if(q==null)return null;
     for(String part:q.split("&"))if(part.matches("v=[A-Za-z0-9_-]{11}"))return "https://www.youtube.com/watch?"+part;
     return null;
    }
   }
   if(u.getRawQuery()!=null||u.getRawFragment()!=null)return null;
   return u.toASCIIString();
  }catch(Exception e){return null;}
 }
 static boolean directCandidate(String url,String origin){return !"browser-page".equals(origin)&&web(url);}
}

