"""Follow only the projectile's actual +1B8 destruction effect and dependencies."""
import struct,json
from pathlib import Path
import prepare_tripmine_continuation as t
from prepare_thermite_continuation import taglist
S=t.SOURCE
for p in (S/'explosion_particles/raw').glob('*.bin'):(S/'selected_particles/raw'/p.name).write_bytes(p.read_bytes())
t.derive(S/'stage2',S/'selected_particles/raw')
direct=t.base.read(S/'stage2/direct_particle_inputs.json')
known=t.base.read(t.base.ROOT/'src/main/resources/assets/destiny2mod/native_skills/tripmine_full/source_run1/catalog.json')
cats=[known]+[t.base.read(t.base.ROOT/f'src/main/resources/assets/destiny2mod/native_skills/{name}_full/source_run{run}/catalog.json')for name,run in [('solar',12),('thermite',8),('fusion',2),('incendiary',1),('firebolt',3),('healing',4)]]
programs=set(direct['programs']);materials=set(direct['raster_materials'])|set(direct['compute_materials']);params=set();flare=[]
for e in t.base.read(S/'stage2/auxiliary_edges_v2.json'):
    p=S/'selected_sources/raw'/(e['tag']+'.bin')
    if not p.exists():p=S/'explosion_auxiliary/raw'/(e['tag']+'.bin')
    b=p.read_bytes()
    if e['kind']==33:
        materials.update(f'{t.base.u32(b,o):08X}'for o in(0xd0,0xe0));params.update(f'{t.base.u32(b,o):08X}'for o in(0xe8,0xec))
    elif e['kind']==23:params.update(f'{t.base.u32(b,o):08X}'for o in(0x40,0x44))
    elif e['kind']==39:
        params.add(f'{t.base.u32(b,0x18):08X}')
        for o in t.base.array(b,0x20,12):
            m,p,flags=struct.unpack_from('<3I',b,o)
            if flags!=1:raise ValueError('New original flare element branch')
            materials.add(f'{m:08X}');params.add(f'{p:08X}')
materials.discard('FFFFFFFF');params.discard('FFFFFFFF')
knownmat={r['material']for c in cats for r in c['stages']};knownparams={k for c in cats for k in c['parameters']}
missingcpu=programs-{p.stem for p in(S/'inputs/raw').glob('*.bin')}
taglist(S/'stage2/new_material_tags.txt',materials-knownmat);taglist(S/'stage2/new_input_tags.txt',missingcpu|(params-knownparams))
print(dict(new_materials=sorted(materials-knownmat),new_inputs=sorted(missingcpu|(params-knownparams))))
