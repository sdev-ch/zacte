package org.zapnoria.browser;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class ShieldTunnelTest {
 private static Socket request(ShieldTunnel t,String line)throws Exception{
  Socket s=new Socket("127.0.0.1",t.port());s.setSoTimeout(5000);s.getOutputStream().write((line+"\r\nHost: fixture.example\r\n\r\n").getBytes(StandardCharsets.US_ASCII));s.getOutputStream().flush();return s;
 }
 private static String header(InputStream in)throws Exception{
  ByteArrayOutputStream b=new ByteArrayOutputStream();int end=0;while(b.size()<4096){int x=in.read();if(x<0)throw new EOFException();b.write(x);end=(end<<8)|x;if(end==0x0d0a0d0a)return b.toString("US-ASCII");}throw new IOException("header");
 }
 @Test public void rejectsPrivateAndBlockedAddresses()throws Exception{
  AtomicInteger dial=new AtomicInteger();
  try(ShieldTunnel t=new ShieldTunnel(host->Arrays.asList(InetAddress.getByName("0.0.0.0"),InetAddress.getByName("192.168.1.2"),InetAddress.getByName("127.0.0.1"),InetAddress.getByName("fc00::1")),(ip,port)->{dial.incrementAndGet();throw new IOException();})){
   try(Socket s=request(t,"CONNECT ads.example:443 HTTP/1.1")){assertTrue(header(s.getInputStream()).startsWith("HTTP/1.1 502"));}
   assertEquals(0,dial.get());assertEquals(1,t.queries());assertEquals(1,t.refused());
   try(Socket s=request(t,"CONNECT 127.0.0.1:443 HTTP/1.1")){assertTrue(header(s.getInputStream()).startsWith("HTTP/1.1 502"));}
   assertEquals(1,t.queries());
  }
 }
 @Test public void forwardsOpaqueBytesOnlyToResolvedAddress()throws Exception{
  try(ServerSocket upstream=new ServerSocket(0,1,InetAddress.getByName("127.0.0.1"))){
   upstream.setSoTimeout(5000);InetAddress expected=InetAddress.getByName("93.184.216.34");
   try(ShieldTunnel t=new ShieldTunnel(host->{assertEquals("video.example",host);return Collections.singletonList(expected);},(ip,port)->{assertEquals(expected,ip);assertEquals(443,port);return new Socket("127.0.0.1",upstream.getLocalPort());});
       Socket client=request(t,"CONNECT video.example:443 HTTP/1.1");Socket server=upstream.accept()){
    server.setSoTimeout(5000);assertTrue(header(client.getInputStream()).startsWith("HTTP/1.1 200"));
    client.getOutputStream().write(42);client.getOutputStream().flush();assertEquals(42,server.getInputStream().read());
    server.getOutputStream().write(71);server.getOutputStream().flush();assertEquals(71,client.getInputStream().read());
   }
  }
 }
 @Test public void destinationIsRestricted()throws Exception{
  assertEquals("media.example",ShieldTunnel.destination("CONNECT MEDIA.example:443 HTTP/1.1"));
  for(String line:new String[]{"GET https://media.example HTTP/1.1","CONNECT localhost:443 HTTP/1.1","CONNECT example.org:22 HTTP/1.1","CONNECT bad..example:443 HTTP/1.1","CONNECT user@host.example:443 HTTP/1.1","CONNECT 127.0.0.1:443 HTTP/1.1"})try{ShieldTunnel.destination(line);fail(line);}catch(IOException expected){}
 }
}
