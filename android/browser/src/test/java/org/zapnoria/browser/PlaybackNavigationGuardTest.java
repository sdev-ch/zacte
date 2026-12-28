package org.zapnoria.browser;
import org.junit.Test;
import static org.junit.Assert.*;
public class PlaybackNavigationGuardTest {
 @Test public void blocksUnknownRedirectAfterPlayButNotInitialNavigation(){
  PlaybackNavigationGuard g=new PlaybackNavigationGuard();String page="https://publisher.example/watch",ad="https://unknown.example/offer";
  assertFalse(g.block(page,ad,false,true,100,true));
  g.media(100);g.touch(120);
  assertTrue(g.block(page,ad,true,false,130,true));
  assertTrue(g.block(page,ad,false,true,140,true));
  assertFalse(g.block(page,"https://publisher.example/next",true,false,150,true));
  assertFalse(g.block(page,ad,true,false,3200,true));
  assertFalse(g.block(page,ad,false,true,160,false));
  assertFalse(g.block(page,ad,false,true,10200,true));
  assertEquals(2,g.redirects());g.popup();assertEquals(1,g.popups());g.reset();assertEquals(0,g.redirects());assertEquals(0,g.popups());
 }
}
