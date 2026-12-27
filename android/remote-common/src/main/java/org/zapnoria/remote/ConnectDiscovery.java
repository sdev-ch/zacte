/* SPDX-License-Identifier: Apache-2.0 */
package org.zapnoria.remote;
import android.content.Context;
import android.net.nsd.NsdManager;
import android.net.nsd.NsdServiceInfo;
import android.os.Handler;
import android.os.Looper;
import java.net.*;
import java.util.*;

/** Local DNS-SD discovery is an address hint only. Pairing authentication remains mandatory. */
public final class ConnectDiscovery implements AutoCloseable {
 public static final String TYPE="_zapnoria._tcp.";
 public static final class Device {
  public final String name; public final InetAddress address;
  Device(String name,InetAddress address){this.name=name;this.address=address;}
 }
 public interface Result {void done(List<Device> devices);}
 private final NsdManager manager;
 private final Handler main=new Handler(Looper.getMainLooper());
 private final ArrayDeque<NsdServiceInfo> queue=new ArrayDeque<>();
 private final LinkedHashMap<String,Device> devices=new LinkedHashMap<>();
 private final HashSet<String> seen=new HashSet<>();
 private NsdManager.DiscoveryListener listener;
 private NsdManager.RegistrationListener registration;
 private android.net.wifi.WifiManager.MulticastLock multicast;
 private boolean closed,resolving;
 private int generation;
 private Result callback;
 private final Runnable timeout=this::finish;
 public ConnectDiscovery(Context context){
  Context app=context.getApplicationContext();manager=(NsdManager)app.getSystemService(Context.NSD_SERVICE);
  try{android.net.wifi.WifiManager wifi=(android.net.wifi.WifiManager)app.getSystemService(Context.WIFI_SERVICE);if(wifi!=null){multicast=wifi.createMulticastLock("zapnoria-discovery");multicast.setReferenceCounted(false);}}catch(Exception ignored){}
 }
 public static boolean validAddress(InetAddress a,int port){return a instanceof Inet4Address&&a.isSiteLocalAddress()&&!a.isLoopbackAddress()&&port==PairingCode.PORT;}
 public void advertise(String name){
  if(closed||manager==null||registration!=null)return;
  NsdServiceInfo info=new NsdServiceInfo();info.setServiceName(name);info.setServiceType(TYPE);info.setPort(PairingCode.PORT);
  NsdManager.RegistrationListener r=new NsdManager.RegistrationListener(){
   public void onServiceRegistered(NsdServiceInfo i){main.post(()->{if(closed||registration!=this)try{manager.unregisterService(this);}catch(Exception ignored){}});}
   public void onRegistrationFailed(NsdServiceInfo i,int e){main.post(()->{if(registration==this)registration=null;});}
   public void onServiceUnregistered(NsdServiceInfo i){}
   public void onUnregistrationFailed(NsdServiceInfo i,int e){}
  };registration=r;
  try{manager.registerService(info,NsdManager.PROTOCOL_DNS_SD,r);}catch(Exception e){registration=null;}
 }
 public void discover(Result result){
  if(closed||manager==null){result.done(Collections.emptyList());return;}
  stopDiscovery();queue.clear();devices.clear();seen.clear();resolving=false;callback=result;final int ticket=++generation;
  try{if(multicast!=null)multicast.acquire();}catch(Exception ignored){}
  NsdManager.DiscoveryListener d=new NsdManager.DiscoveryListener(){
   public void onDiscoveryStarted(String t){}
   public void onDiscoveryStopped(String t){}
   public void onStartDiscoveryFailed(String t,int e){main.post(()->{if(ticket==generation)finish();});}
   public void onStopDiscoveryFailed(String t,int e){}
   public void onServiceFound(NsdServiceInfo i){main.post(()->{if(ticket==generation&&callback!=null&&seen.size()<24&&(TYPE.equalsIgnoreCase(i.getServiceType())||"_zapnoria._tcp".equalsIgnoreCase(i.getServiceType()))&&seen.add(i.getServiceName())){queue.add(i);resolveNext(ticket);}});}
   public void onServiceLost(NsdServiceInfo i){main.post(()->{if(ticket==generation)devices.remove(i.getServiceName());});}
  };listener=d;
  try{manager.discoverServices(TYPE,NsdManager.PROTOCOL_DNS_SD,d);main.postDelayed(timeout,5000);}catch(Exception e){finish();}
 }
 @SuppressWarnings("deprecation")
 private void resolveNext(int ticket){
  if(resolving||queue.isEmpty()||ticket!=generation||callback==null)return;resolving=true;NsdServiceInfo item=queue.remove();
  try{manager.resolveService(item,new NsdManager.ResolveListener(){
   public void onResolveFailed(NsdServiceInfo i,int e){main.post(()->{if(ticket==generation){resolving=false;resolveNext(ticket);}});}
   public void onServiceResolved(NsdServiceInfo i){main.post(()->{if(ticket!=generation||callback==null)return;resolving=false;InetAddress a=i.getHost();String name=i.getServiceName();if(validAddress(a,i.getPort())&&name!=null){String safe=name.replaceAll("[\\p{Cntrl}\\p{Cf}]"," ").trim();if(!safe.isEmpty())devices.put(name,new Device(safe.length()>80?safe.substring(0,80):safe,a));}resolveNext(ticket);});}
  });}catch(Exception e){resolving=false;resolveNext(ticket);}
 }
 private void finish(){Result result=callback;List<Device> snapshot=new ArrayList<>(devices.values());stopDiscovery();if(result!=null)result.done(snapshot);}
 private void stopDiscovery(){generation++;callback=null;main.removeCallbacks(timeout);NsdManager.DiscoveryListener old=listener;listener=null;if(old!=null)try{manager.stopServiceDiscovery(old);}catch(Exception ignored){}try{if(multicast!=null&&multicast.isHeld())multicast.release();}catch(Exception ignored){}queue.clear();resolving=false;}
 public void cancel(){stopDiscovery();}
 @Override public void close(){closed=true;stopDiscovery();NsdManager.RegistrationListener old=registration;registration=null;if(old!=null)try{manager.unregisterService(old);}catch(Exception ignored){}}
}
