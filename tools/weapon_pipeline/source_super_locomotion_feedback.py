"""Recover the two Solar held categories' original Guardian travel-bank choices.

Reads each actual created held actor's 356E category, never guesses a sword or
hammer family. Original clips use the existing current compositor/rig/auxiliary
converter. The MC route and distance clock are explicit host adapters.
"""
import argparse, json, math, shutil, sqlite3, struct, sys
from pathlib import Path
ROOT=Path(__file__).resolve().parents[2]
sys.path[:0]=[str(ROOT/'tools'),str(ROOT/'tools/weapon_pipeline'),str(ROOT/'tools/destiny_skill_assets/latest'),
             'E:/destiny2mod-workspace/toolchains/research-python/weapon']
from export_catalog_body_actions import Exporter
from catalog_body_actions import EV,ASSETS,read,write,digest
from decode_action_selectors import decode_registry,select,fnv
from trace_action_graph import typed
from trace_player import resource,u32
from decode_current_auxiliary_motion import parse_independent_type2
import current_control_codec as codec
from inspect_clips import inspect
import numpy as np

def collect(out):
    props=EV/'remaining_actions_mesh_20261012/mesh/props_run3/raw'
    raw=EV/'raw';bank=(raw/'80C2FF9D.bin').read_bytes();selector=(raw/'80C2FF9E.bin').read_bytes()
    registry=decode_registry((raw/'80C2FF9B.bin').read_bytes(),{})
    groups=typed(bank,24,96,0x80802522);nodes=[]
    for at in typed(selector,24,36,0x8080262A):
        v=struct.unpack_from('<7I3hH',selector,at);nodes.append(dict(packed_fields=list(v[:6]),name_hash=f'{v[6]:08X}',names=[],greater=v[7],less=v[8],result=v[9],flags=v[10]))
    tree=dict(type=2,conditions=nodes,links=[list(struct.unpack_from('<hh',selector,o)) for o in typed(selector,40,4,0x80802629)],choices=[[i] for i in range(len(groups))])
    db=sqlite3.connect((EV/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True)
    wanted={'80C3AC72','80C3ABDE'};profiles=[]
    def clip(at):
        key=f'{struct.unpack_from("<Q",bank,at+16)[0]:016X}';refs=set(db.execute('select hash32,class from hash64 where hash64=?',(key,)))
        if len(refs)!=1:raise ValueError('Ambiguous source travel clip')
        tag,kind=next(iter(refs))
        if kind!=0x80808BE0:raise ValueError('Not a source clip')
        tag=f'{tag:08X}';wanted.add(tag);return tag
    for item,model,key in [(2747500761,'80C3D645','hammer_of_sol'),(2747500760,'80C3B399','burning_maul')]:
        path=props/(model+'.bin');m=path.read_bytes();kind,origin=resource(m,24)
        if kind!=0x8080356E:raise ValueError('Actual held category owner changed')
        token=f'{u32(m,origin+0x558+0x94):08X}'
        if token not in registry[3]:raise ValueError('Held category not in original registry')
        for stance in ('stand','crouch'):
            context={k:fnv('') for k in registry};context.update({1:fnv(stance),3:token,10:fnv('combat'),11:fnv('ground'),20:fnv('titan'),21:fnv('male')})
            result=select(tree,context,registry)['choices']
            if len(result)!=1:raise ValueError('Ambiguous super movement context')
            group=groups[result[0]];stand=typed(bank,group,32,0x80802538)
            if len(stand)!=1:raise ValueError('Super requires unique original standing choice')
            motions=[]
            for at in typed(bank,group+48,72,0x80802527):
                samples=[]
                for sample in typed(bank,at+40,56,0x8080252A):
                    # Movement samples own the same Hash64 handle at +24.
                    tag=clip(sample+8);samples.append(dict(tag=tag,source_offset=sample))
                motions.append(dict(samples=samples,source_offset=at))
            profiles.append(dict(context=key+('_crouch' if stance=='crouch' else ''),standing=clip(stand[0]),motions=motions,
                inventory_hash=item,model_component=model,model_source_sha256=digest(path),category=token,source_context=context,ground_group=result[0]))
    receipts={};sources={}
    for folder in (raw,EV/'native_locomotion_extended_20261012/clips_raw',EV/'native_locomotion_20261011/clips_raw',EV/'native_equipment_20261012/raw'):
        for manifest in folder.glob('extraction_*.json'):
            for row in read(manifest):
                tag=row.get('hash','').upper();source=folder/(tag+'.bin')
                if tag in wanted and source.exists() and row.get('status')=='extracted':
                    if digest(source)!=row['sha256']:raise ValueError('Source receipt mismatch '+tag)
                    receipts[tag]=row;sources[tag]=source
    missing=wanted-set(receipts)
    if missing:
        write(out/'missing_sources.json',dict(tags=sorted(missing),profiles=profiles))
        raise ValueError('Missing retained source extraction: '+','.join(sorted(missing)))
    (out/'raw').mkdir(exist_ok=True)
    for tag in sorted(wanted):shutil.copyfile(sources[tag],out/'raw'/(tag+'.bin'))
    write(out/'extraction_receipt.json',list(receipts.values()))
    write(out/'body_action_bindings.json',dict(source_version='245048.26.10.05.2202.v500_live.main',profiles=[]))
    write(out/'super_ground_bindings.json',profiles);return profiles

def run(out,image,bootstrap):
    out.mkdir(parents=True,exist_ok=True)
    profiles=collect(out);exporter=Exporter(out,image,bootstrap);ground=read(ASSETS/'guardian_ground_profiles.json');converted=[]
    def cycle(row,base,weapon,stationary=False):
        tag=row['tag'];raw=(out/'raw'/(tag+'.bin')).read_bytes();header=inspect(raw,tag)
        if not stationary and header['loop_raw']!=1:raise ValueError('Super travel cycle must loop')
        end=(header['frames']-1)*20/30;distance=0;direction=None
        trajectory=resource(raw,0x60)
        if trajectory is not None:
            kind,at=trajectory
            if kind!=0x80808B42:raise ValueError('Unsupported super original trajectory')
            p=parse_independent_type2(raw,at,header['frames']);first=codec.evaluate(p['tracks'][1],0,header['frames']);last=codec.evaluate(p['tracks'][1],header['frames']-1,header['frames'])
            delta=last-first;distance=float(np.linalg.norm(delta[:2]));direction=(delta[:2]/distance).tolist() if distance>1e-6 else None
        result=exporter.convert(weapon,base,tag);path=ASSETS/'guardian_animations'/(result['clip']+'.json');d=read(path)
        clip='ground_super/native_245048_super_'+tag.lower()+'_'+weapon.split('_')[-1]
        target=ASSETS/'guardian_animations'/(clip+'.json');write(target,d)
        closure=20/30 if header['loop_raw']==1 else 0
        return dict(clip=clip,source_end_ticks=end,loop_closure_ticks=closure,period_ticks=end+closure,cycle_distance_blocks=distance,
            source_loop_raw=header['loop_raw'],native_composition=True,source_actor='80C304B0',source_clip=tag,source_sha256=digest(out/'raw'/(tag+'.bin')),
            direction_source_forward_left=direction,mc_adapter='actual held category and observed displacement; native primary/auxiliary body pose')
    for profile in profiles:
        key=profile['context'];weapon='super_'+str(profile['inventory_hash']);base=profile['standing'];motions=[]
        for motion in profile['motions']:
            rows=[]
            for source in motion['samples']:
                raw=(out/'raw'/(source['tag']+'.bin')).read_bytes()
                if raw[0x180]!=1:continue
                frames=struct.unpack_from('<H',raw,0x140)[0];kind,at=resource(raw,0x60);p=parse_independent_type2(raw,at,frames)
                first=codec.evaluate(p['tracks'][1],0,frames);last=codec.evaluate(p['tracks'][1],frames-1,frames);distance=float(np.linalg.norm((last-first)[:2]))
                if distance>0:rows.append((source,distance/((frames-1)*20/30)))
            if not rows:continue
            # Match the existing compact MC normal/sprint policy, while keys
            # and posture come from this actual super's original motion set.
            normal=min(rows,key=lambda r:abs(r[1]-(.06 if key.endswith('_crouch') else .11)));chosen=[normal[0]]
            direction=None
            selected=[cycle(normal[0],base,weapon)];direction=selected[0]['direction_source_forward_left']
            if not key.endswith('_crouch') and direction[0]>.9:
                sprint=max(rows,key=lambda r:r[1])[0]
                if sprint!=normal[0]:selected.append(cycle(sprint,base,weapon))
            motions.append(dict(direction_source_forward_left=direction,cycles=selected))
        standing=cycle(dict(tag=base),base,weapon,stationary=True)
        converted.append(dict(context=key,standing=standing,motion_sets=motions,source_binding=profile))
    keys={r['context'] for r in converted};ground['profiles']=[p for p in ground['profiles'] if p['context'] not in keys]+converted
    write(ASSETS/'guardian_ground_profiles.json',ground);write(out/'runtime_export.json',dict(profiles=converted,tests_run=False,game_launched=False))
    print(json.dumps(dict(profiles=len(converted),clips=len(exporter.finished),tests_run=False)))
if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('--out',type=Path,required=True);p.add_argument('--image',type=Path,required=True);p.add_argument('--bootstrap',type=Path,required=True);a=p.parse_args();run(a.out,a.image,a.bootstrap)
