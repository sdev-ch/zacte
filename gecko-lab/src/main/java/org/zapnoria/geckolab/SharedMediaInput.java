/* SPDX-License-Identifier: GPL-3.0-or-later */
package org.zapnoria.geckolab;
final class SharedMediaInput {
 static String address(CharSequence text){
  if(text==null||text.length()>4096)return null;
  String s=text.toString().trim();
  if(s.isEmpty()||s.chars().anyMatch(c->Character.isWhitespace(c)||Character.isISOControl(c)))return null;
  return BrowserCast.validSource(s)?s:null;
 }
}
