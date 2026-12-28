"""Guard source motion adapters by pattern, complete bind skeleton and bytes."""
import argparse
import hashlib
import json
from pathlib import Path

def read(p):return json.loads(Path(p).read_text(encoding='utf-8-sig'))
def write(p,x):Path(p).write_text(json.dumps(x,ensure_ascii=False,indent=2),encoding='utf-8')

def match(source):
    source=Path(source)
    if not (source/'skeleton.json').exists():return None
    item=read(source/'catalog.json')['items'][0]
    rows=[{k:b[k] for k in ('index','parent','hash','position','rotation','scale')} for b in read(source/'skeleton.json')]
    for b in rows:b['hash']=f"{int(b['hash'],16):08X}"
    digest=hashlib.sha256(json.dumps(rows,sort_keys=True,separators=(',',':')).encode()).hexdigest()
    found=[p for p in read(Path(__file__).with_name('native_profiles.json'))['profiles']
           if p['pattern']==item['pattern'] and p['weapon_skeleton_sha256']==digest]
    if len(found)>1:raise ValueError('Ambiguous native motion profile')
    return found[0] if found else None

def verify(root):
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None, None, operation='native_family.verify')
    p=match(root/'source')
    if not p:raise ValueError('No structurally matched native motion family')
    for tag,expected in p['source_sha256'].items():
        if hashlib.sha256((root/'source/raw'/f'{tag}.bin').read_bytes()).hexdigest()!=expected:
            raise ValueError('Source resource version changed: '+tag)
    write(root/'converted/native_family.json',p)
    print('VERIFIED_NATIVE_FAMILY',p['id'],len(p['source_sha256']),flush=True)

def anchors(root,slug):
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None, None, operation='native_family.anchors')
    import numpy as np
    from export_animations import transform,RUNTIME_BASIS,continuous_euler
    from hand_mounts import hand_binding,add_arm_preview_cubes
    profile=read(root/'converted/native_family.json');out=root/'converted';rig=read(out/'rig.json')
    path=out/'geo_models/gun'/f'{slug}_geo.json';geo=read(path);bones=geo['minecraft:geometry'][0]['bones']
    if any(b['name']=='view' for b in bones):
        if rig.get('mounts_adapter_id')!=profile['id']:raise ValueError('Existing mounts belong to a different adapter')
        generated={'view','idle_view','camera','righthand','lefthand','righthand_pos','lefthand_pos'}
        bones[:]=[b for b in bones if b['name'] not in generated]
    fp=read(root/'source/first_person_skeleton.json');hashes={int(b['hash'],16):b['index'] for b in fp}
    root_bone=next(b for b in rig['source'] if b['parent']==-1)
    pose=np.load(root/'animation_research/decoded'/f"{profile['reference_clip']}.npz")['object_poses'][0]
    def matrix(i):return transform(pose[i,:4],pose[i,4:7],pose[i,7])
    camera=matrix(profile['camera_index']);gun=matrix(hashes[int(root_bone['hash'],16)])
    rig.update(reference_camera_gun=(np.linalg.inv(camera)@gun).tolist(),reference_clip=profile['reference_clip'],reference_frame=0,hands={})
    view=np.linalg.inv(gun)@camera;scale=rig['units_per_metre']
    position=(np.array([view[1,3],view[2,3],-view[0,3]])*scale).tolist()
    rotation=continuous_euler([RUNTIME_BASIS@view[:3,:3]@RUNTIME_BASIS.T])[0].tolist()
    bones.extend([dict(name='view',pivot=[0,0,0]),dict(name='idle_view',parent='view',pivot=position,rotation=rotation),dict(name='camera',pivot=position,rotation=rotation)])
    for side,indices in profile['hands'].items():
        name=side+'hand';rest=[6 if side=='right' else -6,20,0]
        bones.extend([dict(name=name,parent='root',pivot=rest),dict(name=name+'_pos',parent=name,pivot=[0,8,0])])
        rig['hands'][name]=hand_binding(pose,gun,side,indices['wrist'],indices['elbow'],indices['contact'])
    rig['mounts_adapter_id']=profile['id']
    add_arm_preview_cubes(bones);write(path,geo);write(out/'rig.json',rig)
    print('NATIVE_MOUNTS',slug,'hand contacts and MC shoulder proxies',flush=True)

if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('stage',choices=['verify','anchors']);p.add_argument('root',type=Path);p.add_argument('--weapon')
    a=p.parse_args();verify(a.root) if a.stage=='verify' else anchors(a.root,a.weapon)
