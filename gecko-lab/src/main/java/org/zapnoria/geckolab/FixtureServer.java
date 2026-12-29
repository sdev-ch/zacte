/* SPDX-License-Identifier: Apache-2.0 */
package org.zapnoria.geckolab;

import android.content.Context;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.*;

/** Finite synthetic fixture; binds exclusively to loopback. Two distinct origins. */
final class FixtureServer implements AutoCloseable {
 private final ServerSocket page,media;
 private final ExecutorService workers=new ThreadPoolExecutor(6,6,0L,TimeUnit.MILLISECONDS,new ArrayBlockingQueue<>(24));
 private final java.util.Set<Socket> sockets=java.util.concurrent.ConcurrentHashMap.newKeySet();
 private final java.util.concurrent.atomic.AtomicInteger servedMedia=new java.util.concurrent.atomic.AtomicInteger(),servedRedirects=new java.util.concurrent.atomic.AtomicInteger(),servedErrors=new java.util.concurrent.atomic.AtomicInteger();
 private final Context context;private final byte[] video;private final String mime,format;
 FixtureServer(Context context)throws IOException{this(context,"webm");}
 FixtureServer(Context context,String requested)throws IOException{
  this.context=context.getApplicationContext();
  format="mp4".equals(requested)?"mp4":"webm";mime="mp4".equals(format)?"video/mp4":"video/webm";
  try(InputStream in=context.getAssets().open("fixture."+format);ByteArrayOutputStream out=new ByteArrayOutputStream()){
   byte[] buffer=new byte[8192];int n;while((n=in.read(buffer))!=-1){out.write(buffer,0,n);if(out.size()>8*1024*1024)throw new IOException("fixture too large");}video=out.toByteArray();
  }
  page=new ServerSocket(0,16,InetAddress.getByName("127.0.0.1"));
  try{media=new ServerSocket(0,16,InetAddress.getByName("127.0.0.1"));}catch(IOException e){page.close();throw e;}
  workers.execute(()->accept(page));workers.execute(()->accept(media));
 }
 String format(){return format;}
 final java.util.concurrent.atomic.AtomicInteger pageRequests=new java.util.concurrent.atomic.AtomicInteger();
 final java.util.concurrent.atomic.AtomicInteger refreshRequests=new java.util.concurrent.atomic.AtomicInteger();
 final java.util.concurrent.atomic.AtomicInteger manifests=new java.util.concurrent.atomic.AtomicInteger(),payloads=new java.util.concurrent.atomic.AtomicInteger();
 String streamUrl(String mode){if(!mode.matches("hls|dash|ts|audio|hls-generic|dash-generic|hls-mislabeled|dash-mislabeled|flac|opus|vorbis|wav|aac|mkv|flv|decoy"))throw new IllegalArgumentException("fixture mode");return "http://127.0.0.1:"+media.getLocalPort()+"/streams/"+mode+(mode.endsWith("-mislabeled")?"/entry.mp4":"/entry");}
 String url(){return "http://127.0.0.1:"+page.getLocalPort()+"/";}
 String localOnlyUrl(){return url()+"local-only";}
 String mseUrl(){return url()+"mse";}
 String directMediaUrl(){return "http://127.0.0.1:"+media.getLocalPort()+"/opaque";}
 String temporaryMediaUrl(){return directMediaUrl()+"?fixture=local";}
 boolean ownsOrigin(String raw){try{URI u=new URI(raw);return "http".equals(u.getScheme())&&"127.0.0.1".equals(u.getHost())&&u.getRawUserInfo()==null&&(u.getPort()==page.getLocalPort()||u.getPort()==media.getLocalPort());}catch(Exception e){return false;}}
 int mediaCount(){return servedMedia.get();}int redirectCount(){return servedRedirects.get();}int errorCount(){return servedErrors.get();}
 private void accept(ServerSocket server){while(!server.isClosed())try{Socket s=server.accept();sockets.add(s);try{workers.execute(()->{try{serve(s,server==page);}finally{sockets.remove(s);}});}catch(RejectedExecutionException e){sockets.remove(s);s.close();}}catch(IOException e){break;}}
 private static String line(InputStream in)throws IOException{
  ByteArrayOutputStream b=new ByteArrayOutputStream();for(int i=0;i<8192;i++){int ch=in.read();if(ch==-1)return null;if(ch==10)return b.toString("US-ASCII").trim();if(ch!=13)b.write(ch);}throw new IOException("line limit");
 }
 private void serve(Socket socket,boolean top){
  try(Socket s=socket){s.setSoTimeout(5000);InputStream in=new BufferedInputStream(s.getInputStream());OutputStream out=s.getOutputStream();
   String first=line(in);if(first==null)return;String[] parts=first.split(" ");if(parts.length!=3||!parts[0].equals("GET"))return;
   String range="";for(int i=0;i<64;i++){String h=line(in);if(h==null||h.isEmpty())break;if(h.regionMatches(true,0,"Range:",0,6))range=h.substring(6).trim();}
   String path=parts[1];
   if(top)pageRequests.incrementAndGet();
   if(!top&&path.startsWith("/streams/")){stream(out,path,range);return;}
   if(top&&(path.equals("/refresh")||path.equals("/refresh-veto"))){
    refreshRequests.incrementAndGet();
    html(out,"<meta name='viewport' content='width=device-width'><style>body{margin:0;height:400vh;background:linear-gradient(#fafafa,#80cfa1)}h2{padding:24px}</style><h2>Controlled scroll page</h2>"+(path.endsWith("veto")?"<script>document.addEventListener('touchstart',e=>e.preventDefault(),{passive:false})</script>":""));
   }
   else if(top&&path.equals("/")){String origin="http://127.0.0.1:"+media.getLocalPort();html(out,"<meta name='viewport' content='width=device-width'><h2>Zapnoria Engine Lab</h2><iframe title='Controlled player' allow='autoplay' style='width:100%;height:320px;border:0' src='"+origin+"/frame'></iframe><script>window.labDecoded=false;addEventListener('message',e=>{if(e.origin==='"+origin+"'&&e.source===document.querySelector('iframe').contentWindow&&e.data==='fixture-progress')window.labDecoded=true;})</script>");}
   else if(top&&path.equals("/mse")){String origin="http://127.0.0.1:"+media.getLocalPort();html(out,"<meta name='viewport' content='width=device-width'><iframe title='Controlled DASH MSE player' allow='autoplay' style='width:100%;height:320px;border:0' src='"+origin+"/mse-frame'></iframe>");}
   else if(!top&&path.equals("/mse-frame"))html(out,"<meta name='viewport' content='width=device-width'><video muted autoplay playsinline controls style='width:100%'></video><script> (async()=>{const v=document.querySelector('video'),ms=new MediaSource();v.src=URL.createObjectURL(ms); await new Promise(resolve=>ms.addEventListener('sourceopen',resolve,{once:true})); const manifest='/streams/dash/entry',res=await fetch(manifest);if(!res.ok)throw Error('manifest'); const xml=new DOMParser().parseFromString(await res.text(),'application/xml'); const r=[...xml.getElementsByTagName('Representation')].find(x=>(x.getAttribute('mimeType')||x.parentElement.getAttribute('mimeType')||'').startsWith('video/'));if(!r)throw Error('video representation'); const mime=(r.getAttribute('mimeType')||r.parentElement.getAttribute('mimeType'))+'; codecs=\"'+r.getAttribute('codecs')+'\"'; const tpl=r.getElementsByTagName('SegmentTemplate')[0]||r.parentElement.getElementsByTagName('SegmentTemplate')[0];if(!tpl)throw Error('template'); const sb=ms.addSourceBuffer(mime),id=r.getAttribute('id'),start=Number(tpl.getAttribute('startNumber')||'1'); function address(pattern,n){return new URL(pattern.replaceAll('$RepresentationID{String origin="http://127.0.0.1:"+media.getLocalPort();html(out,"<meta name='viewport' content='width=device-width'><h2>Zacte local playback test</h2><iframe title='Controlled local-only player' allow='autoplay' style='width:100%;height:320px;border:0' src='"+origin+"/local-frame'></iframe>");}
   else if(!top&&path.equals("/local-frame"))html(out,"<meta name='viewport' content='width=device-width'><video controls muted autoplay playsinline style='width:100%' src='/opaque?fixture=local'></video><script>fetch('/streams/decoy/entry').catch(()=>{});</script>");
   else if(!top&&path.equals("/frame"))html(out,"<meta name='viewport' content='width=device-width'><video controls muted autoplay playsinline style='width:100%' src='/redirect'></video><script>fetch('/missing').catch(()=>{});let v=document.querySelector('video');v.addEventListener('timeupdate',()=>{if(v.currentTime>1&&v.videoWidth>0&&!v.paused&&!v.error)parent.postMessage('fixture-progress','http://127.0.0.1:"+page.getLocalPort()+"')});</script>");
   else if(!top&&path.equals("/redirect")){servedRedirects.incrementAndGet();response(out,302,"Found","text/plain",new byte[0],0,0,"Location: /opaque\r\n");}
   else if(!top&&(path.equals("/opaque")||path.equals("/opaque?fixture=local"))){
    int start=0,end=video.length-1;boolean partial=range.startsWith("bytes=");
    if(partial){try{String[] p=range.substring(6).split("-",-1);if(p.length!=2)throw new Exception();start=Integer.parseInt(p[0]);if(!p[1].isEmpty())end=Math.min(end,Integer.parseInt(p[1]));if(start<0||start>end||end>=video.length)throw new Exception();}
     catch(Exception e){response(out,416,"Range Not Satisfiable","text/plain",new byte[0],0,0,"Content-Range: bytes */"+video.length+"\r\n");return;}}
    servedMedia.incrementAndGet();response(out,partial?206:200,partial?"Partial Content":"OK",mime,video,start,end-start+1,"Accept-Ranges: bytes\r\n"+(partial?"Content-Range: bytes "+start+"-"+end+"/"+video.length+"\r\n":""));
   }else{if(path.equals("/missing"))servedErrors.incrementAndGet();response(out,404,"Not Found","text/plain",new byte[0],0,0,"");}
  }catch(IOException ignored){}
 }
 private void stream(OutputStream out,String path,String range)throws IOException{
  // Fixed fixture namespace; no arbitrary paths or outbound requests.
  String asset=null,mime=null;boolean manifest=false,unknownLength=false;
  if(path.equals("/streams/decoy/entry")){byte[] fake="<html><body>Not video</body></html>".getBytes(StandardCharsets.UTF_8);response(out,200,"OK","video/mp4",fake,0,fake.length,"");return;}
  if(path.equals("/streams/hls-mislabeled/entry.mp4")){asset="streams/hls/list.m3u8";mime="video/mp4";manifest=true;}
  else if(path.equals("/streams/dash-mislabeled/entry.mp4")){asset="streams/dash/list.mpd";mime="audio/mpeg";manifest=true;}
  else if(path.matches("/streams/hls-mislabeled/seg[0-9]{3}\\.ts")){asset=path.replace("/hls-mislabeled/","/hls/").substring(1);mime="video/mp2t";}
  else if(path.matches("/streams/dash-mislabeled/(init|chunk)-stream[0-9]+(-[0-9]+)?\\.m4s")){asset=path.replace("/dash-mislabeled/","/dash/").substring(1);mime="video/mp4";}
  else if(path.equals("/streams/hls-generic/entry")){asset="streams/hls/list.m3u8";mime="application/octet-stream";manifest=true;}
  else if(path.equals("/streams/dash-generic/entry")){asset="streams/dash/list.mpd";mime="application/octet-stream";manifest=true;}
  else if(path.matches("/streams/hls-generic/seg[0-9]{3}\\.ts")){asset=path.replace("/hls-generic/","/hls/").substring(1);mime="video/mp2t";}
  else if(path.matches("/streams/dash-generic/(init|chunk)-stream[0-9]+(-[0-9]+)?\\.m4s")){asset=path.replace("/dash-generic/","/dash/").substring(1);mime="video/mp4";}
  else if(path.equals("/streams/hls/entry")){asset="streams/hls/list.m3u8";mime="application/vnd.apple.mpegurl";manifest=true;}
  else if(path.equals("/streams/dash/entry")){asset="streams/dash/list.mpd";mime="application/dash+xml";manifest=true;}
  else if(path.equals("/streams/ts/entry")){asset="streams/live.ts";mime="video/mp2t";unknownLength=true;}
  else if(path.equals("/streams/audio/entry")){asset="streams/radio.mp3";mime="audio/mpeg";}
  else if(path.matches("/streams/hls/seg[0-9]{3}\\.ts")){asset=path.substring(1);mime="video/mp2t";}
  else if(path.matches("/streams/dash/(init|chunk)-stream[0-9]+(-[0-9]+)?\\.m4s")){asset=path.substring(1);mime="video/mp4";}
  else if(path.equals("/streams/flac/entry")){asset="streams/extra/radio.flac";mime="application/octet-stream";}
  else if(path.equals("/streams/opus/entry")){asset="streams/extra/radio.opus";mime="application/octet-stream";}
  else if(path.equals("/streams/vorbis/entry")){asset="streams/extra/radio.ogg";mime="application/octet-stream";}
  else if(path.equals("/streams/wav/entry")){asset="streams/extra/radio.wav";mime="application/octet-stream";}
  else if(path.equals("/streams/aac/entry")){asset="streams/extra/radio.aac";mime="application/octet-stream";}
  else if(path.equals("/streams/mkv/entry")){asset="streams/extra/video.mkv";mime="application/octet-stream";}
  else if(path.equals("/streams/flv/entry")){asset="streams/extra/video.flv";mime="application/octet-stream";}
  if(asset==null){response(out,404,"Not Found","text/plain",new byte[0],0,0,"");return;}
  byte[] data;
  try(InputStream in=context.getAssets().open(asset);ByteArrayOutputStream bytes=new ByteArrayOutputStream()){
   byte[] buf=new byte[8192];int n;while((n=in.read(buf))!=-1){bytes.write(buf,0,n);if(bytes.size()>8*1024*1024)throw new IOException("asset too large");}data=bytes.toByteArray();
  }catch(FileNotFoundException e){response(out,404,"Not Found","text/plain",new byte[0],0,0,"");return;}
  if(unknownLength){
   // Finite, paced HTTP stream without a declared Content-Length; not an endless live service.
   payloads.incrementAndGet();
   out.write(("HTTP/1.1 200 OK\r\nContent-Type: "+mime+"\r\nCache-Control: no-store\r\nConnection: close\r\n\r\n").getBytes(StandardCharsets.US_ASCII));
   for(int i=0;i<data.length;i+=188*16){int n=Math.min(188*16,data.length-i);out.write(data,i,n);out.flush();try{Thread.sleep(12);}catch(InterruptedException e){Thread.currentThread().interrupt();return;}}
   return;
  }
  int start=0,end=data.length-1;boolean partial=range.startsWith("bytes=");
  if(partial){try{String[] parts=range.substring(6).split("-",-1);if(parts.length!=2)throw new Exception();start=Integer.parseInt(parts[0]);if(!parts[1].isEmpty())end=Math.min(end,Integer.parseInt(parts[1]));if(start<0||start>end)throw new Exception();}catch(Exception e){response(out,416,"Range Not Satisfiable","text/plain",new byte[0],0,0,"Content-Range: bytes */"+data.length+"\r\n");return;}}
  if(manifest)manifests.incrementAndGet();else payloads.incrementAndGet();
  response(out,partial?206:200,partial?"Partial Content":"OK",mime,data,start,end-start+1,"Accept-Ranges: bytes\r\n"+(partial?"Content-Range: bytes "+start+"-"+end+"/"+data.length+"\r\n":""));
 }
 private static void html(OutputStream out,String html)throws IOException{byte[] data=html.getBytes(StandardCharsets.UTF_8);response(out,200,"OK","text/html; charset=utf-8",data,0,data.length,"");}
 private static void response(OutputStream out,int status,String text,String mime,byte[] data,int offset,int length,String extra)throws IOException{
  out.write(("HTTP/1.1 "+status+" "+text+"\r\nContent-Type: "+mime+"\r\nContent-Length: "+length+"\r\nCache-Control: no-store\r\nConnection: close\r\n"+extra+"\r\n").getBytes(StandardCharsets.US_ASCII));out.write(data,offset,length);out.flush();
 }
 @Override public void close(){try{page.close();}catch(IOException ignored){}try{media.close();}catch(IOException ignored){}for(Socket s:sockets)try{s.close();}catch(IOException ignored){}workers.shutdownNow();}
}
,id).replace(/\\$Number(?:%0(\\d+)d)?\\$/g,(_,width)=>String(n).padStart(Number(width||0),'0')),new URL(manifest,location.href)).href;} async function append(url){const response=await fetch(url);if(!response.ok)throw Error('segment');const data=await response.arrayBuffer();await new Promise((resolve,reject)=>{sb.addEventListener('updateend',resolve,{once:true});sb.addEventListener('error',reject,{once:true});sb.appendBuffer(data);});} await append(address(tpl.getAttribute('initialization'),start));for(let n=start;n<start+3;n++)await append(address(tpl.getAttribute('media'),n));ms.endOfStream();await v.play(); })().catch(e=>{document.body.append(String(e));}); </script>");
   else if(top&&path.equals("/local-only")){String origin="http://127.0.0.1:"+media.getLocalPort();html(out,"<meta name='viewport' content='width=device-width'><h2>Zacte local playback test</h2><iframe title='Controlled local-only player' allow='autoplay' style='width:100%;height:320px;border:0' src='"+origin+"/local-frame'></iframe>");}
   else if(!top&&path.equals("/local-frame"))html(out,"<meta name='viewport' content='width=device-width'><video controls muted autoplay playsinline style='width:100%' src='/opaque?fixture=local'></video><script>fetch('/streams/decoy/entry').catch(()=>{});</script>");
   else if(!top&&path.equals("/frame"))html(out,"<meta name='viewport' content='width=device-width'><video controls muted autoplay playsinline style='width:100%' src='/redirect'></video><script>fetch('/missing').catch(()=>{});let v=document.querySelector('video');v.addEventListener('timeupdate',()=>{if(v.currentTime>1&&v.videoWidth>0&&!v.paused&&!v.error)parent.postMessage('fixture-progress','http://127.0.0.1:"+page.getLocalPort()+"')});</script>");
   else if(!top&&path.equals("/redirect")){servedRedirects.incrementAndGet();response(out,302,"Found","text/plain",new byte[0],0,0,"Location: /opaque\r\n");}
   else if(!top&&(path.equals("/opaque")||path.equals("/opaque?fixture=local"))){
    int start=0,end=video.length-1;boolean partial=range.startsWith("bytes=");
    if(partial){try{String[] p=range.substring(6).split("-",-1);if(p.length!=2)throw new Exception();start=Integer.parseInt(p[0]);if(!p[1].isEmpty())end=Math.min(end,Integer.parseInt(p[1]));if(start<0||start>end||end>=video.length)throw new Exception();}
     catch(Exception e){response(out,416,"Range Not Satisfiable","text/plain",new byte[0],0,0,"Content-Range: bytes */"+video.length+"\r\n");return;}}
    servedMedia.incrementAndGet();response(out,partial?206:200,partial?"Partial Content":"OK",mime,video,start,end-start+1,"Accept-Ranges: bytes\r\n"+(partial?"Content-Range: bytes "+start+"-"+end+"/"+video.length+"\r\n":""));
   }else{if(path.equals("/missing"))servedErrors.incrementAndGet();response(out,404,"Not Found","text/plain",new byte[0],0,0,"");}
  }catch(IOException ignored){}
 }
 private void stream(OutputStream out,String path,String range)throws IOException{
  // Fixed fixture namespace; no arbitrary paths or outbound requests.
  String asset=null,mime=null;boolean manifest=false,unknownLength=false;
  if(path.equals("/streams/decoy/entry")){byte[] fake="<html><body>Not video</body></html>".getBytes(StandardCharsets.UTF_8);response(out,200,"OK","video/mp4",fake,0,fake.length,"");return;}
  if(path.equals("/streams/hls-mislabeled/entry.mp4")){asset="streams/hls/list.m3u8";mime="video/mp4";manifest=true;}
  else if(path.equals("/streams/dash-mislabeled/entry.mp4")){asset="streams/dash/list.mpd";mime="audio/mpeg";manifest=true;}
  else if(path.matches("/streams/hls-mislabeled/seg[0-9]{3}\\.ts")){asset=path.replace("/hls-mislabeled/","/hls/").substring(1);mime="video/mp2t";}
  else if(path.matches("/streams/dash-mislabeled/(init|chunk)-stream[0-9]+(-[0-9]+)?\\.m4s")){asset=path.replace("/dash-mislabeled/","/dash/").substring(1);mime="video/mp4";}
  else if(path.equals("/streams/hls-generic/entry")){asset="streams/hls/list.m3u8";mime="application/octet-stream";manifest=true;}
  else if(path.equals("/streams/dash-generic/entry")){asset="streams/dash/list.mpd";mime="application/octet-stream";manifest=true;}
  else if(path.matches("/streams/hls-generic/seg[0-9]{3}\\.ts")){asset=path.replace("/hls-generic/","/hls/").substring(1);mime="video/mp2t";}
  else if(path.matches("/streams/dash-generic/(init|chunk)-stream[0-9]+(-[0-9]+)?\\.m4s")){asset=path.replace("/dash-generic/","/dash/").substring(1);mime="video/mp4";}
  else if(path.equals("/streams/hls/entry")){asset="streams/hls/list.m3u8";mime="application/vnd.apple.mpegurl";manifest=true;}
  else if(path.equals("/streams/dash/entry")){asset="streams/dash/list.mpd";mime="application/dash+xml";manifest=true;}
  else if(path.equals("/streams/ts/entry")){asset="streams/live.ts";mime="video/mp2t";unknownLength=true;}
  else if(path.equals("/streams/audio/entry")){asset="streams/radio.mp3";mime="audio/mpeg";}
  else if(path.matches("/streams/hls/seg[0-9]{3}\\.ts")){asset=path.substring(1);mime="video/mp2t";}
  else if(path.matches("/streams/dash/(init|chunk)-stream[0-9]+(-[0-9]+)?\\.m4s")){asset=path.substring(1);mime="video/mp4";}
  else if(path.equals("/streams/flac/entry")){asset="streams/extra/radio.flac";mime="application/octet-stream";}
  else if(path.equals("/streams/opus/entry")){asset="streams/extra/radio.opus";mime="application/octet-stream";}
  else if(path.equals("/streams/vorbis/entry")){asset="streams/extra/radio.ogg";mime="application/octet-stream";}
  else if(path.equals("/streams/wav/entry")){asset="streams/extra/radio.wav";mime="application/octet-stream";}
  else if(path.equals("/streams/aac/entry")){asset="streams/extra/radio.aac";mime="application/octet-stream";}
  else if(path.equals("/streams/mkv/entry")){asset="streams/extra/video.mkv";mime="application/octet-stream";}
  else if(path.equals("/streams/flv/entry")){asset="streams/extra/video.flv";mime="application/octet-stream";}
  if(asset==null){response(out,404,"Not Found","text/plain",new byte[0],0,0,"");return;}
  byte[] data;
  try(InputStream in=context.getAssets().open(asset);ByteArrayOutputStream bytes=new ByteArrayOutputStream()){
   byte[] buf=new byte[8192];int n;while((n=in.read(buf))!=-1){bytes.write(buf,0,n);if(bytes.size()>8*1024*1024)throw new IOException("asset too large");}data=bytes.toByteArray();
  }catch(FileNotFoundException e){response(out,404,"Not Found","text/plain",new byte[0],0,0,"");return;}
  if(unknownLength){
   // Finite, paced HTTP stream without a declared Content-Length; not an endless live service.
   payloads.incrementAndGet();
   out.write(("HTTP/1.1 200 OK\r\nContent-Type: "+mime+"\r\nCache-Control: no-store\r\nConnection: close\r\n\r\n").getBytes(StandardCharsets.US_ASCII));
   for(int i=0;i<data.length;i+=188*16){int n=Math.min(188*16,data.length-i);out.write(data,i,n);out.flush();try{Thread.sleep(12);}catch(InterruptedException e){Thread.currentThread().interrupt();return;}}
   return;
  }
  int start=0,end=data.length-1;boolean partial=range.startsWith("bytes=");
  if(partial){try{String[] parts=range.substring(6).split("-",-1);if(parts.length!=2)throw new Exception();start=Integer.parseInt(parts[0]);if(!parts[1].isEmpty())end=Math.min(end,Integer.parseInt(parts[1]));if(start<0||start>end)throw new Exception();}catch(Exception e){response(out,416,"Range Not Satisfiable","text/plain",new byte[0],0,0,"Content-Range: bytes */"+data.length+"\r\n");return;}}
  if(manifest)manifests.incrementAndGet();else payloads.incrementAndGet();
  response(out,partial?206:200,partial?"Partial Content":"OK",mime,data,start,end-start+1,"Accept-Ranges: bytes\r\n"+(partial?"Content-Range: bytes "+start+"-"+end+"/"+data.length+"\r\n":""));
 }
 private static void html(OutputStream out,String html)throws IOException{byte[] data=html.getBytes(StandardCharsets.UTF_8);response(out,200,"OK","text/html; charset=utf-8",data,0,data.length,"");}
 private static void response(OutputStream out,int status,String text,String mime,byte[] data,int offset,int length,String extra)throws IOException{
  out.write(("HTTP/1.1 "+status+" "+text+"\r\nContent-Type: "+mime+"\r\nContent-Length: "+length+"\r\nCache-Control: no-store\r\nConnection: close\r\n"+extra+"\r\n").getBytes(StandardCharsets.US_ASCII));out.write(data,offset,length);out.flush();
 }
 @Override public void close(){try{page.close();}catch(IOException ignored){}try{media.close();}catch(IOException ignored){}for(Socket s:sockets)try{s.close();}catch(IOException ignored){}workers.shutdownNow();}
}
