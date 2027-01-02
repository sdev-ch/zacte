package org.zapnoria.remote;
import org.junit.Test;
import java.net.*;
import java.util.*;
import java.io.IOException;
import static org.junit.Assert.*;
public class SavedScreenRecoveryTest {
 @Test public void onlyAuthenticatedNewPrivateAddressWins()throws Exception{
  InetAddress old=InetAddress.getByName("192.168.1.2"),wrong=InetAddress.getByName("192.168.1.3"),right=InetAddress.getByName("192.168.1.4");
  List<InetAddress> calls=new ArrayList<>();
  assertEquals(right,SavedScreenRecovery.find(old,Arrays.asList(old,InetAddress.getByName("8.8.8.8"),wrong,wrong,right),()->true,ip->{calls.add(ip);if(!ip.equals(right))throw new IOException();}));
  assertEquals(Arrays.asList(wrong,right),calls);
  assertNull(SavedScreenRecovery.find(old,Arrays.asList(right),()->false,ip->fail("cancelled")));
 }
 @Test public void stopsAtEightFailedHints()throws Exception{
  List<InetAddress> hints=new ArrayList<>();for(int i=1;i<=12;i++)hints.add(InetAddress.getByName("192.168.2."+i));
  int[] count={0};assertNull(SavedScreenRecovery.find(null,hints,()->true,ip->{count[0]++;throw new IOException();}));assertEquals(8,count[0]);
 }
}
