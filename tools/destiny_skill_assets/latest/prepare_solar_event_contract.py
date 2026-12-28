"""Pin the current published union and explicit new event cases for client QA."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import argparse,hashlib,json,math,os
ROOT=_project_path(Path(__file__)).resolve().parents[3]
EV=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012')
ASSETS=_project_path(ROOT/'src/main/resources/assets')
VERSION='245048.26.10.05.2202.v500_live.main'
CASES=[(4016776973,'80C33B88','80C33B82','80C33B85','field_start'),
    (375052469,'80C38BDC','80C38BD3','80C38BDB','super_start'),(375052468,'80C38BDC','80C38BD3','80C38BDB','super_start'),
    (2747500760,'80C3B371','80C3B367','80C3B36E','super_start'),(2274196886,'80C34809','80C34808','80C346CD','super_start'),
    (2274196884,'80C3470F','80C3470D','80C3470E','super_start')]
PUBLICATIONS=['solar_cpu_publication_run3/receipt.json','solar_mrt_installation_run1/installation_receipt.json',
    'solar_next_cpu_installation_run1/receipt.json','solar_knife_installation_run1/receipt.json','solar_song_alpha_installation_run1/installation_receipt.json',
    'solar_super_color_installation_run1/receipt.json']
def raw(path):
    value=str(_project_path(Path(path)).resolve())
    if os.name=='nt' and not value.startswith('\\\\?\\'):value='\\\\?\\'+value
    with open(value,'rb') as handle:return handle.read()
def sha(path):return hashlib.sha256(raw(path)).hexdigest()
def read(path):return json.loads(raw(path))
def ref(path):return dict(path=str(path.resolve()),bytes=len(raw(path)),sha256=sha(path))
def asset(resource):
    ns,name=resource.split(':',1);return ASSETS/ns/name
def main():
    parser=argparse.ArgumentParser();parser.add_argument('--stage',type=Path,required=True);a=parser.parse_args()
    out=a.stage/'expected_resources.json'
    if out.exists():raise FileExistsError(out)
    profile=read(asset('destiny2mod:native_skills/vfx/solar_cpu_layers.json'))
    counts={key:len(profile[key]) for key in ('materials','programs','bindings')}
    if profile['source_version']!=VERSION or counts!=dict(materials=18,programs=17,bindings=18):raise ValueError('Current profile differs')
    selected=[];streams=[]
    for inventory,particle,program,material,event in CASES:
        rows=[r for r in profile['bindings'] if (r['inventory_hash'],r['particle'],r['program'],r['material'],r['event'])==(inventory,particle,program,material,event)]
        if len(rows)!=1 or rows[0]['mc_birth_count']!=1 or rows[0]['mc_delay_seconds']!=0 or rows[0].get('native_phase_verified',rows[0].get('original_phase_verified')) is not False:raise ValueError('New event binding differs')
        selected.append(rows[0]);entry=next(r for r in profile['programs'] if r['tag']==program)
        path=asset(entry['resource'])
        if sha(path)!=entry['sha256']:raise ValueError('New CPU stream differs')
        data=read(path);variants=data['variants'];lives=[v['lifetime_seconds'] for v in variants]
        if len(variants)!=8 or any(len(v['samples'])!=64 for v in variants) or any(not math.isfinite(life) or life<=0 for life in lives):raise ValueError('Original source sampling/lifetime differs')
        if inventory in (4016776973,2274196884) and any(not math.isclose(life,1.,rel_tol=1e-6) for life in lives):raise ValueError('Original knife/Song lifetime differs')
        streams.append(dict(program=program,resource=entry['resource'],sha256=entry['sha256'],lifetime_seconds=lives,variants=8,samples_each=64))
    union={};overrides=[];refs=[];source_only=[]
    for name in PUBLICATIONS:
        path=EV/name;refs.append(ref(path));d=read(path)
        for row in d.get('resources',d.get('files',[])):
            relative=row['path']
            if relative.startswith('src/main/java/'):
                if sha(_project_path(ROOT/relative))!=row['sha256']:raise ValueError('Installed source differs')
                source_only.append(ref(_project_path(ROOT/relative)));continue
            relative=relative.removeprefix('src/main/resources/')
            if not relative.startswith('assets/'):raise ValueError('Unknown publication path')
            old=union.get(relative)
            if old and old['sha256']!=row['sha256']:
                if relative!='assets/destiny2mod/native_skills/vfx/solar_cpu_layers.json' or row.get('previous_sha256',row.get('before_sha256'))!=old['sha256']:raise ValueError('Unpinned source override')
                overrides.append(dict(path=relative,before_sha256=old['sha256'],after_sha256=row['sha256'],publication=str(path)))
            union[relative]=dict(row,path=relative)
    resources=[]
    for relative,row in sorted(union.items()):
        path=_project_path(ROOT/'src/main/resources'/relative)
        if sha(path)!=row['sha256']:raise ValueError('Actual publication byte differs '+relative)
        parts=_project_path(Path(relative)).parts
        resources.append(dict(resource=parts[1]+':'+_project_path(Path(*parts[2:])).as_posix(),sha256=row['sha256'],bytes=len(raw(path))))
    for suffix in ('json','vsh','fsh'):
        resource='destiny2mod:shaders/core/native_skill_mrt_resolve.'+suffix;path=asset(resource)
        resources.append(dict(resource=resource,sha256=sha(path),bytes=len(raw(path))))
    retirement=read(EV/'solar_event_mrt_client_stage_run1/expected_resources.json')
    for resource in retirement['retired_absent']:
        if asset(resource).exists():raise ValueError('Retired source resource restored '+resource)
    for archive in retirement['preserved_archives']:
        if sha(archive['path'])!=archive['sha256']:raise ValueError('Retired archive differs')
    value=dict(schema=1,source_version=VERSION,profile_counts=counts,materials=sorted({r[3] for r in CASES}),observed_bindings=selected,
        source_program_streams=streams,resources=resources,source_publication_resource_count=len(union),MC_composition_resource_count=3,
        publications=refs,publication_source_only=source_only,pinned_profile_overrides=overrides,
        retired_absent=retirement['retired_absent'],preserved_archives=retirement['preserved_archives'],retired_counts=retirement['retired_counts'],
        native_phase_verified=False,native_emitter_schedule_verified=False,source_size_or_lifetime_changed=False,full_native_element=False,
        scope='Six new exact-owned bindings: Proximity real trap and paid GoldenGun two branches/BurningMaul/Daybreak/Song super_start; explicit MC birth1/delay0, source lifetimes unchanged; no old-action or whole-element acceptance.')
    out.parent.mkdir(parents=True,exist_ok=True);out.write_text(json.dumps(value,indent=2)+'\n',encoding='utf8')
    print(json.dumps(dict(path=str(out.resolve()),sha256=sha(out),resources=len(resources),observed_bindings=len(selected))))
if __name__=='__main__':main()
