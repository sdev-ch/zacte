/* SPDX-License-Identifier: GPL-3.0-or-later */
package org.zapnoria.remote;
import android.graphics.Canvas;
import android.graphics.Paint;
import androidx.core.graphics.PathParser;
/** Canonical Form paths from design/icons/zacte-icons.svg. Coordinates unchanged. */
public final class FormGlyph {
 private FormGlyph(){}
 public static boolean draw(Canvas c,Paint p,String id){switch(id){
 case "play": p.setStyle(Paint.Style.FILL);p.setStrokeWidth(1.7f);c.drawPath(PathParser.createPathFromPathData("M8 5.8Q7 5.2 7 6.5v11q0 1.3 1 .7l10-5.5q1.1-.7 0-1.4Z"),p);return true;
 case "pause": p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3.6f);c.drawPath(PathParser.createPathFromPathData("M8.5 6v12M15.5 6v12"),p);return true;
 case "settings": p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);c.drawPath(PathParser.createPathFromPathData("M4 6.5h7m4 0h5M4 12h3m4 0h9M4 17.5h11m4 0h1M13 8.5a2 2 0 1 0 0-4 2 2 0 0 0 0 4ZM9 14a2 2 0 1 0 0-4 2 2 0 0 0 0 4ZM17 19.5a2 2 0 1 0 0-4 2 2 0 0 0 0 4Z"),p);return true;
 case "search": p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);c.drawPath(PathParser.createPathFromPathData("M10.5 17.2a6.7 6.7 0 1 0 0-13.4 6.7 6.7 0 0 0 0 13.4ZM15.3 15.3l5 5"),p);return true;
 case "chevron-left": p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);c.drawPath(PathParser.createPathFromPathData("M14.5 5.5 8 12l6.5 6.5"),p);return true;
 case "chevron-right": p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);c.drawPath(PathParser.createPathFromPathData("M9.5 5.5 16 12l-6.5 6.5"),p);return true;
 case "chevron-up": p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);c.drawPath(PathParser.createPathFromPathData("M5.5 14.5 12 8l6.5 6.5"),p);return true;
 case "chevron-down": p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);c.drawPath(PathParser.createPathFromPathData("M5.5 9.5 12 16l6.5-6.5"),p);return true;
 case "multiview-2": p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);c.drawPath(PathParser.createPathFromPathData("M4.5 5.5H8a2 2 0 0 1 2 2v9a2 2 0 0 1-2 2H4.5a2 2 0 0 1-2-2v-9a2 2 0 0 1 2-2ZM16 5.5h3.5a2 2 0 0 1 2 2v9a2 2 0 0 1-2 2H16a2 2 0 0 1-2-2v-9a2 2 0 0 1 2-2Z"),p);return true;
 case "multiview-4": p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);c.drawPath(PathParser.createPathFromPathData("M4.5 4.5H8a2 2 0 0 1 2 2V8a2 2 0 0 1-2 2H4.5a2 2 0 0 1-2-2V6.5a2 2 0 0 1 2-2ZM16 4.5h3.5a2 2 0 0 1 2 2V8a2 2 0 0 1-2 2H16a2 2 0 0 1-2-2V6.5a2 2 0 0 1 2-2ZM4.5 14H8a2 2 0 0 1 2 2v1.5a2 2 0 0 1-2 2H4.5a2 2 0 0 1-2-2V16a2 2 0 0 1 2-2ZM16 14h3.5a2 2 0 0 1 2 2v1.5a2 2 0 0 1-2 2H16a2 2 0 0 1-2-2V16a2 2 0 0 1 2-2Z"),p);return true;
 case "live-tv": p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);c.drawPath(PathParser.createPathFromPathData("M5 5h14a2.5 2.5 0 0 1 2.5 2.5v8A2.5 2.5 0 0 1 19 18H5a2.5 2.5 0 0 1-2.5-2.5v-8A2.5 2.5 0 0 1 5 5ZM8 21h8M6.8 9h.01"),p);return true;
 case "tv-device": p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);c.drawPath(PathParser.createPathFromPathData("M5 4.5h14a2.5 2.5 0 0 1 2.5 2.5v9a2.5 2.5 0 0 1-2.5 2.5H5A2.5 2.5 0 0 1 2.5 16V7A2.5 2.5 0 0 1 5 4.5ZM8 21h8"),p);return true;
 case "phone-device": p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);c.drawPath(PathParser.createPathFromPathData("M9 2.5h6a3 3 0 0 1 3 3v13a3 3 0 0 1-3 3H9a3 3 0 0 1-3-3v-13a3 3 0 0 1 3-3ZM10 5h4M11 19h2"),p);return true;
 case "back": p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);c.drawPath(PathParser.createPathFromPathData("M10 5.5 3.5 12l6.5 6.5M3.5 12h17"),p);return true;
 case "forward": p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);c.drawPath(PathParser.createPathFromPathData("M14 5.5l6.5 6.5-6.5 6.5M20.5 12h-17"),p);return true;
 case "close": p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);c.drawPath(PathParser.createPathFromPathData("M6.5 6.5l11 11m0-11-11 11"),p);return true;
 case "shield": p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);c.drawPath(PathParser.createPathFromPathData("M12 3.2Q8.5 5.3 4.4 6v5.8q0 6 7.6 9 7.6-3 7.6-9V6Q15.5 5.3 12 3.2Z"),p);return true;
 case "favorite": p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);c.drawPath(PathParser.createPathFromPathData("M12 20c-1.5-.8-8.5-5-8.5-10.1a4.6 4.6 0 0 1 8.5-2.2 4.6 4.6 0 0 1 8.5 2.2C20.5 15 13.5 19.2 12 20Z"),p);return true;
 case "send-media": p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);c.drawPath(PathParser.createPathFromPathData("M4.5 5h15a2 2 0 0 1 2 2v10a2 2 0 0 1-2 2H9M8 8.5l5.5 3.5L8 15.5ZM2.5 18h4m-2-2 2 2-2 2"),p);return true;
 case "media-detect": p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);c.drawPath(PathParser.createPathFromPathData("M8 3.5H6A2.5 2.5 0 0 0 3.5 6v2M16 3.5h2A2.5 2.5 0 0 1 20.5 6v2M3.5 16v2A2.5 2.5 0 0 0 6 20.5h2m8 0h2a2.5 2.5 0 0 0 2.5-2.5v-2M9 7.5l7 4.5-7 4.5Z"),p);return true;
 case "menu": p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);c.drawPath(PathParser.createPathFromPathData("M4.5 6.5h15M4.5 12h15M4.5 17.5h15"),p);return true;
 case "channel-plus": p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);c.drawPath(PathParser.createPathFromPathData("M6 12h12M12 6v12"),p);return true;
 case "channel-minus": p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);c.drawPath(PathParser.createPathFromPathData("M6 12h12"),p);return true;
 case "zap-up": p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);c.drawPath(PathParser.createPathFromPathData("M5.5 14.5 12 8l6.5 6.5"),p);return true;
 case "zap-down": p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);c.drawPath(PathParser.createPathFromPathData("M5.5 9.5 12 16l6.5-6.5"),p);return true;
 case "radio": p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);c.drawPath(PathParser.createPathFromPathData("M5 8h14a2.5 2.5 0 0 1 2.5 2.5v7A2.5 2.5 0 0 1 19 20H5a2.5 2.5 0 0 1-2.5-2.5v-7A2.5 2.5 0 0 1 5 8ZM6 8l10-5M8 17a3 3 0 1 0 0-6 3 3 0 0 0 0 6ZM14.5 12h4M14.5 16h3"),p);return true;
 case "tv-guide": p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);c.drawPath(PathParser.createPathFromPathData("M5 4.5h14a2.5 2.5 0 0 1 2.5 2.5v10A2.5 2.5 0 0 1 19 19.5H5A2.5 2.5 0 0 1 2.5 17V7A2.5 2.5 0 0 1 5 4.5ZM3 9h18M8.5 9v10M12 12.5h6M12 16h4"),p);return true;
 case "open-player": p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);c.drawPath(PathParser.createPathFromPathData("M4.5 5.5h10a2 2 0 0 1 2 2v3M4.5 5.5a2 2 0 0 0-2 2v9a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2v-1M7 9l4.5 3L7 15ZM14 13h7m-2.5-2.5L21 13l-2.5 2.5"),p);return true;
 case "dpad-up": p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);c.drawPath(PathParser.createPathFromPathData("M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18ZM7.5 14l4.5-4.5 4.5 4.5"),p);return true;
 case "dpad-down": p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);c.drawPath(PathParser.createPathFromPathData("M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18ZM7.5 10l4.5 4.5 4.5-4.5"),p);return true;
 case "dpad-left": p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);c.drawPath(PathParser.createPathFromPathData("M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18ZM14 7.5 9.5 12l4.5 4.5"),p);return true;
 case "dpad-right": p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);c.drawPath(PathParser.createPathFromPathData("M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18ZM10 7.5l4.5 4.5-4.5 4.5"),p);return true;
 case "dpad-ok": p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);c.drawPath(PathParser.createPathFromPathData("M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18ZM8.6 12l2.3 2.3 4.6-4.7"),p);return true;
 case "remote": p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);c.drawPath(PathParser.createPathFromPathData("M8.7 2.7h6.6a3.2 3.2 0 0 1 3.2 3.2v12.2a3.2 3.2 0 0 1-3.2 3.2H8.7a3.2 3.2 0 0 1-3.2-3.2V5.9a3.2 3.2 0 0 1 3.2-3.2ZM12 12a3.4 3.4 0 1 0 0-6.8 3.4 3.4 0 0 0 0 6.8ZM9.2 15.1h.01M14.8 15.1h.01M10 18h4"),p);return true;
 case "volume": p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);c.drawPath(PathParser.createPathFromPathData("M3.5 9h4l5-4v14l-5-4h-4ZM16 8.5q4 3.5 0 7M18.5 5.5q6 6.5 0 13"),p);return true;
 case "volume-plus": p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);c.drawPath(PathParser.createPathFromPathData("M3.5 9h4l5-4v14l-5-4h-4ZM18 9v6m-3-3h6"),p);return true;
 case "volume-minus": p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);c.drawPath(PathParser.createPathFromPathData("M3.5 9h4l5-4v14l-5-4h-4ZM15 12h6"),p);return true;
 case "mute": p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);c.drawPath(PathParser.createPathFromPathData("M3.5 9h4l5-4v14l-5-4h-4ZM16 9.5l5 5m0-5-5 5"),p);return true;
 case "connect": p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);c.drawPath(PathParser.createPathFromPathData("M4.5 3.5h7.5a2 2 0 0 1 2 2v5a2 2 0 0 1-2 2H4.5a2 2 0 0 1-2-2v-5a2 2 0 0 1 2-2ZM17.8 9h2.4a2 2 0 0 1 2 2v8.5a2 2 0 0 1-2 2h-2.4a2 2 0 0 1-2-2V11a2 2 0 0 1 2-2ZM4 16h8m-2.4-2.1 2.4 2.1-2.4 2.1M12 20.5H4m2.4-2.1L4 20.5l2.4 2.1"),p);return true;
 case "connect-link": p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);c.drawPath(PathParser.createPathFromPathData("M9.5 14.5l5-5M8.5 9.5l3-3a4.2 4.2 0 0 1 6 6l-3 3M15.5 14.5l-3 3a4.2 4.2 0 0 1-6-6l3-3"),p);return true;
 case "shield-active":p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);c.drawPath(PathParser.createPathFromPathData("M12 3.2Q8.5 5.3 4.4 6v5.8q0 6 7.6 9 7.6-3 7.6-9V6Q15.5 5.3 12 3.2ZM8 12l2.7 2.7 5.1-5.1"),p);return true;
 case "globe": p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);c.drawPath(PathParser.createPathFromPathData("M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18ZM3 12h18M12 3q-8 9 0 18M12 3q8 9 0 18"),p);return true;
 case "refresh": p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);c.drawPath(PathParser.createPathFromPathData("M19.2 9A7.8 7.8 0 1 0 19 15.5M19.2 4.5V9h-4.5"),p);return true;
 case "history": p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);c.drawPath(PathParser.createPathFromPathData("M4.5 9a8.2 8.2 0 1 1 .5 7.6M4.5 4v5h5M12 7.5V12l3.7 2.2"),p);return true;
 case "info": p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);c.drawPath(PathParser.createPathFromPathData("M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18ZM12 10.5v6M12 7h.01"),p);return true;
 default:return false;}}
}
