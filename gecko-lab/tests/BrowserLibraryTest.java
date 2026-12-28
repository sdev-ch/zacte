/* SPDX-License-Identifier: GPL-3.0-or-later */
package org.zapnoria.geckolab;
public final class BrowserLibraryTest {
 static void check(boolean ok){if(!ok)throw new AssertionError();}
 public static void main(String[]args){
  String a="https://example.test/a",b="https://example.test/b";
  BrowserLibrary l=new BrowserLibrary("","",false);
  check(!l.visit(a));check(l.history().isEmpty());
  check(l.addFavorite(a)&&l.addFavorite(b)&&l.addFavorite(a));check(l.favorites().size()==2&&l.favorites().get(0).equals(a));
  for(String bad:new String[]{"http://example.test/a","https://user:pass@example.test/a","https://example.test/a?q=private","https://example.test/a#private","blob:https://example.test/a","file:///a","https://example.test/a\nhttps://example.test/b"}){
   check(!l.addFavorite(bad));check(!BrowserLibrary.eligible(bad));
  }
  l.setHistoryEnabled(true);check(l.visit(a)&&l.visit(b)&&l.visit(a));check(l.history().size()==2&&l.history().get(0).equals(a));
  BrowserLibrary restored=new BrowserLibrary(l.encodeFavorites(),l.encodeHistory(),true);check(restored.favorites().equals(l.favorites())&&restored.history().equals(l.history()));
  for(int i=0;i<250;i++){String u="https://example.test/"+i;check(restored.addFavorite(u)&&restored.visit(u));}
  check(restored.favorites().size()==100&&restored.history().size()==200);
  restored.setHistoryEnabled(false);check(restored.history().isEmpty()&&!restored.visit(a));
  restored.clearFavorites();check(restored.favorites().isEmpty());
  BrowserLibrary invalid=new BrowserLibrary("https://example.test/a?q=private\n"+a,"https://example.test/b#private",true);
  check(invalid.favorites().size()==1&&invalid.history().isEmpty());
  System.out.println("PASS: local favorites/history, opt-in, private URL rejection, bounds, persistence and deletion");
 }
}
