package org.zapnoria.browser;
import org.junit.Test;
import static org.junit.Assert.*;
public class AddressSuggestionsTest {
 @Test public void offlinePublisherSuggestions(){
  assertTrue(AddressSuggestions.suggest("arte").contains("https://www.arte.tv/fr/direct/"));
  assertTrue(AddressSuggestions.suggest("RTS").contains("https://www.rts.ch/play/tv"));
  assertTrue(AddressSuggestions.suggest("https://www.dis").contains("https://www.disneyplus.com/"));
  assertTrue(AddressSuggestions.suggest("https://example.org/x?private=1").isEmpty());
  assertTrue(AddressSuggestions.suggest("someone@example.org").isEmpty());
  assertTrue(AddressSuggestions.suggest("").isEmpty());
 }
 @Test public void addressOrExplicitSearch(){
  assertEquals("https://example.org/watch",AddressSuggestions.resolve("example.org/watch"));
  assertEquals("https://example.org:8443/live",AddressSuggestions.resolve("example.org:8443/live"));
  assertEquals("https://example.org/live?x=1",AddressSuggestions.resolve("https://example.org/live?x=1"));
  assertEquals("https://www.google.com/search?q=radio+suisse",AddressSuggestions.resolve("radio suisse"));
  for(String x:new String[]{"","http://example.org","javascript:alert(1)","file:///tmp/a","https://user:pass@example.org","https://","user@example.org","?private"})assertNull(x,AddressSuggestions.resolve(x));
 }
}
