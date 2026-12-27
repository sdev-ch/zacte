package org.zapnoria.browser;
import org.junit.Test;
import static org.junit.Assert.*;
public class ShieldPolicyTest {
 @Test public void optInAndCategories(){ShieldPolicy p=new ShieldPolicy();p.page("https://video.example/watch");assertFalse(p.block("https://ads.doubleclick.net/a",false,"GET"));p.configure(true,true,false);assertTrue(p.block("https://ads.doubleclick.net/a",false,"GET"));assertFalse(p.block("https://google-analytics.com/a",false,"GET"));p.configure(true,false,true);assertFalse(p.block("https://ads.doubleclick.net/a",false,"GET"));assertTrue(p.block("https://google-analytics.com/a",false,"GET"));assertEquals(2,p.count());p.resetCount();assertEquals(0,p.count());}
 @Test public void preservesMediaAndNavigation(){ShieldPolicy p=new ShieldPolicy();p.configure(true,true,true);p.page("https://video.example/watch");for(String u:new String[]{"https://video.example/a.mp4","https://cdn.example/a.m3u8","https://doubleclick.net.evil.example/a","https://notdoubleclick.net/a","blob:https://video.example/a","file:///tmp/a"})assertFalse(u,p.block(u,false,"GET"));assertFalse(p.block("https://doubleclick.net/",true,"GET"));assertFalse(p.block("https://doubleclick.net/",false,"POST"));p.page("https://doubleclick.net/");assertFalse(p.block("https://ads.doubleclick.net/a",false,"GET"));}
 @Test public void sitePauseAndExactSuffix(){ShieldPolicy p=new ShieldPolicy();p.configure(true,true,true);p.page("https://video.example/watch");p.pausePage(true);assertFalse(p.block("https://doubleclick.net/a",false,"GET"));p.page("https://other.example/");assertTrue(p.block("https://ADS.DOUBLECLICK.NET./a",false,"GET"));p.page("https://video.example/another");assertTrue(p.paused());p.pausePage(false);assertTrue(p.block("https://doubleclick.net/a",false,"GET"));}

 @Test public void knownRedirectsBlockedWithoutBlockingOrdinaryNavigation(){
  ShieldPolicy p=new ShieldPolicy();p.page("https://video.example/watch");assertFalse(p.blockNavigation("https://doubleclick.net/"));p.configure(true,true,true);
  assertTrue(p.blockNavigation("https://ads.doubleclick.net/path"));assertFalse(p.blockNavigation("https://cdn.example/embedded"));assertFalse(p.blockNavigation("https://doubleclick.net.example/"));
  p.pausePage(true);assertFalse(p.blockNavigation("https://ads.doubleclick.net/path"));assertEquals(1,p.count());
 }
}
