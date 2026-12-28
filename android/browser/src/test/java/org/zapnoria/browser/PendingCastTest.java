package org.zapnoria.browser;
import org.junit.Test;
import static org.junit.Assert.*;
public class PendingCastTest {
 @Test public void resumeOnce(){PendingCast p=new PendingCast();p.set("https://media.example/movie.mp4","https://site.example/",1,10);assertEquals("https://media.example/movie.mp4",p.take("https://site.example/",1,20));assertNull(p.take("https://site.example/",1,21));}
 @Test public void cancelAndExpire(){PendingCast p=new PendingCast();p.set("https://media.example/movie.mp4","https://site.example/",1,10);assertNull(p.take("https://site.example/",1,120011));p.set("https://media.example/movie.mp4","https://site.example/",1,10);assertNull(p.take("https://site.example/",2,20));p.set("https://media.example/movie.mp4","https://site.example/",1,10);p.clear();assertNull(p.take("https://site.example/",1,20));}
 @Test public void rejectInvalidAndDifferentPage(){PendingCast p=new PendingCast();p.set("http://media.example/movie.mp4","https://site.example/",1,10);assertNull(p.take("https://site.example/",1,20));p.set("https://media.example/movie.mp4","https://site.example/",1,10);assertNull(p.take("https://other.example/",1,20));}
}
