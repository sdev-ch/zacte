/* SPDX-License-Identifier: AGPL-3.0-only */
package org.zapnoria.remote;
import java.net.*;
import java.util.*;
/** DNS-SD results are hints only. Require an authenticated PING, never replay a user command. */
public final class SavedScreenRecovery {
 private SavedScreenRecovery(){}
 public interface Current {boolean getAsBoolean();}
 public interface Probe {void authenticate(InetAddress ip)throws Exception;}
 public static InetAddress find(InetAddress old,List<InetAddress> hints,Current current,Probe probe){
  Set<InetAddress> seen=new HashSet<>();int attempts=0;
  for(InetAddress ip:hints){
   if(!current.getAsBoolean())return null;
   if(!(ip instanceof Inet4Address)||!ip.isSiteLocalAddress()||ip.isLoopbackAddress()||ip.equals(old)||!seen.add(ip))continue;
   if(attempts++>=8)break;
   try{probe.authenticate(ip);return current.getAsBoolean()?ip:null;}catch(Exception ignored){}
  }
  return null;
 }
}
