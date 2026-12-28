/* SPDX-License-Identifier: Apache-2.0 */
'use strict';
const os=require('node:os'),net=require('node:net');
const PORT=38741;
function advertise(ip,create){
 if(!net.isIPv4(ip)||!(/^(10\.|192\.168\.|172\.(1[6-9]|2[0-9]|3[01])\.)/.test(ip)))return ()=>{};
 let instance,closed=false;
 const close=()=>{if(closed)return;closed=true;try{instance?.unpublishAll(()=>{try{instance.destroy();}catch{}});}catch{try{instance?.destroy();}catch{}}};
 try{
  instance=create?create(ip):new (require('bonjour-service').Bonjour)({interface:ip},()=>{});
  const label=os.hostname().replace(/[^a-zA-Z0-9-]/g,'-').slice(0,32)||'PC';
  const service=instance.publish({name:'Zapnoria Windows '+label,type:'zapnoria',protocol:'tcp',port:PORT,txt:{version:'1',platform:'windows'}});
  service.on?.('error',()=>close());
 }catch{close();}
 return close;
}
module.exports={advertise};
