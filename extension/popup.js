'use strict';
const $=id=>document.getElementById(id),status=s=>{$('status').textContent=s;},enc=new TextEncoder();
const hex=b=>Array.from(new Uint8Array(b),v=>v.toString(16).padStart(2,'0')).join('');
const bytes=s=>Uint8Array.from(s.match(/../g)||[],x=>parseInt(x,16));
function parsePair(raw){const m=/^ZAPNORIA:PAIR:1:([0-9.]+):38741:([a-f0-9]{32})$/i.exec(raw.trim());if(!m)throw Error('Invalid pairing code');const p=m[1].split('.').map(Number);if(p.length!==4||p.some(x=>!Number.isInteger(x)||x<0||x>255)||m[1]!==p.join('.')||!(p[0]===10||p[0]===192&&p[1]===168||p[0]===172&&p[1]>=16&&p[1]<=31))throw Error('Private network required');return {ip:m[1],secret:m[2]};}
function validMedia(raw){try{const u=new URL(raw);return raw.length<=4096&&['http:','https:'].includes(u.protocol)&&!u.username&&!u.password&&!u.hash;}catch{return false;}}
async function mac(key,text){const k=await crypto.subtle.importKey('raw',bytes(key),{name:'HMAC',hash:'SHA-256'},false,['sign']);return new Uint8Array(await crypto.subtle.sign('HMAC',k,enc.encode(text)));}
async function seal(secret,nonce,url){const raw=(await mac(secret,'ZAP-REMOTE-CATALOG-1')).slice(0,16),key=await crypto.subtle.importKey('raw',raw,'AES-GCM',false,['encrypt']),iv=crypto.getRandomValues(new Uint8Array(12));const encrypted=await crypto.subtle.encrypt({name:'AES-GCM',iv,additionalData:enc.encode(nonce+':CAST_URL')},key,enc.encode(url));return hex(iv)+hex(encrypted);}
function discover(){const result=new Set(),valid=(raw,force=false)=>{try{const u=new URL(raw,location.href);if(['http:','https:'].includes(u.protocol)&&!u.username&&!u.password&&!u.hash&&u.href.length<=4096&&(force||/\.(?:m3u8|mpd|mp4|webm|m4v|mp3|aac|ogg)(?:$|[?])/i.test(u.href)))result.add(u.href);}catch{}};
 for(const v of document.querySelectorAll('video,audio')){if(v.mediaKeys)continue;if(v.currentSrc)valid(v.currentSrc,true);if(v.getAttribute('src'))valid(v.getAttribute('src'),true);for(const s of v.querySelectorAll('source[src]'))valid(s.src,true);}
 for(const a of document.querySelectorAll('a[href]'))valid(a.href);
 if(![...document.querySelectorAll('video,audio')].some(v=>v.mediaKeys))for(const r of performance.getEntriesByType('resource'))valid(r.name);
 return [...result].slice(0,80);}
$('scan').onclick=async()=>{try{const [tab]=await chrome.tabs.query({active:true,currentWindow:true});const [{result}]=await chrome.scripting.executeScript({target:{tabId:tab.id},func:discover});$('media').replaceChildren();for(const url of result||[]){if(!validMedia(url))continue;const u=new URL(url),o=document.createElement('option');o.value=url;o.textContent=u.hostname+' · '+u.pathname.split('/').pop().slice(0,90);$('media').append(o);}if($('media').options.length)$('media').selectedIndex=0;status($('media').options.length+' media link(s). Select one to send.');}catch{status('This tab is not accessible. Open the media page first.');}};
async function permit(pair){const origins=['http://'+pair.ip+'/*'];if(!await chrome.permissions.request({origins}))throw Error('Local network permission denied');}
async function request(pair,cmd,url){
 const base='http://'+pair.ip+':38742',opts={credentials:'omit',cache:'no-store',redirect:'error',signal:AbortSignal.timeout(5000)};
 const c=await fetch(base+'/challenge',opts);if(!c.ok)throw Error('Receiver unavailable. Open its pairing screen.');
 const n=await c.text();if(!/^[a-f0-9]{32}$/.test(n))throw Error('Invalid challenge');
 const tag=hex(await mac(pair.secret,'ZAP-REMOTE-1:cmd:'+n+':'+cmd)),body=n+' '+tag+(cmd==='CAST_URL'?' '+await seal(pair.secret,n,url):'');
 const response=await fetch(base+(cmd==='PING'?'/pair':'/cast'),{...opts,signal:AbortSignal.timeout(5000),method:'POST',headers:{'Content-Type':'text/plain'},body});
 if(!response.ok||await response.text()!==hex(await mac(pair.secret,'ZAP-REMOTE-1:ack:'+n+':'+cmd)))throw Error('Receiver rejected the code or request.');
}
const setup=new URLSearchParams(location.search).has('setup');
if(setup){document.body.classList.add('setup');$('qrTools').hidden=false;$('setup').hidden=true;}
$('setup').onclick=()=>chrome.tabs.create({url:chrome.runtime.getURL('popup.html?setup=1')});
let savedRaw='',stream=null,scanTimer=null,connecting=false;
function screen(connected,label){$('pairPanel').hidden=connected;$('mediaPanel').hidden=!connected||setup;$('connection').textContent=connected?'Connected · '+label:'Connect a screen to begin.';}
function stopCamera(){if(scanTimer)clearTimeout(scanTimer);scanTimer=null;if(stream)stream.getTracks().forEach(t=>t.stop());stream=null;$('cameraPreview').hidden=true;$('cameraPreview').srcObject=null;}
function acceptQr(raw){try{parsePair(raw);$('pair').value=raw;document.querySelector('#pairPanel details').open=true;stopCamera();status('QR read. Press Connect to authorize this screen.');}catch{status('Not a Zapnoria QR code.');}}
function decode(source){const w=source.videoWidth||source.width,h=source.videoHeight||source.height;if(!w||!h)return null;const scale=Math.min(1,1280/Math.max(w,h)),c=document.createElement('canvas');c.width=Math.max(1,Math.round(w*scale));c.height=Math.max(1,Math.round(h*scale));const ctx=c.getContext('2d',{willReadFrequently:true});ctx.drawImage(source,0,0,c.width,c.height);const data=ctx.getImageData(0,0,c.width,c.height);return jsQR(data.data,c.width,c.height,{inversionAttempts:'attemptBoth'})?.data;}
$('camera').onclick=async()=>{if(stream){stopCamera();return;}try{stream=await navigator.mediaDevices.getUserMedia({video:{facingMode:'environment'},audio:false});const v=$('cameraPreview');v.srcObject=stream;v.hidden=false;await v.play();const tick=()=>{if(!stream)return;try{const raw=decode(v);if(raw){acceptQr(raw);return;}}catch{}scanTimer=setTimeout(tick,300);};tick();}catch{stopCamera();status('Camera unavailable. Open a QR image or paste the code.');}};
$('qrImage').onchange=async()=>{const f=$('qrImage').files[0];if(!f)return;if(f.size>12000000){status('Image too large');return;}let image;try{image=await createImageBitmap(f);const raw=decode(image);if(raw)acceptQr(raw);else status('No QR detected. Try a clearer image.');}catch{status('Cannot read image');}finally{image?.close();$('qrImage').value='';}};
async function save(raw){await chrome.storage.session.set({pairing:raw});if($('remember').checked)await chrome.storage.local.set({pairing:raw});else await chrome.storage.local.remove('pairing');savedRaw=raw;}
async function connect(raw,grant){if(connecting)return;connecting=true;try{const pair=parsePair(raw);if(grant)await permit(pair);else if(!await chrome.permissions.contains({origins:['http://'+pair.ip+'/*']}))throw Error('Screen permission expired. Connect again.');await request(pair,'PING');await save(raw);screen(true,pair.ip);status(setup?'Connected. Close this tab and open Cast on a media page.':'Ready. Find a video or enter a direct link.');}catch(e){screen(false,'');status(e.message||'Connection failed');}finally{connecting=false;}}
$('connect').onclick=()=>connect($('pair').value.trim(),true);
$('verify').onclick=()=>connect(savedRaw,true);
$('forget').onclick=async()=>{await chrome.storage.session.remove('pairing');await chrome.storage.local.remove('pairing');savedRaw='';$('pair').value='';screen(false,'');status('Screen forgotten. Revoke its pairing on TV to disable access.');};
$('send').onclick=async()=>{try{const pair=parsePair(savedRaw),url=$('manual').value.trim()||$('media').value;if(!validMedia(url))throw Error('Choose a valid media URL');$('send').disabled=true;await request(pair,'CAST_URL',url);status('Link sent. Confirm on your Zapnoria screen.');}catch(e){status((e.message||'Connection failed')+' · Try Reconnect.');}finally{$('send').disabled=false;}};
(async()=>{const local=await chrome.storage.local.get('pairing'),session=await chrome.storage.session.get('pairing');$('remember').checked=!!local.pairing;const raw=session.pairing||local.pairing;if(raw){$('pair').value=raw;savedRaw=raw;await connect(raw,false);if(!setup&&!$('mediaPanel').hidden)$('scan').click();}})();
window.addEventListener('pagehide',stopCamera);
(async()=>{$('privacy').checked=(await chrome.declarativeNetRequest.getEnabledRulesets()).includes('privacy');})();
$('privacy').onchange=async()=>{try{await chrome.declarativeNetRequest.updateEnabledRulesets($('privacy').checked?{enableRulesetIds:['privacy']}:{disableRulesetIds:['privacy']});status($('privacy').checked?'Optional filtering enabled.':'Filtering disabled.');}catch{$('privacy').checked=false;status('Filtering unavailable.');}};
