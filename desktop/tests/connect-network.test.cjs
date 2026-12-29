'use strict';
const test=require('node:test'),assert=require('node:assert/strict');
const {chooseLocalAddress,receiverAction}=require('../connect-network.cjs'),{privateIp}=require('../companion.cjs');
test('local interface is stable, falls back only when it disappears',()=>{
 const a={address:'192.168.1.20',internal:false},b={address:'10.0.0.2',internal:false},publicIp={address:'8.8.8.8',internal:false};
 assert.equal(chooseLocalAddress([b,a,publicIp],a.address,privateIp),a.address);
 assert.equal(chooseLocalAddress([b,publicIp],a.address,privateIp),b.address);
 assert.equal(chooseLocalAddress([publicIp],a.address,privateIp),undefined);
});
test('restore on address change and network return, never generate an unauthorized association',()=>{
 const key='a'.repeat(32),base={secret:key,currentAddress:'192.168.1.20',live:true,paired:true};
 assert.equal(receiverAction({...base,target:'192.168.1.20'}),'keep');
 assert.equal(receiverAction({...base,target:'192.168.1.21'}),'bind');
 assert.equal(receiverAction({...base,target:null}),'close');
 assert.equal(receiverAction({...base,currentAddress:null,live:false,paired:false,target:'192.168.1.21'}),'bind');
 assert.equal(receiverAction({...base,secret:null,target:'192.168.1.21'}),'keep');
 assert.equal(receiverAction({...base,live:false,target:'192.168.1.20'}),'bind');
});
