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
  check(StreamProbe.mime("video/future-codec")==null);
  check(StreamProbe.mime("video/iso.segment")==null);
  check(StreamFormat.fromMime("audio/x-flac")==null);
  check("audio/flac".equals(StreamFormat.decoderMime("Audio/X-Flac; charset=x")));
  check("audio/ac3".equals(StreamFormat.decoderMime("audio/ac3")));
  check(StreamProbe.HLS.equals(detect("\uFEFF#EXTM3U\n#EXT-X-VERSION:3\n")));
  check(StreamProbe.DASH.equals(detect("<?xml version=\"1.0\"?><MPD type=\"dynamic\">")));
  check("text/html".equals(detect("<!DOCTYPE html><html>")));
  check(detect("#EXTM3U\n#EXTINF:Radio\nhttps://example.test/radio")==null);
  byte[] ts=new byte[377];ts[0]=ts[188]=ts[376]=0x47;check("video/mp2t".equals(StreamProbe.prefix(ts,ts.length)));
  check("video/mp4".equals(detect("0000ftypisom")));
  check("audio/mpeg".equals(detect("ID3")));
  check(StreamProbe.SMOOTH.equals(detect("<?xml version=\"1.0\"?><SmoothStreamingMedia MajorVersion=\"2\">")));
  check(StreamProbe.adaptive(StreamProbe.SMOOTH));check(!StreamProbe.adaptive("audio/flac"));
  check("video/x-flv".equals(StreamProbe.prefix(new byte[]{70,76,86,1},4)));
  check("video/mpeg".equals(StreamProbe.prefix(new byte[]{0,0,1,(byte)0xba},4)));
  check("video/x-msvideo".equals(detect("RIFF0000AVI ")));
  check("audio/amr".equals(detect("#!AMR\n")));check("audio/amr-wb".equals(detect("#!AMR-WB\n")));
  check("audio/flac".equals(StreamProbe.mime("audio/x-flac")));check("video/mp4".equals(StreamProbe.mime("video/quicktime")));
  check("audio/aac".equals(StreamProbe.mime("audio/aacp")));check("application/ogg".equals(StreamProbe.mime("video/ogg")));
  for(int n=0;n<4;n++)check(StreamProbe.prefix(new byte[n],n)==null);
  URI root=new URI("https://example.test/channel");
  check(StreamProbe.allowed(root,new URI("https://cdn.test/stream"),false));
  check(StreamProbe.allowed(root,new URI("https://cdn.test/channel?token=fixture"),false));
  for(String u:new String[]{"http://cdn.test/channel","https://u:p@cdn.test/channel","https://cdn.test/channel#x","file:///a"})check(!StreamProbe.allowed(root,new URI(u),false));
  URI local=new URI("http://127.0.0.1:12345/stream");check(StreamProbe.allowed(local,local,false)==false&&StreamProbe.allowed(local,local,true));
  check(!StreamProbe.allowed(local,new URI("http://127.0.0.1:12346/stream"),true));
  check(StreamProbe.allowed(local,new URI("http://127.0.0.1:12345/opaque?fixture=local"),true));
  check(!StreamProbe.allowed(local,new URI("http://127.0.0.1:12345/opaque?fixture=wrong"),true));
  System.out.println("PASS: extension-independent media header/prefix routing, HTML rejection and redirect policy");
 }
}
