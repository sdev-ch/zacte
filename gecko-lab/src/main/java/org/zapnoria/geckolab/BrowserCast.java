/* SPDX-License-Identifier: GPL-3.0-or-later */
package org.zapnoria.geckolab;

import org.zapnoria.remote.*;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/** Explicit user-selected direct media handoff. Never accepts browser session secrets. */
final class BrowserCast {
 interface Transport {
  void pair() throws Exception;
  String status(String id) throws Exception;
  void send(String id,String url) throws Exception;
 }
 interface Delay {void waitForNext() throws InterruptedException;}
 static Transport receiver(PairingCode p) {
  return new Transport(){
   public void pair()throws Exception{RemoteClient.send(p.address,PairingCode.PORT,p.secret,"PING");}
   public String status(String id)throws Exception{return RemoteClient.castStatus(p.address,PairingCode.PORT,p.secret,id);}
   public void send(String id,String url)throws Exception{RemoteClient.castTracked(p.address,PairingCode.PORT,p.secret,id,url);}
  };
 }
 static boolean validSource(String url){return CastLink.permanent(url);}
 static String run(Transport t,String url,BooleanSupplier cancelled,Consumer<String> progress,Delay delay)throws Exception{
  if(!validSource(url))throw new IllegalArgumentException("Direct HTTPS address required");
  if(cancelled.getAsBoolean())return "cancelled";
  progress.accept("connecting");t.pair();
  String id=RemoteProtocol.randomHex();
  if(cancelled.getAsBoolean())return "cancelled";
  if(!"unknown".equals(t.status(id)))throw new IllegalStateException("Unexpected receiver receipt");
  if(cancelled.getAsBoolean())return "cancelled";
  t.send(id,url);progress.accept("sent");
  boolean frame=false;
  for(int i=0;i<18;i++){
   if(cancelled.getAsBoolean())return "cancelled";
   String state=t.status(id);
   if(!CastProgress.validState(state))throw new IllegalStateException("Invalid receipt");
   if("playing".equals(state)||"failed".equals(state)||"cancelled".equals(state))return state;
   if("frame".equals(state))frame=true;
   progress.accept(state);
   delay.waitForNext();
  }
  return frame?"frame":"unconfirmed";
 }
}
