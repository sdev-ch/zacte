/* SPDX-License-Identifier: Apache-2.0 */
package org.zapnoria.browser;

/** Engine-neutral policy. Observations are not proof of independent playback.
 * No Android, WebView, network or renderer dependency.
 */
final class MediaDecision {
 enum Evidence {
  PAGE_ONLY(0), REQUEST_HINT(1), DECLARED(2), ACTIVE_FRAME(3), SELECTED_PLAYER(4);
  final int rank;
  Evidence(int rank){this.rank=rank;}
 }
 enum State { PAGE_ONLY, OBSERVED, CLASSIFIED, ACTIVE, SELECTED, RESTRICTED, REJECTED, EXPIRED }
 static Evidence evidence(String origin,boolean selected){
  if("browser-page".equals(origin))return Evidence.PAGE_ONLY;
  if("network-observed".equals(origin)||"observed".equals(origin))return Evidence.REQUEST_HINT;
  if("frame-observed".equals(origin))return Evidence.ACTIVE_FRAME;
  if("player".equals(origin)&&selected)return Evidence.SELECTED_PLAYER;
  return Evidence.DECLARED;
 }
 static State state(Evidence evidence,boolean restricted,boolean rejected,boolean fresh,boolean classified){
  if(restricted)return State.RESTRICTED;
  if(rejected)return State.REJECTED;
  if(!fresh)return State.EXPIRED;
  switch(evidence){
   case PAGE_ONLY:return State.PAGE_ONLY;
   case ACTIVE_FRAME:return State.ACTIVE;
   case SELECTED_PLAYER:return State.SELECTED;
   default:return classified?State.CLASSIFIED:State.OBSERVED;
  }
 }
 static boolean offer(State state){return state==State.OBSERVED||state==State.CLASSIFIED||state==State.ACTIVE||state==State.SELECTED;}
 static boolean quickAction(State state,String kind,boolean stable){
  return state==State.SELECTED&&stable&&("video".equals(kind)||"transport-stream".equals(kind));
 }
 static boolean requiresFreshEvidence(Evidence evidence){return evidence==Evidence.REQUEST_HINT||evidence==Evidence.ACTIVE_FRAME;}
}
