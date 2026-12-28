package org.zapnoria.browser;
import org.junit.Test;
import static org.junit.Assert.*;
public class PendingCastTest {
 @Test public void resumeOnce(){PendingCast p=new PendingCast();p.set("https://media.example/movie.mp4","https://site.example/",1,10);assertEquals("https://media.example/movie.mp4",p.take("https://site.example/",1,20));assertNull(p.take("https://site.example/",1,21));}
 @Test public void cancelAndExpire(){PendingCast p=new PendingCast();p.set("https://media.example/movie.mp4","https://site.example/",1,10);assertNull(p.take("https://site.example/",1,120011));p.set("https://media.example/movie.mp4","https://site.example/",1,10);assertNull(p.take("https://site.example/",2,20));p.set("https://media.example/movie.mp4","https://site.example/",1,10);p.clear();assertNull(p.take("https://site.example/",1,20));}
 @Test public void rejectInvalidAndDifferentPage(){PendingCast p=new PendingCast();p.set("http://media.example/movie.mp4","https://site.example/",1,10);assertNull(p.take("https://site.example/",1,20));p.set("https://media.example/movie.mp4","https://site.example/",1,10);assertNull(p.take("https://other.example/",1,20));}

 @Test public void detectedProvenanceSurvivesPairingExactlyOnce(){
  PendingCast p=new PendingCast();String url="https://media.example/movie.mp4";
  p.set(url,"https://site.example/",1,10,true);
  PendingCast.Request r=p.takeRequest("https://site.example/",1,20);
  assertNotNull(r);assertTrue(r.detected);assertEquals(url,r.url);
  assertNull(p.takeRequest("https://site.example/",1,21));
  p.set(url,"https://site.example/",1,30);
  assertFalse(p.takeRequest("https://site.example/",1,31).detected);
 }
}
