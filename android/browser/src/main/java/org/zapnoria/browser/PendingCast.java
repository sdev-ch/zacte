package org.zapnoria.browser;
/** A single explicit user action retained only in memory while pairing. */
final class PendingCast {
 private static final long TTL=120000L;
 static final class Request {
  final String url;final boolean detected;
  Request(String url,boolean detected){this.url=url;this.detected=detected;}
 }
 private Request request;private String page;private int generation;private long started;
 void set(String value,String currentPage,int ticket,long now){set(value,currentPage,ticket,now,false);}
 void set(String value,String currentPage,int ticket,long now,boolean detected){clear();if(!MediaPolicy.web(value))return;request=new Request(value,detected);page=currentPage;generation=ticket;started=now;}
 Request takeRequest(String currentPage,int ticket,long now){Request result=request!=null&&ticket==generation&&java.util.Objects.equals(page,currentPage)&&now>=started&&now-started<=TTL?request:null;clear();return result;}
 String take(String currentPage,int ticket,long now){Request result=takeRequest(currentPage,ticket,now);return result==null?null:result.url;}
 void clear(){request=null;page=null;started=0;generation=0;}
}
