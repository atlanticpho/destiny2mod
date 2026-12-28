"""Retarget source-selected, current-native baked vendor performances.

The bake manifest owns clip choice, frame rate and source provenance. This
adapter preserves the user's geometry and existing idle animation. Native
wrist and palm identities remain separate; no joint-name offset is guessed.
"""
import argparse
from pathlib import Path
import export_idle as base
import json
import hashlib
import numpy as np


def main():
    parser=argparse.ArgumentParser()
    parser.add_argument('--bakes',type=Path,required=True)
    args=parser.parse_args()
    rows=json.loads((args.bakes/'index.json').read_text())
    results=[]
    for row in rows:
        npc=row['npc'];path=base.ASSETS/'geo/npc'/f'{npc}.geo.json'
        before=hashlib.sha256(path.read_bytes()).hexdigest()
        with np.load(args.bakes/f'{npc}.npz') as data:
            result=base.retarget(dict(id=npc),data['poses'],data['bind'],data['bone_hashes'],
                animation_name='animation.npc.vendor',prepare_geometry=False,
                report_directory=args.bakes/'retarget',palm_targets=True)
        assert before==hashlib.sha256(path.read_bytes()).hexdigest()
        results.append(dict(**result,source=row,geometry_modified=False))
        print(npc,row['clip'],result['frames'],flush=True)
    base.write(args.bakes/'integration.json',results)


if __name__=='__main__':main()
