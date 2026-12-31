/* SPDX-License-Identifier: Apache-2.0 */
'use strict';
// Public Web and Desktop ship no provider catalog. Only the Android Player
// bridge may supply a local, optional test reference catalog.
let androidTestSources={};try{const raw=window.ZapnoriaNative?.testSourceCatalog?.();if(raw)androidTestSources=JSON.parse(raw);}catch{}
window.ZSources=Object.freeze({ch:Array.isArray(androidTestSources.ch)?androidTestSources.ch:[],epg:Array.isArray(androidTestSources.epg)?androidTestSources.epg:[],url:code=>androidTestSources.guideBase?androidTestSources.guideBase+(code==='GB'?'uk':code.toLowerCase())+'.xml.gz':'',upstream:androidTestSources.upstream||'',guideDirectory:androidTestSources.guideDirectory||'',radio:androidTestSources.radio||'',publicHls:androidTestSources.publicHls||''});
