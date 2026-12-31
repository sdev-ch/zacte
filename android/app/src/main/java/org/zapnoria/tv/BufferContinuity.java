/* SPDX-License-Identifier: Apache-2.0 */
package org.zapnoria.tv;
/** Monotonic, per-pane watchdog. Network availability is a hint, not playback proof. */
final class BufferContinuity {
 static final long STALL_MS=25000L, STABLE_MS=10000L;
 private long progressAt=-1, lastBuffered=-1,lastPosition=-1,healthySince=-1;
 private boolean stalled;
 void reset(){progressAt=lastBuffered=lastPosition=healthySince=-1;stalled=false;}
 void reconnected(long now){progressAt=now;lastBuffered=lastPosition=-1;healthySince=-1;}
 boolean observe(long now,boolean requested,boolean offline,boolean buffering,boolean playing,long position,long buffered){
  if(!requested||offline){reset();return false;}
  boolean advancing=lastPosition>=0&&position>lastPosition;
  if(playing&&advancing&&!buffering){if(healthySince<0)healthySince=now;}else healthySince=-1;
  if(!buffering){stalled=false;progressAt=now;lastPosition=position;lastBuffered=buffered;return false;}
  if(!stalled||progressAt<0||position!=lastPosition||buffered>lastBuffered){progressAt=now;stalled=true;}
  lastPosition=position;lastBuffered=buffered;
  return now-progressAt>=STALL_MS;
 }
 boolean stable(long now){return healthySince>=0&&now-healthySince>=STABLE_MS;}
}
