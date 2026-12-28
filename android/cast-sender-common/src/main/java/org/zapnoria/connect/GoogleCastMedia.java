/* SPDX-License-Identifier: Apache-2.0 */
package org.zapnoria.connect;
import org.zapnoria.remote.CastLink;
import java.net.URI;
import java.util.Locale;
/** Supported direct media hints for the Google default receiver, not proof of decoding. */
public final class GoogleCastMedia {
 private GoogleCastMedia(){}
 public static String mime(String url){
  if(!CastLink.permanent(url))return null;
  try{String p=new URI(url).getPath().toLowerCase(Locale.ROOT);
   if(p.endsWith(".m3u8"))return "application/x-mpegURL";
   if(p.endsWith(".mpd"))return "application/dash+xml";
   if(p.endsWith(".mp4")||p.endsWith(".m4v"))return "video/mp4";
   if(p.endsWith(".webm"))return "video/webm";
   if(p.endsWith(".mp3"))return "audio/mpeg";
   if(p.endsWith(".m4a"))return "audio/mp4";
   if(p.endsWith(".aac"))return "audio/aac";
   if(p.endsWith(".wav"))return "audio/wav";
   if(p.endsWith(".ogg")||p.endsWith(".oga"))return "audio/ogg";
  }catch(Exception ignored){}return null;
 }
}
