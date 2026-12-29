/* SPDX-License-Identifier: GPL-3.0-or-later */
package org.zapnoria.geckolab;
public final class BrowserNetworkPolicyTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  check(BrowserNetworkPolicy.of("system","",true).kind.equals("system"));
  check(!BrowserNetworkPolicy.of("system","",true).fallback);
  check(BrowserNetworkPolicy.of("filtered","",true).uri.equals(BrowserNetworkPolicy.ADGUARD));
  check(BrowserNetworkPolicy.of("unfiltered","",false).uri.equals(BrowserNetworkPolicy.PRIVATE_DNS));
  check(!BrowserNetworkPolicy.of("custom","https://dns.example/dns-query?profile=fixture",false).fallback);
  for(String u:new String[]{"","http://dns.example/dns-query","https://u:p@dns.example/dns-query","https://dns.example/#a","https://dns.example:65536/a","https://dns.example:0/a","file:///tmp","https://dns.example/a b"})check(BrowserNetworkPolicy.validEndpoint(u)==null);
  try{BrowserNetworkPolicy.of("custom","invalid",true);throw new AssertionError();}catch(IllegalArgumentException expected){}
  System.out.println("PASS: explicit DNS policies, custom HTTPS validation and fallback choice");
 }
}
