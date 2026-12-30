/* SPDX-License-Identifier: GPL-3.0-or-later */
'use strict';
const fs=require('node:fs'),path=require('node:path'),assert=require('node:assert/strict');
const root=path.resolve(__dirname,'..'),manifest=require('../design/icons/manifest.json');
const sprite=fs.readFileSync(path.join(root,'design/icons/zacte-icons.svg'),'utf8');
const icons=Object.fromEntries(manifest.icons.filter(x=>x.artwork==='form-v2').map(({id})=>{const match=sprite.match(new RegExp('<symbol id="z-'+id+'"[^>]*>([\\s\\S]*?)<\\/symbol>'));assert(match,id);return[id,match[1].replace(/<title>[\s\S]*?<\/title>/g,'')]}));
const generated="/* SPDX-License-Identifier: GPL-3.0-or-later */\n/* Generated from design/icons/zacte-icons.svg; approved Form V2 symbols only. */\n'use strict';\nwindow.ZacteFormIcons=Object.freeze("+JSON.stringify(icons)+");\n";
const target=path.join(root,'web/form-icons.js');
if(process.argv.includes('--check'))assert.equal(fs.readFileSync(target,'utf8'),generated,'Form icons out of sync');else fs.writeFileSync(target,generated);
console.log('Form V2 icons: '+Object.keys(icons).length);
