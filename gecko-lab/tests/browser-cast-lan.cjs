/* SPDX-License-Identifier: GPL-3.0-or-later */
'use strict';
const assert=require('node:assert/strict'),os=require('node:os'),{spawn}=require('node:child_process');
const {startCompanion,privateIp}=require('../../desktop/companion.cjs');
(async()=>{
 const ip=Object.values(os.networkInterfaces()).flat().find(x=>x&&!x.internal&&privateIp(x.address))?.address;
 assert(ip,'Private test interface required');
 let calls=0,server;const timers=[];const targets=['https://media.example.test/reference.mp4','https://media.example.test/stream?token=fixture&expires=123'];
 try{
  server=await startCompanion(ip,()=>{},(url,id)=>{
   assert.equal(url,targets[calls]);assert.match(id,/^[a-f0-9]{32}$/);calls++;
   server.castProgress(id,'loading');
   timers.push(setTimeout(()=>server.castProgress(id,'frame'),350),setTimeout(()=>server.castProgress(id,'playing'),700));
  },{tcpOnly:true});
  for(const target of targets){
  const client=spawn('java',['-cp',process.argv[2],'org.zapnoria.geckolab.BrowserCastLanTest',target],{stdio:['pipe','pipe','pipe']});
  client.stdin.end(server.payload+'\n');let output='';client.stdout.on('data',v=>output+=v);client.stderr.on('data',v=>output+=v);
  const result=await new Promise((resolve,reject)=>{const timeout=setTimeout(()=>{client.kill();reject(Error('LAN test timeout'))},15000);client.on('error',e=>{clearTimeout(timeout);reject(e)});client.on('close',code=>{clearTimeout(timeout);resolve(code)})});
  assert.equal(result,0,output);assert.equal(calls,targets.indexOf(target)+1);assert.match(output,/STATE sent/);assert.match(output,/STATE frame/);assert.match(output,/PASS: real Java client authenticated tracked receipt/);
  console.log(output.trim());
  }
  console.log('PASS: real TCP + HMAC + AES-GCM Java to desktop receiver for permanent and temporary URLs; controlled receipt transitions, not decoded media');
 }finally{timers.forEach(clearTimeout);server?.close()}
})().catch(e=>{console.error(e.message);process.exitCode=1});
