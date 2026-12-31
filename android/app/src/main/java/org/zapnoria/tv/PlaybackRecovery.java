/* SPDX-License-Identifier: Apache-2.0 */
package org.zapnoria.tv;
import androidx.media3.common.PlaybackException;
final class PlaybackRecovery {
 private PlaybackRecovery(){}
 static boolean retryable(int error){return error==PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED||error==PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT||error==PlaybackException.ERROR_CODE_BEHIND_LIVE_WINDOW;}
 static long clampPosition(long position,long duration){return Math.max(0,duration>0?Math.min(position,duration):position);}
 static long delayMs(int attempt){if(attempt>=5)return 60000L;if(attempt==4)return 30000L;return 1000L << Math.max(0,Math.min(2,attempt-1));}
}
