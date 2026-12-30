/* SPDX-License-Identifier: Apache-2.0 */
package org.zapnoria.tv;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.view.View;
/** Exact launcher vector, no re-drawn logo or indefinite splash animation. */
final class StartupMark extends View {
 private final Drawable mark;
 StartupMark(Context context,int color,boolean motion){super(context);mark=context.getDrawable(R.drawable.icon);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
 @Override protected void onDraw(Canvas canvas){super.onDraw(canvas);if(mark==null)return;int size=Math.min(getWidth(),getHeight());int left=(getWidth()-size)/2,top=(getHeight()-size)/2;mark.setBounds(left,top,left+size,top+size);mark.draw(canvas);}
}
