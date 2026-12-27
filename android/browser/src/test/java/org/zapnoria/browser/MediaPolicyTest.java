package org.zapnoria.browser;
import org.junit.Test;import static org.junit.Assert.*;
public class MediaPolicyTest {
 @Test public void onlyHttps(){assertTrue(MediaPolicy.web("https://example.org/a.m3u8"));for(String u:new String[]{"file:///tmp/a","javascript:alert(1)","http://example.org/a","https://a:b@example.org/a","blob:https://example.org/a"})assertFalse(u,MediaPolicy.web(u));}
 @Test public void persistentLinks(){assertTrue(MediaPolicy.permanent("https://example.org/radio.mp3"));assertFalse(MediaPolicy.permanent("https://example.org/a?token=x"));assertTrue(MediaPolicy.media("https://example.org/a.m3u8?x=1"));assertFalse(MediaPolicy.media("https://example.org/watch"));}
 @Test public void navigationFragmentIsNotAMediaLink(){assertTrue(MediaPolicy.page("https://example.org/watch#episode"));assertFalse(MediaPolicy.web("https://example.org/watch#episode"));assertFalse(MediaPolicy.page("https://user:pass@example.org/watch"));}
 @Test public void durablePageReference(){assertEquals("https://www.youtube.com/watch?v=abcdefghijk",MediaPolicy.durablePage("https://m.youtube.com/watch?v=abcdefghijk&token=private"));assertEquals("https://example.org/watch/1",MediaPolicy.durablePage("https://example.org/watch/1"));assertNull(MediaPolicy.durablePage("https://example.org/watch?token=secret"));assertNull(MediaPolicy.durablePage("https://example.org/watch#private"));assertFalse(MediaPolicy.directCandidate("https://example.org/watch","browser-page"));assertTrue(MediaPolicy.directCandidate("https://example.org/film.mp4","player"));}
}
