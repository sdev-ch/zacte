package org.zapnoria.tv;
import org.junit.Test;
import static org.junit.Assert.*;
public class SessionCheckpointTest {
 @Test public void lostTimelineDoesNotErasePosition(){SessionCheckpoint s=new SessionCheckpoint();s.reset();s.observe(125000,true,false,true);s.interrupt();s.observe(0,false,false,false);assertEquals(125000,s.resumeAt());assertTrue(s.shouldReconnect());}
 @Test public void pausePreventsAutomaticPlayback(){SessionCheckpoint s=new SessionCheckpoint();s.reset();s.interrupt();s.pause();assertFalse(s.shouldReconnect());s.interrupt();assertFalse(s.shouldReconnect());}
 @Test public void newMediaAndLiveDoNotReuseOldPosition(){SessionCheckpoint s=new SessionCheckpoint();s.reset();s.observe(42000,true,false,true);s.reset();s.observe(5000,true,true,true);assertEquals(-1,s.resumeAt());}
 @Test public void explicitBackwardSeekIsRetained(){SessionCheckpoint s=new SessionCheckpoint();s.reset();s.observe(42000,true,false,true);s.seek(10000,false);s.interrupt();assertEquals(10000,s.resumeAt());}
}
