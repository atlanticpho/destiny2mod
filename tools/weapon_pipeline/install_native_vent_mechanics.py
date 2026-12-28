"""Install proven weapon vent curves and their original rigid VS prefixes.

No game, GL or acceptance test is run. The source curve clock and reloader gate
are retained separately from Minecraft's authoritative vent-stage scheduling.
"""
import argparse
import copy
import hashlib
import json
from pathlib import Path


def read(path):
    return json.loads(path.read_text(encoding='utf8'))


def sha(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def save(path, value):
    path.parent.mkdir(parents=True, exist_ok=True)
    pending = path.with_suffix('.pending.json')
    pending.write_text(json.dumps(value, indent=2, ensure_ascii=False)+'\n', encoding='utf8')
    pending.replace(path)


def local_positions(bone):
    mesh=bone['poly_mesh'];pivot=bone.get('pivot',[0,0,0]);result=[];seen=set()
    for poly in mesh['polys']:
        for corner in poly:
            key=tuple(corner)
            if key in seen:continue
            seen.add(key);p=mesh['positions'][corner[0]]
            result.append([p[0]-pivot[0],pivot[1]-p[1],p[2]-pivot[2]])
    return result


def install(evidence, resources):
    report=read(evidence/'mechanical-source-integration.json');installed=[]
    for inventory in ('1419158093','1863583117','2819552809','3146657388'):
        owned=next(w for w in report['weapons'] if str(w['inventory_hash'])==inventory)
        stages_path=evidence/'owned-clips'/f'{inventory}-schema2-stages.json'
        stages=read(stages_path)['stages'];programs=[]
        geo=resources/'assets/destiny2_gunpack/geo_models/gun'/f'weapon_{inventory}_geo.json'
        geo_hash=sha(geo);bones={b['name']:b for b in read(geo)['minecraft:geometry'][0]['bones']}
        proofs=[]
        for path in sorted(evidence.glob(f'{inventory}-*-mechanical-program.json')):
            source=read(path)
            declared=next(p for p in owned['source'] if p['path'].replace('\\','/').endswith(geo.name))
            if geo_hash!=declared['sha256']:raise ValueError('Mechanical mesh changed: '+inventory)
            meshes=copy.deepcopy(source['meshes'])
            if source['program']=='gated_translation':
                for binding in source['bindings']:
                    for bone in binding['bones']:
                        if bone['has_skinning']:raise ValueError('Rigid prefix on weighted mesh')
                        name=bone['name'];meshes[name]=dict(positions=local_positions(bones[name]))
            if not meshes:raise ValueError('No exact mechanical mesh binding')
            programs.append(dict(program=source['program'],units_per_metre=source['units_per_metre'],
                                 constants=source['constants'],expressions=source['constant_expressions'],meshes=meshes))
            proofs.append(dict(path=str(path),sha256=sha(path)))
        if not programs:raise ValueError('No owned mechanical programs: '+inventory)
        closures=owned['owned_channel_closure']
        candidates=[]
        for owner in closures:
            if all(k in owner['channels'] for k in ('035E4B54','391A377D','8FDA43A2')):
                channels=[owner['channels'][k] for k in ('035E4B54','391A377D','8FDA43A2')]
                candidates.append([dict(index=c['index'],hash=c['hash'],status=c['status'],expression=c['expression']) for c in channels])
        if not candidates or any(c!=candidates[0] for c in candidates):raise ValueError('Ambiguous owned channel closure')
        runtime_stages={}
        for name,stage in stages.items():
            if len(stage['sample_frames'])!=len(stage['curve_0797']) or stage['sample_frames'][-1]!=stage['source_frames']:
                raise ValueError('Named scalar must preserve frame-count clock and last-frame hold')
            runtime_stages[name]={k:stage[k] for k in ('source_clip','source_action','source_action_hash','source_frames','source_duration_seconds','loop','sample_frames','curve_0797')}
        profile=dict(schema=2,stages=runtime_stages,channels=candidates[0],deformations=programs,
                     source=dict(clip_document=str(stages_path),clip_document_sha256=sha(stages_path),geometry_sha256=geo_hash,mechanical_programs=proofs),
                     adapter='MC synchronized vent stages and durations -> original normalized action phase; native named lookup uses frame_count; original reloader nonzero flag stays set through exit; no heat value drives opening',
                     native_source_scheduler_recovered=False,runtime_verified=False)
        target=resources/'assets/destiny2_gunpack/native'/f'weapon_{inventory}_thermal_parts.json'
        if target.exists():
            before=evidence/'before-runtime'/target.name
            if not before.exists():before.parent.mkdir(parents=True,exist_ok=True);before.write_bytes(target.read_bytes())
        save(target,profile)
        installed.append(dict(inventory=inventory,path=str(target),sha256=sha(target),programs=len(programs),meshes=sum(len(p['meshes']) for p in programs)))
    save(evidence/'mechanical-runtime-install.json',dict(schema=1,installed=installed,not_installed={'3210792817':'Original weapon bones are constant; selected VS has no deformation. Additional consumer remains unresolved.'},tests_run=False,runtime_verified=False))
    return installed


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--evidence',type=Path,required=True)
    parser.add_argument('--resources',type=Path,required=True)
    args=parser.parse_args()
    print(json.dumps(install(args.evidence,args.resources),indent=2))
