package org.zapnoria.geckolab;
public final class SearchRouterTest {
 static void check(boolean ok){if(!ok)throw new AssertionError();}
 public static void main(String[] args){
  for(int i=0;i<SearchRouter.NAMES.length;i++){String x=SearchRouter.resolve("Genève & médias",i);check(x.startsWith(SearchRouter.BASE[i])&&x.endsWith("Gen%C3%A8ve+%26+m%C3%A9dias"));}
  check(SearchRouter.resolve("example.org/path?q=a",0).equals("https://example.org/path?q=a"));
  check(SearchRouter.resolve("example.org:443",0).equals("https://example.org:443"));
  check(SearchRouter.resolve("https://example.org",0).equals("https://example.org"));
  for(String x:new String[]{"","javascript:alert(1)","file:///tmp/a","https://a:b@example.org/","http://example.org","https://","x\ny"})check(SearchRouter.resolve(x,0)==null);
  check(SearchRouter.resolve("test",99).startsWith(SearchRouter.BASE[1]));
  System.out.println("PASS: seven search engines, encoded query, HTTPS routing and invalid scheme rejection");
 }
}
