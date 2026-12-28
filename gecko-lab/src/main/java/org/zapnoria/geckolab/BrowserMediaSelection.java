/* SPDX-License-Identifier: GPL-3.0-or-later */
package org.zapnoria.geckolab;
/** Select only the current visible direct document or the project's own reference.
 * A network MIME hint, embedded address or old tab proof cannot select a transfer.
 */
final class BrowserMediaSelection {
 static final String REFERENCE_PAGE="https://sdev-ch.github.io/zacte/test-media.html";
 static final String REFERENCE_MEDIA="https://sdev-ch.github.io/zacte/demo/aurora.webm";
 static boolean fresh(long at,long now){return at>0&&now>=at&&now-at<5000;}
 static String direct(String page,String visibleDocument,long at,long now){
  return page!=null&&page.equals(visibleDocument)&&fresh(at,now)&&BrowserCast.validSource(page)?page:null;
 }
 static String reference(String page,long at,long now){
  return REFERENCE_PAGE.equals(page)&&fresh(at,now)?REFERENCE_MEDIA:null;
 }
 static String select(String page,String visibleDocument,long directAt,long referenceAt,long now){
  String ref=reference(page,referenceAt,now);return ref!=null?ref:direct(page,visibleDocument,directAt,now);
 }
}
