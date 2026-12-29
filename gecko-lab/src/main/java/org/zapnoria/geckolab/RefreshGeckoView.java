/* SPDX-License-Identifier: GPL-3.0-or-later */
package org.zapnoria.geckolab;
import android.content.Context;
import android.view.MotionEvent;
import android.view.ViewConfiguration;
import org.mozilla.geckoview.GeckoView;
import org.mozilla.geckoview.PanZoomController;
import java.util.function.BooleanSupplier;
/** Let Gecko process the complete touch sequence; only refresh after an eligible release. */
final class RefreshGeckoView extends GeckoView {
 private final PullRefreshGesture gesture=new PullRefreshGesture();
 private final BooleanSupplier enabled;private final Runnable reload;
 private final float threshold,slop;
 RefreshGeckoView(Context context,BooleanSupplier enabled,Runnable reload){
  super(context);this.enabled=enabled;this.reload=reload;threshold=96*getResources().getDisplayMetrics().density;slop=ViewConfiguration.get(context).getScaledTouchSlop();
 }
 void cancelRefresh(){gesture.cancel();}
 @Override public boolean onTouchEvent(MotionEvent e){
  int action=e.getActionMasked();
  if(action==MotionEvent.ACTION_DOWN){
   gesture.cancel();
   if(enabled.getAsBoolean()&&e.getPointerCount()==1){
    long token=gesture.begin(e.getX(),e.getY());
    // This API dispatches ACTION_DOWN itself; never dispatch that event twice.
    onTouchEventForDetailResult(e).accept(detail->{
     boolean eligible=detail!=null&&detail.handledResult()==PanZoomController.INPUT_RESULT_HANDLED
      &&(detail.scrollableDirections()&PanZoomController.SCROLLABLE_FLAG_TOP)==0
      &&(detail.overscrollDirections()&PanZoomController.OVERSCROLL_FLAG_VERTICAL)!=0;
     gesture.resolve(token,eligible&&enabled.getAsBoolean());
    },error->gesture.resolve(token,false));
    return true;
   }
  }else if(action==MotionEvent.ACTION_CANCEL||action==MotionEvent.ACTION_POINTER_DOWN||e.getPointerCount()!=1||!enabled.getAsBoolean())gesture.cancel();
  else if(action==MotionEvent.ACTION_MOVE)gesture.move(e.getX(),e.getY(),slop);
  else if(action==MotionEvent.ACTION_UP){
   boolean refresh=gesture.finish(e.getX(),e.getY(),threshold);
   boolean handled=super.onTouchEvent(e);
   if(refresh&&enabled.getAsBoolean())reload.run();
   return handled;
  }
  return super.onTouchEvent(e);
 }
}
