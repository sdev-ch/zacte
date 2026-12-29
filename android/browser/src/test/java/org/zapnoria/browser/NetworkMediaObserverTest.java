package org.zapnoria.browser;
import java.util.*;
import org.junit.Test;
import static org.junit.Assert.*;
public class NetworkMediaObserverTest {
 @Test public void publicHintsAndAmbiguousTransport(){
  NetworkMediaObserver o=new NetworkMediaObserver();o.reset(true);
  for(String u:new String[]{"https://cdn.example/live.m3u8","https://cdn.example/movie.mp4","https://cdn.example/live.ts","https://cdn.example/segment-001.ts","https://cdn.example/init-1.mp4","https://cdn.example/part.m4s","https://cdn.example/movie.mp4?token=secret","https://user:pass@cdn.example/movie.mp4","http://cdn.example/movie.mp4"})o.observe(u,"GET",false,Collections.emptyMap(),100);
  assertEquals(Arrays.asList("https://cdn.example/live.m3u8","https://cdn.example/movie.mp4"),o.snapshot(101));
  assertEquals(2,o.tsRequests());assertEquals(1,o.sessionHints());
 }
 @Test public void noSessionHeadersOrMainFrameOrPost(){
  NetworkMediaObserver o=new NetworkMediaObserver();o.reset(true);
  String u="https://cdn.example/movie.mp4";
  o.observe(u,"GET",false,Collections.singletonMap("cOoKiE","private"),100);
  o.observe(u,"GET",false,Collections.singletonMap("Authorization","private"),100);
  o.observe(u,"GET",true,Collections.emptyMap(),100);
  o.observe(u,"POST",false,Collections.emptyMap(),100);
  assertTrue(o.snapshot(101).isEmpty());assertEquals(2,o.sessionHints());
 }
 @Test public void boundedDeduplicatedExpiringAndReset(){
  NetworkMediaObserver o=new NetworkMediaObserver();
  o.observe("https://cdn.example/0.mp4","GET",false,null,0);assertTrue(o.snapshot(0).isEmpty());
  o.reset(true);
  for(int i=0;i<100;i++)o.observe("https://cdn.example/"+i+".mp4","GET",false,null,100);
  assertEquals(32,o.snapshot(100).size());
  o.observe("https://cdn.example/99.mp4","GET",false,null,101);assertEquals(32,o.snapshot(101).size());
  assertTrue(o.snapshot(30102).isEmpty());
  o.observe("https://cdn.example/live.m3u8","GET",false,null,30103);
  o.reset(false);assertTrue(o.snapshot(30103).isEmpty());assertEquals(0,o.tsRequests());assertEquals(0,o.sessionHints());
 }

 @Test public void explicitTsHintsAndFailedRequests(){
  NetworkMediaObserver o=new NetworkMediaObserver();o.reset(true);
  Map<String,String> accept=Collections.singletonMap("Accept","video/mp2t");
  o.observe("https://cdn.example/live.ts","GET",false,accept,100);
  o.observe("https://cdn.example/segment001.ts","GET",false,accept,100);
  o.observe("https://cdn.example/other.ts","GET",false,Collections.emptyMap(),100);
  assertEquals(Collections.singletonList("https://cdn.example/live.ts"),o.snapshot(101));
  assertEquals(3,o.tsRequests());o.reject("https://cdn.example/live.ts",101);assertTrue(o.snapshot(101).isEmpty());
 }

 @Test public void explicitExtensionlessMediaAndAuditCounters(){
  NetworkMediaObserver o=new NetworkMediaObserver();o.reset(true);
  String u="https://cdn.example/resource";
  o.observe(u,"GET",false,Collections.singletonMap("Sec-Fetch-Dest","video"),100);
  o.observe("https://cdn.example/script","GET",false,Collections.singletonMap("Sec-Fetch-Dest","script"),100);
  o.observe(u+"?session=demo","GET",false,Collections.singletonMap("Sec-Fetch-Dest","video"),100);
  assertEquals(Collections.singletonList(u),o.snapshot(101));assertEquals(3,o.totalRequests());assertEquals(2,o.mediaRequests());assertEquals(2,o.extensionless());assertEquals(1,o.sessionHints());
  o.reject(u,101);assertEquals(1,o.errors());assertTrue(o.snapshot(102).isEmpty());
 }

 @Test public void corroborationIsBoundedAndAuthenticationInvalidatesEvidence(){
  NetworkMediaObserver o=new NetworkMediaObserver();o.reset(true);
  String opaque="https://cdn.example/resource";
  o.observe(opaque,"GET",false,Collections.emptyMap(),100);assertTrue(o.snapshot(101).isEmpty());assertTrue(o.evidence(101).contains(opaque));
  o.observe(opaque,"GET",false,Collections.singletonMap("Cookie","private"),102);assertFalse(o.evidence(103).contains(opaque));
  for(int i=0;i<150;i++)o.observe("https://cdn.example/resource/"+i,"GET",false,Collections.emptyMap(),104);
  assertEquals(128,o.evidence(105).size());assertTrue(o.evidence(30105).isEmpty());
 }

 @Test public void rejectedCandidateCannotResurfaceDuringSameEvidenceWindow(){
  NetworkMediaObserver o=new NetworkMediaObserver();o.reset(true);String url="https://cdn.example/live.m3u8";
  o.observe(url,"GET",false,Collections.emptyMap(),100);o.reject(url,101);
  o.observe(url,"GET",false,Collections.emptyMap(),102);
  assertTrue(o.rejected(url,103));assertTrue(o.snapshot(103).isEmpty());assertFalse(o.evidence(103).contains(url));
  o.reset(true);o.observe(url,"GET",false,Collections.emptyMap(),104);
  assertFalse(o.rejected(url,105));assertTrue(o.snapshot(105).contains(url));
 }
}
