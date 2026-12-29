/* SPDX-License-Identifier: GPL-3.0-or-later */
package org.zapnoria.geckolab;
/** Only a downward single-finger gesture starting at an eligible scroll boundary. */
final class PullRefreshGesture {
 private long generation;private boolean active,allowed;private float x,y;
 long begin(float x,float y){this.x=x;this.y=y;active=true;allowed=false;return ++generation;}
 void resolve(long token,boolean eligible){if(active&&token==generation)allowed=eligible;}
 void cancel(){active=false;allowed=false;generation++;}
 void move(float x,float y,float slop){float dx=Math.abs(x-this.x),dy=y-this.y;if(dy< -slop||dx>Math.max(slop,dy*.65f))cancel();}
 boolean finish(float x,float y,float threshold){float dy=y-this.y;boolean refresh=active&&allowed&&dy>=threshold&&Math.abs(x-this.x)<=dy*.5f;cancel();return refresh;}
}
