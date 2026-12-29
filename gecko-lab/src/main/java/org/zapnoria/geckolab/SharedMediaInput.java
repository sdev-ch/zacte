/* SPDX-License-Identifier: GPL-3.0-or-later */
package org.zapnoria.geckolab;
final class SharedMediaInput {
 static String address(CharSequence text){
  if(text==null||text.length()>4096)return null;
  String s=text.toString().trim();
  if(s.isEmpty()||s.chars().anyMatch(c->Character.isWhitespace(c)||Character.isISOControl(c)))return null;
  // User-provided HTTPS links may contain signed or ordinary query parameters.
  // This is a local input contract, not an authorization to export a session.
  try{java.net.URI u=new java.net.URI(s);return "https".equalsIgnoreCase(u.getScheme())&&u.getHost()!=null&&u.getRawUserInfo()==null&&u.getRawFragment()==null&&u.getPort()<=65535?s:null;}catch(Exception e){return null;}
 }
}
