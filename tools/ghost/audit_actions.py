"""Resolve Ghost action -> selector -> bank -> source clip, without authoring motion."""
import json,sys,hashlib
from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parents[1]/'weapon_pipeline'))
from decode_action_selectors import decode_bank,decode

root=Path(sys.argv[1]) if len(sys.argv)>1 else Path('E:/A1/ghost/source')
read=lambda t:(root/'raw'/f'{t}.bin').read_bytes()
links=json.loads((root/'hash64_links.json').read_text(encoding='utf-8-sig'))
hash64={x['hash64']:x['target'] for x in links}
words=json.loads((root/'word_matches.json').read_text())
bank=decode_bank(read('80A86621'),hash64,read)
selectors=decode(read('80BFC955'),bank,words)
report=dict(entity='80BFC873',component='80A86622',selector='80BFC955',bank='80A86621',
    source_sha256={t:hashlib.sha256(read(t)).hexdigest() for t in ['80BFC873','80A86622','80BFC955','80A86621','80A866DF','80A866DE']},
    bank_rows=bank,actions=selectors)
(root/'actions.json').write_text(json.dumps(report,indent=2))
for row in selectors:
    clips=sorted({c['clip'] for group in row['choices'] for c in group})
    print(row['action_hash'],','.join(row['names']),row['type'],','.join(clips))
