/* SPDX-License-Identifier: Apache-2.0 */
package org.zapnoria.browser;
/** Prevent unsolicited top-level navigation from a media page. No URL history. */
final class PlaybackNavigationGuard {
 private static final long MEDIA_TTL=10000,TOUCH_TTL=3000;
 private long mediaAt=-1,touchAt=-1;
 private int redirects,popups;private boolean pinned;
 void reset(){mediaAt=-1;touchAt=-1;redirects=0;popups=0;pinned=false;}
 boolean pinned(){return pinned;}
 void pin(boolean value){pinned=value;}
 void media(long now){mediaAt=now;}
 void touch(long now){touchAt=now;}
 private boolean recent(long at,long now,long ttl){return at>=0&&now>=at&&now-at<=ttl;}
 boolean block(String current,String destination,boolean gesture,boolean redirect,long now,boolean enabled){
  if(pinned&&MediaPolicy.page(current)&&MediaPolicy.page(destination)&&!current.split("#",2)[0].equals(destination.split("#",2)[0])){redirects=Math.min(10000,redirects+1);return true;}
  if(!enabled||!recent(mediaAt,now,MEDIA_TTL))return false;
  String from=ShieldPolicy.host(current),to=ShieldPolicy.host(destination);
  if(from.isEmpty()||to.isEmpty()||from.equals(to))return false;
  // Media page + unsolicited or immediate post-click cross-host navigation.
  // Explicit address-bar navigation is app-initiated and not filtered here.
  if(!gesture||redirect||recent(touchAt,now,TOUCH_TTL)){redirects=Math.min(10000,redirects+1);return true;}
  return false;
 }
 void popup(){popups=Math.min(10000,popups+1);}
 int redirects(){return redirects;}
 int popups(){return popups;}
}
