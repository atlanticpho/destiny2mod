"""Retire only unverified3474F -> Solar Grenade field bindings; retain all assets.

Also restores the exact two native5E depth-coordinate statements accidentally
removed with the separable environment term. No shader math is invented.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import copy
import hashlib
import json
import os
from pathlib import Path

ROOT=_project_path(Path(__file__)).resolve().parents[3]
EV=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012')
RESOURCE=_project_path(ROOT/'src/main/resources/assets/destiny2mod')
PROFILE=RESOURCE/'native_skills/vfx'
EXACT={'solar_cpu_layers.json':{'80C32132'},'solar_grenade_mesh_profiles.json':{'80C32145'},
       'solar_grenade_core_profiles.json':{'80C32158','80C32160','80C3213F','80C32151'}}
def native(p):
    p=os.path.abspath(str(p));return p if p.startswith('\\\\?\\')else'\\\\?\\'+p
def raw(p):return _project_path(Path(native(p))).read_bytes()
def sha(p):return hashlib.sha256(raw(p)).hexdigest()
def write(p,b):
    p=_project_path(Path(native(p)));p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(b)
def encoded(value):return (json.dumps(value,ensure_ascii=False,indent=2)+'\n').encode('utf8')
def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,default=EV/'solar_grenade_unverified_field_retirement_run1');ap.add_argument('--install',action='store_true');args=ap.parse_args()
    out=args.out.resolve()
    if _project_path(Path(native(out))).exists():raise FileExistsError('Fresh receipt required')
    updates={};removed=[]
    for name,tags in EXACT.items():
        path=PROFILE/name;old=json.loads(raw(path));new=copy.deepcopy(old)
        targets=[b for b in old['bindings']if b.get('inventory_hash')==2216698406 and b.get('event')=='field_start']
        if {b['particle']for b in targets}!=tags:raise ValueError('Exact skill binding scope changed: '+name)
        if name=='solar_cpu_layers.json'and any(b['source_sequence']!='80C3474F'for b in targets):raise ValueError('Common flash has different ownership')
        new['bindings']=[b for b in old['bindings']if b not in targets]
        for key in ['materials','programs']:
            if new[key]!=old[key]:raise AssertionError('Retained native assets changed')
        # Retirement metadata is provenance, never a replacement active event.
        new.setdefault('mc_adaptations',{})['retired_unverified_3474F_field_assignment']={
            'inventory_hash':2216698406,'source_sequence':'80C3474F','particles':sorted(tags),
            'reason':'Owned source sequence does not establish ground-field phase; earlier MC field_start assignment and lifetime repeats withdrawn',
            'native_resources_retained':True,'new_native_phase_claim':False}
        updates[path]=encoded(new);removed.extend(dict(profile=name,binding=b)for b in targets)
    path=PROFILE/'solar_grenade_compute_profile.json';old=json.loads(raw(path));new=copy.deepcopy(old)
    if old['inventory_hash']!=2216698406 or old['active_source_particle']!='80C3212A':raise ValueError('Compute exact scope changed')
    new['mc_policy']['mc_field_binding_enabled']=False
    new['mc_policy']['field_assignment_retirement_reason']='3474F ownership alone does not establish ground-field phase; retain kernels, source raster and original texture resources unbound'
    if any(new[k]!=old[k]for k in ['kernels','raster','state_contract','source_chain']):raise AssertionError('Native Compute data changed')
    updates[path]=encoded(new)
    shader=RESOURCE/'shaders/core/native_solar_core_80c3215e.fsh';old_shader=raw(shader).decode('utf8')
    source=EV/'solar_element_materials_run1/materials/80C3215E/Pixel.glsl';source_code=raw(source).decode('utf8')
    lines=['  r1.yz = P_cb12[12].xy * r2.xy;','  r2.xy = ivec2(r1.yz);']
    for line in lines:
        if source_code.count(line)!=1 or line in old_shader:raise ValueError('5E depth-coordinate repair no longer matches source')
    anchor='  // Original source t11/t13 block is archived; no black/white fake textures.\n'
    if old_shader.count(anchor)!=1:raise ValueError('5E exact repair anchor differs')
    updates[shader]=old_shader.replace(anchor,anchor+'\n'.join(lines)+'\n',1).encode('utf8')
    entries=[]
    for path,new_bytes in updates.items():
        resolved=path.resolve();resolved.relative_to((_project_path(ROOT/'src/main/resources')).resolve())
        before=raw(path);relative=path.relative_to(ROOT).as_posix()
        write(out/'backup'/relative,before);write(out/'resources'/relative.removeprefix('src/main/resources/'),new_bytes)
        entries.append(dict(path=relative,before_sha256=hashlib.sha256(before).hexdigest(),sha256=hashlib.sha256(new_bytes).hexdigest(),bytes=len(new_bytes)))
    if args.install:
        for item in entries:
            if sha(_project_path(ROOT/item['path']))!=item['before_sha256']:raise ValueError('Live resource changed before install')
        for item in entries:
            write(_project_path(ROOT/item['path']),raw(out/'resources'/item['path'].removeprefix('src/main/resources/')))
            if sha(_project_path(ROOT/item['path']))!=item['sha256']:raise IOError('Installed digest mismatch')
    receipt=dict(schema=1,installed=args.install,tool=str(_project_path(Path(__file__)).resolve()),tool_sha256=sha(__file__),files=entries,resources=len(entries),
        removed_bindings=removed,removed_CPU_binding_count=len(removed),Compute_field_binding_enabled=False,removed_compute_bindings=1,
        total_retired_field_bindings=len(removed)+1,all_native_asset_files_retained=True,other_solar_skills_changed=False,
        native_5E_depth_coordinate_repair=dict(source=str(source),source_sha256=sha(source),exact_preserved_statements=lines,
            original_operation_restored=True,new_math_or_epsilon_added=False),GPU_run=False,MC_run=False,Gradle_run=False)
    write(out/'receipt.json',encoded(receipt))
    print(json.dumps(dict(receipt=str(out/'receipt.json'),sha256=sha(out/'receipt.json'),resources=len(entries),retired=len(removed)+1,installed=args.install)))
if __name__=='__main__':main()
