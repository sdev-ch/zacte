/* SPDX-License-Identifier: Apache-2.0 */
package org.zapnoria.remote;
/** Semantic projection of design/tokens/colors.json, Form 2.0. */
public final class FormColors {
 public final int background,surface,raised,secondarySurface,text,secondaryText,separator,controlBorder,primaryAction,onPrimary,hover,pressed,focus,focusContrast,accent,accentText,onAccent,blockEvent;
 private FormColors(int background,int surface,int raised,int secondarySurface,int text,int secondaryText,int separator,int controlBorder,int primaryAction,int onPrimary,int hover,int pressed,int focus,int focusContrast,int accent,int accentText,int onAccent,int blockEvent){this.background=background;this.surface=surface;this.raised=raised;this.secondarySurface=secondarySurface;this.text=text;this.secondaryText=secondaryText;this.separator=separator;this.controlBorder=controlBorder;this.primaryAction=primaryAction;this.onPrimary=onPrimary;this.hover=hover;this.pressed=pressed;this.focus=focus;this.focusContrast=focusContrast;this.accent=accent;this.accentText=accentText;this.onAccent=onAccent;this.blockEvent=blockEvent;}
 public static final FormColors DARK=new FormColors(0xff000000,0xff1C1C1E,0xff2C2C2E,0xff3A3A3C,0xffFFFFFF,0xffAEAEB2,0xff3A3A3C,0xff8E8E93,0xffFFFFFF,0xff000000,0xff3A3A3C,0xff48484A,0xffFFFFFF,0xff000000,0xff30D158,0xff30D158,0xff000000,0xffFF453A);
 public static final FormColors INTERMEDIATE=new FormColors(0xffE5E5EA,0xffF5F5F7,0xffFFFFFF,0xffD1D1D6,0xff1D1D1F,0xff48484A,0xffC7C7CC,0xff636366,0xff000000,0xffFFFFFF,0xffD1D1D6,0xffC7C7CC,0xff000000,0xffFFFFFF,0xff34C759,0xff11632D,0xff000000,0xffB42318);
 public static final FormColors LIGHT=new FormColors(0xffFFFFFF,0xffF5F5F7,0xffFFFFFF,0xffF2F2F7,0xff1D1D1F,0xff636366,0xffD1D1D6,0xff636366,0xff000000,0xffFFFFFF,0xffE5E5EA,0xffD1D1D6,0xff000000,0xffFFFFFF,0xff34C759,0xff11632D,0xff000000,0xffB42318);
 public static FormColors of(String name){return "light".equals(name)?LIGHT:"mist".equals(name)?INTERMEDIATE:DARK;}
}
