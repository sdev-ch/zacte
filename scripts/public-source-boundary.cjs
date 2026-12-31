/* SPDX-License-Identifier: Apache-2.0 */
'use strict';
const fs=require('node:fs'),path=require('node:path');
const forbidden=/https?:\/\/[^\s"'<>]*(?:iptv-ch|test-streams\.mux\.dev|ge\.m3uiptv\.com|epg\.lat|api\.init7\.net)/i;
function assertPublicSources(root){
 const visit=dir=>{for(const item of fs.readdirSync(dir,{withFileTypes:true})){const file=path.join(dir,item.name);if(item.isDirectory()){if(!['vendor','design','screenshots'].includes(item.name))visit(file);continue;}if(item.name==='android-test-sources.json')throw Error('Android test catalog leaked: '+file);if(/\.(?:html|js|json|m3u8?|xml)$/i.test(item.name)&&forbidden.test(fs.readFileSync(file,'utf8')))throw Error('Provider reference leaked: '+file);}};
 visit(root);
}
module.exports={assertPublicSources};
if(require.main===module){for(const dir of process.argv.slice(2))assertPublicSources(dir);console.log('PASS: public distribution contains no bundled provider catalog URLs');}
