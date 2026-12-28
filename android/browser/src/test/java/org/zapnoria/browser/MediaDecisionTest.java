package org.zapnoria.browser;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.zapnoria.browser.MediaDecision.*;
public class MediaDecisionTest {
 @Test public void distinguishHintsFromSelectedAndActive(){
  assertEquals(Evidence.REQUEST_HINT,evidence("observed",false));
  assertEquals(State.OBSERVED,state(Evidence.REQUEST_HINT,false,false,true,false));
  assertEquals(State.CLASSIFIED,state(Evidence.REQUEST_HINT,false,false,true,true));
  assertEquals(State.ACTIVE,state(Evidence.ACTIVE_FRAME,false,false,true,true));
  assertEquals(State.SELECTED,state(Evidence.SELECTED_PLAYER,false,false,true,true));
  assertFalse(quickAction(State.ACTIVE,"video",true));
  assertTrue(quickAction(State.SELECTED,"video",true));
  assertFalse(quickAction(State.SELECTED,"video",false));
  assertFalse(quickAction(State.SELECTED,"radio",true));
 }
 @Test public void restrictedRejectedAndExpiredAlwaysWin(){
  for(Evidence e:Evidence.values()){
   assertFalse(offer(state(e,true,false,true,true)));
   assertFalse(offer(state(e,false,true,true,true)));
   assertFalse(offer(state(e,false,false,false,true)));
  }
  assertFalse(offer(state(Evidence.PAGE_ONLY,false,false,true,true)));
 }
 @Test public void observedHintsNeverBecomeQuickAction(){
  assertTrue(requiresFreshEvidence(Evidence.REQUEST_HINT));
  assertTrue(requiresFreshEvidence(Evidence.ACTIVE_FRAME));
  assertFalse(requiresFreshEvidence(Evidence.DECLARED));
  assertTrue(Evidence.ACTIVE_FRAME.rank>Evidence.DECLARED.rank);
  assertTrue(Evidence.SELECTED_PLAYER.rank>Evidence.ACTIVE_FRAME.rank);
 }
}
