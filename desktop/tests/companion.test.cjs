'use strict';
const test=require('node:test'),assert=require('node:assert/strict'),os=require('node:os'),net=require('node:net');
const {startCompanion,privateIp,validLink,sign,verify,seal,unseal}=require('../companion.cjs');
test('encrypted cast, challenge binding, URL policy',()=>{const key='1234567890abcdef1234567890abcdef',nonce='abcdef1234567890abcdef1234567890',url='https://example.com/a.m3u8?key=example';
 const frame=seal(key,nonce,'CAST_URL',url);assert.equal(unseal(key,nonce,'CAST_URL',frame),url);assert.throws(()=>unseal(key,nonce,'LIST_0',frame));assert.throws(()=>unseal(key,'0'.repeat(32),'CAST_URL',frame));assert.equal(verify(key,nonce,'CAST_URL',sign(key,nonce,'CAST_URL','cmd')),true);
 for(const value of ['file:///private','javascript:alert(1)','https://user:pass@example.com/a'])assert.equal(validLink(value),false);assert.equal(validLink(url),true);assert.equal(privateIp('8.8.8.8'),false);});
test('authenticated LAN command and browser cast',async t=>{const ip=Object.values(os.networkInterfaces()).flat().find(x=>x&&!x.internal&&privateIp(x.address))?.address;if(!ip){t.skip('No private IPv4');return;}
 const cmds=[],casts=[],s=await startCompanion(ip,c=>cmds.push(c),v=>casts.push(v),{legacyHttp:true});t.after(()=>s.close());const key=s.payload.split(':').at(-1);
 const call=cmd=>new Promise((resolve,reject)=>{const sock=net.connect(38741,ip),timeout=setTimeout(()=>{sock.destroy();reject(Error('timeout'));},4000);let phase=0,buffer='';sock.on('error',e=>{clearTimeout(timeout);reject(e);});sock.on('data',b=>{buffer+=b.toString('ascii');let n;while((n=buffer.indexOf('\n'))>=0){const line=buffer.slice(0,n);buffer=buffer.slice(n+1);if(!phase){phase=1;sock.write(cmd+' '+sign(key,line,cmd,'cmd')+'\n');}else{clearTimeout(timeout);sock.end();resolve(line);}}});});
 const origin='chrome-extension://'+'a'.repeat(32),addr='http://'+ip+':38742';const pre=await fetch(addr+'/pair',{method:'OPTIONS',headers:{Origin:origin,'Access-Control-Request-Method':'POST','Access-Control-Request-Private-Network':'true'}});assert.equal(pre.status,200);assert.equal(pre.headers.get('access-control-allow-origin'),origin);assert.equal(pre.headers.get('access-control-allow-private-network'),'true');assert.equal((await fetch(addr+'/challenge',{headers:{Origin:'https://untrusted.example'}})).status,403);const pn=await(await fetch(addr+'/challenge')).text(),pb=pn+' '+sign(key,pn,'PING','cmd');const pr=await fetch(addr+'/pair',{method:'POST',headers:{Origin:origin},body:pb});assert.equal(pr.status,200);assert.equal(pr.headers.get('access-control-allow-origin'),origin);assert.equal(await pr.text(),sign(key,pn,'PING','ack'));assert.equal((await fetch(addr+'/pair',{method:'POST',body:pb})).status,403);
 await call('NAV_TV');assert.deepEqual(cmds,['NAV_TV']);
 const base='http://'+ip+':38742',n=await(await fetch(base+'/challenge')).text(),cmd='CAST_URL',url='https://example.com/demo.m3u8',body=n+' '+sign(key,n,cmd,'cmd')+' '+seal(key,n,cmd,url);
 const response=await fetch(base+'/cast',{method:'POST',body});assert.equal(response.status,200);assert.equal(await response.text(),sign(key,n,cmd,'ack'));assert.deepEqual(casts,[url]);assert.equal((await fetch(base+'/cast',{method:'POST',body})).status,403);
});

test('short code maps private ranges and handshake requires explicit matching approval',async()=>{const {locator,createLink}=require('../pairing-link.cjs'),client=require('../../extension/link.js'),subtle=require('node:crypto').webcrypto.subtle;for(const ip of ['192.168.0.1','192.168.255.254','172.16.0.1','172.31.255.254','10.0.0.1','10.255.255.254'])assert.equal(client.decode(locator(ip)),ip);assert.throws(()=>client.decode('ZZZZZ'));const secret='0123456789abcdef0123456789abcdef',link=createLink(secret);const post=async(path,body)=>path.endsWith('/start')?link.start(body):path.endsWith('/reveal')?link.reveal(...body.split(' ')):link.status(body);await assert.rejects(client.start(post,subtle));link.open();const pending=await client.start(post,subtle);assert.equal(link.info().code,pending.code);assert.equal(await pending.poll(),null);assert.equal(link.approve(link.info().id,'not-match'),false);assert.equal(await pending.poll(),null);assert.equal(link.approve(link.info().id,pending.code),true);assert.equal(await pending.poll(),secret);link.close();assert.equal(await pending.poll(),secret);});

test('DNS-SD advertisement contains no pairing secrets and closes once',()=>{
 const {advertise}=require('../discovery.cjs');let options,closed=0,unpublished=0;
 const stop=advertise('192.168.1.20',ip=>({publish:x=>(options=x,{}),unpublishAll:cb=>{unpublished++;cb();},destroy:()=>closed++}));
 assert.equal(options.type,'zapnoria');assert.equal(options.port,38741);assert.deepEqual(options.txt,{version:'1',platform:'windows'});stop();stop();assert.equal(closed,1);assert.equal(unpublished,1);
});
test('tracked Cast receipt is authenticated, correlated and not implied by the ACK',async t=>{
 const ip=Object.values(os.networkInterfaces()).flat().find(x=>x&&!x.internal&&privateIp(x.address))?.address;if(!ip){t.skip('No private IPv4');return;}
 const seen=[],s=await startCompanion(ip,()=>{},(url,id)=>seen.push({url,id}));t.after(()=>s.close());const key=s.payload.split(':').at(-1),id='1'.repeat(32),other='2'.repeat(32),url='https://example.com/sample.mp4';
 const call=(cmd,payload)=>new Promise((resolve,reject)=>{const sock=net.connect(38741,ip);let nonce='',buf='';const timeout=setTimeout(()=>{sock.destroy();reject(Error('timeout'));},4000);sock.on('error',e=>{clearTimeout(timeout);reject(e);});sock.on('data',chunk=>{buf+=chunk.toString('ascii');let i;while((i=buf.indexOf('\n'))>=0){const line=buf.slice(0,i);buf=buf.slice(i+1);if(!nonce){nonce=line;sock.write(cmd+' '+sign(key,nonce,cmd,'cmd')+'\n'+(payload===undefined?'':seal(key,nonce,cmd,payload)+'\n'));}else{clearTimeout(timeout);sock.end();resolve({line,nonce});}}});});
 await call('PING');const status=async x=>{const cmd='CAST_STATUS_'+x,{line,nonce}=await call(cmd);return unseal(key,nonce,cmd,line);};
 assert.equal(await status(id),'unknown');await call('CAST_START_'+id,url);assert.deepEqual(seen,[{url,id}]);assert.equal(await status(id),'pending');s.castProgress(id,'loading');assert.equal(await status(id),'loading');s.castProgress(id,'frame');assert.equal(await status(id),'frame');assert.equal(await status(other),'unknown');
});

test('restored pairing survives receiver restart without a new QR',async t=>{
 const ip=Object.values(os.networkInterfaces()).flat().find(x=>x&&!x.internal&&privateIp(x.address))?.address;
 if(!ip){t.skip('No private IPv4');return;}
 const secret='1234567890abcdef1234567890abcdef',commands=[];
 const server=await startCompanion(ip,value=>commands.push(value),()=>{},{tcpOnly:true,restoredSecret:secret});
 t.after(()=>server.close());assert.equal(server.payload.split(':').at(-1),secret);
 await new Promise((resolve,reject)=>{const s=net.connect(38741,ip);let buf='',nonce=null;const timer=setTimeout(()=>{s.destroy();reject(Error('timeout'));},4000);s.on('error',e=>{clearTimeout(timer);reject(e)});s.on('data',b=>{buf+=b.toString('ascii');let i;while((i=buf.indexOf('\n'))>=0){const row=buf.slice(0,i);buf=buf.slice(i+1);if(!nonce){nonce=row;s.write('NAV_TV '+sign(secret,nonce,'NAV_TV','cmd')+'\n');}else{clearTimeout(timer);s.end();try{assert.equal(row,sign(secret,nonce,'NAV_TV','ack'));resolve();}catch(e){reject(e)};}}});});
 assert.deepEqual(commands,['NAV_TV']);
});

test('default suite transport has no legacy HTTP listener and still authenticates native clients',async t=>{
 const ip=Object.values(os.networkInterfaces()).flat().find(x=>x&&!x.internal&&privateIp(x.address))?.address;
 if(!ip){t.skip('No private IPv4');return;}
 const commands=[],server=await startCompanion(ip,c=>commands.push(c),()=>{});
 t.after(()=>server.close());const key=server.payload.split(':').at(-1);
 assert.equal(server.isPaired(),false);
 await assert.rejects(new Promise((resolve,reject)=>{const socket=net.connect(38742,ip);socket.setTimeout(1500);socket.on('connect',()=>{socket.destroy();resolve();});socket.on('error',reject);socket.on('timeout',()=>{socket.destroy();reject(Error('timeout'));});}));
 const call=cmd=>new Promise((resolve,reject)=>{const sock=net.connect(38741,ip);let buffer='',nonce='';sock.setTimeout(3000);sock.on('timeout',()=>sock.destroy(Error('timeout')));sock.on('error',reject);sock.on('data',b=>{buffer+=b.toString('ascii');let i;while((i=buffer.indexOf('\n'))>=0){const line=buffer.slice(0,i);buffer=buffer.slice(i+1);if(!nonce){nonce=line;sock.write(cmd+' '+sign(key,nonce,cmd,'cmd')+'\n');}else{sock.end();resolve(line);}}});});
 await call('PING');assert.equal(server.isPaired(),true);await call('NAV_TV');assert.deepEqual(commands,['NAV_TV']);
});
