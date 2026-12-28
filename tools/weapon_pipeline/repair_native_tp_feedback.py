"""Repair TP unit contracts from existing original data and the Sunshot baseline.

Only production adapters are changed. Weapon geometry, FP and detail-view
transforms and original pose keys are kept. This performs source conversion,
not a client or unit test; receipts belong to the external workspace.
"""
import argparse, hashlib, json, struct, sys
from pathlib import Path
ROOT=Path(__file__).resolve().parents[2]
sys.path[:0]=[str(ROOT/'tools'),str(ROOT/'tools/destiny_skill_assets/latest'),
             'E:/destiny2mod-workspace/toolchains/research-python/weapon']
from decode_current_auxiliary_motion import parse_independent_type2
import current_control_codec as codec
from trace_player import resource
import numpy as np

ASSETS=ROOT/'src/main/resources/assets'
IDS='3146657388 3146657389 3984776322 1419158093 2819552809 3210792817 1863583117 2873508409 71057630 4062069077 954563454 1685137410 3049715579 4284533075 1085743380'.split()
def read(p):return json.loads(p.read_bytes())
def digest(p):return hashlib.sha256(p.read_bytes()).hexdigest()
def run(out):
    out.mkdir(parents=True,exist_ok=True);changes=[]
    def save(p,value):
        before=p.read_bytes();after=(json.dumps(value,ensure_ascii=False,indent=2)+'\n').encode('utf8')
        if before==after:return
        changes.append(dict(path=str(p),before_sha256=hashlib.sha256(before).hexdigest(),after_sha256=hashlib.sha256(after).hexdigest()))
        p.write_bytes(after)
    baseline=ASSETS/'destiny2_gunpack/display/guns/weapon_2907129557_display.json'
    mount=read(ASSETS/'destiny2_gunpack/native/weapon_2907129557_mounts.json')
    scale=read(baseline)['transform']['scale']['thirdperson'][0]
    world_units=mount['model_units_per_metre']*scale
    if abs(world_units-16)>1e-6:raise ValueError('Sunshot visible scale baseline has changed')
    for ident in IDS:
        slug='weapon_'+ident
        p=ASSETS/'destiny2_gunpack/native'/(slug+'_mounts.json')
        if p.exists():
            m=read(p);units=m['model_units_per_metre'];m['thirdperson_scale']=world_units/units;m['world_units_per_metre']=world_units
            m['thirdperson_scale_reference']='destiny2_gunpack:weapon_2907129557';save(p,m)
        else:units=38
        p=ASSETS/'destiny2_gunpack/display/guns'/(slug+'_display.json');d=read(p)
        d['transform']['scale']['thirdperson']=[world_units/units]*3;save(p,d)
        for folder in (ASSETS/'destiny2_gunpack/data/guns',ROOT/'src/main/resources/data/destiny2_gunpack/data/guns'):
            p=folder/(slug+'_data.json');d=read(p);s=d.get('source_sword')
            if not s:continue
            previous=s.get('world_units_per_metre',16)
            if previous!=world_units:
                # Collision tips and visible blade share the physical proportion;
                # the wrist/contact origin remains fixed on the MC body.
                ratio=world_units/previous
                for action in s['actions'].values():
                    for contact in action.get('contacts',[]):
                        sweep=contact['sweep']
                        for start,end in ((0,1),(2,3)):
                            sweep[end]=[sweep[start][i]+ratio*(sweep[end][i]-sweep[start][i]) for i in range(3)]
                s['world_units_per_metre']=world_units
            for motion in s.get('locomotion',{}).get('motion_sets',[]):
                for sample in motion['samples']:
                    tag=sample['clip'].removeprefix('native.').upper()
                    raw_path=Path('E:/A1/weapons/renegades_20261018')/ident/'source/body_motion/raw'/(tag+'.bin')
                    raw=raw_path.read_bytes()
                    if hashlib.sha256(raw).hexdigest()!=sample['source_sha256']:raise ValueError('Sword source bytes changed')
                    frames=struct.unpack_from('<H',raw,0x140)[0];kind,at=resource(raw,0x60)
                    if kind!=0x80808B42:raise ValueError('Unsupported sword trajectory')
                    parsed=parse_independent_type2(raw,at,frames)
                    first=codec.evaluate(parsed['tracks'][1],0.,frames);last=codec.evaluate(parsed['tracks'][1],float(frames-1),frames)
                    distance=float(np.linalg.norm((last-first)[:2]));sample['cycle_distance_metres']=distance
                    sample['speed_metres_per_second']=distance/sample['duration_seconds']
            save(p,d)
    p=ASSETS/'destiny2mod/guardian_ground_profiles.json';ground=read(p)
    for profile in ground['profiles']:
        for motion in profile.get('motion_sets',[]):
            for cycle in motion['cycles']:
                body=read(ASSETS/'destiny2mod/guardian_animations'/(cycle['clip']+'.json'))
                if cycle['clip'].startswith('ground_super/'):
                    # This exporter already keeps the original independent
                    # type-2 trajectory units; it has no scaled old wrapper.
                    continue
                original=body['source_trajectory']['horizontal_cycle_distance_source_units']
                cycle['cycle_distance_blocks']=original
                cycle['distance_policy']='same_source_units_as_accepted_sword_locomotion'
    ground['adaptation']='MC observed block displacement / original cumulative source cycle distance, using the accepted older sword unit convention. Retargeted MC bone proportions never scale the phase clock. Original pose tracks unchanged.'
    ground['mc_selection']['cadence_reference']='accepted older sword trajectory units; source metres treated as MC blocks consistently'
    save(p,ground)
    receipt=dict(schema=1,baseline=dict(path=str(baseline),sha256=digest(baseline),model_units=mount['model_units_per_metre'],world_units=world_units),
                 changed=changes,tests_run=False,game_launched=False)
    (out/'unit-repairs.json').write_text(json.dumps(receipt,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
    print(json.dumps(dict(changed_files=len(changes),world_units=world_units,tests_run=False)))
if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('--out',type=Path,required=True);a=p.parse_args();run(a.out)
