package org.zapnoria.tv;
import org.junit.Test;
import static org.junit.Assert.*;
public class BufferContinuityTest {
 @Test public void shortOutageNeverRebuilds(){BufferContinuity g=new BufferContinuity();assertFalse(g.observe(0,true,false,false,true,1000,30000));assertFalse(g.observe(3000,true,true,false,true,4000,30000));g.reconnected(6000);assertFalse(g.observe(6000,true,false,true,false,4000,30000));assertFalse(g.observe(8000,true,false,false,true,5000,35000));}
 @Test public void advancingBufferResetsStallTimer(){BufferContinuity g=new BufferContinuity();assertFalse(g.observe(0,true,false,true,false,1000,1000));assertFalse(g.observe(24000,true,false,true,false,1000,5000));assertFalse(g.observe(48000,true,false,true,false,1000,5000));assertTrue(g.observe(49000,true,false,true,false,1000,5000));}
 @Test public void noRestartWhileOfflineOrPaused(){BufferContinuity g=new BufferContinuity();assertFalse(g.observe(0,true,false,true,false,1000,1000));assertFalse(g.observe(100000,true,true,true,false,1000,1000));assertFalse(g.observe(200000,false,false,true,false,1000,1000));}
 @Test public void stablePlaybackRearmsBudget(){BufferContinuity g=new BufferContinuity();g.observe(0,true,false,false,true,0,30000);g.observe(1000,true,false,false,true,1000,31000);assertFalse(g.stable(10000));g.observe(11000,true,false,false,true,11000,40000);assertTrue(g.stable(11000));}
}
