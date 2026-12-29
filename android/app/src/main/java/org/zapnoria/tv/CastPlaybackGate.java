/* SPDX-License-Identifier: GPL-3.0-or-later */
package org.zapnoria.tv;
final class CastPlaybackGate {
 private long time=-1,position,lastAdvance=-1,advanced;
 private boolean frame,confirmed;
 void reset(){time=-1;lastAdvance=-1;advanced=0;}
 void clear(){reset();frame=false;confirmed=false;}
 boolean frame(){if(frame||confirmed)return false;frame=true;return true;}
 boolean sample(long now,long pos,boolean playing,boolean video,boolean audio,float rate){
  if(confirmed)return true;
  if(!playing||(!video&&!audio)||pos<0||now<0||Float.isNaN(rate)||Float.isInfinite(rate)||rate<=0){reset();return false;}
  long elapsed=now-time,delta=pos-position;
  if(time<0||elapsed<=0||elapsed>1500||delta<0||delta>elapsed*Math.max(1f,Math.abs(rate))*2+150){reset();}
  else{
   if(lastAdvance>=0&&now-lastAdvance>750)advanced=0;
   if(delta>0)lastAdvance=now;
   if(lastAdvance>=0&&now-lastAdvance<=750)advanced+=delta;else advanced=0;
  }
  time=now;position=pos;
  if(advanced>=750&&(video?frame:audio))confirmed=true;
  return confirmed;
 }
}
