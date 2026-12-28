/* SPDX-License-Identifier: Apache-2.0 */
// Test-only aggregate observations. No URLs, cookies or response bodies leave the extension.
const filter={urls:["http://127.0.0.1/*"]};
const send=message=>browser.runtime.sendNativeMessage("zapnoria_lab",message).catch(()=>{});
browser.webRequest.onHeadersReceived.addListener(d=>{
 const type=(d.responseHeaders||[]).find(h=>String(h.name).toLowerCase()==="content-type");
 const mime=String(type?.value||"").split(";")[0].trim().toLowerCase();
 const media=/^(video|audio)\//.test(mime)||["application/dash+xml","application/vnd.apple.mpegurl","application/x-mpegurl"].includes(mime);
 send({kind:"response",media:media&&d.statusCode>=200&&d.statusCode<300,range:d.statusCode===206,error:d.statusCode>=400});
},filter,["responseHeaders"]);
browser.webRequest.onBeforeRedirect.addListener(()=>send({kind:"redirect"}),filter);
browser.webRequest.onErrorOccurred.addListener(()=>send({kind:"failure"}),filter);
browser.runtime.onMessage.addListener((message,sender)=>{
 if(!sender.url||!sender.url.startsWith("http://127.0.0.1:")||message?.kind!=="playback")return;
 send({kind:"playback",decoded:message.decoded===true,progress:message.progress===true});
});
