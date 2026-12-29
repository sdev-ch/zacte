package org.zapnoria.geckolab;
import java.nio.charset.StandardCharsets;
/** Conservative signature hints, never a substitute for decoder acceptance. */
final class PayloadEvidence {
 static String detect(byte[] b){
  if(b==null||b.length<8)return null;
  if(b.length>=4&&(b[0]&255)==0x1a&&(b[1]&255)==0x45&&(b[2]&255)==0xdf&&(b[3]&255)==0xa3)return "video/webm";
  long box=((b[0]&255L)<<24)|((b[1]&255L)<<16)|((b[2]&255L)<<8)|(b[3]&255L);
  if(b.length>=16&&box>=16&&box<=b.length&&ascii(b,4,"ftyp"))return "video/mp4";
  if(b.length>=188*4){boolean ts=true;for(int i=0;i<4;i++){int k=i*188;if((b[k]&255)!=0x47||((b[k+3]>>4)&3)==0||(b[k+1]&0x80)!=0){ts=false;break;}}if(ts)return "video/mp2t";}
  String s=new String(b,0,Math.min(b.length,4096),StandardCharsets.UTF_8).replaceFirst("^\uFEFF", "").trim();
  if(s.startsWith("#EXTM3U\n")||s.startsWith("#EXTM3U\r\n")){if(s.contains("#EXTINF:")||s.contains("#EXT-X-STREAM-INF:"))return "application/x-mpegURL";}
  if(s.startsWith("<?xml")){int end=s.indexOf("?>");s=end>=0?s.substring(end+2).trim():"";}
  if((s.startsWith("<MPD ")||s.startsWith("<MPD\n")||s.startsWith("<MPD>"))&&s.contains("urn:mpeg:dash:schema:mpd:2011"))return "application/dash+xml";
  int offset=0;
  if(ascii(b,0,"ID3")){if(b.length<10)return null;for(int i=6;i<10;i++)if((b[i]&128)!=0)return null;offset=10+((b[6]&127)<<21)+((b[7]&127)<<14)+((b[8]&127)<<7)+(b[9]&127);}
  int frame=mp3FrameLength(b,offset);if(frame>0&&mp3FrameLength(b,offset+frame)>0)return "audio/mpeg";
  return null;
 }
 private static boolean ascii(byte[] b,int p,String s){if(p<0||p>b.length-s.length())return false;for(int i=0;i<s.length();i++)if(b[p+i]!=(byte)s.charAt(i))return false;return true;}
 private static int mp3FrameLength(byte[] b,int p){
  if(p<0||p>b.length-4||(b[p]&255)!=255||(b[p+1]&0xfe)!=0xfa)return -1;
  int rate=(b[p+2]>>4)&15,sample=(b[p+2]>>2)&3;
  int[] rates={0,32,40,48,56,64,80,96,112,128,160,192,224,256,320,0},samples={44100,48000,32000};
  if(rate==0||rate==15||sample==3)return -1;
  return 144000*rates[rate]/samples[sample]+((b[p+2]>>1)&1);
 }
}
