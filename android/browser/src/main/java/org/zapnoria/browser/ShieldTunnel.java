/* SPDX-License-Identifier: Apache-2.0 */
package org.zapnoria.browser;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

/** Bounded loopback CONNECT tunnel; never terminates origin TLS. */
final class ShieldTunnel implements Closeable {
 interface Resolver { List<InetAddress> lookup(String host)throws IOException; }
 interface Connector { Socket connect(InetAddress ip,int port)throws IOException; }
 private final ServerSocket listener;
 private final Resolver resolver;
 private final Connector connector;
 private final ExecutorService workers=Executors.newFixedThreadPool(12),relays=Executors.newFixedThreadPool(12);
 private final Semaphore slots=new Semaphore(12);
 private final Set<Socket> sockets=Collections.synchronizedSet(new HashSet<>());
 private final AtomicLong queries=new AtomicLong(),refused=new AtomicLong();
 private volatile boolean closed;
 ShieldTunnel(Resolver r)throws IOException{this(r,(ip,port)->{Socket s=new Socket(Proxy.NO_PROXY);try{s.connect(new InetSocketAddress(ip,port),5000);return s;}catch(IOException e){s.close();throw e;}});}
 ShieldTunnel(Resolver r,Connector c)throws IOException{
  resolver=r;connector=c;listener=new ServerSocket();listener.bind(new InetSocketAddress(InetAddress.getByAddress(new byte[]{127,0,0,1}),0),16);
  Thread t=new Thread(this::accept,"shield-listener");t.setDaemon(true);t.start();
 }
 int port(){return listener.getLocalPort();}
 long queries(){return queries.get();}
 long refused(){return refused.get();}
 private void accept(){while(!closed){try{Socket s=listener.accept();if(!slots.tryAcquire()){s.close();continue;}sockets.add(s);try{workers.execute(()->{try{serve(s);}finally{closeSocket(s);slots.release();}});}catch(RejectedExecutionException e){closeSocket(s);slots.release();}}catch(IOException e){if(!closed)close();}}}
 private void closeSocket(Socket s){if(s==null)return;sockets.remove(s);try{s.close();}catch(IOException ignored){}}
 private static String line(InputStream in,int max)throws IOException{ByteArrayOutputStream b=new ByteArrayOutputStream();while(b.size()<max){int c=in.read();if(c<0)throw new EOFException();if(c==13){if(in.read()!=10)throw new IOException("line");return b.toString("US-ASCII");}if(c<32||c>126)throw new IOException("line");b.write(c);}throw new IOException("header too long");}
 private static void reply(OutputStream out,String status)throws IOException{out.write(("HTTP/1.1 "+status+"\r\nContent-Length: 0\r\n\r\n").getBytes(StandardCharsets.US_ASCII));out.flush();}
 static String destination(String request)throws IOException{
  String[] p=request.split(" ",-1);if(p.length!=3||!"CONNECT".equals(p[0])||!p[2].matches("HTTP/1\\.[01]"))throw new IOException("CONNECT only");
  String a=p[1];if(!a.endsWith(":443"))throw new IOException("HTTPS port only");
  String host=a.substring(0,a.length()-4).toLowerCase(Locale.ROOT);
  if(host.endsWith("."))host=host.substring(0,host.length()-1);
  if(host.length()>253||!host.matches("[a-z0-9](?:[a-z0-9.-]*[a-z0-9])?")||!host.contains(".")||host.matches("[0-9.]+"))throw new IOException("DNS hostname required");
  for(String label:host.split("\\.",-1))if(label.length()>63||!label.matches("[a-z0-9](?:[a-z0-9-]*[a-z0-9])?"))throw new IOException("hostname");
  return host;
 }
 static boolean publicAddress(InetAddress ip){
  if(ip.isAnyLocalAddress()||ip.isLoopbackAddress()||ip.isLinkLocalAddress()||ip.isSiteLocalAddress()||ip.isMulticastAddress())return false;
  byte[] a=ip.getAddress();int x=a[0]&255,y=a[1]&255,z=a[2]&255;
  if(a.length==4)return x>0&&x<224&&x!=127&&!(x==100&&y>=64&&y<=127)&&!(x==192&&y==0&&(z==0||z==2))&&!(x==198&&(y==18||y==19||y==51))&&!(x==203&&y==0&&z==113);
  return (x&224)==32&&!(x==0x20&&y==1&&(a[2]&255)==0x0d&&(a[3]&255)==0xb8)&&!(x==0x20&&y==2);
 }
 private void serve(Socket client){Socket remote=null;boolean connected=false;try{
  client.setSoTimeout(10000);BufferedInputStream in=new BufferedInputStream(client.getInputStream());OutputStream out=client.getOutputStream();
  String host=destination(line(in,2048));int size=0;for(;;){String h=line(in,4096);size+=h.length()+2;if(size>16384)throw new IOException("headers");if(h.isEmpty())break;}
  queries.incrementAndGet();List<InetAddress> ips=resolver.lookup(host);int tries=0;
  for(InetAddress ip:ips){if(!publicAddress(ip))continue;if(++tries>4||closed)break;try{remote=connector.connect(ip,443);break;}catch(IOException ignored){}}
  if(remote==null){refused.incrementAndGet();reply(out,"502 Bad Gateway");return;}
  sockets.add(remote);if(closed)return;client.setSoTimeout(120000);remote.setSoTimeout(120000);reply(out,"200 Connection Established");connected=true;
  Socket upstream=remote;relays.execute(()->{try{copy(upstream.getInputStream(),out);}catch(IOException ignored){}finally{closeSocket(upstream);closeSocket(client);}});
  copy(in,remote.getOutputStream());
 }catch(IOException|RuntimeException e){if(!connected){refused.incrementAndGet();try{reply(client.getOutputStream(),"502 Bad Gateway");}catch(IOException ignored){}}}finally{closeSocket(remote);}}
 private static void copy(InputStream in,OutputStream out)throws IOException{byte[] b=new byte[16384];for(int n;(n=in.read(b))!=-1;){out.write(b,0,n);out.flush();}}
 @Override public void close(){closed=true;try{listener.close();}catch(IOException ignored){}synchronized(sockets){for(Socket s:new ArrayList<>(sockets))closeSocket(s);}workers.shutdownNow();relays.shutdownNow();}
}
