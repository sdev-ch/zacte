/* SPDX-License-Identifier: Apache-2.0 */
package org.zapnoria.tv;
import org.zapnoria.remote.RemoteProtocol;
import java.io.*;
import java.net.*;

/** Explicitly enabled session, bound to private LAN address, bounded one-command frames. */
final class CompanionServer implements AutoCloseable {
 interface Receiver {void command(String command);}
 static final int PORT=org.zapnoria.remote.PairingCode.PORT;
 static final long PAIR_WINDOW_MS=120000L;
 private final long expires=android.os.SystemClock.elapsedRealtime()+PAIR_WINDOW_MS;
 private volatile boolean paired;
 boolean isPaired(){return paired;}
 boolean isLive(){return !closed&&!listener.isClosed()&&!isExpired();}
 long remainingMillis(){return Math.max(0,expires-android.os.SystemClock.elapsedRealtime());}
 boolean isExpired(){return !isPaired()&&remainingMillis()==0;}
 final String code;
 final org.zapnoria.remote.PairingLink link;
 private final Runnable onPaired;
 final String address;
 private final ServerSocket listener;
 private final Receiver receiver;
 interface Catalog {String page(int offset);}
 private volatile Catalog catalog=offset->"{}";
 private volatile Receiver castReceiver=value->{};
 void setCastReceiver(Receiver r){castReceiver=r;}
 interface TrackedReceiver {void cast(String id,String url);}
 private volatile TrackedReceiver trackedReceiver=(id,url)->castProgress(id,"failed");
 private final org.zapnoria.remote.CastProgress progress;
 void setTrackedReceiver(TrackedReceiver r){trackedReceiver=r;}
 void castProgress(String id,String state){progress.update(id,state,android.os.SystemClock.elapsedRealtime());}
 void retainCastReceipt(String id){progress.retainActive(id,android.os.SystemClock.elapsedRealtime());}
 interface LibraryReceiver {void add(String cmd,String url);}
 private volatile LibraryReceiver libraryReceiver=(cmd,url)->{};
 void setLibraryReceiver(LibraryReceiver r){libraryReceiver=r;}
 private CastHttpServer browserCast;
 void setCatalog(Catalog c){catalog=c;}
 private volatile boolean closed;
 private volatile Socket active;
 private final Thread thread;
 CompanionServer(InetAddress ip,Receiver r)throws IOException{this(ip,r,null,()->{});}
 CompanionServer(InetAddress ip,Receiver r,String saved,Runnable onPaired)throws IOException{this(ip,r,saved,onPaired,new org.zapnoria.remote.CastProgress());}
 CompanionServer(InetAddress ip,Receiver r,String saved,Runnable onPaired,org.zapnoria.remote.CastProgress progress)throws IOException{
  this.progress=java.util.Objects.requireNonNull(progress);this.onPaired=onPaired;paired=RemoteProtocol.validSecret(saved);code=paired?saved:RemoteProtocol.randomHex();link=new org.zapnoria.remote.PairingLink(code);
  if(!ip.isSiteLocalAddress()||ip.isLoopbackAddress()||!(ip instanceof Inet4Address))throw new IOException("private IPv4 required");
  address=ip.getHostAddress();receiver=r;listener=new ServerSocket();listener.bind(new InetSocketAddress(ip,PORT),4);listener.setSoTimeout(1000);
  // The public Chrome/Brave extension transport is retired in 0.1.5.
  // Native Connect uses only the authenticated TCP listener.
  thread=new Thread(this::serve,"zapnoria-remote");thread.setDaemon(true);thread.start();
 }
 boolean approveLink(String id,String code)throws Exception{if(closed||isExpired()||!link.approve(id,code))return false;markPaired();return true;}
 private synchronized void markPaired(){if(!paired&&!closed&&!isExpired()){paired=true;onPaired.run();}}
 private void serve(){long window=0;int accepted=0;while(!closed){if(isExpired()){close();return;}try(Socket s=listener.accept()){
   active=s;if(closed)return;if(!s.getInetAddress().isSiteLocalAddress())continue;s.setSoTimeout(1800);s.setTcpNoDelay(true);
   long now=android.os.SystemClock.elapsedRealtime();if(now-window>=1000){window=now;accepted=0;}if(++accepted>15)continue;
   String nonce=RemoteProtocol.randomHex();RemoteProtocol.writeLine(s.getOutputStream(),nonce);
   String[] frame=RemoteProtocol.readLine(s.getInputStream()).split(" ",-1);
   if(frame.length!=2||!RemoteProtocol.verify(code,nonce,frame[0],"cmd",frame[1]))continue;
   if(closed||isExpired())continue;
   boolean ping="PING".equals(frame[0]);
   if(!paired){if(!ping)continue;markPaired();if(!paired)continue;}
   if(RemoteProtocol.castStatus(frame[0])){String state=progress.status(frame[0].substring(12),android.os.SystemClock.elapsedRealtime());RemoteProtocol.writeLine(s.getOutputStream(),RemoteProtocol.sealCatalog(code,nonce,frame[0],state));continue;}
   if(RemoteProtocol.trackedCast(frame[0])){String url=RemoteProtocol.openCatalog(code,nonce,frame[0],RemoteProtocol.readCatalog(s.getInputStream()));String id=frame[0].substring(11);if(!org.zapnoria.remote.CastLink.valid(url)||!progress.start(id,android.os.SystemClock.elapsedRealtime()))continue;trackedReceiver.cast(id,url);RemoteProtocol.writeLine(s.getOutputStream(),RemoteProtocol.sign(code,nonce,frame[0],"ack"));continue;}
   if(RemoteProtocol.catalogCommand(frame[0])){String data=catalog.page(Integer.parseInt(frame[0].substring(5)));RemoteProtocol.writeLine(s.getOutputStream(),RemoteProtocol.sealCatalog(code,nonce,frame[0],data));continue;}
   if(RemoteProtocol.libraryCommand(frame[0])){String url=RemoteProtocol.openCatalog(code,nonce,frame[0],RemoteProtocol.readCatalog(s.getInputStream()));if(!org.zapnoria.remote.CastLink.permanent(url))continue;libraryReceiver.add(frame[0],url);}else if("CAST_URL".equals(frame[0])){String url=RemoteProtocol.openCatalog(code,nonce,frame[0],RemoteProtocol.readCatalog(s.getInputStream()));if(!org.zapnoria.remote.CastLink.valid(url))continue;castReceiver.command(url);}else if(!ping)receiver.command(frame[0]);
   RemoteProtocol.writeLine(s.getOutputStream(),RemoteProtocol.sign(code,nonce,frame[0],"ack"));
  }catch(Exception ignored){}finally{active=null;}}}
 @Override public void close(){closed=true;link.close();if(browserCast!=null)browserCast.close();try{listener.close();}catch(IOException ignored){}Socket s=active;if(s!=null)try{s.close();}catch(IOException ignored){}}
}
