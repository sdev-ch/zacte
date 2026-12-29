/* SPDX-License-Identifier: GPL-3.0-or-later */
package org.zapnoria.tv;
import android.app.AlertDialog;
import android.os.SystemClock;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.zapnoria.remote.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.*;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class TvCastRuntimeTest {
 private static InetAddress privateIp()throws Exception{
  java.util.Enumeration<NetworkInterface> all=NetworkInterface.getNetworkInterfaces();
  while(all.hasMoreElements()){NetworkInterface n=all.nextElement();if(!n.isUp()||n.isLoopback())continue;java.util.Enumeration<InetAddress> a=n.getInetAddresses();while(a.hasMoreElements()){InetAddress ip=a.nextElement();if(ip instanceof Inet4Address&&ip.isSiteLocalAddress()&&!ip.isLoopbackAddress())return ip;}}
  throw new AssertionError("Private IPv4 required");
 }
 private static void confirm(MainActivity a,String url,String id,CompanionServer server){
  try{java.lang.reflect.Method m=MainActivity.class.getDeclaredMethod("confirmCast",String.class,String.class,CompanionServer.class);m.setAccessible(true);m.invoke(a,url,id,server);}catch(Exception e){throw new AssertionError(e);}
 }
 @Test public void authenticatedTvReceiverRequiresConsentAndDecodedProgress()throws Exception{
  assertEquals("true",InstrumentationRegistry.getArguments().getString("expectedTv"));
  InetAddress ip=privateIp();
  try(Fixture fixture=new Fixture();ActivityScenario<MainActivity> sc=ActivityScenario.launch(MainActivity.class)){
   AtomicReference<MainActivity> activity=new AtomicReference<>();
   sc.onActivity(a->{assertTrue((boolean)PulseRuntimeTest.field(a,"television"));PulseRuntimeTest.call(a,"stopCompanion");PulseRuntimeTest.call(a,"finishStartup");activity.set(a);});
   try(CompanionServer server=new CompanionServer(ip,cmd->{})){
    sc.onActivity(a->PulseRuntimeTest.set(a,"companion",server));
    server.setTrackedReceiver((id,url)->{MainActivity a=activity.get();a.runOnUiThread(()->confirm(a,url,id,server));});
    RemoteClient.send(ip,CompanionServer.PORT,server.code,"PING");
    String id=RemoteProtocol.randomHex();
    RemoteClient.castTracked(ip,CompanionServer.PORT,server.code,id,fixture.url());
    AtomicBoolean ready=new AtomicBoolean();
    long end=SystemClock.elapsedRealtime()+5000;
    while(!ready.get()&&SystemClock.elapsedRealtime()<end){sc.onActivity(a->{AlertDialog d=(AlertDialog)PulseRuntimeTest.field(a,"managedDialog");ready.set(d!=null&&d.isShowing());});SystemClock.sleep(100);}
    assertTrue("Explicit receiver consent",ready.get());assertEquals(0,fixture.requests.get());
    assertEquals("pending",RemoteClient.castStatus(ip,CompanionServer.PORT,server.code,id));
    sc.onActivity(a->((AlertDialog)PulseRuntimeTest.field(a,"managedDialog")).getButton(AlertDialog.BUTTON_POSITIVE).performClick());
    String state="pending";end=SystemClock.elapsedRealtime()+25000;
    while(SystemClock.elapsedRealtime()<end){state=RemoteClient.castStatus(ip,CompanionServer.PORT,server.code,id);if("playing".equals(state)||"failed".equals(state)||"cancelled".equals(state))break;SystemClock.sleep(150);}
    assertEquals("Sustained native TV receipt","playing",state);
    assertTrue("Independent HTTP request",fixture.requests.get()>0);
    sc.onActivity(a->{ExoPlayer player=(ExoPlayer)PulseRuntimeTest.field(a,"player");assertNotNull(player);assertTrue(player.isPlaying());assertTrue(player.getCurrentPosition()>=750);assertTrue(player.getVideoSize().width>0);PulseRuntimeTest.call(a,"closePlayer");PulseRuntimeTest.set(a,"companion",null);});
   }
  }
 }
 /** Test-only finite original media, no external network or production changes. */
 private static final class Fixture implements AutoCloseable{
  final ServerSocket socket;final byte[] bytes;final AtomicInteger requests=new AtomicInteger();volatile boolean closed;
  Fixture()throws Exception{
   try(InputStream in=InstrumentationRegistry.getInstrumentation().getTargetContext().getAssets().open("demo/aurora.webm");ByteArrayOutputStream out=new ByteArrayOutputStream()){
    byte[] buffer=new byte[8192];for(int n;(n=in.read(buffer))!=-1;){out.write(buffer,0,n);if(out.size()>8*1024*1024)throw new IOException("Fixture too large");}bytes=out.toByteArray();
   }
   socket=new ServerSocket(0,4,InetAddress.getByName("127.0.0.1"));Thread t=new Thread(this::serve,"tv-test-fixture");t.setDaemon(true);t.start();
  }
  String url(){return "http://127.0.0.1:"+socket.getLocalPort()+"/fixture.webm";}
  void serve(){while(!closed){try(Socket client=socket.accept()){
    client.setSoTimeout(3000);BufferedReader in=new BufferedReader(new InputStreamReader(client.getInputStream(),StandardCharsets.US_ASCII));
    String first=in.readLine();if(first==null||!first.startsWith("GET /fixture.webm "))continue;
    int start=0,end=bytes.length-1;boolean range=false;
    for(int i=0;i<48;i++){String h=in.readLine();if(h==null||h.isEmpty())break;if(h.toLowerCase(java.util.Locale.ROOT).startsWith("range: bytes=")){
     String[] parts=h.substring(13).split("-",-1);if(parts.length!=2||parts[0].isEmpty())throw new IOException("range");start=Integer.parseInt(parts[0]);if(!parts[1].isEmpty())end=Math.min(end,Integer.parseInt(parts[1]));range=true;
    }}
    if(start<0||start>end||start>=bytes.length)continue;requests.incrementAndGet();
    OutputStream out=client.getOutputStream();String header="HTTP/1.1 "+(range?"206 Partial Content":"200 OK")+"\r\nContent-Type: video/webm\r\nAccept-Ranges: bytes\r\nContent-Length: "+(end-start+1)+"\r\n"+(range?"Content-Range: bytes "+start+"-"+end+"/"+bytes.length+"\r\n":"")+"Connection: close\r\n\r\n";
    out.write(header.getBytes(StandardCharsets.US_ASCII));out.write(bytes,start,end-start+1);out.flush();
   }catch(Exception e){if(closed)return;}}}
  public void close()throws IOException{closed=true;socket.close();}
 }
}
