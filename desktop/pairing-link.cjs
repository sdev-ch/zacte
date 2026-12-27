'use strict';
const c=require('node:crypto');
const alphabet='23456789ABCDEFGHJKLMNPQRSTUVWXYZ';
function locator(ip){const [a,b,d,e]=ip.split('.').map(Number);let n=a===192?d*256+e:a===172?65536+(b-16)*65536+d*256+e:1114112+b*65536+d*256+e;let out='';for(let i=0;i<5;i++){out=alphabet[n&31]+out;n>>>=5;}return out;}
const hash=s=>c.createHash('sha256').update(s).digest(),hex=b=>b.toString('hex');
function createLink(secret){let until=0,deadline=0,attempts=0,p=null;
 const active=()=>Date.now()<until,pending=()=>p&&Date.now()<deadline;
 function open(){until=Date.now()+90000;attempts=0;p=null;}
 function close(){until=0;if(!p?.encrypted)p=null;}
 function start(commit){if(!active()||attempts>=3||pending()||!/^[a-f0-9]{64}$/.test(commit))throw Error('unavailable');attempts++;const pair=c.generateKeyPairSync('ec',{namedCurve:'prime256v1'});p={id:hex(c.randomBytes(16)),commit,pair,serverPub:hex(pair.publicKey.export({type:'spki',format:'der'}))};deadline=Math.min(until,Date.now()+60000);return p.id+' '+p.serverPub;}
 function reveal(id,clientPub){if(!active()||!pending()||id!==p.id||p.code||!/^[a-f0-9]{160,240}$/.test(clientPub)||clientPub.length%2)throw Error('unavailable');const pub=Buffer.from(clientPub,'hex');if(!c.timingSafeEqual(Buffer.from(p.commit,'hex'),hash(pub))){p=null;throw Error('commitment');}const key=c.createPublicKey({key:pub,format:'der',type:'spki'});if(key.asymmetricKeyType!=='ec'||key.asymmetricKeyDetails.namedCurve!=='prime256v1')throw Error('curve');const shared=c.diffieHellman({privateKey:p.pair.privateKey,publicKey:key});const tr=p.id+':'+p.commit+':'+p.serverPub+':'+clientPub+':'+hex(shared);shared.fill(0);p.pair=null;p.aes=hash('ZAP-LINK-KEY-1:'+tr).subarray(0,16);p.code=String(hash('ZAP-LINK-SAS-1:'+tr).readUInt32BE(0)%1000000).padStart(6,'0');return 'WAIT';}
 function info(){return active()&&pending()&&p.code&&!p.encrypted?{id:p.id,code:p.code}:null;}
 function approve(id,code){const q=info();if(!q||q.id!==id||q.code!==code)return false;const iv=c.randomBytes(12),cipher=c.createCipheriv('aes-128-gcm',p.aes,iv);cipher.setAAD(Buffer.from('ZAP-LINK-1:'+id));p.encrypted=hex(Buffer.concat([iv,cipher.update(secret,'ascii'),cipher.final(),cipher.getAuthTag()]));p.aes.fill(0);p.aes=null;return true;}
 function status(id){return pending()&&p.id===id?p.encrypted||'WAIT':'EXPIRED';}
 return {open,close,start,reveal,info,approve,status};
}
module.exports={locator,createLink};
