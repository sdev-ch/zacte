/* SPDX-License-Identifier: Apache-2.0 */
package org.zapnoria.connect;
import android.content.Context;
import com.google.android.gms.cast.CastMediaControlIntent;
import com.google.android.gms.cast.framework.CastOptions;
import com.google.android.gms.cast.framework.OptionsProvider;
import com.google.android.gms.cast.framework.SessionProvider;
import java.util.Collections;
import java.util.List;

/** Google standard media receiver; no fabricated custom receiver application ID. */
public final class GoogleCastOptions implements OptionsProvider {
 @Override public CastOptions getCastOptions(Context context){
  return new CastOptions.Builder().setReceiverApplicationId(CastMediaControlIntent.DEFAULT_MEDIA_RECEIVER_APPLICATION_ID).build();
 }
 @Override public List<SessionProvider> getAdditionalSessionProviders(Context context){return Collections.emptyList();}
}
