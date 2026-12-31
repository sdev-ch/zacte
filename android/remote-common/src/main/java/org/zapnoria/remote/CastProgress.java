/* SPDX-License-Identifier: Apache-2.0 */
package org.zapnoria.remote;
import java.util.*;
/** Bounded, per-request receipts. Never retain media URLs or session credentials. */
public final class CastProgress {
 private static final int LIMIT=32;private static final long TTL=120000;
 private static final class Entry{String state;long time;Entry(String s,long t){state=s;time=t;}}
 private final LinkedHashMap<String,Entry> entries=new LinkedHashMap<>();
 public static boolean validId(String id){return id!=null&&id.matches("[a-f0-9]{32}");}
 public static boolean validState(String state){return state!=null&&state.matches("unknown|pending|loading|frame|playing|failed|cancelled");}
 private void prune(long now){Iterator<Entry> it=entries.values().iterator();while(it.hasNext()){long t=it.next().time;if(now<t||now-t>TTL)it.remove();}}
 public synchronized boolean start(String id,long now){if(!validId(id))return false;prune(now);if(entries.containsKey(id))return false;entries.put(id,new Entry("pending",now));while(entries.size()>LIMIT)entries.remove(entries.keySet().iterator().next());return true;}
 public synchronized void update(String id,String state,long now){prune(now);Entry e=entries.get(id);if(e==null||!validState(state)||"unknown".equals(state)||"pending".equals(state)||"failed".equals(e.state)||"cancelled".equals(e.state))return;e.state=state;e.time=now;}
 /** Extend only an accepted active session; never create, revive or change a receipt. */
 public synchronized void retainActive(String id,long now){prune(now);Entry e=entries.get(id);if(e!=null&&("loading".equals(e.state)||"frame".equals(e.state)||"playing".equals(e.state)))e.time=now;}
 public synchronized String status(String id,long now){prune(now);Entry e=entries.get(id);return e==null?"unknown":e.state;}
}
