package org.zapnoria.geckolab;
public final class PullRefreshGestureTest {
 static void check(boolean value){if(!value)throw new AssertionError();}
 public static void main(String[] args){
  PullRefreshGesture g=new PullRefreshGesture();long token=g.begin(0,0);g.resolve(token,true);g.move(1,100,8);check(g.finish(2,120,96));
  token=g.begin(0,0);g.resolve(token,false);check(!g.finish(0,120,96));
  token=g.begin(0,0);g.resolve(token,true);g.move(80,10,8);check(!g.finish(0,120,96));
  token=g.begin(0,0);g.resolve(token,true);g.move(0,-20,8);check(!g.finish(0,120,96));
  token=g.begin(0,0);g.resolve(token,true);check(!g.finish(0,30,96));
  token=g.begin(0,0);g.cancel();g.resolve(token,true);check(!g.finish(0,120,96));
  token=g.begin(0,0);long next=g.begin(0,0);g.resolve(token,true);check(!g.finish(0,120,96));g.resolve(next,true);check(!g.finish(0,120,96));
  g.begin(0,0);check(!g.finish(0,120,96));
  System.out.println("PASS: pull refresh direction, distance, cancellation, delayed/stale Gecko response and content veto");
 }
}
