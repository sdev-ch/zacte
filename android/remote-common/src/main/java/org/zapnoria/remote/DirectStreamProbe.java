/* SPDX-License-Identifier: GPL-3.0-or-later */
package org.zapnoria.remote;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/** Inspect a user-selected direct source. No page scraping, cookies or credentials supplied.
 * Classification selects a decoder; only playback can confirm media. */
public final class DirectStreamProbe {
 private DirectStreamProbe(){}
 public static final int LIMIT=4096;
 public static final String HLS="application/x-mpegURL",DASH="application/dash+xml",SMOOTH="application/vnd.ms-sstr+xml";
 public static String mime(String raw){
  if(raw==null)return null;
  String m=raw.split(";",2)[0].trim().toLowerCase(Locale.ROOT);
  switch(m){
   case "application/vnd.apple.mpegurl":case "application/x-mpegurl":case "audio/mpegurl":case "audio/x-mpegurl":return HLS;
   case "application/dash+xml":return DASH;
   case "video/mp2t":case "video/mp4":case "video/webm":case "audio/mpeg":case "audio/aac":return m;
   case "application/vnd.ms-sstr+xml":return SMOOTH;
   case "audio/x-mpeg":case "audio/mp3":case "audio/x-mp3":return "audio/mpeg";
   case "audio/x-aac":return "audio/aac";
   case "audio/x-flac":return "audio/flac";
   case "audio/x-ogg":case "video/ogg":return "application/ogg";
   case "audio/x-m4a":case "audio/m4a":return "audio/mp4";
   case "video/x-m4v":case "video/quicktime":return "video/mp4";
   case "video/matroska":case "audio/x-matroska":return "video/x-matroska";
   case "audio/vnd.wave":case "audio/wave":return "audio/wav";
   case "video/flv":return "video/x-flv";
   case "video/3gpp":case "video/3gpp2":case "audio/3gpp":case "audio/3gpp2":return "video/mp4";
   case "audio/amr":case "audio/amr-wb":case "audio/ac3":case "audio/eac3":case "audio/ac4":case "audio/vnd.dts":case "audio/vnd.dts.hd":case "video/x-msvideo":return m;
   case "audio/aacp":return "audio/aac";
   case "video/mpegts":case "video/mpeg-ts":return "video/mp2t";
   case "audio/mp4":case "audio/flac":case "audio/ogg":case "application/ogg":case "audio/wav":case "audio/x-wav":case "video/x-matroska":case "video/x-flv":case "video/mpeg":case "audio/webm":return m;
   default:return null;
  }
 }
 public static boolean adaptive(String m){return HLS.equals(m)||DASH.equals(m)||SMOOTH.equals(m);}
 public static String prefix(byte[] data,int n){
  if(n<0||n>data.length)throw new IllegalArgumentException("prefix length");
  if(n>=4&&data[0]=='F'&&data[1]=='L'&&data[2]=='V'&&data[3]==1)return "video/x-flv";
  if(n>=4&&data[0]==0&&data[1]==0&&data[2]==1&&(data[3]&255)==0xba)return "video/mpeg";
  if(n>=12&&data[0]=='R'&&data[1]=='I'&&data[2]=='F'&&data[3]=='F'&&data[8]=='A'&&data[9]=='V'&&data[10]=='I'&&data[11]==' ')return "video/x-msvideo";
  if(n>=6&&new String(data,0,6,StandardCharsets.US_ASCII).equals("#!AMR\n"))return "audio/amr";
  if(n>=9&&new String(data,0,9,StandardCharsets.US_ASCII).equals("#!AMR-WB\n"))return "audio/amr-wb";
  if(n>=12&&data[4]=='f'&&data[5]=='t'&&data[6]=='y'&&data[7]=='p')return "video/mp4";
  if(n>=4&&(data[0]&255)==0x1a&&(data[1]&255)==0x45&&(data[2]&255)==0xdf&&(data[3]&255)==0xa3)return "video/x-matroska";
  if(n>=4&&data[0]=='O'&&data[1]=='g'&&data[2]=='g'&&data[3]=='S')return "application/ogg";
  if(n>=4&&data[0]=='f'&&data[1]=='L'&&data[2]=='a'&&data[3]=='C')return "audio/flac";
  if(n>=12&&data[0]=='R'&&data[1]=='I'&&data[2]=='F'&&data[3]=='F'&&data[8]=='W'&&data[9]=='A'&&data[10]=='V'&&data[11]=='E')return "audio/wav";
  if(n>=3&&data[0]=='I'&&data[1]=='D'&&data[2]=='3')return "audio/mpeg";
  if(n>=377&&data[0]==0x47&&data[188]==0x47&&data[376]==0x47)return "video/mp2t";
  String s=new String(data,0,n,StandardCharsets.UTF_8).replaceFirst("^\\uFEFF","").trim();
  if(s.startsWith("#EXTM3U")&&s.contains("#EXT-X-"))return HLS;
  if(s.matches("(?s)^(?:<\\?xml[^>]*>\\s*)?(?:<!--[\\s\\S]*?-->\\s*)*<(?:[A-Za-z_][A-Za-z0-9_.-]*:)?MPD(?:\\s|>).*"))return DASH;
  if(s.matches("(?s)^(?:<\\?xml[^>]*>\\s*)?(?:<!--[\\s\\S]*?-->\\s*)*<SmoothStreamingMedia(?:\\s|>).*"))return SMOOTH;
  if(s.toLowerCase(Locale.ROOT).matches("(?s)^(?:<!doctype\\s+html|<html(?:\\s|>)|<head(?:\\s|>)|<body(?:\\s|>)).*"))return "text/html";
  return null;
 }
 public static boolean allowed(URI initial,URI next,boolean test){
  if(next==null||next.getHost()==null||next.getRawUserInfo()!=null||next.getRawQuery()!=null||next.getRawFragment()!=null)return false;
  if(test)return "http".equals(next.getScheme())&&"127.0.0.1".equals(next.getHost())&&initial.getPort()==next.getPort();
  return "https".equalsIgnoreCase(next.getScheme());
 }
 // At most four requests; redirect destinations must remain eligible. Stop
 // reading after 4096 bytes or a short time budget, never download a stream.
 public static String detect(String url,boolean test)throws IOException{
  try{
   URI initial=new URI(url),current=initial;long deadline=System.nanoTime()+8_000_000_000L;
   for(int redirects=0;redirects<=3;redirects++){
    if(!allowed(initial,current,test)||Thread.currentThread().isInterrupted()||System.nanoTime()>=deadline)throw new IOException("Source unavailable");
    HttpURLConnection c=(HttpURLConnection)current.toURL().openConnection();
    try{
     c.setInstanceFollowRedirects(false);c.setConnectTimeout(2500);c.setReadTimeout(2500);c.setUseCaches(false);
     c.setRequestProperty("Accept","*/*");c.setRequestProperty("Accept-Encoding","identity");
     int status=c.getResponseCode();
     if(status==301||status==302||status==303||status==307||status==308){String loc=c.getHeaderField("Location");if(loc==null)throw new IOException("Missing redirect");current=current.resolve(loc);continue;}
     if(status<200||status>=300)throw new IOException("HTTP "+status);
     String type=mime(c.getContentType());
     // A known media MIME selects the decoder immediately, including endless
     // low-bitrate radio; a false header still has to survive real decoding.
     if(type!=null)return type;
     byte[] buf=new byte[LIMIT];int used=0;
     try(InputStream in=c.getInputStream()){
      while(used<LIMIT&&System.nanoTime()<deadline&&!Thread.currentThread().isInterrupted()){
       int count=in.read(buf,used,Math.min(512,LIMIT-used));if(count<0)break;if(count==0)break;used+=count;
       String hint=prefix(buf,used);if(hint!=null){if("text/html".equals(hint))throw new IOException("Not a media response");return hint;}
      }
     }catch(SocketTimeoutException timeout){/* progressive extractor may still succeed */}
     String content=c.getContentType();
     if(content!=null&&(content.toLowerCase(Locale.ROOT).startsWith("text/html")||content.toLowerCase(Locale.ROOT).startsWith("application/json")))throw new IOException("Not a media response");
     return null; // let progressive extractors inspect unknown binary content
    }finally{c.disconnect();}
   }
   throw new IOException("Redirect limit");
  }catch(URISyntaxException|IllegalArgumentException e){throw new IOException("Invalid source");}
 }
}
