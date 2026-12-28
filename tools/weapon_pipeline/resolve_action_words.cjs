// Read-only FNV-1 lookup against the installed Charm dictionary.
const fs=require('node:fs'),path=require('node:path'),zlib=require('node:zlib');
const root=process.argv[2]||'E:/A1/weapons/mountaintop/source';
const catalog=JSON.parse(fs.readFileSync(path.join(root,'catalog.json'),'utf8').replace(/^\uFEFF/,''));
const tags=new Set([...catalog.items[0].resources,'80C3E6A1','80C3E71D','80C3496A']);
const files=[...tags].map(t=>path.join(root,'raw',t+'.bin')).filter(fs.existsSync);
const extra=path.join(root,'action_search/raw');
if(fs.existsSync(extra))files.push(...fs.readdirSync(extra).filter(x=>x.endsWith('.bin')).map(x=>path.join(extra,x)));
const wanted=new Set(),matches={};
for(const file of files){const b=fs.readFileSync(file);for(let o=0;o+4<=b.length;o+=4)wanted.add(b.readUInt32LE(o));}
for(const word of zlib.gunzipSync(fs.readFileSync('D:/download/Charm_Latest/wordlist.txt.gz')).toString().split(/\r?\n/)){
 let h=2166136261;for(const c of Buffer.from(word))h=(Math.imul(h,16777619)^c)>>>0;
 if(wanted.has(h))(matches[h.toString(16).toUpperCase().padStart(8,'0')]??=[]).push(word);
}
const rows=[];for(const file of files){const b=fs.readFileSync(file);const fields=[];for(let o=0;o+4<=b.length;o+=4){const hash=b.readUInt32LE(o).toString(16).toUpperCase().padStart(8,'0');if(matches[hash]&&hash!=='811C9DC5')fields.push({offset:o,hash,words:matches[hash]});}rows.push({file,fields});}
fs.writeFileSync(path.join(root,'action_word_matches.json'),JSON.stringify({matches,rows},null,2));
console.log(JSON.stringify(rows.map(r=>({file:path.basename(r.file),fields:r.fields.length})),null,2));
