package org.zapnoria.tv;
import org.junit.Test;
import static org.junit.Assert.*;
public class CastPlaybackGateTest {
 @Test public void videoNeedsFrameAndProgress(){CastPlaybackGate g=new CastPlaybackGate();for(int i=0;i<5;i++)assertFalse(g.sample(i*250,i*250,true,true,true,1));assertTrue(g.frame());assertFalse(g.frame());assertTrue(g.sample(1250,1250,true,true,true,1));}
 @Test public void audioNeedsProgress(){CastPlaybackGate g=new CastPlaybackGate();for(int i=0;i<4;i++)assertFalse(g.sample(i*250,0,true,false,true,1));for(int i=4;i<6;i++)assertFalse(g.sample(i*250,(i-3)*250,true,false,true,1));assertTrue(g.sample(1500,750,true,false,true,1));}
 @Test public void pauseSeekAndStallReset(){CastPlaybackGate g=new CastPlaybackGate();g.frame();assertFalse(g.sample(0,0,true,true,true,1));assertFalse(g.sample(250,250,true,true,true,1));assertFalse(g.sample(500,500,false,true,true,1));assertFalse(g.sample(750,50000,true,true,true,1));assertFalse(g.sample(1000,50250,true,true,true,1));for(int i=5;i<=9;i++)assertFalse(g.sample(i*250,50250,true,true,true,1));assertFalse(g.sample(2500,50500,true,true,true,1));assertFalse(g.sample(2750,50750,true,true,true,1));assertTrue(g.sample(3000,51000,true,true,true,1));g.clear();assertFalse(g.sample(3250,0,true,true,true,1));}
 @Test public void noTracksNoProof(){CastPlaybackGate g=new CastPlaybackGate();g.frame();for(int i=0;i<10;i++)assertFalse(g.sample(i*250,i*250,true,false,false,1));}
 @Test public void isolatedJumpsNeverAccumulate(){CastPlaybackGate g=new CastPlaybackGate();g.frame();assertFalse(g.sample(0,0,true,true,true,1));long pos=0;for(int i=1;i<16;i++){if(i%4==0)pos+=250;assertFalse(g.sample(i*250,pos,true,true,true,1));}}
}
