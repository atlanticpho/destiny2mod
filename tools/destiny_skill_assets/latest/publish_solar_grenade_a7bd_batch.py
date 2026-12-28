"""Merge the two native A7BD candidates into one explicit MC event batch.

Pins candidate bytes, rejects conflicting resources, preserves previous sources,
and records installation separately from client/rendering acceptance.
"""
import argparse
from pathlib import Path
import sys
ROOT=Path(__file__).resolve().parents[3]
sys.path.insert(0,str(Path(__file__).parent))
import prepare_solar_grenade_field_owner as io
from stage_solar_grenade_pending_source_batch import copy

PROFILE='native_skills/vfx/solar_grenade_source_event_profiles.json'
MESH_PROFILE='native_skills/vfx/solar_grenade_a7bd_mesh_candidate.json'

def main():
    ap=argparse.ArgumentParser(description=__doc__)
    for arg in ['cpu','mesh','out']:ap.add_argument('--'+arg,type=Path,required=True)
    ap.add_argument('--install',action='store_true');a=ap.parse_args()
    if Path(io.wp(a.out)).exists():raise FileExistsError('Fresh batch output required')
    resource_root=a.out/'resources/assets/destiny2mod'
    inputs=[];profiles=[];file_sources={}
    for folder,name in [(a.cpu,PROFILE),(a.mesh,MESH_PROFILE)]:
        receipt=io.read(folder/'receipt.json');inputs.append(io.ref(folder/'receipt.json'))
        if receipt.get('installed') or receipt.get('MC_run'):raise ValueError('Expected uninstalled candidates')
        base=folder/'resources/assets/destiny2mod';profiles.append(io.read(base/name))
        for row in receipt['files']:
            rel=Path(row['path']).relative_to('src/main/resources/assets/destiny2mod').as_posix()
            source=base/rel
            if io.ref(source)['sha256']!=row['sha256']:raise ValueError('Candidate changed: '+rel)
            if rel in [PROFILE,MESH_PROFILE]:continue
            previous=file_sources.get(rel)
            if previous and previous['sha256']!=row['sha256']:raise ValueError('Conflicting candidate resource: '+rel)
            file_sources[rel]=dict(source=source,sha256=row['sha256'])
    profile=profiles[0]
    for key in ['materials','programs','bindings']:profile[key]+=profiles[1][key]
    for key,id_key in [('materials','tag'),('programs','tag'),('bindings','particle')]:
        names=[row[id_key]for row in profile[key]]
        if len(names)!=len(set(names)):raise ValueError('Conflicting batch '+key)
    if [len(profile[k])for k in ['materials','programs','bindings']]!=[6,8,8]:raise ValueError('Unexpected owned batch counts')
    for binding in profile['bindings']:
        if binding['inventory_hash']!=2216698406 or binding['event']!='field_start' or binding['mc_repeat_source_lifetime'] or binding.get('mc_birth_window_seconds',0)!=0 or binding['mc_birth_count']!=1 or binding['source_phase_verified']:raise ValueError('Changed source event policy')
    profile.update(production_admitted=a.install,MC_run=False)
    profile['mc_adaptations']=dict(scope='A7BD eight original CPU particles, including its own native mesh; GPU particle3575D remains unbound',
      MC_event='server field_start',native_phase_and_count_verified=False,
      repeat_policy='one birth per declared work, original local delay and original particle life; no renewal; field_stop/death/world exit clears',
      original_RGB_alpha_size_life_depth_preserved=True,generated_textures=0,
      source_clock_and_visibility='Explicit per-material host adapters recorded in each source stream; not recovered native engine ABI',
      environment='Only unavailable separable environment addition disabled with source blocks retained; no substitute texture',
      geometry='Original80D8A366 float8/UInt16 source buffers and original model/UV rows',
      compositing='Original alpha/color outputs retained;35747 target0 only is an explicit MC adapter; HDR uses existing scopedMC resolve')
    for rel,row in file_sources.items():copy(row['source'],resource_root/rel,row['sha256'])
    io.save(resource_root/PROFILE,profile)
    protected=[]
    for name in ['solar_cpu_layers.json','solar_grenade_mesh_profiles.json','solar_grenade_core_profiles.json','solar_grenade_compute_profile.json']:
        protected.append(io.ref(ROOT/'src/main/resources/assets/destiny2mod/native_skills/vfx'/name))
    files=[]
    for source in sorted(Path(io.wp(resource_root)).rglob('*')):
        if not source.is_file():continue
        rel=source.relative_to(Path(io.wp(resource_root)));target=ROOT/'src/main/resources/assets/destiny2mod'/rel
        digest=io.ref(source)['sha256'];row=dict(path=target.relative_to(ROOT).as_posix(),sha256=digest,bytes=source.stat().st_size)
        if target.exists():
            before=io.ref(target)['sha256'];row['before_sha256']=before
            if before!=digest:raise ValueError('Existing resource differs; no automatic overwrite: '+str(target))
        files.append(row)
    # Mutate only after every candidate/existing file has passed preflight.
    if a.install:
        for row in files:
            target=ROOT/row['path'];rel=target.relative_to(ROOT/'src/main/resources/assets/destiny2mod')
            if not target.exists():copy(resource_root/rel,target,row['sha256'])
    for p in protected:
        if io.ref(p['path'])['sha256']!=p['sha256']:raise ValueError('Protected bundle changed')
    io.save(a.out/'receipt.json',dict(schema=1,tool=io.ref(__file__),source_candidates=inputs,files=files,resources=len(files),
      materials=6,programs=8,bindings=8,installed=a.install,protected_profiles=protected,
      generated_textures=0,native_phase_verified=False,native_emitter_count_verified=False,full_native_skill_verified=False,
      source_original_parameters_preserved=True,MC_event_mapping_explicit=True,MC_run=False,GPU_run=False,Gradle_run=False,
      unresolved=['GPU particle3575D host/Compute ABI','Native branch selection and dispatch','Native phase and emitter counts','Full visual matching and multiplayer']))
    print(dict(receipt=str(a.out/'receipt.json'),resources=len(files),bindings=8,installed=a.install))

if __name__=='__main__':main()
