/* SPDX-License-Identifier: Apache-2.0 */
package org.zapnoria.tv;
import android.content.Context;
import org.zapnoria.remote.BrandStartup;
/** Player adapter for the same native mark used by Browser and Remote. */
final class StartupMark extends BrandStartup {
 StartupMark(Context context,int color,boolean motion){super(context,motion);}
}
