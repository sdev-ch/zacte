/* SPDX-License-Identifier: Apache-2.0 */
'use strict';
// Prefer an existing LAN interface over a changing enumeration order. No address
// or credential is sent outside the process. A new binding requires a saved key.
function chooseLocalAddress(interfaces,current,privateIp){
 const candidates=interfaces.filter(x=>x&&!x.internal&&privateIp(x.address)).map(x=>x.address);
 return candidates.includes(current)?current:candidates[0];
}
function receiverAction({target,secret,currentAddress,live,paired}){
 if(!secret)return 'keep'; // a fresh, unsaved QR is never implicitly regenerated
 if(!target)return currentAddress&&paired?'close':'keep';
 return live&&target===currentAddress?'keep':'bind';
}
module.exports={chooseLocalAddress,receiverAction};
