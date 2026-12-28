"""Inspect every multi-target pool handle without choosing a package priority."""
import argparse
import hashlib
import json
from pathlib import Path
import numpy as np
from decode_controls import decode
from preserve_npz import save_or_verify


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);a=p.parse_args()
    pool=json.loads((a.out/'player_control_pool.json').read_text());dest=a.out/'decoded_pool_aliases';dest.mkdir(exist_ok=True)
    records=[];missing=set()
    for r in pool['records']:
        if len(r['targets'])<2:continue
        result=dict(index=r['index'],hash64=r['hash64'],variants=[],selected_target=None,priority_verified=False)
        decoded=[]
        for target in r['targets']:
            tag=target['hash'];path=a.out/'raw'/(tag+'.bin')
            if not path.exists():missing.add(tag);continue
            data=path.read_bytes();arrays,masks,meta=decode(data)
            save_or_verify(dest/(tag+'.npz'),scale=arrays[0],rotation_xyzw=arrays[1],translation=arrays[2],
                scale_present=masks[0],rotation_present=masks[1],translation_present=masks[2])
            result['variants'].append(dict(source_hash=tag,sha256=hashlib.sha256(data).hexdigest(),**meta));decoded.append((arrays,masks))
        if len(decoded)==len(r['targets']):
            first=decoded[0]
            result['decoded_arrays_identical']=all(all(np.array_equal(x,y) for x,y in zip(first[0]+first[1],other[0]+other[1])) for other in decoded[1:])
        records.append(result)
    (dest/'catalog.json').write_text(json.dumps(records,indent=2)+'\n')
    (a.out/'plan_pool_aliases.txt').write_text('\n'.join(sorted(missing))+'\n')
    print('multi-target pool handles',len(records),'targets decoded',sum(len(r['variants']) for r in records),'missing raw',len(missing),
          'identical decoded arrays',sum(r.get('decoded_arrays_identical',False) for r in records),'package priorities resolved',0)


if __name__=='__main__':main()
