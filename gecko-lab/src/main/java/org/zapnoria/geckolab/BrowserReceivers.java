/* SPDX-License-Identifier: GPL-3.0-or-later */
package org.zapnoria.geckolab;
import android.content.Context;
import android.content.SharedPreferences;
import org.zapnoria.remote.PairingCode;
import org.zapnoria.remote.PairingStore;
import java.util.*;

/** Local, encrypted, bounded screen credentials. No media history. */
final class BrowserReceivers {
 static final int LIMIT=8;
 static final class Screen{
  final int slot;final PairingCode code;final String name;
  Screen(int slot,PairingCode code,String name){this.slot=slot;this.code=code;this.name=name;}
 }
 private final Context context;private final SharedPreferences prefs;
 BrowserReceivers(Context c){context=c.getApplicationContext();prefs=context.getSharedPreferences("zacte-screens",Context.MODE_PRIVATE);}
 List<Screen> all(){
  List<Screen> out=new ArrayList<>();for(int i=0;i<LIMIT;i++){try{PairingCode p=PairingCode.parse(new PairingStore(context,i).load());out.add(new Screen(i,p,prefs.getString("name-"+i,"")));}catch(Exception ignored){}}
  final int last=prefs.getInt("last",-1);out.sort((a,b)->Integer.compare(a.slot==last?-1:a.slot,b.slot==last?-1:b.slot));return out;
 }
 boolean remember(PairingCode p){
  int slot=-1;boolean[] used=new boolean[LIMIT];for(Screen s:all()){used[s.slot]=true;if(s.code.secret.equals(p.secret))slot=s.slot;}
  if(slot<0)for(int i=0;i<LIMIT;i++)if(!used[i]){slot=i;break;}
  if(slot<0)return false;
  if(!new PairingStore(context,slot).save(PairingCode.encode(p.address.getHostAddress(),p.secret)))return false;
  prefs.edit().putInt("last",slot).apply();return true;
 }
 void forget(int slot){new PairingStore(context,slot).clear();SharedPreferences.Editor e=prefs.edit().remove("name-"+slot);if(prefs.getInt("last",-1)==slot)e.remove("last");e.apply();}
 void rename(int slot,String name){if(name!=null&&name.trim().length()<=40)prefs.edit().putString("name-"+slot,name.trim()).apply();}
}
