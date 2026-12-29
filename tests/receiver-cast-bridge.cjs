/* SPDX-License-Identifier: GPL-3.0-or-later */
'use strict';
const assert=require('node:assert/strict'),os=require('node:os'),{spawn}=require('node:child_process'),readline=require('node:readline');
const {startCompanion,privateIp}=require('../desktop/companion.cjs');
const emit=(kind,extra={})=>console.log(JSON.stringify({kind,...extra}));
(async()=>{
 const target=process.argv[3];assert(["https://receiver.test/demo/aurora.webm","https://receiver.test/fixture/hls/list.m3u8","https://receiver.test/fixture/dash/list.mpd","https://receiver.test/fixture/video.mp4","https://receiver.test/fixture/radio.mp3","https://receiver.test/fixture/hls/live","https://receiver.test/fixture/dash/live","https://receiver.test/fixture/radio","https://receiver.test/fixture/video.mp4?token=fixture&expires=123"].includes(target));
 const ip=Object.values(os.networkInterfaces()).flat().find(x=>x&&!x.internal&&privateIp(x.address))?.address;
 assert(ip,'Private test interface required');let id=null,child=null;
 const server=await startCompanion(ip,()=>{},(url,receipt)=>{assert.equal(url,target);assert(!id);id=receipt;emit('cast',{url,id});},{tcpOnly:true});
 const lines=readline.createInterface({input:process.stdin});
 const timer=setTimeout(()=>{emit('failure',{reason:'timeout'});cleanup(1)},35000);
 function cleanup(code){clearTimeout(timer);child?.kill();lines.close();server.close();process.exitCode=code;process.stdin.destroy();}
 lines.on('line',line=>{
  try{
   const m=JSON.parse(line);
   if(m.kind==='start'&&!child){
    child=spawn('java',['-cp',process.argv[2],'org.zapnoria.geckolab.BrowserCastDecodeTest',target],{stdio:['pipe','pipe','pipe']});
    child.stdin.end(server.payload+'\n');let output='';child.stdout.on('data',v=>output+=v);child.stderr.on('data',v=>output+=v);
    child.on('error',()=>{emit('failure',{reason:'java launch'});cleanup(1)});
    child.on('close',code=>{emit('result',{code,output});cleanup(code===0?0:1)});
   }else if(m.kind==='receipt'&&id&&m.id===id&&['loading','frame','playing','failed','cancelled'].includes(m.state)){server.castProgress(id,m.state);emit('receipt',{state:m.state});}
   else throw Error('unexpected test message');
  }catch(e){emit('failure',{reason:e.message});cleanup(1)}
 });
 emit('ready');
})().catch(e=>{emit('failure',{reason:e.message});process.exitCode=1});
