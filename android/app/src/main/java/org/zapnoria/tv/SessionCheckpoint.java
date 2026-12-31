/* SPDX-License-Identifier: Apache-2.0 */
package org.zapnoria.tv;
/** In-memory checkpoint scoped to one selected media item. No URL or credential persistence. */
final class SessionCheckpoint {
 private long position=-1;
 boolean wantsPlay, interrupted;
 void reset(){position=-1;wantsPlay=true;interrupted=false;}
 void observe(long ms,boolean seekable,boolean live,boolean ready){if(ready&&seekable&&!live&&ms>=0)position=ms;}
 void seek(long ms,boolean live){if(!live&&ms>=0)position=ms;}
 long resumeAt(){return position;}
 void pause(){wantsPlay=false;interrupted=false;}
 void play(){wantsPlay=true;}
 void interrupt(){if(wantsPlay)interrupted=true;}
 boolean shouldReconnect(){return wantsPlay&&interrupted;}
}
