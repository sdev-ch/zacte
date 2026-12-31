/* SPDX-License-Identifier: Apache-2.0 */
package org.zapnoria.tv;
/** In-memory checkpoint scoped to one selected media item. No URL or credential persistence. */
final class SessionCheckpoint {
 private long position=-1,duration=-1;
 boolean wantsPlay, interrupted;
 void reset(){position=duration=-1;wantsPlay=true;interrupted=false;}
 void observe(long ms,boolean seekable,boolean live,boolean ready){observe(ms,-1,seekable,live,ready);}
 void observe(long ms,long total,boolean seekable,boolean live,boolean ready){if(ready&&live){position=duration=-1;return;}if(ready&&seekable&&!live&&ms>=0){position=ms;if(total>0)duration=total;}}
 long duration(){return duration;}
 void seek(long ms,boolean live){if(!live&&ms>=0)position=ms;}
 long resumeAt(){return position;}
 void pause(){wantsPlay=false;interrupted=false;}
 void play(){wantsPlay=true;}
 void interrupt(){if(wantsPlay)interrupted=true;}
 boolean shouldReconnect(){return wantsPlay&&interrupted;}
}
