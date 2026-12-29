/* SPDX-License-Identifier: GPL-3.0-or-later */
import { FiltersEngine, Request } from '@ghostery/adblocker';

// Single local engine, with no per-request I/O, remote JavaScript or URL logging.
// A webRequest listener can use this adapter synchronously once initialized.
const supported=new Set(['sub_frame','script','image','stylesheet','font','object','xmlhttprequest','ping','media','websocket','other']);
function httpUrl(value){
 try{const u=new URL(value);return ['https:','http:','ws:','wss:'].includes(u.protocol)?u:null;}catch{return null;}
}
export function compile(text){return FiltersEngine.parse(text);}
export function restore(bytes){return FiltersEngine.deserialize(bytes);}
export function decide(engine,details,enabled=true){
 if(!enabled||!engine||!supported.has(details.type))return {cancel:false};
 const target=httpUrl(details.url),source=httpUrl(details.documentUrl||details.originUrl||details.initiator);
 // Do not infer request origin from the target: domain/third-party exceptions
 // would be wrong. Top-level navigation and requests without context pass.
 if(!target||!source||target.hostname==='127.0.0.1'||target.hostname==='localhost')return {cancel:false};
 const result=engine.match(Request.fromRawDetails({url:details.url,sourceUrl:source.href,type:details.type}));
 // Redirect/scriptlet resources are a separate compatibility gate. Don't
 // convert a rule requiring a replacement resource into an unconditional block.
 if(result.redirect||result.filter?.isRedirect?.()||result.filter?.isRedirectRule?.())return {cancel:false};
 return {cancel:result.match===true&&!result.exception};
}
