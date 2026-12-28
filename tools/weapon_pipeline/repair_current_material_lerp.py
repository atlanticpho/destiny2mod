"""Recompile owned TFX only; preserve mesh, optics, dyes, sound and motion."""
import argparse,copy,shutil
from pathlib import Path
from source_motion import read,write,sha
from source_current_forward import compile_layer
from source_lens_runtime import source_uv_transform
from source_thermal_body import constants,PROGRAMS

def run(base,resources,output):
    base,resources,output=map(Path,(base,resources,output));output.mkdir(parents=True,exist_ok=False)
    changes=[];proofs=[]
    for row in read(base/'roster.json')['weapons']:
        root=base/str(row['inventory_hash']);slug='weapon_'+root.name;out=root/'converted/current_runtime'
        target=resources/'assets/destiny2_gunpack/native'/(slug+'_lens.json')
        if not target.exists():continue
        profile=read(target)
        if not any(60<=l.get('gear_variant',-1)<=87 for l in profile['layers']):continue
        cache={};plan=read(root/'converted/material_plan.json');assets=read(root/'converted/source_lens_assets.json')
        folder=root/'source/lens_effects/materials';materials=read(folder/'materials.json') if (folder/'materials.json').exists() else [];materials=materials if isinstance(materials,list)else[materials];materials={m['material']:m for m in materials}
        body=read(root/'source/materials/materials.json');body=body if isinstance(body,list)else[body];body={m['material']:m for m in body}
        refs={r['material']:r for r in assets['surfaces']};rig=read(out/'rig.json');geo=read(resources/'assets/destiny2_gunpack/geo_models/gun'/(slug+'_geo.json'))['minecraft:geometry'][0]
        changed=0
        for layer in profile['layers']:
            variant=layer.get('gear_variant',-1);tag=layer['material']
            if not 60<=variant<=87:continue
            if tag not in cache:
                if variant==87:
                    digest=sha((root/'source/materials'/(tag+'_Pixel.bin')).read_bytes());_,times,vm=constants(body[tag]['stages']['Pixel'],PROGRAMS[digest]);cache[tag]=dict(time_constants=times)
                    proofs.append(dict(weapon=slug,material=tag,tfx=vm))
                else:
                    chart=next(c for c in plan['charts'] if c['part']['material']==tag and any(b.startswith(f"mesh_{c['entity'].lower()}_{c['part']['index']}_") for b in layer['bones']))
                    fresh,proof=compile_layer(root,chart,materials[tag],folder,assets['shared_root'],layer['bones'],source_uv_transform(plan,chart),refs[tag],geo,rig)
                    cache[tag]={k:fresh[k] for k in ('cbuffer','time_constants','dynamic_constants','object_constants')}
                    proofs.append(dict(weapon=slug,material=tag,proof=proof))
            if any(layer.get(k)!=v for k,v in cache[tag].items()):layer.update(copy.deepcopy(cache[tag]));changed+=1
        if changed:
            # Keep the runtime converted copy identical, including independently
            # installed body layers. The full profile originates in current assets.
            for path in (target,out/'native'/(slug+'_lens.json')):
                backup=output/'backups'/str(len(changes));backup.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(path,backup)
                before=sha(path.read_bytes());write(path,profile);changes.append(dict(path=str(path.resolve()),before=before,after=sha(path.read_bytes()),backup=str(backup.resolve())))
            print('RECOMPILED_CURRENT_TFX',slug,changed,flush=True)
    write(output/'receipt.json',dict(changes=changes,proofs=proofs,client_verified=False))
if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('base');p.add_argument('resources');p.add_argument('output');a=p.parse_args();run(a.base,a.resources,a.output)
