/* SPDX-License-Identifier: GPL-3.0-or-later */
package org.zapnoria.geckolab;
import java.util.*;
public final class BrowserCastTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static final String URL="https://media.example.test/clip.mp4";
 static final class Fake implements BrowserCast.Transport{
  int sent,paired,reads;String id;String expected=URL;String[] states;
  Fake(String...states){this.states=states;}
  public void pair(){paired++;}
  public void send(String id,String url){check(expected.equals(url));check(id.equals(this.id));sent++;}
  public String status(String id){if(this.id==null)this.id=id;check(this.id.equals(id));return states[Math.min(reads++,states.length-1)];}
 }
 static String run(Fake f)throws Exception{return BrowserCast.run(f,URL,()->false,s->{},()->{});}
 public static void main(String[]args)throws Exception{
  Fake good=new Fake("unknown","pending","loading","frame","playing");
  check("playing".equals(run(good))&&good.sent==1&&good.paired==1);
  check("failed".equals(run(new Fake("unknown","failed"))));
  check("frame".equals(run(new Fake("unknown","frame"))));
  check("unconfirmed".equals(run(new Fake("unknown","loading"))));
  Fake cancelled=new Fake("unknown");check("cancelled".equals(BrowserCast.run(cancelled,URL,()->true,s->{},()->{}))&&cancelled.sent==0);
  Fake wrong=new Fake("playing");try{run(wrong);throw new AssertionError();}catch(IllegalStateException expected){check(wrong.sent==0);}
  for(String bad:new String[]{"http://example.test/a.mp4","https://u:p@example.test/a","blob:https://example.test/a","https://example.test/a#x"}){
   check(!BrowserCast.validSource(bad));Fake f=new Fake("unknown");try{BrowserCast.run(f,bad,()->false,s->{},()->{});throw new AssertionError();}catch(IllegalArgumentException expected){check(f.paired==0);}
  }
  String temporary="https://example.test/stream?token=fixture&expires=123";
  check(!BrowserCast.validSource(temporary));check(BrowserCast.validTransfer(temporary));
  Fake explicit=new Fake("unknown","playing");explicit.expected=temporary;
  check("playing".equals(BrowserCast.run(explicit,temporary,()->false,s->{},()->{}))&&explicit.sent==1);
  System.out.println("PASS: tracked handoff, temporary explicit URL, frame versus playback, rejection, timeout and cancellation");
 }
}
