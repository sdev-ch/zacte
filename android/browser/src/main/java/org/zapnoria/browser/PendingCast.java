package org.zapnoria.browser;
/** A single explicit user action retained only in memory while pairing. */
final class PendingCast {
 private static final long TTL=120000L;
 private String url,page;private int generation;private long started;
 void set(String value,String currentPage,int ticket,long now){clear();if(!MediaPolicy.web(value))return;url=value;page=currentPage;generation=ticket;started=now;}
 String take(String currentPage,int ticket,long now){String result=url!=null&&ticket==generation&&java.util.Objects.equals(page,currentPage)&&now>=started&&now-started<=TTL?url:null;clear();return result;}
 void clear(){url=null;page=null;started=0;generation=0;}
}
