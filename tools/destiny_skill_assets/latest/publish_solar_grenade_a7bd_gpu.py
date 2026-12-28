"""Install the complete 3575D candidate without overwriting existing assets."""
import argparse
from pathlib import Path
import sys
ROOT=Path(__file__).resolve().parents[3]
sys.path.insert(0,str(Path(__file__).parent))
import prepare_solar_grenade_field_owner as io
from stage_solar_grenade_pending_source_batch import copy

def main():
    ap=argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--candidate',type=Path,required=True)
    ap.add_argument('--out',type=Path,required=True)
    ap.add_argument('--install',action='store_true')
    ap.add_argument('--replace-from',type=Path,help='Exact previous installation receipt; preserve and replace only its pinned bytes')
    a=ap.parse_args()
    if Path(io.wp(a.out)).exists():raise FileExistsError('Fresh installation receipt required')
    receipt=io.read(a.candidate/'receipt.json');base=a.candidate/'resources'
    name='assets/destiny2mod/native_skills/vfx/solar_grenade_a7bd_compute_profile.json'
    profile=io.read(base/name)
    if profile['active_source_particle']!='80C3575D' or profile['inventory_hash']!=2216698406 or profile['lifetime_seconds']!=.75:
        raise ValueError('Unadmitted source profile')
    if profile['mc_policy']['respawn'] or profile['mc_policy']['source_phase_verified']:
        raise ValueError('Source phase remains unconfirmed; single-birth only')
    if profile['volume']['source_tag']!='80D8A478' or profile['volume']['sha256']!='bdc855831356909ad01b48ae36c2a4369831d111a775316082e8db73aa3738e2':
        raise ValueError('Original volume changed')
    protected=[io.ref(ROOT/'src/main/resources/assets/destiny2mod/native_skills/vfx'/p) for p in
        ['solar_cpu_layers.json','solar_grenade_mesh_profiles.json','solar_grenade_core_profiles.json','solar_grenade_compute_profile.json','solar_grenade_source_event_profiles.json']]
    previous={r['path']:r for r in io.read(a.replace_from)['files']} if a.replace_from else {}
    files=[]
    for row in receipt['files']:
        relative=Path(row['path']).relative_to('src/main/resources')
        source=base/relative;target=(ROOT/'src/main/resources'/relative).resolve()
        target.relative_to((ROOT/'src/main/resources').resolve())
        if io.ref(source)['sha256']!=row['sha256']:raise ValueError('Candidate bytes changed')
        record=dict(row)
        if Path(io.wp(target)).exists() and io.ref(target)['sha256']!=row['sha256']:
            before=io.ref(target)['sha256']
            if row['path'] not in previous or previous[row['path']]['sha256']!=before:
                raise ValueError('Existing asset differs from pinned installation: '+str(target))
            record['before_sha256']=before
        files.append(record)
    if len(files)!=17:raise ValueError('Expected full17-resource GPU group')
    # Preflight the entire batch before the first production write.
    for row in files:
        relative=Path(row['path']).relative_to('src/main/resources')
        copy(base/relative,a.out/'resources'/relative,row['sha256'])
        if 'before_sha256' in row:copy(ROOT/row['path'],a.out/'before'/relative,row['before_sha256'])
        if a.install:copy(base/relative,ROOT/row['path'],row['sha256'])
    for p in protected:
        if io.ref(p['path'])['sha256']!=p['sha256']:raise ValueError('Existing bundle changed')
    io.save(a.out/'receipt.json',dict(schema=1,tool=io.ref(__file__),candidate=io.ref(a.candidate/'receipt.json'),files=files,resources=len(files),
        installed=a.install,source_particle='80C3575D',original_volume='80D8A478',original_compute_stages=3,original_raster_materials=1,
        protected_profiles=protected,replaces=io.ref(a.replace_from) if a.replace_from else None,MC_mapping='64 single-birth source particles at MC field_start, no replenishment; native phase/count unresolved',
        GPU_executed=False,MC_run=False,full_native_skill_verified=False,generated_textures=0))
    print(dict(out=str(a.out),resources=len(files),installed=a.install))

if __name__=='__main__':main()
