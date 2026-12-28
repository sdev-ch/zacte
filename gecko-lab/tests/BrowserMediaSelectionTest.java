/* SPDX-License-Identifier: GPL-3.0-or-later */
package org.zapnoria.geckolab;
public final class BrowserMediaSelectionTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[]args){
  String a="https://example.test/video.webm",b="https://example.test/other";
  check(a.equals(BrowserMediaSelection.select(a,a,1000,0,1300)));
  check(BrowserMediaSelection.select(b,a,1000,0,1300)==null);
  check(BrowserMediaSelection.select(a,null,1000,0,1300)==null);
  check(BrowserMediaSelection.select(a,a,1000,0,6000)==null);
  check(BrowserMediaSelection.select(a,a,1000,0,999)==null);
  check(BrowserMediaSelection.select(a,a,0,0,1000)==null);
  for(String bad:new String[]{"http://example.test/a","https://example.test/a?secret=x","https://example.test/a#x","https://u:p@example.test/a","blob:https://example.test/a"})
   check(BrowserMediaSelection.select(bad,bad,1000,0,1300)==null);
  check(BrowserMediaSelection.REFERENCE_MEDIA.equals(BrowserMediaSelection.select(BrowserMediaSelection.REFERENCE_PAGE,null,0,1000,1300)));
  check(BrowserMediaSelection.select(b,null,0,1000,1300)==null);
  System.out.println("PASS: current visible media selection, freshness, page mismatch and private address rejection");
 }
}
