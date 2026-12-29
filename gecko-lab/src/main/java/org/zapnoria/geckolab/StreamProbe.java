/* SPDX-License-Identifier: GPL-3.0-or-later */
package org.zapnoria.geckolab;
import org.zapnoria.remote.DirectStreamProbe;
import java.io.IOException;
import java.net.URI;
/** Thin adapter: the handset and Android TV share the same probe implementation. */
final class StreamProbe {
 static final int LIMIT=DirectStreamProbe.LIMIT;
 static final String HLS=DirectStreamProbe.HLS,DASH=DirectStreamProbe.DASH,SMOOTH=DirectStreamProbe.SMOOTH;
 static String mime(String raw){return DirectStreamProbe.mime(raw);}
 static boolean adaptive(String m){return DirectStreamProbe.adaptive(m);}
 static String prefix(byte[] data,int n){return DirectStreamProbe.prefix(data,n);}
 static boolean allowed(URI initial,URI next,boolean test){return DirectStreamProbe.allowed(initial,next,test);}
 static String detect(String url,boolean test)throws IOException{return DirectStreamProbe.detect(url,test);}
}
