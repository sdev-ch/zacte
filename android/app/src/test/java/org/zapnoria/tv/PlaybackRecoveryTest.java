package org.zapnoria.tv;
import org.junit.Test;
import static org.junit.Assert.*;
import androidx.media3.common.PlaybackException;
public class PlaybackRecoveryTest {
 @Test public void resumePositionBounds(){assertEquals(0L,PlaybackRecovery.clampPosition(-100,120000));assertEquals(42000L,PlaybackRecovery.clampPosition(42000,120000));assertEquals(120000L,PlaybackRecovery.clampPosition(150000,120000));assertEquals(42000L,PlaybackRecovery.clampPosition(42000,-9223372036854775807L));}
 @Test public void boundedBackoff(){assertEquals(1000L,PlaybackRecovery.delayMs(1));assertEquals(2000L,PlaybackRecovery.delayMs(2));assertEquals(4000L,PlaybackRecovery.delayMs(3));assertEquals(30000L,PlaybackRecovery.delayMs(4));assertEquals(60000L,PlaybackRecovery.delayMs(5));assertEquals(60000L,PlaybackRecovery.delayMs(100));}
 @Test public void onlyTransientErrors(){assertTrue(PlaybackRecovery.retryable(PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED));assertTrue(PlaybackRecovery.retryable(PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT));assertTrue(PlaybackRecovery.retryable(PlaybackException.ERROR_CODE_BEHIND_LIVE_WINDOW));assertFalse(PlaybackRecovery.retryable(PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS));assertFalse(PlaybackRecovery.retryable(PlaybackException.ERROR_CODE_DECODER_INIT_FAILED));}
}
