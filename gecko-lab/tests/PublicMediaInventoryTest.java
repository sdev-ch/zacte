/* SPDX-License-Identifier: GPL-3.0-or-later */
package org.zapnoria.geckolab;
import java.util.*;
public final class PublicMediaInventoryTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[]args){
  String p="https://publisher.test/watch",a="https://cdn.test/a.mp4",b="https://cdn.test/b.webm";
  PublicMediaInventory i=new PublicMediaInventory();
  i.observe(p,p,a,"video",1000);i.observe(p,p,b,"video",1200);
  check(i.sources(p,1300).equals(Arrays.asList(a,b)));
  check(i.sources("https://publisher.test/next",1300).isEmpty());
  i.observe(p,p,a,"video",3000);check(i.sources(p,6300).equals(List.of(a)));
  for(String bad:new String[]{"https://cdn.test/a.mp4?token=x","https://cdn.test/segment.m4s","https://publisher.test/a.mp4","http://cdn.test/a.mp4","https://u:p@cdn.test/a.mp4"})
   check(!PublicMediaInventory.eligible(p,p,bad,"video"));
  check(!PublicMediaInventory.eligible(p,p+"?token=x",a,"video"));
  check(!PublicMediaInventory.eligible(p,p,a,"fragment"));
  i.clear();check(i.sources(p,1300).isEmpty());
  for(int k=0;k<20;k++)i.observe(p,p,"https://cdn.test/"+k+".mp4","video",1000+k);
  check(i.sources(p,1300).size()==8);
  PublicMediaInventory probes=new PublicMediaInventory();
  String opaque="https://cdn.test/resource/735829",misleading="https://cdn.test/movie.jpg";
  check(!PublicMediaInventory.eligible(p,p,opaque,"video"));
  probes.observeProbe(p,p,opaque,"video",1000);probes.observeProbe(p,p,misleading,"video",1100);
  check(probes.sources(p,1200).equals(List.of(opaque,misleading)));
  for(String bad:new String[]{"https://cdn.test/source?token=x","https://publisher.test/media","http://cdn.test/media","https://u:p@cdn.test/media"})
   check(!PublicMediaInventory.probeEligible(p,p,bad,"video"));
  check(!PublicMediaInventory.probeEligible(p,p,opaque,"fragment"));
  check(!PublicMediaInventory.probeEligible(p,p,opaque,"none"));
  check(!PublicMediaInventory.probeEligible(p,p+"?token=x",opaque,"video"));
  check(probes.sources(p,6200).isEmpty());
  probes.observeProbe(p,p,opaque,"video",7000);probes.clear();check(probes.sources(p,7001).isEmpty());
  PublicMediaInventory detected=new PublicMediaInventory(60000);
  String temp="https://publisher.test/opaque?token=fixture";
  detected.observeDetected(p,temp,1000,false);
  check(detected.sources(p,7000).equals(List.of(temp)));
  check(detected.sources(p+"?next",7000).isEmpty());
  check(detected.sources(p,61000).isEmpty());
  detected.observeDetected(p,temp,62000,false);detected.clear();check(detected.sources(p,62001).isEmpty());
  System.out.println("PASS: extension-independent probe inventory, expiry and privacy isolation");
  System.out.println("PASS: bounded public media inventory, multiple choices, expiry, document identity and private address rejection");
 }
}
