// Candidate names only; typed selector references determine actual clip roles.
const fs = require('node:fs'), path = require('node:path'), zlib = require('node:zlib');
const root = process.argv[2] || 'E:/A1/ghost/source';
const files = fs.readdirSync(path.join(root, 'raw')).filter(x => x.endsWith('.bin'));
const wanted = new Set(), matches = {};
for (const name of files) { const b = fs.readFileSync(path.join(root, 'raw', name)); for (let o=0;o+4<=b.length;o+=4) wanted.add(b.readUInt32LE(o)); }
for (const word of zlib.gunzipSync(fs.readFileSync('D:/download/Charm_Latest/wordlist.txt.gz')).toString().split(/\r?\n/)) {
  let hash=2166136261; for (const c of Buffer.from(word)) hash=(Math.imul(hash,16777619)^c)>>>0;
  if(wanted.has(hash)) (matches[hash.toString(16).toUpperCase().padStart(8,'0')]??=[]).push(word);
}
fs.writeFileSync(path.join(root,'word_matches.json'), JSON.stringify(matches,null,2));
console.log('Matched',Object.keys(matches).length,'candidate hashes');
