/* SPDX-License-Identifier: Apache-2.0 */
package org.zapnoria.geckolab;
import java.util.Locale;
/** Format selection independent of URL suffix, renderer and provider. */
final class StreamFormat {
 static String fromMime(String raw){
  if(raw==null)return null;
  String mime=raw.split(";",2)[0].trim().toLowerCase(Locale.ROOT);
  switch(mime){
   case "application/vnd.apple.mpegurl":case "application/x-mpegurl":case "audio/mpegurl":case "audio/x-mpegurl":return "application/x-mpegURL";
   case "application/dash+xml":return mime;
   case "video/mp2t":case "video/mp4":case "video/webm":case "audio/mpeg":case "audio/aac":return mime;
   default:return null;
  }
 }
}
