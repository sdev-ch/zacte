/* SPDX-License-Identifier: Apache-2.0 */
package org.zapnoria.remote;
import android.app.Activity;
import android.app.AlertDialog;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.*;

/** Discovery does not pair or authorize a new device. A saved address may reconnect;
 * other devices require the existing authenticated QR flow. */
public final class ConnectPicker {
 public interface Selection {void select(ConnectDiscovery.Device device);}
 private ConnectPicker(){}
 public static AlertDialog show(Activity activity,ConnectDiscovery discovery,boolean fr,Selection selection,Runnable qr){return show(activity,discovery,fr,selection,qr,()->{});}
 public static AlertDialog show(Activity activity,ConnectDiscovery discovery,boolean fr,Selection selection,Runnable qr,Runnable cancel){
  final boolean[] chosen={false};
  LinearLayout layout=new LinearLayout(activity);layout.setOrientation(LinearLayout.VERTICAL);
  int padding=(int)(16*activity.getResources().getDisplayMetrics().density);layout.setPadding(padding,padding,padding,0);
  TextView status=new TextView(activity);status.setText(fr?"Recherche sur le réseau local…":"Searching the local network…");layout.addView(status);
  ListView list=new ListView(activity);ArrayAdapter<String> adapter=new ArrayAdapter<>(activity,android.R.layout.simple_list_item_1,new ArrayList<>());
  list.setAdapter(adapter);layout.addView(list,new LinearLayout.LayoutParams(-1,(int)(220*activity.getResources().getDisplayMetrics().density)));
  ArrayList<ConnectDiscovery.Device> devices=new ArrayList<>();
  AlertDialog dialog=new AlertDialog.Builder(activity).setTitle(fr?"Appareils Zapnoria":"Zapnoria devices").setView(layout).setNeutralButton(fr?"Scanner QR":"Scan QR",(d,i)->{chosen[0]=true;qr.run();}).setNegativeButton(android.R.string.cancel,null).create();
  list.setOnItemClickListener((parent,v,pos,id)->{if(pos>=0&&pos<devices.size()){ConnectDiscovery.Device device=devices.get(pos);chosen[0]=true;dialog.dismiss();selection.select(device);}});
  dialog.setOnDismissListener(d->{discovery.cancel();if(!chosen[0])cancel.run();});dialog.show();
  discovery.discover(found->{if(activity.isFinishing()||!dialog.isShowing())return;devices.clear();devices.addAll(found);adapter.clear();for(ConnectDiscovery.Device d:devices)adapter.add(d.name+" · "+d.address.getHostAddress());status.setText(devices.isEmpty()?(fr?"Aucun récepteur Zapnoria actif trouvé. Ouvrez le lecteur ou utilisez le QR.":"No active Zapnoria receiver found. Open the player or use QR."):(fr?"Choisissez un récepteur actif.":"Choose an active receiver."));});
  return dialog;
 }
}
