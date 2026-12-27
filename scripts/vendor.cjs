const fs = require('node:fs');
const path = require('node:path');
const out = path.join(__dirname, '../web/vendor');
fs.mkdirSync(out, { recursive: true });
const root = path.resolve(path.dirname(require.resolve('hls.js')), '..');
fs.copyFileSync(path.join(root, 'dist/hls.min.js'), path.join(out, 'hls.min.js'));
fs.copyFileSync(path.join(root, 'LICENSE'), path.join(out, 'HLS-LICENSE'));

const tsEntry=require.resolve('mpegts.js');
fs.copyFileSync(tsEntry,path.join(out,'mpegts.js'));
fs.copyFileSync(path.join(path.dirname(tsEntry),'..','LICENSE'),path.join(out,'MPEGTS-LICENSE'));
