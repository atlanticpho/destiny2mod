"""Recheck extracted native VFX against the current decoder without installing substitutes.

A parsed program is not an emitter, material runtime, or verified vehicle branch.
"""
import hashlib
import json
import struct
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(ROOT/'tools/weapon_pipeline'))
from particle_curves import decode

read = lambda p: json.loads(p.read_text(encoding='utf-8-sig'))
sha = lambda p: hashlib.sha256(p.read_bytes()).hexdigest()


def program(path):
    result = dict(file=str(path),sha256=sha(path),decoded=False,runtime_ready=False)
    try:
        data = decode(path.read_bytes())
        result.update(decoded=True,stage_writes=[len(s) for s in data['stages']],
            remaining='Host inputs, emitter scheduler, transforms, raster material and dispatch still required')
    except ValueError as error:
        result['decoder_stop'] = str(error)
    return result


def main():
    ghost_root=Path('E:/A1/ghost/vfx/raw')
    fields=read(Path('E:/A1/ghost/vfx/resource_fields.json'))
    ghost=[]
    for row in fields:
        if row['offset'] != 0: continue
        binary=ghost_root/(row['source']+'.bin')
        data=binary.read_bytes()
        assert len(data)==72 and f'{struct.unpack_from("<I",data,0)[0]:08X}'==row['target']
        ghost.append(dict(particle=row['source'],particle_sha256=sha(binary),
            material=f'{struct.unpack_from("<I",data,24)[0]:08X}',program=row['target'],
            audit=program(ghost_root/(row['target']+'.bin'))))
    sparrow_root=Path('E:/A1/mobility/sparrow/presentation')
    old=read(ROOT/'docs/mobility/exhaust-source-audit.json')
    sparrow=[]
    for p in old['particles']:
        sparrow.append(dict(particle=p['particle'],material=p['material'],program=p['program'],
            wayfarer_binding_verified=False,audit=program(sparrow_root/'engine_fx_search/raw'/(p['program']+'.bin'))))
    result=dict(full_original_presentation_complete=False,
        decoder_sha256=sha(ROOT/'tools/weapon_pipeline/particle_curves.py'),
        ghost_particles=ghost,sparrow_exhaust_candidates=sparrow,
        unresolved=[
            'Ghost particle VM instructions and host input semantics; scan light/material/emitter scheduler',
            'Ghost summon/recall transmat dispatch and complete native third-person body/IK/blend graph; native upper-arm clips now installed',
            'Wayfarer fx_engine property resolution, selected effect branch and nozzle transforms',
            'Sparrow vehicle_boost layer composition, dynamic riding and mount/dismount state graph',
            'Original Wwise RTPC/DSP engine inputs and full Iris presentation acceptance'],
        implemented_this_pass=['Held Ghost uses native cast_exit with exclusive hand projection and delayed local scan pose/audio clock',
            'Four typed sparrow_driver directional emotes rebased on the unchanged artist hold, server-synchronized',
            'Native third-person Ghost ready/idle/exit arm clips, MC articulated hand attachment, perspective isolation and cleanup'],
        effect_gate='No synthetic cone, flame, particle count, guessed source bank or original-equivalence claim')
    path=ROOT/'docs/ghost/presentation-gaps-2026-10-01.json'
    path.write_text(json.dumps(result,indent=2)+'\n',encoding='utf-8')
    print(json.dumps(dict(ghost_programs=len(ghost),ghost_decoded=sum(p['audit']['decoded'] for p in ghost),
        exhaust_programs=len(sparrow),exhaust_decoded=sum(p['audit']['decoded'] for p in sparrow),
        full_original_presentation_complete=False),indent=2))


if __name__=='__main__': main()
