package org.zapnoria.geckolab;
import java.nio.file.*;
import java.util.Arrays;
import java.nio.charset.StandardCharsets;
public class PayloadTest {
 public static void main(String[] a)throws Exception{
  String[] files={"fixture.mp4","streams/hls/list.m3u8","streams/dash/list.mpd","streams/live.ts","streams/radio.mp3"},types={"video/mp4","application/x-mpegURL","application/dash+xml","video/mp2t","audio/mpeg"};
  int passed=0;
  for(int i=0;i<files.length;i++){byte[] b=Files.readAllBytes(Path.of(a[0],files[i]));check(types[i],PayloadEvidence.detect(Arrays.copyOf(b,Math.min(b.length,4096))));passed++;}
  for(String text:new String[]{"<html>video/mp4</html>","{\"mime\":\"video/mp4\"}","#EXTM3U\nhello", "<MPD bogus='yes'>", "<?xml version='1.0'?><html/>","ID3abcdefgh"}){check(null,PayloadEvidence.detect(text.getBytes(StandardCharsets.UTF_8)));passed++;}
  check(null,PayloadEvidence.detect(new byte[1024]));passed++;
  check(null,PayloadEvidence.detect(new byte[]{0,0,0,32,102,116,121,112}));passed++;
  System.out.println("PASS "+passed+" payload cases");
 }
 static void check(String expected,String actual){if(!java.util.Objects.equals(expected,actual))throw new AssertionError(expected+" vs "+actual);}
}
