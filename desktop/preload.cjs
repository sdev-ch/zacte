/* SPDX-License-Identifier: Apache-2.0 */
'use strict';
const { contextBridge, ipcRenderer } = require('electron');
contextBridge.exposeInMainWorld('ZapnoriaDesktop', Object.freeze({
    linkInfo:()=>ipcRenderer.invoke('zap:link-info'),
    linkApprove:(id,code)=>ipcRenderer.invoke('zap:link-approve',id,code),
    linkClose:()=>ipcRenderer.send('zap:link-close'),
    pairRemote:()=>ipcRenderer.invoke('zap:remote-pair'),
    pairState:()=>ipcRenderer.invoke('zap:pair-state'),
    remoteCatalog:(rows,current)=>ipcRenderer.send('zap:remote-catalog',rows,current),
    stopRemote:()=>ipcRenderer.send('zap:remote-stop'),
    onRemote:fn=>{if(typeof fn==='function')ipcRenderer.on('zap:remote-command',(_,value)=>fn(value));},
    castProgress:(id,state)=>ipcRenderer.send('zap:cast-progress',id,state),
    onCast:fn=>{if(typeof fn==='function')ipcRenderer.on('zap:cast-request',(_,url,id)=>fn(url,id));},
    fetchText: (url, auth = '') => ipcRenderer.invoke('zap:fetch-text', url, auth),
    setLanguage: lang => ipcRenderer.send('zap:language', lang),
    onCommand: callback => { if (typeof callback === 'function') ipcRenderer.on('zap:command', (_, command) => callback(command)); }
}));
