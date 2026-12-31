/* SPDX-License-Identifier: Apache-2.0 */
'use strict';
// Isolated advisory policy, not production ABR. Caller must authenticate measurements,
// reset stableCount on tune/network change, call once per fresh observation window,
// enforce switch dwell and keep a single engine adaptation authority. No I/O.
function recommend(input) {
 const {variants,currentId,userMaxBps,bufferSeconds,nowMs,lastSwitchMs,samples,generation,stableCount}=input;
 const hold=(reason)=>({id:currentId,reason,estimateBps:null,stableCount:0});
 if(!Array.isArray(variants)||variants.length===0||variants.length>64||!Number.isFinite(nowMs)||!Number.isFinite(bufferSeconds)||bufferSeconds<0||!Number.isFinite(userMaxBps)||userMaxBps<=0)return hold("invalid");
 if(variants.some(v=>!v||typeof v.id!=="string"||!Number.isFinite(v.bps)||v.bps<=0)||new Set(variants.map(v=>v.id)).size!==variants.length)return hold("invalid");
 const ladder=[...variants].sort((a,b)=>a.bps-b.bps),cur=ladder.find(v=>v.id===currentId),allowed=ladder.filter(v=>v.bps<=userMaxBps);
 if(!cur)return hold("unknown_current");
 if(!allowed.length)return {...hold("no_variant_within_cap"),id:null};
 if(cur.bps>userMaxBps)return {...hold("user_cap"),id:allowed[allowed.length-1].id};
 if(ladder.length===1)return hold("fixed_source");
 if(!Array.isArray(samples)||samples.length>64||typeof generation!=="string"||!generation)return hold("missing_evidence");
 const good=samples.filter(s=>s&&s.generation===generation&&s.success===true&&s.cached===false&&Number.isSafeInteger(s.bytes)&&s.bytes>0&&s.bytes<=100000000&&Number.isFinite(s.durationMs)&&s.durationMs>=100&&s.durationMs<=30000&&Number.isFinite(s.endMs)&&s.endMs<=nowMs&&nowMs-s.endMs<=15000).sort((a,b)=>a.endMs-b.endMs).slice(-5);
 if(good.length<2)return hold("missing_evidence");
 // Aggregate transfer goodput weighted by active duration. Only nonoverlapping
 // samples from a single media-fetch measurement stream are accepted.
 if(good.some((s,i)=>i>0&&s.endMs-s.durationMs<good[i-1].endMs))return hold("overlapping_samples");
 const rate=8000*good.reduce((n,s)=>n+s.bytes,0)/good.reduce((n,s)=>n+s.durationMs,0);
 const budget=rate*0.75;
 const fit=allowed.filter(v=>v.bps<=budget),target=fit[fit.length-1]||allowed[0];
 const out=(id,reason,stableCount=0)=>({id,reason,estimateBps:Math.round(rate),stableCount});
 if(target.bps<cur.bps)return out(target.id,"downshift");
 if(bufferSeconds<3){const lower=allowed.filter(v=>v.bps<cur.bps);return out(lower[lower.length-1]?.id||cur.id,"low_buffer");}
 const next=allowed.find(v=>v.bps>cur.bps);
 const can=next&&next.bps<=budget&&bufferSeconds>=12;
 const streak=can?Math.min(3,Math.max(0,Number.isInteger(stableCount)?stableCount:0)+1):0;
 if(can&&streak>=3&&Number.isFinite(lastSwitchMs)&&nowMs-lastSwitchMs>=12000)return out(next.id,"cautious_upgrade");
 return out(cur.id,"hold",streak);
}
module.exports={recommend};
