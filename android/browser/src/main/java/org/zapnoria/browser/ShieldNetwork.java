/* SPDX-License-Identifier: Apache-2.0 */
package org.zapnoria.browser;
import androidx.webkit.ProxyConfig;
import androidx.webkit.ProxyController;
import androidx.webkit.WebViewFeature;
import java.io.IOException;
import java.net.*;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.Executor;
import okhttp3.*;
import okhttp3.dnsoverhttps.DnsOverHttps;

/** WebView-only proxy override. Never changes Android DNS, VPN or raw Cast sockets. */
final class ShieldNetwork {
 interface Result {void done(boolean active);}
 private ShieldTunnel tunnel;private OkHttpClient client;
 private final Executor main;
 ShieldNetwork(Executor main){this.main=main;}
 static boolean supported(){return WebViewFeature.isFeatureSupported(WebViewFeature.PROXY_OVERRIDE);}
 long queries(){return tunnel==null?0:tunnel.queries();}
 long refused(){return tunnel==null?0:tunnel.refused();}
 void start(Result cb){
  if(tunnel!=null){cb.done(true);return;}
  if(!WebViewFeature.isFeatureSupported(WebViewFeature.PROXY_OVERRIDE)){cb.done(false);return;}
  try{
   client=new OkHttpClient.Builder().proxy(Proxy.NO_PROXY).followRedirects(false).followSslRedirects(false).connectTimeout(4,TimeUnit.SECONDS).readTimeout(5,TimeUnit.SECONDS).callTimeout(8,TimeUnit.SECONDS).build();
   // Bootstrap only the resolver's own hostname using Android DNS. Origin hostnames go through DoH.
   DnsOverHttps doh=new DnsOverHttps.Builder().client(client).url(HttpUrl.get("https://dns.adguard-dns.com/dns-query")).includeIPv6(true).build();
   tunnel=new ShieldTunnel(doh::lookup);
   ProxyConfig cfg=new ProxyConfig.Builder().addProxyRule("http://127.0.0.1:"+tunnel.port()).removeImplicitRules().build();
   ProxyController.getInstance().setProxyOverride(cfg,main,()->cb.done(true));
  }catch(IOException|RuntimeException e){dispose();cb.done(false);}
 }
 void stop(Runnable cb){
  if(tunnel==null||!WebViewFeature.isFeatureSupported(WebViewFeature.PROXY_OVERRIDE)){dispose();cb.run();return;}
  try{ProxyController.getInstance().clearProxyOverride(main,()->{dispose();cb.run();});}
  catch(RuntimeException e){dispose();cb.run();}
 }
 private void dispose(){if(tunnel!=null){tunnel.close();tunnel=null;}if(client!=null){client.dispatcher().cancelAll();client.connectionPool().evictAll();client.dispatcher().executorService().shutdown();client=null;}}
}
