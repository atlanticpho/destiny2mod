"""Resolve native permutation names from the local extraction wordlist."""
import gzip,json
from pathlib import Path
root=Path('E:/A1/loot/glimmer-extra-source')
groups=json.loads((root/'model-groups.json').read_text(encoding='utf-8-sig'))
targets={g['Unk8'][1]['Value']['Hash32']:i for i,g in enumerate(groups)}
matches={}
with gzip.open('D:/download/Charm_Latest/wordlist.txt.gz','rt',encoding='utf-8',errors='replace') as words:
    for line in words:
        word=line.rstrip('\r\n');h=2166136261
        for b in word.encode():h=((h*16777619)^b)&0xffffffff
        if h in targets:matches[str(targets[h])]=word
(root/'permutation-names.json').write_text(json.dumps(matches,indent=2)+'\n')
print(json.dumps(matches))
