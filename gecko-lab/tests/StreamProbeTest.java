package org.zapnoria.geckolab;
import java.net.URI;
import java.nio.charset.StandardCharsets;
public final class StreamProbeTest {
 static void check(boolean ok){if(!ok)throw new AssertionError();}
 static String detect(String s){byte[] b=s.getBytes(StandardCharsets.UTF_8);return StreamProbe.prefix(b,b.length);}
 public static void main(String[]args)throws Exception{
  check(StreamProbe.HLS.equals(StreamProbe.mime("Application/Vnd.Apple.MpegURL; charset=utf-8")));
  check(StreamProbe.DASH.equals(StreamProbe.mime("application/dash+xml")));
  check("audio/mpeg".equals(StreamProbe.mime("audio/mp3")));
  check("video/mp2t".equals(StreamProbe.mime("video/mpegts")));
  check(StreamProbe.mime("application/octet-stream")==null);
  check(StreamProbe.HLS.equals(detect("\uFEFF#EXTM3U\n#EXT-X-VERSION:3\n")));
  check(StreamProbe.DASH.equals(detect("<?xml version=\"1.0\"?><MPD type=\"dynamic\">")));
  check("text/html".equals(detect("<!DOCTYPE html><html>")));
  check(detect("#EXTM3U\n#EXTINF:Radio\nhttps://example.test/radio")==null);
  byte[] ts=new byte[377];ts[0]=ts[188]=ts[376]=0x47;check("video/mp2t".equals(StreamProbe.prefix(ts,ts.length)));
  check("video/mp4".equals(detect("0000ftypisom")));
  check("audio/mpeg".equals(detect("ID3")));
  URI root=new URI("https://example.test/channel");
  check(StreamProbe.allowed(root,new URI("https://cdn.test/stream"),false));
  for(String u:new String[]{"http://cdn.test/channel","https://u:p@cdn.test/channel","https://cdn.test/channel?token=x","https://cdn.test/channel#x","file:///a"})check(!StreamProbe.allowed(root,new URI(u),false));
  URI local=new URI("http://127.0.0.1:12345/stream");check(StreamProbe.allowed(local,local,false)==false&&StreamProbe.allowed(local,local,true));
  check(!StreamProbe.allowed(local,new URI("http://127.0.0.1:12346/stream"),true));
  System.out.println("PASS: extension-independent media header/prefix routing, HTML rejection and redirect policy");
 }
}
