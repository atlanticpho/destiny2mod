"""Export original Work6 audio from the seven admitted grenade timelines.

The actual existing timelines own work admission and clocks. This converter
preserves each work's bound-input table and requires current sequence bytes to
match that timeline before exporting media. It never starts a game client.
"""
from __future__ import annotations

import argparse
import hashlib
import json
from pathlib import Path
import re
import sys

ROOT=Path(__file__).resolve().parents[3]
sys.path.insert(0,str(ROOT/'tools'))
from workspace_paths import resolve_project_path
sys.path[:0]=[str(resolve_project_path(ROOT/'build/weapon-tools/python')),
             str(ROOT/'tools/weapon_pipeline')]
from prepare_super_work6_audio import export

NAMES=('Fusion','Incendiary','Healing','Tripmine','Swarm','Firebolt','Thermite')
ASSETS=ROOT/'src/main/resources/assets/destiny2mod'
# These two actual flight loops contain original source plug-in00780002,
# not a missing WEM. Keep them explicit until that source is converted.
DEFERRED={('80C38F6C',4):'19C94E99',('80C39472',6):'09177E15'}

def prepare(out:Path):
    works=[]
    for name in NAMES:
        source=(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render'/
                ('Native'+name+'SourceAssetPins.java')).read_text(encoding='utf8')
        resource=re.search(r'CATALOG="destiny2mod:([^\"]+)"',source).group(1)
        catalog=json.loads((ASSETS/resource).read_text(encoding='utf8'))
        ref=catalog['parameters'][name.lower()+'_timeline']
        raw=(ASSETS/ref['resource'].split(':',1)[1]).read_bytes()
        if hashlib.sha256(raw).hexdigest()!=ref['sha256']:
            raise ValueError('Changed admitted grenade timeline '+name)
        timeline=json.loads(raw)
        for sequence in timeline['sequences']:
            for work in sequence['works']:
                if work['kind']!=6:continue
                works.append(dict(inventory_hash=catalog['item'],skill=name.lower(),
                    sequence=sequence['sequence'],work=work['index'],offset=work['offset'],
                    mc_phase=sequence['mc_phase'],bound_keys=sequence['bound_keys'],
                    expected_sequence_sha256=sequence['source']['sha256']))
    out.mkdir(parents=True,exist_ok=True)
    deferred=[dict(**w,source_plugin='00780002',source_id=DEFERRED[(w['sequence'],w['work'])])
              for w in works if (w['sequence'],w['work']) in DEFERRED]
    admitted=[w for w in works if (w['sequence'],w['work']) not in DEFERRED]
    spec=out/'spec-supported.json'
    spec.write_text(json.dumps(dict(works=admitted,declared_but_unconverted=deferred,host_policy=dict(
        admission='Only the actual existing original timeline start callback.',
        parameters='Original bound index selects this timeline bound_keys and the current phase scalar provider.',
        placement='Explicit MC actual phase hand/projectile/contact pose; original actor/socket allocation is not claimed.',
        retirement='Controlled companions stop at actual source end/stop; one-shots keep their actual audio-session tail.')),
        ensure_ascii=False,indent=2),encoding='utf8')
    export(spec,out/'source','native_skills/solar/grenade_audio.json','native_skills.solar.grenades.')
    target=ASSETS/'native_skills/solar/grenade_audio.json'
    profile=json.loads(target.read_text(encoding='utf8'))
    profile['declared_but_unconverted']=deferred
    target.write_text(json.dumps(profile,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
    report_path=out/'source/report.json'
    report=json.loads(report_path.read_text(encoding='utf8'))
    report['profile']=dict(path=str(target),bytes=target.stat().st_size,
                           sha256=hashlib.sha256(target.read_bytes()).hexdigest())
    report_path.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf8')

if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out',type=Path,required=True)
    prepare(parser.parse_args().out)
