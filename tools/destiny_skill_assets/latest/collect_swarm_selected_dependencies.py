"""Collect Swarm's selected direct payloads, reusing frozen existing bytes."""
import json
from pathlib import Path
import prepare_swarm_continuation as s
from prepare_thermite_continuation import taglist

ROOT=s.base.ROOT/'src/main/resources/assets/destiny2mod'
CATALOGS=[s.base.read(ROOT/f'native_skills/{n}_full/source_run{r}/catalog.json')for n,r in
          [('solar',12),('thermite',8),('fusion',2),('incendiary',1),('firebolt',3),('healing',4),('tripmine',4)]]


def payload(ref):
    return (ROOT.parent/ref['resource'].replace(':','/',1)).read_bytes()


def copy_exact(path,data):
    path.parent.mkdir(parents=True,exist_ok=True)
    if path.exists() and path.read_bytes()!=data:
        raise ValueError('Preserve differing source '+str(path))
    path.write_bytes(data)


def collect():
    known={r['tag']:r for c in CATALOGS for r in c['particles']}
    missing=set();folder=s.SOURCE/'particles/raw'
    for tag in (s.SOURCE/'stage1/particle_tags.txt').read_text('ascii').splitlines():
        if tag in known:
            copy_exact(folder/(tag+'.bin'),payload(known[tag]['source']))
        else:
            candidates=[s.SOURCE/'selected_extra_inputs/raw'/(tag+'.bin')]+[Path(f'E:/A2/{n}/raw/{tag}.bin')for n in ('solar_seven_grenade_particles_20261013_run1','solar_element_particles_20261013_run1')]
            found=next((p for p in candidates if p.exists()),None)
            if found:copy_exact(folder/(tag+'.bin'),found.read_bytes())
            elif not (folder/(tag+'.bin')).exists():missing.add(tag)
    if missing or not (s.SOURCE/'stage1/missing_particle_tags.txt').exists():
        taglist(s.SOURCE/'stage1/missing_particle_tags.txt',missing)
    aux={r['tag']for r in s.base.read(s.SOURCE/'stage1/auxiliary_edges.json')}
    taglist(s.SOURCE/'stage1/auxiliary_tags.txt',aux)
    if missing:
        print(dict(missing_particles=sorted(missing),auxiliary=sorted(aux)));return
    s.derive(s.SOURCE/'stage1',folder)
    direct=s.base.read(s.SOURCE/'stage1/direct_particle_inputs.json')
    cpus={k:v for c in CATALOGS for k,v in c['CPU'].items()};missingcpu=set()
    for tag in direct['programs']:
        target=s.SOURCE/'inputs/raw'/(tag+'.bin')
        if tag in cpus:copy_exact(target,payload(cpus[tag]['source']))
        else:
            candidates=[Path(f'E:/A2/{n}/raw/{tag}.bin')for n in ('solar_seven_grenade_inputs_20261013_run1','solar_element_inputs_20261013_run1')]
            found=next((p for p in candidates if p.exists()),None)
            if found:copy_exact(target,found.read_bytes())
            elif not target.exists():missingcpu.add(tag)
    taglist(s.SOURCE/'stage1/missing_cpu_tags.txt',missingcpu)
    print(dict(particles=len(direct['particles']),programs=len(direct['programs']),missing_cpu=sorted(missingcpu),auxiliary=sorted(aux)))


if __name__=='__main__':collect()
