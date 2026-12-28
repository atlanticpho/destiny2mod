"""Collect only selected Tripmine dependencies; reuse pinned accepted assets."""
import json, struct
from pathlib import Path
import prepare_tripmine_continuation as t
from prepare_thermite_continuation import taglist

root=t.base.ROOT/'src/main/resources/assets/destiny2mod'
catalogs=[json.loads((root/f'native_skills/{name}_full/source_run{run}/catalog.json').read_text('utf8'))
          for name,run in [('solar',12),('thermite',8),('fusion',2),('incendiary',1),('firebolt',3),('healing',4)]]
def source(row):return (root.parent/row['resource'].replace(':','/',1)).read_bytes()
particles={r['tag']:r for c in catalogs for r in c['particles']}
cpus={k:v for c in catalogs for k,v in c['CPU'].items()}
raw=t.SOURCE/'selected_particles/raw';raw.mkdir(parents=True,exist_ok=True)
for tag in (t.SOURCE/'stage1/particle_tags.txt').read_text('ascii').splitlines():
    data=source(particles[tag]['source']) if tag in particles else (Path('E:/A2/solar_seven_grenade_particles_20261013_run1/raw')/(tag+'.bin')).read_bytes()
    (raw/(tag+'.bin')).write_bytes(data)
t.derive(t.SOURCE/'stage1',raw)
direct=t.base.read(t.SOURCE/'stage1/direct_particle_inputs.json')
inputs=t.SOURCE/'inputs/raw';inputs.mkdir(parents=True,exist_ok=True)
for tag in direct['programs']:
    data=source(cpus[tag]['source']) if tag in cpus else (Path('E:/A2/solar_seven_grenade_inputs_20261013_run1/raw')/(tag+'.bin')).read_bytes()
    (inputs/(tag+'.bin')).write_bytes(data)
known={r['material'] for c in catalogs for r in c['stages']}
materials=set(direct['raster_materials'])|set(direct['compute_materials'])
params=set()
for edge in t.base.read(t.SOURCE/'stage1/auxiliary_edges_v2.json'):
    b=(t.SOURCE/'selected_sources/raw'/(edge['tag']+'.bin')).read_bytes()
    if edge['kind']==33:
        materials.update(f'{t.base.u32(b,o):08X}'for o in (0xd0,0xe0))
        params.update(f'{t.base.u32(b,o):08X}'for o in (0xe8,0xec))
    elif edge['kind']==23:
        params.update(f'{t.base.u32(b,o):08X}'for o in (0x40,0x44))
model=t.base.read(t.SOURCE/'model_buffers/complete_model_buffers.json')['models'][0]
materials.update(p['material']for mesh in model['meshes']for p in mesh['parts'])
b=(t.SOURCE/'selected_sources/raw/80C37232.bin').read_bytes()
materials.update(f'{t.base.u32(b,o):08X}'for o in t.base.array(b,0x70,4))
materials.discard('FFFFFFFF');params.discard('FFFFFFFF')
known_params={k for c in catalogs for k in c['parameters']}
taglist(t.SOURCE/'stage1/new_material_tags_v2.txt',materials-known)
taglist(t.SOURCE/'stage1/new_parameter_tags.txt',params-known_params)
print(dict(new_materials=sorted(materials-known),new_parameters=sorted(params-known_params)))
