/* SPDX-License-Identifier: Apache-2.0 */
package org.zapnoria.browser;
import android.webkit.*;
import java.io.ByteArrayInputStream;
import java.util.Collections;

/** Never fetches or rewrites permitted resources; TLS, cookies and media remain WebView-managed. */
class ShieldWebClient extends WebViewClient {
 private final ShieldPolicy policy;
 ShieldWebClient(ShieldPolicy policy){this.policy=policy;}
 @Override public WebResourceResponse shouldInterceptRequest(WebView view,WebResourceRequest request){
  if(policy.block(request.getUrl().toString(),request.isForMainFrame(),request.getMethod()))
   return new WebResourceResponse("text/plain","UTF-8",204,"No Content",Collections.singletonMap("Cache-Control","no-store"),new ByteArrayInputStream(new byte[0]));
  return super.shouldInterceptRequest(view,request);
 }
}
