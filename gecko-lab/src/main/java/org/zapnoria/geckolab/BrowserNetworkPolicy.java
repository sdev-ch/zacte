/* SPDX-License-Identifier: GPL-3.0-or-later */
package org.zapnoria.geckolab;
import java.net.URI;

/** A user-selected DNS policy for Gecko only; no system VPN or interception. */
final class BrowserNetworkPolicy {
 static final String SYSTEM="system",FILTERED="filtered",UNFILTERED="unfiltered",CUSTOM="custom";
 static final String ADGUARD="https://dns.adguard-dns.com/dns-query";
 static final String PRIVATE_DNS="https://unfiltered.adguard-dns.com/dns-query";
 final String kind,uri; final boolean fallback;
 private BrowserNetworkPolicy(String kind,String uri,boolean fallback){this.kind=kind;this.uri=uri;this.fallback=fallback;}
 static BrowserNetworkPolicy of(String kind,String custom,boolean fallback){
  if(FILTERED.equals(kind))return new BrowserNetworkPolicy(FILTERED,ADGUARD,fallback);
  if(UNFILTERED.equals(kind))return new BrowserNetworkPolicy(UNFILTERED,PRIVATE_DNS,fallback);
  if(CUSTOM.equals(kind)){String uri=validEndpoint(custom);if(uri==null)throw new IllegalArgumentException("HTTPS DNS endpoint required");return new BrowserNetworkPolicy(CUSTOM,uri,fallback);}
  return new BrowserNetworkPolicy(SYSTEM,"",false);
 }
 static String validEndpoint(String raw){
  if(raw==null||raw.length()>2048)return null;
  String value=raw.trim();
  try{URI u=new URI(value);if(!"https".equalsIgnoreCase(u.getScheme())||u.getHost()==null||u.getRawUserInfo()!=null||u.getRawFragment()!=null||u.getPort()>65535||u.getPort()==0)return null;
   for(int i=0;i<value.length();i++)if(Character.isWhitespace(value.charAt(i))||Character.isISOControl(value.charAt(i)))return null;
   return value;
  }catch(Exception e){return null;}
 }
}
